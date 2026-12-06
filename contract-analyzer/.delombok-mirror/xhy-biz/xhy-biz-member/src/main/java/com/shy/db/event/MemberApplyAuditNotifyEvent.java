package com.shy.db.event;

import com.shy.db.entity.XhyMemberApply;

/**
 * 入会审核结果通知事件（member 域内部事件，通过 / 拒绝共用）—— 审核写库提交后，
 * 由 MemberApplyAuditNotifyListener 异步通知申请人（或申请单位）。
 * <p>
 * 刻意**不实现** {@code InvokeAsync}：{@code EventConfig} 会把实现该接口的事件在「发布时」就丢线程池执行（即事务提交前），
 * 而本通知必须等审核事务提交后才发（否则审核回滚了也会通知）。因此用 POJO 事件 +
 * {@code @TransactionalEventListener(AFTER_COMMIT)} 表达"提交后"语义。
 */
public class MemberApplyAuditNotifyEvent {
    /**
     * 入会申请（监听器复用其 shId / opUser / subjectId / memberId 等字段）
     */
    private final XhyMemberApply apply;
    /**
     * 短信/通知模板类型（SmsTemplateEnum.getType()）
     */
    private final Integer smsType;
    /**
     * 驳回/说明原因（拒绝类通知使用；通过类通知传 null）
     */
    private final String reason;

    public MemberApplyAuditNotifyEvent(XhyMemberApply apply, Integer smsType) {
        this(apply, smsType, null);
    }

    public MemberApplyAuditNotifyEvent(XhyMemberApply apply, Integer smsType, String reason) {
        this.apply = apply;
        this.smsType = smsType;
        this.reason = reason;
    }

    /**
     * 入会申请（监听器复用其 shId / opUser / subjectId / memberId 等字段）
     */
    public XhyMemberApply getApply() {
        return this.apply;
    }

    /**
     * 短信/通知模板类型（SmsTemplateEnum.getType()）
     */
    public Integer getSmsType() {
        return this.smsType;
    }

    /**
     * 驳回/说明原因（拒绝类通知使用；通过类通知传 null）
     */
    public String getReason() {
        return this.reason;
    }
}
