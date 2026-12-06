package com.shy.db.service.impl;

import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.ActivityResourceMsgBo;
import com.shy.common.bo.ChamberBo;
import com.shy.common.bo.LoginBo;
import com.shy.common.bo.UserBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.enums.WxMpTemplateShortIdEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.MsgVarFormatUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyUserMessageMapper;
import com.shy.db.entity.TkSubscribeTemplate;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.entity.ZpReceiptMessage;
import com.shy.db.enums.ReceiptMessageParamEnum;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.NoticeParam;
import com.shy.db.notice.NoticeResult;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.notice.handler.CompositeNoticeHandler;
import com.shy.db.service.ShortLinkService;
import com.shy.db.service.SubscribeTemplateConfigService;
import com.shy.db.service.SubscribeTemplateService;
import com.shy.db.service.UserService;
import com.shy.db.spi.chamber.ChamberReadSpi;
import com.shy.db.spi.login.LoginReadSpi;
import com.shy.db.spi.member.MemberUserSpi;
import com.shy.db.spi.wx.WxOpenReadSpi;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/11
 */
@Service
public class SubscribeTemplateServiceImpl implements SubscribeTemplateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SubscribeTemplateServiceImpl.class);
    /**
     * 批量循环中单条发送抛异常时的落库状态，与短信发送失败的 -1 同义
     */
    private static final int NOTICE_SEND_FAIL_STATUS = -1;
    @Autowired
    private XhyUserMessageMapper userMessageMapper;
    @Autowired
    private CompositeNoticeHandler compositeNoticeHandler;
    @Autowired
    private ShortLinkService shortLinkService;
    @Autowired
    private UserService userService;
    @Autowired
    private LoginReadSpi loginReadSpi;
    @Autowired
    private ChamberReadSpi chamberReadSpi;
    @Autowired
    private WxOpenReadSpi wxOpenReadSpi;
    @Autowired
    private SubscribeTemplateConfigService subscribeTemplateConfigService;
    // 资源标题/变量解析经 SPI 注册分发（List 遍历，缺失实现安全降级），不再单例强依赖活动域
    @Autowired
    private ReceiptResourceVarResolver receiptResourceVarResolver;
    @Autowired
    private MemberUserSpi memberUserSpi;

    @Override
    @Async
    public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
        return push(shId, userId, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
    }

    @Override
    @Async
    public CompletableFuture<NoticeResult> push(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source) {
        NoticeResult result = new NoticeResult();
        XhyUser user = userService.getById(userId);
        if (user == null) {
            log.info("=====秘信发送失败，userId：{}", userId);
            result.setSuccess(false);
            return CompletableFuture.completedFuture(result);
        }
        return push(shId, user, linkId, messageType, varReplaceBo, sendType, source);
    }

    public CompletableFuture<NoticeResult> push(Integer shId, XhyUser user, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType) {
        return push(shId, user, linkId, messageType, varReplaceBo, sendType, SmsSendSourceEnum.AUTO);
    }

    public CompletableFuture<NoticeResult> push(Integer shId, XhyUser user, Long linkId, SystemMessageTypeEnum messageType, VarReplaceBo varReplaceBo, ReceiptSendTypeEnum sendType, SmsSendSourceEnum source) {
        NoticeResult result = new NoticeResult();
        ChamberBo chamber = chamberReadSpi.getById(shId);
        // 获取服务号信息
        String mpAppId = wxOpenReadSpi.getMpAppIdByShId(shId, 2);
        String mpOpenId = null;
        String mpTemplateId = null;
        LoginBo login = loginReadSpi.getByUserId(user.getId());
        String openId = login != null ? login.getWxOpenId() : null;
        if (CommonUtil.isNotBlank(mpAppId) && CommonUtil.isNotBlank(openId) && CommonUtil.isNotBlank(login.getUnionId())) {
            mpOpenId = wxOpenReadSpi.getMpOpenIdByUnionId(login.getUnionId(), mpAppId);
            mpTemplateId = wxOpenReadSpi.getMpTemplateId(mpAppId, WxMpTemplateShortIdEnum.MSG_SEND_NOTICE.getTitle());
        }
        TkSubscribeTemplate template = getTemplateIdByScenarioId(shId, 3);
        Integer sendTypeId = sendType != null ? sendType.getId() : ReceiptSendTypeEnum.ALL.getId();
        String defaultLink = resolveNoticeLink(shId, sendTypeId);
        if (varReplaceBo == null) {
            varReplaceBo = VarReplaceBo.builder().chamberName(chamber.getName()).link(defaultLink).build();
        }
        varReplaceBo.setLink(defaultLink);
        NoticeParam param = NoticeParam.builder().chamber(chamber).user(user).messageType(messageType).id(linkId).mpOpenId(mpOpenId).mpAppId(mpAppId).mpTemplateId(mpTemplateId).sendType(sendType != null ? sendType.getId() : ReceiptSendTypeEnum.ALL.getId()).smsSendSource(source != null ? source : SmsSendSourceEnum.AUTO).subscribeTemplate(template).varReplaceBo(varReplaceBo).openId(openId).build();
        Integer status = compositeNoticeHandler.notice(param);
        Long messageId = null;
        if (messageType != null) {
            messageId = SequenceUtils.getLongSequence();
            XhyUserMessage message = new XhyUserMessage();
            message.setId(messageId);
            message.setUserId(user.getId());
            message.setShId(shId);
            message.setType(messageType.getType());
            message.setSubStatus(status);
            message.setTitle(StrUtil.isNotBlank(messageType.getTitle()) ? varReplaceBo.formatContent(messageType.getTitle()) : varReplaceBo.formatContent());
            message.setLinkId(linkId);
            if (varReplaceBo.getParams() != null) {
                message.setParams(varReplaceBo.getParams());
            }
            userMessageMapper.insertSelective(message);
        }
        result.setMessageId(messageId);
        result.setSuccess(status > 0);
        return CompletableFuture.completedFuture(result);
    }

    @Override
    public TkSubscribeTemplate getTemplateIdByScenarioId(Integer shId, Integer scenarioId) {
        return subscribeTemplateConfigService.getTemplateIdByScenarioId(shId, scenarioId);
    }

    @Override
    @Async("noticeTaskExecutor")
    public void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType) {
        batchPush(shId, messageType, messages, sendType, null, null, SmsSendSourceEnum.AUTO);
    }

    @Override
    @Async("noticeTaskExecutor")
    public void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType, Map<Long, XhyUser> userMap) {
        batchPush(shId, messageType, messages, sendType, userMap, null, SmsSendSourceEnum.AUTO);
    }

    @Override
    @Async("noticeTaskExecutor")
    public void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType, Map<Long, XhyUser> userMap, ZpReceiptMessage receiptMessage) {
        batchPush(shId, messageType, messages, sendType, userMap, receiptMessage, SmsSendSourceEnum.AUTO);
    }

    @Override
    @Async("noticeTaskExecutor")
    public void batchPush(Integer shId, Integer messageType, List<XhyUserMessage> messages, Integer sendType, Map<Long, XhyUser> userMap, ZpReceiptMessage receiptMessage, SmsSendSourceEnum source) {
        if (source == null) {
            source = SmsSendSourceEnum.AUTO;
        }
        TkSubscribeTemplate template = getTemplateIdByScenarioId(shId, 3);
        ChamberBo chamber = chamberReadSpi.getById(shId);
        List<Long> userIds = messages.stream().map(XhyUserMessage::getUserId).collect(Collectors.toList());
        //同样由于异步事务的原因，这里查询可能查不到user数据，所以需要从调用方传入
        if (userMap == null) {
            userMap = userService.getByIds(userIds);
        }
        String mpAppId = wxOpenReadSpi.getMpAppIdByShId(shId, 2);
        Map<Long, String> mpOpenMap = new HashMap<>(0);
        String mpTemplateId = null;
        if (CommonUtil.isNotBlank(mpAppId)) {
            mpOpenMap = wxOpenReadSpi.getMpOpenIdByUserIds(shId, userIds, mpAppId);
            mpTemplateId = wxOpenReadSpi.getMpTemplateId(mpAppId, WxMpTemplateShortIdEnum.MSG_SEND_NOTICE.getTitle());
        }
        Map<Long, LoginBo> loginMap = loginReadSpi.getByUserIds(shId, userIds);
        if (loginMap == null) {
            loginMap = new HashMap<>(0);
        }
        SystemMessageTypeEnum systemMessageTypeEnum = SystemMessageTypeEnum.getByType(messageType);
        String defaultLink = resolveNoticeLink(shId, sendType);
        String activityName = resolveActivityName(shId, receiptMessage);
        boolean needResourceVars = needResourceVarReplace(receiptMessage, messages);
        boolean needMemberVars = needMemberVarReplace(messages);
        Map<Long, ActivityResourceMsgBo> resourceVarMap = needResourceVars ? resolveResourceVarMap(shId, receiptMessage) : Collections.emptyMap();
        Map<Long, UserBo> memberUserMap = needMemberVars ? memberUserSpi.getByIds(userIds) : Collections.emptyMap();
        for (XhyUserMessage msg : messages) {
            try {
                XhyUser user = userMap.get(msg.getUserId());
                String mpOpenId = mpOpenMap.get(msg.getUserId());
                UserBo userBo = memberUserMap.getOrDefault(msg.getUserId(), new UserBo());
                ActivityResourceMsgBo resourceVar = resourceVarMap.getOrDefault(msg.getUserId(), new ActivityResourceMsgBo());
                VarReplaceBo replaceBo = 
                // 每条消息自己的变量（如详情页 webUrl）：push 由调用方传 varReplaceBo 带下来，批量路径只能从消息行上取
                VarReplaceBo.builder().chamberName(chamber == null ? null : chamber.getName()).link(defaultLink).activityName(activityName).content(msg.getSmsContent()).username(userBo.getUsername()).companyName(userBo.getCompanyName()).jobName(MsgVarFormatUtil.firstJobName(userBo.getJobName())).tableName(resourceVar.getTableName()).groupNo(resourceVar.getGroupNo()).params(msg.getParams()).build();
                NoticeParam param = NoticeParam.builder().openId(Optional.ofNullable(loginMap.get(msg.getUserId())).map(LoginBo::getWxOpenId).orElse(null)).user(user).mpAppId(mpAppId).mpOpenId(mpOpenId).mpTemplateId(mpTemplateId).subscribeTemplate(template).sendType(sendType).smsSendSource(source).chamber(chamber).varReplaceBo(replaceBo).messageType(systemMessageTypeEnum).id(msg.getLinkId()).build();
                Integer status = compositeNoticeHandler.notice(param);
                msg.setSubStatus(status);
            } catch (Exception e) {
                // 单条失败不能中断整批：循环中断后本批剩余消息既发不出去、也会跳过循环后的落库，等于整批都丢了记录。
                // 这里只把该条标记为发送失败（与短信发送失败的 -1 同义），继续处理后面的消息。
                log.error("批量通知单条发送失败，shId：{}，userId：{}，messageType：{}", shId, msg.getUserId(), systemMessageTypeEnum, e);
                msg.setSubStatus(NOTICE_SEND_FAIL_STATUS);
            }
        }
        //此方法异步调用，如果是在调用处批量写入message，可能执行到这里，调用处的事务还未提交，所以在这种情况下，干脆直接发送完成后写入message
        //在调用处不写入id，用来判断update/insert
        if (!messages.isEmpty()) {
            if (messages.get(0).getId() != null) {
                userMessageMapper.batchUpdateSelective(messages);
            } else {
                messages.forEach(e -> e.setId(SequenceUtils.getLongSequence()));
                userMessageMapper.batchInsertSelectiveWithoutGeneratedKeys(messages);
            }
        }
    }

    /**
     * 纯短信不生成微信 URL Link，避免短信正文被运营商拦截。
     */
    private String resolveNoticeLink(Integer shId, Integer sendType) {
        if (ReceiptSendTypeEnum.SMS.getId().equals(sendType)) {
            return "";
        }
        return shortLinkService.getDefaultLink(shId);
    }

    private String resolveActivityName(Integer shId, ZpReceiptMessage receiptMessage) {
        if (receiptMessage == null || receiptMessage.getParamId() == null || StringUtils.isBlank(receiptMessage.getParamCode())) {
            return null;
        }
        int paramId = receiptMessage.getParamId().intValue();
        // 按 paramCode 经注册分发解析标题（贡献者为空时安全返回 null）
        return receiptResourceVarResolver.resolveTitle(shId, receiptMessage.getParamCode(), paramId);
    }

    private boolean needResourceVarReplace(ZpReceiptMessage receiptMessage, List<XhyUserMessage> messages) {
        if (!isResourceNoticeScene(receiptMessage)) {
            return false;
        }
        return anySmsContentContains(messages, Constants.MSG_VAR_RESOURCE_TABLE_NAME) || anySmsContentContains(messages, Constants.MSG_VAR_RESOURCE_GROUP_NO);
    }

    private boolean needMemberVarReplace(List<XhyUserMessage> messages) {
        return anySmsContentContains(messages, Constants.MSG_VAR_USERNAME) || anySmsContentContains(messages, Constants.MSG_VAR_COMPANY) || anySmsContentContains(messages, Constants.MSG_VAR_JOB_NAME);
    }

    private boolean isResourceNoticeScene(ZpReceiptMessage receiptMessage) {
        if (receiptMessage == null || StringUtils.isBlank(receiptMessage.getParamCode())) {
            return false;
        }
        return ReceiptMessageParamEnum.ACTIVITY_RESOURCE.getCode().equalsIgnoreCase(receiptMessage.getParamCode()) || ReceiptMessageParamEnum.MEETING_SEAT.getCode().equalsIgnoreCase(receiptMessage.getParamCode());
    }

    private boolean anySmsContentContains(List<XhyUserMessage> messages, String placeholder) {
        return messages.stream().map(XhyUserMessage::getSmsContent).filter(StringUtils::isNotBlank).anyMatch(content -> content.contains(placeholder));
    }

    private Map<Long, ActivityResourceMsgBo> resolveResourceVarMap(Integer shId, ZpReceiptMessage receiptMessage) {
        if (receiptMessage == null || receiptMessage.getParamId() == null || StringUtils.isBlank(receiptMessage.getParamCode())) {
            return Collections.emptyMap();
        }
        int paramId = receiptMessage.getParamId().intValue();
        // 按 paramCode 经注册分发解析变量列表（贡献者为空时返回空集合）
        List<ActivityResourceMsgBo> resourceVars = receiptResourceVarResolver.resolveVarList(shId, receiptMessage.getParamCode(), paramId);
        if (resourceVars.isEmpty()) {
            return Collections.emptyMap();
        }
        return resourceVars.stream().collect(Collectors.toMap(ActivityResourceMsgBo::getUserId, e -> e, (a, b) -> a));
    }

    @Override
    public List<TkSubscribeTemplate> getByShId(Integer shId) {
        return subscribeTemplateConfigService.getByShId(shId);
    }

    @Override
    public void submit(List<TkSubscribeTemplate> templates) {
        subscribeTemplateConfigService.submit(templates);
    }
}
