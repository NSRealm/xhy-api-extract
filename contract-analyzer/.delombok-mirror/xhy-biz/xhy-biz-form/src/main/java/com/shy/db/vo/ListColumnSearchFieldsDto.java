package com.shy.db.vo;

import com.shy.db.entity.XhyListColumnConfig;
import javax.validation.constraints.NotNull;
import java.util.List;

public class ListColumnSearchFieldsDto {
    /**
     * 登录协会ID，服务端覆盖
     */
    private Integer shId;
    /**
     * 列表类型
     */
    @NotNull(message = "listType不能为空")
    private Integer listType;
    /**
     * 列表子类型
     */
    @NotNull(message = "subType不能为空")
    private Integer subType;
    /**
     * 表头字段的id
     */
    @NotNull(message = "表头字段的id")
    private List<Long> fieldIds;

    /**
     * 登录协会ID，服务端覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 列表类型
     */
    public void setListType(final Integer listType) {
        this.listType = listType;
    }

    /**
     * 列表子类型
     */
    public void setSubType(final Integer subType) {
        this.subType = subType;
    }

    /**
     * 表头字段的id
     */
    public void setFieldIds(final List<Long> fieldIds) {
        this.fieldIds = fieldIds;
    }

    /**
     * 登录协会ID，服务端覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 列表类型
     */
    public Integer getListType() {
        return this.listType;
    }

    /**
     * 列表子类型
     */
    public Integer getSubType() {
        return this.subType;
    }

    /**
     * 表头字段的id
     */
    public List<Long> getFieldIds() {
        return this.fieldIds;
    }
}
