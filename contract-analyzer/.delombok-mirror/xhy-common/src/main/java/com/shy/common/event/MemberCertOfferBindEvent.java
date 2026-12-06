package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 任职证书创建/更新后回写 xhy_member_offer.mc_id。
 */
public class MemberCertOfferBindEvent extends ApplicationEvent {
    private final Integer shId;
    private final Long offerId;
    private final Long mcId;

    public MemberCertOfferBindEvent(Integer shId, Long offerId, Long mcId) {
        super(mcId);
        this.shId = shId;
        this.offerId = offerId;
        this.mcId = mcId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public Long getMcId() {
        return this.mcId;
    }
}
