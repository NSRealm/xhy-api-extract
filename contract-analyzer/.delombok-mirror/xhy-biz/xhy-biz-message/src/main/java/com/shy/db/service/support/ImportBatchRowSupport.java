package com.shy.db.service.support;

import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 导入名单行的结构解析与占位符替换（批量短信与回执消息共用）。
 * <p>
 * 名单行的形态由导入接口决定，两类结构都要兼容：
 * <ul>
 *     <li><b>短信导入</b>（`uploadSmsTemplate`，isMsgNotify=false）：扁平行 —— 直接是「列名 → 单元格文本」；</li>
 *     <li><b>消息导入</b>（`uploadMessageTemplate`，isMsgNotify=true）：{@code {userInfo, excelUserInfo}}，
 *         表格列在内层，外层是导入时匹配到的系统用户。</li>
 * </ul>
 * 名单经 Redis 暂存 + JSON 反序列化后，嵌套对象是 Map（JSONObject），因此这里按 Map 取值即可。
 */
public final class ImportBatchRowSupport {

    /**
     * 占位符：`#{列名}`。
     * <p>刻意与改动前前端的 `contentUrl.replace(/#\{(.*?)\}/g, …)` 逐字对齐：非贪婪、`.` 不跨行、
     * 只替换一轮（单元格内容里再出现 `#{…}` 不会被二次替换）。
     */
    private static final Pattern PLACEHOLDER_PATTERN = Pattern.compile("#\\{(.*?)\\}");

    private ImportBatchRowSupport() {
    }

    /** 取「列名 → 单元格文本」：嵌套结构取内层 excelUserInfo，扁平行原样返回 */
    public static Map<String, Object> excelRow(Map<String, Object> row) {
        Map<String, Object> excelRow = asMap(row.get("excelUserInfo"));
        return excelRow == null ? row : excelRow;
    }

    /** 取导入时匹配到的系统用户信息；表格里没匹配到用户（不在系统内）时为 null */
    public static Map<String, Object> userInfo(Map<String, Object> row) {
        return asMap(row.get("userInfo"));
    }

    /** 取该行匹配到的用户 id；未匹配到用户时为 null */
    public static Long userId(Map<String, Object> row) {
        Map<String, Object> userInfo = userInfo(row);
        return userInfo == null ? null : asLong(userInfo.get("id"));
    }

    /**
     * 按 `#{列名}` 替换成该行的单元格文本（缺失的列替换为空串）。
     * <p>对应前端 `row[key] || ''` 的口径，用于 Excel 模板消息"每人一份正文"在服务端渲染。
     */
    public static String renderPlaceholders(String template, Map<String, Object> excelRow) {
        if (StrUtil.isBlank(template) || excelRow == null || excelRow.isEmpty()) {
            return template;
        }
        Matcher matcher = PLACEHOLDER_PATTERN.matcher(template);
        // quoteReplacement：单元格文本里的 $ 与 \ 按字面量写入（JS 用函数替换时同样不解释 $）
        StringBuffer rendered = new StringBuffer(template.length());
        while (matcher.find()) {
            Object value = excelRow.get(matcher.group(1));
            matcher.appendReplacement(rendered, Matcher.quoteReplacement(value == null ? "" : value.toString()));
        }
        matcher.appendTail(rendered);
        return rendered.toString();
    }

    /** 值 → 文本；空值（null/空白）返回 defaultText —— 对应前端 `xx || 默认值` 的口径 */
    public static String textOr(Object value, String defaultText) {
        if (value == null) {
            return defaultText;
        }
        String text = value.toString();
        return StrUtil.isBlank(text) ? defaultText : text;
    }

    /** 转成 {列名 → 字符串值} 的映射（占位符替换用；null 单元格落成空串） */
    public static Map<String, String> toStringMap(Map<String, Object> excelRow) {
        Map<String, String> fieldMap = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : excelRow.entrySet()) {
            if (StrUtil.isBlank(entry.getKey())) {
                continue;
            }
            fieldMap.put(entry.getKey(), entry.getValue() == null ? "" : entry.getValue().toString());
        }
        return fieldMap;
    }

    /** Map 值安全转 Map：JSON 反序列化出来的嵌套对象本身即 Map；结构不符合预期时返回 null */
    @SuppressWarnings("unchecked")
    private static Map<String, Object> asMap(Object value) {
        return value instanceof Map ? (Map<String, Object>) value : null;
    }

    /** 数值安全转 Long：JSON 反序列化后整数可能是 Integer/Long，结构异常时返回 null */
    private static Long asLong(Object value) {
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return value == null ? null : NumberUtil.parseLong(value.toString(), null);
    }
}
