package com.shy.db.bo;

import com.shy.db.entity.ZpMemberCert;
import java.util.Date;

/**
 * 有效默认证实例及关联会员/任职/专家主体信息
 */
public class EffectiveDefaultCertBo {
    private ZpMemberCert memberCert;
    private Long formId;
    private Boolean temporaryValid;
    private Long memberId;
    private Long userId;
    private Long companyId;
    private Integer memberType;
    private String memberNo;
    private Date payedTo;
    private String expertNo;

    public EffectiveDefaultCertBo() {
    }

    public ZpMemberCert getMemberCert() {
        return this.memberCert;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Boolean getTemporaryValid() {
        return this.temporaryValid;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getMemberNo() {
        return this.memberNo;
    }

    public Date getPayedTo() {
        return this.payedTo;
    }

    public String getExpertNo() {
        return this.expertNo;
    }

    public void setMemberCert(final ZpMemberCert memberCert) {
        this.memberCert = memberCert;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setTemporaryValid(final Boolean temporaryValid) {
        this.temporaryValid = temporaryValid;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setMemberNo(final String memberNo) {
        this.memberNo = memberNo;
    }

    public void setPayedTo(final Date payedTo) {
        this.payedTo = payedTo;
    }

    public void setExpertNo(final String expertNo) {
        this.expertNo = expertNo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof EffectiveDefaultCertBo)) return false;
        final EffectiveDefaultCertBo other = (EffectiveDefaultCertBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$temporaryValid = this.getTemporaryValid();
        final Object other$temporaryValid = other.getTemporaryValid();
        if (this$temporaryValid == null ? other$temporaryValid != null : !this$temporaryValid.equals(other$temporaryValid)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$memberCert = this.getMemberCert();
        final Object other$memberCert = other.getMemberCert();
        if (this$memberCert == null ? other$memberCert != null : !this$memberCert.equals(other$memberCert)) return false;
        final Object this$memberNo = this.getMemberNo();
        final Object other$memberNo = other.getMemberNo();
        if (this$memberNo == null ? other$memberNo != null : !this$memberNo.equals(other$memberNo)) return false;
        final Object this$payedTo = this.getPayedTo();
        final Object other$payedTo = other.getPayedTo();
        if (this$payedTo == null ? other$payedTo != null : !this$payedTo.equals(other$payedTo)) return false;
        final Object this$expertNo = this.getExpertNo();
        final Object other$expertNo = other.getExpertNo();
        if (this$expertNo == null ? other$expertNo != null : !this$expertNo.equals(other$expertNo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof EffectiveDefaultCertBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $temporaryValid = this.getTemporaryValid();
        result = result * PRIME + ($temporaryValid == null ? 43 : $temporaryValid.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $memberCert = this.getMemberCert();
        result = result * PRIME + ($memberCert == null ? 43 : $memberCert.hashCode());
        final Object $memberNo = this.getMemberNo();
        result = result * PRIME + ($memberNo == null ? 43 : $memberNo.hashCode());
        final Object $payedTo = this.getPayedTo();
        result = result * PRIME + ($payedTo == null ? 43 : $payedTo.hashCode());
        final Object $expertNo = this.getExpertNo();
        result = result * PRIME + ($expertNo == null ? 43 : $expertNo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "EffectiveDefaultCertBo(memberCert=" + this.getMemberCert() + ", formId=" + this.getFormId() + ", temporaryValid=" + this.getTemporaryValid() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", memberType=" + this.getMemberType() + ", memberNo=" + this.getMemberNo() + ", payedTo=" + this.getPayedTo() + ", expertNo=" + this.getExpertNo() + ")";
    }
}
