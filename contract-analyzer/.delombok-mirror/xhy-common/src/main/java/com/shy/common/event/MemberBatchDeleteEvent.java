package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

import java.util.List;

/**
 * @author PC
 * 批量删除会员事件
 */
public class MemberBatchDeleteEvent extends ApplicationEvent {

    private List<Long> memberIds;

    private List<Long> userIds;

    private Integer shId;

    public MemberBatchDeleteEvent(List<Long> memberIds, List<Long> userIds, Integer shId) {
        super(memberIds);
        this.memberIds = memberIds;
        this.userIds = userIds;
        this.shId = shId;
    }

    public MemberBatchDeleteEvent(List<Long> memberIds, Integer shId) {
        super(memberIds);
        this.memberIds = memberIds;
        this.shId = shId;
    }

    public List<Long> getUserIds() {
        return userIds;
    }

    public void setUserIds(List<Long> userIds) {
        this.userIds = userIds;
    }

    public List<Long> getMemberIds() {
        return memberIds;
    }

    public void setMemberIds(List<Long> memberIds) {
        this.memberIds = memberIds;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }
}
