package com.shy.db.listener;

import com.shy.common.event.UserPersonInfoSyncEvent;
import com.shy.db.spi.user.UserPoolSpi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * 表单答案保存后同步用户主体信息的监听器（提交后执行）。
 * <p>
 * 背景：FormServiceImpl 原先直接调用 UserPoolSpi.updatePersonInfo，而用户写入路径会回调表单答案保存，
 * 二者互注形成 Bean 循环依赖；改为「表单侧发事件 → 用户侧监听落库」后依赖方向单向
 * （xhy Bean 循环依赖治理 #4049 环1）。
 * <p>
 * 与改造前的行为差异：① 同步动作由「表单保存事务内」变为「提交后异步执行」，同一请求内随后的用户读取
 * 可能短暂读到旧值；② 同步失败不再回滚已提交的表单答案，只记日志（无对账兜底）。
 */
@Component
public class UserPersonInfoSyncListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private UserPoolSpi userPoolSpi;

    /**
     * 表单答案提交后同步用户信息（手机号/身份证与用户表一致时，用表单答案回写 xhy_user）
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleUserPersonInfoSync(UserPersonInfoSyncEvent event) {
        if (event.getUserFormDto() == null) {
            return;
        }
        try {
            userPoolSpi.updatePersonInfo(event.getUserFormDto(), event.getOp(), event.isCheckName(), event.isAuthStatus());
        } catch (Exception e) {
            // 表单答案已提交：同步失败只记日志，避免影响已保存的数据
            logger.error("表单答案保存后同步用户信息失败, shId={}, userId={}",
                    event.getUserFormDto().getShId(), event.getUserFormDto().getUserId(), e);
        }
    }
}
