package com.shy.db.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;

@Table(name = "`xhy_sign_request_fee`")
public class XhySignRequestFee implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 报名提交记录id
     */
    @Column(name = "`request_id`")
    private Long requestId;
    /**
     * 费用id
     */
    @Column(name = "`fee_id`")
    private Long feeId;
    /**
     * 购买数量
     */
    @Column(name = "`buy_num`")
    private Integer buyNum;
    /**
     * 实际支付费用
     */
    @Column(name = "`total_fee`")
    private BigDecimal totalFee;
    /**
     * 折扣来源 none/member/group
     */
    @Column(name = "`discount_source`")
    private String discountSource;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String feeName;
    private static final long serialVersionUID = 1L;

    public String feeNameWithNum(String feeName) {
        String fee = "(" + totalFee + ")";
        if (feeName == null || this.buyNum == null || this.buyNum <= 1) {
            return feeName + fee;
        }
        return feeName.concat("*").concat(getBuyNum().toString()).concat(fee);
    }

    public XhySignRequestFee() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名提交记录id
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 费用id
     */
    public Long getFeeId() {
        return this.feeId;
    }

    /**
     * 购买数量
     */
    public Integer getBuyNum() {
        return this.buyNum;
    }

    /**
     * 实际支付费用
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

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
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
     * 报名提交记录id
     */
    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    /**
     * 费用id
     */
    public void setFeeId(final Long feeId) {
        this.feeId = feeId;
    }

    /**
     * 购买数量
     */
    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    /**
     * 实际支付费用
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

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignRequestFee)) return false;
        final XhySignRequestFee other = (XhySignRequestFee) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$feeId = this.getFeeId();
        final Object other$feeId = other.getFeeId();
        if (this$feeId == null ? other$feeId != null : !this$feeId.equals(other$feeId)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$discountSource = this.getDiscountSource();
        final Object other$discountSource = other.getDiscountSource();
        if (this$discountSource == null ? other$discountSource != null : !this$discountSource.equals(other$discountSource)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignRequestFee;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $feeId = this.getFeeId();
        result = result * PRIME + ($feeId == null ? 43 : $feeId.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $discountSource = this.getDiscountSource();
        result = result * PRIME + ($discountSource == null ? 43 : $discountSource.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignRequestFee(id=" + this.getId() + ", shId=" + this.getShId() + ", requestId=" + this.getRequestId() + ", feeId=" + this.getFeeId() + ", buyNum=" + this.getBuyNum() + ", totalFee=" + this.getTotalFee() + ", discountSource=" + this.getDiscountSource() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", feeName=" + this.getFeeName() + ")";
    }
}
