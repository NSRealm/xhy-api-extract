package com.shy.common.event;

import com.shy.common.enums.UserPointEnum;

/**
 * 业务动作触发的自动加积分事件（发布方只依赖事件，不依赖积分服务）。
 * <p>
 * 由 {@code UserPointAutoGrantListener} 在事务提交后异步消费，转调 point 域的
 * {@code UserPointAutoGrantService#addUserPoint}（异步方法，语义仍是「发出即返回」）。
 * 存在的意义（#4049 环治理）：发布方原先直接注入积分服务，把「会员 → 积分 → 专家/证书 → 会员」
 * 拉成装配环；改成事件后依赖方向单向，且加分动作改到事务提交后执行 —— 登录事务回滚时不再产生积分。
 */
public class UserPointAutoGrantEvent {
    /**
     * 协会（租户）ID
     */
    private final Integer shId;
    /**
     * 会员 ID，无会籍时为 null（由积分服务按规则解析）
     */
    private final Long memberId;
    /**
     * 用户 ID
     */
    private final Long userId;
    /**
     * 业务主体 ID（登录场景为 yyyyMMdd，用于按天去重）
     */
    private final Long subjectId;
    /**
     * 积分类型（决定取哪条积分规则）
     */
    private final UserPointEnum pointEnum;

    public UserPointAutoGrantEvent(Integer shId, Long memberId, Long userId, Long subjectId, UserPointEnum pointEnum) {
        this.shId = shId;
        this.memberId = memberId;
        this.userId = userId;
        this.subjectId = subjectId;
        this.pointEnum = pointEnum;
    }

    /**
     * 协会（租户）ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 会员 ID，无会籍时为 null（由积分服务按规则解析）
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 用户 ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 业务主体 ID（登录场景为 yyyyMMdd，用于按天去重）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 积分类型（决定取哪条积分规则）
     */
    public UserPointEnum getPointEnum() {
        return this.pointEnum;
    }
}
