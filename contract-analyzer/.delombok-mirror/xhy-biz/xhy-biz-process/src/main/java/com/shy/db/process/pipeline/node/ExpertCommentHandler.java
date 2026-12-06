package com.shy.db.process.pipeline.node;

import com.shy.common.client.DeclareClient;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.expert.ExpertReviewProcessBridge;
import com.shy.db.service.ProcessNodeUserService;

import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import com.shy.db.process.pipeline.ProcessContext;
import com.shy.db.process.pipeline.Phase;

import java.util.List;

/**
 * 专家评审节点处理器。autoTrans=false，需管理员 manual finish。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class ExpertCommentHandler extends AbstractAuditNodeHandler {

    @Resource
    private ExpertReviewProcessBridge expertReviewProcessBridge;

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.EXPERT_COMMENT;
    }

    @Override
    protected NodeResult doEnter(ProcessContext ctx) {
        expertReviewProcessBridge.openRoundOnNodeEntered(ctx);
        return NodeResult.waitHere();
    }

}
