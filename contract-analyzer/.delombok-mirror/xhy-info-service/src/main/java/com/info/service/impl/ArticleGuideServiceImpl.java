package com.info.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.info.dao.XhyArticleCategoryDao;
import com.info.dao.XhyArticleDao;
import com.info.dao.XhyCategoryDao;
import com.info.dao.XhyHomeSlideDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyCategoryBo;
import com.info.enums.CategoryEnum;
import com.info.service.ArticleGuideService;
import com.info.service.ArticleService;
import com.info.service.CategoryService;
import com.shy.common.enums.Constants;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ArticleGuideServiceImpl implements ArticleGuideService {

    @Resource
    private XhyArticleDao articleDao;
    @Resource
    private ArticleService articleService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private XhyCategoryDao categoryDao;
    @Resource
    private XhyArticleCategoryDao articleCategoryDao;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private XhyHomeSlideDao homeSlideDao;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int delete(Integer shId, Integer categoryId) {
        //删除对应的栏目分类
        categoryDao.deleteById(shId, categoryId);
        //删除文章栏目关联表
        articleCategoryDao.deleteArticleCategory(shId, categoryId);
        //官网导航缓存实际 key 带 siteId(PC_WEB_NAVIGATION:{shId}:{siteId})，必须按前缀批量删除
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");
        List<Integer> articleIds = articleCategoryDao.getArticleIdsByCategoryId(shId, categoryId);
        if (CollUtil.isNotEmpty(articleIds)) {
            articleDao.bathDeletedByIds(shId, articleIds);
        }

        return 1;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int online(Integer articleId, Integer shId, Integer publishStatus) {
        XhyArticleBo article = articleDao.findById(articleId);
        // 先校验文章归属，再级联更新首页模块
        AssertUtils.error(article == null || !Objects.equals(article.getShId(), shId),
                "文章不存在或无操作权限");
        articleDao.updatePublishStatus(shId, articleId, publishStatus);

        homeSlideDao.updatePublishStatusByArticleId(articleId, publishStatus);

        categoryDao.updateOnLineByArticleId(shId, articleId, CategoryEnum.CHAMBER_GUIDE.getCategorySn(), publishStatus);

        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + shId + ":");

        return 1;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public XhyArticleBo insertGuide(XhyArticleBo guide, HttpServletRequest request) {
        if (guide.getCategoryIds() == null) {
            XhyCategoryBo category = guide.chamberGuideToCategory();
            categoryService.add(category);
            guide.setCategoryIds(Collections.singletonList(category.getId()));
        } else {
            if(guide.getPublishStatus() != null || guide.getCategoryName() != null){
                guide.getCategoryIds().forEach(e -> {
                    XhyCategoryBo category = new XhyCategoryBo();
                    category.setId(e);
                    category.setOnline(guide.getPublishStatus());
                    category.setCategoryName(guide.getCategoryName());
                    categoryDao.updateById(category);
                });
            }
        }

        articleService.add(guide, request, false);
        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + guide.getShId() + ":");

        return guide;
    }

    @Override
    public Map<String, Object> getList(Integer shId, Integer branchId, Integer parentSn) {
        List<XhyArticleBo> list = getList(shId, null, branchId, parentSn);

        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("count", list.size());
        map.put("onlineCount", ((int) list.stream().filter(e -> e.getPublishStatus() == 1).count()));

        return map;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public int update(XhyArticleBo article) {
        // 只允许修改本协会文章，避免仅凭 id 越权
        XhyArticleBo existing = articleDao.findById(article.getId());
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), article.getShId()),
                "文章不存在或无操作权限");
        article.setSyncEs(false);
        article.setUpdateTime(new Date());
        articleDao.updateById(article);

        article.getCategoryIds().forEach(e -> {
            XhyCategoryBo category = new XhyCategoryBo();
            category.setId(e);
            category.setOnline(article.getPublishStatus());
            category.setCategoryName(article.getCategoryName());
            categoryDao.updateById(category);
        });

        redisUtil.batchDel(Constants.PC_WEB_NAVIGATION + article.getShId() + ":");

        return 1;
    }

    @Override
    public List<XhyArticleBo> getList(Integer shId, Integer publishStatus, Integer branchId, Integer parentSn) {
        List<XhyCategoryBo> categories = categoryDao.getCategoryList(shId, parentSn, publishStatus, branchId, 1);
        if (categories.isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> categoryIds = categories.stream().map(XhyCategoryBo::getId).collect(Collectors.toList());
        Map<Integer, XhyArticleBo> articleMap = articleDao.getListByCategoryIds(shId, categoryIds);
        return categories.stream().map(e -> {
            XhyArticleBo article = articleMap.getOrDefault(e.getId(), new XhyArticleBo());
            article.setSortOrder(e.getOrderSort());
            article.setCategoryName(e.getCategoryName());
            article.setCategorySn(e.getCategorySn());
            article.setCategoryId(e.getId());
            article.setPublishStatus(e.getOnline());
            return article;
        }).sorted(Comparator.comparingInt(XhyArticleBo::getSortOrder)).collect(Collectors.toList());
    }

}
