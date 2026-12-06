package com.shy.db.entity;

import com.alibaba.fastjson.JSONObject;
import com.shy.common.dto.IconOtherSet;
import com.shy.common.enums.HomeIconEnum;
import com.shy.common.itfc.HasSort;
import com.shy.common.mybatis.typeHandler.EntityTypeHandler;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

@Table(name = "`xhy_home_icon`")
public class XhyHomeIcon implements Serializable, HasSort<Integer> {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * icon类型
     */
    @Column(name = "`type_name`")
    private String typeName;
    /**
     * 跳转路径
     */
    @Column(name = "`page_path`")
    private String pagePath;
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
     * css类名
     */
    @Column(name = "`icon_class`")
    private String iconClass;
    /**
     * 1 常规图  2矢量图带边框 3矢量图无边框
     */
    @Column(name = "`icon_type`")
    private Integer iconType;
    /**
     * icon位置  1首页 2我的页面 3活动工具栏 4 名片工具栏 5 首页自定义模块 6 mms首页 8 活动模板工具栏
     * 其余值为对应盒子（收纳盒）的id
     */
    @Column(name = "`location`")
    private Integer location;
    /**
     * 1-上线，0-下线
     */
    @Column(name = "`online`")
    private Boolean online;
    /**
     * 收纳盒绑定栏目的sn
     */
    @Column(name = "`category_sn`")
    private Integer categorySn;
    /**
     * 免责声明
     */
    @Column(name = "`disclaimer`")
    private String disclaimer;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    /**
     * 主体id
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 1-删除，0-不删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 其他配置项
     */
    @Column(name = "`other_set`")
    @ColumnType(typeHandler = EntityTypeHandler.class)
    private IconOtherSet otherSet;
    @Transient
    private Integer isNew;

    /**
     * 以下getter仅用于兼容小程序， 3.1.5以后可删
     * 收纳盒绑定栏目的categorySn
     */
    public Integer getCategorySn() {
        if (otherSet == null) {
            return null;
        }
        return getOtherSet().getCategorySn();
    }

    /**
     * 盒子按钮的展现形式  1 按钮 2 图片平铺
     */
    public Integer getShowType() {
        if (otherSet == null) {
            return null;
        }
        return getOtherSet().getShowType();
    }

    /**
     * 左侧栏目字数
     */
    public Integer getColumnWidth() {
        if (otherSet == null) {
            return null;
        }
        return getOtherSet().getColumnWidth();
    }

    /**
     * 前后端端约定之后,小程序做方法判断
     */
    public Integer getIconId() {
        HomeIconEnum homeIconEnum = HomeIconEnum.getUniqByTypeName(this.typeName);
        if (homeIconEnum == null) {
            return null;
        }
        return homeIconEnum.getIconId();
    }

    public String getLink() {
        JSONObject link = new JSONObject();
        if (this.typeName.equals(HomeIconEnum.GO_TO_H5.getTypeName())) {
            link.put("webUrl", otherSet == null ? null : otherSet.getWebUrl());
            link.put("path", HomeIconEnum.GO_TO_H5.getPagePath());
            return link.toString();
        }
        if (this.typeName.equals(HomeIconEnum.GO_TO_EXTERNAL_APP.getTypeName())) {
            link.put("appId", otherSet == null ? null : otherSet.getAppId());
            link.put("appPath", otherSet == null ? null : otherSet.getAppPath());
            return link.toString();
        }
        HomeIconEnum homeIconEnum = HomeIconEnum.getByTypeName(this.typeName);
        if (homeIconEnum == null) {
            return null;
        }
        if (homeIconEnum.equals(HomeIconEnum.ACTIVE_POINT)) {
            link.put("type", this.pagePath.equals(homeIconEnum.getPagePath()) ? homeIconEnum.getType() : HomeIconEnum.CONTRIBUTE_POINT.getType());
        } else {
            link.put("type", homeIconEnum.getType());
        }
        link.put("path", this.pagePath);
        if (homeIconEnum.equals(HomeIconEnum.CATEGORY_LIST_THIRD)) {
            link.put("path", this.pagePath + "&type=" + homeIconEnum.getType());
        }
        if (otherSet != null && otherSet.getTagId() != null) {
            link.put("tagId", getOtherSet().getTagId());
        }
        // 工具栏权限 (暂时只对专家申请生效)
        if (otherSet != null && otherSet.getToolbarPurview() != null && Objects.equals(this.typeName, HomeIconEnum.EXPERT_APPLY.getTypeName())) {
            link.put("toolbarPurview", getOtherSet().getToolbarPurview());
        }
        return link.toString();
    }

    public XhyHomeIcon() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 商会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * icon类型
     */
    public String getTypeName() {
        return this.typeName;
    }

