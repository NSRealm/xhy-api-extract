package com.shy.db.vo;

import com.shy.db.entity.XhyListColumnConfig;
import javax.validation.constraints.NotNull;
import java.util.List;

public class ListColumnConfigVo {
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
    private Long subjectId;
    /**
     * 报名列表配置
     */
    @NotNull(message = "报名列表配置不能为空")
    private List<XhyListColumnConfig> listColumnConfigList;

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

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 报名列表配置
     */
    public void setListColumnConfigList(final List<XhyListColumnConfig> listColumnConfigList) {
        this.listColumnConfigList = listColumnConfigList;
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

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 报名列表配置
     */
    public List<XhyListColumnConfig> getListColumnConfigList() {
        return this.listColumnConfigList;
    }
}
