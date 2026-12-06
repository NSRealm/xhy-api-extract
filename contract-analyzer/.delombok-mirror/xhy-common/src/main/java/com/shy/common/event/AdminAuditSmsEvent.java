package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 活动报名「待审核」提醒事件 —— 报名提交后需要通知商会审核管理员。
 * <p>
 * 只携带 shId：管理员列表查询、以及「同一手机号在 sms.audit.interval 内不重复提醒」的去重标记，
 * 都由监听器在事务提交后异步完成（原来这两步在报名事务内执行，会给事务增加多次 Redis 往返）。
 * 由 signup 域 {@code SignUpAsyncListener} 的 {@code @TransactionalEventListener(AFTER_COMMIT)} 监听。
 */
public class AdminAuditSmsEvent extends ApplicationEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;

    public AdminAuditSmsEvent(Integer shId) {
        super(shId);
        this.shId = shId;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }
}
