package com.shy.common.util;

import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Emoji 工具类
 */
public class EmojiUtil {

    /**
     * CJK Unified Ideographs Extension B–H（补充平面扩展汉字），与小程序签名字符串编码范围对齐。
     */
    private static final String CJK_UNIFIED_IDEOGRAPH_EXT_BLOCKS =
        "[\\x{20000}-\\x{2A6DF}]|" +   // Extension B
        "[\\x{2A700}-\\x{2B73F}]|" +   // Extension C
        "[\\x{2B740}-\\x{2B81F}]|" +   // Extension D
        "[\\x{2B820}-\\x{2CEAF}]|" +   // Extension E
        "[\\x{2CEB0}-\\x{2EBEF}]|" +   // Extension F
        "[\\x{30000}-\\x{3134F}]|" +   // Extension G
        "[\\x{31350}-\\x{323AF}]";     // Extension H

    // 常见的 emoji 正则表达式模式（使用 Java 兼容的语法）
    private static final Pattern EMOJI_PATTERN = Pattern.compile(
        "[\\uD83D\\uDE00-\\uD83D\\uDE4F]|" +  // 表情符号 (U+1F600-U+1F64F)
        "[\\uD83C\\uDF00-\\uD83D\\uDDFF]|" +  // 符号和象形文字 (U+1F300-U+1F5FF)
        "[\\uD83D\\uDE80-\\uD83D\\uDEFF]|" +  // 交通和地图符号 (U+1F680-U+1F6FF)
        "[\\uD83D\\uDF00-\\uD83D\\uDF7F]|" +  // 炼金术符号 (U+1F700-U+1F77F)
        "[\\uD83D\\uDF80-\\uD83D\\uDFFF]|" +  // 几何图形扩展 (U+1F780-U+1F7FF)
        "[\\uD83E\\uDC00-\\uD83E\\uDCFF]|" +  // 补充箭头-C (U+1F800-U+1F8FF)
        "[\\uD83E\\uDD00-\\uD83E\\uDDFF]|" +  // 补充符号和象形文字 (U+1F900-U+1F9FF)
        "[\\uD83E\\uDE00-\\uD83E\\uDE6F]|" +  // 象棋符号 (U+1FA00-U+1FA6F)
        "[\\uD83E\\uDE70-\\uD83E\\uDEFF]|" +  // 符号和象形文字扩展-A (U+1FA70-U+1FAFF)
        "[\\u2600-\\u26FF]|" +                // 杂项符号
        "[\\u2700-\\u27BF]|" +                // 装饰符号
        "[\\uD83C\\uDC18-\\uD83C\\uDCFF]|" +  // 扑克牌 (U+1F018-U+1F0FF)
        "[\\uD83C\\uDDE0-\\uD83C\\uDDFF]|" +  // 区域指示符号 (U+1F1E0-U+1F1FF)
        CJK_UNIFIED_IDEOGRAPH_EXT_BLOCKS
    );

