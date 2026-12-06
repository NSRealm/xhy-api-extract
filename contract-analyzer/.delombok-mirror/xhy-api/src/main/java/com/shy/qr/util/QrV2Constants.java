package com.shy.qr.util;

/**
 * 扫码登录 v2 的 Redis key / TTL / 状态常量。
 *
 * <p>与旧扫码链路隔离：v2 票统一使用 {@code qr:v2:} 前缀，旧票仍是裸 qrId，
 * 避免“任意客户端 key”问题，也避免新旧状态机互相污染。</p>
 */
public final class QrV2Constants {

    private QrV2Constants() {
    }

    /** 票：qr:v2:{ticket} */
    public static final String TICKET_KEY_PREFIX = "qr:v2:";

    /** 扫码凭证：qr:v2:scan:{sha256(scanCode)} */
    public static final String SCAN_KEY_PREFIX = "qr:v2:scan:";

    /** 轮询锁：qr:v2:lock:{ticket} */
    public static final String LOCK_KEY_PREFIX = "qr:v2:lock:";

    /** 频控：qr:v2:rate:{scene}:{suffix} */
    public static final String RATE_KEY_PREFIX = "qr:v2:rate:";

    /** 票有效期 300s（与旧票一致） */
    public static final long TICKET_TTL_SECONDS = 300L;

    /** 扫码凭证有效期 60s */
    public static final long SCAN_TTL_SECONDS = 60L;

    /** 轮询锁 60s */
    public static final long LOCK_TTL_MILLIS = 60_000L;

    public static final String STATUS_WAIT = "WAIT";
    public static final String STATUS_SCANNED = "SCANNED";
    public static final String STATUS_CONSUMED = "CONSUMED";

    /** 扫码身份来自 scanCode（服务端签发） */
    public static final String PROOF_SCAN_CODE = "SCAN_CODE";
    /** 旧票由 v2 scan 写入 */
    public static final String PROOF_LEGACY = "LEGACY";

    /** 兼容旧客户端/手工传入的 v2_ 前缀；新二维码不再使用该前缀 */
    public static final String QR_VERSION_PREFIX = "v2_";

    /** 小程序扫码页 */
    public static final String MINA_SCAN_PAGE = "package-scancode/pages/login/login";
}
