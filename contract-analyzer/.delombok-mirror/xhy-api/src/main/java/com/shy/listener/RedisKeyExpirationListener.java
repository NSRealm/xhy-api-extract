package com.shy.listener;

import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.service.ExaminationService;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.SignUpRequestService;
import com.shy.db.service.SignUpUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

/**
 * Redis 键过期监听器
 * 
 * 注意：需要在 Redis 配置中开启键空间通知功能
 * 可以通过以下命令开启：
 * CONFIG SET notify-keyspace-events Ex
 * 
 * 或者在 redis.conf 中配置：
 * notify-keyspace-events Ex
 * 
 * @author lxl
 */
@Component
public class RedisKeyExpirationListener implements MessageListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RedisKeyExpirationListener.class);
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private ExaminationService examinationService;
    /**
     * 需要监听的 key 前缀白名单
     * 只有以这些前缀开头的 key 过期时才会被处理
     * 其他 key 的过期事件会被忽略，减少无效处理
     */
    private static final String[] LISTENED_KEY_PREFIXES = {"session:",  // Session 过期
    Constants.SIGN_REQUEST,  // 订单过期
    Constants.EXAMINATION_RESULT_TIMER,  // 考试倒计时
    "cache:",  // 缓存过期
    "expire:" // 其他需要监听的过期 key
    };

    // 可以根据业务需要添加更多前缀
    @Override
    public void onMessage(Message message, byte[] pattern) {
        //保证只有一台服务器处理消息
        if (!CommonUtil.isAppOne()) {
            return;
        }
        // 获取过期的 key（message.getBody() 才是过期的 key）
        String expiredKey = new String(message.getBody());
        // 获取监听的模式（通常是 __keyevent@*__:expired）
        String patternStr = new String(pattern);
        // 只处理白名单中的 key，忽略其他 key 的过期事件
        if (!isListenedKey(expiredKey)) {
            return;
        }
        log.info("Redis 键过期事件触发 - Key: {}, Pattern: {}", expiredKey, patternStr);
        // 根据 key 的前缀或规则处理不同的业务逻辑
        handleExpiredKey(expiredKey);
    }

    /**
     * 判断是否需要监听该 key 的过期事件
     * 
     * @param key Redis key
     * @return true 需要监听，false 不需要监听
     */
    private boolean isListenedKey(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        // 检查 key 是否以白名单中的前缀开头
        for (String prefix : LISTENED_KEY_PREFIXES) {
            if (key.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 处理过期的 key
     * 
     * @param expiredKey 过期的 key
     */
    private void handleExpiredKey(String expiredKey) {
        try {
            // 根据 key 前缀处理不同的业务
            if (expiredKey.startsWith("session:")) {
                handleSessionExpired(expiredKey);
            } else if (expiredKey.startsWith(Constants.SIGN_REQUEST)) {
                handleSignExpired(expiredKey);
            } else if (expiredKey.startsWith(Constants.EXAMINATION_RESULT_TIMER)) {
                handleExaminationCommit(expiredKey);
            } else if (expiredKey.startsWith("cache:")) {
                handleCacheExpired(expiredKey);
            } else if (expiredKey.startsWith("expire:")) {
                handleOtherExpired(expiredKey);
            } else {
                log.debug("处理其他类型的过期 key: {}", expiredKey);
                // 自定义处理逻辑
            }
        } catch (Exception e) {
            log.error("处理过期 key 时发生错误: {}", expiredKey, e);
        }
    }

    private void handleExaminationCommit(String expiredKey) {
        String resultIdStr = expiredKey.replace(Constants.EXAMINATION_RESULT_TIMER, "");
        examinationService.finishExamination(Long.parseLong(resultIdStr));
    }

    /**
     * 处理 session 过期
     */
    private void handleSessionExpired(String key) {
        log.info("Session 过期: {}", key);
        // 例如：清理用户在线状态、发送通知等
        // TODO: 实现具体的业务逻辑
    }

    /**
     * 处理报名过期
     */
    private void handleSignExpired(String key) {
        log.info("报名过期: {}", key);
        String requestIdStr = key.replace(Constants.SIGN_REQUEST, "");
        long requestId = Long.parseLong(requestIdStr);
        //防止回调异常导致自动退款
        XhySignUpRequest signUpRequest = signUpRequestService.getRequestById(requestId);
        if (signUpRequest != null && signUpRequest.getPyId() != null && signUpRequest.getPyId() > 0) {
            TkPayNotify notify = payNotifyService.getById(signUpRequest.getPyId());
            if (notify != null && notify.getPayStatus() == 1) {
                log.error("=======订单自动取消异常，已付款订单id:{}", signUpRequest.getPyId());
                return;
            }
        }
        signUpUserService.cancelRegistrationAll(requestId, -1L);
    }

    /**
     * 处理锁过期
     */
    private void handleLockExpired(String key) {
        log.info("分布式锁过期: {}", key);
        // 例如：记录锁超时日志、告警等
        // TODO: 实现具体的业务逻辑
    }

    /**
     * 处理缓存过期
     */
    private void handleCacheExpired(String key) {
        log.info("缓存过期: {}", key);
        // 例如：记录缓存命中率、预热缓存等
        // TODO: 实现具体的业务逻辑
    }

    /**
     * 处理其他类型的过期 key
     */
    private void handleOtherExpired(String key) {
        log.info("其他类型过期 key: {}", key);
        // TODO: 实现具体的业务逻辑
    }
}
