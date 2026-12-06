package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.process.pipeline.ProcessContext;

import org.springframework.stereotype.Component;

/**
 * 单位审核节点处理器。
 * <p>
 * 进入时从 {@code ctx.transitAuditCompany} 读取审核单位（前一节点审批时 Feign 查出）。
 */
@Component
public class CompanyAuditHandler extends AbstractAuditNodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.COMPANY_AUDIT;
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        Long auditCompany = ctx.getTransitAuditCompany();

        if (auditCompany == null || auditCompany == 0) {
            return NodeResult.skip("未选择审核单位，系统自动通过");
        }

        ctx.getProcess().setOperateUser(auditCompany);
        ctx.getProcess().setOperateUserType(ProcessUserTypeEnum.COMPANY.getType());
        return NodeResult.waitHere();
    }
}
