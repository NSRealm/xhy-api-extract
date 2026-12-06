package com.shy.db.process.pipeline.listener;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.client.DeclareClient;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.event.ProcessApprovedEvent;
import com.shy.common.process.event.ProcessCancelledEvent;
import com.shy.common.process.event.ProcessCcNotifyEvent;
import com.shy.common.process.event.ProcessNodeEnteredEvent;
import com.shy.common.process.event.ProcessRejectedEvent;
import com.shy.common.process.event.ProcessRejectToApplyNotifyEvent;
import com.shy.common.vo.DeclareRecordVo;
import com.shy.db.entity.XhyUserMessage;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.process.operator.OperateUserContext;
import com.shy.db.process.operator.OperateUserResolverRegistry;
import com.shy.db.service.SubscribeTemplateService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 流程通知监听器：**事务提交后**异步发出流程相关的全部通知。
 *
 * <pre>
 * 与 {@link ProcessEventCoordinator} 的分工（边界 = 是否改变业务状态）：
 *   ProcessEventCoordinator（同步 @EventListener）：只做业务状态写 —— 业务回调 SPI、抄送记录落库、评审轮次关闭；
 *   ProcessNotifyListener （@Async + AFTER_COMMIT）：只做通知 —— 审批通知、问询通知、审批结果通知、取消通知、抄送通知。
 * </pre>
 *
 * 为什么这样拆：
 * <ol>
 *     <li>通知相关的工作（申报记录 Feign 读拼标题、审批人/抄送人解析查询）不该占用流程审批事务（原实现全在事务内同步执行）；</li>
 *     <li>推送本身虽是 {@code @Async}，但原先在事务内调用会**立即入队** —— 事务回滚通知照样发出去，
 *         移到提交后即修正为"回滚不发通知"；</li>
 *     <li>通知读取到的流程/业务状态一定是**已提交**的。</li>
 * </ol>
 *
 * 失败处理：每个 handler 自行 try/catch 落 error 日志（含 processId / subjectId / 通知类型），
 * <b>不把异常抛回调用线程</b>，避免通知失败影响审批结果。
 * <p>
 * 注：流程事件均为 {@code ApplicationEvent} 子类且未实现 {@code InvokeAsync}，
 * {@code EventConfig} 的自定义 multicaster 对此类事件同步派发，故 {@code AFTER_COMMIT} 语义有效；
 * {@code fallbackExecution = true} 保证无事务上下文时按原行为立即执行。
 *
 * @author lxl
 * @since 2026-09-14
 */
