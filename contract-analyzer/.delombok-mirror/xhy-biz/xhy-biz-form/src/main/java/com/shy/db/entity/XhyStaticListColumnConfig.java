package com.shy.db.entity;

import com.shy.common.entity.FormOption;
import com.shy.common.mybatis.annotation.JavaType;
import com.shy.common.mybatis.typeHandler.ListTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_static_list_column_config`")
public class XhyStaticListColumnConfig implements Serializable {
    /**
     * 主键
     */
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 列表类型 ListColumnTypeEnum
     */
    @Column(name = "`list_type`")
    private Integer listType;
    /**
     * 列表子类型
     */
    @Column(name = "`sub_type`")
    private Integer subType;
    /**
     * 字段id
     */
    @Column(name = "`field_id`")
    private Long fieldId;
    /**
     * 字段类型
     */
    @Column(name = "`field_type`")
    private String fieldType;
    /**
     * 列的prop
     */
    @Column(name = "`prop`")
    private String prop;
    /**
     * 列名
     */
    @Column(name = "`label`")
    private String label;
    /**
     * 该列是否显示
     * 如果不显示并且不可搜索，则该条数据仅用于搜索条件以及列表表头过滤某些特定的字段
     * 比如会员列表全部的时候不展示姓名和单位名称字段
     */
    @Column(name = "`show`")
    private Boolean show;
    /**
     * 是否可搜索
     */
    @Column(name = "`search_able`")
    private Boolean searchAble;
    /**
     * 该列是否可排序
     */
    @Column(name = "`sortable`")
    private Boolean sortable;
    /**
     * 列宽
     */
    @Column(name = "`width`")
    private String width;
    /**
     * 列的排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 创建时间
     */
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 更新时间
     */
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 搜索选项
     */
    @Column(name = "`search_option`")
    @ColumnType(typeHandler = ListTypeHandler.class)
    @JavaType(FormOption.class)
    private List<FormOption> searchOption;
    private static final long serialVersionUID = 1L;

    public XhyStaticListColumnConfig() {
    }

    /**
     * 主键
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 列表类型 ListColumnTypeEnum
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
     * 字段id
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 字段类型
     */
    public String getFieldType() {
        return this.fieldType;
    }

    /**
     * 列的prop
     */
    public String getProp() {
        return this.prop;
    }

    /**
     * 列名
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * 该列是否显示
     * 如果不显示并且不可搜索，则该条数据仅用于搜索条件以及列表表头过滤某些特定的字段
     * 比如会员列表全部的时候不展示姓名和单位名称字段
     */
    public Boolean getShow() {
        return this.show;
    }

    /**
     * 是否可搜索
     */
    public Boolean getSearchAble() {
        return this.searchAble;
    }

    /**
     * 该列是否可排序
     */
    public Boolean getSortable() {
        return this.sortable;
    }

    /**
     * 列宽
     */
    public String getWidth() {
        return this.width;
    }

    /**
     * 列的排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 创建时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 更新时间
     */
    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 逻辑删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 搜索选项
     */
    public List<FormOption> getSearchOption() {
        return this.searchOption;
    }

    /**
     * 主键
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 列表类型 ListColumnTypeEnum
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
     * 字段id
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 字段类型
     */
    public void setFieldType(final String fieldType) {
        this.fieldType = fieldType;
    }

    /**
     * 列的prop
     */
    public void setProp(final String prop) {
        this.prop = prop;
    }

    /**
     * 列名
     */
    public void setLabel(final String label) {
        this.label = label;
    }

    /**
     * 该列是否显示
     * 如果不显示并且不可搜索，则该条数据仅用于搜索条件以及列表表头过滤某些特定的字段
     * 比如会员列表全部的时候不展示姓名和单位名称字段
     */
    public void setShow(final Boolean show) {
        this.show = show;
    }

    /**
     * 是否可搜索
     */
    public void setSearchAble(final Boolean searchAble) {
        this.searchAble = searchAble;
    }

    /**
     * 该列是否可排序
     */
    public void setSortable(final Boolean sortable) {
        this.sortable = sortable;
    }

    /**
     * 列宽
     */
    public void setWidth(final String width) {
        this.width = width;
    }

    /**
     * 列的排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 创建时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 更新时间
     */
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 逻辑删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 搜索选项
     */
    public void setSearchOption(final List<FormOption> searchOption) {
        this.searchOption = searchOption;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyStaticListColumnConfig)) return false;
        final XhyStaticListColumnConfig other = (XhyStaticListColumnConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$listType = this.getListType();
        final Object other$listType = other.getListType();
        if (this$listType == null ? other$listType != null : !this$listType.equals(other$listType)) return false;
        final Object this$subType = this.getSubType();
        final Object other$subType = other.getSubType();
        if (this$subType == null ? other$subType != null : !this$subType.equals(other$subType)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$show = this.getShow();
        final Object other$show = other.getShow();
        if (this$show == null ? other$show != null : !this$show.equals(other$show)) return false;
        final Object this$searchAble = this.getSearchAble();
        final Object other$searchAble = other.getSearchAble();
        if (this$searchAble == null ? other$searchAble != null : !this$searchAble.equals(other$searchAble)) return false;
        final Object this$sortable = this.getSortable();
        final Object other$sortable = other.getSortable();
        if (this$sortable == null ? other$sortable != null : !this$sortable.equals(other$sortable)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$fieldType = this.getFieldType();
        final Object other$fieldType = other.getFieldType();
        if (this$fieldType == null ? other$fieldType != null : !this$fieldType.equals(other$fieldType)) return false;
        final Object this$prop = this.getProp();
        final Object other$prop = other.getProp();
        if (this$prop == null ? other$prop != null : !this$prop.equals(other$prop)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$searchOption = this.getSearchOption();
        final Object other$searchOption = other.getSearchOption();
        if (this$searchOption == null ? other$searchOption != null : !this$searchOption.equals(other$searchOption)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStaticListColumnConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $listType = this.getListType();
        result = result * PRIME + ($listType == null ? 43 : $listType.hashCode());
        final Object $subType = this.getSubType();
        result = result * PRIME + ($subType == null ? 43 : $subType.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $show = this.getShow();
        result = result * PRIME + ($show == null ? 43 : $show.hashCode());
        final Object $searchAble = this.getSearchAble();
        result = result * PRIME + ($searchAble == null ? 43 : $searchAble.hashCode());
        final Object $sortable = this.getSortable();
        result = result * PRIME + ($sortable == null ? 43 : $sortable.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $fieldType = this.getFieldType();
        result = result * PRIME + ($fieldType == null ? 43 : $fieldType.hashCode());
        final Object $prop = this.getProp();
        result = result * PRIME + ($prop == null ? 43 : $prop.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $searchOption = this.getSearchOption();
        result = result * PRIME + ($searchOption == null ? 43 : $searchOption.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStaticListColumnConfig(id=" + this.getId() + ", listType=" + this.getListType() + ", subType=" + this.getSubType() + ", fieldId=" + this.getFieldId() + ", fieldType=" + this.getFieldType() + ", prop=" + this.getProp() + ", label=" + this.getLabel() + ", show=" + this.getShow() + ", searchAble=" + this.getSearchAble() + ", sortable=" + this.getSortable() + ", width=" + this.getWidth() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", searchOption=" + this.getSearchOption() + ")";
    }
}
