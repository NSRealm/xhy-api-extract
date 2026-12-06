package com.shy.common.enums;

/**
 * @author zhaoli
 * @Description 申报对象
 * @createTime 2023年06月14日 10:49:00
 */
public enum DeclarationSubjectEnum {

    COMPANY(1, "团体"),
    PERSON(2, "个人"),
    PROJECT(3, "项目");

    private Integer type;

    private String typeName;

    DeclarationSubjectEnum(Integer type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }


    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
