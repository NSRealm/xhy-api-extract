package com.shy.db.vo;

import javax.validation.constraints.NotNull;

/**
 * 名录已选字段列宽配置项
 */
public class DynamicFieldColumnItem {
    /**
     * xhy_dynamic_field_show 主键
     */
    @NotNull(message = "字段配置id不能为空")
    private Integer id;
    /**
     * 列宽(px)，空表示前端按标题长度默认
     */
    private String columnWidth;

    /**
     * xhy_dynamic_field_show 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 列宽(px)，空表示前端按标题长度默认
     */
    public String getColumnWidth() {
        return this.columnWidth;
    }

    /**
     * xhy_dynamic_field_show 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 列宽(px)，空表示前端按标题长度默认
     */
    public void setColumnWidth(final String columnWidth) {
        this.columnWidth = columnWidth;
    }
}