@Component
public class ProcessNotifyListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProcessNotifyListener.class);
    @Resource
    private DeclareClient declareClient;
    @Resource
    private SubscribeTemplateService subscribeTemplateService;
    /**
     * 通知对象解析：按操作人类型分发，本类不判断类型
     */
    @Resource
    private OperateUserResolverRegistry operateUserResolverRegistry;

    // ──────────────────────────────────────────────
    // 节点进入 → 审批通知 + 申报问询通知
    // ──────────────────────────────────────────────
    /**
     * 事务提交后异步：节点进入时的审批通知与申报问询通知。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onNodeEntered(ProcessNodeEnteredEvent event) {
        try {
            // 结束节点不发通知（与原实现一致）
            if (ProcessNodeTypeEnum.END.getCode().equalsIgnoreCase(event.getNodeType())) {
                return;
            }
            // 审批通知（受节点「消息通知」开关控制）
            sendAuditNotify(event);
            // 申报模块：问询节点通知（同样受节点开关控制）
            sendInquiryNotify(event);
        } catch (Exception e) {
            log.error("流程通知失败（节点进入）：processId={}，nodeType={}，subjectId={}", event.getProcessId(), event.getNodeType(), event.getSubjectId(), e);
        }
    }

    private void sendAuditNotify(ProcessNodeEnteredEvent event) {
        if (!isMessageEnabled(event.getSendMessage())) {
            return;
        }
        List<Long> userIds = resolveNotifyUsers(event);
        if (CollUtil.isEmpty(userIds)) {
            return;
        }
        // 逐人 push 每人再投一个异步任务（审批组人数不定）；改为组装消息后按批交给 batchPush
        SystemMessageTypeEnum messageType = SystemMessageTypeEnum.PROCESS_AUDIT;
        for (List<Long> batch : CollUtil.split(userIds, Constants.NOTICE_BATCH_SIZE)) {
            List<XhyUserMessage> messageList = batch.stream().map(uid -> {
                XhyUserMessage message = new XhyUserMessage();
                message.setShId(event.getShId());
                message.setUserId(uid);
                message.setType(messageType.getType());
                message.setTitle(messageType.getTitle());
                message.setLinkId(event.getSubjectId());
                return message;
            }).collect(Collectors.toList());
            subscribeTemplateService.batchPush(event.getShId(), messageType.getType(), messageList, ReceiptSendTypeEnum.ALL.getId(), null);
        }
        log.debug("流程通知: PROCESS_AUDIT → {} 人, processId={}", userIds.size(), event.getProcessId());
    }

    /**
     * 下个节点为问询节点时，给操作人/组发送问询通知；标题取申报项目名（Feign 读，已在事务外）。
     */
    private void sendInquiryNotify(ProcessNodeEnteredEvent event) {
        if (!isMessageEnabled(event.getSendMessage())) {
            return;
        }
        if (!ProcessNodeTypeEnum.INQUIRY_ASK.getCode().equals(event.getNodeType()) && !ProcessNodeTypeEnum.INQUIRY_ANSWER.getCode().equals(event.getNodeType())) {
            return;
        }
        DeclareRecordVo record = declareClient.getRecordById(event.getSubjectId());
        List<Long> noticeUserIds = resolveNotifyUsers(event);
        if (CollUtil.isEmpty(noticeUserIds)) {
            return;
        }
        // 节点参数对该节点下所有通知人一致，构造一次即可
        Map<String, String> params = new HashMap<>();
        params.put("processId", String.valueOf(event.getProcessId()));
        params.put("nodeId", String.valueOf(event.getNodeId()));
        params.put("formId", String.valueOf(event.getFormId()));
        params.put("recordId", String.valueOf(event.getSubjectId()));
        params.put("nodeType", event.getNodeType());
        SystemMessageTypeEnum messageType = SystemMessageTypeEnum.PROJECT_DEC_INQUIRY_NOTICE;
        // 该类型的标题含 #{title}（申报项目名），批量路径不替每条消息拼变量，这里按项目名统一渲染好
        String projectTitle = record != null ? "【" + record.getProjectName() + "】" : "";
        String title = VarReplaceBo.builder().title(projectTitle).build().formatContent(messageType.getTitle());
        // 逐人 push 每人再投一个异步任务；改为组装消息后按批交给 batchPush
        for (List<Long> batch : CollUtil.split(noticeUserIds, Constants.NOTICE_BATCH_SIZE)) {
            List<XhyUserMessage> messageList = 
            // 问询详情跳转靠 params 上的流程/节点/表单标识，必须随消息落库（原实现 linkId 为空）
            batch.stream().map(userId -> {
                XhyUserMessage message = new XhyUserMessage();
                message.setShId(event.getShId());
                message.setUserId(userId);
                message.setType(messageType.getType());
                message.setTitle(title);
                message.setParams(params);
                return message;
            }).collect(Collectors.toList());
            subscribeTemplateService.batchPush(event.getShId(), messageType.getType(), messageList, ReceiptSendTypeEnum.ALL.getId(), null);
        }
    }

    // ──────────────────────────────────────────────
    // 审批通过 / 驳回 / 取消 → 申请人通知
    // ──────────────────────────────────────────────
    /**
     * 事务提交后异步：审批通过通知申请人（业务回调由 ProcessEventCoordinator 在事务内完成）。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onApproved(ProcessApprovedEvent event) {
        try {
            sendResultNotify(event.getShId(), event.getApplyUserId(), event.getSubjectId(), SystemMessageTypeEnum.PROCESS_PASS, event.getRemark(), event.getSendMessage());
        } catch (Exception e) {
            log.error("流程通知失败（审批通过）：processId={}，subjectId={}", event.getProcessId(), event.getSubjectId(), e);
        }
    }

    /**
     * 事务提交后异步：审批驳回通知申请人。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRejected(ProcessRejectedEvent event) {
        try {
            sendResultNotify(event.getShId(), event.getApplyUserId(), event.getSubjectId(), SystemMessageTypeEnum.PROCESS_REJECT, event.getRemark(), event.getSendMessage());
        } catch (Exception e) {
            log.error("流程通知失败（审批驳回）：processId={}，subjectId={}", event.getProcessId(), event.getSubjectId(), e);
        }
    }

    /**
     * 事务提交后异步：流程取消通知申请人。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onCancelled(ProcessCancelledEvent event) {
        try {
            if (event.getApplyUserId() == null) {
                return;
            }
            subscribeTemplateService.push(event.getShId(), event.getApplyUserId(), event.getSubjectId(), SystemMessageTypeEnum.PROCESS_REJECT, null, null);
        } catch (Exception e) {
            log.error("流程通知失败（流程取消）：processId={}，subjectId={}", event.getProcessId(), event.getSubjectId(), e);
        }
    }

    /**
     * 事务提交后异步：抄送通知（人列表由协调器随抄送记录一起给出）。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onCcNotify(ProcessCcNotifyEvent event) {
        try {
            if (CollUtil.isEmpty(event.getCcUserIds())) {
                return;
            }
            // 逐人 push 每人再投一个异步任务（批量抄送时人数不定）；改为组装消息后按批交给 batchPush
            SystemMessageTypeEnum messageType = SystemMessageTypeEnum.PROCESS_CC;
            for (List<Long> batch : CollUtil.split(event.getCcUserIds(), Constants.NOTICE_BATCH_SIZE)) {
                List<XhyUserMessage> messageList = batch.stream().map(userId -> {
                    XhyUserMessage message = new XhyUserMessage();
                    message.setShId(event.getShId());
                    message.setUserId(userId);
                    message.setType(messageType.getType());
                    message.setTitle(messageType.getTitle());
                    message.setLinkId(event.getSubjectId());
                    return message;
                }).collect(Collectors.toList());
                subscribeTemplateService.batchPush(event.getShId(), messageType.getType(), messageList, ReceiptSendTypeEnum.ALL.getId(), null);
            }
            log.debug("流程通知: PROCESS_CC → {} 人, processId={}", event.getCcUserIds().size(), event.getProcessId());
        } catch (Exception e) {
            log.error("流程通知失败（抄送）：processId={}，subjectId={}", event.getProcessId(), event.getSubjectId(), e);
        }
    }

    /**
     * 事务提交后异步：「驳回回起点」的未通过通知。
     * <p>
     * 原先散在各业务域 callback 的 {@code onRejectToApply} 里、在事务内直接推送（@Async 调用即入队，
     * 回滚也会发），现由 callback 改发本事件，统一在提交后发送。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onRejectToApplyNotify(ProcessRejectToApplyNotifyEvent event) {
        try {
            if (event.getUserId() == null) {
                return;
            }
            VarReplaceBo replaceBo = VarReplaceBo.builder().content(event.getContent()).reason(event.getReason()).build();
            subscribeTemplateService.push(event.getShId(), event.getUserId(), event.getLinkId(), event.getMessageType(), replaceBo, null);
            log.debug("流程通知: {} → userId={}", event.getMessageType().name(), event.getUserId());
        } catch (Exception e) {
            log.error("流程通知失败（驳回回起点）：linkId={}，messageType={}", event.getLinkId(), event.getMessageType(), e);
        }
    }

    // ──────────────────────────────────────────────
    // 通知人解析
    // ──────────────────────────────────────────────
    private void sendResultNotify(Integer shId, Long applyUserId, Long subjectId, SystemMessageTypeEnum type, String remark, Boolean sendMessage) {
        if (applyUserId == null || Boolean.FALSE.equals(sendMessage)) {
            return;
        }
        subscribeTemplateService.push(shId, applyUserId, subjectId, type, null, null);
        log.debug("流程通知: {} → userId={}", type.name(), applyUserId);
    }

    /**
     * 历史节点可能没有 sendMessage 值，仅显式 false 表示关闭通知。
     */
    private boolean isMessageEnabled(Boolean sendMessage) {
        return !Boolean.FALSE.equals(sendMessage);
    }

    private List<Long> resolveNotifyUsers(ProcessNodeEnteredEvent event) {
        // 取人规则全部交给操作人类型解析器：本类不再按类型分支，新增一种类型不用改这里。
        // 事件里只有流程实例的散字段（没有流程对象），缺什么由解析器按需补查。
        return operateUserResolverRegistry.notifyUserIds(OperateUserContext.builder().shId(event.getShId()).processId(event.getProcessId()).nodeId(event.getNodeId()).applyUserId(event.getApplyUserId()).operateUser(event.getOperateUser()).operateUserType(event.getOperateUserType()).build());
    }
}
