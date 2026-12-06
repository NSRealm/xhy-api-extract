package com.shy.common.util;

import cn.hutool.core.date.DateException;
import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * @author jwb
 */
public class DateUtils {

    private static final String[] parsePatterns = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd", "yyyy-MM-dd HH:mm", "yyyy/MM/dd",
            "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm","yyyy-MM","yyyy"};

    /**
     * 得到当前日期字符 格式(yyyy-MM-dd)
     */
    public static String getDate() {
        return getDate("yyyy-MM-dd");
    }

    /**
     * 得到当前日期字符 格式(yyyy-MM-dd pattern可以为："yyyy-MM-dd" "HH:mm:ss" "E")
     */
    public static String getDate(String pattern) {
        return DateFormatUtils.format(new Date(), pattern);
    }


    /**
     * 得到日期字符 默认格式(yyyy-MM-dd pattern可以为："yyyy-MM-dd" "HH:mm:ss" "E")
     */
    public static String formatDate(Date date, Object... pattern) {
        if (date == null) {
            return null;
        }
        String formatDate;
        if (pattern != null && pattern.length > 0) {
            formatDate = DateFormatUtils.format(date, pattern[0].toString());
        } else {
            formatDate = DateFormatUtils.format(date, "yyyy-MM-dd");
        }
        return formatDate;
    }

    /**
     * 得到当前时间字符 格式(HH:mm:ss)
     */
    public static String getTime() {
        return formatDate(new Date(), "HH:mm:ss");
    }

    /**
     * 得到当前日期和时间字符串 格式(yyyy-MM-dd HH:mm:ss)
     */
    public static String getDateTime() {
        return formatDate(new Date(), "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 得到当前年份字符 格式(yyyy)
     */
    public static String getYear() {
        return formatDate(new Date(), "yyyy");
    }

    /**
     * 日期型字符串转化为日 格式 { "yyyy-MM-dd", "yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm",
     * "yyyy/MM/dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm" }
     */
    public static Date parseDate(String str) {
        if (str == null) {
            return null;
        }
        try {
            return DateUtil.parse(str, parsePatterns);
        } catch (DateException e) {
            return null;
        }
    }


    public static Date addDay(Date date, int amount) {
        return DateUtil.offsetDay(date, amount);
    }

    /**
     * 日期转换成字符串 yyyy-MM-dd HH:mm:ss
     * @param date
     * @return str
     */
    public static String DateToStr(Date date) {
        SimpleDateFormat format = new SimpleDateFormat(Constants.STANDARD_DATE_TIME_FORMAT);
        return format.format(date);
    }


    // 获取两个日期的天数差(方式一,参数为Date类型)
    public static int daysOfTwo(Date currentTime, Date endTime) {
        return Math.toIntExact(DateUtil.betweenDay(currentTime, endTime, true));
    }

    // 判断date日期是否是当天
    public static boolean isToday(Date date) {
        return date != null && DateUtil.betweenDay(date, Calendar.getInstance().getTime(), true) == 0;
    }

    /**
     * @return 得到本月的结束时间
     */
    public static Date getCurrentMonthEnd() {
        return DateUtil.endOfMonth(new Date());
    }

    /**
      * @return 得到本月的1号
     */
    public static String getFirstDayMonth() {
        DateTime dateTime = DateUtil.beginOfMonth(new Date());
        return DateUtil.formatDate(dateTime);
    }

    /**
     * @return 得到日期对应年份的最后一天
     */
    public static Date getYearEndTime(Date date) {
        return DateUtil.endOfYear(date);
    }

    public static Date addYears(Date date, int offset) {
        return DateUtil.offset(date, DateField.YEAR, offset);
    }

    public static Date addMinutes(Date date, int offset) {
        return DateUtil.offsetMinute(date, offset);
    }
}
