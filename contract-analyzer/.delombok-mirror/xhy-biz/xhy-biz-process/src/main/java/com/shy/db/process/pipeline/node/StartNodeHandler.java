package com.shy.db.process.pipeline.node;

import com.shy.db.process.pipeline.Phase;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessUserTypeEnum;

import org.springframework.stereotype.Component;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * START 节点处理器。
 *
 * @author lxl
 * @since 2026-06-15
 */
@Component
public class StartNodeHandler implements NodeHandler {

    @Override
    public ProcessNodeTypeEnum nodeType() {
        return ProcessNodeTypeEnum.START;
    }

    @Override
    public NodeResult execute(ProcessContext ctx) {
        if (ctx.getPhase() == Phase.ENTRY) {
            // START: operateUser = 申请人
            ctx.getProcess().setOperateUser(ctx.getProcess().getApplyUser());
            ctx.getProcess().setOperateUserType(
                    ProcessUserTypeEnum.APPLY_USER.getType());
            return NodeResult.waitHere();
        }
        return NodeResult.skip("流程启动，进入第一个节点");
    }
}
