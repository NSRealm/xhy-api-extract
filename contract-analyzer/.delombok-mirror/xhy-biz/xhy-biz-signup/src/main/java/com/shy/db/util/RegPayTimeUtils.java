package com.shy.db.util;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.db.entity.XhySignUpInfo;
import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * 报名缴费时段工具：每天循环的 HH:mm 时段，空表示不限制。
 * <p>
 * 该时段同时约束「报名提交」与「支付」，因此字段以 reg_pay 命名，而不是只看支付。
 * 判定时区固定 Asia/Shanghai，不依赖 JVM 默认时区（容器里常是 UTC，直接用 LocalTime.now() 会整体偏 8 小时）。
 */
public final class RegPayTimeUtils {

    /**
     * 判定基准时区，与会员服务「咨询提交时间」的 SUBMIT_TIME_ZONE 保持一致。
     */
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");

    /**
     * HH:mm（00:00 ~ 23:59），用于挡住 9:00、25:00 这类前端或脚本传入的变体。
     */
    private static final Pattern TIME_PATTERN = Pattern.compile("([01][0-9]|2[0-3]):[0-5][0-9]");

    private RegPayTimeUtils() {
    }

    /**
     * 管理后台保存时的严格校验。
     * <p>
     * 两列都为 null 表示本次请求没带这个字段（部分更新，如专家开关），直接放行；
     * 两列都是空串表示清空配置，也放行；只填一个、格式不对、开始不小于结束都报错。
     */
    public static void assertValidConfig(XhySignUpInfo signUpInfo) {
        if (signUpInfo == null) {
            return;
        }
        String start = StringUtils.trimToNull(signUpInfo.getRegPayStartTime());
        String end = StringUtils.trimToNull(signUpInfo.getRegPayEndTime());
        if (start == null && end == null) {
            return;
        }
        if (start == null || end == null) {
            throw new ValidateException("报名时段需同时填写开始和结束时间！");
        }
        LocalTime startTime = parseStrict(start, "开始");
        LocalTime endTime = parseStrict(end, "结束");
        if (!startTime.isBefore(endTime)) {
            throw new ValidateException("报名时段的结束时间必须晚于开始时间！");
        }
        // 归一化后再落库，避免前端传 09:00:00 / 带空格等变体影响后续字符串比较
        signUpInfo.setRegPayStartTime(start);
        signUpInfo.setRegPayEndTime(end);
    }

    /**
     * 是否未配置时段：null、空串都算"不限制"（历史行与清空后都是 NULL，空串兼容前端整表单提交）。
     */
    public static boolean isUnlimited(XhySignUpInfo signUpInfo) {
        return signUpInfo == null
                || StringUtils.isBlank(signUpInfo.getRegPayStartTime())
                || StringUtils.isBlank(signUpInfo.getRegPayEndTime());
    }

    /**
     * 报名提交场景：不在时段内直接拒绝。
     */
    public static void assertCanRegister(XhySignUpInfo signUpInfo) {
        assertInWindow(signUpInfo, "当前不在报名时段（每天 %s），请在该时段内报名缴费");
    }

    /**
     * 支付场景（微信 / 对公 / 现场）：不在时段内直接拒绝。
     */
    public static void assertCanPay(XhySignUpInfo signUpInfo) {
        assertInWindow(signUpInfo, "当前不在报名时段（每天 %s），请在该时段内完成支付");
    }

    private static void assertInWindow(XhySignUpInfo signUpInfo, String messageTemplate) {
        if (isUnlimited(signUpInfo)) {
            return;
        }
        LocalTime start = parseQuietly(signUpInfo.getRegPayStartTime());
        LocalTime end = parseQuietly(signUpInfo.getRegPayEndTime());
        // 运行时对脏数据宽容：配置异常时按"不限制"放行，绝不能因为一条坏配置把整场报名卡死
        if (start == null || end == null || !start.isBefore(end)) {
            return;
        }
        LocalTime now = LocalDateTime.now(ZONE).toLocalTime();
        // 左闭右开：09:00 可报名，18:00 起不可报名
        boolean inWindow = !now.isBefore(start) && now.isBefore(end);
        if (!inWindow) {
            throw new ValidateException(String.format(messageTemplate, start + "-" + end));
        }
    }

    private static LocalTime parseStrict(String value, String label) {
        if (!TIME_PATTERN.matcher(value).matches()) {
            throw new ValidateException("报名时段的" + label + "时间格式不正确，应为 HH:mm！");
        }
        return LocalTime.parse(value);
    }

    private static LocalTime parseQuietly(String value) {
        if (StringUtils.isBlank(value) || !TIME_PATTERN.matcher(value).matches()) {
            return null;
        }
        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            // 格式已由正则保证，这里兜住理论上的解析异常，按未配置处理
            return null;
        }
    }
}
