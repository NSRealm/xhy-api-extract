package com.shy.db.process.pipeline;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.service.support.ProcessInstanceSupport;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Date;

/**
 * 流程终态统一处理：持久化状态、修正日志、发布 Approve/Reject 事件。
 * <p>
 * 收敛 {@link ProcessPipelineEngine} 与 {@link ProcessApplicationService} 的重复终态逻辑。
 */
@Component
public class ProcessTerminationService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessTerminationService.class);
    @Resource
    private ProcessInstanceSupport processInstanceSupport;
    @Resource
    private ApplicationEventPublisher eventPublisher;

    /**
     * Pipeline 审批流转自然结束（到达 END 或 onceNode 链到 END）。
     * 驳回时 processStatus = REJECT。
     */
    public void finishFromPipeline(ProcessContext ctx, XhyProcessNode endNode) {
        XhyProcess process = ctx.getProcess();
        boolean approved = ctx.isApproved();
        // 用「本次操作开始的节点」做条件更新：并发审批时只有先提交的一笔能结束流程
        applyState(process, endNode, approved ? ProcessStatusEnum.APPROVE.getType() : ProcessStatusEnum.REJECT.getType(), ctx.getExpectedNodeId());
        log.info("Pipeline: 流程结束, 状态={}, processId={}", approved ? "通过" : "驳回", process.getId());
        Boolean sendMessage = endNode != null ? endNode.getSendMessage() : null;
        eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this, ctx.getRemark(), sendMessage) : ctx.toRejectedEvent(this, ctx.getRemark(), sendMessage));
    }

    /**
     * 管理员手动终止流程（原 stop / finish 统一入口）。
     * 驳回时 processStatus = CANCEL，并修正最后一条审批日志为 REJECT。
     *
     * @param expectedNodeId 调用方读取流程时的节点 id；用于并发保护（两人同时终止只有一笔生效）
     */
    public void finishManually(XhyProcess process, XhyProcessNode endNode, Integer auditStatus, String remark, Long expectedNodeId) {
        boolean approved = auditStatus != null && auditStatus == 1;
        applyState(process, endNode, approved ? ProcessStatusEnum.APPROVE.getType() : ProcessStatusEnum.CANCEL.getType(), expectedNodeId);
        ProcessContext ctx = ProcessContext.builder().process(process).build();
        Boolean sendMessage = endNode != null ? endNode.getSendMessage() : null;
        eventPublisher.publishEvent(approved ? ctx.toApprovedEvent(this, remark, sendMessage) : ctx.toRejectedEvent(this, remark, sendMessage));
    }

    private void applyState(XhyProcess process, XhyProcessNode endNode, int processStatus, Long expectedNodeId) {
        process.setProcessStatus(processStatus);
        if (endNode != null) {
            process.setNodeId(endNode.getId());
        }
        // 流程结束，没有待办人
        process.setOperateUser(0L);
        process.setOperateUserType("");
        process.setUpdateTime(new Date());
        // 条件更新失败 = 流程已被他人推进/结束，异常回滚整笔事务（含结束日志与业务回调）
        if (!processInstanceSupport.transitProcess(process, expectedNodeId)) {
            throw new ValidateException("流程已被他人处理，请刷新后重试！");
        }
    }
}
