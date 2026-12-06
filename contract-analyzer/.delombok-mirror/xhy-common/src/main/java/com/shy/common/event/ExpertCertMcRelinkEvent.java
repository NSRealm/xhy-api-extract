package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 默认专家证书模板变更后，将已有证书实例关联到专家主体。
 */
public class ExpertCertMcRelinkEvent extends ApplicationEvent {
    private final Integer shId;
    private final List<McUserLink> links;

    public ExpertCertMcRelinkEvent(Integer shId, List<McUserLink> links) {
        super(links);
        this.shId = shId;
        this.links = links;
    }


    public static class McUserLink {
        private Long userId;
        private Long mcId;

        public Long getUserId() {
            return this.userId;
        }

        public Long getMcId() {
            return this.mcId;
        }

        public McUserLink(final Long userId, final Long mcId) {
            this.userId = userId;
            this.mcId = mcId;
        }
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<McUserLink> getLinks() {
        return this.links;
    }
}
