package com.shy.db.listener;

import com.shy.common.event.UserPointAutoGrantEvent;
import com.shy.db.service.UserPointAutoGrantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 自动加积分事件的「提交后异步」监听（point 域）。
 * <p>
 * 为什么单独建监听器而不是让业务域直接注入积分服务（#4049 环治理）：发布方
 * （如 member 域 LoginService）直连 UserPointAutoGrantService 这条 eager 边，会把
 * 「会员 → 积分 → 专家/证书 → 会员」整张依赖图拉成一个装配环；改成事件后依赖只由本监听器
 * 单向指向积分服务，环被打断，发布方的 @Lazy 才能删掉。
 * <p>
 * 必须"提交后"发：加分读的是落库后的最新会籍状态，且发布方事务回滚时不应留下积分；
 * fallbackExecution = true 保证发布方没有事务时照旧立即触发（与原直调行为一致）。
 * <p>
 * 注意：这里必须经注入的代理调用 addUserPoint（不能自调用），否则 @Async 与
 * {@code @DataSource(WRITE)} 都会被绕过，积分写入会落到只读库。
 */
@Component
public class UserPointAutoGrantListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserPointAutoGrantListener.class);
    @Autowired
    private UserPointAutoGrantService userPointAutoGrantService;

    /**
     * 积分是展示型数据，失败只记日志，不影响已完成的业务主流程
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onUserPointAutoGrant(UserPointAutoGrantEvent event) {
        try {
            userPointAutoGrantService.addUserPoint(event.getShId(), event.getMemberId(), event.getUserId(), event.getSubjectId(), event.getPointEnum());
        } catch (Exception e) {
            log.error("自动加积分失败, shId={}, userId={}, pointEnum={}", event.getShId(), event.getUserId(), event.getPointEnum(), e);
        }
    }
}
