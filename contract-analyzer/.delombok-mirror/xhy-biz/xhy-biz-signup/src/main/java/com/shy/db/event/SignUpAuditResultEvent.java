package com.shy.db.event;

import com.shy.common.enums.SystemMessageTypeEnum;

/**
 * 报名审核结果通知事件（signup 域内部事件）—— 审核写库提交后，由 {@code SignUpAsyncListener} 异步推送给报名人。
 * <p>
 * 推送属外部副作用：放到事务提交后异步执行，推送失败只记日志、不影响审核结果。
 * 沿用域内 {@code PayNotifyEvent} 的 POJO 事件风格（不继承 {@code ApplicationEvent}，无需无意义的 source 参数）。
 */
public class SignUpAuditResultEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 收件人（报名人）userId
     */
    private final Long userId;
    /**
     * 报名主体 ID（活动/培训/展会/考试等）
     */
    private final Long subjectId;
    /**
     * 通知类型（按报名类型区分审核通过 / 未通过）
     */
    private final SystemMessageTypeEnum messageType;
    /**
     * 报名标题（消息模板变量：活动名称）
     */
    private final String activityName;
    /**
     * 审核结果文案（消息模板变量：已通过 / 未通过）
     */
    private final String auditResult;

    public SignUpAuditResultEvent(Integer shId, Long userId, Long subjectId, SystemMessageTypeEnum messageType, String activityName, String auditResult) {
        this.shId = shId;
        this.userId = userId;
        this.subjectId = subjectId;
        this.messageType = messageType;
        this.activityName = activityName;
        this.auditResult = auditResult;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 收件人（报名人）userId
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 报名主体 ID（活动/培训/展会/考试等）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 通知类型（按报名类型区分审核通过 / 未通过）
     */
    public SystemMessageTypeEnum getMessageType() {
        return this.messageType;
    }

    /**
     * 报名标题（消息模板变量：活动名称）
     */
    public String getActivityName() {
        return this.activityName;
    }

    /**
     * 审核结果文案（消息模板变量：已通过 / 未通过）
     */
    public String getAuditResult() {
        return this.auditResult;
    }
}
