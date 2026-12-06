package com.shy.db.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.itfc.JobNameExternalDisplay;
import java.util.Date;
import java.util.List;

public class WxMemberGuide implements JobNameExternalDisplay {
    private Integer id;
    private String thumbImg;
    private Integer jobId;
    private String userName;
    private String companyName;
    private Integer contentStyle;
    private String companyJob;
    private String jobName;
    private Integer sortOrder;
    private String wxAvatar;
    private String ownAvatar;
    private String idPhoto;
    private Long memberId;
    @Deprecated
    private Long userId;
    private Integer categorySn;
    private String branchId;
    private String snapshot;
    private Integer memberType;
    private Integer showType;
    private Short publishStatus;
    private Date updateTime;
    /**
     * 对外展示接口契约字段，本场景不使用，避免序列化前端
     */
    @JsonIgnore
    private List<FormFieldBo> formAnswers;

    public WxMemberGuide() {
    }

    public Integer getId() {
        return this.id;
    }

    public String getThumbImg() {
        return this.thumbImg;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Integer getContentStyle() {
        return this.contentStyle;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getJobName() {
        return this.jobName;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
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

    public Long getMemberId() {
        return this.memberId;
    }

    @Deprecated
    public Long getUserId() {
        return this.userId;
    }

    public Integer getCategorySn() {
        return this.categorySn;
    }

    public String getBranchId() {
        return this.branchId;
    }

    public String getSnapshot() {
        return this.snapshot;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Integer getShowType() {
        return this.showType;
    }

    public Short getPublishStatus() {
        return this.publishStatus;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 对外展示接口契约字段，本场景不使用，避免序列化前端
     */
    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setThumbImg(final String thumbImg) {
        this.thumbImg = thumbImg;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setContentStyle(final Integer contentStyle) {
        this.contentStyle = contentStyle;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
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

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Deprecated
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    public void setBranchId(final String branchId) {
        this.branchId = branchId;
    }

    public void setSnapshot(final String snapshot) {
        this.snapshot = snapshot;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setShowType(final Integer showType) {
        this.showType = showType;
    }

    public void setPublishStatus(final Short publishStatus) {
        this.publishStatus = publishStatus;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 对外展示接口契约字段，本场景不使用，避免序列化前端
     */
    @JsonIgnore
    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxMemberGuide)) return false;
        final WxMemberGuide other = (WxMemberGuide) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$contentStyle = this.getContentStyle();
        final Object other$contentStyle = other.getContentStyle();
        if (this$contentStyle == null ? other$contentStyle != null : !this$contentStyle.equals(other$contentStyle)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$showType = this.getShowType();
        final Object other$showType = other.getShowType();
        if (this$showType == null ? other$showType != null : !this$showType.equals(other$showType)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$thumbImg = this.getThumbImg();
        final Object other$thumbImg = other.getThumbImg();
        if (this$thumbImg == null ? other$thumbImg != null : !this$thumbImg.equals(other$thumbImg)) return false;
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
        final Object this$wxAvatar = this.getWxAvatar();
        final Object other$wxAvatar = other.getWxAvatar();
        if (this$wxAvatar == null ? other$wxAvatar != null : !this$wxAvatar.equals(other$wxAvatar)) return false;
        final Object this$ownAvatar = this.getOwnAvatar();
        final Object other$ownAvatar = other.getOwnAvatar();
        if (this$ownAvatar == null ? other$ownAvatar != null : !this$ownAvatar.equals(other$ownAvatar)) return false;
        final Object this$idPhoto = this.getIdPhoto();
        final Object other$idPhoto = other.getIdPhoto();
        if (this$idPhoto == null ? other$idPhoto != null : !this$idPhoto.equals(other$idPhoto)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$snapshot = this.getSnapshot();
        final Object other$snapshot = other.getSnapshot();
        if (this$snapshot == null ? other$snapshot != null : !this$snapshot.equals(other$snapshot)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxMemberGuide;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $contentStyle = this.getContentStyle();
        result = result * PRIME + ($contentStyle == null ? 43 : $contentStyle.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $showType = this.getShowType();
        result = result * PRIME + ($showType == null ? 43 : $showType.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $thumbImg = this.getThumbImg();
        result = result * PRIME + ($thumbImg == null ? 43 : $thumbImg.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $wxAvatar = this.getWxAvatar();
        result = result * PRIME + ($wxAvatar == null ? 43 : $wxAvatar.hashCode());
        final Object $ownAvatar = this.getOwnAvatar();
        result = result * PRIME + ($ownAvatar == null ? 43 : $ownAvatar.hashCode());
        final Object $idPhoto = this.getIdPhoto();
        result = result * PRIME + ($idPhoto == null ? 43 : $idPhoto.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $snapshot = this.getSnapshot();
        result = result * PRIME + ($snapshot == null ? 43 : $snapshot.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxMemberGuide(id=" + this.getId() + ", thumbImg=" + this.getThumbImg() + ", jobId=" + this.getJobId() + ", userName=" + this.getUserName() + ", companyName=" + this.getCompanyName() + ", contentStyle=" + this.getContentStyle() + ", companyJob=" + this.getCompanyJob() + ", jobName=" + this.getJobName() + ", sortOrder=" + this.getSortOrder() + ", wxAvatar=" + this.getWxAvatar() + ", ownAvatar=" + this.getOwnAvatar() + ", idPhoto=" + this.getIdPhoto() + ", memberId=" + this.getMemberId() + ", userId=" + this.getUserId() + ", categorySn=" + this.getCategorySn() + ", branchId=" + this.getBranchId() + ", snapshot=" + this.getSnapshot() + ", memberType=" + this.getMemberType() + ", showType=" + this.getShowType() + ", publishStatus=" + this.getPublishStatus() + ", updateTime=" + this.getUpdateTime() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
