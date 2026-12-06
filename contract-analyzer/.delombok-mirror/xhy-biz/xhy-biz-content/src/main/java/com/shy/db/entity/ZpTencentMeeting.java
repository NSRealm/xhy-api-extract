package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_tencent_meeting`")
public class ZpTencentMeeting implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`subject_id`")
    @NotNull(groups = Valid.Create.class, message = "subjectId can\'t be null!")
    private Long subjectId;
    @Column(name = "`section_id`")
    private Long sectionId;
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    @Column(name = "`thumb_img`")
    @NotBlank(groups = Valid.Create.class, message = "thumbImg can\'t be null!")
    private String thumbImg;
    @Column(name = "`meeting_no`")
    @NotBlank(groups = Valid.Create.class, message = "meetingNo can\'t be null!")
    private String meetingNo;
    @Column(name = "`start_time`")
    @NotNull(groups = Valid.Create.class, message = "startTime can\'t be null!")
    private Date startTime;
    @Column(name = "`end_time`")
    @NotNull(groups = Valid.Create.class, message = "endTime can\'t be null!")
    private Date endTime;
    /**
     * 1 培训课程会议 2活动会议
     */
    @Column(name = "`type`")
    @NotNull(groups = Valid.Create.class, message = "type can\'t be null!")
    private Integer type;
    /**
     * 打开腾讯会议的方式1-app 2-小程序 仅当type等于1的时候需要该字段，活动会议有其他逻辑判断打开方式
     */
    @Column(name = "`meeting_mode`")
    private Integer meetingMode;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public ZpTencentMeeting() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getSectionId() {
        return this.sectionId;
    }

    public String getTitle() {
        return this.title;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public String getMeetingNo() {
        return this.meetingNo;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 1 培训课程会议 2活动会议
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 打开腾讯会议的方式1-app 2-小程序 仅当type等于1的时候需要该字段，活动会议有其他逻辑判断打开方式
     */
    public Integer getMeetingMode() {
        return this.meetingMode;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Boolean getPublishStatus() {
        return this.publishStatus;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSectionId(final Long sectionId) {
        this.sectionId = sectionId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setMeetingNo(final String meetingNo) {
        this.meetingNo = meetingNo;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 1 培训课程会议 2活动会议
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 打开腾讯会议的方式1-app 2-小程序 仅当type等于1的时候需要该字段，活动会议有其他逻辑判断打开方式
     */
    public void setMeetingMode(final Integer meetingMode) {
        this.meetingMode = meetingMode;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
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
        if (!(o instanceof ZpTencentMeeting)) return false;
        final ZpTencentMeeting other = (ZpTencentMeeting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$sectionId = this.getSectionId();
        final Object other$sectionId = other.getSectionId();
        if (this$sectionId == null ? other$sectionId != null : !this$sectionId.equals(other$sectionId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$meetingMode = this.getMeetingMode();
        final Object other$meetingMode = other.getMeetingMode();
        if (this$meetingMode == null ? other$meetingMode != null : !this$meetingMode.equals(other$meetingMode)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
        final Object this$meetingNo = this.getMeetingNo();
        final Object other$meetingNo = other.getMeetingNo();
        if (this$meetingNo == null ? other$meetingNo != null : !this$meetingNo.equals(other$meetingNo)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpTencentMeeting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $sectionId = this.getSectionId();
        result = result * PRIME + ($sectionId == null ? 43 : $sectionId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $meetingMode = this.getMeetingMode();
        result = result * PRIME + ($meetingMode == null ? 43 : $meetingMode.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $meetingNo = this.getMeetingNo();
        result = result * PRIME + ($meetingNo == null ? 43 : $meetingNo.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpTencentMeeting(id=" + this.getId() + ", shId=" + this.getShId() + ", subjectId=" + this.getSubjectId() + ", sectionId=" + this.getSectionId() + ", title=" + this.getTitle() + ", thumbImg=" + this.getThumbImg() + ", meetingNo=" + this.getMeetingNo() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", type=" + this.getType() + ", meetingMode=" + this.getMeetingMode() + ", createTime=" + this.getCreateTime() + ", publishStatus=" + this.getPublishStatus() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
