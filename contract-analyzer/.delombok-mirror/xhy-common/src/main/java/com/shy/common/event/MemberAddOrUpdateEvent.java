package com.shy.common.event;

import org.springframework.context.ApplicationEvent;
import java.util.Date;

/**
 * @author PC
 * 删除会员事件
 */
public class MemberAddOrUpdateEvent extends ApplicationEvent {
    private final Long memberId;
    private final Long userId;
    private final Integer shId;
    private final Boolean add;
    private final String oldJobName;
    private final Date joinTime;

    public MemberAddOrUpdateEvent(Long memberId, Long userId, Integer shId, Boolean isAdd, String oldJobName, Date joinTime) {
        super(memberId);
        this.memberId = memberId;
        this.userId = userId;
        this.shId = shId;
        this.add = isAdd;
        this.oldJobName = oldJobName;
        this.joinTime = joinTime;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Boolean getAdd() {
        return this.add;
    }

    public String getOldJobName() {
        return this.oldJobName;
    }

    public Date getJoinTime() {
        return this.joinTime;
    }
}
