package com.shy.common.login;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.util.RedisUtil;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * 邮箱验证码校验：统一 key 读取与错误口径，但保留各入口原有的错误码/异常类型。
 *
 * <p>验证码消费时机仍由调用方控制（部分会员流程在“用户不存在/邮箱已占用”时不清码），
 * 因此 verify 不删除，成功后再调 clear。</p>
 */
@Service
public class EmailCodeGuard {

    private static final int MAX_ERRORS = 5;
    private static final long LOCK_SECONDS = 1800;

    @Resource
    private RedisUtil redisUtil;

    /**
     * 校验邮箱验证码：5 次错误后锁 30 分钟。
     *
     * @param responseStyle true=MMS 直接返回错误码（452 过期 / 433 错误 / 438 锁定）；false=会员流程抛 ValidateException
     */
    public void verify(String email, String code, boolean responseStyle) {
        String lockKey = lockKey(email, responseStyle);
        if (redisUtil.get(lockKey) != null) {
            throw lockError(responseStyle);
        }

        String errorKey = errorKey(email, responseStyle);
        Object errorTimes = redisUtil.get(errorKey);
        if (errorTimes != null && Integer.parseInt(errorTimes.toString()) >= MAX_ERRORS) {
            redisUtil.set(lockKey, 1, LOCK_SECONDS);
            throw lockError(responseStyle);
        }

        Object cached = redisUtil.get(Constants.REDIS_EMAIL_CODE_PREFIX + email);
        if (cached == null && responseStyle) {
            throw new BizException(452, "验证码已过期！");
        }
        if (cached == null || !String.valueOf(cached).equals(code)) {
            redisUtil.incr(errorKey, 1);
            redisUtil.expire(errorKey, LOCK_SECONDS);
            if (responseStyle) {
                throw new BizException(433, "验证码错误！");
            }
            throw new ValidateException("验证码错误！");
        }
    }

    public void clear(String email, boolean responseStyle) {
        redisUtil.del(Constants.REDIS_EMAIL_CODE_PREFIX + email,
                errorKey(email, responseStyle),
                lockKey(email, responseStyle));
    }

    private String errorKey(String email, boolean responseStyle) {
        return (responseStyle ? Constants.EMAIL_VERIFY_ERR_COUNT_MMS : Constants.EMAIL_VERIFY_ERR_COUNT_MEMBER) + email;
    }

    private String lockKey(String email, boolean responseStyle) {
        return (responseStyle ? Constants.EMAIL_LOCK_MMS : Constants.EMAIL_LOCK_MEMBER) + email;
    }

    private RuntimeException lockError(boolean responseStyle) {
        if (responseStyle) {
            return new BizException(438, "验证码错误次数过多，请30分钟后再试！");
        }
        return new ValidateException("验证码错误次数过多，请30分钟后再试！");
    }
}
