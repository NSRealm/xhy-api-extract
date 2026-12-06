package com.shy.db.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_sign_user_fee`")
public class XhySignUserFee implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * sign_user主键id
     */
    @Column(name = "`sign_user_id`")
    private Long signUserId;
    /**
     * sign_fee主键id
     */
    @Column(name = "`fee_id`")
    private Long feeId;
    /**
     * 原价
     */
    @Column(name = "original_fee")
    private BigDecimal originalFee;
    /**
     * 实际支付价格
     */
    @Column(name = "change_fee")
    private BigDecimal changeFee;
    @Column(name = "`buy_num`")
    private Integer buyNum;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 上传凭证图片地址
     */
    @Column(name = "`proof_url`")
    private String proofUrl;
    /**
     * 报名提交记录id
     */
    @Column(name = "`request_id`")
    private Long requestId;
    @Transient
    private String feeName;
    private static final long serialVersionUID = 1L;

    public XhySignUserFee() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * sign_user主键id
     */
    public Long getSignUserId() {
        return this.signUserId;
    }

    /**
     * sign_fee主键id
     */
    public Long getFeeId() {
        return this.feeId;
    }

    /**
     * 原价
     */
    public BigDecimal getOriginalFee() {
        return this.originalFee;
    }

    /**
     * 实际支付价格
     */
    public BigDecimal getChangeFee() {
        return this.changeFee;
    }

    public Integer getBuyNum() {
        return this.buyNum;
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

    /**
     * 上传凭证图片地址
     */
    public String getProofUrl() {
        return this.proofUrl;
    }

    /**
     * 报名提交记录id
     */
    public Long getRequestId() {
        return this.requestId;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * sign_user主键id
     */
    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    /**
     * sign_fee主键id
     */
    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    /**
     * 原价
     */
    public void setOriginalFee(final BigDecimal originalFee) {
        this.originalFee = originalFee;
    }

    /**
     * 实际支付价格
     */
    public void setChangeFee(final BigDecimal changeFee) {
        this.changeFee = changeFee;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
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

    /**
     * 上传凭证图片地址
     */
    public void setProofUrl(final String proofUrl) {
        this.proofUrl = proofUrl;
    }

    /**
     * 报名提交记录id
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUserFee)) return false;
        final XhySignUserFee other = (XhySignUserFee) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$originalFee = this.getOriginalFee();
        final Object other$originalFee = other.getOriginalFee();
        if (this$originalFee == null ? other$originalFee != null : !this$originalFee.equals(other$originalFee)) return false;
        final Object this$changeFee = this.getChangeFee();
        final Object other$changeFee = other.getChangeFee();
        if (this$changeFee == null ? other$changeFee != null : !this$changeFee.equals(other$changeFee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$proofUrl = this.getProofUrl();
        final Object other$proofUrl = other.getProofUrl();
        if (this$proofUrl == null ? other$proofUrl != null : !this$proofUrl.equals(other$proofUrl)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUserFee;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $originalFee = this.getOriginalFee();
        result = result * PRIME + ($originalFee == null ? 43 : $originalFee.hashCode());
        final Object $changeFee = this.getChangeFee();
        result = result * PRIME + ($changeFee == null ? 43 : $changeFee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $proofUrl = this.getProofUrl();
        result = result * PRIME + ($proofUrl == null ? 43 : $proofUrl.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUserFee(id=" + this.getId() + ", shId=" + this.getShId() + ", signUserId=" + this.getSignUserId() + ", feeId=" + this.getFeeId() + ", originalFee=" + this.getOriginalFee() + ", changeFee=" + this.getChangeFee() + ", buyNum=" + this.getBuyNum() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", proofUrl=" + this.getProofUrl() + ", requestId=" + this.getRequestId() + ", feeName=" + this.getFeeName() + ")";
    }
}
