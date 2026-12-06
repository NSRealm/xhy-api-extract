package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_member_class_hour`")
public class XhyMemberClassHour implements Serializable {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`member_id`")
    private Long memberId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`class_hours`")
    @NotNull(groups = Valid.Create.class, message = "classHours can\'t be null!")
    private BigDecimal classHours;
    @Column(name = "`event_time`")
    @NotNull(groups = Valid.Create.class, message = "eventTime can\'t be null!")
    private Date eventTime;
    @Column(name = "`content`")
    private String content;
    /**
     * 来源：1手工/导入 2在线课堂
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    /**
     * 来源业务id，在线课堂为 zp_online_classroom.id（课时）
     */
    @Column(name = "`source_id`")
    private Long sourceId;
    /**
     * 占用该条的证书记录 id（zp_member_cert.id），空表示可申请
     */
    @Column(name = "`member_cert_id`")
    private Long memberCertId;
    /**
     * 学时类型：1常规培训 2继续教育；发放时取课程的 trainingType 快照，之后只看本字段
     */
    @Column(name = "`class_hour_type`")
    private Integer classHourType;
    /**
     * 学时年度（课程归属年度），空表示通用学时
     */
    @Column(name = "`class_hour_year`")
    private Integer classHourYear;
    /**
     * 来源课程id（学员报名课程id；手工/导入为NULL）
     */
    @Column(name = "`course_id`")
    private Long courseId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyMemberClassHour() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    public Date getEventTime() {
        return this.eventTime;
    }

    public String getContent() {
        return this.content;
    }

    /**
     * 来源：1手工/导入 2在线课堂
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 来源业务id，在线课堂为 zp_online_classroom.id（课时）
     */
    public Long getSourceId() {
        return this.sourceId;
    }

    /**
     * 占用该条的证书记录 id（zp_member_cert.id），空表示可申请
     */
    public Long getMemberCertId() {
        return this.memberCertId;
    }

    /**
     * 学时类型：1常规培训 2继续教育；发放时取课程的 trainingType 快照，之后只看本字段
     */
    public Integer getClassHourType() {
        return this.classHourType;
    }

    /**
     * 学时年度（课程归属年度），空表示通用学时
     */
    public Integer getClassHourYear() {
        return this.classHourYear;
    }

    /**
     * 来源课程id（学员报名课程id；手工/导入为NULL）
     */
    public Long getCourseId() {
        return this.courseId;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    public void setEventTime(final Date eventTime) {
        this.eventTime = eventTime;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 来源：1手工/导入 2在线课堂
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 来源业务id，在线课堂为 zp_online_classroom.id（课时）
     */
    public void setSourceId(final Long sourceId) {
        this.sourceId = sourceId;
    }

    /**
     * 占用该条的证书记录 id（zp_member_cert.id），空表示可申请
     */
    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    /**
     * 学时类型：1常规培训 2继续教育；发放时取课程的 trainingType 快照，之后只看本字段
     */
    public void setClassHourType(final Integer classHourType) {
        this.classHourType = classHourType;
    }

    /**
     * 学时年度（课程归属年度），空表示通用学时
     */
    public void setClassHourYear(final Integer classHourYear) {
        this.classHourYear = classHourYear;
    }

    /**
     * 来源课程id（学员报名课程id；手工/导入为NULL）
     */
    public void setCourseId(final Long courseId) {
        this.courseId = courseId;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberClassHour)) return false;
        final XhyMemberClassHour other = (XhyMemberClassHour) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$sourceId = this.getSourceId();
        final Object other$sourceId = other.getSourceId();
        if (this$sourceId == null ? other$sourceId != null : !this$sourceId.equals(other$sourceId)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$classHourType = this.getClassHourType();
        final Object other$classHourType = other.getClassHourType();
        if (this$classHourType == null ? other$classHourType != null : !this$classHourType.equals(other$classHourType)) return false;
        final Object this$classHourYear = this.getClassHourYear();
        final Object other$classHourYear = other.getClassHourYear();
        if (this$classHourYear == null ? other$classHourYear != null : !this$classHourYear.equals(other$classHourYear)) return false;
        final Object this$courseId = this.getCourseId();
        final Object other$courseId = other.getCourseId();
        if (this$courseId == null ? other$courseId != null : !this$courseId.equals(other$courseId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$eventTime = this.getEventTime();
        final Object other$eventTime = other.getEventTime();
        if (this$eventTime == null ? other$eventTime != null : !this$eventTime.equals(other$eventTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberClassHour;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $sourceId = this.getSourceId();
        result = result * PRIME + ($sourceId == null ? 43 : $sourceId.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $classHourType = this.getClassHourType();
        result = result * PRIME + ($classHourType == null ? 43 : $classHourType.hashCode());
        final Object $classHourYear = this.getClassHourYear();
        result = result * PRIME + ($classHourYear == null ? 43 : $classHourYear.hashCode());
        final Object $courseId = this.getCourseId();
        result = result * PRIME + ($courseId == null ? 43 : $courseId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $eventTime = this.getEventTime();
        result = result * PRIME + ($eventTime == null ? 43 : $eventTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberClassHour(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", classHours=" + this.getClassHours() + ", eventTime=" + this.getEventTime() + ", content=" + this.getContent() + ", sourceType=" + this.getSourceType() + ", sourceId=" + this.getSourceId() + ", memberCertId=" + this.getMemberCertId() + ", classHourType=" + this.getClassHourType() + ", classHourYear=" + this.getClassHourYear() + ", courseId=" + this.getCourseId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
