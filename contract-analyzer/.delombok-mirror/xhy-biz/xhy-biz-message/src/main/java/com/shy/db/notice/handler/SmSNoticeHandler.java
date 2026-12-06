package com.shy.db.notice.handler;

import com.shy.common.bo.ChamberBo;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SmsSendSourceEnum;
import com.shy.common.entity.ZpSmsRecordForSend;
import com.shy.db.entity.TkChamber;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.NoticeHandler;
import com.shy.db.notice.NoticeParam;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.SmsService;
import org.springframework.beans.BeanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author lxl
 * @Description 短信通知
 * @createTime 2023年10月17日 12:22:00
 */
@Component
public class SmSNoticeHandler implements NoticeHandler {

    @Autowired
    private SmsService smsService;

    @Override
    public Integer notice(NoticeParam param) {
        SystemMessageTypeEnum messageType = param.getMessageType();
        if (messageType == null || ReceiptSendTypeEnum.WX.getId().equals(param.getSendType()) || param.getUser() == null) {
            return -2;
        }
        String content = genSendContent(param);
        return sendSms(content, param.getUser(), messageType, param.getChamber(), param.getSmsSendSource());
    }

    /**
     * 短信通道不注入 URL：#{link} 置空，空内容使用无链接兜底。
     * 不改共享 VarReplaceBo.link，避免同一通知链上的邮件通道丢失链接。
     */
    @Override
    public String genSendContent(NoticeParam param) {
        SystemMessageTypeEnum messageType = param.getMessageType();
        if (messageType == null) {
            return null;
        }
        VarReplaceBo varReplaceBo = param.getVarReplaceBo();
        String originalLink = varReplaceBo.getLink();
        varReplaceBo.setLink("");
        try {
            if (StringUtils.isBlank(varReplaceBo.getContent())) {
                varReplaceBo.setContent(messageType.getSmsContent());
            }
            String content = varReplaceBo.formatContent();
            if (content != null) {
                content = content.replace(Constants.MSG_VAR_SKIP_LINK, "");
            }
            if (StringUtils.isBlank(content)) {
                content = "您有新消息，请进入小程序查看处理";
            }
            return Constants.SMS_SIGN.equals(param.getChamber().getSmsSign())
                    ? content + " <" + param.getChamber().getName() + ">"
                    : content;
        } finally {
            varReplaceBo.setLink(originalLink);
        }
    }

    private Integer sendSms(String content, XhyUser user, SystemMessageTypeEnum messageType, ChamberBo chamber, SmsSendSourceEnum source) {
        String chamberName = chamber.getName();
        ZpSmsRecordForSend record = ZpSmsRecordForSend.builder()
                .chamberName(chamberName)
                .shId(chamber.getId())
                .type(messageType.getSmsEnum() != null ? messageType.getSmsEnum().getType() : null)
                .mobile(user.getMobile())
                .userId(user.getId())
                .content(content)
                .smsSign(chamber.getSmsSign())
                .build();
        if (source == null) {
            source = SmsSendSourceEnum.AUTO;
        }
        Integer result = smsService.sendMessageSingle(record, toChamber(chamber), source);
        return result == 1 ? 3 : -1;
    }

    private TkChamber toChamber(ChamberBo chamberBo) {
        TkChamber chamber = new TkChamber();
        BeanUtils.copyProperties(chamberBo, chamber);
        return chamber;
    }

    @Override
    public Integer sortOrder() {
        return 3;
    }
}
