package com.shy.common.vo;

import java.util.Date;

/**
 * @author lxl
 * @Description 资源分配vo
 * @createTime 2025年01月13日 16:48:00
 */
public class ActivityResourceVo {
    /**
     * resourceId
     */
    private Integer id;
    private Integer shId;
    private Integer tableNo;
    private Integer tableId;
    private String tableName;
    private String groupNo;
    private Integer activityId;
    private Long agendaId;
    private String resourceName;
    private String longitude;
    private String latitude;
    private Date createTime;
    private Date updateTime;
    private String unallocatedSeat;
    private Boolean onShow;
    private Boolean autoGroupNo;
    /**
     * 是否组间可见
     */
    private Boolean groupVisible;
    /**
     * 是否组内可见
     */
    private Boolean groupInsideVisible;
    /**
     * 资源引导链接 articleId
     */
    private Integer resourceLink;

    public ActivityResourceVo() {
    }

    /**
     * resourceId
     */
    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getTableNo() {
        return this.tableNo;
    }

    public Integer getTableId() {
        return this.tableId;
    }

    public String getTableName() {
        return this.tableName;
    }

    public String getGroupNo() {
        return this.groupNo;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    public Long getAgendaId() {
        return this.agendaId;
    }

    public String getResourceName() {
        return this.resourceName;
    }

    public String getLongitude() {
        return this.longitude;
    }

    public String getLatitude() {
        return this.latitude;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public String getUnallocatedSeat() {
        return this.unallocatedSeat;
    }

    public Boolean getOnShow() {
        return this.onShow;
    }

    public Boolean getAutoGroupNo() {
        return this.autoGroupNo;
    }

    /**
     * 是否组间可见
     */
    public Boolean getGroupVisible() {
        return this.groupVisible;
    }

    /**
     * 是否组内可见
     */
    public Boolean getGroupInsideVisible() {
        return this.groupInsideVisible;
    }

    /**
     * 资源引导链接 articleId
     */
    public Integer getResourceLink() {
        return this.resourceLink;
    }

    /**
     * resourceId
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTableNo(final Integer tableNo) {
        this.tableNo = tableNo;
    }

    public void setTableId(final Integer tableId) {
        this.tableId = tableId;
    }

    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    public void setGroupNo(final String groupNo) {
        this.groupNo = groupNo;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    public void setAgendaId(final Long agendaId) {
        this.agendaId = agendaId;
    }

    public void setResourceName(final String resourceName) {
        this.resourceName = resourceName;
    }

    public void setLongitude(final String longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(final String latitude) {
        this.latitude = latitude;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setUnallocatedSeat(final String unallocatedSeat) {
        this.unallocatedSeat = unallocatedSeat;
    }

    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    public void setAutoGroupNo(final Boolean autoGroupNo) {
        this.autoGroupNo = autoGroupNo;
    }

    /**
     * 是否组间可见
     */
    public void setGroupVisible(final Boolean groupVisible) {
        this.groupVisible = groupVisible;
    }

    /**
     * 是否组内可见
     */
    public void setGroupInsideVisible(final Boolean groupInsideVisible) {
        this.groupInsideVisible = groupInsideVisible;
    }

    /**
     * 资源引导链接 articleId
     */
    public void setResourceLink(final Integer resourceLink) {
        this.resourceLink = resourceLink;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityResourceVo)) return false;
        final ActivityResourceVo other = (ActivityResourceVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tableNo = this.getTableNo();
        final Object other$tableNo = other.getTableNo();
        if (this$tableNo == null ? other$tableNo != null : !this$tableNo.equals(other$tableNo)) return false;
        final Object this$tableId = this.getTableId();
        final Object other$tableId = other.getTableId();
        if (this$tableId == null ? other$tableId != null : !this$tableId.equals(other$tableId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$agendaId = this.getAgendaId();
        final Object other$agendaId = other.getAgendaId();
        if (this$agendaId == null ? other$agendaId != null : !this$agendaId.equals(other$agendaId)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$autoGroupNo = this.getAutoGroupNo();
        final Object other$autoGroupNo = other.getAutoGroupNo();
        if (this$autoGroupNo == null ? other$autoGroupNo != null : !this$autoGroupNo.equals(other$autoGroupNo)) return false;
        final Object this$groupVisible = this.getGroupVisible();
        final Object other$groupVisible = other.getGroupVisible();
        if (this$groupVisible == null ? other$groupVisible != null : !this$groupVisible.equals(other$groupVisible)) return false;
        final Object this$groupInsideVisible = this.getGroupInsideVisible();
        final Object other$groupInsideVisible = other.getGroupInsideVisible();
        if (this$groupInsideVisible == null ? other$groupInsideVisible != null : !this$groupInsideVisible.equals(other$groupInsideVisible)) return false;
        final Object this$resourceLink = this.getResourceLink();
        final Object other$resourceLink = other.getResourceLink();
        if (this$resourceLink == null ? other$resourceLink != null : !this$resourceLink.equals(other$resourceLink)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$groupNo = this.getGroupNo();
        final Object other$groupNo = other.getGroupNo();
        if (this$groupNo == null ? other$groupNo != null : !this$groupNo.equals(other$groupNo)) return false;
        final Object this$resourceName = this.getResourceName();
        final Object other$resourceName = other.getResourceName();
        if (this$resourceName == null ? other$resourceName != null : !this$resourceName.equals(other$resourceName)) return false;
        final Object this$longitude = this.getLongitude();
        final Object other$longitude = other.getLongitude();
        if (this$longitude == null ? other$longitude != null : !this$longitude.equals(other$longitude)) return false;
        final Object this$latitude = this.getLatitude();
        final Object other$latitude = other.getLatitude();
        if (this$latitude == null ? other$latitude != null : !this$latitude.equals(other$latitude)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$unallocatedSeat = this.getUnallocatedSeat();
        final Object other$unallocatedSeat = other.getUnallocatedSeat();
        if (this$unallocatedSeat == null ? other$unallocatedSeat != null : !this$unallocatedSeat.equals(other$unallocatedSeat)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityResourceVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tableNo = this.getTableNo();
        result = result * PRIME + ($tableNo == null ? 43 : $tableNo.hashCode());
        final Object $tableId = this.getTableId();
        result = result * PRIME + ($tableId == null ? 43 : $tableId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $agendaId = this.getAgendaId();
        result = result * PRIME + ($agendaId == null ? 43 : $agendaId.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $autoGroupNo = this.getAutoGroupNo();
        result = result * PRIME + ($autoGroupNo == null ? 43 : $autoGroupNo.hashCode());
        final Object $groupVisible = this.getGroupVisible();
        result = result * PRIME + ($groupVisible == null ? 43 : $groupVisible.hashCode());
        final Object $groupInsideVisible = this.getGroupInsideVisible();
        result = result * PRIME + ($groupInsideVisible == null ? 43 : $groupInsideVisible.hashCode());
        final Object $resourceLink = this.getResourceLink();
        result = result * PRIME + ($resourceLink == null ? 43 : $resourceLink.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $groupNo = this.getGroupNo();
        result = result * PRIME + ($groupNo == null ? 43 : $groupNo.hashCode());
        final Object $resourceName = this.getResourceName();
        result = result * PRIME + ($resourceName == null ? 43 : $resourceName.hashCode());
        final Object $longitude = this.getLongitude();
        result = result * PRIME + ($longitude == null ? 43 : $longitude.hashCode());
        final Object $latitude = this.getLatitude();
        result = result * PRIME + ($latitude == null ? 43 : $latitude.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $unallocatedSeat = this.getUnallocatedSeat();
        result = result * PRIME + ($unallocatedSeat == null ? 43 : $unallocatedSeat.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityResourceVo(id=" + this.getId() + ", shId=" + this.getShId() + ", tableNo=" + this.getTableNo() + ", tableId=" + this.getTableId() + ", tableName=" + this.getTableName() + ", groupNo=" + this.getGroupNo() + ", activityId=" + this.getActivityId() + ", agendaId=" + this.getAgendaId() + ", resourceName=" + this.getResourceName() + ", longitude=" + this.getLongitude() + ", latitude=" + this.getLatitude() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", unallocatedSeat=" + this.getUnallocatedSeat() + ", onShow=" + this.getOnShow() + ", autoGroupNo=" + this.getAutoGroupNo() + ", groupVisible=" + this.getGroupVisible() + ", groupInsideVisible=" + this.getGroupInsideVisible() + ", resourceLink=" + this.getResourceLink() + ")";
    }
}
