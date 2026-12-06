package com.shy.db.vo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;

public class BasePointVo {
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
    @ExcelProperty("主体")
    private String memberName;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelIgnore
    private Float score;
    @ExcelIgnore
    private Float contribution = score;
    @ExcelIgnore
    private Float activeDegree = score;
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

    public BasePointVo() {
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

    public Float getContribution() {
        return this.contribution;
    }

    public Float getActiveDegree() {
        return this.activeDegree;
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

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setScore(final Float score) {
        this.score = score;
    }

    public void setContribution(final Float contribution) {
        this.contribution = contribution;
    }

    public void setActiveDegree(final Float activeDegree) {
        this.activeDegree = activeDegree;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BasePointVo)) return false;
        final BasePointVo other = (BasePointVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$contribution = this.getContribution();
        final Object other$contribution = other.getContribution();
        if (this$contribution == null ? other$contribution != null : !this$contribution.equals(other$contribution)) return false;
        final Object this$activeDegree = this.getActiveDegree();
        final Object other$activeDegree = other.getActiveDegree();
        if (this$activeDegree == null ? other$activeDegree != null : !this$activeDegree.equals(other$activeDegree)) return false;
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
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BasePointVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $contribution = this.getContribution();
        result = result * PRIME + ($contribution == null ? 43 : $contribution.hashCode());
        final Object $activeDegree = this.getActiveDegree();
        result = result * PRIME + ($activeDegree == null ? 43 : $activeDegree.hashCode());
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
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $wxAvatar = this.getWxAvatar();
        result = result * PRIME + ($wxAvatar == null ? 43 : $wxAvatar.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $logoPic = this.getLogoPic();
        result = result * PRIME + ($logoPic == null ? 43 : $logoPic.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BasePointVo(userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", branchId=" + this.getBranchId() + ", username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", memberName=" + this.getMemberName() + ", jobName=" + this.getJobName() + ", score=" + this.getScore() + ", contribution=" + this.getContribution() + ", activeDegree=" + this.getActiveDegree() + ", wxAvatar=" + this.getWxAvatar() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", sort=" + this.getSort() + ", totalPoint=" + this.getTotalPoint() + ", logoPic=" + this.getLogoPic() + ", memberType=" + this.getMemberType() + ")";
    }
}
