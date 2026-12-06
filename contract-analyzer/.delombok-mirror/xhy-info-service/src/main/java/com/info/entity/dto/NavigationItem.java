package com.info.entity.dto;

import com.info.enums.CategoryEnum;
import java.util.List;

/**
 * @author lxl
 * @Description 导航栏
 * @createTime 2023年03月07日 14:44:00
 */
public class NavigationItem {
    private String categoryName;
    private String originName;
    private String customName;
    private Integer categorySn;
    private Integer parentSn;
    private List<NavigationItem> children;
    private Integer isList;
    private Integer branchId;
    private Integer id;
    private Integer online;
    private Boolean isLeaf;
    private Integer publishTerm;
    /**
     * 文章列表展现形式，仅当is_list=1生效  1 图文列表 2 格子列表
     */
    private Integer showType;
    /**
     * 分支机构展示形式 1分类展示 2直接展示
     */
    private Integer branchShowType;
    /**
     * 文章列表样式 1-图文列表，2-栅格列表，3-纯文字列表
     */
    private Integer listStyle;
    /**
     * 列表标题配置 1-表示标题居左显示，0-表示标题居中显示
     */
    private Integer titleStyle;
    /**
     * 时间显示配置 1-表示显示时间，0-隐藏时间
     */
    private Boolean showTime;
    private Integer isExtend;
    private String bannerImg;
    /**
     * 导航栏跳转链接
     */
    private String linkUrl;

    public void buildCustomItem(String tagName, Integer categorySn) {
        this.setCategoryName(tagName);
        this.setCategorySn(categorySn);
        this.setId(categorySn);
        this.setOnline(1);
        this.setIsList(2);
    }

    public String getOriginName() {
        return CategoryEnum.getCategoryNameBySn(categorySn);
    }

    public void setAll(List<NavigationItem> children) {
        NavigationItem category = new NavigationItem();
        category.setCategoryName("全部");
        category.setCategorySn(-1);
        category.setOnline(1);
        category.setIsList(2);
        children.add(0, category);
        this.setChildren(children);
        this.setIsList(2);
    }

