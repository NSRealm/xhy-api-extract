package com.shy.common.util;

import com.shy.common.entity.FormParamLimit;
import com.shy.common.enums.FormFieldTypeEnum;
import org.apache.commons.lang3.StringUtils;

/**
 * 表单日期「至今」约定值。
 *
 * <p>存储值：day=9998-12-31、month=9998-12、year=9998；展示/导出统一为「至今」。
 * 与会费域的 9999 年段（永久有效）区分，避免前端 {@code startsWith('9999')} 误判。</p>
 */
public final class FormDateUtils {

    /** 至今（年月日粒度） */
    public static final String PRESENT_DAY = "9998-12-31";
    /** 至今（年月粒度） */
    public static final String PRESENT_MONTH = "9998-12";
    /** 至今（年粒度） */
    public static final String PRESENT_YEAR = "9998";
    /** 展示文案 */
    public static final String PRESENT_TEXT = "至今";

    private FormDateUtils() {
    }

    /**
     * 是否「至今」约定值。
     */
    public static boolean isPresent(String value) {
        return PRESENT_DAY.equals(value) || PRESENT_MONTH.equals(value) || PRESENT_YEAR.equals(value);
    }

    /**
     * 按日期粒度返回「至今」存储值。
     */
    public static String presentValue(String dateSize) {
        if ("month".equals(dateSize)) {
            return PRESENT_MONTH;
        }
        if ("year".equals(dateSize)) {
            return PRESENT_YEAR;
        }
        return PRESENT_DAY;
    }

    /**
     * 后端展示/导出出口：日期字段开启「允许至今」且值命中约定值时输出「至今」。
     * 导出场景可能拿不到字段配置（limit 为空），此时约定值本身已保留给「至今」，直接映射；
     * 拿到配置但未开启 allowPresent 的字段保持原值，避免普通 9998 日期被误判。
     */
    public static String displayAnswer(String answer, String paramType, FormParamLimit limit) {
        if (StringUtils.isBlank(answer) || !FormFieldTypeEnum.DATE.getCode().equals(paramType)) {
            return answer;
        }
        if (limit != null && !Boolean.TRUE.equals(limit.getAllowPresent())) {
            return answer;
        }
        return isPresent(answer) ? PRESENT_TEXT : answer;
    }

    /**
     * 回写归一：客户端可能把展示文案「至今」原样写回来（例如开放接口读到展示值后直接提交），
     * 按字段日期粒度还原成 9998 约定值；非日期字段或其它文案原样返回。
     */
    public static String normalizePresentAnswer(String answer, String paramType, FormParamLimit limit) {
        if (!FormFieldTypeEnum.DATE.getCode().equals(paramType) || !PRESENT_TEXT.equals(StringUtils.trim(answer))) {
            return answer;
        }
        return presentValue(limit == null ? null : limit.getDateSize());
    }
}
