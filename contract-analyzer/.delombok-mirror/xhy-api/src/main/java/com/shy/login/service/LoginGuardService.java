package com.shy.login.service;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.util.RedisUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 登录规则守卫：短信验证码、console 密码、MMS 单位密码、MMS 手机号密码的错误计数与锁定。
 *
 * <p>合并原 VerifyCodeGuard + PasswordAttemptGuard，减少 bean；邮箱验证码因会员端模块依赖单独保留
 * 在 common 的 EmailCodeGuard。</p>
 */
@Service
public class LoginGuardService {

    /** console 密码：现有判断是 retry > 5，即第 6 次错误后拒绝。 */
    private static final int ADMIN_MAX_ERRORS = 6;
    /** MMS 手机号密码：5 次错误后锁 30 分钟。 */
    private static final int MMS_MOBILE_MAX_ERRORS = 5;
    private static final long DEFAULT_TTL_SECONDS = 1800;

    @Resource
    private RedisUtil redisUtil;

    // ==================== 短信验证码 ====================

    /**
     * 校验短信验证码；失败抛 BizException（错误码/文案由场景配置决定）。
     * 校验成功只做“通过”，不删除验证码；由调用方在业务成功后调用 clearSms。
     */
    public void verifySms(SmsCodeScene scene, String target, String code) {
        String lockKey = scene.getLockKeyPrefix() + target;
        if (redisUtil.get(lockKey) != null) {
            throw new BizException(scene.getLockedCode(), scene.getLockedMsg());
        }

        String codeKey = scene.getCodeKeyPrefix() + target;
        Object cached = redisUtil.get(codeKey);
        if (cached == null && !scene.isExpiredAsWrong()) {
            throw new BizException(scene.getExpiredCode(), scene.getExpiredMsg());
        }

        String errorKey = scene.getErrorKeyPrefix() + target;
        Object errorTimes = redisUtil.get(errorKey);
        if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= scene.getMaxErrorsBeforeLock()) {
            redisUtil.set(lockKey, 1, scene.getLockSeconds());
            if (scene.isDeleteErrorOnLock()) {
                redisUtil.del(errorKey);
            }
            throw new BizException(scene.getCountLockCode(), scene.getCountLockMsg());
        }

        if (cached == null || !String.valueOf(cached).equals(code)) {
            redisUtil.incr(errorKey, 1);
            redisUtil.expire(errorKey, scene.getErrorTtlSeconds());
            throw new BizException(scene.getWrongCode(), scene.getWrongMsg());
        }
    }

    public void clearSms(SmsCodeScene scene, String target) {
        redisUtil.del(scene.getLockKeyPrefix() + target,
                scene.getCodeKeyPrefix() + target,
                scene.getErrorKeyPrefix() + target);
    }

    // ==================== console 密码 ====================

    public void checkAdminPassword(String account) {
        String key = Constants.PASSWORD_TRY_COUNT + account;
        Object value = redisUtil.get(key);
        if (value == null) {
            return;
        }
        int retry = Integer.parseInt(value.toString());
        if (retry >= ADMIN_MAX_ERRORS) {
            long ttl = redisUtil.getExpire(key);
            if (ttl <= 0) {
                ttl = DEFAULT_TTL_SECONDS;
            }
            throw new BizException(456, "账号或密码错误次数过多，已被锁定，请" + (ttl / 60) + "分钟之后重试！");
        }
    }

    public void failAdminPassword(String account) {
        String key = Constants.PASSWORD_TRY_COUNT + account;
        Object value = redisUtil.get(key);
        int retry = value == null ? 0 : Integer.parseInt(value.toString());
        long ttl = value == null ? DEFAULT_TTL_SECONDS : redisUtil.getExpire(key);
        if (ttl <= 0) {
            ttl = DEFAULT_TTL_SECONDS;
        }
        redisUtil.set(key, retry + 1, ttl);
    }

    public void clearAdminPassword(String account) {
        redisUtil.del(Constants.PASSWORD_TRY_COUNT + account);
    }

    // ==================== MMS 单位密码 ====================

    public void checkCompanyPassword(String account) {
        String lockKey = Constants.MOBILE_LOCK_MMS + account;
        if (redisUtil.get(lockKey) != null) {
            throw new ValidateException("密码错误次数过多，账号已被锁定，请30分钟后重试！");
        }
        String errorKey = Constants.VERIFY_ERR_COUNT_MMS + account;
        Object value = redisUtil.get(errorKey);
        if (value != null && Integer.parseInt(value.toString()) >= ADMIN_MAX_ERRORS) {
            redisUtil.set(lockKey, 1, DEFAULT_TTL_SECONDS);
            throw new ValidateException("密码错误次数超过5次，账号已被锁定，请30分钟后重试！");
        }
    }

    public void failCompanyPassword(String account) {
        String errorKey = Constants.VERIFY_ERR_COUNT_MMS + account;
        redisUtil.incr(errorKey, 1);
        redisUtil.expire(errorKey, DEFAULT_TTL_SECONDS);
    }

    public void clearCompanyPassword(String account) {
        redisUtil.del(Constants.MOBILE_LOCK_MMS + account, Constants.VERIFY_ERR_COUNT_MMS + account);
    }

    // ==================== MMS 手机号密码 ====================

    public void checkMmsMobilePassword(String mobile) {
        String lockKey = Constants.MMS_MOBILE_PASSWORD_LOCK + mobile;
        if (redisUtil.get(lockKey) != null) {
            throw new ValidateException("密码错误次数过多，账号已被锁定，请30分钟后重试！");
        }
        String errorKey = Constants.MMS_MOBILE_PASSWORD_TRY_COUNT + mobile;
        Object value = redisUtil.get(errorKey);
        if (value != null && Integer.parseInt(value.toString()) >= MMS_MOBILE_MAX_ERRORS) {
            redisUtil.set(lockKey, 1, DEFAULT_TTL_SECONDS);
            throw new ValidateException("密码错误次数超过5次，账号已被锁定，请30分钟后重试！");
        }
    }

    public void failMmsMobilePassword(String mobile) {
        String errorKey = Constants.MMS_MOBILE_PASSWORD_TRY_COUNT + mobile;
        redisUtil.incr(errorKey, 1);
        redisUtil.expire(errorKey, DEFAULT_TTL_SECONDS);
    }

    public void clearMmsMobilePassword(String mobile) {
        redisUtil.del(Constants.MMS_MOBILE_PASSWORD_LOCK + mobile,
                Constants.MMS_MOBILE_PASSWORD_TRY_COUNT + mobile);
    }
}
