package com.shy.db.entity;

import com.shy.db.spi.activity.TagInfoInclude;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

/**
 * 会议排座表
 *
 * @author lxl
 */
@Table(name = "`xhy_meeting_seat`")
public class XhyMeetingSeat implements Serializable, TagInfoInclude {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`activity_id`")
    private Integer activityId;
    /**
     * 行号（从1开始）
     */
    @Column(name = "`row_num`")
    private Integer rowNum;
    /**
     * 列号（从1开始）
     */
    @Column(name = "`col_num`")
    private Integer colNum;
    /**
     * 活动报名用户ID（关联报名表）
     */
    @Column(name = "`act_user_id`")
    private Long actUserId;
    /**
     * 是否禁止排座
     */
    @Column(name = "`disabled`")
    private Boolean disabled;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;
    @Transient
    private String username;
    @Transient
    private String companyName;
    @Transient
    private String mobile;
    @Transient
    private String companyJob;
    @Transient
    private String activityTag;

    @Override
    public Long selfSignUserId() {
        return actUserId;
    }

    @Override
    public void putTagName(String tagName) {
        this.activityTag = tagName;
    }

    public XhyMeetingSeat() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 行号（从1开始）
     */
    public Integer getRowNum() {
        return this.rowNum;
    }

    /**
     * 列号（从1开始）
     */
    public Integer getColNum() {
        return this.colNum;
    }

    /**
     * 活动报名用户ID（关联报名表）
     */
    public Long getActUserId() {
        return this.actUserId;
    }

    /**
     * 是否禁止排座
     */
    public Boolean getDisabled() {
        return this.disabled;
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

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getActivityTag() {
        return this.activityTag;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 行号（从1开始）
     */
    public void setRowNum(final Integer rowNum) {
        this.rowNum = rowNum;
    }

    /**
     * 列号（从1开始）
     */
    public void setColNum(final Integer colNum) {
        this.colNum = colNum;
    }

    /**
     * 活动报名用户ID（关联报名表）
     */
    public void setActUserId(final Long actUserId) {
        this.actUserId = actUserId;
    }

    /**
     * 是否禁止排座
     */
    public void setDisabled(final Boolean disabled) {
        this.disabled = disabled;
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

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setActivityTag(final String activityTag) {
        this.activityTag = activityTag;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMeetingSeat)) return false;
        final XhyMeetingSeat other = (XhyMeetingSeat) o;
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
        final Object this$rowNum = this.getRowNum();
        final Object other$rowNum = other.getRowNum();
        if (this$rowNum == null ? other$rowNum != null : !this$rowNum.equals(other$rowNum)) return false;
        final Object this$colNum = this.getColNum();
        final Object other$colNum = other.getColNum();
        if (this$colNum == null ? other$colNum != null : !this$colNum.equals(other$colNum)) return false;
        final Object this$actUserId = this.getActUserId();
        final Object other$actUserId = other.getActUserId();
        if (this$actUserId == null ? other$actUserId != null : !this$actUserId.equals(other$actUserId)) return false;
        final Object this$disabled = this.getDisabled();
        final Object other$disabled = other.getDisabled();
        if (this$disabled == null ? other$disabled != null : !this$disabled.equals(other$disabled)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$activityTag = this.getActivityTag();
        final Object other$activityTag = other.getActivityTag();
        if (this$activityTag == null ? other$activityTag != null : !this$activityTag.equals(other$activityTag)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMeetingSeat;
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
        final Object $rowNum = this.getRowNum();
        result = result * PRIME + ($rowNum == null ? 43 : $rowNum.hashCode());
        final Object $colNum = this.getColNum();
        result = result * PRIME + ($colNum == null ? 43 : $colNum.hashCode());
        final Object $actUserId = this.getActUserId();
        result = result * PRIME + ($actUserId == null ? 43 : $actUserId.hashCode());
        final Object $disabled = this.getDisabled();
        result = result * PRIME + ($disabled == null ? 43 : $disabled.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $activityTag = this.getActivityTag();
        result = result * PRIME + ($activityTag == null ? 43 : $activityTag.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMeetingSeat(id=" + this.getId() + ", shId=" + this.getShId() + ", activityId=" + this.getActivityId() + ", rowNum=" + this.getRowNum() + ", colNum=" + this.getColNum() + ", actUserId=" + this.getActUserId() + ", disabled=" + this.getDisabled() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", mobile=" + this.getMobile() + ", companyJob=" + this.getCompanyJob() + ", activityTag=" + this.getActivityTag() + ")";
    }
}