    /**
     * 跳转路径
     */
    public String getPagePath() {
        return this.pagePath;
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
     * css类名
     */
    public String getIconClass() {
        return this.iconClass;
    }

    /**
     * 1 常规图  2矢量图带边框 3矢量图无边框
     */
    public Integer getIconType() {
        return this.iconType;
    }

    /**
     * icon位置  1首页 2我的页面 3活动工具栏 4 名片工具栏 5 首页自定义模块 6 mms首页 8 活动模板工具栏
     * 其余值为对应盒子（收纳盒）的id
     */
    public Integer getLocation() {
        return this.location;
    }

    /**
     * 1-上线，0-下线
     */
    public Boolean getOnline() {
        return this.online;
    }

    /**
     * 免责声明
     */
    public String getDisclaimer() {
        return this.disclaimer;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 主体id
     */
    public Long getSubjectId() {
        return this.subjectId;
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

    /**
     * 其他配置项
     */
    public IconOtherSet getOtherSet() {
        return this.otherSet;
    }

    public Integer getIsNew() {
        return this.isNew;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 商会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * icon类型
     */
    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    /**
     * 跳转路径
     */
    public void setPagePath(final String pagePath) {
        this.pagePath = pagePath;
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
     * css类名
     */
    public void setIconClass(final String iconClass) {
        this.iconClass = iconClass;
    }

    /**
     * 1 常规图  2矢量图带边框 3矢量图无边框
     */
    public void setIconType(final Integer iconType) {
        this.iconType = iconType;
    }

    /**
     * icon位置  1首页 2我的页面 3活动工具栏 4 名片工具栏 5 首页自定义模块 6 mms首页 8 活动模板工具栏
     * 其余值为对应盒子（收纳盒）的id
     */
    public void setLocation(final Integer location) {
        this.location = location;
    }

    /**
     * 1-上线，0-下线
     */
    public void setOnline(final Boolean online) {
        this.online = online;
    }

    /**
     * 收纳盒绑定栏目的sn
     */
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    /**
     * 免责声明
     */
    public void setDisclaimer(final String disclaimer) {
        this.disclaimer = disclaimer;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 主体id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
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

    /**
     * 其他配置项
     */
    public void setOtherSet(final IconOtherSet otherSet) {
        this.otherSet = otherSet;
    }

    public void setIsNew(final Integer isNew) {
        this.isNew = isNew;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyHomeIcon)) return false;
        final XhyHomeIcon other = (XhyHomeIcon) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$iconType = this.getIconType();
        final Object other$iconType = other.getIconType();
        if (this$iconType == null ? other$iconType != null : !this$iconType.equals(other$iconType)) return false;
        final Object this$location = this.getLocation();
        final Object other$location = other.getLocation();
        if (this$location == null ? other$location != null : !this$location.equals(other$location)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isNew = this.getIsNew();
        final Object other$isNew = other.getIsNew();
        if (this$isNew == null ? other$isNew != null : !this$isNew.equals(other$isNew)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$pagePath = this.getPagePath();
        final Object other$pagePath = other.getPagePath();
        if (this$pagePath == null ? other$pagePath != null : !this$pagePath.equals(other$pagePath)) return false;
        final Object this$iconName = this.getIconName();
        final Object other$iconName = other.getIconName();
        if (this$iconName == null ? other$iconName != null : !this$iconName.equals(other$iconName)) return false;
        final Object this$imageUrl = this.getImageUrl();
        final Object other$imageUrl = other.getImageUrl();
        if (this$imageUrl == null ? other$imageUrl != null : !this$imageUrl.equals(other$imageUrl)) return false;
        final Object this$iconClass = this.getIconClass();
        final Object other$iconClass = other.getIconClass();
        if (this$iconClass == null ? other$iconClass != null : !this$iconClass.equals(other$iconClass)) return false;
        final Object this$disclaimer = this.getDisclaimer();
        final Object other$disclaimer = other.getDisclaimer();
        if (this$disclaimer == null ? other$disclaimer != null : !this$disclaimer.equals(other$disclaimer)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$otherSet = this.getOtherSet();
        final Object other$otherSet = other.getOtherSet();
        if (this$otherSet == null ? other$otherSet != null : !this$otherSet.equals(other$otherSet)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyHomeIcon;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $iconType = this.getIconType();
        result = result * PRIME + ($iconType == null ? 43 : $iconType.hashCode());
        final Object $location = this.getLocation();
        result = result * PRIME + ($location == null ? 43 : $location.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isNew = this.getIsNew();
        result = result * PRIME + ($isNew == null ? 43 : $isNew.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $pagePath = this.getPagePath();
        result = result * PRIME + ($pagePath == null ? 43 : $pagePath.hashCode());
        final Object $iconName = this.getIconName();
        result = result * PRIME + ($iconName == null ? 43 : $iconName.hashCode());
        final Object $imageUrl = this.getImageUrl();
        result = result * PRIME + ($imageUrl == null ? 43 : $imageUrl.hashCode());
        final Object $iconClass = this.getIconClass();
        result = result * PRIME + ($iconClass == null ? 43 : $iconClass.hashCode());
        final Object $disclaimer = this.getDisclaimer();
        result = result * PRIME + ($disclaimer == null ? 43 : $disclaimer.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $otherSet = this.getOtherSet();
        result = result * PRIME + ($otherSet == null ? 43 : $otherSet.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyHomeIcon(id=" + this.getId() + ", shId=" + this.getShId() + ", typeName=" + this.getTypeName() + ", pagePath=" + this.getPagePath() + ", iconName=" + this.getIconName() + ", imageUrl=" + this.getImageUrl() + ", iconClass=" + this.getIconClass() + ", iconType=" + this.getIconType() + ", location=" + this.getLocation() + ", online=" + this.getOnline() + ", categorySn=" + this.getCategorySn() + ", disclaimer=" + this.getDisclaimer() + ", sortOrder=" + this.getSortOrder() + ", subjectId=" + this.getSubjectId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", otherSet=" + this.getOtherSet() + ", isNew=" + this.getIsNew() + ")";
    }
}
