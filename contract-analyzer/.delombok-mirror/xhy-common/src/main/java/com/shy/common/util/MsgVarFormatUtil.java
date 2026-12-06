package com.shy.common.util;

/**
 * 短信 / 通知占位符格式化
 */
public final class MsgVarFormatUtil {

    private MsgVarFormatUtil() {
    }

    /**
     * 多职务时取第一个，与短信发送链路保持一致
     */
    public static String firstJobName(String jobName) {
        if (jobName == null) {
            return "";
        }
        return jobName.split(",")[0];
    }
}
