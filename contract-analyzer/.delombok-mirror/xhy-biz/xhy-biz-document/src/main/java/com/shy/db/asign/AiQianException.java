package com.shy.db.asign;

import com.shy.common.exception.BizException;

/**
 * 爱签调用异常：{@code message} = 爱签返回的原文 + 原始 code（如 {@code 企业成员无印章使用权限（105502）}），
 * 上层直接展示/落库，**不翻译、不追加操作建议**。
 * {@code code} 单独留一份，供日志与分支判断（如回调验签失败码）使用。
 */
public class AiQianException extends BizException {

    private static final long serialVersionUID = 1L;

    /** 爱签原始业务码（网络/解析失败时为空） */
    private final String code;

    public AiQianException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
