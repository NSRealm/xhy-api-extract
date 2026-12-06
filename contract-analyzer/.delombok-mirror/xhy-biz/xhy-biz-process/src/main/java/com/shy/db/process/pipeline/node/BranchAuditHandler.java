package com.shy.db.process.pipeline.node;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.process.pipeline.spi.BranchAuditSpi;
import com.shy.db.service.AdminService;
import com.shy.db.service.support.ProcessLogSupport;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 分支机构审核节点处理器。
 */
@Component
public class BranchAuditHandler extends AbstractAuditNodeHandler {

    @Resource
    private AdminService adminService;
    @Resource
    private ProcessLogSupport processLogSupport;
    @Resource
    private BranchAuditSpi branchAuditSpi;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.BRANCH_AUDIT;
    }

    @Override
    protected void checkAuditPermission(ProcessContext ctx) {
        NodeHandlerHelper.checkBranchAdminPermission(ctx, adminService);
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        XhyProcess process = ctx.getProcess();

        int branchId = branchAuditSpi != null
                ? branchAuditSpi.getBranchId(process) : 0;
        if (branchId <= 0) {
            return NodeResult.skip("用户未申请分支机构，系统自动通过");
        }

        Integer offerAuditLogExist = processLogSupport.getBranchAuditLogExist(
                process.getShId(), process.getId(),
                process.getProcessTemplateId(), ProcessNodeTypeEnum.OFFER_AUDIT);
        if (offerAuditLogExist == 1
                && branchAuditSpi != null
                && branchAuditSpi.isSameBranch(process)) {
            return NodeResult.skip("审核方已审核，系统自动通过");
        }

        List<XhyAdmin> admins = adminService.findAdminByBranch(
                process.getShId(), Collections.singletonList(branchId));
        if (CollUtil.isNotEmpty(admins)) {
            process.setOperateUser((long) branchId);
            process.setOperateUserType(ProcessUserTypeEnum.BRANCH_ADMIN.getType());
            return NodeResult.waitHere();
        }

        return NodeResult.skip("分支机构未设置管理员，系统自动通过");
    }
}
