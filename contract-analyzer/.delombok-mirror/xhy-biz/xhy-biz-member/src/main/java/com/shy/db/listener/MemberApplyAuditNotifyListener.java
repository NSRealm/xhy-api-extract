package com.shy.db.listener;

import com.shy.db.event.MemberApplyAuditNotifyEvent;
import com.shy.db.service.MemberApplyNotifyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * member 域审核类通知的异步副作用监听器。
 * <p>
 * 与 xhy-biz-order 的 {@code PayNotifyEventListener}、xhy-biz-signup 的 {@code SignUpAsyncListener} 同一范式：
 * 事务提交后才触发（回滚不触发）、在异步线程执行（不阻塞请求线程、无事务资源绑定），失败只记日志。
 */
@Component
public class MemberApplyAuditNotifyListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private MemberApplyNotifyService memberApplyNotifyService;

    /**
     * 事务提交后异步发送入会审核结果通知（通过 / 拒绝）。
     * 提交后发送可避免"通知失败导致审核写库被回滚"，也避免事务回滚时仍把通知发出去；
     * 驳回原因随事件传递（原实现直接调用时传 null，原因会丢）。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleApplyAuditNotify(MemberApplyAuditNotifyEvent event) {
        try {
            memberApplyNotifyService.sendApplyAuditToUser(event.getApply(), event.getSmsType(), event.getReason());
        } catch (Exception e) {
            logger.error("入会审核结果通知发送失败 applyId={}",
                    event.getApply() == null ? null : event.getApply().getId(), e);
        }
    }
}
