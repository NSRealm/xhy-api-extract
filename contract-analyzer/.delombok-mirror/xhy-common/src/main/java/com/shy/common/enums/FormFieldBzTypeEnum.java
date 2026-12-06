package com.shy.common.enums;

public enum FormFieldBzTypeEnum {

    SCORE("score", "分值"),
    AUDIT_RESULT_TYPE("auditResultType", "评审结果"),
    AUDIT_REMARK("auditRemark", "评审意见"),
    MEMBER("member", "会员字段"),
    USER("user", "个人字段"),
    COMPANY("company", "单位字段");

    private final String code;

    private final String desc;

    FormFieldBzTypeEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
