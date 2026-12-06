package com.shy.common.dto.export;

import java.util.Date;

public class ArticleExportDto extends ExportDto {
    private Integer shId;
    private Date startTime;
    private Date endTime;
    /**
     * 分批起始偏移。与 limit 同时有值时只导出该批正文和附件，不写文章列表
     */
    private Integer offset;
    /**
     * 分批条数
     */
    private Integer limit;

    public ArticleExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 分批起始偏移。与 limit 同时有值时只导出该批正文和附件，不写文章列表
     */
    public Integer getOffset() {
        return this.offset;
    }

    /**
     * 分批条数
     */
    public Integer getLimit() {
        return this.limit;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 分批起始偏移。与 limit 同时有值时只导出该批正文和附件，不写文章列表
     */
    public void setOffset(final Integer offset) {
        this.offset = offset;
    }

    /**
     * 分批条数
     */
    public void setLimit(final Integer limit) {
        this.limit = limit;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArticleExportDto)) return false;
        final ArticleExportDto other = (ArticleExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$offset = this.getOffset();
        final Object other$offset = other.getOffset();
        if (this$offset == null ? other$offset != null : !this$offset.equals(other$offset)) return false;
        final Object this$limit = this.getLimit();
        final Object other$limit = other.getLimit();
        if (this$limit == null ? other$limit != null : !this$limit.equals(other$limit)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArticleExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $offset = this.getOffset();
        result = result * PRIME + ($offset == null ? 43 : $offset.hashCode());
        final Object $limit = this.getLimit();
        result = result * PRIME + ($limit == null ? 43 : $limit.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArticleExportDto(shId=" + this.getShId() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", offset=" + this.getOffset() + ", limit=" + this.getLimit() + ")";
    }
}
