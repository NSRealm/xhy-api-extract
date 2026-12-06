package com.declare.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 单位审核汇总表看板统计：全量口径，不随筛选变化
 *
 * @since 2026-11-25
 */
public class CompanySummaryStatVo {
    @Schema(description = "审核单位数（本主题下有申报记录的审核单位）")
    private Integer companyCount;
    @Schema(description = "已提交汇总表单位数")
    private Integer submittedCount;
    @Schema(description = "待提交单位数")
    private Integer unsubmittedCount;
    @Schema(description = "该节点是否配置了汇总表模版")
    private Boolean hasTemplate;

    public CompanySummaryStatVo() {
    }

    public Integer getCompanyCount() {
        return this.companyCount;
    }

    public Integer getSubmittedCount() {
        return this.submittedCount;
    }

    public Integer getUnsubmittedCount() {
        return this.unsubmittedCount;
    }

    public Boolean getHasTemplate() {
        return this.hasTemplate;
    }

    public void setCompanyCount(final Integer companyCount) {
        this.companyCount = companyCount;
    }

    public void setSubmittedCount(final Integer submittedCount) {
        this.submittedCount = submittedCount;
    }

    public void setUnsubmittedCount(final Integer unsubmittedCount) {
        this.unsubmittedCount = unsubmittedCount;
    }

    public void setHasTemplate(final Boolean hasTemplate) {
        this.hasTemplate = hasTemplate;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanySummaryStatVo)) return false;
        final CompanySummaryStatVo other = (CompanySummaryStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyCount = this.getCompanyCount();
        final Object other$companyCount = other.getCompanyCount();
        if (this$companyCount == null ? other$companyCount != null : !this$companyCount.equals(other$companyCount)) return false;
        final Object this$submittedCount = this.getSubmittedCount();
        final Object other$submittedCount = other.getSubmittedCount();
        if (this$submittedCount == null ? other$submittedCount != null : !this$submittedCount.equals(other$submittedCount)) return false;
        final Object this$unsubmittedCount = this.getUnsubmittedCount();
        final Object other$unsubmittedCount = other.getUnsubmittedCount();
        if (this$unsubmittedCount == null ? other$unsubmittedCount != null : !this$unsubmittedCount.equals(other$unsubmittedCount)) return false;
        final Object this$hasTemplate = this.getHasTemplate();
        final Object other$hasTemplate = other.getHasTemplate();
        if (this$hasTemplate == null ? other$hasTemplate != null : !this$hasTemplate.equals(other$hasTemplate)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanySummaryStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyCount = this.getCompanyCount();
        result = result * PRIME + ($companyCount == null ? 43 : $companyCount.hashCode());
        final Object $submittedCount = this.getSubmittedCount();
        result = result * PRIME + ($submittedCount == null ? 43 : $submittedCount.hashCode());
        final Object $unsubmittedCount = this.getUnsubmittedCount();
        result = result * PRIME + ($unsubmittedCount == null ? 43 : $unsubmittedCount.hashCode());
        final Object $hasTemplate = this.getHasTemplate();
        result = result * PRIME + ($hasTemplate == null ? 43 : $hasTemplate.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanySummaryStatVo(companyCount=" + this.getCompanyCount() + ", submittedCount=" + this.getSubmittedCount() + ", unsubmittedCount=" + this.getUnsubmittedCount() + ", hasTemplate=" + this.getHasTemplate() + ")";
    }
}
