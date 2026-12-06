package com.shy.db.util;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.TokenUtils;
import com.shy.db.entity.XhyMemberApply;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 分支机构管理员的机构范围校验（member 域统一入口）。
 *
 * <p>口径（task4160）：{@code adminBranch = 0} 为总会/不限，全部放行；{@code adminBranch > 0} 为分会管理员，
 * 只能命中本机构的 {@code branch_id}，跨机构直接抛 {@link NoAuthorityException}——读、写同一口径，
 * 不做"静默把 branchId 改成本机构"的降级。二者只差在"没传机构"：
 * 读接口未传按本机构查（{@link #scopeBranch}），写接口必须显式是本机构（{@link #assertBranch}）。</p>
 *
 * <p>取不到登录态（定时任务、@Async 线程、跨服务内部调用）按总会处理，避免把系统内调用误拦。</p>
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
@Component
public class MemberBranchScopeGuard {

    /** 总会身份的分支机构 id */
    private static final int HQ_BRANCH_ID = 0;

    @Resource
    private TokenUtils tokenUtils;

    /**
     * 当前登录身份的分会 id：0 = 总会/不限；取不到登录态也按 0（不限制）。
     */
    public int currentAdminBranch() {
        try {
            XhyPrincipal principal = tokenUtils.getPrincipal();
            if (principal == null) {
                return HQ_BRANCH_ID;
            }
            return Math.max(principal.getAdminBranch(), HQ_BRANCH_ID);
        } catch (Exception e) {
            // 无请求上下文（异步/定时）时 ThreadLocal 取不到主体，按总会放行
            return HQ_BRANCH_ID;
        }
    }

    /**
     * 是否总会身份（不限机构）。
     */
    public boolean isHeadquarters() {
        return currentAdminBranch() <= HQ_BRANCH_ID;
    }

    /**
     * 读接口的机构收口：总会身份原样返回；分会管理员未传 branchId 按本机构，传了别的机构直接拒绝。
     */
    public Integer scopeBranch(Integer branchId) {
        int adminBranch = currentAdminBranch();
        if (adminBranch <= HQ_BRANCH_ID) {
            return branchId;
        }
        if (branchId == null) {
            return adminBranch;
        }
        if (!Objects.equals(adminBranch, branchId)) {
            throw new NoAuthorityException();
        }
        return branchId;
    }

    /**
     * 写接口的机构收口：branchId 必须是本机构；null 视为总会（0），分会管理员调用即拒绝。
     */
    public void assertBranch(Integer branchId) {
        int adminBranch = currentAdminBranch();
        if (adminBranch <= HQ_BRANCH_ID) {
            return;
        }
        int targetBranchId = branchId == null ? HQ_BRANCH_ID : branchId;
        if (!Objects.equals(adminBranch, targetBranchId)) {
            throw new NoAuthorityException();
        }
    }

    /**
     * 仅总会可执行的动作（发起换届、分支机构新增/删除/排序/上下线）。
     */
    public void assertHeadquarters() {
        if (currentAdminBranch() > HQ_BRANCH_ID) {
            throw new NoAuthorityException();
        }
    }

    /**
     * 申请的归属机构收口：任职申请优先 {@code offer_branch}（拟任职机构），为空时退回 {@code branch_id}。
     *
     * <p>申请类数据（入会 / 任职）两个字段都可能承载机构，统一在这里取，避免各处各写一遍口径。</p>
     *
     * @param apply 申请记录（为空时不校验）
     */
    public void assertApplyBranch(XhyMemberApply apply) {
        if (apply == null) {
            return;
        }
        Integer applyBranchId = apply.getOfferBranch() != null ? apply.getOfferBranch() : apply.getBranchId();
        assertBranch(applyBranchId);
    }
}
