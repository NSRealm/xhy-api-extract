package com.info.dao;

import com.info.bo.ArticleCategoryInfo;
import com.info.entity.bo.XhyArticleCategoryBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.po.XhyArticleCategory;

import java.util.List;

/**
 * @author 
 * @since 2025-04-23
 */
public interface XhyArticleCategoryDao extends XhyBaseDao<XhyArticleCategory, XhyArticleCategoryBo> {

    void deleteByArticleId(Integer articleId);

    List<ArticleCategoryInfo> getCategoryInfoByArticleId(List<Integer> articleIds);

    void deleteArticleCategoryByArticleIds(Integer shId, List<Integer> articleIds);

    List<Integer> getArticleIdsByCategoryIds(Integer shId, List<Integer> categoryIds);

    List<Integer> getArticleIdsByCategoryId(Integer shId, Integer categoryId);

    List<XhyArticleCategoryBo> getByArticleIds(Integer shId, List<Integer> articleIds);

    void deleteArticleCategory(Integer shId, Integer categoryId);

    List<Integer> getCategoryIdsByArticleId(Integer shId, Integer articleId);
}
