package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.process.pipeline.FeeCheckRegistry;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.process.pipeline.spi.FeeCheckSpi;
import com.shy.db.service.support.ProcessInstanceSupport;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;

/**
 * 缴费节点处理器。
 */
@Component
public class MemberPayHandler extends AbstractAuditNodeHandler {

    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private FeeCheckRegistry feeCheckRegistry;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.MEMBER_PAY;
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        FeeCheckSpi spi = feeCheckRegistry.get(ctx.getProcess().getProcessType());
        boolean needPay;

        if (spi != null) {
            needPay = spi.isPayNeeded(ctx.getProcess());
        } else {
            BigDecimal feeAmount = processInstanceSupport.getFeeAmount(ctx.getCurrentNode().getId());
            needPay = feeAmount != null && feeAmount.compareTo(BigDecimal.ZERO) > 0;
        }

        if (!needPay) {
            return NodeResult.skip("无需缴费，系统自动通过");
        }

        XhyProcess process = ctx.getProcess();
        process.setOperateUser(process.getApplyUser());
        process.setOperateUserType(ProcessUserTypeEnum.APPLY_USER.getType());
        ctx.setNeedPay(true);
        return NodeResult.waitHere();
    }
}
