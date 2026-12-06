package com.shy.common.enums;

/**
 * @author zhaoli
 * @Description 协会易编号类型枚举
 */
public enum NoTypeEnum {
    COMMON_NO(0, "通用"), CERT_NO(1, "证书编号"), MEMBER_NO_COMMON(2, "会员编号-通用"), MEMBER_NO_USER(3, "会员编号-个人会员"), MEMBER_NO_COMPANY(4, "会员编号-单位会员"), EXPERT_NO(5, "专家编号"), PROJECT_DECLARE_NO(6, "项目申报编号"), PRACTITIONER_REGISTRATION(7, "从业登记编号"), OFFER_NO(8, "任职编号");
    private final int type;
    private final String typeName;

    NoTypeEnum(int type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public static NoTypeEnum getByType(int type) {
        for (NoTypeEnum item : NoTypeEnum.values()) {
            if (item.getType() == type) {
                return item;
            }
        }
        return null;
    }

    public int getType() {
        return this.type;
    }

    public String getTypeName() {
        return this.typeName;
    }
}
