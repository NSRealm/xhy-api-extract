package com.shy.common.bo;

import java.util.Date;
import java.util.List;

public class CategoryBo {
    private static final long serialVersionUID = 1L;
    private Integer id;
    private Integer shId;
    /**
     * 类别名字
     */
    private String categoryName;
    /**
     * 类别序号
     */
    private Integer categorySn;
    /**
     * 父级类别序号
     */
    private Integer parentSn;
    /**
     * 排序号
     */
    private Integer orderSort;
    /**
     * 是否为扩展的新类别，1-是扩展的，0-默认的
     */
    private Integer isExtend;
    /**
     * 文章排序方式 1发布时间 2浏览量
     */
    private Integer sortType;
    /**
     * 1-上线，0-下线
     */
    private Integer online;
    /**
     * 是否软删除1-表示删除，0-不删除
     */
    private Boolean deleted;
    private Date createTime;
    private Date updateTime;
    /**
     * 网站横幅图片
     */
    private String bannerImg;
    /**
     * 栏目配图
     */
    private String categoryImg;
    /**
     * 0-单篇文章 1-文章列表 2-栏目列表
     */
    private Integer isList;
    /**
     * 文章列表展现形式，仅当is_list=1生效  1 图文列表 2 格子列表
     */
    private Integer showType;
    /**
     * 文章列表样式 / 1默认  / 2栅格列表 / 3纯文字列表  / 4图文列表 默认1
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
    /**
     */
    private Integer branchId;
    /**
     * 栏目类型 1小程序官网栏目  2在线课堂栏目
     */
    private Integer type;
    /**
     * 发布终端：1官网、2小程序、3所有，跟article表的visible意义相同
     */
    private Integer publishTerm;
    private Boolean branchShow;
    /**
     * 分支机构发布文章是否审核
     */
    private Boolean needAudit;
    /**
     * 总会发布的文章是否需要审核，高级管理员发布忽略这个
     */
    private Boolean headNeedAudit;
    private List<CategoryBo> list;
    private List<Integer> branchUsable;

    public CategoryBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 类别名字
     */
    public String getCategoryName() {
        return this.categoryName;
    }

    /**
     * 类别序号
     */
    public Integer getCategorySn() {
        return this.categorySn;
    }

    /**
     * 父级类别序号
     */
    public Integer getParentSn() {
        return this.parentSn;
    }

    /**
     * 排序号
     */
    public Integer getOrderSort() {
        return this.orderSort;
    }

    /**
     * 是否为扩展的新类别，1-是扩展的，0-默认的
     */
    public Integer getIsExtend() {
        return this.isExtend;
    }

    /**
     * 文章排序方式 1发布时间 2浏览量
     */
    public Integer getSortType() {
        return this.sortType;
    }

    /**
     * 1-上线，0-下线
     */
    public Integer getOnline() {
        return this.online;
    }

    /**
     * 是否软删除1-表示删除，0-不删除
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 网站横幅图片
     */
    public String getBannerImg() {
        return this.bannerImg;
    }

    /**
     * 栏目配图
     */
    public String getCategoryImg() {
        return this.categoryImg;
    }

    /**
     * 0-单篇文章 1-文章列表 2-栏目列表
     */
    public Integer getIsList() {
        return this.isList;
    }

    /**
     * 文章列表展现形式，仅当is_list=1生效  1 图文列表 2 格子列表
     */
    public Integer getShowType() {
        return this.showType;
    }

    /**
     * 文章列表样式 / 1默认  / 2栅格列表 / 3纯文字列表  / 4图文列表 默认1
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

    /**
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 栏目类型 1小程序官网栏目  2在线课堂栏目
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 发布终端：1官网、2小程序、3所有，跟article表的visible意义相同
     */
    public Integer getPublishTerm() {
        return this.publishTerm;
    }

    public Boolean getBranchShow() {
        return this.branchShow;
    }

    /**
     * 分支机构发布文章是否审核
     */
    public Boolean getNeedAudit() {
        return this.needAudit;
    }

    /**
     * 总会发布的文章是否需要审核，高级管理员发布忽略这个
     */
    public Boolean getHeadNeedAudit() {
        return this.headNeedAudit;
    }

    public List<CategoryBo> getList() {
        return this.list;
    }

