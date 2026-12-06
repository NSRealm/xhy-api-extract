package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.RandomUtil;
import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.common.enums.*;
import com.shy.common.event.AdminAuditSmsEvent;
import com.shy.common.event.ActivityUserScanCodeBatchEvent;
import com.shy.common.event.ActivityUserScanCodeEvent;
import com.shy.common.event.SignUpAgentSmsEvent;
import com.shy.common.event.SignUpCompanyCodeEvent;
import com.shy.common.event.SignUpQrCodeEvent;
import com.shy.common.util.*;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.event.SignUpAdminBatchPushEvent;
import com.shy.db.event.SignUpAuditResultEvent;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.AdminService;
import com.shy.db.service.SmsService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.service.UserService;
import com.shy.db.util.ZPExample;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * signup 域异步副作用监听器。
 * <p>
 * 消费 signup 域发布的领域事件，在事务提交后异步完成签到码生成、代报名短信、企业码/报名码小程序码生成，
 * 以及报名审核结果通知、后台代报名批量通知（均为外部副作用，失败只记日志、不影响业务结果），
 * 将原本集中在 xhy-db 装配层 AsyncService 的异步工作下沉到报名域，避免 signup 反向依赖装配层。
 * 所有持久化操作直用 signup 域自身 mapper（不依赖 xhy-db 的 SignUpInfoService / SignUpRequestService）。
 */
