package com.shy.db.process.pipeline.node;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.process.pipeline.Phase;
import com.shy.db.process.pipeline.ProcessContext;

/**
 * 标准「进入 + 审批流转」节点模板。
 * <pre>
 * </pre>
 *
 * <p>适用于 CheckMaterial / FinalComment / InquiryAnswer / InquiryAsk / ProjectManage 等
 *进入节点时无特殊业务处理的、AUDIT 后按 pass/reject 跳转的节点。
 */
public abstract class DefaultNodeHandler implements NodeHandler {

    @Override
    public final NodeResult execute(ProcessContext ctx) {
        return NodeHandlerHelper.executeDefault(ctx);
    }

    /** 节点进入：初始化 operateUser、自动 skip 或 wait */
    public abstract ProcessNodeTypeEnum nodeType();
}
