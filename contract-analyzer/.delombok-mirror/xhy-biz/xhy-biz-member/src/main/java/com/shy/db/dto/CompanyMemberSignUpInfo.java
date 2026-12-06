package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @author lxl
 * @Description 单位会员报名信息
 * @createTime 2024年04月16日 15:51:00
 */
public class CompanyMemberSignUpInfo {
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("报名人数")
    private Integer registerNum;
    @ExcelProperty("签到人数")
    private Integer checkNum;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Long companyId;
    @ExcelIgnore
    private Integer sortOrder;

    public CompanyMemberSignUpInfo() {
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Integer getRegisterNum() {
        return this.registerNum;
    }

    public Integer getCheckNum() {
        return this.checkNum;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setRegisterNum(final Integer registerNum) {
        this.registerNum = registerNum;
    }

    public void setCheckNum(final Integer checkNum) {
        this.checkNum = checkNum;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyMemberSignUpInfo)) return false;
        final CompanyMemberSignUpInfo other = (CompanyMemberSignUpInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$registerNum = this.getRegisterNum();
        final Object other$registerNum = other.getRegisterNum();
        if (this$registerNum == null ? other$registerNum != null : !this$registerNum.equals(other$registerNum)) return false;
        final Object this$checkNum = this.getCheckNum();
        final Object other$checkNum = other.getCheckNum();
        if (this$checkNum == null ? other$checkNum != null : !this$checkNum.equals(other$checkNum)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyMemberSignUpInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $registerNum = this.getRegisterNum();
        result = result * PRIME + ($registerNum == null ? 43 : $registerNum.hashCode());
        final Object $checkNum = this.getCheckNum();
        result = result * PRIME + ($checkNum == null ? 43 : $checkNum.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyMemberSignUpInfo(jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", registerNum=" + this.getRegisterNum() + ", checkNum=" + this.getCheckNum() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", sortOrder=" + this.getSortOrder() + ")";
    }
}
