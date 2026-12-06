package com.shy.common.enums;

/**
 * 报名场景联动操作枚举 —— 报名数据变化时，通知各场景域（活动/培训/考试/展会）做联动的时机。
 */
public enum SignUpSceneOperateEnum {

    /** 报名成功 */
    SIGNED_UP(1),
    /** 取消报名 */
    CANCELED(2),
    /** 删除报名 */
    DELETED(3);

    private final Integer operateType;

    SignUpSceneOperateEnum(Integer operateType) {
        this.operateType = operateType;
    }

    public Integer getOperateType() {
        return operateType;
    }
}
