package com.shy.common.exception;

import cn.hutool.core.exceptions.ValidateException;

/**
 * @author lxl
 * @date 2022/7/14
 * @desc
 */
public class BizException extends ValidateException {
    public BizException() {
    }

    public BizException(String msg) {
        super(msg);
    }

    public BizException(String messageTemplate, Object... params) {
        super(messageTemplate, params);
    }

    public BizException(int status, String msg) {
        super(status, msg);
    }

    /**
     * 带原因抛出：需要保留 cause 的场景使用（如网络超时被上层判定为"结果未知"时，要沿因果链识别超时类型）。
     * 与 {@link #BizException(String, Object...)} 的区别只有第二个参数类型，Throwable 走这里。
     */
    public BizException(String msg, Throwable cause) {
        super(msg, cause);
    }
}
