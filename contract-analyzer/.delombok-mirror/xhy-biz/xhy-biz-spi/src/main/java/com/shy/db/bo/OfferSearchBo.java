package com.shy.db.bo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.DateDuration;
import com.shy.common.dto.TenantShIdBody;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 会员搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class OfferSearchBo extends BaseSearchBo implements TenantShIdBody {
    private Integer branchId;
    private Integer currentAdminBranch;
    private Integer currentAdminLevel;
    private Integer orgId;
    private Integer jobId;
    private Integer offerStatus;
    //任职来源 1 过期 2 欠费
    private Integer expired;
    //任职来源 1 个人 2 单位
    private Integer offerSource;
    private DateDuration joinTime;
    private Long adminId;
    private String exportType;
    private List<Long> selectedMemberIds;
    private List<Long> fieldIds;
    private List<Long> userIds;
    private List<Long> companyIds;
    private Boolean onlineBranchOnly;
    private String keyword;
    /**
     * 时间范围 会员创建时间
     */
    private Date startTime;
    private Date endTime;

    /**
     * 可排序字段：任职列表不支持按列排序。
     * 后端 XhyMemberOfferMapper 的排序是固定顺序（职务序号 → 任职序号 → id），不读取 sortField，
     * 因此这里返回空集合；前端也不再给任何列挂排序入口（工具栏的"职务"是筛选，不是排序）。
     */
    @Override
    @JsonIgnore
    public List<String> getSortableFields() {
        return Collections.emptyList();
    }

    public OfferSearchBo() {
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getCurrentAdminBranch() {
        return this.currentAdminBranch;
    }

    public Integer getCurrentAdminLevel() {
        return this.currentAdminLevel;
    }

    public Integer getOrgId() {
        return this.orgId;
    }

    public Integer getJobId() {
        return this.jobId;
    }

    public Integer getOfferStatus() {
        return this.offerStatus;
    }

    public Integer getExpired() {
        return this.expired;
    }

    public Integer getOfferSource() {
        return this.offerSource;
    }

    public DateDuration getJoinTime() {
        return this.joinTime;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public String getExportType() {
        return this.exportType;
    }

    public List<Long> getSelectedMemberIds() {
        return this.selectedMemberIds;
    }

    public List<Long> getFieldIds() {
        return this.fieldIds;
    }

    public List<Long> getUserIds() {
        return this.userIds;
    }

    public List<Long> getCompanyIds() {
        return this.companyIds;
    }

    public Boolean getOnlineBranchOnly() {
        return this.onlineBranchOnly;
    }

    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 时间范围 会员创建时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setCurrentAdminBranch(final Integer currentAdminBranch) {
        this.currentAdminBranch = currentAdminBranch;
    }

    public void setCurrentAdminLevel(final Integer currentAdminLevel) {
        this.currentAdminLevel = currentAdminLevel;
    }

    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    public void setJobId(final Integer jobId) {
        this.jobId = jobId;
    }

    public void setOfferStatus(final Integer offerStatus) {
        this.offerStatus = offerStatus;
    }

    public void setExpired(final Integer expired) {
        this.expired = expired;
    }

    public void setOfferSource(final Integer offerSource) {
        this.offerSource = offerSource;
    }

    public void setJoinTime(final DateDuration joinTime) {
        this.joinTime = joinTime;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setExportType(final String exportType) {
        this.exportType = exportType;
    }

    public void setSelectedMemberIds(final List<Long> selectedMemberIds) {
        this.selectedMemberIds = selectedMemberIds;
    }

    public void setFieldIds(final List<Long> fieldIds) {
        this.fieldIds = fieldIds;
    }

    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    public void setCompanyIds(final List<Long> companyIds) {
        this.companyIds = companyIds;
    }

    public void setOnlineBranchOnly(final Boolean onlineBranchOnly) {
        this.onlineBranchOnly = onlineBranchOnly;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    /**
     * 时间范围 会员创建时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferSearchBo)) return false;
        final OfferSearchBo other = (OfferSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$currentAdminBranch = this.getCurrentAdminBranch();
        final Object other$currentAdminBranch = other.getCurrentAdminBranch();
        if (this$currentAdminBranch == null ? other$currentAdminBranch != null : !this$currentAdminBranch.equals(other$currentAdminBranch)) return false;
        final Object this$currentAdminLevel = this.getCurrentAdminLevel();
        final Object other$currentAdminLevel = other.getCurrentAdminLevel();
        if (this$currentAdminLevel == null ? other$currentAdminLevel != null : !this$currentAdminLevel.equals(other$currentAdminLevel)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$jobId = this.getJobId();
        final Object other$jobId = other.getJobId();
        if (this$jobId == null ? other$jobId != null : !this$jobId.equals(other$jobId)) return false;
        final Object this$offerStatus = this.getOfferStatus();
        final Object other$offerStatus = other.getOfferStatus();
        if (this$offerStatus == null ? other$offerStatus != null : !this$offerStatus.equals(other$offerStatus)) return false;
        final Object this$expired = this.getExpired();
        final Object other$expired = other.getExpired();
        if (this$expired == null ? other$expired != null : !this$expired.equals(other$expired)) return false;
        final Object this$offerSource = this.getOfferSource();
        final Object other$offerSource = other.getOfferSource();
        if (this$offerSource == null ? other$offerSource != null : !this$offerSource.equals(other$offerSource)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$onlineBranchOnly = this.getOnlineBranchOnly();
        final Object other$onlineBranchOnly = other.getOnlineBranchOnly();
        if (this$onlineBranchOnly == null ? other$onlineBranchOnly != null : !this$onlineBranchOnly.equals(other$onlineBranchOnly)) return false;
        final Object this$joinTime = this.getJoinTime();
        final Object other$joinTime = other.getJoinTime();
        if (this$joinTime == null ? other$joinTime != null : !this$joinTime.equals(other$joinTime)) return false;
        final Object this$exportType = this.getExportType();
        final Object other$exportType = other.getExportType();
        if (this$exportType == null ? other$exportType != null : !this$exportType.equals(other$exportType)) return false;
        final Object this$selectedMemberIds = this.getSelectedMemberIds();
        final Object other$selectedMemberIds = other.getSelectedMemberIds();
        if (this$selectedMemberIds == null ? other$selectedMemberIds != null : !this$selectedMemberIds.equals(other$selectedMemberIds)) return false;
        final Object this$fieldIds = this.getFieldIds();
        final Object other$fieldIds = other.getFieldIds();
        if (this$fieldIds == null ? other$fieldIds != null : !this$fieldIds.equals(other$fieldIds)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$companyIds = this.getCompanyIds();
        final Object other$companyIds = other.getCompanyIds();
        if (this$companyIds == null ? other$companyIds != null : !this$companyIds.equals(other$companyIds)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $currentAdminBranch = this.getCurrentAdminBranch();
        result = result * PRIME + ($currentAdminBranch == null ? 43 : $currentAdminBranch.hashCode());
        final Object $currentAdminLevel = this.getCurrentAdminLevel();
        result = result * PRIME + ($currentAdminLevel == null ? 43 : $currentAdminLevel.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $jobId = this.getJobId();
        result = result * PRIME + ($jobId == null ? 43 : $jobId.hashCode());
        final Object $offerStatus = this.getOfferStatus();
        result = result * PRIME + ($offerStatus == null ? 43 : $offerStatus.hashCode());
        final Object $expired = this.getExpired();
        result = result * PRIME + ($expired == null ? 43 : $expired.hashCode());
        final Object $offerSource = this.getOfferSource();
        result = result * PRIME + ($offerSource == null ? 43 : $offerSource.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $onlineBranchOnly = this.getOnlineBranchOnly();
        result = result * PRIME + ($onlineBranchOnly == null ? 43 : $onlineBranchOnly.hashCode());
        final Object $joinTime = this.getJoinTime();
        result = result * PRIME + ($joinTime == null ? 43 : $joinTime.hashCode());
        final Object $exportType = this.getExportType();
        result = result * PRIME + ($exportType == null ? 43 : $exportType.hashCode());
        final Object $selectedMemberIds = this.getSelectedMemberIds();
        result = result * PRIME + ($selectedMemberIds == null ? 43 : $selectedMemberIds.hashCode());
        final Object $fieldIds = this.getFieldIds();
        result = result * PRIME + ($fieldIds == null ? 43 : $fieldIds.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $companyIds = this.getCompanyIds();
        result = result * PRIME + ($companyIds == null ? 43 : $companyIds.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferSearchBo(branchId=" + this.getBranchId() + ", currentAdminBranch=" + this.getCurrentAdminBranch() + ", currentAdminLevel=" + this.getCurrentAdminLevel() + ", orgId=" + this.getOrgId() + ", jobId=" + this.getJobId() + ", offerStatus=" + this.getOfferStatus() + ", expired=" + this.getExpired() + ", offerSource=" + this.getOfferSource() + ", joinTime=" + this.getJoinTime() + ", adminId=" + this.getAdminId() + ", exportType=" + this.getExportType() + ", selectedMemberIds=" + this.getSelectedMemberIds() + ", fieldIds=" + this.getFieldIds() + ", userIds=" + this.getUserIds() + ", companyIds=" + this.getCompanyIds() + ", onlineBranchOnly=" + this.getOnlineBranchOnly() + ", keyword=" + this.getKeyword() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
