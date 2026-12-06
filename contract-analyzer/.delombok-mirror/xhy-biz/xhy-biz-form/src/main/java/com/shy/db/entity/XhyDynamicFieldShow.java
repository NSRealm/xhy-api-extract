package com.shy.db.entity;

import com.shy.common.itfc.HasSort;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_dynamic_field_show`")
public class XhyDynamicFieldShow implements Serializable, HasSort<Integer> {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 1 个人 2 单位
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 1 详情 2 名录列表
     */
    @Column(name = "`location`")
    private Integer location;
    /**
     * 用户字段ID
     */
    @Column(name = "`field_id`")
    private Long fieldId;
    /**
     * 排序号
     */
    @Column(name = "`sort`")
    private Integer sort;
    @Column(name = "`need_cover`")
    private Boolean needCover;
    /**
     * 名录列表是否标识"已过期"（仅日期字段生效）
     */
    @Column(name = "`mark_expired`")
    private Boolean markExpired;
    /**
     * 名录列表列宽(px)，空则前端按标题长度默认
     */
    @Column(name = "`column_width`")
    private String columnWidth;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    @Override
    public void setSortOrder(Integer sortOrder) {
        this.sort = sortOrder;
    }

    @Override
    public Integer getSortOrder() {
        return sort;
    }

    public XhyDynamicFieldShow() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 1 个人 2 单位
     */
    public Integer getType() {
        return this.type;
    }

    public Long getFormId() {
        return this.formId;
    }

    /**
     * 1 详情 2 名录列表
     */
    public Integer getLocation() {
        return this.location;
    }

    /**
     * 用户字段ID
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 排序号
     */
    public Integer getSort() {
        return this.sort;
    }

    public Boolean getNeedCover() {
        return this.needCover;
    }

    /**
     * 名录列表是否标识"已过期"（仅日期字段生效）
     */
    public Boolean getMarkExpired() {
        return this.markExpired;
    }

    /**
     * 名录列表列宽(px)，空则前端按标题长度默认
     */
    public String getColumnWidth() {
        return this.columnWidth;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 1 个人 2 单位
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 1 详情 2 名录列表
     */
    public void setLocation(final Integer location) {
        this.location = location;
    }

    /**
     * 用户字段ID
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 排序号
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    public void setNeedCover(final Boolean needCover) {
        this.needCover = needCover;
    }

    /**
     * 名录列表是否标识"已过期"（仅日期字段生效）
     */
    public void setMarkExpired(final Boolean markExpired) {
        this.markExpired = markExpired;
    }

    /**
     * 名录列表列宽(px)，空则前端按标题长度默认
     */
    public void setColumnWidth(final String columnWidth) {
        this.columnWidth = columnWidth;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyDynamicFieldShow)) return false;
        final XhyDynamicFieldShow other = (XhyDynamicFieldShow) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$location = this.getLocation();
        final Object other$location = other.getLocation();
        if (this$location == null ? other$location != null : !this$location.equals(other$location)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$needCover = this.getNeedCover();
        final Object other$needCover = other.getNeedCover();
        if (this$needCover == null ? other$needCover != null : !this$needCover.equals(other$needCover)) return false;
        final Object this$markExpired = this.getMarkExpired();
        final Object other$markExpired = other.getMarkExpired();
        if (this$markExpired == null ? other$markExpired != null : !this$markExpired.equals(other$markExpired)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$columnWidth = this.getColumnWidth();
        final Object other$columnWidth = other.getColumnWidth();
        if (this$columnWidth == null ? other$columnWidth != null : !this$columnWidth.equals(other$columnWidth)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyDynamicFieldShow;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $location = this.getLocation();
        result = result * PRIME + ($location == null ? 43 : $location.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $needCover = this.getNeedCover();
        result = result * PRIME + ($needCover == null ? 43 : $needCover.hashCode());
        final Object $markExpired = this.getMarkExpired();
        result = result * PRIME + ($markExpired == null ? 43 : $markExpired.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $columnWidth = this.getColumnWidth();
        result = result * PRIME + ($columnWidth == null ? 43 : $columnWidth.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyDynamicFieldShow(id=" + this.getId() + ", shId=" + this.getShId() + ", type=" + this.getType() + ", formId=" + this.getFormId() + ", location=" + this.getLocation() + ", fieldId=" + this.getFieldId() + ", sort=" + this.getSort() + ", needCover=" + this.getNeedCover() + ", markExpired=" + this.getMarkExpired() + ", columnWidth=" + this.getColumnWidth() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
