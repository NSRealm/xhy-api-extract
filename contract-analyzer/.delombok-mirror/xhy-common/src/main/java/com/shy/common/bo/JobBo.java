package com.shy.common.bo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

public class JobBo implements Serializable {
    private Integer id;
    private Integer shId;
    /**
     * 编号分类
     */
    private Long tagId;
    /**
     * 职务id
     */
    private Integer jobCode;
    /**
     * 缴费模式 1按年 2按届 3 终身 4多年
     */
    private Integer feeType;
    /**
     * 多年缴费模式一次缴纳的年数
     */
    private Integer payYear;
    /**
     * 职务名称
     */
    private String jobName;
    /**
     * 会费
     */
    private BigDecimal membershipFees;
    /**
     * 缴费积分
     */
    private BigDecimal payIntegral;
    /**
     * 职务名称
     */
    private String desc;
    private Integer roleId;
    private Integer roleCode;
    /**
     * 顺序号
     */
    private Integer sortOrder;
    private Short deleted;
    private Date createTime;
    private Date updateTime;
    /**
     * 1表示能申请
     */
    private Integer canApply;
    /**
     * 1-禁用，0-没禁用
     */
    private Integer forbidden;
    private Integer branchId;
    private Boolean addressBookDisplay;
    private String jobLevelName;
    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    private Integer memberModel;

    public JobBo() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 编号分类
     */
    public Long getTagId() {
        return this.tagId;
    }

    /**
     * 职务id
     */
    public Integer getJobCode() {
        return this.jobCode;
    }

    /**
     * 缴费模式 1按年 2按届 3 终身 4多年
     */
    public Integer getFeeType() {
        return this.feeType;
    }

    /**
     * 多年缴费模式一次缴纳的年数
     */
    public Integer getPayYear() {
        return this.payYear;
    }

    /**
     * 职务名称
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 会费
     */
    public BigDecimal getMembershipFees() {
        return this.membershipFees;
    }

    /**
     * 缴费积分
     */
    public BigDecimal getPayIntegral() {
        return this.payIntegral;
    }

    /**
     * 职务名称
     */
    public String getDesc() {
        return this.desc;
    }

    public Integer getRoleId() {
        return this.roleId;
    }

    public Integer getRoleCode() {
        return this.roleCode;
    }

    /**
     * 顺序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Short getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 1表示能申请
     */
    public Integer getCanApply() {
        return this.canApply;
    }

