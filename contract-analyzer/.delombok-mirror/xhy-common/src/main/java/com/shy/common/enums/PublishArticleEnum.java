package com.shy.common.enums;

/**
 * @author : ljh
 */
public enum PublishArticleEnum {

    ADD_ARTICLE("新增文章", 1),

    UPDATE_ARTICLE("编辑文章", 2);

    private final String desc;

    private final Integer type;

    PublishArticleEnum(String desc, Integer type) {
        this.desc = desc;
        this.type = type;
    }

    public String getDesc() {
        return desc;
    }

    public Integer getType() {
        return type;
    }
}
