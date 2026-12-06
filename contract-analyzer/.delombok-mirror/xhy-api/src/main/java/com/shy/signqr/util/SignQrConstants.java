package com.shy.signqr.util;

/**
 * 扫码签名票据常量：Redis 存哈希，PC 生成、手机提交、PC 轮询。
 */
public final class SignQrConstants {

    private SignQrConstants() {
    }

    /** 票据 key：sign:qr:{ticket} */
    public static final String TICKET_KEY_PREFIX = "sign:qr:";

    /** 创建频控 key：sign:qr:rate:{userId} */
    public static final String RATE_KEY_PREFIX = "sign:qr:rate:";

    /** 提交锁 key：sign:qr:lock:{ticket} */
    public static final String LOCK_KEY_PREFIX = "sign:qr:lock:";

    /** 票据有效期 300 秒 */
    public static final long TICKET_TTL_SECONDS = 300L;

    /** 每用户每分钟最多创建 10 个签名码 */
    public static final long CREATE_LIMIT_PER_MINUTE = 10L;

    public static final String STATUS_WAIT = "wait";
    public static final String STATUS_SCANNED = "scanned";
    public static final String STATUS_SIGNED = "signed";
    public static final String STATUS_EXPIRED = "expired";

    /** 小程序码 scene 前缀，与扫码登录 v2_ 区分 */
    public static final String SCENE_PREFIX = "sq_";

    /** 小程序签名页 */
    public static final String SIGN_PAGE = "package-utils/pages/signaImg/signaImg";

    /** 支持扫码签名的小程序最低版本 */
    public static final String MIN_MINA_VERSION = "5.10";
}
