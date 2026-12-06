package com.shy.db.entity;

import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.HasSort;
import com.shy.db.spi.activity.TagInfoInclude;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_activity_resource_user`")
public class ZpActivityResourceUser implements Serializable, TagInfoInclude, HasSort<Long> {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 活动id
     */
    @Column(name = "`activity_id`")
    private Integer activityId;
    /**
     * 活动id
     */
    @Column(name = "`resource_id`")
    private Integer resourceId;
    /**
     * 活动报名表id
     */
    @Column(name = "`act_user_id`")
    private Long actUserId;
    /**
     * 宴会桌id
     */
    @Column(name = "`group_id`")
    private Integer groupId;
    /**
     * 组号，用于前端显示
     */
    @Column(name = "`group_no`")
    private String groupNo;
    /**
     * 宴会桌名
     */
    @Transient
    private String tableName;
    /**
     * 实际人数，入席人员可能携带亲属
     */
    @Column(name = "`registration_true`")
    private Integer registrationTrue;
    /**
     * 排序号
     */
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Boolean seated;
    @Transient
    private Long userId;
    @Transient
    private String ownAvatar;
    @Transient
    private String username;
    @Transient
    private String jobName;
    @Transient
    private String activityTag;
    @Transient
    private String companyName;
    @Transient
    private String companyJob;
    @Transient
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    @Transient
    private Boolean checkStatus;
    @Transient
    private Integer isMember;
    @Transient
    private List<Long> actUserIds;
    private static final long serialVersionUID = 1L;

    @Override
    public Long selfSignUserId() {
        return this.getActUserId();
    }

    @Override
    public void putTagName(String tagName) {
        this.setActivityTag(tagName);
    }

    public ZpActivityResourceUser() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 活动id
     */
    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 活动id
     */
    public Integer getResourceId() {
        return this.resourceId;
    }

    /**
     * 活动报名表id
     */
    public Long getActUserId() {
        return this.actUserId;
    }

    /**
     * 宴会桌id
     */
    public Integer getGroupId() {
        return this.groupId;
    }

    /**
     * 组号，用于前端显示
     */
    public String getGroupNo() {
        return this.groupNo;
    }

    /**
     * 宴会桌名
     */
    public String getTableName() {
        return this.tableName;
    }

    /**
     * 实际人数，入席人员可能携带亲属
     */
    public Integer getRegistrationTrue() {
        return this.registrationTrue;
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

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Boolean getSeated() {
        return this.seated;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getUsername() {
        return this.username;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getActivityTag() {
        return this.activityTag;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Boolean getCheckStatus() {
        return this.checkStatus;
    }

    public Integer getIsMember() {
        return this.isMember;
    }

    public List<Long> getActUserIds() {
        return this.actUserIds;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 活动id
     */
    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 活动id
     */
    public void setResourceId(final Integer resourceId) {
        this.resourceId = resourceId;
    }

    /**
     * 活动报名表id
     */
    public void setActUserId(final Long actUserId) {
        this.actUserId = actUserId;
    }

    /**
     * 宴会桌id
     */
    public void setGroupId(final Integer groupId) {
        this.groupId = groupId;
    }

    /**
     * 组号，用于前端显示
     */
    public void setGroupNo(final String groupNo) {
        this.groupNo = groupNo;
    }

    /**
     * 宴会桌名
     */
    public void setTableName(final String tableName) {
        this.tableName = tableName;
    }

    /**
     * 实际人数，入席人员可能携带亲属
     */
    public void setRegistrationTrue(final Integer registrationTrue) {
        this.registrationTrue = registrationTrue;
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

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setSeated(final Boolean seated) {
        this.seated = seated;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setActivityTag(final String activityTag) {
        this.activityTag = activityTag;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCheckStatus(final Boolean checkStatus) {
        this.checkStatus = checkStatus;
    }

    public void setIsMember(final Integer isMember) {
        this.isMember = isMember;
    }

    public void setActUserIds(final List<Long> actUserIds) {
        this.actUserIds = actUserIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpActivityResourceUser)) return false;
        final ZpActivityResourceUser other = (ZpActivityResourceUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$resourceId = this.getResourceId();
        final Object other$resourceId = other.getResourceId();
        if (this$resourceId == null ? other$resourceId != null : !this$resourceId.equals(other$resourceId)) return false;
        final Object this$actUserId = this.getActUserId();
        final Object other$actUserId = other.getActUserId();
        if (this$actUserId == null ? other$actUserId != null : !this$actUserId.equals(other$actUserId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$registrationTrue = this.getRegistrationTrue();
        final Object other$registrationTrue = other.getRegistrationTrue();
        if (this$registrationTrue == null ? other$registrationTrue != null : !this$registrationTrue.equals(other$registrationTrue)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$seated = this.getSeated();
        final Object other$seated = other.getSeated();
        if (this$seated == null ? other$seated != null : !this$seated.equals(other$seated)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$checkStatus = this.getCheckStatus();
        final Object other$checkStatus = other.getCheckStatus();
        if (this$checkStatus == null ? other$checkStatus != null : !this$checkStatus.equals(other$checkStatus)) return false;
        final Object this$isMember = this.getIsMember();
        final Object other$isMember = other.getIsMember();
        if (this$isMember == null ? other$isMember != null : !this$isMember.equals(other$isMember)) return false;
        final Object this$groupNo = this.getGroupNo();
        final Object other$groupNo = other.getGroupNo();
        if (this$groupNo == null ? other$groupNo != null : !this$groupNo.equals(other$groupNo)) return false;
        final Object this$tableName = this.getTableName();
        final Object other$tableName = other.getTableName();
        if (this$tableName == null ? other$tableName != null : !this$tableName.equals(other$tableName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$activityTag = this.getActivityTag();
        final Object other$activityTag = other.getActivityTag();
        if (this$activityTag == null ? other$activityTag != null : !this$activityTag.equals(other$activityTag)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$actUserIds = this.getActUserIds();
        final Object other$actUserIds = other.getActUserIds();
        if (this$actUserIds == null ? other$actUserIds != null : !this$actUserIds.equals(other$actUserIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpActivityResourceUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $resourceId = this.getResourceId();
        result = result * PRIME + ($resourceId == null ? 43 : $resourceId.hashCode());
        final Object $actUserId = this.getActUserId();
        result = result * PRIME + ($actUserId == null ? 43 : $actUserId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $registrationTrue = this.getRegistrationTrue();
        result = result * PRIME + ($registrationTrue == null ? 43 : $registrationTrue.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $seated = this.getSeated();
        result = result * PRIME + ($seated == null ? 43 : $seated.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $checkStatus = this.getCheckStatus();
        result = result * PRIME + ($checkStatus == null ? 43 : $checkStatus.hashCode());
        final Object $isMember = this.getIsMember();
        result = result * PRIME + ($isMember == null ? 43 : $isMember.hashCode());
        final Object $groupNo = this.getGroupNo();
        result = result * PRIME + ($groupNo == null ? 43 : $groupNo.hashCode());
        final Object $tableName = this.getTableName();
        result = result * PRIME + ($tableName == null ? 43 : $tableName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $activityTag = this.getActivityTag();
        result = result * PRIME + ($activityTag == null ? 43 : $activityTag.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $actUserIds = this.getActUserIds();
        result = result * PRIME + ($actUserIds == null ? 43 : $actUserIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpActivityResourceUser(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", resourceId=" + this.getResourceId() + ", actUserId=" + this.getActUserId() + ", groupId=" + this.getGroupId() + ", groupNo=" + this.getGroupNo() + ", tableName=" + this.getTableName() + ", registrationTrue=" + this.getRegistrationTrue() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", seated=" + this.getSeated() + ", userId=" + this.getUserId() + ", ownAvatar=" + this.getOwnAvatar() + ", username=" + this.getUsername() + ", jobName=" + this.getJobName() + ", activityTag=" + this.getActivityTag() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", checkStatus=" + this.getCheckStatus() + ", isMember=" + this.getIsMember() + ", actUserIds=" + this.getActUserIds() + ")";
    }
}
