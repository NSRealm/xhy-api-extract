package com.declare.listener;

import com.declare.event.DeclareProcessEliminateEvent;
import com.declare.event.ElectionArchiveEvent;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.ProjectElectionClient;
import com.shy.common.client.VoteClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;
import java.util.List;

/**
 * declare 域异步副作用监听器：消费域内事件，在事务提交后异步执行跨服务调用。
 * <p>
 * 与 xhy-biz-order 的 {@code PayNotifyEventListener}、xhy-biz-signup 的 {@code SignUpAsyncListener} 同一范式：
 * 事件在事务提交后才触发（回滚不触发）、在异步线程执行（不阻塞请求线程、无事务资源绑定），
 * 失败只记日志、不影响已提交的业务结果；无活动事务时（定时任务、后台脚本）立即执行。
 */
@Component
public class DeclareAsyncListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ProjectElectionClient projectElectionClient;
    @Resource
    private VoteClient voteClient;
    @Resource
    private ProcessClient processClient;

    /**
     * 事务提交后异步归档旧选举 / 旧评议投票。
     * 逐条 try/catch：单条失败不影响其余条目，残留数据由巡检补偿（与原实现一致）。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleElectionArchiveEvent(ElectionArchiveEvent event) {
        List<Long> electionIds = event.getElectionIds();
        if (electionIds != null) {
            for (Long electionId : electionIds) {
                try {
                    projectElectionClient.archive(event.getShId(), electionId);
                } catch (Exception e) {
                    logger.error("归档旧差额选举失败 shId={} electionId={}", event.getShId(), electionId, e);
                }
            }
        }
        List<Long> voteGroupIds = event.getVoteGroupIds();
        if (voteGroupIds != null) {
            for (Long voteGroupId : voteGroupIds) {
                try {
                    voteClient.finalCommentArchive(event.getShId(), voteGroupId);
                } catch (Exception e) {
                    logger.error("归档旧最终评议失败 shId={} voteGroupId={}", event.getShId(), voteGroupId, e);
                }
            }
        }
    }

    /**
     * 事务提交后异步终止申报流程（淘汰）。
     * 流程已不可回滚，失败只记日志、交巡检处理 —— 与原实现语义一致，差别仅是不再阻塞请求线程。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleDeclareProcessEliminateEvent(DeclareProcessEliminateEvent event) {
        try {
            if (!processClient.batchFinish(event.getRequest(), event.getUserId())) {
                logger.error("流程淘汰失败 shId={} recordIds={}", event.getShId(), event.getRecordIds());
            }
        } catch (Exception e) {
            logger.error("流程淘汰异常 shId={} recordIds={}", event.getShId(), event.getRecordIds(), e);
        }
    }
}
