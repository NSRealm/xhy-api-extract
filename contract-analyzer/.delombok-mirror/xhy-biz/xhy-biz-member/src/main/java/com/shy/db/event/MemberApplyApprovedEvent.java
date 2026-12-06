package com.shy.db.event;

/**
 * 入会/任职申请「审核通过」事件（member 域内部事件）—— 审核事务提交后，
 * 由 {@code MemberApplyApprovedListener} 的 {@code @Async + AFTER_COMMIT} 监听方法消费，
 * 完成会员创建 + 会费/有效期回填（这两件事随后构成一个独立事务）。
 * <p>
 * 为什么把建会员移到提交后（设计说明书 v2 §4）：会员创建 + 会费回填原先与「审核决定 + 流程推进 + 抄送」
 * 挤在同一个事务里，跨 12 张表持锁到 commit；拆开后审核决定先提交，建会员可重跑、可重试、可对账。
 * <p>
 * 幂等靠「{@code xhy_member_apply.member_id} 为空才建」+「建会员与写 member_id 在同一事务」保证：
 * 整体回滚时 member_id 仍为空，重试自然重来；已写入即视为已建，重试直接跳过。
 * <p>
 * 刻意**不实现** {@code InvokeAsync}：那样会被 {@code EventConfig} 在「发布时」就丢线程池（即提交前）。
 */
public class MemberApplyApprovedEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 入会/任职申请 ID
     */
    private final Long applyId;

    public MemberApplyApprovedEvent(Integer shId, Long applyId) {
        this.shId = shId;
        this.applyId = applyId;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 入会/任职申请 ID
     */
    public Long getApplyId() {
        return this.applyId;
    }
}
