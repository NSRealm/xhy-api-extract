package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 证书批量通知收件人（由 xhy-db 消息域监听并发送站内信/订阅消息）。
 */
public class MemberCertBatchNoticeEvent extends ApplicationEvent {
    private final Integer shId;
    private final List<Long> memberCertIds;

    public MemberCertBatchNoticeEvent(Integer shId, List<Long> memberCertIds) {
        super(memberCertIds);
        this.shId = shId;
        this.memberCertIds = memberCertIds;
    }

    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getMemberCertIds() {
        return this.memberCertIds;
    }
}
