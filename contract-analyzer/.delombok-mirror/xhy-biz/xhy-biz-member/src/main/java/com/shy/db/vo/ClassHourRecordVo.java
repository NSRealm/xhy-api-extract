package com.shy.db.vo;

import java.math.BigDecimal;
import java.util.Date;

public class ClassHourRecordVo {
    private Long id;
    private Date eventTime;
    private String content;
    private BigDecimal classHours;
    /**
     * 占用该学时的证书记录 id，非空表示已被证书申请占用
     */
    private Long memberCertId;
    /**
     * 学时类型：1常规培训 2继续教育
     */
    private Integer classHourType;
    /**
     * 学时年度，空表示通用学时
     */
    private Integer classHourYear;

    public ClassHourRecordVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Date getEventTime() {
        return this.eventTime;
    }

    public String getContent() {
        return this.content;
    }

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    /**
     * 占用该学时的证书记录 id，非空表示已被证书申请占用
     */
    public Long getMemberCertId() {
        return this.memberCertId;
    }

    /**
     * 学时类型：1常规培训 2继续教育
     */
    public Integer getClassHourType() {
        return this.classHourType;
    }

    /**
     * 学时年度，空表示通用学时
     */
    public Integer getClassHourYear() {
        return this.classHourYear;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setEventTime(final Date eventTime) {
        this.eventTime = eventTime;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    /**
     * 占用该学时的证书记录 id，非空表示已被证书申请占用
     */
    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    /**
     * 学时类型：1常规培训 2继续教育
     */
    public void setClassHourType(final Integer classHourType) {
        this.classHourType = classHourType;
    }

    /**
     * 学时年度，空表示通用学时
     */
    public void setClassHourYear(final Integer classHourYear) {
        this.classHourYear = classHourYear;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourRecordVo)) return false;
        final ClassHourRecordVo other = (ClassHourRecordVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$classHourType = this.getClassHourType();
        final Object other$classHourType = other.getClassHourType();
        if (this$classHourType == null ? other$classHourType != null : !this$classHourType.equals(other$classHourType)) return false;
        final Object this$classHourYear = this.getClassHourYear();
        final Object other$classHourYear = other.getClassHourYear();
        if (this$classHourYear == null ? other$classHourYear != null : !this$classHourYear.equals(other$classHourYear)) return false;
        final Object this$eventTime = this.getEventTime();
        final Object other$eventTime = other.getEventTime();
        if (this$eventTime == null ? other$eventTime != null : !this$eventTime.equals(other$eventTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourRecordVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $classHourType = this.getClassHourType();
        result = result * PRIME + ($classHourType == null ? 43 : $classHourType.hashCode());
        final Object $classHourYear = this.getClassHourYear();
        result = result * PRIME + ($classHourYear == null ? 43 : $classHourYear.hashCode());
        final Object $eventTime = this.getEventTime();
        result = result * PRIME + ($eventTime == null ? 43 : $eventTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ClassHourRecordVo(id=" + this.getId() + ", eventTime=" + this.getEventTime() + ", content=" + this.getContent() + ", classHours=" + this.getClassHours() + ", memberCertId=" + this.getMemberCertId() + ", classHourType=" + this.getClassHourType() + ", classHourYear=" + this.getClassHourYear() + ")";
    }
}
