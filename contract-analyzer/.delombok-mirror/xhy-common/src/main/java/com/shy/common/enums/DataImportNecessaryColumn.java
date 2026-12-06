package com.shy.common.enums;

import java.util.Collections;
import java.util.List;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/7/23
 */
public enum DataImportNecessaryColumn {

    USERNAME("username","姓名"),

    MOBILE("mobile", "手机号码"),
    COMPANY_NAME("companyName", "单位名称"),
    QUESTION_TILE("题干", "题干"),
    OPTION("选项", "题干");

    private final String propertyName;

    private final String columnName;

    DataImportNecessaryColumn(String propertyName, String columnName) {
        this.propertyName = propertyName;
        this.columnName = columnName;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public String getColumnName() {
        return columnName;
    }

    public static List<String> getMemberImportNecessary(Integer memberType) {
        if (memberType == 2) {
            return Collections.singletonList(COMPANY_NAME.getColumnName());
        }
        return Collections.singletonList(MOBILE.getColumnName());
    }


}
