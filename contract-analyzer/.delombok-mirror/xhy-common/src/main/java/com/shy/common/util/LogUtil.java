package com.shy.common.util;

/**
 * @author lxl
 * @Description 打印方法调用栈
 * @createTime 2025年05月14日 14:26:00
 */
public class LogUtil {

    public static String getCallChain() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        StringBuilder sb = new StringBuilder();
        // 跳过日志工具类自身的方法
        for (int i = 2; i < stackTrace.length; i++) {
            StackTraceElement element = stackTrace[i];
            sb.append(element.getClassName())
                    .append("#").append(element.getMethodName())
                    .append(" (Line ").append(element.getLineNumber()).append(")\n");
        }
        return sb.toString();
    }
}
