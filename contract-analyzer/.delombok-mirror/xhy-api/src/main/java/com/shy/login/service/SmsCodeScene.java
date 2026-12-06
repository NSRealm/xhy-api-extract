package com.shy.login.service;

import com.shy.common.enums.Constants;

/**
 * 短信验证码场景：把各入口的次数/TTL/错误码/key 前缀收口，避免各 Controller 各写一份。
 *
 * <p>数值沿用现有口径：管理员/MMS 在错误计数达到 6 后锁定（历史上用 {@code >5} 判断，所以实际第 6 次后锁），
 * 会员认领/换手机号在错误计数达到 3 后锁定；邮箱验证码不在此枚举内（由 common 的 EmailCodeGuard 处理）。</p>
 */
public enum SmsCodeScene {

    ADMIN_LOGIN(Constants.VERIFY_CODE, Constants.MOBILE_LOCK_ADMIN, Constants.VERIFY_ERR_COUNT_ADMIN,
            6, 1800, 1800,
            453, "验证码错误次数过多，手机号已被锁定！",
            452, "验证码已过期！", false,
            455, "验证码错误次数超过5次，手机号已被锁定，请30分钟后重试！",
            433, "验证码错误！", false),

    MMS_LOGIN(Constants.VERIFY_CODE, Constants.MOBILE_LOCK_MMS, Constants.VERIFY_ERR_COUNT_MMS,
            6, 1800, 1800,
            453, "验证码错误次数过多，手机号已被锁定！",
            452, "验证码已过期！", false,
            455, "验证码错误次数超过5次，手机号已被锁定，请30分钟后重试！",
            433, "验证码错误！", false),

    MEMBER_CLAIM(Constants.REDIS_SMS_CODE_PREFIX, Constants.MINA_MOBILE_LOCKED, Constants.MINA_VERIFY_CODE_ERROR,
            3, 1800, 1800,
            438, "验证码错误次数过多，请30分钟后再试！",
            0, null, true,
            438, "验证码错误次数过多，请30分钟后再试！",
            456, "验证码错误，超过3次手机号将会被锁定！", true),

    MEMBER_CHANGE_MOBILE(Constants.REDIS_SMS_CODE_PREFIX, Constants.MINA_MOBILE_LOCKED, Constants.MINA_VERIFY_CODE_ERROR,
            3, 1800, 1800,
            438, "验证码错误次数过多，请30分钟后再试！",
            0, null, true,
            438, "验证码错误次数过多，请30分钟后再试！",
            456, "验证码错误，超过3次手机号将会被锁定！", true);

    private final String codeKeyPrefix;
    private final String lockKeyPrefix;
    private final String errorKeyPrefix;
    private final int maxErrorsBeforeLock;
    private final long lockSeconds;
    private final long errorTtlSeconds;
    private final int lockedCode;
    private final String lockedMsg;
    private final int expiredCode;
    private final String expiredMsg;
    private final boolean expiredAsWrong;
    private final int countLockCode;
    private final String countLockMsg;
    private final int wrongCode;
    private final String wrongMsg;
    private final boolean deleteErrorOnLock;

    SmsCodeScene(String codeKeyPrefix, String lockKeyPrefix, String errorKeyPrefix,
                 int maxErrorsBeforeLock, long lockSeconds, long errorTtlSeconds,
                 int lockedCode, String lockedMsg,
                 int expiredCode, String expiredMsg, boolean expiredAsWrong,
                 int countLockCode, String countLockMsg,
                 int wrongCode, String wrongMsg, boolean deleteErrorOnLock) {
        this.codeKeyPrefix = codeKeyPrefix;
        this.lockKeyPrefix = lockKeyPrefix;
        this.errorKeyPrefix = errorKeyPrefix;
        this.maxErrorsBeforeLock = maxErrorsBeforeLock;
        this.lockSeconds = lockSeconds;
        this.errorTtlSeconds = errorTtlSeconds;
        this.lockedCode = lockedCode;
        this.lockedMsg = lockedMsg;
        this.expiredCode = expiredCode;
        this.expiredMsg = expiredMsg;
        this.expiredAsWrong = expiredAsWrong;
        this.countLockCode = countLockCode;
        this.countLockMsg = countLockMsg;
        this.wrongCode = wrongCode;
        this.wrongMsg = wrongMsg;
        this.deleteErrorOnLock = deleteErrorOnLock;
    }

    public String getCodeKeyPrefix() {
        return codeKeyPrefix;
    }

    public String getLockKeyPrefix() {
        return lockKeyPrefix;
    }

    public String getErrorKeyPrefix() {
        return errorKeyPrefix;
    }

    public int getMaxErrorsBeforeLock() {
        return maxErrorsBeforeLock;
    }

    public long getLockSeconds() {
        return lockSeconds;
    }

    public long getErrorTtlSeconds() {
        return errorTtlSeconds;
    }

    public int getLockedCode() {
        return lockedCode;
    }

    public String getLockedMsg() {
        return lockedMsg;
    }

    public int getExpiredCode() {
        return expiredCode;
    }

    public String getExpiredMsg() {
        return expiredMsg;
    }

    public boolean isExpiredAsWrong() {
        return expiredAsWrong;
    }

    public int getCountLockCode() {
        return countLockCode;
    }

    public String getCountLockMsg() {
        return countLockMsg;
    }

    public int getWrongCode() {
        return wrongCode;
    }

    public String getWrongMsg() {
        return wrongMsg;
    }

    public boolean isDeleteErrorOnLock() {
        return deleteErrorOnLock;
    }
}
