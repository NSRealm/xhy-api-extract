package com.shy.common.enums;

import java.io.Serializable;

/**
 * 培训类型。
 * 课程上的「培训类型」（zp_training_course.training_type）与学时流水的「学时类型」
 * （xhy_member_class_hour.class_hour_type）共用同一值域：发放学时把课程的培训类型快照成学时的学时类型。
 */
public enum TrainingTypeEnum implements Serializable {
    /**
     * 常规培训：存量默认值，不支持申请学时证书
     */
    NORMAL(1, "常规培训"), /**
     * 继续教育：只有该类型学时可以申请学时证书
     */
    CONTINUE_EDUCATION(2, "继续教育");
    /**
     * 枚举可序列化，固定版本号避免跨端反序列化不兼容
     */
    private static final long serialVersionUID = 1L;
    private Integer type;
    private String desc;

    /**
     * 按值取枚举，非法值返回 null，由调用方决定是否报错（兼容空值默认常规培训的场景）。
     */
    public static TrainingTypeEnum getByType(Integer type) {
        if (type == null) {
            return null;
        }
        for (TrainingTypeEnum value : values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 校验类型值是否合法（1/2），导入与新增/编辑学时共用。
     */
    public static boolean isValid(Integer type) {
        return getByType(type) != null;
    }

    /**
     * 按导入模板里的中文名称解析，严格匹配（「常规培训」/「继续教育」），非法返回 null。
     */
    public static Integer getTypeByDesc(String desc) {
        for (TrainingTypeEnum value : values()) {
            if (value.desc.equals(desc)) {
                return value.type;
            }
        }
        return null;
    }

    /**
     * 按值取中文名称，用于展示与证书字段填充。
     */
    public static String getDescByType(Integer type) {
        TrainingTypeEnum value = getByType(type);
        return value == null ? null : value.desc;
    }

    public Integer getType() {
        return this.type;
    }

    public String getDesc() {
        return this.desc;
    }

    private TrainingTypeEnum() {
    }

    private TrainingTypeEnum(final Integer type, final String desc) {
        this.type = type;
        this.desc = desc;
    }
}
