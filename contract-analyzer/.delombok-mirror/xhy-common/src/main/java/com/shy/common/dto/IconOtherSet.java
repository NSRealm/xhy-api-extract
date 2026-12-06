package com.shy.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * @author lxl
 * @Description 首页工具栏设置
 * @createTime 2024年08月19日 15:45:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class IconOtherSet {
    private Integer showType;
    /**
     * h5跳转进入权限 visitor - 访客 user - 用户
     */
    private String powerType;
    private String val;
    /**
     * 会员名录（单位会员）：分类展示 none / industry / tag
     */
    private String groupType;
    /**
     * 会员名录（单位会员 + 会员标签）：限定展示的一级标签分组 id；空或空列表表示展示全部分组
     */
    private List<Integer> memberTagGroupIds;
    private String wxFinderUserNameId;
    private String wxOfficialAccountId;
    /**
     * 微信小店ID
     */
    private String wxStoreAppId;
    private List<String> valList;
    private String appId;
    private String appPath;
    /**
     * 直播工具项：1 视频号、2 直播小程序、3 腾讯会议 APP、4 腾讯会议小程序
     */
    private Integer liveType;
    private String meetingNo;
    private String album;
    private String orientation;
    private Integer albumId;
    private Integer albumType;
    /**
     * tab展现方式
     */
    private Integer tabDisplayType;
    /**
     * 是否隐藏文章配图
     */
    private Boolean canHideImg;
    /**
     * 服务窗口展示类型  1列表 2分类
     */
    private Integer serviceShowType;
    private Boolean canHideSearch;
    private String webUrl;
    /**
     * 左侧栏目字数
     */
    private Integer columnWidth;
    /**
     * 专家风采只显示某一具体分类,相册视频，电子会刊等筛选用，tagId：分类标签id
     */
    private Integer tagId;
    private Integer certType;
    private List<Integer> categorySnOptions;
    /**
     * 工具栏权限
     */
    private Integer toolbarPurview;
    /**
     * 活动工具栏显示权限：none 不限制、registered 已报名、checkedIn 已签到、checkedOut 已签退
     */
    private String activityPermission;
    /**
     * 收纳盒绑定栏目
     */
    private Integer categorySn;
    /**
     * 自定义跳转路径
     */
    private String customerPath;
    /**
     */
    private String branchShowType;

    public IconOtherSet() {
    }

    public Integer getShowType() {
        return this.showType;
    }

    /**
     * h5跳转进入权限 visitor - 访客 user - 用户
     */
    public String getPowerType() {
        return this.powerType;
    }

    public String getVal() {
        return this.val;
    }

    /**
     * 会员名录（单位会员）：分类展示 none / industry / tag
     */
    public String getGroupType() {
        return this.groupType;
    }

    /**
     * 会员名录（单位会员 + 会员标签）：限定展示的一级标签分组 id；空或空列表表示展示全部分组
     */
    public List<Integer> getMemberTagGroupIds() {
        return this.memberTagGroupIds;
    }

    public String getWxFinderUserNameId() {
        return this.wxFinderUserNameId;
    }

    public String getWxOfficialAccountId() {
        return this.wxOfficialAccountId;
    }

    /**
     * 微信小店ID
     */
    public String getWxStoreAppId() {
        return this.wxStoreAppId;
    }

    public List<String> getValList() {
        return this.valList;
    }

    public String getAppId() {
        return this.appId;
    }

    public String getAppPath() {
        return this.appPath;
    }

    /**
     * 直播工具项：1 视频号、2 直播小程序、3 腾讯会议 APP、4 腾讯会议小程序
     */
    public Integer getLiveType() {
        return this.liveType;
    }

    public String getMeetingNo() {
        return this.meetingNo;
    }

    public String getAlbum() {
        return this.album;
    }

    public String getOrientation() {
        return this.orientation;
    }

    public Integer getAlbumId() {
        return this.albumId;
    }

    public Integer getAlbumType() {
        return this.albumType;
    }

    /**
     * tab展现方式
     */
    public Integer getTabDisplayType() {
        return this.tabDisplayType;
    }

    /**
     * 是否隐藏文章配图
     */
    public Boolean getCanHideImg() {
        return this.canHideImg;
    }

    /**
     * 服务窗口展示类型  1列表 2分类
     */
    public Integer getServiceShowType() {
        return this.serviceShowType;
    }

    public Boolean getCanHideSearch() {
        return this.canHideSearch;
    }

    public String getWebUrl() {
        return this.webUrl;
    }

    /**
     * 左侧栏目字数
     */
    public Integer getColumnWidth() {
        return this.columnWidth;
    }

    /**
     * 专家风采只显示某一具体分类,相册视频，电子会刊等筛选用，tagId：分类标签id
     */
    public Integer getTagId() {
        return this.tagId;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public List<Integer> getCategorySnOptions() {
        return this.categorySnOptions;
    }

    /**
     * 工具栏权限
     */
    public Integer getToolbarPurview() {
        return this.toolbarPurview;
    }

    /**
     * 活动工具栏显示权限：none 不限制、registered 已报名、checkedIn 已签到、checkedOut 已签退
     */
    public String getActivityPermission() {
        return this.activityPermission;
    }

    /**
     * 收纳盒绑定栏目
     */
    public Integer getCategorySn() {
        return this.categorySn;
    }

    /**
     * 自定义跳转路径
     */
    public String getCustomerPath() {
        return this.customerPath;
    }

    /**
     */
    public String getBranchShowType() {
        return this.branchShowType;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    /**
     * h5跳转进入权限 visitor - 访客 user - 用户
     */
    public void setPowerType(final String powerType) {
        this.powerType = powerType;
    }

    public void setVal(final String val) {
        this.val = val;
    }

    /**
     * 会员名录（单位会员）：分类展示 none / industry / tag
     */
    public void setGroupType(final String groupType) {
        this.groupType = groupType;
    }

    /**
     * 会员名录（单位会员 + 会员标签）：限定展示的一级标签分组 id；空或空列表表示展示全部分组
     */
    public void setMemberTagGroupIds(final List<Integer> memberTagGroupIds) {
        this.memberTagGroupIds = memberTagGroupIds;
    }

    public void setWxFinderUserNameId(final String wxFinderUserNameId) {
        this.wxFinderUserNameId = wxFinderUserNameId;
    }

    public void setWxOfficialAccountId(final String wxOfficialAccountId) {
        this.wxOfficialAccountId = wxOfficialAccountId;
    }

    /**
     * 微信小店ID
     */
    public void setWxStoreAppId(final String wxStoreAppId) {
        this.wxStoreAppId = wxStoreAppId;
    }

    public void setValList(final List<String> valList) {
        this.valList = valList;
    }

    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setAppPath(final String appPath) {
        this.appPath = appPath;
    }

    /**
     * 直播工具项：1 视频号、2 直播小程序、3 腾讯会议 APP、4 腾讯会议小程序
     */
    public void setLiveType(final Integer liveType) {
        this.liveType = liveType;
    }

    public void setMeetingNo(final String meetingNo) {
        this.meetingNo = meetingNo;
    }

    public void setAlbum(final String album) {
        this.album = album;
    }

    public void setOrientation(final String orientation) {
        this.orientation = orientation;
    }

    public void setAlbumId(final Integer albumId) {
        this.albumId = albumId;
    }

    public void setAlbumType(final Integer albumType) {
        this.albumType = albumType;
    }

    /**
     * tab展现方式
     */
    public void setTabDisplayType(final Integer tabDisplayType) {
        this.tabDisplayType = tabDisplayType;
    }

    /**
     * 是否隐藏文章配图
     */
    public void setCanHideImg(final Boolean canHideImg) {
        this.canHideImg = canHideImg;
    }

    /**
     * 服务窗口展示类型  1列表 2分类
     */
    public void setServiceShowType(final Integer serviceShowType) {
        this.serviceShowType = serviceShowType;
    }

    public void setCanHideSearch(final Boolean canHideSearch) {
        this.canHideSearch = canHideSearch;
    }

    public void setWebUrl(final String webUrl) {
        this.webUrl = webUrl;
    }

    /**
     * 左侧栏目字数
     */
    public void setColumnWidth(final Integer columnWidth) {
        this.columnWidth = columnWidth;
    }

    /**
     * 专家风采只显示某一具体分类,相册视频，电子会刊等筛选用，tagId：分类标签id
     */
    public void setTagId(final Integer tagId) {
        this.tagId = tagId;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setCategorySnOptions(final List<Integer> categorySnOptions) {
        this.categorySnOptions = categorySnOptions;
    }

    /**
     * 工具栏权限
     */
    public void setToolbarPurview(final Integer toolbarPurview) {
        this.toolbarPurview = toolbarPurview;
    }

    /**
     * 活动工具栏显示权限：none 不限制、registered 已报名、checkedIn 已签到、checkedOut 已签退
     */
    public void setActivityPermission(final String activityPermission) {
        this.activityPermission = activityPermission;
    }

    /**
     * 收纳盒绑定栏目
     */
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    /**
     * 自定义跳转路径
     */
    public void setCustomerPath(final String customerPath) {
        this.customerPath = customerPath;
    }

    /**
     */
    public void setBranchShowType(final String branchShowType) {
        this.branchShowType = branchShowType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof IconOtherSet)) return false;
        final IconOtherSet other = (IconOtherSet) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$liveType = this.getLiveType();
        final Object other$liveType = other.getLiveType();
        if (this$liveType == null ? other$liveType != null : !this$liveType.equals(other$liveType)) return false;
        final Object this$albumId = this.getAlbumId();
        final Object other$albumId = other.getAlbumId();
        if (this$albumId == null ? other$albumId != null : !this$albumId.equals(other$albumId)) return false;
        final Object this$albumType = this.getAlbumType();
        final Object other$albumType = other.getAlbumType();
        if (this$albumType == null ? other$albumType != null : !this$albumType.equals(other$albumType)) return false;
        final Object this$tabDisplayType = this.getTabDisplayType();
        final Object other$tabDisplayType = other.getTabDisplayType();
        if (this$tabDisplayType == null ? other$tabDisplayType != null : !this$tabDisplayType.equals(other$tabDisplayType)) return false;
        final Object this$canHideImg = this.getCanHideImg();
        final Object other$canHideImg = other.getCanHideImg();
        if (this$canHideImg == null ? other$canHideImg != null : !this$canHideImg.equals(other$canHideImg)) return false;
        final Object this$serviceShowType = this.getServiceShowType();
        final Object other$serviceShowType = other.getServiceShowType();
        if (this$serviceShowType == null ? other$serviceShowType != null : !this$serviceShowType.equals(other$serviceShowType)) return false;
        final Object this$canHideSearch = this.getCanHideSearch();
        final Object other$canHideSearch = other.getCanHideSearch();
        if (this$canHideSearch == null ? other$canHideSearch != null : !this$canHideSearch.equals(other$canHideSearch)) return false;
        final Object this$columnWidth = this.getColumnWidth();
        final Object other$columnWidth = other.getColumnWidth();
        if (this$columnWidth == null ? other$columnWidth != null : !this$columnWidth.equals(other$columnWidth)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$toolbarPurview = this.getToolbarPurview();
        final Object other$toolbarPurview = other.getToolbarPurview();
        if (this$toolbarPurview == null ? other$toolbarPurview != null : !this$toolbarPurview.equals(other$toolbarPurview)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$powerType = this.getPowerType();
        final Object other$powerType = other.getPowerType();
        if (this$powerType == null ? other$powerType != null : !this$powerType.equals(other$powerType)) return false;
        final Object this$val = this.getVal();
        final Object other$val = other.getVal();
        if (this$val == null ? other$val != null : !this$val.equals(other$val)) return false;
        final Object this$groupType = this.getGroupType();
        final Object other$groupType = other.getGroupType();
        if (this$groupType == null ? other$groupType != null : !this$groupType.equals(other$groupType)) return false;
        final Object this$memberTagGroupIds = this.getMemberTagGroupIds();
        final Object other$memberTagGroupIds = other.getMemberTagGroupIds();
        if (this$memberTagGroupIds == null ? other$memberTagGroupIds != null : !this$memberTagGroupIds.equals(other$memberTagGroupIds)) return false;
        final Object this$wxFinderUserNameId = this.getWxFinderUserNameId();
        final Object other$wxFinderUserNameId = other.getWxFinderUserNameId();
        if (this$wxFinderUserNameId == null ? other$wxFinderUserNameId != null : !this$wxFinderUserNameId.equals(other$wxFinderUserNameId)) return false;
        final Object this$wxOfficialAccountId = this.getWxOfficialAccountId();
        final Object other$wxOfficialAccountId = other.getWxOfficialAccountId();
        if (this$wxOfficialAccountId == null ? other$wxOfficialAccountId != null : !this$wxOfficialAccountId.equals(other$wxOfficialAccountId)) return false;
        final Object this$wxStoreAppId = this.getWxStoreAppId();
        final Object other$wxStoreAppId = other.getWxStoreAppId();
        if (this$wxStoreAppId == null ? other$wxStoreAppId != null : !this$wxStoreAppId.equals(other$wxStoreAppId)) return false;
        final Object this$valList = this.getValList();
        final Object other$valList = other.getValList();
        if (this$valList == null ? other$valList != null : !this$valList.equals(other$valList)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$appPath = this.getAppPath();
        final Object other$appPath = other.getAppPath();
        if (this$appPath == null ? other$appPath != null : !this$appPath.equals(other$appPath)) return false;
        final Object this$meetingNo = this.getMeetingNo();
        final Object other$meetingNo = other.getMeetingNo();
        if (this$meetingNo == null ? other$meetingNo != null : !this$meetingNo.equals(other$meetingNo)) return false;
        final Object this$album = this.getAlbum();
        final Object other$album = other.getAlbum();
        if (this$album == null ? other$album != null : !this$album.equals(other$album)) return false;
        final Object this$orientation = this.getOrientation();
        final Object other$orientation = other.getOrientation();
        if (this$orientation == null ? other$orientation != null : !this$orientation.equals(other$orientation)) return false;
        final Object this$webUrl = this.getWebUrl();
        final Object other$webUrl = other.getWebUrl();
        if (this$webUrl == null ? other$webUrl != null : !this$webUrl.equals(other$webUrl)) return false;
        final Object this$categorySnOptions = this.getCategorySnOptions();
        final Object other$categorySnOptions = other.getCategorySnOptions();
        if (this$categorySnOptions == null ? other$categorySnOptions != null : !this$categorySnOptions.equals(other$categorySnOptions)) return false;
        final Object this$activityPermission = this.getActivityPermission();
        final Object other$activityPermission = other.getActivityPermission();
        if (this$activityPermission == null ? other$activityPermission != null : !this$activityPermission.equals(other$activityPermission)) return false;
        final Object this$customerPath = this.getCustomerPath();
        final Object other$customerPath = other.getCustomerPath();
        if (this$customerPath == null ? other$customerPath != null : !this$customerPath.equals(other$customerPath)) return false;
        final Object this$branchShowType = this.getBranchShowType();
        final Object other$branchShowType = other.getBranchShowType();
        if (this$branchShowType == null ? other$branchShowType != null : !this$branchShowType.equals(other$branchShowType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof IconOtherSet;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $liveType = this.getLiveType();
        result = result * PRIME + ($liveType == null ? 43 : $liveType.hashCode());
        final Object $albumId = this.getAlbumId();
        result = result * PRIME + ($albumId == null ? 43 : $albumId.hashCode());
        final Object $albumType = this.getAlbumType();
        result = result * PRIME + ($albumType == null ? 43 : $albumType.hashCode());
        final Object $tabDisplayType = this.getTabDisplayType();
        result = result * PRIME + ($tabDisplayType == null ? 43 : $tabDisplayType.hashCode());
        final Object $canHideImg = this.getCanHideImg();
        result = result * PRIME + ($canHideImg == null ? 43 : $canHideImg.hashCode());
        final Object $serviceShowType = this.getServiceShowType();
        result = result * PRIME + ($serviceShowType == null ? 43 : $serviceShowType.hashCode());
        final Object $canHideSearch = this.getCanHideSearch();
        result = result * PRIME + ($canHideSearch == null ? 43 : $canHideSearch.hashCode());
        final Object $columnWidth = this.getColumnWidth();
        result = result * PRIME + ($columnWidth == null ? 43 : $columnWidth.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $toolbarPurview = this.getToolbarPurview();
        result = result * PRIME + ($toolbarPurview == null ? 43 : $toolbarPurview.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $powerType = this.getPowerType();
        result = result * PRIME + ($powerType == null ? 43 : $powerType.hashCode());
        final Object $val = this.getVal();
        result = result * PRIME + ($val == null ? 43 : $val.hashCode());
        final Object $groupType = this.getGroupType();
        result = result * PRIME + ($groupType == null ? 43 : $groupType.hashCode());
        final Object $memberTagGroupIds = this.getMemberTagGroupIds();
        result = result * PRIME + ($memberTagGroupIds == null ? 43 : $memberTagGroupIds.hashCode());
        final Object $wxFinderUserNameId = this.getWxFinderUserNameId();
        result = result * PRIME + ($wxFinderUserNameId == null ? 43 : $wxFinderUserNameId.hashCode());
        final Object $wxOfficialAccountId = this.getWxOfficialAccountId();
        result = result * PRIME + ($wxOfficialAccountId == null ? 43 : $wxOfficialAccountId.hashCode());
        final Object $wxStoreAppId = this.getWxStoreAppId();
        result = result * PRIME + ($wxStoreAppId == null ? 43 : $wxStoreAppId.hashCode());
        final Object $valList = this.getValList();
        result = result * PRIME + ($valList == null ? 43 : $valList.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $appPath = this.getAppPath();
        result = result * PRIME + ($appPath == null ? 43 : $appPath.hashCode());
        final Object $meetingNo = this.getMeetingNo();
        result = result * PRIME + ($meetingNo == null ? 43 : $meetingNo.hashCode());
        final Object $album = this.getAlbum();
        result = result * PRIME + ($album == null ? 43 : $album.hashCode());
        final Object $orientation = this.getOrientation();
        result = result * PRIME + ($orientation == null ? 43 : $orientation.hashCode());
        final Object $webUrl = this.getWebUrl();
        result = result * PRIME + ($webUrl == null ? 43 : $webUrl.hashCode());
        final Object $categorySnOptions = this.getCategorySnOptions();
        result = result * PRIME + ($categorySnOptions == null ? 43 : $categorySnOptions.hashCode());
        final Object $activityPermission = this.getActivityPermission();
        result = result * PRIME + ($activityPermission == null ? 43 : $activityPermission.hashCode());
        final Object $customerPath = this.getCustomerPath();
        result = result * PRIME + ($customerPath == null ? 43 : $customerPath.hashCode());
        final Object $branchShowType = this.getBranchShowType();
        result = result * PRIME + ($branchShowType == null ? 43 : $branchShowType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "IconOtherSet(showType=" + this.getShowType() + ", powerType=" + this.getPowerType() + ", val=" + this.getVal() + ", groupType=" + this.getGroupType() + ", memberTagGroupIds=" + this.getMemberTagGroupIds() + ", wxFinderUserNameId=" + this.getWxFinderUserNameId() + ", wxOfficialAccountId=" + this.getWxOfficialAccountId() + ", wxStoreAppId=" + this.getWxStoreAppId() + ", valList=" + this.getValList() + ", appId=" + this.getAppId() + ", appPath=" + this.getAppPath() + ", liveType=" + this.getLiveType() + ", meetingNo=" + this.getMeetingNo() + ", album=" + this.getAlbum() + ", orientation=" + this.getOrientation() + ", albumId=" + this.getAlbumId() + ", albumType=" + this.getAlbumType() + ", tabDisplayType=" + this.getTabDisplayType() + ", canHideImg=" + this.getCanHideImg() + ", serviceShowType=" + this.getServiceShowType() + ", canHideSearch=" + this.getCanHideSearch() + ", webUrl=" + this.getWebUrl() + ", columnWidth=" + this.getColumnWidth() + ", tagId=" + this.getTagId() + ", certType=" + this.getCertType() + ", categorySnOptions=" + this.getCategorySnOptions() + ", toolbarPurview=" + this.getToolbarPurview() + ", activityPermission=" + this.getActivityPermission() + ", categorySn=" + this.getCategorySn() + ", customerPath=" + this.getCustomerPath() + ", branchShowType=" + this.getBranchShowType() + ")";
    }
}
