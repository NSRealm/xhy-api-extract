package com.shy.db.eleInvoice.dto;

/**
 * 自动开票账号的授权（登录）态。
 * 自动开票失败登记重试任务前，用它取证"到底是不是账号未授权"，避免仅凭第三方文案猜测失败原因。
 */
public enum LoginAuthState {

    /** 登录态正常：失败与授权无关 */
    AUTHORIZED,
    /** 需要重新登录授权（票税通 getLoginAuthStatus 返回 state=Y） */
    NEED_LOGIN,
    /** 需要人脸识别验证（票税通 getLoginAuthStatus 返回 sfsl=Y） */
    NEED_FACE,
    /** 探不到状态（未实现探测、接口异常、无开票设备等）：按未知处理，走慢速兜底 */
    UNKNOWN;

    /**
     * 是否明确不可用（需重新登录 / 需人脸）：
     * 这两种状态下继续提交开票必然失败，应等授权恢复后再重跑，而不是按次数硬试。
     */
    public boolean isUnavailable() {
        return this == NEED_LOGIN || this == NEED_FACE;
    }
}
