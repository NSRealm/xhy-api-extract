package com.shy.db.dto;

import org.apache.commons.lang3.StringUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月13日 15:01:00
 */
public class ArticleCategoryInfo {
    private Integer articleId;
    private List<Integer> categoryIds;
    private List<Integer> categorySns;
    private String categoryName;
    private String categoryIdsStr;
    private String categorySnsStr;

    public List<Integer> getCategoryIds() {
        return StringUtils.isBlank(categoryIdsStr) ? new ArrayList<>(0) : Arrays.stream(categoryIdsStr.split(",")).map(Integer::parseInt).collect(Collectors.toList());
    }

    public List<Integer> getCategorySns() {
        return StringUtils.isBlank(categorySnsStr) ? new ArrayList<>(0) : Arrays.stream(categorySnsStr.split(",")).map(Integer::parseInt).collect(Collectors.toList());
    }

    public ArticleCategoryInfo() {
    }

    public Integer getArticleId() {
        return this.articleId;
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public String getCategoryIdsStr() {
        return this.categoryIdsStr;
    }

    public String getCategorySnsStr() {
        return this.categorySnsStr;
    }

    public void setArticleId(final Integer articleId) {
        this.articleId = articleId;
    }

    public void setCategoryIds(final List<Integer> categoryIds) {
        this.categoryIds = categoryIds;
    }

    public void setCategorySns(final List<Integer> categorySns) {
        this.categorySns = categorySns;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setCategoryIdsStr(final String categoryIdsStr) {
        this.categoryIdsStr = categoryIdsStr;
    }

    public void setCategorySnsStr(final String categorySnsStr) {
        this.categorySnsStr = categorySnsStr;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ArticleCategoryInfo)) return false;
        final ArticleCategoryInfo other = (ArticleCategoryInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$articleId = this.getArticleId();
        final Object other$articleId = other.getArticleId();
        if (this$articleId == null ? other$articleId != null : !this$articleId.equals(other$articleId)) return false;
        final Object this$categoryIds = this.getCategoryIds();
        final Object other$categoryIds = other.getCategoryIds();
        if (this$categoryIds == null ? other$categoryIds != null : !this$categoryIds.equals(other$categoryIds)) return false;
        final Object this$categorySns = this.getCategorySns();
        final Object other$categorySns = other.getCategorySns();
        if (this$categorySns == null ? other$categorySns != null : !this$categorySns.equals(other$categorySns)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$categoryIdsStr = this.getCategoryIdsStr();
        final Object other$categoryIdsStr = other.getCategoryIdsStr();
        if (this$categoryIdsStr == null ? other$categoryIdsStr != null : !this$categoryIdsStr.equals(other$categoryIdsStr)) return false;
        final Object this$categorySnsStr = this.getCategorySnsStr();
        final Object other$categorySnsStr = other.getCategorySnsStr();
        if (this$categorySnsStr == null ? other$categorySnsStr != null : !this$categorySnsStr.equals(other$categorySnsStr)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ArticleCategoryInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $articleId = this.getArticleId();
        result = result * PRIME + ($articleId == null ? 43 : $articleId.hashCode());
        final Object $categoryIds = this.getCategoryIds();
        result = result * PRIME + ($categoryIds == null ? 43 : $categoryIds.hashCode());
        final Object $categorySns = this.getCategorySns();
        result = result * PRIME + ($categorySns == null ? 43 : $categorySns.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $categoryIdsStr = this.getCategoryIdsStr();
        result = result * PRIME + ($categoryIdsStr == null ? 43 : $categoryIdsStr.hashCode());
        final Object $categorySnsStr = this.getCategorySnsStr();
        result = result * PRIME + ($categorySnsStr == null ? 43 : $categorySnsStr.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ArticleCategoryInfo(articleId=" + this.getArticleId() + ", categoryIds=" + this.getCategoryIds() + ", categorySns=" + this.getCategorySns() + ", categoryName=" + this.getCategoryName() + ", categoryIdsStr=" + this.getCategoryIdsStr() + ", categorySnsStr=" + this.getCategorySnsStr() + ")";
    }
}
