package com.info.entity.bo;

import cn.hutool.core.collection.CollUtil;
import com.info.entity.po.XhyArticleCategory;
import com.shy.common.util.SequenceUtils;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author 
 * @since 2025-04-23
 */
@Component
public class XhyArticleCategoryBo extends XhyArticleCategory {
    public List<XhyArticleCategoryBo> genArticleCategoryList(Integer shId, Integer articleId, List<Integer> categoryIds) {
        if (CollUtil.isEmpty(categoryIds)) {
            return null;
        }
        return categoryIds.stream().map(e -> genArticleCategory(shId, articleId, e)).collect(Collectors.toList());
    }

    public List<XhyArticleCategoryBo> genArticleCategoryList(Integer shId, List<Integer> articleIds, List<Integer> categoryIds) {
        if (CollUtil.isEmpty(categoryIds) || CollUtil.isEmpty(articleIds)) {
            return new ArrayList<>(0);
        }
        return articleIds.stream().flatMap(e -> categoryIds.stream().map(c -> genArticleCategory(shId, e, c))).collect(Collectors.toList());
    }

    public XhyArticleCategoryBo genArticleCategory(Integer shId, Integer articleId, Integer categoryId) {
        Date now = new Date();
        XhyArticleCategoryBo articleCategory = new XhyArticleCategoryBo();
        articleCategory.setShId(shId);
        articleCategory.setId(SequenceUtils.getLongSequence());
        articleCategory.setArticleId(articleId);
        articleCategory.setCategoryId(categoryId);
        articleCategory.setCreateTime(now);
        articleCategory.setUpdateTime(now);
        return articleCategory;
    }

    public XhyArticleCategoryBo() {
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyArticleCategoryBo)) return false;
        final XhyArticleCategoryBo other = (XhyArticleCategoryBo) o;
        if (!other.canEqual((Object) this)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyArticleCategoryBo;
    }

    @Override
    public int hashCode() {
        final int result = 1;
        return result;
    }

    @Override
    public String toString() {
        return "XhyArticleCategoryBo()";
    }
}