    // 更全面的 emoji 正则表达式（使用 Java 兼容的语法）
    private static final Pattern COMPREHENSIVE_EMOJI_PATTERN = Pattern.compile(
        "[\\uD83D\\uDE00-\\uD83D\\uDE4F]|" +  // 表情符号 (U+1F600-U+1F64F)
        "[\\uD83C\\uDF00-\\uD83D\\uDDFF]|" +  // 符号和象形文字 (U+1F300-U+1F5FF)
        "[\\uD83D\\uDE80-\\uD83D\\uDEFF]|" +  // 交通和地图符号 (U+1F680-U+1F6FF)
        "[\\uD83D\\uDF00-\\uD83D\\uDF7F]|" +  // 炼金术符号 (U+1F700-U+1F77F)
        "[\\uD83D\\uDF80-\\uD83D\\uDFFF]|" +  // 几何图形扩展 (U+1F780-U+1F7FF)
        "[\\uD83E\\uDC00-\\uD83E\\uDCFF]|" +  // 补充箭头-C (U+1F800-U+1F8FF)
        "[\\uD83E\\uDD00-\\uD83E\\uDDFF]|" +  // 补充符号和象形文字 (U+1F900-U+1F9FF)
        "[\\uD83E\\uDE00-\\uD83E\\uDE6F]|" +  // 象棋符号 (U+1FA00-U+1FA6F)
        "[\\uD83E\\uDE70-\\uD83E\\uDEFF]|" +  // 符号和象形文字扩展-A (U+1FA70-U+1FAFF)
        "[\\u2600-\\u26FF]|" +                // 杂项符号
        "[\\u2700-\\u27BF]|" +                // 装饰符号
        "[\\uD83C\\uDC18-\\uD83C\\uDCFF]|" +  // 扑克牌 (U+1F018-U+1F0FF)
        "[\\uD83C\\uDDE0-\\uD83C\\uDDFF]|" +  // 区域指示符号 (U+1F1E0-U+1F1FF)
        "[\\uD83C\\uDD70-\\uD83C\\uDE51]|" +  // 封闭字母数字补充 (U+1F170-U+1F251)
        "[\\uD83C\\uDC04]|" +                 // 麻将牌 (U+1F004)
        "[\\uD83C\\uDCCF]|" +                 // 扑克牌 (U+1F0CF)
        CJK_UNIFIED_IDEOGRAPH_EXT_BLOCKS
    );

    /**
     * 判断字符串中是否包含 emoji（简单版本）
     * 
     * @param text 要检查的字符串
     * @return 如果包含 emoji 返回 true，否则返回 false
     */
    public static boolean containsEmoji(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return EMOJI_PATTERN.matcher(text).find();
    }

    /**
     * 判断字符串中是否包含 emoji（全面版本）
     * 
     * @param text 要检查的字符串
     * @return 如果包含 emoji 返回 true，否则返回 false
     */
    public static boolean containsEmojiComprehensive(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return COMPREHENSIVE_EMOJI_PATTERN.matcher(text).find();
    }

    /**
     * 使用 Unicode 码点判断是否包含 emoji
     * 
     * @param text 要检查的字符串
     * @return 如果包含 emoji 返回 true，否则返回 false
     */
    public static boolean containsEmojiByCodePoint(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        return text.codePoints().anyMatch(EmojiUtil::isEmojiCodePoint);
    }

    /**
     * 判断单个 Unicode 码点是否为 emoji
     * 
     * @param codePoint Unicode 码点
     * @return 如果是 emoji 返回 true，否则返回 false
     */
    public static boolean isEmojiCodePoint(int codePoint) {
        return (codePoint >= 0x1F600 && codePoint <= 0x1F64F) ||  // 表情符号
               (codePoint >= 0x1F300 && codePoint <= 0x1F5FF) ||  // 符号和象形文字
               (codePoint >= 0x1F680 && codePoint <= 0x1F6FF) ||  // 交通和地图符号
               (codePoint >= 0x1F700 && codePoint <= 0x1F77F) ||  // 炼金术符号
               (codePoint >= 0x1F780 && codePoint <= 0x1F7FF) ||  // 几何图形扩展
               (codePoint >= 0x1F800 && codePoint <= 0x1F8FF) ||  // 补充箭头-C
               (codePoint >= 0x1F900 && codePoint <= 0x1F9FF) ||  // 补充符号和象形文字
               (codePoint >= 0x1FA00 && codePoint <= 0x1FA6F) ||  // 象棋符号
               (codePoint >= 0x1FA70 && codePoint <= 0x1FAFF) ||  // 符号和象形文字扩展-A
               (codePoint >= 0x2600 && codePoint <= 0x26FF) ||     // 杂项符号
               (codePoint >= 0x2700 && codePoint <= 0x27BF) ||     // 装饰符号
               (codePoint >= 0x1F018 && codePoint <= 0x1F0FF) ||   // 扑克牌
               (codePoint >= 0x1F1E0 && codePoint <= 0x1F1FF) ||   // 区域指示符号
               (codePoint >= 0x1F170 && codePoint <= 0x1F251) ||   // 封闭字母数字补充
               (codePoint >= 0xFE00 && codePoint <= 0xFE0F) ||     // 变体选择器
               isCjkUnifiedIdeographExtensionCodePoint(codePoint);
    }