    /**
     * 1-禁用，0-没禁用
     */
    public Integer getForbidden() {
        return this.forbidden;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Boolean getAddressBookDisplay() {
        return this.addressBookDisplay;
    }

    public String getJobLevelName() {
        return this.jobLevelName;
    }

    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    public Integer getMemberModel() {
        return this.memberModel;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 编号分类
     */
    public void setTagId(final Long tagId) {
        this.tagId = tagId;
    }

    /**
     * 职务id
     */
    public void setJobCode(final Integer jobCode) {
        this.jobCode = jobCode;
    }

    /**
     * 缴费模式 1按年 2按届 3 终身 4多年
     */
    public void setFeeType(final Integer feeType) {
        this.feeType = feeType;
    }

    /**
     * 多年缴费模式一次缴纳的年数
     */
    public void setPayYear(final Integer payYear) {
        this.payYear = payYear;
    }

    /**
     * 职务名称
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 会费
     */
    public void setMembershipFees(final BigDecimal membershipFees) {
        this.membershipFees = membershipFees;
    }

    /**
     * 缴费积分
     */
    public void setPayIntegral(final BigDecimal payIntegral) {
        this.payIntegral = payIntegral;
    }

    /**
     * 职务名称
     */
    public void setDesc(final String desc) {
        this.desc = desc;
    }

    public void setRoleId(final Integer roleId) {
        this.roleId = roleId;
    }

    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    /**
     * 顺序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setDeleted(final Short deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 1表示能申请
     */
    public void setCanApply(final Integer canApply) {
        this.canApply = canApply;
    }

    /**
     * 1-禁用，0-没禁用
     */
    public void setForbidden(final Integer forbidden) {
        this.forbidden = forbidden;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setAddressBookDisplay(final Boolean addressBookDisplay) {
        this.addressBookDisplay = addressBookDisplay;
    }

    public void setJobLevelName(final String jobLevelName) {
        this.jobLevelName = jobLevelName;
    }

    /**
     * 会员模式 1固定期限 2动态会费 3 自然年模式
     */
    public void setMemberModel(final Integer memberModel) {
        this.memberModel = memberModel;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof JobBo)) return false;
        final JobBo other = (JobBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$tagId = this.getTagId();
        final Object other$tagId = other.getTagId();
        if (this$tagId == null ? other$tagId != null : !this$tagId.equals(other$tagId)) return false;
        final Object this$jobCode = this.getJobCode();
        final Object other$jobCode = other.getJobCode();
        if (this$jobCode == null ? other$jobCode != null : !this$jobCode.equals(other$jobCode)) return false;
        final Object this$feeType = this.getFeeType();
        final Object other$feeType = other.getFeeType();
        if (this$feeType == null ? other$feeType != null : !this$feeType.equals(other$feeType)) return false;
        final Object this$payYear = this.getPayYear();
        final Object other$payYear = other.getPayYear();
        if (this$payYear == null ? other$payYear != null : !this$payYear.equals(other$payYear)) return false;
        final Object this$roleId = this.getRoleId();
        final Object other$roleId = other.getRoleId();
        if (this$roleId == null ? other$roleId != null : !this$roleId.equals(other$roleId)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$canApply = this.getCanApply();
        final Object other$canApply = other.getCanApply();
        if (this$canApply == null ? other$canApply != null : !this$canApply.equals(other$canApply)) return false;
        final Object this$forbidden = this.getForbidden();
        final Object other$forbidden = other.getForbidden();
        if (this$forbidden == null ? other$forbidden != null : !this$forbidden.equals(other$forbidden)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$addressBookDisplay = this.getAddressBookDisplay();
        final Object other$addressBookDisplay = other.getAddressBookDisplay();
        if (this$addressBookDisplay == null ? other$addressBookDisplay != null : !this$addressBookDisplay.equals(other$addressBookDisplay)) return false;
        final Object this$memberModel = this.getMemberModel();
        final Object other$memberModel = other.getMemberModel();
        if (this$memberModel == null ? other$memberModel != null : !this$memberModel.equals(other$memberModel)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$membershipFees = this.getMembershipFees();
        final Object other$membershipFees = other.getMembershipFees();
        if (this$membershipFees == null ? other$membershipFees != null : !this$membershipFees.equals(other$membershipFees)) return false;
        final Object this$payIntegral = this.getPayIntegral();
        final Object other$payIntegral = other.getPayIntegral();
        if (this$payIntegral == null ? other$payIntegral != null : !this$payIntegral.equals(other$payIntegral)) return false;
        final Object this$desc = this.getDesc();
        final Object other$desc = other.getDesc();
        if (this$desc == null ? other$desc != null : !this$desc.equals(other$desc)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$jobLevelName = this.getJobLevelName();
        final Object other$jobLevelName = other.getJobLevelName();
        if (this$jobLevelName == null ? other$jobLevelName != null : !this$jobLevelName.equals(other$jobLevelName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof JobBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $tagId = this.getTagId();
        result = result * PRIME + ($tagId == null ? 43 : $tagId.hashCode());
        final Object $jobCode = this.getJobCode();
        result = result * PRIME + ($jobCode == null ? 43 : $jobCode.hashCode());
        final Object $feeType = this.getFeeType();
        result = result * PRIME + ($feeType == null ? 43 : $feeType.hashCode());
        final Object $payYear = this.getPayYear();
        result = result * PRIME + ($payYear == null ? 43 : $payYear.hashCode());
        final Object $roleId = this.getRoleId();
        result = result * PRIME + ($roleId == null ? 43 : $roleId.hashCode());
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $canApply = this.getCanApply();
        result = result * PRIME + ($canApply == null ? 43 : $canApply.hashCode());
        final Object $forbidden = this.getForbidden();
        result = result * PRIME + ($forbidden == null ? 43 : $forbidden.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $addressBookDisplay = this.getAddressBookDisplay();
        result = result * PRIME + ($addressBookDisplay == null ? 43 : $addressBookDisplay.hashCode());
        final Object $memberModel = this.getMemberModel();
        result = result * PRIME + ($memberModel == null ? 43 : $memberModel.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $membershipFees = this.getMembershipFees();
        result = result * PRIME + ($membershipFees == null ? 43 : $membershipFees.hashCode());
        final Object $payIntegral = this.getPayIntegral();
        result = result * PRIME + ($payIntegral == null ? 43 : $payIntegral.hashCode());
        final Object $desc = this.getDesc();
        result = result * PRIME + ($desc == null ? 43 : $desc.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $jobLevelName = this.getJobLevelName();
        result = result * PRIME + ($jobLevelName == null ? 43 : $jobLevelName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "JobBo(id=" + this.getId() + ", shId=" + this.getShId() + ", tagId=" + this.getTagId() + ", jobCode=" + this.getJobCode() + ", feeType=" + this.getFeeType() + ", payYear=" + this.getPayYear() + ", jobName=" + this.getJobName() + ", membershipFees=" + this.getMembershipFees() + ", payIntegral=" + this.getPayIntegral() + ", desc=" + this.getDesc() + ", roleId=" + this.getRoleId() + ", roleCode=" + this.getRoleCode() + ", sortOrder=" + this.getSortOrder() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", canApply=" + this.getCanApply() + ", forbidden=" + this.getForbidden() + ", branchId=" + this.getBranchId() + ", addressBookDisplay=" + this.getAddressBookDisplay() + ", jobLevelName=" + this.getJobLevelName() + ", memberModel=" + this.getMemberModel() + ")";
    }
}
