package com.shy.db.eleInvoice.dto.pst;

import java.util.ArrayList;
import java.util.List;

public enum TaxDiscCodeEnum {

    swkey("swkey", "税务"),

    QD("QD", "全电"),

    skfwq("skfwq", "税控服务器"),

    jsp("jsp", "金税盘");

    private final String type;

    private final String description;

    TaxDiscCodeEnum(String type, String description) {
        this.type = type;
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public String getType() {
        return type;
    }

    public static String getTaxDiscCode(TaxDiscCodeEnum codeEnum) {
        return codeEnum.type;
    }

    public static List<String> getAllType() {
        List<String> typeList = new ArrayList<>();
        for (TaxDiscCodeEnum value : values()) {
            typeList.add(value.getType());
        }
        return typeList;
    }

    public static String getDescriptionByType(String type) {
        for (TaxDiscCodeEnum value : values()) {
            if (value.getType().equals(type)) {
                return value.getDescription();
            }
        }
        return null;
    }
}
