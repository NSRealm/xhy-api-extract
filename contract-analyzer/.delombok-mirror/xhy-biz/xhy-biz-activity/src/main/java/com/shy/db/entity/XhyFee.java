package com.shy.db.entity;

import com.shy.common.util.Valid;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Table(name = "`xhy_fee`")
public class XhyFee implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class)
    private Integer id;

    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * 费用类型 fee_type表id
     */
    @Column(name = "`fee_type`")
    @NotNull(groups = Valid.Create.class)
    private Integer feeType;

    /**
     * 费用名称
     */
    @Column(name = "`fee_name`")
    @NotBlank(groups = Valid.Create.class)
    private String feeName;

    /**
     * 费用描述
     */
    @Column(name = "`fee_desc`")
    private String feeDesc;

    /**
     * 会员费用
     */
    @Column(name = "`member_fee`")
    @NotNull(groups = Valid.Create.class)
    private BigDecimal memberFee;

    /**
     * 非会员费用
     */
    @Column(name = "`no_member_fee`")
    @NotNull(groups = Valid.Create.class)
    private BigDecimal noMemberFee;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    @Column(name = "`deleted`")
    private Boolean deleted;

    private static final long serialVersionUID = 1L;

    /**
     * @return id
     */
    public Integer getId() {
        return id;
    }

    /**
     * @param id
     */
    public void setId(Integer id) {
        this.id = id;
    }

    /**
     * @return sh_id
     */
    public Integer getShId() {
        return shId;
    }

    /**
     * @param shId
     */
    public void setShId(Integer shId) {
        this.shId = shId;
    }

    /**
     * 获取费用类型 fee_type表id
     *
     * @return fee_type - 费用类型 fee_type表id
     */
    public Integer getFeeType() {
        return feeType;
    }

    /**
     * 设置费用类型 fee_type表id
     *
     * @param feeType 费用类型 fee_type表id
     */
    public void setFeeType(Integer feeType) {
        this.feeType = feeType;
    }

    /**
     * 获取费用名称
     *
     * @return fee_name - 费用名称
     */
    public String getFeeName() {
        return feeName;
    }

    /**
     * 设置费用名称
     *
     * @param feeName 费用名称
     */
    public void setFeeName(String feeName) {
        this.feeName = feeName;
    }

    /**
     * 获取费用描述
     *
     * @return fee_desc - 费用描述
     */
    public String getFeeDesc() {
        return feeDesc;
    }

    /**
     * 设置费用描述
     *
     * @param feeDesc 费用描述
     */
    public void setFeeDesc(String feeDesc) {
        this.feeDesc = feeDesc;
    }

    /**
     * 获取会员费用
     *
     * @return member_fee - 会员费用
     */
    public BigDecimal getMemberFee() {
        return memberFee;
    }

    /**
     * 设置会员费用
     *
     * @param memberFee 会员费用
     */
    public void setMemberFee(BigDecimal memberFee) {
        this.memberFee = memberFee;
    }

    /**
     * 获取非会员费用
     *
     * @return no_member_fee - 非会员费用
     */
    public BigDecimal getNoMemberFee() {
        return noMemberFee;
    }

    /**
     * 设置非会员费用
     *
     * @param noMemberFee 非会员费用
     */
    public void setNoMemberFee(BigDecimal noMemberFee) {
        this.noMemberFee = noMemberFee;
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
     * @return deleted
     */
    public Boolean getDeleted() {
        return deleted;
    }

    /**
     * @param deleted
     */
    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", feeType=").append(feeType);
        sb.append(", feeName=").append(feeName);
        sb.append(", feeDesc=").append(feeDesc);
        sb.append(", memberFee=").append(memberFee);
        sb.append(", noMemberFee=").append(noMemberFee);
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
        XhyFee other = (XhyFee) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
            && (this.getFeeType() == null ? other.getFeeType() == null : this.getFeeType().equals(other.getFeeType()))
            && (this.getFeeName() == null ? other.getFeeName() == null : this.getFeeName().equals(other.getFeeName()))
            && (this.getFeeDesc() == null ? other.getFeeDesc() == null : this.getFeeDesc().equals(other.getFeeDesc()))
            && (this.getMemberFee() == null ? other.getMemberFee() == null : this.getMemberFee().equals(other.getMemberFee()))
            && (this.getNoMemberFee() == null ? other.getNoMemberFee() == null : this.getNoMemberFee().equals(other.getNoMemberFee()))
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
        result = prime * result + ((getFeeType() == null) ? 0 : getFeeType().hashCode());
        result = prime * result + ((getFeeName() == null) ? 0 : getFeeName().hashCode());
        result = prime * result + ((getFeeDesc() == null) ? 0 : getFeeDesc().hashCode());
        result = prime * result + ((getMemberFee() == null) ? 0 : getMemberFee().hashCode());
        result = prime * result + ((getNoMemberFee() == null) ? 0 : getNoMemberFee().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        return result;
    }
}
