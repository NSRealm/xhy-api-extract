package com.shy.db.process.pipeline.node;

import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.pipeline.ProcessContext;

import java.util.List;

/**
 * 节点处理器：每种节点类型对应一个实现。
 *
 * <pre>
 * Engine 调用顺序：
 *   result = handler.execute(ctx)  // 根据 ctx.phase 区分进入(ENTRY)与审批(AUDIT)
 *   handler.onExit(ctx)            // 离开回调（可选，当前各实现均未使用）
 *
 * Phase 约定：
 *   ENTRY — 初始化 operateUser、自动 skip、或 wait 等待人工处理
 *   AUDIT — 读取 auditDto 审批结果，决定 wait / to(pass|reject)
 *   autoTrans=false 节点（专家/终评）AUDIT 仅记录表单，推进需 forceFinishNode
 * </pre>
 *
 * @author lxl
 * @since 2026-06-15
 */
public interface NodeHandler {

    ProcessNodeTypeEnum nodeType();

    /**
     * 执行节点逻辑。
     */
    NodeResult execute(ProcessContext ctx);


}