    /**
     * CJK 补充平面扩展汉字（Extension B–H），与 {@link #CJK_UNIFIED_IDEOGRAPH_EXT_BLOCKS} 一致。
     */
    private static boolean isCjkUnifiedIdeographExtensionCodePoint(int codePoint) {
        return (codePoint >= 0x20000 && codePoint <= 0x2A6DF)
            || (codePoint >= 0x2A700 && codePoint <= 0x2B73F)
            || (codePoint >= 0x2B740 && codePoint <= 0x2B81F)
            || (codePoint >= 0x2B820 && codePoint <= 0x2CEAF)
            || (codePoint >= 0x2CEB0 && codePoint <= 0x2EBEF)
            || (codePoint >= 0x30000 && codePoint <= 0x3134F)
            || (codePoint >= 0x31350 && codePoint <= 0x323AF);
    }

    /**
     * 获取字符串中 emoji 的数量
     * 
     * @param text 要检查的字符串
     * @return emoji 的数量
     */
    public static int getEmojiCount(String text) {
        if (text == null || text.isEmpty()) {
            return 0;
        }
        return (int) text.codePoints().filter(EmojiUtil::isEmojiCodePoint).count();
    }

    /**
     * 移除字符串中的所有 emoji
     * 
     * @param text 要处理的字符串
     * @return 移除 emoji 后的字符串
     */
    public static String removeEmojis(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return text.codePoints()
                .filter(codePoint -> !isEmojiCodePoint(codePoint))
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }

