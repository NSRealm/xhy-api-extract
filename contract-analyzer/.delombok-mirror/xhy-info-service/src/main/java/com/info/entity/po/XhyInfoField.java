package com.info.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 信息查询字段表
 * </p>
 *
 * @author 
 * @since 2025-04-09
 */
@TableName("xhy_info_field")
public class XhyInfoField implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    private Integer infoId;
    /**
     * 证书自定义字段
     */
    private String fieldName;
    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    private Integer type;
    private String paramType;
    /**
     * 是否对外显示
     */
    private Boolean onShow;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getInfoId() {
        return this.infoId;
    }

    /**
     * 证书自定义字段
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    public Integer getType() {
        return this.type;
    }

    public String getParamType() {
        return this.paramType;
    }

    /**
     * 是否对外显示
     */
    public Boolean getOnShow() {
        return this.onShow;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setInfoId(final Integer infoId) {
        this.infoId = infoId;
    }

    /**
     * 证书自定义字段
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setParamType(final String paramType) {
        this.paramType = paramType;
    }

    /**
     * 是否对外显示
     */
    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }
}