    public List<Integer> getBranchUsable() {
        return this.branchUsable;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 类别名字
     */
    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    /**
     * 类别序号
     */
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    /**
     * 父级类别序号
     */
    public void setParentSn(final Integer parentSn) {
        this.parentSn = parentSn;
    }

    /**
     * 排序号
     */
    public void setOrderSort(final Integer orderSort) {
        this.orderSort = orderSort;
    }

    /**
     * 是否为扩展的新类别，1-是扩展的，0-默认的
     */
    public void setIsExtend(final Integer isExtend) {
        this.isExtend = isExtend;
    }

    /**
     * 文章排序方式 1发布时间 2浏览量
     */
    public void setSortType(final Integer sortType) {
        this.sortType = sortType;
    }

    /**
     * 1-上线，0-下线
     */
    public void setOnline(final Integer online) {
        this.online = online;
    }

    /**
     * 是否软删除1-表示删除，0-不删除
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 网站横幅图片
     */
    public void setBannerImg(final String bannerImg) {
        this.bannerImg = bannerImg;
    }

    /**
     * 栏目配图
     */
    public void setCategoryImg(final String categoryImg) {
        this.categoryImg = categoryImg;
    }

    /**
     * 0-单篇文章 1-文章列表 2-栏目列表
     */
    public void setIsList(final Integer isList) {
        this.isList = isList;
    }

    /**
     * 文章列表展现形式，仅当is_list=1生效  1 图文列表 2 格子列表
     */
    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * 文章列表样式 / 1默认  / 2栅格列表 / 3纯文字列表  / 4图文列表 默认1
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

    /**
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 栏目类型 1小程序官网栏目  2在线课堂栏目
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 发布终端：1官网、2小程序、3所有，跟article表的visible意义相同
     */
    public void setPublishTerm(final Integer publishTerm) {
        this.publishTerm = publishTerm;
    }

    public void setBranchShow(final Boolean branchShow) {
        this.branchShow = branchShow;
    }

    /**
     * 分支机构发布文章是否审核
     */
    public void setNeedAudit(final Boolean needAudit) {
        this.needAudit = needAudit;
    }

    /**
     * 总会发布的文章是否需要审核，高级管理员发布忽略这个
     */
    public void setHeadNeedAudit(final Boolean headNeedAudit) {
        this.headNeedAudit = headNeedAudit;
    }

    public void setList(final List<CategoryBo> list) {
        this.list = list;
    }

    public void setBranchUsable(final List<Integer> branchUsable) {
        this.branchUsable = branchUsable;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CategoryBo)) return false;
        final CategoryBo other = (CategoryBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$parentSn = this.getParentSn();
        final Object other$parentSn = other.getParentSn();
        if (this$parentSn == null ? other$parentSn != null : !this$parentSn.equals(other$parentSn)) return false;
        final Object this$orderSort = this.getOrderSort();
        final Object other$orderSort = other.getOrderSort();
        if (this$orderSort == null ? other$orderSort != null : !this$orderSort.equals(other$orderSort)) return false;
        final Object this$isExtend = this.getIsExtend();
        final Object other$isExtend = other.getIsExtend();
        if (this$isExtend == null ? other$isExtend != null : !this$isExtend.equals(other$isExtend)) return false;
        final Object this$sortType = this.getSortType();
        final Object other$sortType = other.getSortType();
        if (this$sortType == null ? other$sortType != null : !this$sortType.equals(other$sortType)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$isList = this.getIsList();
        final Object other$isList = other.getIsList();
        if (this$isList == null ? other$isList != null : !this$isList.equals(other$isList)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$listStyle = this.getListStyle();
        final Object other$listStyle = other.getListStyle();
        if (this$listStyle == null ? other$listStyle != null : !this$listStyle.equals(other$listStyle)) return false;
        final Object this$titleStyle = this.getTitleStyle();
        final Object other$titleStyle = other.getTitleStyle();
        if (this$titleStyle == null ? other$titleStyle != null : !this$titleStyle.equals(other$titleStyle)) return false;
        final Object this$showTime = this.getShowTime();
        final Object other$showTime = other.getShowTime();
        if (this$showTime == null ? other$showTime != null : !this$showTime.equals(other$showTime)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$publishTerm = this.getPublishTerm();
        final Object other$publishTerm = other.getPublishTerm();
        if (this$publishTerm == null ? other$publishTerm != null : !this$publishTerm.equals(other$publishTerm)) return false;
        final Object this$branchShow = this.getBranchShow();
        final Object other$branchShow = other.getBranchShow();
        if (this$branchShow == null ? other$branchShow != null : !this$branchShow.equals(other$branchShow)) return false;
        final Object this$needAudit = this.getNeedAudit();
        final Object other$needAudit = other.getNeedAudit();
        if (this$needAudit == null ? other$needAudit != null : !this$needAudit.equals(other$needAudit)) return false;
        final Object this$headNeedAudit = this.getHeadNeedAudit();
        final Object other$headNeedAudit = other.getHeadNeedAudit();
        if (this$headNeedAudit == null ? other$headNeedAudit != null : !this$headNeedAudit.equals(other$headNeedAudit)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$bannerImg = this.getBannerImg();
        final Object other$bannerImg = other.getBannerImg();
        if (this$bannerImg == null ? other$bannerImg != null : !this$bannerImg.equals(other$bannerImg)) return false;
        final Object this$categoryImg = this.getCategoryImg();
        final Object other$categoryImg = other.getCategoryImg();
        if (this$categoryImg == null ? other$categoryImg != null : !this$categoryImg.equals(other$categoryImg)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        final Object this$branchUsable = this.getBranchUsable();
        final Object other$branchUsable = other.getBranchUsable();
        if (this$branchUsable == null ? other$branchUsable != null : !this$branchUsable.equals(other$branchUsable)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CategoryBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $parentSn = this.getParentSn();
        result = result * PRIME + ($parentSn == null ? 43 : $parentSn.hashCode());
        final Object $orderSort = this.getOrderSort();
        result = result * PRIME + ($orderSort == null ? 43 : $orderSort.hashCode());
        final Object $isExtend = this.getIsExtend();
        result = result * PRIME + ($isExtend == null ? 43 : $isExtend.hashCode());
        final Object $sortType = this.getSortType();
        result = result * PRIME + ($sortType == null ? 43 : $sortType.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $isList = this.getIsList();
        result = result * PRIME + ($isList == null ? 43 : $isList.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $listStyle = this.getListStyle();
        result = result * PRIME + ($listStyle == null ? 43 : $listStyle.hashCode());
        final Object $titleStyle = this.getTitleStyle();
        result = result * PRIME + ($titleStyle == null ? 43 : $titleStyle.hashCode());
        final Object $showTime = this.getShowTime();
        result = result * PRIME + ($showTime == null ? 43 : $showTime.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $publishTerm = this.getPublishTerm();
        result = result * PRIME + ($publishTerm == null ? 43 : $publishTerm.hashCode());
        final Object $branchShow = this.getBranchShow();
        result = result * PRIME + ($branchShow == null ? 43 : $branchShow.hashCode());
        final Object $needAudit = this.getNeedAudit();
        result = result * PRIME + ($needAudit == null ? 43 : $needAudit.hashCode());
        final Object $headNeedAudit = this.getHeadNeedAudit();
        result = result * PRIME + ($headNeedAudit == null ? 43 : $headNeedAudit.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $bannerImg = this.getBannerImg();
        result = result * PRIME + ($bannerImg == null ? 43 : $bannerImg.hashCode());
        final Object $categoryImg = this.getCategoryImg();
        result = result * PRIME + ($categoryImg == null ? 43 : $categoryImg.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        final Object $branchUsable = this.getBranchUsable();
        result = result * PRIME + ($branchUsable == null ? 43 : $branchUsable.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CategoryBo(id=" + this.getId() + ", shId=" + this.getShId() + ", categoryName=" + this.getCategoryName() + ", categorySn=" + this.getCategorySn() + ", parentSn=" + this.getParentSn() + ", orderSort=" + this.getOrderSort() + ", isExtend=" + this.getIsExtend() + ", sortType=" + this.getSortType() + ", online=" + this.getOnline() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", bannerImg=" + this.getBannerImg() + ", categoryImg=" + this.getCategoryImg() + ", isList=" + this.getIsList() + ", showType=" + this.getShowType() + ", listStyle=" + this.getListStyle() + ", titleStyle=" + this.getTitleStyle() + ", showTime=" + this.getShowTime() + ", branchId=" + this.getBranchId() + ", type=" + this.getType() + ", publishTerm=" + this.getPublishTerm() + ", branchShow=" + this.getBranchShow() + ", needAudit=" + this.getNeedAudit() + ", headNeedAudit=" + this.getHeadNeedAudit() + ", list=" + this.getList() + ", branchUsable=" + this.getBranchUsable() + ")";
    }
}
