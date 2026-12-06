package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 默认会员/任职证书模板变更后，将已有证书实例关联到会员主体。
 * memberType 与 {@code MemberTypeEnum#getMemberType()} 一致：1 个人、2 单位、4 任职。
 */
public class MemberCertMcRelinkEvent extends ApplicationEvent {
    private final Integer shId;
    private final int memberType;
    private final List<McLink> links;

    public MemberCertMcRelinkEvent(Integer shId, int memberType, List<McLink> links) {
        super(links);
        this.shId = shId;
        this.memberType = memberType;
        this.links = links;
    }


    public static class McLink {
        private Long userId;
        private Long companyId;
        private Long mcId;

        public Long getUserId() {
            return this.userId;
        }

        public Long getCompanyId() {
            return this.companyId;
        }

        public Long getMcId() {
            return this.mcId;
        }

        public McLink(final Long userId, final Long companyId, final Long mcId) {
            this.userId = userId;
            this.companyId = companyId;
            this.mcId = mcId;
        }
    }

    public Integer getShId() {
        return this.shId;
    }

    public int getMemberType() {
        return this.memberType;
    }

    public List<McLink> getLinks() {
        return this.links;
    }
}