    /**
     * 提取字符串中的所有 emoji
     * 
     * @param text 要处理的字符串
     * @return 包含所有 emoji 的字符串
     */
    public static String extractEmojis(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        return text.codePoints()
                .filter(EmojiUtil::isEmojiCodePoint)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append)
                .toString();
    }

    /**
     * 只编码 emoji，其他字符保持不变
     * 
     * @param text 要处理的字符串
     * @return 只编码了 emoji 的字符串
     */
    public static String encodeOnlyEmojis(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder result = new StringBuilder();
        
        text.codePoints().forEach(codePoint -> {
            if (isEmojiCodePoint(codePoint)) {
                // 对 emoji 进行 URL 编码
                String emoji = new String(Character.toChars(codePoint));
                result.append(encodeEmoji(emoji));
            } else {
                // 非 emoji 字符直接添加
                result.appendCodePoint(codePoint);
            }
        });
        
        return result.toString();
    }

    /**
     * 编码单个 emoji 字符
     * 
     * @param emoji emoji 字符串
     * @return 编码后的字符串
     */
    private static String encodeEmoji(String emoji) {
        try {
            // 使用 UTF-8 编码，然后进行 URL 编码
            byte[] bytes = emoji.getBytes(StandardCharsets.UTF_8);
            StringBuilder encoded = new StringBuilder();
            for (byte b : bytes) {
                encoded.append(String.format("%%%02X", b & 0xFF));
            }
            return encoded.toString();
        } catch (Exception e) {
            // 编码失败时返回原字符串
            return emoji;
        }
    }

    /**
     * 只编码 emoji 的简化版本（使用预编译正则表达式，性能更好）
     * 
     * @param text 要处理的字符串
     * @return 只编码了 emoji 的字符串
     */
    public static String encodeOnlyEmojisOptimized(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // 使用正则表达式替换所有 emoji
        Matcher matcher = EMOJI_PATTERN.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String emoji = matcher.group();
            matcher.appendReplacement(result, Matcher.quoteReplacement(encodeEmoji(emoji)));
        }
        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * 只编码 emoji 的全面版本（使用更全面的正则表达式）
     * 
     * @param text 要处理的字符串
     * @return 只编码了 emoji 的字符串
     */
    public static String encodeOnlyEmojisComprehensive(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        // 使用全面的正则表达式替换所有 emoji
        Matcher matcher = COMPREHENSIVE_EMOJI_PATTERN.matcher(text);
        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String emoji = matcher.group();
            matcher.appendReplacement(result, Matcher.quoteReplacement(encodeEmoji(emoji)));
        }
        matcher.appendTail(result);
        return result.toString();
    }
    
    /**
     * 处理复合 emoji（包含变体选择器的 emoji）
     * 
     * @param text 要处理的字符串
     * @return 处理后的字符串
     */
    public static String encodeCompoundEmojis(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        StringBuilder result = new StringBuilder();
        int[] codePoints = text.codePoints().toArray();
        
        for (int i = 0; i < codePoints.length; i++) {
            int codePoint = codePoints[i];
            
            // 检查当前码点是否为 emoji 基础字符
            if (isEmojiBaseCodePoint(codePoint)) {
                // 检查下一个码点是否为变体选择器
                if (i + 1 < codePoints.length && isVariantSelector(codePoints[i + 1])) {
                    // 处理复合 emoji（基础字符 + 变体选择器）
                    String compoundEmoji = new String(Character.toChars(codePoint)) + 
                                        new String(Character.toChars(codePoints[i + 1]));
                    result.append(encodeEmoji(compoundEmoji));
                    i++; // 跳过变体选择器
                } else {
                    // 处理单独的 emoji 基础字符
                    result.append(encodeEmoji(new String(Character.toChars(codePoint))));
                }
            } else if (isEmojiCodePoint(codePoint)) {
                // 处理其他 emoji 字符
                result.append(encodeEmoji(new String(Character.toChars(codePoint))));
            } else {
                // 非 emoji 字符直接添加
                result.appendCodePoint(codePoint);
            }
        }
        
        return result.toString();
    }
    
    /**
     * 判断是否为 emoji 基础字符（不包含变体选择器）
     * 
     * @param codePoint Unicode 码点
     * @return 如果是 emoji 基础字符返回 true
     */
    private static boolean isEmojiBaseCodePoint(int codePoint) {
        return (codePoint >= 0x1F600 && codePoint <= 0x1F64F) ||  // 表情符号
               (codePoint >= 0x1F300 && codePoint <= 0x1F5FF) ||  // 符号和象形文字
               (codePoint >= 0x1F680 && codePoint <= 0x1F6FF) ||  // 交通和地图符号
               (codePoint >= 0x1F700 && codePoint <= 0x1F77F) ||  // 炼金术符号
               (codePoint >= 0x1F780 && codePoint <= 0x1F7FF) ||  // 几何图形扩展
               (codePoint >= 0x1F800 && codePoint <= 0x1F8FF) ||  // 补充箭头-C
               (codePoint >= 0x1F900 && codePoint <= 0x1F9FF) ||  // 补充符号和象形文字
               (codePoint >= 0x1FA00 && codePoint <= 0x1FA6F) ||  // 象棋符号
               (codePoint >= 0x1FA70 && codePoint <= 0x1FAFF) ||  // 符号和象形文字扩展-A
               (codePoint >= 0x2600 && codePoint <= 0x26FF) ||     // 杂项符号
               (codePoint >= 0x2700 && codePoint <= 0x27BF) ||     // 装饰符号
               (codePoint >= 0x1F018 && codePoint <= 0x1F0FF) ||   // 扑克牌
               (codePoint >= 0x1F1E0 && codePoint <= 0x1F1FF) ||   // 区域指示符号
               (codePoint >= 0x1F170 && codePoint <= 0x1F251) ||   // 封闭字母数字补充
               isCjkUnifiedIdeographExtensionCodePoint(codePoint);
    }
    
    /**
     * 判断是否为变体选择器
     * 
     * @param codePoint Unicode 码点
     * @return 如果是变体选择器返回 true
     */
    private static boolean isVariantSelector(int codePoint) {
        return codePoint >= 0xFE00 && codePoint <= 0xFE0F;
    }
}
