package com.shy.common.exception;

import cn.hutool.core.exceptions.ValidateException;

/**
 * @author lxl
 * @date 2022/7/14
 * @desc
 */
public class PayBizException extends RuntimeException {
    public PayBizException(String msg, Throwable cause) {
        super(msg, cause);
    }


}
