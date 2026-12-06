package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`zp_activity_donate`")
public class TkActivityDonate implements Serializable, TenantShIdBody {
    /**
     * 主键
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /**
     * 商会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;

    /**
     * userId
     */
    @Column(name = "`user_id`")
    private Long userId;

    /**
     * memberId
     */
    @Column(name = "`member_id`")
    private Long memberId;

    /**
     * 活动id
     */
    @Column(name = "`activity_id`")
    @NotNull
    private Integer activityId;

    /**
     * 总价值
     */
    @Column(name = "`total_value`")
    @NotNull
    private BigDecimal totalValue;

    /**
     * money的获取方式: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展，0-没有money
     */
    @Column(name = "`pay_type`")
    private Integer payType;

    /**
     * 是否软删除1表示删除
     */
    @Column(name = "`deleted`")
    private Integer deleted;

    @Column(name = "`create_time`")
    private Date createTime;

    @Column(name = "`update_time`")
    private Date updateTime;

    /**
     * 订单号
     */
    @Column(name = "`out_trade_no`")
    private String outTradeNo;

    /**
     * 1-小程序端的物资捐赠已确认，0-没有确认，2-拒绝已作废
     */
    @Column(name = "`confirm_status`")
    private Integer confirmStatus;

    @Column(name = "`note`")
    private String note;

    /**
     * 姓名
     */
    @Transient
    private String username;

    /**
     * 公司名称
     */
    @Transient
    private String companyName;
    /**
     * 公司职务
     */
    @Transient
    private String companyJob;

    /**
     * 商会职务
     */
    @Transient
    private String jobName;

    /**
     * 手机号
     */
    @Transient
    private String mobile;

    @Transient
    private Integer isGuest;

    @Transient
    private String ownAvatar;

    private static final long serialVersionUID = 1L;

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getOwnAvatar() {
        return ownAvatar;
    }

