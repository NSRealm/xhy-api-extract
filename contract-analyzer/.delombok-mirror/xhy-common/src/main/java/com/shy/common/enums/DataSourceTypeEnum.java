package com.shy.common.enums;

import com.shy.common.vo.DataSourceOptionVo;
import java.util.ArrayList;
import java.util.List;

public enum DataSourceTypeEnum {
    /**
     * 单位列表
     */
    COMPANY_LIST(1, "单位列表", SubjectSearchEnum.COMPANY_SEARCH), PRACTITIONER_COMPANY_LIST(3, "从业机构列表", SubjectSearchEnum.PRACTITIONER_COMPANY);
    private final int dataSourceType;
    private final String desc;
    private final SubjectSearchEnum subjectSearchEnum;

    DataSourceTypeEnum(int dataSourceType, String desc, SubjectSearchEnum subjectSearchEnum) {
        this.dataSourceType = dataSourceType;
        this.desc = desc;
        this.subjectSearchEnum = subjectSearchEnum;
    }

    public static DataSourceTypeEnum getInstance(int dataSourceType) {
        for (DataSourceTypeEnum value : values()) {
            if (value.getDataSourceType() == dataSourceType) {
                return value;
            }
        }
        return null;
    }

    public static List<DataSourceOptionVo> getDataSourceOptionList() {
        List<DataSourceOptionVo> typeList = new ArrayList<>();
        for (DataSourceTypeEnum value : values()) {
            DataSourceOptionVo dataSourceOptionVo = new DataSourceOptionVo();
            dataSourceOptionVo.setDataSourceType(value.getDataSourceType());
            dataSourceOptionVo.setDataSourceName(value.getDesc());
            typeList.add(dataSourceOptionVo);
        }
        return typeList;
    }

    public int getDataSourceType() {
        return this.dataSourceType;
    }

    public String getDesc() {
        return this.desc;
    }

    public SubjectSearchEnum getSubjectSearchEnum() {
        return this.subjectSearchEnum;
    }
}
