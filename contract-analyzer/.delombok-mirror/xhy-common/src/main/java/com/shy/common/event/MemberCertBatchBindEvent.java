package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 批量发证后回写 xhy_member.mc_id。
 */
public class MemberCertBatchBindEvent extends ApplicationEvent {
    private final Integer shId;
    private final List<BindItem> binds;

    public MemberCertBatchBindEvent(Integer shId, List<BindItem> binds) {
        super(binds);
        this.shId = shId;
        this.binds = binds;
    }


    public static class BindItem {
        private Long memberId;
        private Long mcId;

        public Long getMemberId() {
            return this.memberId;
        }

        public Long getMcId() {
            return this.mcId;
        }

        public BindItem(final Long memberId, final Long mcId) {
            this.memberId = memberId;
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
