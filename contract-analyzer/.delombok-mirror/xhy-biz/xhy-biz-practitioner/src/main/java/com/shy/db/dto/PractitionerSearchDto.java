package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;
import java.util.Arrays;
import java.util.List;

public class PractitionerSearchDto extends BaseSearchBo implements TenantShIdBody {
    private Long typeId;
    private Integer currentAdminBranch;
    private Integer auditStatus;
    /**
     * 登记状态
     */
    private Integer registrationStatus;
    /**
     * 年审状态
     */
    private Integer registrationAuditStatus;
    private String keyword;
    private Long companyId;
    private Integer page = 1;
    private Integer size = 10;
    /**
     * 用户id集合
     */
    private List<Long> userIds;
    /**
     * 从业登记id集合
     */
    private List<Long> registrationIds;

    /**
     * 可排序字段：与从业人员列表页实际能排的列一致，目前只有「单位名称」。
     * 排序片段用 ${dto.camelCaseSortField} 直接拼派生表 t 的别名（companyName 是驼峰别名），
     * 放行别的列只会拼出 Unknown column。
     */
    @Override
    @JsonIgnore
    public List<String> getSortableFields() {
        return Arrays.asList("companyName");
    }

    public PractitionerSearchDto() {
    }

    public Long getTypeId() {
        return this.typeId;
    }

    public Integer getCurrentAdminBranch() {
        return this.currentAdminBranch;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 登记状态
     */
    public Integer getRegistrationStatus() {
        return this.registrationStatus;
    }

    /**
     * 年审状态
     */
    public Integer getRegistrationAuditStatus() {
        return this.registrationAuditStatus;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getSize() {
        return this.size;
    }

    /**
     * 用户id集合
     */
    public List<Long> getUserIds() {
        return this.userIds;
    }

    /**
     * 从业登记id集合
     */
    public List<Long> getRegistrationIds() {
        return this.registrationIds;
    }

    public void setTypeId(final Long typeId) {
        this.typeId = typeId;
    }

    public void setCurrentAdminBranch(final Integer currentAdminBranch) {
        this.currentAdminBranch = currentAdminBranch;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 登记状态
     */
    public void setRegistrationStatus(final Integer registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    /**
     * 年审状态
     */
    public void setRegistrationAuditStatus(final Integer registrationAuditStatus) {
        this.registrationAuditStatus = registrationAuditStatus;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setSize(final Integer size) {
        this.size = size;
    }

    /**
     * 用户id集合
     */
    public void setUserIds(final List<Long> userIds) {
        this.userIds = userIds;
    }

    /**
     * 从业登记id集合
     */
    public void setRegistrationIds(final List<Long> registrationIds) {
        this.registrationIds = registrationIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerSearchDto)) return false;
        final PractitionerSearchDto other = (PractitionerSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$typeId = this.getTypeId();
        final Object other$typeId = other.getTypeId();
        if (this$typeId == null ? other$typeId != null : !this$typeId.equals(other$typeId)) return false;
        final Object this$currentAdminBranch = this.getCurrentAdminBranch();
        final Object other$currentAdminBranch = other.getCurrentAdminBranch();
        if (this$currentAdminBranch == null ? other$currentAdminBranch != null : !this$currentAdminBranch.equals(other$currentAdminBranch)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$registrationAuditStatus = this.getRegistrationAuditStatus();
        final Object other$registrationAuditStatus = other.getRegistrationAuditStatus();
        if (this$registrationAuditStatus == null ? other$registrationAuditStatus != null : !this$registrationAuditStatus.equals(other$registrationAuditStatus)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$page = this.getPage();
        final Object other$page = other.getPage();
        if (this$page == null ? other$page != null : !this$page.equals(other$page)) return false;
        final Object this$size = this.getSize();
        final Object other$size = other.getSize();
        if (this$size == null ? other$size != null : !this$size.equals(other$size)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$userIds = this.getUserIds();
        final Object other$userIds = other.getUserIds();
        if (this$userIds == null ? other$userIds != null : !this$userIds.equals(other$userIds)) return false;
        final Object this$registrationIds = this.getRegistrationIds();
        final Object other$registrationIds = other.getRegistrationIds();
        if (this$registrationIds == null ? other$registrationIds != null : !this$registrationIds.equals(other$registrationIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $typeId = this.getTypeId();
        result = result * PRIME + ($typeId == null ? 43 : $typeId.hashCode());
        final Object $currentAdminBranch = this.getCurrentAdminBranch();
        result = result * PRIME + ($currentAdminBranch == null ? 43 : $currentAdminBranch.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $registrationAuditStatus = this.getRegistrationAuditStatus();
        result = result * PRIME + ($registrationAuditStatus == null ? 43 : $registrationAuditStatus.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $page = this.getPage();
        result = result * PRIME + ($page == null ? 43 : $page.hashCode());
        final Object $size = this.getSize();
        result = result * PRIME + ($size == null ? 43 : $size.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $userIds = this.getUserIds();
        result = result * PRIME + ($userIds == null ? 43 : $userIds.hashCode());
        final Object $registrationIds = this.getRegistrationIds();
        result = result * PRIME + ($registrationIds == null ? 43 : $registrationIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerSearchDto(typeId=" + this.getTypeId() + ", currentAdminBranch=" + this.getCurrentAdminBranch() + ", auditStatus=" + this.getAuditStatus() + ", registrationStatus=" + this.getRegistrationStatus() + ", registrationAuditStatus=" + this.getRegistrationAuditStatus() + ", keyword=" + this.getKeyword() + ", companyId=" + this.getCompanyId() + ", page=" + this.getPage() + ", size=" + this.getSize() + ", userIds=" + this.getUserIds() + ", registrationIds=" + this.getRegistrationIds() + ")";
    }
}