@Component
public class SignUpAsyncListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private XhySignUpUserMapper signUpUserMapper;
    @Autowired
    private XhySignUpInfoMapper signUpInfoMapper;
    @Autowired
    private XhySignUpCodeMapper signUpCodeMapper;
    @Autowired
    private XhySignUpGroupMapper signUpGroupMapper;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private UserService userService;
    @Autowired
    private AdminService adminService;
    /** 同一手机号在该间隔内不重复提醒（毫秒，配置项 sms.audit.interval） */
    @Value("${sms.audit.interval}")
    private Long smsAuditInterval;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private SmsService smsService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private COSClientUtils cosClientUtils;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;

    /**
     * 事务提交后异步生成签到码，且只回写码字段；无活动事务时（后台脚本、批量补码、支付回调等场景）立即执行。
     * 事件仅携带报名用户 id，回查实体补全分组/协会等字段后再生成签到码。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleActivityUserScanCodeEvent(ActivityUserScanCodeEvent event) {
        XhySignUpUser activityUser = signUpUserMapper.selectByPrimaryKey(event.getSignUpUserId());
        if (activityUser == null) {
            logger.error("生成签到码失败，未找到报名用户：signUserId:{}", event.getSignUpUserId());
            return;
        }
        signUpUserMapper.updateByPrimaryKeySelective(buildScanCodeUpdate(activityUser, Collections.emptyMap()));
    }

    /**
     * 事务提交后按批异步生成签到码：一个任务处理一批报名用户，任务数与「人数 / 批大小」成正比，而非与人数成正比。
     * <p>
     * 批量审核/代报名/导入若逐人投递事件，一次上千人就会在瞬间把异步池队列灌满，尾部任务排队上百秒、
     * 超出容量的任务被拒绝后还会把异常抛回已提交的业务接口。此处按整批处理：
     * 人数次生成的二维码、人数次 COS 上传照旧（这一步没法合并且耗时不可避免），但只有 1 次查询 + 1 次批量回写 + 1 个任务。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleActivityUserScanCodeBatchEvent(ActivityUserScanCodeBatchEvent event) {
        List<Long> signUpUserIds = event.getSignUpUserIds();
        if (CollUtil.isEmpty(signUpUserIds)) {
            return;
        }
        // 一次批量取本批报名用户，避免逐人回查（这是本批唯一的一次读库，不随人数增长）
        ZPExample example = new ZPExample(XhySignUpUser.class);
        example.or().andIn("id", signUpUserIds);
        List<XhySignUpUser> activityUsers = signUpUserMapper.selectByExample(example);
        if (CollUtil.isEmpty(activityUsers)) {
            logger.error("批量生成签到码失败，未找到报名用户：signUserId:{}", signUpUserIds);
            return;
        }
        // 分组报名要用分组信息拼序号，本批涉及的组去重后一次查出，避免组内逐人查库
        Map<Long, XhySignUpGroup> groupCache = loadGroupCache(activityUsers);
        List<XhySignUpUser> scanCodeUpdates = new ArrayList<>(activityUsers.size());
        for (XhySignUpUser activityUser : activityUsers) {
            try {
                scanCodeUpdates.add(buildScanCodeUpdate(activityUser, groupCache));
            } catch (Exception e) {
                // 单条失败不能拖垮整批：记录后继续处理剩余用户，缺失的码由后续补码任务/重放补上
                logger.error("批量生成签到码，单条处理失败：signUserId:{}", activityUser.getId(), e);
            }
        }
        if (!scanCodeUpdates.isEmpty()) {
            signUpUserMapper.batchUpdateSelective(scanCodeUpdates);
        }
    }

    /**
     * 事务提交后异步发送代报名短信；无活动事务时立即执行。
     * 事件仅携带报名用户 id，回查补全 shId / subjectId 后复用发送逻辑。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSignUpAgentSmsEvent(SignUpAgentSmsEvent event) {
        XhySignUpUser signUser = signUpUserMapper.selectByPrimaryKey(event.getSignUpUserId());
        if (signUser == null) {
            logger.error("发送代报名短信失败，未找到报名用户：signUserId:{}", event.getSignUpUserId());
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByPrimaryKey(signUser.getSuId());
        sendAgentSms(signUser, signUpInfo, event.getMessageType());
    }

    /**
     * 事务提交后异步生成企业码小程序码；无活动事务时立即执行。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSignUpCompanyCodeEvent(SignUpCompanyCodeEvent event) {
        genCompanyCode(event.getShId(), event.getSuId(), event.getCodeIds(), event.isDisCode());
    }

    /**
     * 事务提交后异步生成报名码小程序码；无活动事务时立即执行。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSignUpQrCodeEvent(SignUpQrCodeEvent event) {
        genQrCode(event.getCodeId(), event.getSubjectId(), event.getType());
    }

    /**
     * 事务提交后异步发送「报名待审核」管理员短信；无活动事务时立即执行。
     * <p>
     * 管理员查询、以及「同一手机号在 sms.audit.interval 内不重复提醒」的去重标记都在这里完成：
     * 报名事务内只负责发一个事件，不再承担多次 Redis 往返（原实现在事务内逐个管理员 tryLock）。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleAdminAuditSmsEvent(AdminAuditSmsEvent event) {
        try {
            List<XhyAdmin> adminUsers = adminService.getAdminMobile(event.getShId(), 8, 0);
            // 去重标记（setIfAbsent + TTL）：同一手机号在间隔内只提醒一次，避免热门活动把管理员手机炸了
            List<ZpSmsRecordForSend> recordList = adminUsers.stream().map(e -> {
                if (redisUtil.tryLock("SMS_ADMIN_AUDIT:" + e.getMobile(), smsAuditInterval)) {
                    ZpSmsRecordForSend smsSend = new ZpSmsRecordForSend();
                    smsSend.setShId(event.getShId());
                    smsSend.setType(SmsTemplateEnum.ADMIN_AUDIT.getType());
                    smsSend.setContent(SmsTemplateEnum.ADMIN_AUDIT.getTemplateContent());
                    smsSend.setMobile(e.getMobile());
                    return smsSend;
                }
                return null;
            }).filter(Objects::nonNull).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(recordList)) {
                smsService.sendMessageForeach(recordList);
            }
        } catch (Exception e) {
            logger.warn("活动审核管理员短信通知失败 shId={}", event.getShId(), e);
        }
    }

    /**
     * 事务提交后异步推送报名审核结果；无活动事务时（后台脚本、定时任务等）立即执行。
     * 推送属外部副作用：失败只记日志，不影响已提交的审核结果。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSignUpAuditResultEvent(SignUpAuditResultEvent event) {
        try {
            VarReplaceBo replaceBo = VarReplaceBo.builder()
                    .activityName(event.getActivityName())
                    .auditResult(event.getAuditResult())
                    .build();
            subscribeTemplateService.push(event.getShId(), event.getUserId(), event.getSubjectId(),
                    event.getMessageType(), replaceBo, null);
        } catch (Exception e) {
            logger.error("审核结果通知推送失败，shId={} userId={} subjectId={}",
                    event.getShId(), event.getUserId(), event.getSubjectId(), e);
        }
    }

    /**
     * 事务提交后异步批量推送后台代报名通知；无活动事务时立即执行。
     * 消息体由发布方组装好随事件传递，此处只投递；失败只记日志，不影响代报名结果。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSignUpAdminBatchPushEvent(SignUpAdminBatchPushEvent event) {
        try {
            subscribeTemplateService.batchPush(event.getShId(), event.getMessageType(), event.getMessageList(),
                    ReceiptSendTypeEnum.ALL.getId(), event.getUserMap());
        } catch (Exception e) {
            logger.error("代报名通知批量推送失败，shId={} 消息数={}", event.getShId(),
                    event.getMessageList() == null ? 0 : event.getMessageList().size(), e);
        }
    }

    /**
     * 生成签到码并组装「只含码字段」的回写对象（单条与批量共用）。
     * <p>
     * 生成码期间对公转账等流程可能已改 registrationStatus；整行 Selective 会把读到的旧状态写回去，
     * 因此新建对象只带 id 和签到码字段，其它列保持库里现值。
     */
    private XhySignUpUser buildScanCodeUpdate(XhySignUpUser activityUser, Map<Long, XhySignUpGroup> groupCache) {
        // 分组报名用分组序号拼码，否则用随机码
        String scanCode;
        if (activityUser.getGroupId() != null && activityUser.getGroupId() > 0) {
            scanCode = getScanCodeByGroupId(activityUser, groupCache);
        } else {
            scanCode = "HD" + DateUtil.format(new Date(), "yyyyMMddHHmm") + RandomUtil.randomNumbers(6);
        }
        byte[] bytes = ZxingUtil.encode(scanCode, 300, 300);
        String scanCodeUrl = cosClientUtils.uploadFile(bytes, activityUser.getShId(), CosFilePathEnum.QR_CODE, FileSuffixEnum.JPG);

        XhySignUpUser scanCodeUpdate = new XhySignUpUser();
        scanCodeUpdate.setId(activityUser.getId());
        scanCodeUpdate.setScanCode(scanCode);
        scanCodeUpdate.setScanCodeUrl(scanCodeUrl);
        scanCodeUpdate.setUpdateTime(new Date());
        return scanCodeUpdate;
    }

    /**
     * 按分组拼签到码序号：分组名 + 组内自增序号。
     */
    private String getScanCodeByGroupId(XhySignUpUser activityUser, Map<Long, XhySignUpGroup> groupCache) {
        // 批量场景分组已一次查出，直接命中缓存；单条场景缓存为空，按需回查一次
        XhySignUpGroup group = groupCache.get(activityUser.getGroupId());
        if (group == null) {
            group = signUpGroupMapper.selectByPrimaryKey(activityUser.getGroupId());
        }
        Long no = redisUtil.incr(Constants.ACTIVITY_GROUP_NO + group.getId(), 1);
        return group.getGroupName() + "-" + NumberUtil.decimalFormat("0000", no);
    }

    /**
     * 批量取本批涉及的分组（去重后一次查库），供组内序号拼码使用。
     */
    private Map<Long, XhySignUpGroup> loadGroupCache(List<XhySignUpUser> activityUsers) {
        List<Long> groupIds = activityUsers.stream()
                .map(XhySignUpUser::getGroupId)
                .filter(groupId -> groupId != null && groupId > 0)
                .distinct()
                .collect(Collectors.toList());
        if (groupIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhySignUpGroup.class);
        example.or().andIn("id", groupIds);
        return signUpGroupMapper.selectByExample(example).stream()
                .collect(Collectors.toMap(XhySignUpGroup::getId, group -> group, (existing, ignored) -> existing));
    }

    /**
     * 发送代报名短信：被代报名人提交人拼装通知变量后推送订阅模板。
     */
    private void sendAgentSms(XhySignUpUser signUser, XhySignUpInfo signUpInfo, SystemMessageTypeEnum messageType) {
        // 报名配置缺失时无法拼装通知变量，直接放弃
        if (signUpInfo == null) {
            logger.error("发送代报名消息，未找到报名配置：suId:{}", signUser.getSuId());
            return;
        }
        XhyUser user = userService.getById(signUser.getUserId());
        XhyUser committer = userService.getById(signUser.getRegistrationId());
        if (committer == null) {
            logger.error("发送代报名消息，未找到提交人信息：signUserId:{}", signUser.getId());
            return;
        }
        // 被代报名用户信息缺失时无法拼装通知变量
        if (user == null) {
            logger.error("发送代报名消息，未找到报名用户信息：userId:{}", signUser.getUserId());
            return;
        }
        VarReplaceBo replaceBo = VarReplaceBo.builder().activityName(signUpInfo.getTitle())
                .committer(committer.getUsername())
                .username(user.getUsername()).build();
        subscribeTemplateService.push(signUser.getShId(), signUser.getUserId(), signUpInfo.getSubjectId(), messageType, replaceBo, null);
    }

    /**
     * 生成企业码小程序码：批量拉取企业码、调用微信生成码链接并回写。
     */
    private void genCompanyCode(Integer shId, Long suId, List<Long> codeIds, boolean disCode) {
        if (codeIds.isEmpty()) {
            return;
        }
        XhySignUpInfo signUpInfo = signUpInfoMapper.selectByPrimaryKey(suId);
        if (signUpInfo != null && SignUpTypeEnum.getByType(signUpInfo.getType()) != null) {
            String path = SignUpTypeEnum.getByType(signUpInfo.getType()).getPath();
            TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);

            List<XhySignUpCode> codes = getCodesByIds(codeIds);
            Date now = new Date();
            for (XhySignUpCode code : codes) {
                String codeUrl = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path,
                        chamber.getId(), Long.toString(signUpInfo.getSubjectId(), 36) +
                                "#" + Long.toString(code.getId(), 36) + (disCode ? "#1" : ""), false);
                code.setQrUrl(codeUrl);
                code.setUpdateTime(now);
            }

            signUpCodeMapper.batchUpdateSelective(codes);

            // 逐码 push 会在本任务里再投出与码数量同量级的推送任务（1 个企业码任务 → N 个推送任务，嵌套扇出）；
            // 改为组装消息后分批交给 batchPush，任务数降为「码数 / 每批」。
            SystemMessageTypeEnum messageType = getMessageTypeBySignType(signUpInfo.getType());
            List<XhyUserMessage> messageList = codes.stream().map(code -> {
                XhyUserMessage message = new XhyUserMessage();
                message.setShId(shId);
                message.setUserId(code.getUserId());
                message.setType(messageType.getType());
                message.setTitle(messageType.getTitle());
                message.setLinkId(signUpInfo.getSubjectId());
                return message;
            }).collect(Collectors.toList());
            for (List<XhyUserMessage> batch : CollUtil.split(messageList, Constants.NOTICE_BATCH_SIZE)) {
                subscribeTemplateService.batchPush(shId, messageType.getType(), batch,
                        ReceiptSendTypeEnum.ALL.getId(), null);
            }
        }
    }

    /**
     * 批量查询企业码（等价于原 SignUpRequestService.getCodeByIds 的 mapper 直查）。
     */
    private List<XhySignUpCode> getCodesByIds(List<Long> codeIds) {
        ZPExample example = new ZPExample(XhySignUpCode.class);
        example.or().andIn("id", codeIds);
        return signUpCodeMapper.selectByExample(example);
    }

    /**
     * 报名类型 -> 赠送票券通知消息类型。
     */
    private SystemMessageTypeEnum getMessageTypeBySignType(int type) {
        switch (type) {
            case 1:
                return SystemMessageTypeEnum.ACTIVITY_GIVEN_TICKET;
            case 2:
                return SystemMessageTypeEnum.TRAINING_GIVEN_TICKET;
            default:
                return SystemMessageTypeEnum.EXAM_GIVEN_TICKET;
        }
    }

    /**
     * 按报名码 id 生成小程序码并回写（等价于原 AsyncService.genQrCode 的 mapper 直查）。
     */
    private void genQrCode(Long codeId, Long subjectId, int type) {
        String path = SignUpTypeEnum.getByType(type).getPath();

        XhySignUpCode signUpCode = signUpCodeMapper.selectByPrimaryKey(codeId);
        TkChamber chamber = chamberMapper.selectByPrimaryKey(signUpCode.getShId());
        String codeUrl = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path,
                chamber.getId(), Long.toString(subjectId, 36) + "#" + Long.toString(signUpCode.getId(), 36), false);
        signUpCode.setQrUrl(codeUrl);
        signUpCode.setUpdateTime(new Date());
        signUpCodeMapper.updateByPrimaryKeySelective(signUpCode);
    }
}
