package com.shy.db.process.pipeline.node;

import com.shy.db.process.pipeline.Phase;

import com.shy.common.process.enums.ProcessNodeTypeEnum;

import org.springframework.stereotype.Component;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * END 节点处理器。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class EndNodeHandler implements NodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.END;
    }

    @Override
    public NodeResult execute(ProcessContext ctx) {
        if (ctx.getPhase() == Phase.ENTRY) {
            NodeHandlerHelper.useDefaultOperateUser(ctx);
        }
        return NodeResult.to(null);
    }
}
