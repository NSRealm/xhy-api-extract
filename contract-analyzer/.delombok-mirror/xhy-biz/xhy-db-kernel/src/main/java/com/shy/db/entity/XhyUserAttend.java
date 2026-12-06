package com.shy.db.entity;

import com.shy.common.enums.UserAttendSubjectTypeEnum;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_user_attend`")
public class XhyUserAttend implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 单位ID
     */
    @Column(name = "`company_id`")
    private Long companyId;
    /**
     * 参与对象：活动ID/培训ID等
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 参与对象类型：活动/培训等
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    /**
     * 类型：1 参与 2 发布
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 开始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 结束时间
     */
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 参与时间
     */
    @Column(name = "`attend_time`")
    private Date attendTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String title;
    /**
     * 参与者姓名，逗号拼接（非表字段）
     */
    @Transient
    private String participantNames;

    @Transient
    public String getSubjectTypeShow() {
        if (subjectType != null) {
            UserAttendSubjectTypeEnum typeEnum = UserAttendSubjectTypeEnum.getByType(subjectType);
            if (typeEnum != null) {
                return typeEnum.getTypeName();
            }
        }
        return null;
    }

    @Transient
    public String getSubjectTypeCode() {
        if (subjectType != null) {
            UserAttendSubjectTypeEnum typeEnum = UserAttendSubjectTypeEnum.getByType(subjectType);
            if (typeEnum != null) {
                return typeEnum.getCode();
            }
        }
        return null;
    }

    public XhyUserAttend() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 单位ID
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 参与对象：活动ID/培训ID等
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 参与对象类型：活动/培训等
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 类型：1 参与 2 发布
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 参与时间
     */
    public Date getAttendTime() {
        return this.attendTime;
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

    public String getTitle() {
        return this.title;
    }

    /**
     * 参与者姓名，逗号拼接（非表字段）
     */
    public String getParticipantNames() {
        return this.participantNames;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 单位ID
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 参与对象：活动ID/培训ID等
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 参与对象类型：活动/培训等
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 类型：1 参与 2 发布
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 参与时间
     */
    public void setAttendTime(final Date attendTime) {
        this.attendTime = attendTime;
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

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 参与者姓名，逗号拼接（非表字段）
     */
    public void setParticipantNames(final String participantNames) {
        this.participantNames = participantNames;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyUserAttend)) return false;
        final XhyUserAttend other = (XhyUserAttend) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$attendTime = this.getAttendTime();
        final Object other$attendTime = other.getAttendTime();
        if (this$attendTime == null ? other$attendTime != null : !this$attendTime.equals(other$attendTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$participantNames = this.getParticipantNames();
        final Object other$participantNames = other.getParticipantNames();
        if (this$participantNames == null ? other$participantNames != null : !this$participantNames.equals(other$participantNames)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyUserAttend;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $attendTime = this.getAttendTime();
        result = result * PRIME + ($attendTime == null ? 43 : $attendTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $participantNames = this.getParticipantNames();
        result = result * PRIME + ($participantNames == null ? 43 : $participantNames.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyUserAttend(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", type=" + this.getType() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", attendTime=" + this.getAttendTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", title=" + this.getTitle() + ", participantNames=" + this.getParticipantNames() + ")";
    }
}
