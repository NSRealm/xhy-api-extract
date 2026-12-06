package com.info.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.info.bo.ArticleCategoryInfo;
import com.info.dao.XhyArticleCategoryDao;
import com.info.entity.bo.XhyArticleCategoryBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.po.XhyArticleCategory;
import com.info.mapper.XhyArticleCategoryMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @author 
 * @since 2025-04-23
 */
@Service
public class XhyArticleCategoryDaoImpl extends XhyBaseDaoImpl<XhyArticleCategoryMapper, XhyArticleCategory, XhyArticleCategoryBo> implements XhyArticleCategoryDao {

    @Resource
    private XhyArticleCategoryMapper articleCategoryMapper;
    @Override
    public void deleteByArticleId(Integer articleId) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getArticleId, articleId).eq(XhyArticleCategory::getDeleted, 0);
        this.remove(wrapper);
    }

    @Override
    public List<ArticleCategoryInfo> getCategoryInfoByArticleId(List<Integer> articleIds) {
        return articleCategoryMapper.getCategoryInfoByArticleId(articleIds);
    }

    @Override
    public void deleteArticleCategoryByArticleIds(Integer shId, List<Integer> articleIds) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getShId, shId).in(XhyArticleCategory::getArticleId, articleIds).eq(XhyArticleCategory::getDeleted, 0);
        this.remove(wrapper);
    }

    @Override
    public List<Integer> getArticleIdsByCategoryIds(Integer shId, List<Integer> categoryIds) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getShId, shId).in(XhyArticleCategory::getCategoryId, categoryIds);
        List<XhyArticleCategoryBo> list = this.selectList(wrapper);
        return list.stream().map(XhyArticleCategoryBo::getArticleId).collect(Collectors.toList());
    }

    @Override
    public List<Integer> getArticleIdsByCategoryId(Integer shId, Integer categoryId) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getShId, shId).eq(XhyArticleCategory::getCategoryId, categoryId);
        List<XhyArticleCategoryBo> list = this.selectList(wrapper);
        return list.stream().map(XhyArticleCategoryBo::getArticleId).collect(Collectors.toList());
    }

    @Override
    public List<XhyArticleCategoryBo> getByArticleIds(Integer shId, List<Integer> articleIds) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getShId, shId).in(XhyArticleCategory::getArticleId, articleIds);
        return this.selectList(wrapper);
    }

    @Override
    public void deleteArticleCategory(Integer shId, Integer categoryId) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getShId, shId).eq(XhyArticleCategory::getCategoryId, categoryId);
        this.remove(wrapper);
    }

    @Override
    public List<Integer> getCategoryIdsByArticleId(Integer shId, Integer articleId) {
        LambdaQueryWrapper<XhyArticleCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticleCategory::getShId, shId).eq(XhyArticleCategory::getArticleId, articleId);
        List<XhyArticleCategoryBo> list = this.selectList(wrapper);
        return list.stream().map(XhyArticleCategoryBo::getCategoryId).collect(Collectors.toList());
    }
}
