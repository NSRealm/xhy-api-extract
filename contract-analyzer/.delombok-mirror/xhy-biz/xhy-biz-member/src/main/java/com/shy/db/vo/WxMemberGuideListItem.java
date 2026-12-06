package com.shy.db.vo;

import com.shy.common.vo.HomeModuleItem;

/**
 * 会员风采列表项，兼容通用 HomeModuleItem 字段，并补充小程序页面所需字段
 */
public class WxMemberGuideListItem extends HomeModuleItem {
    private String userName;
    private String companyName;
    private String companyJob;
    private String jobName;
    private String ownAvatar;
    private Integer showType;
    private Long memberId;
    private Long userId;
    private Integer contentStyle;
    private String snapshot;
    private Integer memberType;

    public WxMemberGuideListItem() {
    }

    public String getUserName() {
        return this.userName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getOwnAvatar() {
        return this.ownAvatar;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getContentStyle() {
        return this.contentStyle;
    }

    public String getSnapshot() {
        return this.snapshot;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setOwnAvatar(final String ownAvatar) {
        this.ownAvatar = ownAvatar;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setContentStyle(final Integer contentStyle) {
        this.contentStyle = contentStyle;
    }

    public void setSnapshot(final String snapshot) {
        this.snapshot = snapshot;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    @Override
    public String toString() {
        return "WxMemberGuideListItem(userName=" + this.getUserName() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ", ownAvatar=" + this.getOwnAvatar() + ", showType=" + this.getShowType() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", contentStyle=" + this.getContentStyle() + ", snapshot=" + this.getSnapshot() + ", memberType=" + this.getMemberType() + ")";
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxMemberGuideListItem)) return false;
        final WxMemberGuideListItem other = (WxMemberGuideListItem) o;
        if (!other.canEqual((Object) this)) return false;
        if (!super.equals(o)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$contentStyle = this.getContentStyle();
        final Object other$contentStyle = other.getContentStyle();
        if (this$contentStyle == null ? other$contentStyle != null : !this$contentStyle.equals(other$contentStyle)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$snapshot = this.getSnapshot();
        final Object other$snapshot = other.getSnapshot();
        if (this$snapshot == null ? other$snapshot != null : !this$snapshot.equals(other$snapshot)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxMemberGuideListItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = super.hashCode();
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $contentStyle = this.getContentStyle();
        result = result * PRIME + ($contentStyle == null ? 43 : $contentStyle.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $snapshot = this.getSnapshot();
        result = result * PRIME + ($snapshot == null ? 43 : $snapshot.hashCode());
        return result;
    }
}
