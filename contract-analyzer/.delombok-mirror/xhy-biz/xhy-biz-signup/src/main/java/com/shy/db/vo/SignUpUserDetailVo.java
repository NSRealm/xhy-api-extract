package com.shy.db.vo;

import com.shy.db.entity.XhySignUpUser;
import java.util.List;

public class SignUpUserDetailVo {
    private List<XhySignUpUser> signUpUsers;
    private Integer buyNum;
    private Integer pyId;
    private Integer auditStatus;
    private Integer cancelStatus;
    private Integer refundStatus;
    private String qrCode;
    private Long formId;
    private Integer registerCount;
    private Long subjectId;
    private Integer subjectType;
    /**
     * 报名人员的signUpUserId
     */
    private Long registrationUserId;

    public SignUpUserDetailVo() {
    }

    public List<XhySignUpUser> getSignUpUsers() {
        return this.signUpUsers;
    }

    public Integer getBuyNum() {
        return this.buyNum;
    }

    public Integer getPyId() {
        return this.pyId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getCancelStatus() {
        return this.cancelStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 报名人员的signUpUserId
     */
    public Long getRegistrationUserId() {
        return this.registrationUserId;
    }

    public void setSignUpUsers(final List<XhySignUpUser> signUpUsers) {
        this.signUpUsers = signUpUsers;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setPyId(final Integer pyId) {
        this.pyId = pyId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setCancelStatus(final Integer cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 报名人员的signUpUserId
     */
    public void setRegistrationUserId(final Long registrationUserId) {
        this.registrationUserId = registrationUserId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpUserDetailVo)) return false;
        final SignUpUserDetailVo other = (SignUpUserDetailVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$pyId = this.getPyId();
        final Object other$pyId = other.getPyId();
        if (this$pyId == null ? other$pyId != null : !this$pyId.equals(other$pyId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$cancelStatus = this.getCancelStatus();
        final Object other$cancelStatus = other.getCancelStatus();
        if (this$cancelStatus == null ? other$cancelStatus != null : !this$cancelStatus.equals(other$cancelStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$registrationUserId = this.getRegistrationUserId();
        final Object other$registrationUserId = other.getRegistrationUserId();
        if (this$registrationUserId == null ? other$registrationUserId != null : !this$registrationUserId.equals(other$registrationUserId)) return false;
        final Object this$signUpUsers = this.getSignUpUsers();
        final Object other$signUpUsers = other.getSignUpUsers();
        if (this$signUpUsers == null ? other$signUpUsers != null : !this$signUpUsers.equals(other$signUpUsers)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpUserDetailVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $pyId = this.getPyId();
        result = result * PRIME + ($pyId == null ? 43 : $pyId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $cancelStatus = this.getCancelStatus();
        result = result * PRIME + ($cancelStatus == null ? 43 : $cancelStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $registrationUserId = this.getRegistrationUserId();
        result = result * PRIME + ($registrationUserId == null ? 43 : $registrationUserId.hashCode());
        final Object $signUpUsers = this.getSignUpUsers();
        result = result * PRIME + ($signUpUsers == null ? 43 : $signUpUsers.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpUserDetailVo(signUpUsers=" + this.getSignUpUsers() + ", buyNum=" + this.getBuyNum() + ", pyId=" + this.getPyId() + ", auditStatus=" + this.getAuditStatus() + ", cancelStatus=" + this.getCancelStatus() + ", refundStatus=" + this.getRefundStatus() + ", qrCode=" + this.getQrCode() + ", formId=" + this.getFormId() + ", registerCount=" + this.getRegisterCount() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", registrationUserId=" + this.getRegistrationUserId() + ")";
    }
}
