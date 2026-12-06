package com.shy.db.service;

import com.shy.db.dto.MemberApplyAuditDto;
import com.shy.db.entity.XhyMemberApply;

import java.util.List;

/**
 * 入会申请审核服务 — 处理申请审核流程（拒绝、通过、忽略、关闭、撤回）及审核通过后的会员创建
 *
 * @author : lxl
 * @since : 2020/8/6
 */
public interface UserApplyAuditService {

    /**
     * 拒绝申请
     */
    void refuse(Integer shId, String reason, Long applyId);

    /**
     * 忽略申请
     */
    void ignore(Long applyId);

    /**
     * 管理端忽略申请：按 applyId + shId 校验归属。
     */
    void ignore(Long applyId, Integer shId);

    /**
     * 审核通过，创建会员/任职
     */
    void userGetPass(XhyMemberApply apply);

    /**
     * 审核入口（含流程审核和非流程审核分支）
     */
    void audit(MemberApplyAuditDto applyDto, Long userId, Integer shId);

    /**
     * 支付后自动审核
     */
    void autoAudit(Integer shId, Integer payId);

    /**
     * 批量再次发送入会缴费通知
     */
    void batchResendPayNotice(Integer shId, List<Long> applyIds, Long userId);

    /**
     * 关闭申请
     */
    void closeApply(Long id, Integer shId);

    /**
     * 撤回申请，终止流程
     */
    void revokeApply(Long applyId, Long userId);

    Long getApplyFormId(XhyMemberApply apply);

    void setApplySubject(XhyMemberApply apply);

    /**
     * 审核通过后（事务提交后）创建会员并回填会费/有效期。
     * <p>
     * 由 {@link MemberApplyCreateService#ensureMemberCreated} 调用（幂等入口），
     * 使用申请上已占位的 {@code member_id} 插入会员，重复调用不会产生第二个会员。
     * 本方法自身是一个独立事务（含会员插入 + 会费/有效期），失败可整体重试。
     *
     * @return 会员 id；申请不存在或未占位时返回 null
     */
    Long createMemberAfterApprove(Integer shId, Long applyId);
}
