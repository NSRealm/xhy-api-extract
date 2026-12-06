package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

public class UserApplyExportBo {
    @ExcelIgnore
    private Long id;
    @ExcelProperty("申请时间")
    private String applyTime;
    @ExcelProperty("申请职务")
    private String applyJob;
    @ExcelProperty("申请所属")
    private String branch;
    @ExcelProperty("申请主体")
    private String applySubject;
    @ExcelProperty("提交人")
    private String opUsername;
    @ExcelProperty("手机号码")
    private String mobile;
    @ExcelProperty("支付信息")
    private String payInfo;
    @ExcelProperty("支付状态")
    private String payStatus;
    @ExcelProperty("渠道来源")
    private String shareUser;
    @ExcelProperty("审核时间")
    private String auditTime;
    @ExcelProperty("审核人")
    private String auditUser;
    @ExcelProperty("状态")
    private String processStatus;

    public UserApplyExportBo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getApplyTime() {
        return this.applyTime;
    }

    public String getApplyJob() {
        return this.applyJob;
    }

    public String getBranch() {
        return this.branch;
    }

    public String getApplySubject() {
        return this.applySubject;
    }

    public String getOpUsername() {
        return this.opUsername;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getPayInfo() {
        return this.payInfo;
    }

    public String getPayStatus() {
        return this.payStatus;
    }

    public String getShareUser() {
        return this.shareUser;
    }

    public String getAuditTime() {
        return this.auditTime;
    }

    public String getAuditUser() {
        return this.auditUser;
    }

    public String getProcessStatus() {
        return this.processStatus;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setApplyTime(final String applyTime) {
        this.applyTime = applyTime;
    }

    public void setApplyJob(final String applyJob) {
        this.applyJob = applyJob;
    }

    public void setBranch(final String branch) {
        this.branch = branch;
    }

    public void setApplySubject(final String applySubject) {
        this.applySubject = applySubject;
    }

    public void setOpUsername(final String opUsername) {
        this.opUsername = opUsername;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setPayInfo(final String payInfo) {
        this.payInfo = payInfo;
    }

    public void setPayStatus(final String payStatus) {
        this.payStatus = payStatus;
    }

    public void setShareUser(final String shareUser) {
        this.shareUser = shareUser;
    }

    public void setAuditTime(final String auditTime) {
        this.auditTime = auditTime;
    }

    public void setAuditUser(final String auditUser) {
        this.auditUser = auditUser;
    }

    public void setProcessStatus(final String processStatus) {
        this.processStatus = processStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserApplyExportBo)) return false;
        final UserApplyExportBo other = (UserApplyExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$applyTime = this.getApplyTime();
        final Object other$applyTime = other.getApplyTime();
        if (this$applyTime == null ? other$applyTime != null : !this$applyTime.equals(other$applyTime)) return false;
        final Object this$applyJob = this.getApplyJob();
        final Object other$applyJob = other.getApplyJob();
        if (this$applyJob == null ? other$applyJob != null : !this$applyJob.equals(other$applyJob)) return false;
        final Object this$branch = this.getBranch();
        final Object other$branch = other.getBranch();
        if (this$branch == null ? other$branch != null : !this$branch.equals(other$branch)) return false;
        final Object this$applySubject = this.getApplySubject();
        final Object other$applySubject = other.getApplySubject();
        if (this$applySubject == null ? other$applySubject != null : !this$applySubject.equals(other$applySubject)) return false;
        final Object this$opUsername = this.getOpUsername();
        final Object other$opUsername = other.getOpUsername();
        if (this$opUsername == null ? other$opUsername != null : !this$opUsername.equals(other$opUsername)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$payInfo = this.getPayInfo();
        final Object other$payInfo = other.getPayInfo();
        if (this$payInfo == null ? other$payInfo != null : !this$payInfo.equals(other$payInfo)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$auditUser = this.getAuditUser();
        final Object other$auditUser = other.getAuditUser();
        if (this$auditUser == null ? other$auditUser != null : !this$auditUser.equals(other$auditUser)) return false;
        final Object this$processStatus = this.getProcessStatus();
        final Object other$processStatus = other.getProcessStatus();
        if (this$processStatus == null ? other$processStatus != null : !this$processStatus.equals(other$processStatus)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserApplyExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $applyTime = this.getApplyTime();
        result = result * PRIME + ($applyTime == null ? 43 : $applyTime.hashCode());
        final Object $applyJob = this.getApplyJob();
        result = result * PRIME + ($applyJob == null ? 43 : $applyJob.hashCode());
        final Object $branch = this.getBranch();
        result = result * PRIME + ($branch == null ? 43 : $branch.hashCode());
        final Object $applySubject = this.getApplySubject();
        result = result * PRIME + ($applySubject == null ? 43 : $applySubject.hashCode());
        final Object $opUsername = this.getOpUsername();
        result = result * PRIME + ($opUsername == null ? 43 : $opUsername.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $payInfo = this.getPayInfo();
        result = result * PRIME + ($payInfo == null ? 43 : $payInfo.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $auditUser = this.getAuditUser();
        result = result * PRIME + ($auditUser == null ? 43 : $auditUser.hashCode());
        final Object $processStatus = this.getProcessStatus();
        result = result * PRIME + ($processStatus == null ? 43 : $processStatus.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserApplyExportBo(id=" + this.getId() + ", applyTime=" + this.getApplyTime() + ", applyJob=" + this.getApplyJob() + ", branch=" + this.getBranch() + ", applySubject=" + this.getApplySubject() + ", opUsername=" + this.getOpUsername() + ", mobile=" + this.getMobile() + ", payInfo=" + this.getPayInfo() + ", payStatus=" + this.getPayStatus() + ", shareUser=" + this.getShareUser() + ", auditTime=" + this.getAuditTime() + ", auditUser=" + this.getAuditUser() + ", processStatus=" + this.getProcessStatus() + ")";
    }
}
