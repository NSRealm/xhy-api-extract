package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @author lxl
 */
public class UserPointImportDto {
    @ExcelProperty("会员主体")
    private String memberName;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("手机号")
    private String mobile;
    @ExcelProperty("单位职务")
    private String companyJob;
    @ExcelProperty("积分事项")
    private String pointContent;
    @ExcelProperty("加分依据")
    private String ruleTitle;
    @ExcelProperty("时间")
    private String time;
    @ExcelProperty("积分")
    private Float point;
    @ExcelIgnore
    private Integer shId;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Long userId;
    @ExcelIgnore
    private Integer ruleId;
    @ExcelIgnore
    private Integer rowIndex;

    public UserPointImportDto() {
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getPointContent() {
        return this.pointContent;
    }

    public String getRuleTitle() {
        return this.ruleTitle;
    }

    public String getTime() {
        return this.time;
    }

    public Float getPoint() {
        return this.point;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getRuleId() {
        return this.ruleId;
    }

    public Integer getRowIndex() {
        return this.rowIndex;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setPointContent(final String pointContent) {
        this.pointContent = pointContent;
    }

    public void setRuleTitle(final String ruleTitle) {
        this.ruleTitle = ruleTitle;
    }

    public void setTime(final String time) {
        this.time = time;
    }

    public void setPoint(final Float point) {
        this.point = point;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setRuleId(final Integer ruleId) {
        this.ruleId = ruleId;
    }

    public void setRowIndex(final Integer rowIndex) {
        this.rowIndex = rowIndex;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserPointImportDto)) return false;
        final UserPointImportDto other = (UserPointImportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$point = this.getPoint();
        final Object other$point = other.getPoint();
        if (this$point == null ? other$point != null : !this$point.equals(other$point)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$ruleId = this.getRuleId();
        final Object other$ruleId = other.getRuleId();
        if (this$ruleId == null ? other$ruleId != null : !this$ruleId.equals(other$ruleId)) return false;
        final Object this$rowIndex = this.getRowIndex();
        final Object other$rowIndex = other.getRowIndex();
        if (this$rowIndex == null ? other$rowIndex != null : !this$rowIndex.equals(other$rowIndex)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$pointContent = this.getPointContent();
        final Object other$pointContent = other.getPointContent();
        if (this$pointContent == null ? other$pointContent != null : !this$pointContent.equals(other$pointContent)) return false;
        final Object this$ruleTitle = this.getRuleTitle();
        final Object other$ruleTitle = other.getRuleTitle();
        if (this$ruleTitle == null ? other$ruleTitle != null : !this$ruleTitle.equals(other$ruleTitle)) return false;
        final Object this$time = this.getTime();
        final Object other$time = other.getTime();
        if (this$time == null ? other$time != null : !this$time.equals(other$time)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserPointImportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $point = this.getPoint();
        result = result * PRIME + ($point == null ? 43 : $point.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $ruleId = this.getRuleId();
        result = result * PRIME + ($ruleId == null ? 43 : $ruleId.hashCode());
        final Object $rowIndex = this.getRowIndex();
        result = result * PRIME + ($rowIndex == null ? 43 : $rowIndex.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $pointContent = this.getPointContent();
        result = result * PRIME + ($pointContent == null ? 43 : $pointContent.hashCode());
        final Object $ruleTitle = this.getRuleTitle();
        result = result * PRIME + ($ruleTitle == null ? 43 : $ruleTitle.hashCode());
        final Object $time = this.getTime();
        result = result * PRIME + ($time == null ? 43 : $time.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserPointImportDto(memberName=" + this.getMemberName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyJob=" + this.getCompanyJob() + ", pointContent=" + this.getPointContent() + ", ruleTitle=" + this.getRuleTitle() + ", time=" + this.getTime() + ", point=" + this.getPoint() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", ruleId=" + this.getRuleId() + ", rowIndex=" + this.getRowIndex() + ")";
    }
}
