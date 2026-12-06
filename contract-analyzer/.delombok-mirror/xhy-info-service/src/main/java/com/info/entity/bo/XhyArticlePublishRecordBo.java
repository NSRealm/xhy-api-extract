package com.info.entity.bo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.info.entity.po.XhyArticlePublishRecord;
import org.springframework.stereotype.Component;

/**
 * @author 
 * @since 2025-04-23
 */
@Component
public class XhyArticlePublishRecordBo extends XhyArticlePublishRecord {
    @ExcelProperty(value = "所在栏目", index = 2)
    private String category;
    @ExcelProperty(value = "文章标题", index = 1)
    private String title;
    @ExcelProperty(value = "分类标签", index = 0)
    private String tagName;

    public XhyArticlePublishRecordBo() {
    }

    public String getCategory() {
        return this.category;
    }

    public String getTitle() {
        return this.title;
    }

    public String getTagName() {
        return this.tagName;
    }

    public void setCategory(final String category) {
        this.category = category;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyArticlePublishRecordBo)) return false;
        final XhyArticlePublishRecordBo other = (XhyArticlePublishRecordBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$category = this.getCategory();
        final Object other$category = other.getCategory();
        if (this$category == null ? other$category != null : !this$category.equals(other$category)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyArticlePublishRecordBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $category = this.getCategory();
        result = result * PRIME + ($category == null ? 43 : $category.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyArticlePublishRecordBo(category=" + this.getCategory() + ", title=" + this.getTitle() + ", tagName=" + this.getTagName() + ")";
    }
}
