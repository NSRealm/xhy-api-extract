package com.shy.common.dto.bizForm;

import java.util.Date;

/**
 * 处理中的从业申请概要。
 * <p>
 * 端侧进页面时随从业详情一起下发，用来把"当前已有处理中申请"提前显示到按钮/提示上，
 * 不必等用户填完点提交才被后端拦下来。判据与提交时的校验一致：{@code applyStatus = 0}。
 */
public class PendingPractitionerApplyBo {
    /**
     * 申请 id（端侧可用于跳"我的申请"查看进度）
     */
    private Long applyId;
    /**
     * 从业类型 id
     */
    private Long practitionerTypeId;
    /**
     * 申请类型：1 注册、2 离职、3 变更执业机构
     */
    private Integer applyType;
    /**
     * 申请状态，处理中固定为 0
     */
    private Integer applyStatus;
    /**
     * 提交时间
     */
    private Date createTime;

    public PendingPractitionerApplyBo() {
    }

    /**
     * 申请 id（端侧可用于跳"我的申请"查看进度）
     */
    public Long getApplyId() {
        return this.applyId;
    }

    /**
     * 从业类型 id
     */
    public Long getPractitionerTypeId() {
        return this.practitionerTypeId;
    }

    /**
     * 申请类型：1 注册、2 离职、3 变更执业机构
     */
    public Integer getApplyType() {
        return this.applyType;
    }

    /**
     * 申请状态，处理中固定为 0
     */
    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    /**
     * 提交时间
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 申请 id（端侧可用于跳"我的申请"查看进度）
     */
    public void setApplyId(final Long applyId) {
        this.applyId = applyId;
    }

    /**
     * 从业类型 id
     */
    public void setPractitionerTypeId(final Long practitionerTypeId) {
        this.practitionerTypeId = practitionerTypeId;
    }

    /**
     * 申请类型：1 注册、2 离职、3 变更执业机构
     */
    public void setApplyType(final Integer applyType) {
        this.applyType = applyType;
    }

    /**
     * 申请状态，处理中固定为 0
     */
    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    /**
     * 提交时间
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PendingPractitionerApplyBo)) return false;
        final PendingPractitionerApplyBo other = (PendingPractitionerApplyBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$applyId = this.getApplyId();
        final Object other$applyId = other.getApplyId();
        if (this$applyId == null ? other$applyId != null : !this$applyId.equals(other$applyId)) return false;
        final Object this$practitionerTypeId = this.getPractitionerTypeId();
        final Object other$practitionerTypeId = other.getPractitionerTypeId();
        if (this$practitionerTypeId == null ? other$practitionerTypeId != null : !this$practitionerTypeId.equals(other$practitionerTypeId)) return false;
        final Object this$applyType = this.getApplyType();
        final Object other$applyType = other.getApplyType();
        if (this$applyType == null ? other$applyType != null : !this$applyType.equals(other$applyType)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PendingPractitionerApplyBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $applyId = this.getApplyId();
        result = result * PRIME + ($applyId == null ? 43 : $applyId.hashCode());
        final Object $practitionerTypeId = this.getPractitionerTypeId();
        result = result * PRIME + ($practitionerTypeId == null ? 43 : $practitionerTypeId.hashCode());
        final Object $applyType = this.getApplyType();
        result = result * PRIME + ($applyType == null ? 43 : $applyType.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PendingPractitionerApplyBo(applyId=" + this.getApplyId() + ", practitionerTypeId=" + this.getPractitionerTypeId() + ", applyType=" + this.getApplyType() + ", applyStatus=" + this.getApplyStatus() + ", createTime=" + this.getCreateTime() + ")";
    }
}
