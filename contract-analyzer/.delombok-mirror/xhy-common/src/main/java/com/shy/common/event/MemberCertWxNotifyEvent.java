package com.shy.common.event;

import com.shy.common.enums.SystemMessageTypeEnum;
import org.springframework.context.ApplicationEvent;

/**
 * 证书相关微信模板通知（由消息域监听并发送）。
 */
public class MemberCertWxNotifyEvent extends ApplicationEvent {
    private final Integer shId;
    private final Long userId;
    private final Long linkId;
    private final SystemMessageTypeEnum messageType;
    private final String rejectReason;

    public MemberCertWxNotifyEvent(Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, String rejectReason) {
        super(linkId);
        this.shId = shId;
        this.userId = userId;
        this.linkId = linkId;
        this.messageType = messageType;
        this.rejectReason = rejectReason;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getLinkId() {
        return this.linkId;
    }

    public SystemMessageTypeEnum getMessageType() {
        return this.messageType;
    }

    public String getRejectReason() {
        return this.rejectReason;
    }
}
