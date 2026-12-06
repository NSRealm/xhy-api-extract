package com.shy.db.listener;

import com.shy.db.event.MemberApplyApprovedEvent;
import com.shy.db.service.MemberApplyCreateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * 审核通过后「建会员 + 会费/有效期」的异步副作用监听器。
 * <p>
 * 与 xhy-biz-member 既有范式一致（见 {@code MemberApplyAuditNotifyListener}）：提交后才触发（回滚不触发）、
 * 异步线程执行（不阻塞审核请求、无事务资源绑定）。真正的幂等与重试都在
 * {@link MemberApplyCreateService#ensureMemberCreated} 内完成，本类只负责兜异常与记日志 ——
 * 建会员失败不再让审核事务回滚（设计说明书 v2 §4）。
 */
@Component
public class MemberApplyApprovedListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private MemberApplyCreateService memberApplyCreateService;

    /**
     * 事务提交后异步创建会员（幂等：已建则跳过）。失败已在服务内登记待重试，这里只记日志。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleMemberApplyApproved(MemberApplyApprovedEvent event) {
        try {
            memberApplyCreateService.ensureMemberCreated(event.getApplyId());
        } catch (Exception e) {
            logger.error("审核通过后建会员失败（已登记待重试/对账补齐） shId={} applyId={}",
                    event.getShId(), event.getApplyId(), e);
        }
    }
}
