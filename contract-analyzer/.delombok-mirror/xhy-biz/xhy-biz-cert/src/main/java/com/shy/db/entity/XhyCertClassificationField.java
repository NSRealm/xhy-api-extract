package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 证书分类级字段显示配置。
 * <p>
 * 与模板级的 {@code xhy_dynamic_field_show} 不同：分类下挂多个证书模板、每个模板的字段 id 不同，
 * 所以这里存"字段逻辑标识"而不是字段 id，渲染时再按行所属模板翻译成该模板的字段 id 取值。
 * 逻辑标识（三层键）见 {@link com.shy.db.service.CertClassificationFieldService#buildFieldKey}。
 */
@Table(name = "`xhy_cert_classification_field`")
public class XhyCertClassificationField implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`classification_id`")
    private Integer classificationId;
    /**
     * 展示位置：1 详情 2 列表（本版本只用 2）
     */
    @Column(name = "`location`")
    private Integer location;
    /**
     * 字段逻辑标识：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    @Column(name = "`field_key`")
    private String fieldKey;
    /**
     * 字段名称（冗余：列表表头展示；字段改名后仍能按旧名兜底匹配）
     */
    @Column(name = "`field_name`")
    private String fieldName;
    /**
     * 排序（与 xhy_dynamic_field_show 保持一致，用 sort）
     */
    @Column(name = "`sort`")
    private Integer sort;
    /**
     * 列宽(px)，空则前端按标题长度默认
     */
    @Column(name = "`column_width`")
    private String columnWidth;
    /**
     * 是否脱敏
     */
    @Column(name = "`need_cover`")
    private Boolean needCover;
    /**
     * 日期字段是否标识"已过期"
     */
    @Column(name = "`mark_expired`")
    private Boolean markExpired;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyCertClassificationField() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getClassificationId() {
        return this.classificationId;
    }

    /**
     * 展示位置：1 详情 2 列表（本版本只用 2）
     */
    public Integer getLocation() {
        return this.location;
    }

    /**
     * 字段逻辑标识：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    public String getFieldKey() {
        return this.fieldKey;
    }

    /**
     * 字段名称（冗余：列表表头展示；字段改名后仍能按旧名兜底匹配）
     */
    public String getFieldName() {
        return this.fieldName;
    }

    /**
     * 排序（与 xhy_dynamic_field_show 保持一致，用 sort）
     */
    public Integer getSort() {
        return this.sort;
    }

    /**
     * 列宽(px)，空则前端按标题长度默认
     */
    public String getColumnWidth() {
        return this.columnWidth;
    }

    /**
     * 是否脱敏
     */
    public Boolean getNeedCover() {
        return this.needCover;
    }

    /**
     * 日期字段是否标识"已过期"
     */
    public Boolean getMarkExpired() {
        return this.markExpired;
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

    public void setClassificationId(final Integer classificationId) {
        this.classificationId = classificationId;
    }

    /**
     * 展示位置：1 详情 2 列表（本版本只用 2）
     */
    public void setLocation(final Integer location) {
        this.location = location;
    }

    /**
     * 字段逻辑标识：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    public void setFieldKey(final String fieldKey) {
        this.fieldKey = fieldKey;
    }

    /**
     * 字段名称（冗余：列表表头展示；字段改名后仍能按旧名兜底匹配）
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    /**
     * 排序（与 xhy_dynamic_field_show 保持一致，用 sort）
     */
    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    /**
     * 列宽(px)，空则前端按标题长度默认
     */
    public void setColumnWidth(final String columnWidth) {
        this.columnWidth = columnWidth;
    }

    /**
     * 是否脱敏
     */
    public void setNeedCover(final Boolean needCover) {
        this.needCover = needCover;
    }

    /**
     * 日期字段是否标识"已过期"
     */
    public void setMarkExpired(final Boolean markExpired) {
        this.markExpired = markExpired;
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
        if (!(o instanceof XhyCertClassificationField)) return false;
        final XhyCertClassificationField other = (XhyCertClassificationField) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$classificationId = this.getClassificationId();
        final Object other$classificationId = other.getClassificationId();
        if (this$classificationId == null ? other$classificationId != null : !this$classificationId.equals(other$classificationId)) return false;
        final Object this$location = this.getLocation();
        final Object other$location = other.getLocation();
        if (this$location == null ? other$location != null : !this$location.equals(other$location)) return false;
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
        final Object this$fieldKey = this.getFieldKey();
        final Object other$fieldKey = other.getFieldKey();
        if (this$fieldKey == null ? other$fieldKey != null : !this$fieldKey.equals(other$fieldKey)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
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
        return other instanceof XhyCertClassificationField;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $classificationId = this.getClassificationId();
        result = result * PRIME + ($classificationId == null ? 43 : $classificationId.hashCode());
        final Object $location = this.getLocation();
        result = result * PRIME + ($location == null ? 43 : $location.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $needCover = this.getNeedCover();
        result = result * PRIME + ($needCover == null ? 43 : $needCover.hashCode());
        final Object $markExpired = this.getMarkExpired();
        result = result * PRIME + ($markExpired == null ? 43 : $markExpired.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $fieldKey = this.getFieldKey();
        result = result * PRIME + ($fieldKey == null ? 43 : $fieldKey.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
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
        return "XhyCertClassificationField(id=" + this.getId() + ", shId=" + this.getShId() + ", classificationId=" + this.getClassificationId() + ", location=" + this.getLocation() + ", fieldKey=" + this.getFieldKey() + ", fieldName=" + this.getFieldName() + ", sort=" + this.getSort() + ", columnWidth=" + this.getColumnWidth() + ", needCover=" + this.getNeedCover() + ", markExpired=" + this.getMarkExpired() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
