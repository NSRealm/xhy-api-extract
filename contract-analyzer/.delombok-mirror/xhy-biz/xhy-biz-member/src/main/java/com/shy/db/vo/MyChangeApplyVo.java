package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 小程序端「我的会员变更申请」列表 VO
 */
public class MyChangeApplyVo {
    @Schema(description = "变更申请id")
    private Integer id;
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "会员id")
    private Long memberId;
    @Schema(description = "变更类型 1代表人 2分支机构 3会员等级 4联络人 5单位名称")
    private Integer changeType;
    @Schema(description = "变更类型描述")
    private String changeTypeName;
    @Schema(description = "审核状态 0待审 1通过 -1驳回 -2已取消")
    private Integer auditStatus;
    @Schema(description = "审核状态描述")
    private String auditStatusName;
    @Schema(description = "审核备注")
    private String auditRemark;
    @Schema(description = "提交时间")
    private Date createTime;
    @Schema(description = "更新时间")
    private Date updateTime;
    @Schema(description = "关联流程id")
    private Long processId;
    @Schema(description = "流程状态 0审批中 1通过 -1驳回 -2已取消")
    private Integer processStatus;
    @Schema(description = "当前节点名称（仅审批中）")
    private String currentNodeName;
    @Schema(description = "当前节点类型；为 memberPay 时表示卡片上需要展示「立即缴费」按钮")
    private String currentNodeType;
    @Schema(description = "当前节点id（用于发起支付）")
    private Long currentNodeId;
    @Schema(description = "当前节点应缴金额（仅会员等级变更，按补差价动态计算）")
    private BigDecimal payAmount;
    @Schema(description = "支付状态 null 未发起、0 待支付、1 已支付")
    private Integer payStatus;
    @Schema(description = "是否可取消（审核中且未发起/已支付）")
    private Boolean cancelable;

    public MyChangeApplyVo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getChangeType() {
        return this.changeType;
    }

    public String getChangeTypeName() {
        return this.changeTypeName;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public String getAuditStatusName() {
        return this.auditStatusName;
    }

    public String getAuditRemark() {
        return this.auditRemark;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Integer getProcessStatus() {
        return this.processStatus;
    }

    public String getCurrentNodeName() {
        return this.currentNodeName;
    }

    public String getCurrentNodeType() {
        return this.currentNodeType;
    }

    public Long getCurrentNodeId() {
        return this.currentNodeId;
    }

    public BigDecimal getPayAmount() {
        return this.payAmount;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Boolean getCancelable() {
        return this.cancelable;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setChangeType(final Integer changeType) {
        this.changeType = changeType;
    }

    public void setChangeTypeName(final String changeTypeName) {
        this.changeTypeName = changeTypeName;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setAuditStatusName(final String auditStatusName) {
        this.auditStatusName = auditStatusName;
    }

    public void setAuditRemark(final String auditRemark) {
        this.auditRemark = auditRemark;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setProcessStatus(final Integer processStatus) {
        this.processStatus = processStatus;
    }

    public void setCurrentNodeName(final String currentNodeName) {
        this.currentNodeName = currentNodeName;
    }

    public void setCurrentNodeType(final String currentNodeType) {
        this.currentNodeType = currentNodeType;
    }

    public void setCurrentNodeId(final Long currentNodeId) {
        this.currentNodeId = currentNodeId;
    }

    public void setPayAmount(final BigDecimal payAmount) {
        this.payAmount = payAmount;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setCancelable(final Boolean cancelable) {
        this.cancelable = cancelable;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MyChangeApplyVo)) return false;
        final MyChangeApplyVo other = (MyChangeApplyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$changeType = this.getChangeType();
        final Object other$changeType = other.getChangeType();
        if (this$changeType == null ? other$changeType != null : !this$changeType.equals(other$changeType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        final Object this$currentNodeId = this.getCurrentNodeId();
        final Object other$currentNodeId = other.getCurrentNodeId();
        if (this$currentNodeId == null ? other$currentNodeId != null : !this$currentNodeId.equals(other$currentNodeId)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$cancelable = this.getCancelable();
        final Object other$cancelable = other.getCancelable();
        if (this$cancelable == null ? other$cancelable != null : !this$cancelable.equals(other$cancelable)) return false;
        final Object this$changeTypeName = this.getChangeTypeName();
        final Object other$changeTypeName = other.getChangeTypeName();
        if (this$changeTypeName == null ? other$changeTypeName != null : !this$changeTypeName.equals(other$changeTypeName)) return false;
        final Object this$auditStatusName = this.getAuditStatusName();
        final Object other$auditStatusName = other.getAuditStatusName();
        if (this$auditStatusName == null ? other$auditStatusName != null : !this$auditStatusName.equals(other$auditStatusName)) return false;
        final Object this$auditRemark = this.getAuditRemark();
        final Object other$auditRemark = other.getAuditRemark();
        if (this$auditRemark == null ? other$auditRemark != null : !this$auditRemark.equals(other$auditRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$currentNodeName = this.getCurrentNodeName();
        final Object other$currentNodeName = other.getCurrentNodeName();
        if (this$currentNodeName == null ? other$currentNodeName != null : !this$currentNodeName.equals(other$currentNodeName)) return false;
        final Object this$currentNodeType = this.getCurrentNodeType();
        final Object other$currentNodeType = other.getCurrentNodeType();
        if (this$currentNodeType == null ? other$currentNodeType != null : !this$currentNodeType.equals(other$currentNodeType)) return false;
        final Object this$payAmount = this.getPayAmount();
        final Object other$payAmount = other.getPayAmount();
        if (this$payAmount == null ? other$payAmount != null : !this$payAmount.equals(other$payAmount)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MyChangeApplyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $changeType = this.getChangeType();
        result = result * PRIME + ($changeType == null ? 43 : $changeType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        final Object $currentNodeId = this.getCurrentNodeId();
        result = result * PRIME + ($currentNodeId == null ? 43 : $currentNodeId.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $cancelable = this.getCancelable();
        result = result * PRIME + ($cancelable == null ? 43 : $cancelable.hashCode());
        final Object $changeTypeName = this.getChangeTypeName();
        result = result * PRIME + ($changeTypeName == null ? 43 : $changeTypeName.hashCode());
        final Object $auditStatusName = this.getAuditStatusName();
        result = result * PRIME + ($auditStatusName == null ? 43 : $auditStatusName.hashCode());
        final Object $auditRemark = this.getAuditRemark();
        result = result * PRIME + ($auditRemark == null ? 43 : $auditRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $currentNodeName = this.getCurrentNodeName();
        result = result * PRIME + ($currentNodeName == null ? 43 : $currentNodeName.hashCode());
        final Object $currentNodeType = this.getCurrentNodeType();
        result = result * PRIME + ($currentNodeType == null ? 43 : $currentNodeType.hashCode());
        final Object $payAmount = this.getPayAmount();
        result = result * PRIME + ($payAmount == null ? 43 : $payAmount.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MyChangeApplyVo(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", changeType=" + this.getChangeType() + ", changeTypeName=" + this.getChangeTypeName() + ", auditStatus=" + this.getAuditStatus() + ", auditStatusName=" + this.getAuditStatusName() + ", auditRemark=" + this.getAuditRemark() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", processId=" + this.getProcessId() + ", processStatus=" + this.getProcessStatus() + ", currentNodeName=" + this.getCurrentNodeName() + ", currentNodeType=" + this.getCurrentNodeType() + ", currentNodeId=" + this.getCurrentNodeId() + ", payAmount=" + this.getPayAmount() + ", payStatus=" + this.getPayStatus() + ", cancelable=" + this.getCancelable() + ")";
    }
}
