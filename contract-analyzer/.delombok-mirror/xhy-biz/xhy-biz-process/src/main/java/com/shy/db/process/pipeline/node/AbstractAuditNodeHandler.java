package com.shy.db.process.pipeline.node;

import com.shy.db.process.pipeline.Phase;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * 标准「进入 + 审批流转」节点模板。
 *
 * <pre>
 * ENTRY → {@link #doEnter(ProcessContext)}
 * AUDIT → {@link #checkAuditPermission(ProcessContext)} + {@link #resolveAuditAfterPermission(ProcessContext)}
 * </pre>
 *
 * <p>适用于 COMPANY_AUDIT / OFFER_AUDIT / BRANCH_AUDIT / MEMBER_PAY / EXPERT_AUDIT 等
 * autoTrans=true、AUDIT 后按 pass/reject 跳转的节点。
 */
public abstract class AbstractAuditNodeHandler implements NodeHandler {

    @Override
    public final NodeResult execute(ProcessContext ctx) {
        if (ctx.getPhase() == Phase.ENTRY) {
            return doEnter(ctx);
        }
        checkAuditPermission(ctx);
        return resolveAuditAfterPermission(ctx);
    }

    /** 节点进入：初始化 operateUser、自动 skip 或 wait */
    protected abstract NodeResult doEnter(ProcessContext ctx);

    /**
     * AUDIT 阶段权限校验。默认无额外校验（通用权限由 ApplicationService.checkAudit 负责）。
     * 任职/分支等节点覆盖此方法，配合 {@link NodeHandlerHelper#checkBranchAdminPermission}。
     */
    protected void checkAuditPermission(ProcessContext ctx) {
    }

    /** AUDIT 阶段流转，默认按审批结果取 passId / rejectId */
    protected NodeResult resolveAuditAfterPermission(ProcessContext ctx) {
        return NodeHandlerHelper.resolveAuditNext(ctx);
    }
}
