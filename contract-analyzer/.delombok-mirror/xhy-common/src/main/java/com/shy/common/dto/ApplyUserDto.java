package com.shy.common.dto;

import com.shy.common.dto.export.ExportDto;
import javax.validation.constraints.NotNull;
import java.util.Date;

public class ApplyUserDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Integer page = 1;
    private Integer limit = 10;
    private Integer branchId;
    private Long nodeId;
    private Integer memberType;
    private Long practitionerType;
    private Date startTime;
    private Date endTime;
    private Integer auditStatus;
    /**
     * 申请类型，11-申请入会 12-企业入驻 13 任职申请
     */
    private Integer applyType = 11;
    private String keyword;

    public Long getPractitionerType() {
        return practitionerType == null ? 0 : practitionerType;
    }

    public ApplyUserDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getLimit() {
        return this.limit;
    }

    public Integer getBranchId() {
        return this.branchId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public Integer getMemberType() {
        return this.memberType;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 申请类型，11-申请入会 12-企业入驻 13 任职申请
     */
    public Integer getApplyType() {
        return this.applyType;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setLimit(final Integer limit) {
        this.limit = limit;
    }

    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setNodeId(final Long nodeId) {
        this.nodeId = nodeId;
    }

    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    public void setPractitionerType(final Long practitionerType) {
        this.practitionerType = practitionerType;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 申请类型，11-申请入会 12-企业入驻 13 任职申请
     */
    public void setApplyType(final Integer applyType) {
        this.applyType = applyType;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ApplyUserDto)) return false;
        final ApplyUserDto other = (ApplyUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$limit = this.getLimit();
        final Object other$limit = other.getLimit();
        if (this$limit == null ? other$limit != null : !this$limit.equals(other$limit)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$nodeId = this.getNodeId();
        final Object other$nodeId = other.getNodeId();
        if (this$nodeId == null ? other$nodeId != null : !this$nodeId.equals(other$nodeId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$practitionerType = this.getPractitionerType();
        final Object other$practitionerType = other.getPractitionerType();
        if (this$practitionerType == null ? other$practitionerType != null : !this$practitionerType.equals(other$practitionerType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$applyType = this.getApplyType();
        final Object other$applyType = other.getApplyType();
        if (this$applyType == null ? other$applyType != null : !this$applyType.equals(other$applyType)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ApplyUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $limit = this.getLimit();
        result = result * PRIME + ($limit == null ? 43 : $limit.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $nodeId = this.getNodeId();
        result = result * PRIME + ($nodeId == null ? 43 : $nodeId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $practitionerType = this.getPractitionerType();
        result = result * PRIME + ($practitionerType == null ? 43 : $practitionerType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $applyType = this.getApplyType();
        result = result * PRIME + ($applyType == null ? 43 : $applyType.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ApplyUserDto(shId=" + this.getShId() + ", page=" + this.getPage() + ", limit=" + this.getLimit() + ", branchId=" + this.getBranchId() + ", nodeId=" + this.getNodeId() + ", memberType=" + this.getMemberType() + ", practitionerType=" + this.getPractitionerType() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", auditStatus=" + this.getAuditStatus() + ", applyType=" + this.getApplyType() + ", keyword=" + this.getKeyword() + ")";
    }
}
