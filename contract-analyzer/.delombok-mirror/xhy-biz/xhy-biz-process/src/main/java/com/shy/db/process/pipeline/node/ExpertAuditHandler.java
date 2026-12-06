package com.shy.db.process.pipeline.node;

import com.shy.common.client.DeclareClient;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.expert.ExpertReviewProcessBridge;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.service.ProcessNodeUserService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 专家审核节点处理器。autoTrans=true，审批后自动流转。
 */
@Component
public class ExpertAuditHandler extends AbstractAuditNodeHandler {

    @Resource
    private ExpertReviewProcessBridge expertReviewProcessBridge;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.EXPERT_AUDIT;
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        expertReviewProcessBridge.openRoundOnNodeEntered(ctx);
        return NodeResult.waitHere();
    }

}
