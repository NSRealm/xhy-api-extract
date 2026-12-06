package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.process.pipeline.spi.BranchAuditSpi;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 旧(原属)从业机构审核节点处理器。
 * 审核单位固定取申请发起时的当前有效从业机构。
 */
@Component
public class PractitionerCurrentCompanyAuditHandler extends AbstractAuditNodeHandler {

    @Resource
    private BranchAuditSpi branchAuditSpi;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.PRACTITIONER_CURRENT_COMPANY_AUDIT;
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        XhyProcess process = ctx.getProcess();
        Long auditCompany = branchAuditSpi != null ? branchAuditSpi.getPractitionerCurrentCompanyId(process) : null;
        if (auditCompany == null || auditCompany <= 0) {
            return NodeResult.skip("未找到旧(原属)从业机构，系统自动通过");
        }
        process.setOperateUser(auditCompany);
        process.setOperateUserType(ProcessUserTypeEnum.COMPANY.getType());
        return NodeResult.waitHere();
    }
}
