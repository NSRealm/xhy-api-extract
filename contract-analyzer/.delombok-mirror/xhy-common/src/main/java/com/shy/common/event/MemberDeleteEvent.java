package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * @author PC
 * 删除会员事件
 */
public class MemberDeleteEvent extends ApplicationEvent {

    private Long memberId;

    private Long userId;

    private Integer shId;

    public MemberDeleteEvent(Long memberId, Long userId, Integer shId) {
        super(memberId);
        this.memberId = memberId;
        this.userId = userId;
        this.shId = shId;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
