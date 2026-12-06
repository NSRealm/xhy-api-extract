package com.shy.common.vo;

/**
 * @author lxl
 * @Description
 * @createTime 2025年07月28日 09:49:00
 */
public class ProjectDeclarationDashboard {
    private Integer declareNum;
    private Integer expertReviewNum;
    private Integer companyAuditNum;

    public ProjectDeclarationDashboard() {
    }

    public Integer getDeclareNum() {
        return this.declareNum;
    }

    public Integer getExpertReviewNum() {
        return this.expertReviewNum;
    }

    public Integer getCompanyAuditNum() {
        return this.companyAuditNum;
    }

    public void setDeclareNum(final Integer declareNum) {
        this.declareNum = declareNum;
    }

    public void setExpertReviewNum(final Integer expertReviewNum) {
        this.expertReviewNum = expertReviewNum;
    }

    public void setCompanyAuditNum(final Integer companyAuditNum) {
        this.companyAuditNum = companyAuditNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProjectDeclarationDashboard)) return false;
        final ProjectDeclarationDashboard other = (ProjectDeclarationDashboard) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$declareNum = this.getDeclareNum();
        final Object other$declareNum = other.getDeclareNum();
        if (this$declareNum == null ? other$declareNum != null : !this$declareNum.equals(other$declareNum)) return false;
        final Object this$expertReviewNum = this.getExpertReviewNum();
        final Object other$expertReviewNum = other.getExpertReviewNum();
        if (this$expertReviewNum == null ? other$expertReviewNum != null : !this$expertReviewNum.equals(other$expertReviewNum)) return false;
        final Object this$companyAuditNum = this.getCompanyAuditNum();
        final Object other$companyAuditNum = other.getCompanyAuditNum();
        if (this$companyAuditNum == null ? other$companyAuditNum != null : !this$companyAuditNum.equals(other$companyAuditNum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProjectDeclarationDashboard;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $declareNum = this.getDeclareNum();
        result = result * PRIME + ($declareNum == null ? 43 : $declareNum.hashCode());
        final Object $expertReviewNum = this.getExpertReviewNum();
        result = result * PRIME + ($expertReviewNum == null ? 43 : $expertReviewNum.hashCode());
        final Object $companyAuditNum = this.getCompanyAuditNum();
        result = result * PRIME + ($companyAuditNum == null ? 43 : $companyAuditNum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProjectDeclarationDashboard(declareNum=" + this.getDeclareNum() + ", expertReviewNum=" + this.getExpertReviewNum() + ", companyAuditNum=" + this.getCompanyAuditNum() + ")";
    }
}
