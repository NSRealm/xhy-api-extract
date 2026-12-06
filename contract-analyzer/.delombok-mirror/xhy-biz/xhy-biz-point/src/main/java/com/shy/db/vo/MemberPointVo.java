package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

public class MemberPointVo {
    @ExcelIgnore
    private Long userId;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private String branchId;
    @ExcelIgnore
    private String username;
    @ExcelIgnore
    private String companyName;
    @ExcelProperty("会员类型")
    private String memberTypeShow;
    @ExcelProperty("主体")
    private String memberName;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelIgnore
    private Float contribution;
    @ExcelIgnore
    private Float activeDegree;
    @ExcelIgnore
    private Float score;
    @ExcelIgnore
    private String mobile;
    @ExcelIgnore
    private String wxAvatar;
    @ExcelIgnore
    private String ownAvatar;
    @ExcelIgnore
    private String idPhoto;
    @ExcelIgnore
    private Integer sort;
    @ExcelProperty("总积分")
    private Float totalPoint;
    @ExcelIgnore
    private String logoPic;
    @ExcelIgnore
    private Integer memberType;
    @ExcelIgnore
    private String companyJob;

    public String getMemberTypeShow() {
        return memberType == null ? memberTypeShow : (memberType == 1 ? "个人会员" : "单位会员");
    }

    public Float getContribution() {
        return score;
    }

    public Float getActiveDegree() {
        return score;
    }

    public MemberPointVo() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public String getBranchId() {
        return this.branchId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Float getScore() {
        return this.score;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getWxAvatar() {
        return this.wxAvatar;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public String getIdPhoto() {
        return this.idPhoto;
    }

    public Integer getSort() {
        return this.sort;
    }

    public Float getTotalPoint() {
        return this.totalPoint;
    }

    public String getLogoPic() {
        return this.logoPic;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setBranchId(final String branchId) {
        this.branchId = branchId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setMemberTypeShow(final String memberTypeShow) {
        this.memberTypeShow = memberTypeShow;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setContribution(final Float contribution) {
        this.contribution = contribution;
    }

    public void setActiveDegree(final Float activeDegree) {
        this.activeDegree = activeDegree;
    }

    public void setScore(final Float score) {
        this.score = score;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setWxAvatar(final String wxAvatar) {
        this.wxAvatar = wxAvatar;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setIdPhoto(final String idPhoto) {
        this.idPhoto = idPhoto;
    }

    public void setSort(final Integer sort) {
        this.sort = sort;
    }

    public void setTotalPoint(final Float totalPoint) {
        this.totalPoint = totalPoint;
    }

    public void setLogoPic(final String logoPic) {
        this.logoPic = logoPic;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberPointVo)) return false;
        final MemberPointVo other = (MemberPointVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$contribution = this.getContribution();
        final Object other$contribution = other.getContribution();
        if (this$contribution == null ? other$contribution != null : !this$contribution.equals(other$contribution)) return false;
        final Object this$activeDegree = this.getActiveDegree();
        final Object other$activeDegree = other.getActiveDegree();
        if (this$activeDegree == null ? other$activeDegree != null : !this$activeDegree.equals(other$activeDegree)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$sort = this.getSort();
        final Object other$sort = other.getSort();
        if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
        final Object this$totalPoint = this.getTotalPoint();
        final Object other$totalPoint = other.getTotalPoint();
        if (this$totalPoint == null ? other$totalPoint != null : !this$totalPoint.equals(other$totalPoint)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$memberTypeShow = this.getMemberTypeShow();
        final Object other$memberTypeShow = other.getMemberTypeShow();
        if (this$memberTypeShow == null ? other$memberTypeShow != null : !this$memberTypeShow.equals(other$memberTypeShow)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$wxAvatar = this.getWxAvatar();
        final Object other$wxAvatar = other.getWxAvatar();
        if (this$wxAvatar == null ? other$wxAvatar != null : !this$wxAvatar.equals(other$wxAvatar)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$logoPic = this.getLogoPic();
        final Object other$logoPic = other.getLogoPic();
        if (this$logoPic == null ? other$logoPic != null : !this$logoPic.equals(other$logoPic)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberPointVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $contribution = this.getContribution();
        result = result * PRIME + ($contribution == null ? 43 : $contribution.hashCode());
        final Object $activeDegree = this.getActiveDegree();
        result = result * PRIME + ($activeDegree == null ? 43 : $activeDegree.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $sort = this.getSort();
        result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
        final Object $totalPoint = this.getTotalPoint();
        result = result * PRIME + ($totalPoint == null ? 43 : $totalPoint.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $memberTypeShow = this.getMemberTypeShow();
        result = result * PRIME + ($memberTypeShow == null ? 43 : $memberTypeShow.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $wxAvatar = this.getWxAvatar();
        result = result * PRIME + ($wxAvatar == null ? 43 : $wxAvatar.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $logoPic = this.getLogoPic();
        result = result * PRIME + ($logoPic == null ? 43 : $logoPic.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberPointVo(userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", branchId=" + this.getBranchId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", memberTypeShow=" + this.getMemberTypeShow() + ", memberName=" + this.getMemberName() + ", jobName=" + this.getJobName() + ", contribution=" + this.getContribution() + ", activeDegree=" + this.getActiveDegree() + ", score=" + this.getScore() + ", mobile=" + this.getMobile() + ", wxAvatar=" + this.getWxAvatar() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", sort=" + this.getSort() + ", totalPoint=" + this.getTotalPoint() + ", logoPic=" + this.getLogoPic() + ", memberType=" + this.getMemberType() + ", companyJob=" + this.getCompanyJob() + ")";
    }
}
