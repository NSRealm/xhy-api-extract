package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 批量发证后回写 xhy_member_offer.mc_id。
 */
public class MemberCertOfferBatchBindEvent extends ApplicationEvent {
    private final Integer shId;
    private final List<BindItem> binds;

    public MemberCertOfferBatchBindEvent(Integer shId, List<BindItem> binds) {
        super(binds);
        this.shId = shId;
        this.binds = binds;
    }


    public static class BindItem {
        private Long offerId;
        private Long mcId;

        public Long getOfferId() {
            return this.offerId;
        }

        public Long getMcId() {
            return this.mcId;
        }

        public BindItem(final Long offerId, final Long mcId) {
            this.offerId = offerId;
            this.mcId = mcId;
        }
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<BindItem> getBinds() {
        return this.binds;
    }
}
