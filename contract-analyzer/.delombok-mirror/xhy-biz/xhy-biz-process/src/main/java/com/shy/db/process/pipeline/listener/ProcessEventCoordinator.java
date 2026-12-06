package com.shy.db.process.pipeline.listener;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.event.ProcessApprovedEvent;
import com.shy.common.process.event.ProcessCancelledEvent;
import com.shy.common.process.event.ProcessCcNotifyEvent;
import com.shy.common.process.event.ProcessNodeLeftEvent;
import com.shy.common.process.event.ProcessRejectedEvent;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessTemplate;
import com.shy.db.process.expert.ExpertReviewProcessBridge;
import com.shy.db.process.pipeline.ProcessCallbackRegistry;
import com.shy.db.spi.process.ProcessCallbackSpi;
import com.shy.db.service.ProcessService;
import com.shy.db.service.ProcessTemplateService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.List;

/**
 * 流程事件编排器：统一编排审批过程中的**业务状态写**。
 *
 * <pre>
 * ProcessApproved  → ProcessCallbackSpi + 抄送记录落库（+ 发布抄送通知事件）
 * ProcessRejected  → ProcessCallbackSpi + 抄送记录落库（+ 发布抄送通知事件）
 * ProcessCancelled → ProcessCallbackSpi.onCancelled
 * ProcessNodeLeft  → 驳回回起点回调 + 评审轮次关闭
 * </pre>
 *
 * 职责边界（与 {@link ProcessNotifyListener} 的分工，判据 = 是否改变业务状态）：
 * <ul>
 *     <li>本类（同步 {@code @EventListener}）：只做**业务状态写**，必须与流程状态同事务、失败一起回滚；</li>
 *     <li>{@link ProcessNotifyListener}（{@code @Async} + {@code AFTER_COMMIT}）：只做**通知**，
 *         提交后异步发出 —— 既不再让通知用的 Feign 读与用户解析查询占用审批事务，
 *         也修正了"事务回滚仍发通知"的问题。</li>
 * </ul>
 *
 * @author lxl
 * @since 2026-06-16
 */
@Component
public class ProcessEventCoordinator {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessEventCoordinator.class);
    @Resource
    private ProcessCallbackRegistry callbackRegistry;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessService processService;
    @Resource
    private ExpertReviewProcessBridge expertReviewProcessBridge;
    @Resource
    private ApplicationContext applicationContext;

    // ──────────────────────────────────────────────
    // 流程通过 / 驳回 → 业务回调 + 抄送落库
    // ──────────────────────────────────────────────
    @EventListener
    public void onApproved(ProcessApprovedEvent event) {
        invokeCallback(event.getProcessType(), event.getSubjectId(), event.getRemark(), event.getShId(), true);
        triggerCopySend(event.getProcessId(), event.getSubjectId());
        log.info("事件编排: 流程通过 processId={} type={}", event.getProcessId(), event.getProcessType());
    }

    @EventListener
    public void onRejected(ProcessRejectedEvent event) {
        invokeCallback(event.getProcessType(), event.getSubjectId(), event.getRemark(), event.getShId(), false);
        triggerCopySend(event.getProcessId(), event.getSubjectId());
        log.info("事件编排: 流程驳回 processId={} type={}", event.getProcessId(), event.getProcessType());
    }

    private void invokeCallback(int processType, Long subjectId, String remark, Integer shId, boolean approved) {
        ProcessCallbackSpi spi = callbackRegistry.get(processType);
        if (approved) {
            spi.onApproved(shId, subjectId, remark);
        } else {
            spi.onRejected(shId, subjectId, remark);
        }
        log.info("事件编排: type={} SPI callback subjectId={} approved={}", processType, subjectId, approved);
    }

    // ──────────────────────────────────────────────
    // 流程取消 → 业务回调
    // ──────────────────────────────────────────────
    @EventListener
    public void onCancelled(ProcessCancelledEvent event) {
        ProcessCallbackSpi spi = callbackRegistry.get(event.getProcessType());
        spi.onCancelled(event.getSubjectId());
        log.info("事件编排: 流程取消 processId={} type={}", event.getProcessId(), event.getProcessType());
    }

    // ──────────────────────────────────────────────
    // 节点离开 → 评审结果保存（申报模块）
    // ──────────────────────────────────────────────
    @EventListener
    public void onNodeLeft(ProcessNodeLeftEvent event) {
        handleRejectToStart(event);
        handleExpertResultSave(event);
    }

    private void handleRejectToStart(ProcessNodeLeftEvent event) {
        if (event.getAuditStatus() == null || event.getAuditStatus() != -1) {
            return;
        }
        if (!ProcessNodeTypeEnum.START.getCode().equals(event.getNextNodeType())) {
            return;
        }
        ProcessCallbackSpi spi = callbackRegistry.get(event.getProcessType());
        spi.onRejectToApply(event.getSubjectId(), event.getAuditRemark() != null ? event.getAuditRemark() : "");
        log.info("事件编排: 驳回回 START subjectId={} processId={}", event.getSubjectId(), event.getProcessId());
    }

    private void handleExpertResultSave(ProcessNodeLeftEvent event) {
        if (ProcessTypeEnum.PROJECT_APPLY.getType() != event.getProcessType()) {
            return;
        }
        if (!ProcessNodeTypeEnum.isExpertNode(event.getNodeType())) {
            return;
        }
        // 关闭申报侧评审轮次属业务状态写（Feign），保持在事务内、与流程状态同成败
        // （跨服务写无法与本地事务真正原子，属已知技术债，未在本轮改动）
        expertReviewProcessBridge.closeRoundOnNodeLeave(event);
    }

    // ──────────────────────────────────────────────
    // 抄送：记录落库（事务内）+ 通知事件（提交后异步发）
    // ──────────────────────────────────────────────
    private void triggerCopySend(Long processId, Long subjectId) {
        XhyProcess process = processService.findProcessById(processId);
        if (process == null) {
            return;
        }
        XhyProcessTemplate template = processTemplateService.getById(process.getProcessTemplateId());
        if (template == null || template.getCcGroupId() == null || template.getCcGroupId() == 0L) {
            return;
        }
        List<Long> ccUserIds = processTemplateService.findUserByGroupId(template.getShId(), template.getCcGroupId());
        if (CollUtil.isEmpty(ccUserIds)) {
            return;
        }
        // 抄送记录落库是业务状态写，必须与流程同事务
        processService.copySend(process, ccUserIds);
        // 抄送人的通知移到事务提交后异步发出；事件携带同一份 ccUserIds，保证"收到通知的人"="落库的抄送人"
        applicationContext.publishEvent(new ProcessCcNotifyEvent(this, processId, subjectId, template.getShId(), ccUserIds));
        log.debug("事件编排: 抄送落库 {} 人, processId={}", ccUserIds.size(), processId);
    }
}
