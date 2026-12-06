package com.declare.entity.dto;

import com.declare.enums.MmsDeclareRecordCategoryEnum;
import java.util.Date;

/**
 * MMS 申报记录筛选参数，身份范围由服务端根据登录用户展开。
 */
public class MmsDeclareRecordSearchDto {
    private Long declarationId;
    /**
     * 旧查询参数 declareId，declarationId 为空时回落使用。
     */
    private Long declareId;
    private String keyword;
    private MmsDeclareRecordCategoryEnum recordCategory = MmsDeclareRecordCategoryEnum.ALL;
    private Long projectTypeId;
    /**
     * 年份筛选由服务层转换为左闭右开的申报时间范围。
     */
    private Integer year;
    private Date startTime;
    private Date endTime;

    public MmsDeclareRecordSearchDto() {
    }

    public Long getDeclarationId() {
        return this.declarationId;
    }

    /**
     * 旧查询参数 declareId，declarationId 为空时回落使用。
     */
    public Long getDeclareId() {
        return this.declareId;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public MmsDeclareRecordCategoryEnum getRecordCategory() {
        return this.recordCategory;
    }

    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    /**
     * 年份筛选由服务层转换为左闭右开的申报时间范围。
     */
    public Integer getYear() {
        return this.year;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    /**
     * 旧查询参数 declareId，declarationId 为空时回落使用。
     */
    public void setDeclareId(final Long declareId) {
        this.declareId = declareId;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setRecordCategory(final MmsDeclareRecordCategoryEnum recordCategory) {
        this.recordCategory = recordCategory;
    }

    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    /**
     * 年份筛选由服务层转换为左闭右开的申报时间范围。
     */
    public void setYear(final Integer year) {
        this.year = year;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MmsDeclareRecordSearchDto)) return false;
        final MmsDeclareRecordSearchDto other = (MmsDeclareRecordSearchDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$declareId = this.getDeclareId();
        final Object other$declareId = other.getDeclareId();
        if (this$declareId == null ? other$declareId != null : !this$declareId.equals(other$declareId)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$year = this.getYear();
        final Object other$year = other.getYear();
        if (this$year == null ? other$year != null : !this$year.equals(other$year)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$recordCategory = this.getRecordCategory();
        final Object other$recordCategory = other.getRecordCategory();
        if (this$recordCategory == null ? other$recordCategory != null : !this$recordCategory.equals(other$recordCategory)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MmsDeclareRecordSearchDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $declareId = this.getDeclareId();
        result = result * PRIME + ($declareId == null ? 43 : $declareId.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $year = this.getYear();
        result = result * PRIME + ($year == null ? 43 : $year.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $recordCategory = this.getRecordCategory();
        result = result * PRIME + ($recordCategory == null ? 43 : $recordCategory.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MmsDeclareRecordSearchDto(declarationId=" + this.getDeclarationId() + ", declareId=" + this.getDeclareId() + ", keyword=" + this.getKeyword() + ", recordCategory=" + this.getRecordCategory() + ", projectTypeId=" + this.getProjectTypeId() + ", year=" + this.getYear() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
