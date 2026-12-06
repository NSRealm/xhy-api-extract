package com.shy.admin.task;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.HtmlUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.entity.*;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.LunarUtils;
import com.shy.db.vo.UserSmsSendVO;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Component
public class SendMessageTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SendMessageTask.class);
    /**
     * 生日短信发送对象：有会籍的任职人员；其它值（含 null）均按会员处理。
     */
    private static final int BIRTHDAY_SEND_TARGET_OFFER_WITH_MEMBER = 2;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private SmsService smsService;
    @Autowired
    private UserBirthDayService userBirthDayService;
    @Autowired
    private MessageService messageService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private CertService certService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private ChamberConfigService chamberConfigService;

    /**
     * 发送定时的生日祝福信息, 生日当天10点发送
     */
    @Scheduled(cron = "${shy.member.birthdaySendTime.corn}")
    public void sendTimingMessage() {
        log.info("===================进入发送定时的生日祝福信息任务=================");
        if (!CommonUtil.isAppOne()) {
            return;
        }
        try {
            log.info("===================开启发送定时的生日祝福信息任务=================");
            //获取要发送的人员的信息
            List<ZpMessageConfig> configs = messageService.getSendByMsgType(Collections.singletonList(4));
            Map<Integer, ZpMessageConfig> configMap = configs.stream().collect(Collectors.toMap(ZpMessageConfig::getShId, e -> e));
            String lunarDate = LunarUtils.solar2lunarStr(new Date());
            // 生日短信发送对象二选一：2=有会籍的任职人员；其它（含 null）都按会员处理，保证老配置不升级也不变。
            List<ZpSmsRecordForSend> smsSend = new ArrayList<>();
            if (!configMap.isEmpty()) {
                Collection<ZpMessageConfig> birthdayConfigs = configMap.values();
                Set<Integer> memberShIds = birthdayConfigs.stream().filter(config -> config.getBirthdaySendTarget() == null || config.getBirthdaySendTarget() != BIRTHDAY_SEND_TARGET_OFFER_WITH_MEMBER).map(ZpMessageConfig::getShId).collect(Collectors.toSet());
                Set<Integer> offerWithMemberShIds = birthdayConfigs.stream().filter(config -> config.getBirthdaySendTarget() != null && config.getBirthdaySendTarget() == BIRTHDAY_SEND_TARGET_OFFER_WITH_MEMBER).map(ZpMessageConfig::getShId).collect(Collectors.toSet());
                if (!memberShIds.isEmpty()) {
                    smsSend.addAll(chamberMapper.getMemberInfoList(buildShIdInClause(memberShIds), lunarDate));
                }
                if (!offerWithMemberShIds.isEmpty()) {
                    smsSend.addAll(chamberMapper.getOfferHolderBirthdaySmsList(buildShIdInClause(offerWithMemberShIds), lunarDate));
                }
            }
            //这里根据协会id进行分组, 来匹配smsController.foreachNotice(v)这个方法
            Map<Integer, List<ZpSmsRecordForSend>> map = smsSend.stream().collect(Collectors.groupingBy(ZpSmsRecordForSend::getShId));
            map.forEach((key, value) -> {
                if (!isAutoSmsEnabled(key)) {
                    log.info("协会{}已关闭自动触发短信，跳过生日短信发送与处理状态更新", key);
                    return;
                }
                ZpMessageConfig config = configMap.getOrDefault(key, new ZpMessageConfig());
                value.forEach(v -> v.setContent(config.getMsgTemplate()));
                try {
                    smsService.sendMessageForeach(value);
                    //修改处理状态
                    value.forEach(v -> userBirthDayService.processBirthday(v.getShId(), v.getUserId(), "已自动发送祝福短信"));
                } catch (Exception e) {
                    log.error("=======自动发送生日祝福短信失败！", e);
                }
            });
        } catch (Exception e) {
            log.error("发送定时的生日祝福信息异常：{}", CommonUtil.getStackTraceString(e));
        }
    }

    /**
     * 发送会费缴纳定时信息, 当天8点发送
     */
    @Scheduled(cron = "0 0 8 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void sendMemberFeeMessage() {
        log.info("===================进入发送会费缴纳定时信息任务=================");
        // 保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        log.info("===================开启会费缴纳定时信息任务=================");
        //获取定时任务配置信息
        List<ZpMessageConfig> configs = messageService.getSendByMsgType(Arrays.asList(1, 2, 8));
        for (ZpMessageConfig config : configs) {
            TkChamber chamber = chamberMapper.selectByPrimaryKey(config.getShId());
            if (chamber == null || chamber.getDeleted() == 1 || !chamber.getCooperateStatus()) {
                continue;
            }
            try {
                int msgRuleDays = config.getMsgRuleDays() == null ? 30 : config.getMsgRuleDays();
                if (config.getMsgType() == 8) {
                    msgRuleDays = msgRuleDays * -1;
                }
                //会费缴纳提醒
                Date expireTime = new Date();
                if (Arrays.asList((short) 1, (short) 8).contains(config.getMsgType())) {
                    //会员即将到期  到期日提前30天触发
                    expireTime = DateUtils.addDay(expireTime, msgRuleDays);
                }
                //获取当前商会要通知的人
                List<UserSmsSendVO> members = memberUserService.getMemberShipNoticeUserIds(config.getShId(), DateUtils.formatDate(expireTime, "yyyy-MM-dd"), config.getSendTo());
                //发送秘信
                List<XhyUserMessage> messageList = members.stream().map(m -> {
                    XhyUserMessage message = new XhyUserMessage();
                    message.setType(SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType());
                    message.setShId(config.getShId());
                    message.setId(SequenceUtils.getLongSequence());
                    String msgTemplate = getFormatContent(m, config.getMsgTemplate());
                    message.setTitle(HtmlUtils.html2Text(msgTemplate));
                    message.setUserId(m.getUserId());
                    message.setSmsContent(HtmlUtils.html2Text(msgTemplate));
                    return message;
                }).collect(Collectors.toList());
                messageService.batchInsert(messageList);
                subscribeTemplateService.batchPush(config.getShId(), SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType(), messageList, config.getSendType());
            } catch (Exception e) {
                log.error("发送会费缴纳定时信息异常：{}", CommonUtil.getStackTraceString(e));
            }
        }
    }

    private String getFormatContent(UserSmsSendVO sendVO, String msgTemplate) {
        if (msgTemplate.contains(Constants.MSG_VAR_USERNAME)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_USERNAME, nullToEmpty(sendVO.getUsername()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_COMPANY)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_COMPANY, nullToEmpty(sendVO.getCompanyName()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_JOB_NAME)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_JOB_NAME, nullToEmpty(sendVO.getJobName()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_EXPIRE_DATE)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_EXPIRE_DATE, nullToEmpty(DateUtil.format(sendVO.getExpireTime(), "yyyy-MM-dd")));
        }
        return msgTemplate;
    }

    //如果字符串是null，返回空串
    private String nullToEmpty(String str) {
        if (str == null) {
            return "";
        }
        return str;
    }

    /**
     * 发送证书过期提醒信息, 当天9点发送
     */
    @Scheduled(cron = "0 0 9 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void sendMemberCertExpiredMessage() {
        log.info("===================进入发送证书过期提醒信息任务=================");
        //保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        try {
            log.info("===================开启发送证书过期提醒信息任务=================");
            SystemMessageTypeEnum messageTypeEnum = SystemMessageTypeEnum.MEMBER_CERT_EXPIRED;
            //获取定时任务配置信息
            List<ZpMessageConfig> configs = messageService.getSendByMsgType(Arrays.asList(6, 7));
            for (ZpMessageConfig config : configs) {
                TkChamber chamber = chamberMapper.selectByPrimaryKey(config.getShId());
                if (chamber == null || chamber.getDeleted() == 1 || !chamber.getCooperateStatus()) {
                    continue;
                }
                List<ZpCert> certList = certService.getNeedNoticeCert(config.getShId(), config.getMsgType() == 6 ? 1 : 2);
                if (certList.isEmpty()) {
                    continue;
                }
                String msgTemplate = config.getMsgTemplate();
                certList.forEach(e -> {
                    Date expireTime = DateUtils.addDay(new Date(), e.getNoticeRuleDay());
                    //获取当前要通知的证书
                    List<ZpMemberCert> memberCerts = certService.getExpiredCert(Collections.singletonList(e.getId()), expireTime);
                    List<XhyUserMessage> messageList = 
                    // 设置证书id为linkId
                    memberCerts.stream().map(m -> {
                        XhyUserMessage message = new XhyUserMessage();
                        message.setType(messageTypeEnum.getType());
                        message.setShId(config.getShId());
                        message.setId(SequenceUtils.getLongSequence());
                        message.setLinkId(m.getId());
                        message.setTitle(messageTypeEnum.getTitle());
                        message.setUserId(m.getUserId());
                        message.setSmsContent(getFormatContent(m, msgTemplate, e));
                        return message;
                    }).collect(Collectors.toList());
                    messageService.batchInsert(messageList);
                    subscribeTemplateService.batchPush(config.getShId(), messageTypeEnum.getType(), messageList, config.getSendType());
                });
            }
        } catch (Exception e) {
            log.error("发送证书过期提醒信息:{}", CommonUtil.getStackTraceString(e));
        }
    }

    private String getFormatContent(ZpMemberCert mc, String msgTemplate, ZpCert cert) {
        if (msgTemplate.contains(Constants.MSG_VAR_SUBJECT_NAME)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_SUBJECT_NAME, nullToEmpty(cert.getType() == 1 ? mc.getCompanyName() : mc.getUsername()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_CERT)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_CERT, nullToEmpty(cert.getCertName()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_EXPIRE_DATE)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_EXPIRE_DATE, nullToEmpty(DateUtil.format(mc.getExpireTime(), "yyyy-MM-dd")));
        }
        return HtmlUtils.html2Text(msgTemplate);
    }

    /**
     * 发送活动通知消息，整点/15/30/45隔15分钟执行一次
     */
    @Scheduled(fixedDelay = 15 * 60000)
    public void sendActivityStartMessage() {
        log.info("===================进入发送活动通知消息=================");
        //保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        try {
            log.info("===================开启发送活动通知消息=================");
            Date now = DateUtil.beginOfSecond(new Date());
            //获取定时任务配置信息
            List<ZpMessageConfig> configs = messageService.getSendByMsgType(Collections.singletonList(5));
            List<XhyActivity> all = new ArrayList<>();
            Map<Integer, ZpMessageConfig> configMap = new HashMap<>();
            for (ZpMessageConfig config : configs) {
                if (StringUtils.isBlank(config.getMsgTemplate())) {
                    continue;
                }
                TkChamber chamber = chamberMapper.selectByPrimaryKey(config.getShId());
                if (chamber == null || chamber.getDeleted() == 1 || !chamber.getCooperateStatus()) {
                    continue;
                }
                configMap.put(config.getShId(), config);
                DateTime startTime = DateUtil.offsetHour(now, config.getMsgRuleDays());
                DateTime endTime = DateUtil.offsetSecond(startTime, 14 * 60 + 59);
                List<XhyActivity> activityList = activityService.getByStartTime(config.getShId(), startTime, endTime);
                all.addAll(activityList);
                log.info("============协会：{}，时段：{}-{}，活动总数：{}", config.getShId(), startTime, endTime, activityList.size());
            }
            if (all.isEmpty()) {
                return;
            }
            HashedWheelTimer timer = new HashedWheelTimer(500, TimeUnit.MILLISECONDS);
            CountDownLatch countDownLatch = new CountDownLatch(all.size());
            // 记录本轮最大延时时长：下面的有界等待按它封顶（本方法选出的活动都落在 ~15 分钟窗口内）
            AtomicLong maxDelaySeconds = new AtomicLong();
            all.forEach(e -> {
                ZpMessageConfig config = configMap.get(e.getShId());
                long delay = DateUtil.between(new Date(), e.getActivityStartTime(), DateUnit.SECOND) - config.getMsgRuleDays() * 60 * 60;
                maxDelaySeconds.accumulateAndGet(delay, Math::max);
                log.info("==============活动{}提醒延时时长：{}s", e.getId(), delay);
                timer.newTimeout((timeout -> {
                    log.info("==============执行延时任务，活动id：{}", e.getId());
                    List<XhySignUpUser> registeredList = signUpUserService.getRegisteredList(e.getShId(), e.getSuId());
                    List<Long> userIds = registeredList.stream().map(XhySignUpUser::getUserId).collect(Collectors.toList());
                    List<Long> memberIds = registeredList.stream().map(XhySignUpUser::getMemberId).filter(m -> m != null && m > 0).collect(Collectors.toList());
                    Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
                    List<XhyMember> memberList = memberService.getByIds(memberIds);
                    Map<Long, String> jobMap = memberList.stream().collect(Collectors.toMap(XhyMember::getId, XhyMember::getJobName));
                    //发送秘信
                    List<XhyUserMessage> messageList = registeredList.stream().map(m -> {
                        XhyUserMessage message = new XhyUserMessage();
                        message.setType(SystemMessageTypeEnum.ACTIVITY.getType());
                        message.setShId(config.getShId());
                        message.setId(SequenceUtils.getLongSequence());
                        message.setLinkId(e.getId().longValue());
                        String msgTemplate = getFormatContent(userMap, config.getMsgTemplate(), jobMap, m);
                        message.setTitle(HtmlUtils.html2Text(msgTemplate));
                        message.setUserId(m.getUserId());
                        message.setSmsContent(HtmlUtils.html2Text(msgTemplate));
                        return message;
                    }).collect(Collectors.toList());
                    messageService.batchInsert(messageList);
                    subscribeTemplateService.batchPush(config.getShId(), SystemMessageTypeEnum.ACTIVITY.getType(), messageList, config.getSendType());
                    countDownLatch.countDown();
                }), delay, TimeUnit.SECONDS);
            });
            // 等待延时任务执行完毕（有界等待：按本轮最大延时 + 60 秒封顶，避免某个延时任务卡死把调度线程占死）
            long waitSeconds = maxDelaySeconds.get() + 60;
            if (!countDownLatch.await(waitSeconds, TimeUnit.SECONDS)) {
                log.warn("=============活动定时通知等待超时（{}s），未完成任务将由 timer.stop() 取消", waitSeconds);
            }
            //停止时间片，释放资源
            Set<Timeout> timeoutSet = timer.stop();
            log.info("=============活动定时通知，未执行任务数量：{}", timeoutSet.size());
        } catch (Exception e) {
            log.error("发送活动通知消息异常：{}", CommonUtil.getStackTraceString(e));
        }
    }

    private String getFormatContent(Map<Long, XhyUser> userMap, String msgTemplate, Map<Long, String> jobMap, XhySignUpUser signUpUser) {
        XhyUser user = userMap.getOrDefault(signUpUser.getUserId(), new XhyUser());
        if (msgTemplate.contains(Constants.MSG_VAR_USERNAME)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_USERNAME, nullToEmpty(user.getUsername()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_COMPANY)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_COMPANY, nullToEmpty(user.getCompanyName()));
        }
        if (msgTemplate.contains(Constants.MSG_VAR_JOB_NAME)) {
            msgTemplate = msgTemplate.replace(Constants.MSG_VAR_JOB_NAME, nullToEmpty(jobMap.getOrDefault(signUpUser.getMemberId(), UserTypeEnum.GUEST_OTHER.getDesc())));
        }
        return msgTemplate;
    }

    /**
     * 组装 shIds 的 IN 片段。入参来自数据库配置里的协会 ID 集合，非前端输入，可安全使用。
     */
    private String buildShIdInClause(Collection<Integer> shIds) {
        return "(" + StringUtils.join(shIds, ",") + ")";
    }

    private boolean isAutoSmsEnabled(Integer shId) {
        if (shId == null) {
            return true;
        }
        XhyGlobalConfig globalConfig = chamberConfigService.getGlobalConfig(shId);
        return globalConfig == null || globalConfig.getAutoSmsEnabled() == null || globalConfig.getAutoSmsEnabled();
    }
}
