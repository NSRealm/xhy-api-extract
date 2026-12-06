package com.shy.db.dto;

import java.math.BigDecimal;

/**
 * @author lxl
 * @Description 报名人员费用dto
 * @createTime 2023年09月06日 16:33:00
 */
public class SignUserFeeDto {
    private Long signUserId;
    private Long feeId;
    private String feeName;
    private String feeDesc;
    private String typeName;
    private Integer buyNum;
    private BigDecimal memberFee;
    private BigDecimal noMemberFee;
    /**
     * 票种原价，用于待报名池和批量转正式保留未折价快照。
     */
    private BigDecimal originalFee;
    private BigDecimal changeFee;
    /**
     * 费用凭证地址；仅 xhy_sign_user_fee 中存在，用于待报名池编辑回显。
     */
    private String proofUrl;

    public SignUserFeeDto() {
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getFeeId() {
        return this.feeId;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Integer getBuyNum() {
        return this.buyNum;
    }

    public BigDecimal getMemberFee() {
        return this.memberFee;
    }

    public BigDecimal getNoMemberFee() {
        return this.noMemberFee;
    }

    /**
     * 票种原价，用于待报名池和批量转正式保留未折价快照。
     */
    public BigDecimal getOriginalFee() {
        return this.originalFee;
    }

    public BigDecimal getChangeFee() {
        return this.changeFee;
    }

    /**
     * 费用凭证地址；仅 xhy_sign_user_fee 中存在，用于待报名池编辑回显。
     */
    public String getProofUrl() {
        return this.proofUrl;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setMemberFee(final BigDecimal memberFee) {
        this.memberFee = memberFee;
    }

    public void setNoMemberFee(final BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
    }

    /**
     * 票种原价，用于待报名池和批量转正式保留未折价快照。
     */
    public void setOriginalFee(final BigDecimal originalFee) {
        this.originalFee = originalFee;
    }

    public void setChangeFee(final BigDecimal changeFee) {
        this.changeFee = changeFee;
    }

    /**
     * 费用凭证地址；仅 xhy_sign_user_fee 中存在，用于待报名池编辑回显。
     */
    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUserFeeDto)) return false;
        final SignUserFeeDto other = (SignUserFeeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$memberFee = this.getMemberFee();
        final Object other$memberFee = other.getMemberFee();
        if (this$memberFee == null ? other$memberFee != null : !this$memberFee.equals(other$memberFee)) return false;
        final Object this$noMemberFee = this.getNoMemberFee();
        final Object other$noMemberFee = other.getNoMemberFee();
        if (this$noMemberFee == null ? other$noMemberFee != null : !this$noMemberFee.equals(other$noMemberFee)) return false;
        final Object this$originalFee = this.getOriginalFee();
        final Object other$originalFee = other.getOriginalFee();
        if (this$originalFee == null ? other$originalFee != null : !this$originalFee.equals(other$originalFee)) return false;
        final Object this$changeFee = this.getChangeFee();
        final Object other$changeFee = other.getChangeFee();
        if (this$changeFee == null ? other$changeFee != null : !this$changeFee.equals(other$changeFee)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUserFeeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $memberFee = this.getMemberFee();
        result = result * PRIME + ($memberFee == null ? 43 : $memberFee.hashCode());
        final Object $noMemberFee = this.getNoMemberFee();
        result = result * PRIME + ($noMemberFee == null ? 43 : $noMemberFee.hashCode());
        final Object $originalFee = this.getOriginalFee();
        result = result * PRIME + ($originalFee == null ? 43 : $originalFee.hashCode());
        final Object $changeFee = this.getChangeFee();
        result = result * PRIME + ($changeFee == null ? 43 : $changeFee.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUserFeeDto(signUserId=" + this.getSignUserId() + ", feeId=" + this.getFeeId() + ", feeName=" + this.getFeeName() + ", feeDesc=" + this.getFeeDesc() + ", typeName=" + this.getTypeName() + ", buyNum=" + this.getBuyNum() + ", memberFee=" + this.getMemberFee() + ", noMemberFee=" + this.getNoMemberFee() + ", originalFee=" + this.getOriginalFee() + ", changeFee=" + this.getChangeFee() + ", proofUrl=" + this.getProofUrl() + ")";
    }
}
