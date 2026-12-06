package com.info.entity.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import java.util.Date;

public class ArticleExportBo {
    @ExcelProperty("所属分会")
    private String branchName;
    @ExcelProperty("文章标题")
    private String title;
    @ExcelProperty("文章来源")
    private String source;
    @ExcelProperty("文章标签")
    private String tag;
    @ExcelProperty("文章栏目")
    private String categoryName;
    @ExcelProperty("发布时间")
    private Date publishTime;

    public ArticleExportBo() {
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getTitle() {
        return this.title;
    }

    public String getSource() {
        return this.source;
    }

    public String getTag() {
        return this.tag;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public Date getPublishTime() {
        return this.publishTime;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setSource(final String source) {
        this.source = source;
    }

    public void setTag(final String tag) {
        this.tag = tag;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArticleExportBo)) return false;
        final ArticleExportBo other = (ArticleExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$source = this.getSource();
        final Object other$source = other.getSource();
        if (this$source == null ? other$source != null : !this$source.equals(other$source)) return false;
        final Object this$tag = this.getTag();
        final Object other$tag = other.getTag();
        if (this$tag == null ? other$tag != null : !this$tag.equals(other$tag)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArticleExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $source = this.getSource();
        result = result * PRIME + ($source == null ? 43 : $source.hashCode());
        final Object $tag = this.getTag();
        result = result * PRIME + ($tag == null ? 43 : $tag.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArticleExportBo(branchName=" + this.getBranchName() + ", title=" + this.getTitle() + ", source=" + this.getSource() + ", tag=" + this.getTag() + ", categoryName=" + this.getCategoryName() + ", publishTime=" + this.getPublishTime() + ")";
    }
}
