package com.shy.db.process.pipeline;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.event.ProcessCancelledEvent;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.support.ProcessInstanceSupport;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.process.pipeline.node.NodeHandler;
import com.shy.db.process.pipeline.node.NodeHandlerRegistry;
import com.shy.db.process.pipeline.node.NodeResult;
import cn.hutool.core.exceptions.ValidateException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Date;

/**
 * 流程 Pipeline 引擎：单套 while 循环，统一调度。
 */
@Component
public class ProcessPipelineEngine {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessPipelineEngine.class);
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private NodeHandlerRegistry nodeHandlerRegistry;
    @Resource
    private ApplicationEventPublisher eventPublisher;
    @Resource
    private ProcessNodeTransition nodeTransition;
    @Resource
    private ProcessTerminationService terminationService;

    @Transactional(rollbackFor = Exception.class)
    public XhyProcessNode execute(ProcessContext ctx) {
        XhyProcess process = ctx.getProcess();
        XhyProcessNode node = ctx.getCurrentNode();
        String endCode = ProcessNodeTypeEnum.END.getCode();
        int depth = 0;
        while (node != null && !endCode.equalsIgnoreCase(node.getType())) {
            if (depth++ > ProcessNodeTransition.MAX_TRANSIT_DEPTH) {
                throw new ValidateException("流程节点图可能存在环形引用，请联系管理员检查！");
            }
            log.info("Pipeline: 处理节点 nodeId={} name={} type={}", node.getId(), node.getName(), node.getType());
            NodeHandler handler = nodeHandlerRegistry.get(node.getType());
            NodeResult result = handler.execute(ctx);
            log.info("Pipeline: 结果 skip={} wait={} nextNodeId={}", result.isSkip(), result.isWait(), result.getNextNodeId());
            if (result.isWait()) {
                nodeTransition.persistWaitAndNotify(ctx, node);
                return node;
            }
            Long nextNodeId = result.isSkip() ? node.getPassId() : result.getNextNodeId();
            AssertUtils.error(nextNodeId == null, "下一个节点未找到，请联系秘书处检查流程设置！nodeId={}", node.getId());
            XhyProcessNode nextNode = nodeTransition.requireNodeById(nextNodeId, node.getId());
            if (endCode.equalsIgnoreCase(nextNode.getType())) {
                nodeTransition.leaveNode(ctx, node, nextNode);
                nodeTransition.genAutoSkipLogIfNeeded(ctx, node, result);
                terminationService.finishFromPipeline(ctx, nextNode);
                return node;
            }
            nextNode = nodeTransition.skipOnceNodeIfPassed(process, nextNode);
            if (nextNode == null) {
                terminationService.finishFromPipeline(ctx, nodeTransition.resolveEndNode(process));
                return node;
            }
            nodeTransition.leaveNode(ctx, node, nextNode);
            nodeTransition.genAutoSkipLogIfNeeded(ctx, node, result);
            nodeTransition.prepareEnterNext(ctx, nextNode);
            node = nextNode;
        }
        terminationService.finishFromPipeline(ctx, node);
        return node;
    }

    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long processId) {
        XhyProcess process = processInstanceSupport.findProcessById(processId);
        AssertUtils.notNull(process, "流程");
        // 已结束（通过/驳回/取消）的流程不允许再取消，避免把终态覆盖成 CANCEL 并重复触发业务回调
        ProcessStatusGuard.requireAuditing(process, "流程已结束，无法取消！");
        process.setProcessStatus(ProcessStatusEnum.CANCEL.getType());
        process.setUpdateTime(new Date());
        // 条件落库：已结束/已被他人推进的流程不允许再取消（同时挡住并发取消）
        if (!processInstanceSupport.transitProcess(process, process.getNodeId())) {
            throw new ValidateException("流程已被他人处理，请刷新后重试！");
        }
        eventPublisher.publishEvent(new ProcessCancelledEvent(this, process.getId(), process.getSubjectId(), process.getShId(), process.getProcessType(), process.getApplyUser()));
        log.info("Pipeline: 流程取消 processId={}", processId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void reEnterCurrentNode(XhyProcess process) {
        XhyProcessNode node = processTemplateService.getNodeById(process.getNodeId());
        AssertUtils.error(node == null, "未找到当前节点！");
        ProcessContext ctx = ProcessContext.builder().process(process).currentNode(node).build();
        NodeHandler handler = nodeHandlerRegistry.get(node.getType());
        nodeTransition.reEnterCurrentNode(ctx, handler);
    }
}
