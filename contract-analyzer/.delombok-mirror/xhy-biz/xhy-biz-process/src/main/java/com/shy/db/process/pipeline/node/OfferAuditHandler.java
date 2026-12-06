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
import java.util.Objects;

/**
 * 任职审核节点处理器。
 */
@Component
public class OfferAuditHandler extends AbstractAuditNodeHandler {

    @Resource
    private AdminService adminService;
    @Resource
    private ProcessLogSupport processLogSupport;
    @Resource
    private BranchAuditSpi branchAuditSpi;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.OFFER_AUDIT;
    }

    @Override
    protected void checkAuditPermission(ProcessContext ctx) {
        NodeHandlerHelper.checkBranchAdminPermission(ctx, adminService);
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        XhyProcess process = ctx.getProcess();

        Integer branchId = branchAuditSpi != null
                ? branchAuditSpi.getOfferBranchId(process) : null;
        if (branchId == null) {
            return NodeResult.skip("用户未选择任职机构，系统自动通过");
        }

        Integer branchAuditLogExist = processLogSupport.getBranchAuditLogExist(
                process.getShId(), process.getId(),
                process.getProcessTemplateId(), ProcessNodeTypeEnum.BRANCH_AUDIT);
        int myBranch = branchAuditSpi != null
                ? branchAuditSpi.getBranchId(process) : 0;
        if (branchAuditLogExist == 1
                && Objects.equals(branchId, myBranch)) {
            return NodeResult.skip("分支机构已审核，系统自动通过");
        }

        List<XhyAdmin> admins = adminService.findAdminByBranch(
                process.getShId(), Collections.singletonList(branchId));
        if (CollUtil.isNotEmpty(admins)) {
            process.setOperateUser(branchId.longValue());
            process.setOperateUserType(ProcessUserTypeEnum.COMMITTEE_ADMIN.getType());
            return NodeResult.waitHere();
        }

        return NodeResult.skip("任职机构未设置管理员，系统自动通过");
    }
}
