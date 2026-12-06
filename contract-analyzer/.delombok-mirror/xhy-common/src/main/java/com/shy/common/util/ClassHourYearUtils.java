package com.shy.common.util;

/**
 * 学时年度取值规则。
 * 课程配置、学时明细新增/编辑、Excel 导入三处共用同一套边界，避免各模块各写一份 2000。
 */
public final class ClassHourYearUtils {

    /** 学时年度下界：更早的年度没有业务含义，用于挡住手误输入；未来年度不设上界，允许提前配置 */
    public static final int MIN_CLASS_HOUR_YEAR = 2000;

    private ClassHourYearUtils() {
    }

    /**
     * 年度是否合法：空值合法（表示通用学时），非空须不小于 2000。
     * 不限制未来年度：业务允许提前数年配置课程/学时，上界写死反而挡住正常配置。
     */
    public static boolean isValid(Integer classHourYear) {
        return classHourYear == null || classHourYear >= MIN_CLASS_HOUR_YEAR;
    }
}
