package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 会员绑定新默认会员证时，逻辑删除被替换的旧证书实例。
 */
public class MemberCertLogicDeleteEvent extends ApplicationEvent {
    private final Integer shId;
    private final Long mcId;

    public MemberCertLogicDeleteEvent(Integer shId, Long mcId) {
        super(mcId);
        this.shId = shId;
        this.mcId = mcId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMcId() {
        return this.mcId;
    }
}
