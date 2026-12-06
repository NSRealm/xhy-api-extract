package com.shy.db.process.pipeline.node;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.process.pipeline.spi.BranchAuditSpi;
import com.shy.db.service.AdminService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 从业管理机构审核节点处理器。
 * 审核分支固定取从业类型绑定的管理机构。
 */
@Component
public class PractitionerBranchAuditHandler extends AbstractAuditNodeHandler {

    @Resource
    private AdminService adminService;
    @Resource
    private BranchAuditSpi branchAuditSpi;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.PRACTITIONER_BRANCH_AUDIT;
    }

    @Override
    protected void checkAuditPermission(ProcessContext ctx) {
        NodeHandlerHelper.checkBranchAdminPermission(ctx, adminService);
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        XhyProcess process = ctx.getProcess();
        int branchId = branchAuditSpi != null ? branchAuditSpi.getBranchId(process) : 0;
        if (branchAuditSpi == null) {
            return NodeResult.skip("从业类型未绑定管理机构，系统自动通过");
        }
        List<XhyAdmin> admins = adminService.findAdminByBranch(
                process.getShId(), Collections.singletonList(branchId));
        if (CollUtil.isNotEmpty(admins)) {
            process.setOperateUser((long) branchId);
            process.setOperateUserType(ProcessUserTypeEnum.BRANCH_ADMIN.getType());
            return NodeResult.waitHere();
        }
        return NodeResult.skip("从业管理机构未设置管理员，系统自动通过");
    }
}
