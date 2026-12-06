package com.shy.db.enums;

public enum SetupAcceptanceCategoryEnum {
    SITE("网站搭建"), MINA("小程序搭建"), CONSOLE("秘书处工作台配置");
    private final String name;

    SetupAcceptanceCategoryEnum(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
