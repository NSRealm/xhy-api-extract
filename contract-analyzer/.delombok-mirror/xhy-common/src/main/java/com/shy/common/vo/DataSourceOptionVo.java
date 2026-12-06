package com.shy.common.vo;

public class DataSourceOptionVo {
    /**
     * 数据源类型
     */
    private Integer dataSourceType;
    /**
     * 数据源名称
     */
    private String dataSourceName;
    /**
     * 二级选项的请求地址
     */
    private String optionUrl;

    /**
     * 数据源类型
     */
    public void setDataSourceType(final Integer dataSourceType) {
        this.dataSourceType = dataSourceType;
    }

    /**
     * 数据源名称
     */
    public void setDataSourceName(final String dataSourceName) {
        this.dataSourceName = dataSourceName;
    }

    /**
     * 二级选项的请求地址
     */
    public void setOptionUrl(final String optionUrl) {
        this.optionUrl = optionUrl;
    }

    /**
     * 数据源类型
     */
    public Integer getDataSourceType() {
        return this.dataSourceType;
    }

    /**
     * 数据源名称
     */
    public String getDataSourceName() {
        return this.dataSourceName;
    }

    /**
     * 二级选项的请求地址
     */
    public String getOptionUrl() {
        return this.optionUrl;
    }
}
