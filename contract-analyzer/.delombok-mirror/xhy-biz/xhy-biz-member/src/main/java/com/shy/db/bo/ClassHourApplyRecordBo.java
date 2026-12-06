package com.shy.db.bo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 证书申请时所选学时的校验快照：一次查询拿到金额、类型、年度与占用状态。
 */
public class ClassHourApplyRecordBo implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private BigDecimal classHours;
    /**
     * 学时类型：1常规培训 2继续教育
     */
    private Integer classHourType;
    /**
     * 学时年度，空表示通用学时
     */
    private Integer classHourYear;
    /**
     * 占用该学时的证书记录 id，非空表示已被证书占用
     */
    private Long memberCertId;

    public ClassHourApplyRecordBo() {
    }

    public Long getId() {
        return this.id;
    }

    public BigDecimal getClassHours() {
        return this.classHours;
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

    /**
     * 占用该学时的证书记录 id，非空表示已被证书占用
     */
    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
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

    /**
     * 占用该学时的证书记录 id，非空表示已被证书占用
     */
    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ClassHourApplyRecordBo)) return false;
        final ClassHourApplyRecordBo other = (ClassHourApplyRecordBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$classHourType = this.getClassHourType();
        final Object other$classHourType = other.getClassHourType();
        if (this$classHourType == null ? other$classHourType != null : !this$classHourType.equals(other$classHourType)) return false;
        final Object this$classHourYear = this.getClassHourYear();
        final Object other$classHourYear = other.getClassHourYear();
        if (this$classHourYear == null ? other$classHourYear != null : !this$classHourYear.equals(other$classHourYear)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ClassHourApplyRecordBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $classHourType = this.getClassHourType();
        result = result * PRIME + ($classHourType == null ? 43 : $classHourType.hashCode());
        final Object $classHourYear = this.getClassHourYear();
        result = result * PRIME + ($classHourYear == null ? 43 : $classHourYear.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ClassHourApplyRecordBo(id=" + this.getId() + ", classHours=" + this.getClassHours() + ", classHourType=" + this.getClassHourType() + ", classHourYear=" + this.getClassHourYear() + ", memberCertId=" + this.getMemberCertId() + ")";
    }
}
