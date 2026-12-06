package com.shy.db.service.support;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.service.TaskService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * 项目申报表决的自动通知：发起、补充投票人时给对应投票人发「任务通知」。
 * <p>
 * 统一复用 TASK(85)，标题固定「您有新的任务，请点击查看处理！」；通道固定
 * {@link ReceiptSendTypeEnum#WX}（站内+微信），不发短信——短信用投票人管理里的手动提醒。
 * <p>
 * 只在项目申报表决的 4 个入口调用，不影响活动表决 / 任职投票 / 其他任务通知。
 * 必须在事务提交后发送，并放到独立线程：afterCommit 阶段事务资源仍绑定，
 * 直接查库/写消息会命中已提交事务的连接。
 */
@Component
public class VoteNoticeSupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VoteNoticeSupport.class);
    /**
     * 只发站内+微信，跳过短信
     */
    private static final int SEND_TYPE_WX_ONLY = ReceiptSendTypeEnum.WX.getId();
    @Resource
    private TaskService taskService;

    /**
     * 事务提交后给本次投票任务的部分执行人发通知。
     *
     * @param shId    协会
     * @param taskId  投票任务
     * @param userIds 需要通知的投票人（发起=全部，补人=本次新增）
     */
    public void notifyAfterCommit(Integer shId, Long taskId, List<Long> userIds) {
        if (shId == null || taskId == null || CollUtil.isEmpty(userIds)) {
            return;
        }
        List<Long> distinctUserIds = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (distinctUserIds.isEmpty()) {
            return;
        }
        Runnable action = () -> {
            try {
                List<Long> executorIds = executorIdsOf(shId, taskId, distinctUserIds);
                if (executorIds.isEmpty()) {
                    return;
                }
                taskService.noticeBatch(shId, taskId, executorIds, SEND_TYPE_WX_ONLY);
            } catch (Exception e) {
                // 通知是副作用，失败只记日志，不影响发起/补人结果
                log.warn("项目申报表决通知发送失败 shId={}, taskId={}", shId, taskId, e);
            }
        };
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    // 独立线程执行：afterCommit 阶段事务资源仍绑定，不能直接查库/写消息
                    CompletableFuture.runAsync(action);
                }
            });
        } else {
            CompletableFuture.runAsync(action);
        }
    }

    private List<Long> executorIdsOf(Integer shId, Long taskId, List<Long> userIds) {
        List<TaskExecutorVo> executors = taskService.getTaskExecutorList(shId, taskId);
        if (CollUtil.isEmpty(executors)) {
            return Collections.emptyList();
        }
        return executors.stream().filter(executor -> executor.getSubjectId() != null && userIds.contains(executor.getSubjectId())).filter(executor -> !Integer.valueOf(-1).equals(executor.getExecuteStatusCode())).map(TaskExecutorVo::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }
}
