package com.shy.db.dto;

import com.alibaba.excel.annotation.ExcelProperty;

/**
 * @author zhaoli
 */
public class VoteImportDto {
    @ExcelProperty("标题")
    private String title;
    /*@ExcelProperty("人数")
    private Integer voteLimit;
    @ExcelProperty("是否需要手写签字")
    private String handSign;*/
    @ExcelProperty("内容")
    private String content;

    public VoteImportDto() {
    }

    public String getTitle() {
        return this.title;
    }

    public String getContent() {
        return this.content;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof VoteImportDto)) return false;
        final VoteImportDto other = (VoteImportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof VoteImportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "VoteImportDto(title=" + this.getTitle() + ", content=" + this.getContent() + ")";
    }
}
