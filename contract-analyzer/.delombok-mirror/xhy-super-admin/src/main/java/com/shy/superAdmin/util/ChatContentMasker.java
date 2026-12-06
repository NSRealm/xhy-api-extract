package com.shy.superAdmin.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import cn.hutool.core.util.DesensitizedUtil;

/**
 * 对话原文脱敏工具（**仅详情页使用**）。
 * <p>
 * 为什么不用 {@code @Desensitization} 注解：注解式脱敏是**按字段**脱敏的（该字段整体就是手机号/身份证等），
 * 而这里手机号是**夹在一整段对话正文里**的，注解管不到——必须按文本扫描替换。
 * <p>
 * 掩码规则复用 Hutool {@link DesensitizedUtil#mobilePhone(String)}（与仓库其余脱敏同一套规则，
 * 见 {@code com.shy.common.serialize.DesensitizationSerialize}），保证展示风格一致（如 138****1234）。
 * <p>
 * 列表接口**不做掩码**：超管要靠原文检索定位问题（掩码会让关键词命中率下降）。
 */
public final class ChatContentMasker {

    /**
     * 中国大陆手机号：11 位、1 开头、第二位 3-9。
     * 前后加数字边界断言，避免把"订单号里恰好出现的 11 位数字"误判为手机号。
     */
    private static final Pattern MOBILE = Pattern.compile("(?<!\\d)1[3-9]\\d{9}(?!\\d)");

    private ChatContentMasker() {
    }

    /**
     * 对文本中出现的手机号做掩码。
     *
     * @param text 原文（可为 null）
     * @return 掩码后的文本；原文为 null/空 时原样返回
     */
    public static String maskMobile(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher matcher = MOBILE.matcher(text);
        if (!matcher.find()) {
            return text;
        }
        StringBuffer masked = new StringBuffer(text.length());
        do {
            // quoteReplacement：掩码结果里若含 $ 或 \ 也不会被当成替换模式
            matcher.appendReplacement(masked, Matcher.quoteReplacement(DesensitizedUtil.mobilePhone(matcher.group())));
        } while (matcher.find());
        matcher.appendTail(masked);
        return masked.toString();
    }
}
