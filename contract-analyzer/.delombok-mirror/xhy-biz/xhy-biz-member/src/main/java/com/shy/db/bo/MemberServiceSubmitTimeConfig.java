package com.shy.db.bo;

import cn.hutool.core.exceptions.ValidateException;
import com.alibaba.fastjson2.JSON;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 服务窗口按周循环的咨询提交规则，时间区间包含开始、不包含结束。
 */
public class MemberServiceSubmitTimeConfig {
    private String mode = "unlimited";
    private List<TimeRule> rules = new ArrayList<>();

    public static MemberServiceSubmitTimeConfig parse(String value) {
        if (value == null || value.trim().isEmpty()) {
            return new MemberServiceSubmitTimeConfig();
        }
        if (value.length() > 16000) {
            throw new ValidateException("咨询提交时间配置过长！");
        }
        MemberServiceSubmitTimeConfig config;
        try {
            config = JSON.parseObject(value, MemberServiceSubmitTimeConfig.class);
        } catch (RuntimeException e) {
            throw new ValidateException("咨询提交时间配置格式不正确！");
        }
        if (config == null) {
            throw new ValidateException("咨询提交时间配置不能为空！");
        }
        config.validate();
        return config;
    }

    public void validate() {
        if (!Arrays.asList("unlimited", "daily", "weekdays", "custom").contains(mode)) {
            throw new ValidateException("请选择正确的咨询提交时间类型！");
        }
        if ("unlimited".equals(mode)) {
            rules = new ArrayList<>();
            return;
        }
        if (rules == null || rules.isEmpty() || rules.size() > 50) {
            throw new ValidateException("请配置1至50条咨询提交时段！");
        }
        for (TimeRule rule : rules) {
            if (rule == null) {
                throw new ValidateException("咨询提交时段不能为空！");
            }
            if ("daily".equals(mode)) {
                rule.setWeekDays(Arrays.asList(1, 2, 3, 4, 5, 6, 7));
            } else if ("weekdays".equals(mode)) {
                rule.setWeekDays(Arrays.asList(1, 2, 3, 4, 5));
            }
            List<Integer> days = rule.getWeekDays();
            if (days == null || days.isEmpty() || days.size() > 7 || days.stream().anyMatch(day -> day == null || day < 1 || day > 7)) {
                throw new ValidateException("每个咨询提交时段至少选择一个有效星期！");
            }
            rule.setWeekDays(days.stream().distinct().sorted().collect(Collectors.toList()));
            LocalTime start = parseTime(rule.getStartTime());
            LocalTime end = parseTime(rule.getEndTime());
            if (!start.isBefore(end)) {
                throw new ValidateException("咨询提交时段的结束时间必须晚于开始时间！");
            }
        }
    }

    private static LocalTime parseTime(String value) {
        if (value == null || !value.matches("([01][0-9]|2[0-3]):[0-5][0-9]")) {
            throw new ValidateException("咨询提交时间须为有效的HH:mm格式！");
        }
        return LocalTime.parse(value);
    }

    public boolean allows(LocalDateTime now) {
        if ("unlimited".equals(mode)) {
            return true;
        }
        return rules.stream().anyMatch(rule -> rule.getWeekDays().contains(now.getDayOfWeek().getValue()) && !now.toLocalTime().isBefore(parseTime(rule.getStartTime())) && now.toLocalTime().isBefore(parseTime(rule.getEndTime())));
    }

    public String describe() {
        if ("unlimited".equals(mode)) {
            return "";
        }
        List<String> dayNames = Arrays.asList("周一", "周二", "周三", "周四", "周五", "周六", "周日");
        // 相同星期只显示一次，按首次配置顺序展示各组，避免混淆不同星期的时段。
        Map<List<Integer>, List<String>> timeRangesByWeekDays = new LinkedHashMap<>();
        for (TimeRule rule : rules) {
            timeRangesByWeekDays.computeIfAbsent(rule.getWeekDays(), key -> new ArrayList<>()).add(rule.getStartTime() + "-" + rule.getEndTime());
        }
        return timeRangesByWeekDays.entrySet().stream().map(entry -> {
            List<Integer> weekDays = entry.getKey();
            String days = weekDays.size() == 7 ? "每天" : weekDays.equals(Arrays.asList(1, 2, 3, 4, 5)) ? "周一至周五" : weekDays.stream().map(day -> dayNames.get(day - 1)).collect(Collectors.joining("、"));
            return days + " " + String.join("、", entry.getValue());
        }).collect(Collectors.joining("；"));
    }


    public static class TimeRule {
        private List<Integer> weekDays;
        private String startTime;
        private String endTime;

        public TimeRule() {
        }

        public List<Integer> getWeekDays() {
            return this.weekDays;
        }

        public String getStartTime() {
            return this.startTime;
        }

        public String getEndTime() {
            return this.endTime;
        }

        public void setWeekDays(final List<Integer> weekDays) {
            this.weekDays = weekDays;
        }

        public void setStartTime(final String startTime) {
            this.startTime = startTime;
        }

        public void setEndTime(final String endTime) {
            this.endTime = endTime;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof MemberServiceSubmitTimeConfig.TimeRule)) return false;
            final MemberServiceSubmitTimeConfig.TimeRule other = (MemberServiceSubmitTimeConfig.TimeRule) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$weekDays = this.getWeekDays();
            final Object other$weekDays = other.getWeekDays();
            if (this$weekDays == null ? other$weekDays != null : !this$weekDays.equals(other$weekDays)) return false;
            final Object this$startTime = this.getStartTime();
            final Object other$startTime = other.getStartTime();
            if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
            final Object this$endTime = this.getEndTime();
            final Object other$endTime = other.getEndTime();
            if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof MemberServiceSubmitTimeConfig.TimeRule;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $weekDays = this.getWeekDays();
            result = result * PRIME + ($weekDays == null ? 43 : $weekDays.hashCode());
            final Object $startTime = this.getStartTime();
            result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
            final Object $endTime = this.getEndTime();
            result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "MemberServiceSubmitTimeConfig.TimeRule(weekDays=" + this.getWeekDays() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
        }
    }

    public MemberServiceSubmitTimeConfig() {
    }

    public String getMode() {
        return this.mode;
    }

    public List<TimeRule> getRules() {
        return this.rules;
    }

    public void setMode(final String mode) {
        this.mode = mode;
    }

    public void setRules(final List<TimeRule> rules) {
        this.rules = rules;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberServiceSubmitTimeConfig)) return false;
        final MemberServiceSubmitTimeConfig other = (MemberServiceSubmitTimeConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mode = this.getMode();
        final Object other$mode = other.getMode();
        if (this$mode == null ? other$mode != null : !this$mode.equals(other$mode)) return false;
        final Object this$rules = this.getRules();
        final Object other$rules = other.getRules();
        if (this$rules == null ? other$rules != null : !this$rules.equals(other$rules)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberServiceSubmitTimeConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mode = this.getMode();
        result = result * PRIME + ($mode == null ? 43 : $mode.hashCode());
        final Object $rules = this.getRules();
        result = result * PRIME + ($rules == null ? 43 : $rules.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberServiceSubmitTimeConfig(mode=" + this.getMode() + ", rules=" + this.getRules() + ")";
    }
}
