package com.shy.common.enums;

import com.shy.common.exception.BizException;

/**
 * 从业机构仪器设备检定状态
 */
public enum PractitionerEquipmentVerificationStatusEnum {

    PENDING_INSPECTION(0, "待年检"),
    QUALIFIED(1, "合格"),
    UNQUALIFIED(2, "不合格");

    private final Integer status;
    private final String desc;

    PractitionerEquipmentVerificationStatusEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }

    public static String getDescByStatus(Integer status) {
        if (status == null) {
            return "";
        }
        for (PractitionerEquipmentVerificationStatusEnum value : values()) {
            if (value.status.equals(status)) {
                return value.desc;
            }
        }
        return "";
    }

    public static void validate(Integer status) {
        if (status == null) {
            throw new BizException("检定状态不能为空");
        }
        for (PractitionerEquipmentVerificationStatusEnum value : values()) {
            if (value.status.equals(status)) {
                return;
            }
        }
        throw new BizException("检定状态不合法");
    }
}
