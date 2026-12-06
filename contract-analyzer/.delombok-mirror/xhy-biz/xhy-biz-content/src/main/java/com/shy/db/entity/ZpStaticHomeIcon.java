package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_static_home_icon`")
public class ZpStaticHomeIcon implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 前后端端约定之后,小程序做方法判断
     */
    @Column(name = "`type_name`")
    private String typeName;
    /**
     * 矢量图类名
     */
    @Column(name = "`icon_class`")
    private String iconClass;
    /**
     * 前后端端约定之后,小程序做方法判断
     */
    @Column(name = "`page_path`")
    private String pagePath;
    @Column(name = "`location`")
    private Integer location;
    /**
     * 图标的名字
     */
    @Column(name = "`icon_name`")
    private String iconName;
    /**
     * icon图片路径
     */
    @Column(name = "`image_url`")
    private String imageUrl;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 1-删除，0-不删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Integer isNew;
    private static final long serialVersionUID = 1L;

    public ZpStaticHomeIcon() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 前后端端约定之后,小程序做方法判断
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 矢量图类名
     */
    public String getIconClass() {
        return this.iconClass;
    }

    /**
     * 前后端端约定之后,小程序做方法判断
     */
    public String getPagePath() {
        return this.pagePath;
    }

    public Integer getLocation() {
        return this.location;
    }

    /**
     * 图标的名字
     */
    public String getIconName() {
        return this.iconName;
    }

    /**
     * icon图片路径
     */
    public String getImageUrl() {
        return this.imageUrl;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 1-删除，0-不删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Integer getIsNew() {
        return this.isNew;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 前后端端约定之后,小程序做方法判断
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 矢量图类名
     */
    public void setIconClass(final String iconClass) {
        this.iconClass = iconClass;
    }

    /**
     * 前后端端约定之后,小程序做方法判断
     */
    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
    }

    public void setLocation(final Integer location) {
        this.location = location;
    }

    /**
     * 图标的名字
     */
    public void setIconName(final String iconName) {
        this.iconName = iconName;
    }

    /**
     * icon图片路径
     */
    public void setImageUrl(final String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 1-删除，0-不删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setIsNew(final Integer isNew) {
        this.isNew = isNew;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpStaticHomeIcon)) return false;
        final ZpStaticHomeIcon other = (ZpStaticHomeIcon) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$location = this.getLocation();
        final Object other$location = other.getLocation();
        if (this$location == null ? other$location != null : !this$location.equals(other$location)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isNew = this.getIsNew();
        final Object other$isNew = other.getIsNew();
        if (this$isNew == null ? other$isNew != null : !this$isNew.equals(other$isNew)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$iconClass = this.getIconClass();
        final Object other$iconClass = other.getIconClass();
        if (this$iconClass == null ? other$iconClass != null : !this$iconClass.equals(other$iconClass)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$iconName = this.getIconName();
        final Object other$iconName = other.getIconName();
        if (this$iconName == null ? other$iconName != null : !this$iconName.equals(other$iconName)) return false;
        final Object this$imageUrl = this.getImageUrl();
        final Object other$imageUrl = other.getImageUrl();
        if (this$imageUrl == null ? other$imageUrl != null : !this$imageUrl.equals(other$imageUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpStaticHomeIcon;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $location = this.getLocation();
        result = result * PRIME + ($location == null ? 43 : $location.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isNew = this.getIsNew();
        result = result * PRIME + ($isNew == null ? 43 : $isNew.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $iconClass = this.getIconClass();
        result = result * PRIME + ($iconClass == null ? 43 : $iconClass.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $iconName = this.getIconName();
        result = result * PRIME + ($iconName == null ? 43 : $iconName.hashCode());
        final Object $imageUrl = this.getImageUrl();
        result = result * PRIME + ($imageUrl == null ? 43 : $imageUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpStaticHomeIcon(id=" + this.getId() + ", typeName=" + this.getTypeName() + ", iconClass=" + this.getIconClass() + ", pagePath=" + this.getPagePath() + ", location=" + this.getLocation() + ", iconName=" + this.getIconName() + ", imageUrl=" + this.getImageUrl() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", isNew=" + this.getIsNew() + ")";
    }
}
