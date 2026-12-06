package com.shy.db.dto;

import java.math.BigDecimal;

/**
 * @author lxl
 * @Description 多费用报名
 * @createTime 2023年08月30日 12:25:00
 */
public class MultiFeeDto {
    private Integer buyNum;
    private Long feeId;
    /**
     * 票种原价
     */
    private BigDecimal originalFee;
    /**
     * 票种实际支付金额
     */
    private BigDecimal changeFee;
    /**
     * 票种总金额
     */
    private BigDecimal totalFee;
    /**
     * 折扣来源 none/member/group
     */
    private String discountSource;
    private String feeName;
    private String feeDesc;
    private Long requestId;
    private Long signUserId;
    /**
     * 上传凭证图片地址
     */
    private String proofUrl;

    public String feeNameWithNum() {
        if (feeName == null || this.buyNum == null || this.buyNum <= 1) {
            return feeName;
        }
        return feeName.concat("*").concat(getBuyNum().toString());
    }

    public MultiFeeDto() {
    }

    public Integer getBuyNum() {
        return this.buyNum;
    }

    public Long getFeeId() {
        return this.feeId;
    }

    /**
     * 票种原价
     */
    public BigDecimal getOriginalFee() {
        return this.originalFee;
    }

    /**
     * 票种实际支付金额
     */
    public BigDecimal getChangeFee() {
        return this.changeFee;
    }

    /**
     * 票种总金额
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 折扣来源 none/member/group
     */
    public String getDiscountSource() {
        return this.discountSource;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * 上传凭证图片地址
     */
    public String getProofUrl() {
        return this.proofUrl;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    /**
     * 票种原价
     */
    public void setOriginalFee(final BigDecimal originalFee) {
        this.originalFee = originalFee;
    }

    /**
     * 票种实际支付金额
     */
    public void setChangeFee(final BigDecimal changeFee) {
        this.changeFee = changeFee;
    }

    /**
     * 票种总金额
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 折扣来源 none/member/group
     */
    public void setDiscountSource(final String discountSource) {
        this.discountSource = discountSource;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * 上传凭证图片地址
     */
    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MultiFeeDto)) return false;
        final MultiFeeDto other = (MultiFeeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$originalFee = this.getOriginalFee();
        final Object other$originalFee = other.getOriginalFee();
        if (this$originalFee == null ? other$originalFee != null : !this$originalFee.equals(other$originalFee)) return false;
        final Object this$changeFee = this.getChangeFee();
        final Object other$changeFee = other.getChangeFee();
        if (this$changeFee == null ? other$changeFee != null : !this$changeFee.equals(other$changeFee)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$discountSource = this.getDiscountSource();
        final Object other$discountSource = other.getDiscountSource();
        if (this$discountSource == null ? other$discountSource != null : !this$discountSource.equals(other$discountSource)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MultiFeeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $originalFee = this.getOriginalFee();
        result = result * PRIME + ($originalFee == null ? 43 : $originalFee.hashCode());
        final Object $changeFee = this.getChangeFee();
        result = result * PRIME + ($changeFee == null ? 43 : $changeFee.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $discountSource = this.getDiscountSource();
        result = result * PRIME + ($discountSource == null ? 43 : $discountSource.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MultiFeeDto(buyNum=" + this.getBuyNum() + ", feeId=" + this.getFeeId() + ", originalFee=" + this.getOriginalFee() + ", changeFee=" + this.getChangeFee() + ", totalFee=" + this.getTotalFee() + ", discountSource=" + this.getDiscountSource() + ", feeName=" + this.getFeeName() + ", feeDesc=" + this.getFeeDesc() + ", requestId=" + this.getRequestId() + ", signUserId=" + this.getSignUserId() + ", proofUrl=" + this.getProofUrl() + ")";
    }
}
