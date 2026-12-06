package com.shy.common.util;

import com.shy.common.exception.BizException;

public class AssertUtils {
    public AssertUtils() {
    }

    public static void check(boolean expression, String message) {
        if (!expression) {
            throw new BizException(message);
        }
    }

    public static void check(boolean expression, String message, Object... args) {
        if (!expression) {
            throw new BizException(String.format(message, args));
        }
    }

    public static void check(boolean expression, String message, Object arg) {
        if (!expression) {
            throw new BizException(String.format(message, arg));
        }
    }

    public static void error(boolean expression, String message, Object... args) {
        if (expression) {
            throw new BizException(message, args);
        }
    }

    public static void notNull(Object object, String name) {
        if (object == null) {
            throw new BizException(name + "不能为空");
        }
    }

    public static void notBlank(String s, String name) {
        if (CommonUtil.isBlank(s)) {
            throw new BizException(name + "不能为空");
        }
    }

    public static String throwMsg(Boolean throwException, String errorMsg){
        if(throwException != null && throwException){
            throw new BizException(errorMsg);
        }
        return null;
    }
}