package com.shy.db.event;

import com.shy.common.dto.MemberFullInfoDto;
import com.shy.db.entity.XhyMemberApply;

/**
 * 入会审核通过后边缘富数据补齐事件（member 域内部事件）—— 审核事务提交后，
 * 由 {@code MemberApplyPassEnrichListener} 的 {@code @Async + AFTER_COMMIT} 监听方法补齐
 * 登录绑定、拟任职候选。
 * <p>
 * 会费到期时间**不在**本事件内：它决定会员是否有效，已与「会员已创建 + 申请已通过」同事务落库。
 * 会员编号与会员证**也不在**本事件内：已统一移到「会员创建事务提交后」的链路执行
 * （{@code MemberEnrichAfterCreateListener}），以保证先出编号再发证。
 * <p>
 * 刻意**不实现** {@code InvokeAsync}：{@code EventConfig} 会把实现该接口的事件在「发布时」就丢线程池（即事务提交前），
 * 而这些补齐必须等审核事务提交后执行；放异步线程也避免了"afterCommit 阶段事务资源仍绑定"的写库隐患。
 */
public class MemberApplyPassEnrichEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 新建会员 ID
     */
    private final Long memberId;
    /**
     * 入会申请（登录绑定、拟任职候选用）
     */
    private final XhyMemberApply apply;
    /**
     * 申请表单答案（登录绑定取用户 id 用）
     */
    private final MemberFullInfoDto memberDetail;

    public MemberApplyPassEnrichEvent(Integer shId, Long memberId, XhyMemberApply apply, MemberFullInfoDto memberDetail) {
        this.shId = shId;
        this.memberId = memberId;
        this.apply = apply;
        this.memberDetail = memberDetail;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 新建会员 ID
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 入会申请（登录绑定、拟任职候选用）
     */
    public XhyMemberApply getApply() {
        return this.apply;
    }

    /**
     * 申请表单答案（登录绑定取用户 id 用）
     */
    public MemberFullInfoDto getMemberDetail() {
        return this.memberDetail;
    }
}
