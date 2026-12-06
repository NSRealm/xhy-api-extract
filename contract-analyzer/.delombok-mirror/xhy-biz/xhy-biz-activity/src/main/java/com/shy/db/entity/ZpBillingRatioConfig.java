package com.shy.db.entity;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_billing_ratio_config`")
public class ZpBillingRatioConfig implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    @NotNull(message = "shId can't be null!")
    private Integer shId;

    /**
     * 报名信息表id
     */
    @Column(name = "`su_id`")
    @NotNull(message = "suId can't be null!")
    private Long suId;

    /**
     * 支付账户id,payMch表主键id
     */
    @Column(name = "`pay_account_id`")
    @NotNull(message = "payAccountId can't be null!")
    private Integer payAccountId;

    /**
     * 分账比例 分账比例 0 => 99.99
     */
    @Column(name = "`billing_ratio`")
    @NotNull(message = "billingRatio can't be null!")
    private BigDecimal billingRatio;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 1-删除，0-不删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    // 账户名称
    @Transient
    private String accountName;

    private static final long serialVersionUID = 1L;

    /**
     * @return id
     */
    public Long getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Long id) {
        this.id = id;
    }

    /**
     * 获取商会id
     *
     * @return sh_id - 商会id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * 设置商会id
     *
     * @param shId 商会id
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取报名信息表id
     *
     * @return su_id - 报名信息表id
     */
    public Long getSuId() {
        return suId;
    }

    /**
     * 设置报名信息表id
     *
     * @param suId 报名信息表id
     */
    public void setSuId(Long suId) {
        this.suId = suId;
    }

    /**
     * 获取支付账户id,payMch表主键id
     *
     * @return pay_account_id - 支付账户id,payMch表主键id
     */
    public Integer getPayAccountId() {
        return payAccountId;
    }

    /**
     * 设置支付账户id,payMch表主键id
     *
     * @param payAccountId 支付账户id,payMch表主键id
     */
    public void setPayAccountId(Integer payAccountId) {
        this.payAccountId = payAccountId;
    }

    /**
     * 获取分账比例 分账比例 0 => 99.99
     *
     * @return billing_ratio - 分账比例 分账比例 0 => 99.99
     */
    public BigDecimal getBillingRatio() {
        return billingRatio;
    }

    /**
     * 设置分账比例 分账比例 0 => 99.99
     *
     * @param billingRatio 分账比例 分账比例 0 => 99.99
     */
    public void setBillingRatio(BigDecimal billingRatio) {
        this.billingRatio = billingRatio;
    }

    /**
     * @return create_time
     */
    public Date getCreateTime() {
        return createTime;
    }

    /**
     * @param createTime
     */
    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    /**
     * @return update_time
     */
    public Date getUpdateTime() {
        return updateTime;
    }

    /**
     * @param updateTime
     */
    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 获取1-删除，0-不删除
     *
     * @return deleted - 1-删除，0-不删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置1-删除，0-不删除
     *
     * @param deleted 1-删除，0-不删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", suId=").append(suId);
        sb.append(", payAccountId=").append(payAccountId);
        sb.append(", billingRatio=").append(billingRatio);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", deleted=").append(deleted);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        ZpBillingRatioConfig other = (ZpBillingRatioConfig) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getSuId() == null ? other.getSuId() == null : this.getSuId().equals(other.getSuId()))
            && (this.getPayAccountId() == null ? other.getPayAccountId() == null : this.getPayAccountId().equals(other.getPayAccountId()))
            && (this.getBillingRatio() == null ? other.getBillingRatio() == null : this.getBillingRatio().equals(other.getBillingRatio()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getSuId() == null) ? 0 : getSuId().hashCode());
        result = prime * result + ((getPayAccountId() == null) ? 0 : getPayAccountId().hashCode());
        result = prime * result + ((getBillingRatio() == null) ? 0 : getBillingRatio().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}