    public void setOwnAvatar(String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public String getCompanyJob() {
        return companyJob;
    }

    public void setCompanyJob(String companyJob) {
        this.companyJob = companyJob;
    }

    /**
     * 获取主键
     *
     * @return id - 主键
     */
    public Integer getId() {
        return id;
    }

    /**
     * 设置主键
     *
     * @param id 主键
     */
    public void setId(Integer id) {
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
     * 获取userId
     *
     * @return user_id - userId
     */
    public Long getUserId() {
        return userId;
    }

    /**
     * 设置userId
     *
     * @param userId userId
     */
    public void setUserId(Long userId) {
        this.userId = userId;
    }

    /**
     * 获取活动id
     *
     * @return activity_id - 活动id
     */
    public Integer getActivityId() {
        return activityId;
    }

    /**
     * 设置活动id
     *
     * @param activityId 活动id
     */
    public void setActivityId(Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 获取总价值
     *
     * @return total_value - 总价值
     */
    public BigDecimal getTotalValue() {
        return totalValue;
    }

    /**
     * 设置总价值
     *
     * @param totalValue 总价值
     */
    public void setTotalValue(BigDecimal totalValue) {
        this.totalValue = totalValue;
    }

    /**
     * 获取money的获取方式: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展，0-没有money
     *
     * @return pay_type - money的获取方式: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展，0-没有money
     */
    public Integer getPayType() {
        return payType;
    }

    /**
     * 设置money的获取方式: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展，0-没有money
     *
     * @param payType money的获取方式: 1-微信支付，2-支付宝支付，3-人工转账，4-后续拓展，0-没有money
     */
    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    /**
     * 获取是否软删除1表示删除
     *
     * @return deleted - 是否软删除1表示删除
     */
    public Integer getDeleted() {
        return deleted;
    }

    /**
     * 设置是否软删除1表示删除
     *
     * @param deleted 是否软删除1表示删除
     */
    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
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
     * 获取订单号
     *
     * @return out_trade_no - 订单号
     */
    public String getOutTradeNo() {
        return outTradeNo;
    }

    /**
     * 设置订单号
     *
     * @param outTradeNo 订单号
     */
    public void setOutTradeNo(String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    /**
     * 获取1-小程序端的物资捐赠已确认，0-没有确认，2-拒绝已作废
     *
     * @return confirm_status - 1-小程序端的物资捐赠已确认，0-没有确认，2-拒绝已作废
     */
    public Integer getConfirmStatus() {
        return confirmStatus;
    }

    /**
     * 设置1-小程序端的物资捐赠已确认，0-没有确认，2-拒绝已作废
     *
     * @param confirmStatus 1-小程序端的物资捐赠已确认，0-没有确认，2-拒绝已作废
     */
    public void setConfirmStatus(Integer confirmStatus) {
        this.confirmStatus = confirmStatus;
    }

    /**
     * 获取姓名
     *
     * @return username - 姓名
     */
    public String getUsername() {
        return username;
    }

    /**
     * 设置姓名
     *
     * @param username 姓名
     */
    public void setUsername(String username) {
        this.username = username;
    }

    /**
     * 获取公司名称
     *
     * @return company_name - 公司名称
     */
    public String getCompanyName() {
        return companyName;
    }

    /**
     * 设置公司名称
     *
     * @param companyName 公司名称
     */
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    /**
     * 获取商会职务
     *
     * @return job_name - 商会职务
     */
    public String getJobName() {
        return jobName;
    }

    /**
     * 设置商会职务
     *
     * @param jobName 商会职务
     */
    public void setJobName(String jobName) {
        this.jobName = jobName;
    }

    /**
     * 获取手机号
     *
     * @return mobile - 手机号
     */
    public String getMobile() {
        return mobile;
    }

    /**
     * 设置手机号
     *
     * @param mobile 手机号
     */
    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", shId=").append(shId);
        sb.append(", userId=").append(userId);
        sb.append(", activityId=").append(activityId);
        sb.append(", totalValue=").append(totalValue);
        sb.append(", payType=").append(payType);
        sb.append(", deleted=").append(deleted);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", outTradeNo=").append(outTradeNo);
        sb.append(", confirmStatus=").append(confirmStatus);
        sb.append(", username=").append(username);
        sb.append(", companyName=").append(companyName);
        sb.append(", jobName=").append(jobName);
        sb.append(", mobile=").append(mobile);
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
        TkActivityDonate other = (TkActivityDonate) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
                && (this.getShId() == null ? other.getShId() == null : this.getShId().equals(other.getShId()))
                && (this.getUserId() == null ? other.getUserId() == null : this.getUserId().equals(other.getUserId()))
                && (this.getActivityId() == null ? other.getActivityId() == null : this.getActivityId().equals(other.getActivityId()))
                && (this.getTotalValue() == null ? other.getTotalValue() == null : this.getTotalValue().equals(other.getTotalValue()))
                && (this.getPayType() == null ? other.getPayType() == null : this.getPayType().equals(other.getPayType()))
                && (this.getDeleted() == null ? other.getDeleted() == null : this.getDeleted().equals(other.getDeleted()))
                && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
                && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
                && (this.getOutTradeNo() == null ? other.getOutTradeNo() == null : this.getOutTradeNo().equals(other.getOutTradeNo()))
                && (this.getConfirmStatus() == null ? other.getConfirmStatus() == null : this.getConfirmStatus().equals(other.getConfirmStatus()))
                && (this.getUsername() == null ? other.getUsername() == null : this.getUsername().equals(other.getUsername()))
                && (this.getCompanyName() == null ? other.getCompanyName() == null : this.getCompanyName().equals(other.getCompanyName()))
                && (this.getJobName() == null ? other.getJobName() == null : this.getJobName().equals(other.getJobName()))
                && (this.getMobile() == null ? other.getMobile() == null : this.getMobile().equals(other.getMobile()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getShId() == null) ? 0 : getShId().hashCode());
        result = prime * result + ((getUserId() == null) ? 0 : getUserId().hashCode());
        result = prime * result + ((getActivityId() == null) ? 0 : getActivityId().hashCode());
        result = prime * result + ((getTotalValue() == null) ? 0 : getTotalValue().hashCode());
        result = prime * result + ((getPayType() == null) ? 0 : getPayType().hashCode());
        result = prime * result + ((getDeleted() == null) ? 0 : getDeleted().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getOutTradeNo() == null) ? 0 : getOutTradeNo().hashCode());
        result = prime * result + ((getConfirmStatus() == null) ? 0 : getConfirmStatus().hashCode());
        result = prime * result + ((getUsername() == null) ? 0 : getUsername().hashCode());
        result = prime * result + ((getCompanyName() == null) ? 0 : getCompanyName().hashCode());
        result = prime * result + ((getJobName() == null) ? 0 : getJobName().hashCode());
        result = prime * result + ((getMobile() == null) ? 0 : getMobile().hashCode());
        return result;
    }

    public Integer getIsGuest() {
        return isGuest;
    }

    public void setIsGuest(Integer isGuest) {
        this.isGuest = isGuest;
    }


}