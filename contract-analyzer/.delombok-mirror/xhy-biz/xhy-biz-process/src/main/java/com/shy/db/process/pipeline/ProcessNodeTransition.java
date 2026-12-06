package com.shy.db.process.pipeline;

import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.process.pipeline.node.NodeHandler;
import com.shy.db.process.pipeline.node.NodeResult;
import com.shy.db.service.support.ProcessInstanceSupport;
import com.shy.db.service.support.ProcessLogSupport;
import com.shy.db.service.ProcessTemplateService;
import cn.hutool.core.exceptions.ValidateException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 节点流转公共逻辑：离开、进入、等待落库、onceNode 跳过。
 * <p>
 */
@Component
public class ProcessNodeTransition {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessNodeTransition.class);
    static final int MAX_TRANSIT_DEPTH = 50;
    @Resource
    private ProcessLogSupport processLogSupport;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private ApplicationEventPublisher eventPublisher;

    /**
     * 离开当前节点：onExit + 审计状态 + NodeLeft 事件
     */
    void leaveNode(ProcessContext ctx, XhyProcessNode node, XhyProcessNode nextNode) {
        publishNodeLeft(ctx, node, nextNode);
    }

    /**
     * ENTRY 阶段 auto skip 时写系统自动通过日志
     */
    void genAutoSkipLogIfNeeded(ProcessContext ctx, XhyProcessNode node, NodeResult result) {
        if (ctx.getPhase() == Phase.ENTRY && result.isSkip()) {
            genAutoSkipLog(ctx, ctx.getProcess(), node, result);
        }
    }

    /**
     * 进入下一节点：迁移 transit 字段并切换 Phase
     */
    void prepareEnterNext(ProcessContext ctx, XhyProcessNode nextNode) {
        if (ctx.getAuditDto() != null) {
            ctx.setTransitAuditCompany(ctx.getAuditDto().getAuditCompany());
        }
        ctx.setCurrentNode(nextNode);
        ctx.setPhase(Phase.ENTRY);
    }

    /**
     * wait：落库 nodeId，ENTRY 阶段发 NodeEntered
     */
    void persistWaitAndNotify(ProcessContext ctx, XhyProcessNode node) {
        XhyProcess process = ctx.getProcess();
        process.setNodeId(node.getId());
        process.setUpdateTime(new Date());
        // 条件落库：两人同时审批时只有先提交的一笔生效，后一笔抛异常并回滚本次审批日志
        if (!processInstanceSupport.transitProcess(process, ctx.getExpectedNodeId())) {
            throw new ValidateException("流程已被他人处理，请刷新后重试！");
        }
        if (ctx.getPhase() == Phase.ENTRY && shouldNotifyOnEnter(node.getType())) {
            publishNodeEntered(ctx, node);
        }
    }

    XhyProcessNode resolveEndNode(XhyProcess process) {
        return processTemplateService.findNodesByTemplateIdAndNodeType(process.getShId(), process.getProcessTemplateId(), ProcessNodeTypeEnum.END.getCode());
    }

    /**
     * 若节点是一次性节点且本流程已有通过记录，则递归跳过到下一个节点。
     *
     * @return 最终应进入的节点；null 表示走到 END
     */
    XhyProcessNode skipOnceNodeIfPassed(XhyProcess process, XhyProcessNode node) {
        List<XhyProcessLog> logs = processLogSupport.findByProcessId(process.getShId(), process.getId(), null);
        int depth = 0;
        while (node != null && Boolean.TRUE.equals(node.getOnceNode())) {
            if (depth++ > MAX_TRANSIT_DEPTH) {
                throw new ValidateException("一次性节点跳过链过深，可能存在环形引用！");
            }
            final XhyProcessNode cur = node;
            boolean alreadyPassed = logs.stream().anyMatch(log -> cur.getId().equals(log.getNodeId()) && Objects.equals(process.getOperateUser(), log.getOperateUser()) && Integer.valueOf(1).equals(log.getOperateStatus()));
            if (!alreadyPassed) {
                break;
            }
            log.debug("Pipeline: onceNode {} 已有通过记录，跳过", cur.getName());
            Long nextId = cur.getPassId();
            if (nextId == null) {
                return null;
            }
            node = processTemplateService.getNodeById(nextId);
        }
        return node;
    }

    XhyProcessNode requireNodeById(Long nodeId, Long fromNodeId) {
        XhyProcessNode node = processTemplateService.getNodeById(nodeId);
        AssertUtils.error(node == null, "下一个节点未找到，请联系秘书处检查流程设置！nodeId=" + fromNodeId);
        return node;
    }

    /**
     * 回退后重新执行当前节点 ENTRY 逻辑，恢复 operateUser（不触发 skip 链或流转）。
     */
    void reEnterCurrentNode(ProcessContext ctx, NodeHandler handler) {
        XhyProcess process = ctx.getProcess();
        XhyProcessNode node = ctx.getCurrentNode();
        AssertUtils.error(node == null, "当前节点未找到！");
        ctx.setPhase(Phase.ENTRY);
        NodeResult result = handler.execute(ctx);
        process.setUpdateTime(new Date());
        if (!processInstanceSupport.transitProcess(process, ctx.getExpectedNodeId())) {
            throw new ValidateException("流程已被他人处理，请刷新后重试！");
        }
        //回退无需发送通知
//        if (result.isWait() && shouldNotifyOnEnter(node.getType())) {
//            publishNodeEntered(ctx, node);
//        }
    }

    private boolean shouldNotifyOnEnter(String nodeType) {
        return !ProcessNodeTypeEnum.START.getCode().equals(nodeType) && !ProcessNodeTypeEnum.END.getCode().equals(nodeType);
    }

    private void genAutoSkipLog(ProcessContext ctx, XhyProcess process, XhyProcessNode node, NodeResult result) {
        XhyProcessLog auditLog = new XhyProcessLog();
        auditLog.setId(SequenceUtils.getLongSequence());
        auditLog.setShId(process.getShId());
        auditLog.setProcessId(process.getId());
        auditLog.setNodeId(node.getId());
        auditLog.setNodeName(node.getName());
        auditLog.setOperateUser(-1L);
        auditLog.setOperateStatus(1);
        auditLog.setRemark(result.getSkipReason());
        auditLog.setCreateTime(new Date());
        auditLog.setUpdateTime(new Date());
        auditLog.setDeleted(false);
        processLogSupport.addAuditLog(auditLog);
    }

    private void publishNodeLeft(ProcessContext ctx, XhyProcessNode node, XhyProcessNode nextNode) {
        eventPublisher.publishEvent(ctx.toNodeLeftEvent(this, node, nextNode));
    }

    private void publishNodeEntered(ProcessContext ctx, XhyProcessNode node) {
        eventPublisher.publishEvent(ctx.toNodeEnteredEvent(this, node));
    }
}
