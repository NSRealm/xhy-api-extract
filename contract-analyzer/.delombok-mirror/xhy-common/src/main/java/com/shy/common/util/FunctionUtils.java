package com.shy.common.util;

import cn.hutool.core.exceptions.ValidateException;

import java.util.function.BinaryOperator;

/**
 * @author lxl
 * @Description lambada函数工具类
 * @createTime 2025年12月17日 11:38:00
 */
public class FunctionUtils {

    public static <T> BinaryOperator<T> mapMerge() {
        return (a,b) -> a;
    }

    public static <T> BinaryOperator<T> mapMergeThrow(String message) {
        return (a,b) -> {
            throw new ValidateException(message);
        };
    }

}
