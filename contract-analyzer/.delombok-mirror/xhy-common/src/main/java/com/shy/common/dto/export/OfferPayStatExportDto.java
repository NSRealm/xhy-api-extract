package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;

/**
 * 任职缴费统计导出任务参数（task4160）：提交时落库到 xhy_export_task.req_params。
 *
 * @author chengzhihui
 * @date 2026/11/26
 */
public class OfferPayStatExportDto extends ExportDto {
    /**
     * 协会 id
     */
    private Integer shId;
    /**
     * 机构 id，0 = 总会；必填（分会管理员跨机构由机构校验拦）
     */
    @NotNull(message = "branchId不能为空")
    private Integer branchId;
    /**
     * 姓名/手机号/单位名称模糊匹配，可空
     */
    private String keyword;

    public OfferPayStatExportDto() {
    }

    /**
     * 协会 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 机构 id，0 = 总会；必填（分会管理员跨机构由机构校验拦）
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 姓名/手机号/单位名称模糊匹配，可空
     */
    public String getKeyword() {
        return this.keyword;
    }

    /**
     * 协会 id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 机构 id，0 = 总会；必填（分会管理员跨机构由机构校验拦）
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 姓名/手机号/单位名称模糊匹配，可空
     */
    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OfferPayStatExportDto)) return false;
        final OfferPayStatExportDto other = (OfferPayStatExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OfferPayStatExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OfferPayStatExportDto(shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", keyword=" + this.getKeyword() + ")";
    }
}
