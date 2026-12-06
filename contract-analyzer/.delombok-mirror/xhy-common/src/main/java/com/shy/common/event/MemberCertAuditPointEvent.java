package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 证书审核通过后加积分（由积分域监听）。
 */
public class MemberCertAuditPointEvent extends ApplicationEvent {
    private final Integer shId;
    private final Long userId;
    private final Long certId;

    public MemberCertAuditPointEvent(Integer shId, Long userId, Long certId) {
        super(certId);
        this.shId = shId;
        this.userId = userId;
        this.certId = certId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getCertId() {
        return this.certId;
    }
}
