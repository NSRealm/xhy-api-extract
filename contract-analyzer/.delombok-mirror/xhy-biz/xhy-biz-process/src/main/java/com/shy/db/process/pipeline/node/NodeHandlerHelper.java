package com.shy.db.process.pipeline.node;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.client.DeclareClient;
import com.shy.common.dto.ExpertGroupDto;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.common.vo.ExpertReviewRoundVo;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyProcessNodeUser;
import com.shy.db.process.expert.ExpertReviewProcessBridge;
import com.shy.db.process.pipeline.Phase;
import com.shy.db.service.AdminService;
import com.shy.db.service.ProcessNodeUserService;
import com.shy.db.process.pipeline.ProcessContext;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * NodeHandler 共享工具方法。
 *
 * @author lxl
 * @since 2026-06-17
 */
public final class NodeHandlerHelper {

    private NodeHandlerHelper() {
    }

    /** AUDIT 阶段按审批结果取 passId / rejectId */
    public static NodeResult resolveAuditNext(ProcessContext ctx) {
        XhyProcessNode node = ctx.getCurrentNode();
        Long nextNodeId = ctx.isApproved() ? node.getPassId() : node.getRejectId();
        return NodeResult.to(nextNodeId);
    }

    /**
     * 分支机构/任职审核 AUDIT 权限：operateUser 存 branchId，校验当前用户是否为该机构管理员。
     * ApplicationService.checkAudit 已按操作人类型统一校验，这里保留作为节点级兜底。
     */
    public static void checkBranchAdminPermission(ProcessContext ctx, AdminService adminService) {
        // 不再给 -1 开免检口子：操作人必须是真实用户（与 ApplicationService.prepareAudit 口径一致）
        if (ctx.getAuditDto() == null) {
            return;
        }
        Long branchId = ctx.getProcess().getOperateUser();
        if (branchId == null) {
            throw new ValidateException("没有操作权限");
        }
        List<XhyAdmin> admins = adminService.findAdminByBranch(
                ctx.getProcess().getShId(),
                Collections.singletonList(branchId.intValue()));
        boolean match = admins != null && admins.stream()
                .anyMatch(a -> Objects.equals(a.getUserId(), ctx.getAuditDto().getUserId()));
        if (!match) {
            throw new ValidateException("没有操作权限");
        }
    }

    public static NodeResult executeDefault(ProcessContext ctx) {
        if (ctx.getPhase() == Phase.ENTRY) {
            useDefaultOperateUser(ctx);
            return NodeResult.waitHere();
        }
        return resolveAuditNext(ctx);
    }

    /**
     * 从节点配置初始化操作人（大多数节点的默认行为）。
     * <p>
     * 需要特殊逻辑的 Handler 继承 {@link AbstractAuditNodeHandler} 或自行实现进入分支。
     * 简单等待型节点使用 {@link #executeDefault(ProcessContext)}。
     */
    public static void useDefaultOperateUser(ProcessContext ctx) {
        XhyProcessNode node = ctx.getCurrentNode();
        XhyProcess process = ctx.getProcess();
        process.setOperateUser(node.getOperateUserId() == null ? 0L : node.getOperateUserId());
        process.setOperateUserType(
                node.getOperateUserType() == null || node.getOperateUserType().isEmpty()
                        ? null : node.getOperateUserType());
    }

}
