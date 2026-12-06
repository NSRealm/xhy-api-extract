package com.shy.common.dto;

import com.shy.common.dto.export.ExportDto;
import javax.validation.constraints.NotNull;

public class ExpertApplyDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private String keyword;
    private Integer page = 1;
    private Integer limit = 10;
    private Integer applyStatus;

    public ExpertApplyDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public Integer getPage() {
        return this.page;
    }

    public Integer getLimit() {
        return this.limit;
    }

    public Integer getApplyStatus() {
        return this.applyStatus;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setPage(final Integer page) {
        this.page = page;
    }

    public void setLimit(final Integer limit) {
        this.limit = limit;
    }

    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExpertApplyDto)) return false;
        final ExpertApplyDto other = (ExpertApplyDto) o;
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
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExpertApplyDto;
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
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExpertApplyDto(shId=" + this.getShId() + ", keyword=" + this.getKeyword() + ", page=" + this.getPage() + ", limit=" + this.getLimit() + ", applyStatus=" + this.getApplyStatus() + ")";
    }
}
