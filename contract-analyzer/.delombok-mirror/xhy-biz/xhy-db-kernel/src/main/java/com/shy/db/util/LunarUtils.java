package com.shy.db.util;

import cn.hutool.core.date.ChineseDate;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.date.chinese.LunarInfo;

import java.time.LocalDate;
import java.util.Date;

/**
 * 农历日期工具，最大支持到2055年
 *
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/2/20
 */
public class LunarUtils {

    /**
     * 通过农历年月日信息 返回公历信息
     *
     * @param date 传入的阴历日期
     * @return 公历信息
     */
    public static Date lunar2solar(Date date) {
        int chineseDay = DateUtil.dayOfMonth(date);
        int chineseMonth = DateUtil.month(date) + 1;
        int chineseYear = DateUtil.year(date);
        //超出了最大极限值
        boolean overflow = (chineseYear == 2100 && chineseMonth == 12 && chineseDay > 1) ||
                (chineseYear == LunarInfo.BASE_YEAR && chineseMonth == 1 && chineseDay < 31);
        if (overflow) {
            return null;
        }
        int day = LunarInfo.monthDays(chineseYear, chineseMonth);
        int leapMonth = LunarInfo.leapMonth(chineseYear);

        int _day = day;
        if (chineseMonth == leapMonth) {
            _day = LunarInfo.leapDays(chineseYear);
        }
        //参数合法性效验
        if (chineseYear < LunarInfo.BASE_YEAR || chineseYear > 2100 || chineseDay > _day) {
            return null;
        }
        //计算农历的时间差
        int offset = 0;
        for (int i = LunarInfo.BASE_YEAR; i < chineseYear; i++) {
            offset += LunarInfo.yearDays(i);
        }
        int leap;
        boolean isAdd = false;
        for (int i = 1; i < chineseMonth; i++) {
            leap = LunarInfo.leapMonth(chineseYear);
            //处理闰月
            if (!isAdd) {
                if (leap <= i && leap > 0) {
                    offset += LunarInfo.leapDays(chineseYear);
                    isAdd = true;
                }
            }
            offset += LunarInfo.monthDays(chineseYear, i);
        }
        //转换闰月农历 需补充该年闰月的前一个月的时差
        if (chineseMonth == leapMonth) {
            offset += day;
        }
        //1900年农历正月一日的公历时间为1900年1月30日0时0分0秒(该时间也是本农历的最开始起始点) -2203804800000
        return DateUtil.date(((offset + chineseDay - 31) * 86400000L) - 2203804800000L).toJdkDate();
    }

    /**
     * 通过公历信息 返回农历年月日信息
     *
     * @param date 传入的公历信息
     * @return 农历年月日信息
     */
    public static Date solar2lunar(Date date) {
        ChineseDate chineseDate = new ChineseDate(date);
        int day = chineseDate.getDay();
        int month = chineseDate.getMonth() - (chineseDate.isLeapMonth() ? 1 : 0);
        int chineseYear = chineseDate.getChineseYear();
        return DateUtil.parseDate(chineseYear + "-" + month + "-" + day);
    }

    public static void main(String[] args) {
        System.out.println(getLunarDay(LocalDate.now()));
    }

    public static String getLunarDay(LocalDate birthday) {
        if (birthday == null) {
            return null;
        }
        ChineseDate chineseDate = new ChineseDate(birthday.getYear(), birthday.getMonthValue(),
                birthday.getDayOfMonth());

        String chineseDay = chineseDate.getChineseDay().replace("廿", "二十").replace("卅", "三十");
        return chineseDate.getChineseMonth() + chineseDay;
    }

    public static String solar2lunarStr(Date solar) {
        ChineseDate chineseDate = new ChineseDate(solar);
        String chineseDay = chineseDate.getChineseMonth() + chineseDate.getChineseDay();
        if ("二月廿九".equals(chineseDay)) {
            return "02-29";
        }
        Date date = solar2lunar(solar);
        return DateUtil.format(date, "MM-dd");
    }
}