    public NavigationItem() {
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public String getCustomName() {
        return this.customName;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public Integer getParentSn() {
        return this.parentSn;
    }

    public List<NavigationItem> getChildren() {
        return this.children;
    }

    public Integer getIsList() {
        return this.isList;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getOnline() {
        return this.online;
    }

    public Boolean getIsLeaf() {
        return this.isLeaf;
    }

    public Integer getPublishTerm() {
        return this.publishTerm;
    }

    /**
     * 文章列表展现形式，仅当is_list=1生效  1 图文列表 2 格子列表
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 分支机构展示形式 1分类展示 2直接展示
     */
    public Integer getBranchShowType() {
        return this.branchShowType;
    }

    /**
     * 文章列表样式 1-图文列表，2-栅格列表，3-纯文字列表
     */
    public Integer getListStyle() {
        return this.listStyle;
    }

    /**
     * 列表标题配置 1-表示标题居左显示，0-表示标题居中显示
     */
    public Integer getTitleStyle() {
        return this.titleStyle;
    }

    /**
     * 时间显示配置 1-表示显示时间，0-隐藏时间
     */
    public Boolean getShowTime() {
        return this.showTime;
    }

    public Integer getIsExtend() {
        return this.isExtend;
    }

    public String getBannerImg() {
        return this.bannerImg;
    }

    /**
     * 导航栏跳转链接
     */
    public String getLinkUrl() {
        return this.linkUrl;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setOriginName(final String originName) {
        this.originName = originName;
    }

    public void setCustomName(final String customName) {
        this.customName = customName;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setParentSn(final Integer parentSn) {
        this.parentSn = parentSn;
    }

    public void setChildren(final List<NavigationItem> children) {
        this.children = children;
    }

    public void setIsList(final Integer isList) {
        this.isList = isList;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setOnline(final Integer online) {
        this.online = online;
    }

    public void setIsLeaf(final Boolean isLeaf) {
        this.isLeaf = isLeaf;
    }

    public void setPublishTerm(final Integer publishTerm) {
        this.publishTerm = publishTerm;
    }

    /**
     * 文章列表展现形式，仅当is_list=1生效  1 图文列表 2 格子列表
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 分支机构展示形式 1分类展示 2直接展示
     */
    public void setBranchShowType(final Integer branchShowType) {
        this.branchShowType = branchShowType;
    }

    /**
     * 文章列表样式 1-图文列表，2-栅格列表，3-纯文字列表
     */
    public void setListStyle(final Integer listStyle) {
        this.listStyle = listStyle;
    }

    /**
     * 列表标题配置 1-表示标题居左显示，0-表示标题居中显示
     */
    public void setTitleStyle(final Integer titleStyle) {
        this.titleStyle = titleStyle;
    }

    /**
     * 时间显示配置 1-表示显示时间，0-隐藏时间
     */
    public void setShowTime(final Boolean showTime) {
        this.showTime = showTime;
    }

    public void setIsExtend(final Integer isExtend) {
        this.isExtend = isExtend;
    }

    public void setBannerImg(final String bannerImg) {
        this.bannerImg = bannerImg;
    }

    /**
     * 导航栏跳转链接
     */
    public void setLinkUrl(final String linkUrl) {
        this.linkUrl = linkUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof NavigationItem)) return false;
        final NavigationItem other = (NavigationItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$parentSn = this.getParentSn();
        final Object other$parentSn = other.getParentSn();
        if (this$parentSn == null ? other$parentSn != null : !this$parentSn.equals(other$parentSn)) return false;
        final Object this$isList = this.getIsList();
        final Object other$isList = other.getIsList();
        if (this$isList == null ? other$isList != null : !this$isList.equals(other$isList)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$isLeaf = this.getIsLeaf();
        final Object other$isLeaf = other.getIsLeaf();
        if (this$isLeaf == null ? other$isLeaf != null : !this$isLeaf.equals(other$isLeaf)) return false;
        final Object this$publishTerm = this.getPublishTerm();
        final Object other$publishTerm = other.getPublishTerm();
        if (this$publishTerm == null ? other$publishTerm != null : !this$publishTerm.equals(other$publishTerm)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$branchShowType = this.getBranchShowType();
        final Object other$branchShowType = other.getBranchShowType();
        if (this$branchShowType == null ? other$branchShowType != null : !this$branchShowType.equals(other$branchShowType)) return false;
        final Object this$listStyle = this.getListStyle();
        final Object other$listStyle = other.getListStyle();
        if (this$listStyle == null ? other$listStyle != null : !this$listStyle.equals(other$listStyle)) return false;
        final Object this$titleStyle = this.getTitleStyle();
        final Object other$titleStyle = other.getTitleStyle();
        if (this$titleStyle == null ? other$titleStyle != null : !this$titleStyle.equals(other$titleStyle)) return false;
        final Object this$showTime = this.getShowTime();
        final Object other$showTime = other.getShowTime();
        if (this$showTime == null ? other$showTime != null : !this$showTime.equals(other$showTime)) return false;
        final Object this$isExtend = this.getIsExtend();
        final Object other$isExtend = other.getIsExtend();
        if (this$isExtend == null ? other$isExtend != null : !this$isExtend.equals(other$isExtend)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$originName = this.getOriginName();
        final Object other$originName = other.getOriginName();
        if (this$originName == null ? other$originName != null : !this$originName.equals(other$originName)) return false;
        final Object this$customName = this.getCustomName();
        final Object other$customName = other.getCustomName();
        if (this$customName == null ? other$customName != null : !this$customName.equals(other$customName)) return false;
        final Object this$children = this.getChildren();
        final Object other$children = other.getChildren();
        if (this$children == null ? other$children != null : !this$children.equals(other$children)) return false;
        final Object this$bannerImg = this.getBannerImg();
        final Object other$bannerImg = other.getBannerImg();
        if (this$bannerImg == null ? other$bannerImg != null : !this$bannerImg.equals(other$bannerImg)) return false;
        final Object this$linkUrl = this.getLinkUrl();
        final Object other$linkUrl = other.getLinkUrl();
        if (this$linkUrl == null ? other$linkUrl != null : !this$linkUrl.equals(other$linkUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof NavigationItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $parentSn = this.getParentSn();
        result = result * PRIME + ($parentSn == null ? 43 : $parentSn.hashCode());
        final Object $isList = this.getIsList();
        result = result * PRIME + ($isList == null ? 43 : $isList.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $isLeaf = this.getIsLeaf();
        result = result * PRIME + ($isLeaf == null ? 43 : $isLeaf.hashCode());
        final Object $publishTerm = this.getPublishTerm();
        result = result * PRIME + ($publishTerm == null ? 43 : $publishTerm.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $branchShowType = this.getBranchShowType();
        result = result * PRIME + ($branchShowType == null ? 43 : $branchShowType.hashCode());
        final Object $listStyle = this.getListStyle();
        result = result * PRIME + ($listStyle == null ? 43 : $listStyle.hashCode());
        final Object $titleStyle = this.getTitleStyle();
        result = result * PRIME + ($titleStyle == null ? 43 : $titleStyle.hashCode());
        final Object $showTime = this.getShowTime();
        result = result * PRIME + ($showTime == null ? 43 : $showTime.hashCode());
        final Object $isExtend = this.getIsExtend();
        result = result * PRIME + ($isExtend == null ? 43 : $isExtend.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $originName = this.getOriginName();
        result = result * PRIME + ($originName == null ? 43 : $originName.hashCode());
        final Object $customName = this.getCustomName();
        result = result * PRIME + ($customName == null ? 43 : $customName.hashCode());
        final Object $children = this.getChildren();
        result = result * PRIME + ($children == null ? 43 : $children.hashCode());
        final Object $bannerImg = this.getBannerImg();
        result = result * PRIME + ($bannerImg == null ? 43 : $bannerImg.hashCode());
        final Object $linkUrl = this.getLinkUrl();
        result = result * PRIME + ($linkUrl == null ? 43 : $linkUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "NavigationItem(categoryName=" + this.getCategoryName() + ", originName=" + this.getOriginName() + ", customName=" + this.getCustomName() + ", categorySn=" + this.getCategorySn() + ", parentSn=" + this.getParentSn() + ", children=" + this.getChildren() + ", isList=" + this.getIsList() + ", branchId=" + this.getBranchId() + ", id=" + this.getId() + ", online=" + this.getOnline() + ", isLeaf=" + this.getIsLeaf() + ", publishTerm=" + this.getPublishTerm() + ", showType=" + this.getShowType() + ", branchShowType=" + this.getBranchShowType() + ", listStyle=" + this.getListStyle() + ", titleStyle=" + this.getTitleStyle() + ", showTime=" + this.getShowTime() + ", isExtend=" + this.getIsExtend() + ", bannerImg=" + this.getBannerImg() + ", linkUrl=" + this.getLinkUrl() + ")";
    }
}
