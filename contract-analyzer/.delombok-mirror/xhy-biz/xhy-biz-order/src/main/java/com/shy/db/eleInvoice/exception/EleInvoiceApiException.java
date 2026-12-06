package com.shy.db.eleInvoice.exception;

import com.shy.common.exception.BizException;

/**
 * 第三方电子发票接口业务失败（携带厂商返回码与出错动作）。
 * <p>
 * 继承 {@link BizException}，对外的错误码与用户可见文案与原有抛出方式完全一致；
 * 额外字段只用于自动开票失败分类与日志定位——厂商把"未授权/税局异常"塞在 msg 里时，
 * 除了文案还有码可依，后续可根据真实日志把已知码固化成白名单。
 */
public class EleInvoiceApiException extends BizException {
    /**
     * 厂商业务码（如票税通响应里的 code），取不到时为 null
     */
    private final String apiCode;
    /**
     * 厂商原始返回文案（未做用户文案清洗，仅用于排查与分类）
     */
    private final String apiMsg;
    /**
     * 出错的动作/接口地址片段（已脱敏），用于日志定位
     */
    private final String apiAction;

    /**
     * @param message   对外用户可见文案（与原来抛 BizException 时保持一致）
     * @param apiAction 出错动作/接口地址片段（已脱敏）
     * @param apiCode   厂商业务码，可为 null
     * @param apiMsg    厂商原始返回文案，可为 null
     */
    public EleInvoiceApiException(String message, String apiAction, String apiCode, String apiMsg) {
        super(message);
        this.apiAction = apiAction;
        this.apiCode = apiCode;
        this.apiMsg = apiMsg;
    }

    /**
     * 厂商业务码（如票税通响应里的 code），取不到时为 null
     */
    public String getApiCode() {
        return this.apiCode;
    }

    /**
     * 厂商原始返回文案（未做用户文案清洗，仅用于排查与分类）
     */
    public String getApiMsg() {
        return this.apiMsg;
    }

    /**
     * 出错的动作/接口地址片段（已脱敏），用于日志定位
     */
    public String getApiAction() {
        return this.apiAction;
    }
}
