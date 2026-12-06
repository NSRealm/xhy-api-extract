package com.info.dao.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.info.dao.XhyArticleDao;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.common.XhyBaseDaoImpl;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyArticle;
import com.info.entity.vo.CategoryArticleVo;
import com.info.mapper.XhyArticleMapper;
import com.shy.common.dto.ArticleSearchDto;
import com.shy.common.enums.Constants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;


/**
 * @author
 * @since 2025-04-23
 */
@Service
public class XhyArticleDaoImpl extends XhyBaseDaoImpl<XhyArticleMapper, XhyArticle, XhyArticleBo> implements XhyArticleDao {

    @Resource
    private XhyArticleMapper articleMapper;

    @Override
    public int deleteWithEs(Integer articleId, Integer shId) {
        articleMapper.deleteWithEs(articleId, shId);
        return 1;
    }

    @Override
    public void updatePublishStatus(Integer shId, Integer articleId, Integer publishStatus) {
        XhyArticleBo article = findById(articleId);
        // 跨协会文章不允许更新，避免仅凭 id 越权
        if (article == null || !Objects.equals(article.getShId(), shId)) {
            return;
        }
        article.setPublishStatus(publishStatus);
        if (article.getPublishTime() == null && publishStatus == 1) {
            article.setPublishTime(new Date());
        }
        updateById(article);
    }

    @Override
    public Map<Integer, XhyArticleBo> getListByCategoryIds(Integer shId, List<Integer> categoryIds) {
        if(CollUtil.isEmpty(categoryIds)){
            return Collections.emptyMap();
        }
        List<XhyArticleBo> articleBos = articleMapper.getListByCategoryIds(shId, categoryIds);
        return articleBos.stream().collect(Collectors.toMap(XhyArticleBo::getCategoryId, e -> e, (a, b) -> a));
    }

    @Override
    public XhyPage<XhyArticleBo> getNoCategoryArticle(Integer shId, List<Integer> articleIds, Integer branchId, String keyword, Integer page, Integer size) {
        return articleMapper.getNoCategoryArticle(new XhyPage<>(page, size), shId, articleIds, branchId, keyword);
    }

    @Override
    public XhyPage<XhyArticleBo> getByTitleForAdmin(ArticleSearchDto articleSearchDto) {
        return articleMapper.getByTitleForAdmin(new XhyPage<>(articleSearchDto.getPage(), articleSearchDto.getSize()), articleSearchDto);
    }

    @Override
    public Long getOnlineCount(Integer shId, Integer categorySn, Integer branchId) {
        if (categorySn == null) {
            LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(XhyArticle::getShId, shId).eq(XhyArticle::getPublishStatus, 1).eq(XhyArticle::getBranchId, branchId);
            return this.count(wrapper);
        }
        return articleMapper.getOnlineCountByCategorySn(shId, categorySn, branchId);
    }

    @Override
    public void bathDeletedByIds(Integer shId, List<Integer> ids) {
        XhyArticle article = new XhyArticle();
        article.setSyncEs(false);
        article.setDeleted(true);

        // 租户条件下推到 SQL，避免仅凭文章 id 删除其他协会数据
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId).in(XhyArticle::getId, ids);
        update(article, wrapper);
    }

    @Override
    public void clearQuestionnaire(Integer id) {
        articleMapper.clearQuestionnaire(id);
    }

    @Override
    public void cleanRemoteUrl(Integer id) {
        articleMapper.cleanRemoteUrl(id);
    }

    @Override
    public List<XhyArticleBo> getArticleByCategoryId(Integer shId, Integer categoryId, int limit) {
        return articleMapper.getArticleByCategoryId(shId, categoryId, limit);
    }

    @Override
    public void updatePublishTerm(Integer shId, Integer visible, Integer id) {
        articleMapper.updatePublishTerm(shId, visible, id);
    }

    @Override
    public int updateArticleOuterLink(Integer shId, Integer id, Integer resourceType, String remoteUrl) {
        return articleMapper.updateArticleOuterLink(shId, id, resourceType, remoteUrl);
    }

    @Override
    public int updateArticleOuterLinkToNull(Integer shId, Integer id) {
        return articleMapper.updateArticleOuterLinkToNull(shId, id);
    }

    @Override
    public List<Integer> getNoAccessNews(List<Integer> newsIds) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyArticle::getId, newsIds).eq(XhyArticle::getPublicStatus, 0);
        wrapper.select(XhyArticle::getId);
        return this.selectList(wrapper).stream().map(XhyArticle::getId).collect(Collectors.toList());
    }

    @Override
    public List<XhyArticleBo> getArticleByTitles(Integer shId, List<String> titles) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId).in(XhyArticle::getTitle, titles);
        return this.selectList(wrapper);
    }

    @Override
    public List<XhyArticleBo> searchTitle(Integer shId, String keyword, Integer requestType, Integer parentSn) {
        return articleMapper.searchTitle(shId, keyword, requestType, parentSn);
    }

    @Override
    public List<XhyArticleBo> getHomeNews(Integer shId, List<Integer> articleIds, Integer limit) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyArticle::getId, articleIds).eq(XhyArticle::getPublishStatus, 1)
                .in(XhyArticle::getPublicStatus, Arrays.asList(1, 2)).eq(XhyArticle::getShId, shId)
                .le(XhyArticle::getPublishTime, new Date()).eq(XhyArticle::getAuditStatus, 1)
                .eq(XhyArticle::getDeleted, 0)
                .ne(XhyArticle::getTitle, "").in(XhyArticle::getVisible, Constants.MNP_VISIBLE_LIST);
        wrapper.orderByDesc(XhyArticle::getIsTop).orderByDesc(XhyArticle::getPublishTime)
                .orderByDesc(XhyArticle::getId).last("limit " + limit);
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyArticleBo> getByTitle(Integer shId, String title, Integer publishStatus,
                                            List<Integer> leaveList, Integer branchId, boolean showEmptyTitle,
                                            List<Integer> mnpVisibleList, boolean isAdmin,
                                            Integer tagId, Integer page, Integer size) {
        if (StringUtils.isNotBlank(title)) {
            title = "%" + title + "%";
        }
        return articleMapper.getByTitle(new XhyPage<>(page, size), shId, title,
                publishStatus, leaveList, branchId, showEmptyTitle, mnpVisibleList, isAdmin, tagId);
    }

    @Override
    public XhyPage<XhyArticleBo> getOtherChamberRecentNews(Integer shId, String title, Integer otherShId, DateTime startTime, Integer page, Integer size) {
        return articleMapper.getOtherChamberRecentNews(new XhyPage<>(page, size), shId, title, otherShId, startTime);
    }

    @Override
    public int clearArticlesImg(Integer shId, List<Integer> articleIdList) {
        return articleMapper.clearArticlesImg(shId, articleIdList);
    }

    @Override
    public List<XhyArticleBo> getByIdsWithOrderBy(Integer shId, List<Integer> articleIds) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyArticle::getId, articleIds).eq(XhyArticle::getShId, shId);
        wrapper.orderByDesc(XhyArticle::getIsTop).orderByDesc(XhyArticle::getPublishTime)
                .orderByDesc(XhyArticle::getId);
        return this.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyArticleBo> getPage(Integer shId, String title, Integer publishStatus, Integer branchId, Integer page, Integer size) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId);
        // 过滤已逻辑删除的文章，避免搜索结果出现已删除数据
        wrapper.eq(XhyArticle::getDeleted, false);
        if (branchId != null) {
            wrapper.eq(XhyArticle::getBranchId, branchId);
        }
        if (publishStatus != null) {
            wrapper.eq(XhyArticle::getPublishStatus, publishStatus);
        }
        if (StringUtils.isNotBlank(title)) {
            wrapper.like(XhyArticle::getTitle, title);
        }
        wrapper.orderByDesc(XhyArticle::getIsTop).orderByDesc(XhyArticle::getPublishTime).orderByDesc(XhyArticle::getId);
        return this.selectPage(page, size, wrapper);
    }

    @Override
    public XhyPage<XhyArticleBo> getArticleListByUserId(Integer shId, Long userId, Integer page, Integer size) {
        return articleMapper.getArticleListByUserId(new XhyPage<>(page, size), shId, userId);
    }

    @Override
    public void batchModifyThumbImg(Integer shId, String thumbImg, List<Integer> articleIds) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId).in(XhyArticle::getId, articleIds);

        XhyArticle article = new XhyArticle();
        article.setThumbImg(thumbImg);
        this.update(article, wrapper);
    }

    @Override
    public List<CategoryArticleVo> categoryArticle(Integer shId, Integer categorySn) {
        return articleMapper.categoryArticle(shId, categorySn);
    }

    @Override
    public List<XhyArticleBo> findByPublishTime(Integer shId, Date startTime, Date endTime, Integer offset, Integer limit) {
        return articleMapper.findByPublishTime(shId, startTime, endTime, offset, limit);
    }

    @Override
    public List<String> getSourceList(String source, Integer shId) {
        return articleMapper.getSourceList(source, shId);
    }

    @Override
    public List<Integer> getIdList(Integer shId, int offset, int pageSize) {
        return articleMapper.getIdList(shId, offset, pageSize);
    }

    @Override
    public Integer countByPublishTime(Integer shId, Date startTime, Date endTime) {
        return articleMapper.countByPublishTime(shId, startTime, endTime);
    }

    @Override
    public Integer countByShId(Integer shId) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId)
                .and(w -> w.eq(XhyArticle::getDeleted, false).or().isNull(XhyArticle::getDeleted));
        return Math.toIntExact(this.count(wrapper));
    }

    /**
     * 更新文章 支持空值更新
     * @param article
     * @return
     */
    @Override
    public boolean updateByIdSupportNull(XhyArticle article){
        LambdaUpdateWrapper<XhyArticle> wrapper = new LambdaUpdateWrapper<>();
        //根据id更新
        wrapper.eq(XhyArticle::getId, article.getId());

        //标题配图支持空值更新
        wrapper.set(XhyArticle::getThumbImg, article.getThumbImg());
        //兼容未提交carouselImg的旧客户端：Jackson反序列化为null时不更新，空字符串仍表示明确清除轮播配图
        wrapper.set(article.getCarouselImg()!=null, XhyArticle::getCarouselImg, article.getCarouselImg());

        //更新协会id
        wrapper.set(article.getShId()!=null, XhyArticle::getShId, article.getShId());
        //更新文章类别序号
        wrapper.set(article.getCategorySn()!=null, XhyArticle::getCategorySn, article.getCategorySn());
        //更新标题
        wrapper.set(article.getTitle()!=null, XhyArticle::getTitle, article.getTitle());
        //更新前言简介
        wrapper.set(article.getForeword()!=null, XhyArticle::getForeword, article.getForeword());
        //更新发布时间
        wrapper.set(article.getPublishTime()!=null, XhyArticle::getPublishTime, article.getPublishTime());
        //更新发布状态
        wrapper.set(article.getPublishStatus()!=null, XhyArticle::getPublishStatus, article.getPublishStatus());
        //更新是否置顶
        wrapper.set(article.getIsTop()!=null, XhyArticle::getIsTop, article.getIsTop());
        //更新是否公开
        wrapper.set(article.getPublicStatus()!=null, XhyArticle::getPublicStatus, article.getPublicStatus());
        //更新分会id
        wrapper.set(article.getBranchId()!=null, XhyArticle::getBranchId, article.getBranchId());
        //更新绑定的信息收集的id
        wrapper.set(article.getQuestionnaireId()!=null, XhyArticle::getQuestionnaireId, article.getQuestionnaireId());
        //更新新闻小程序码
        wrapper.set(article.getWxCode()!=null, XhyArticle::getWxCode, article.getWxCode());
        //更新是否预览
        wrapper.set(article.getHasPreview()!=null, XhyArticle::getHasPreview, article.getHasPreview());
        //更新是否同步到公众号
        wrapper.set(article.getHasSync()!=null, XhyArticle::getHasSync, article.getHasSync());
        //更新控制台编辑标志
        wrapper.set(article.getConsoleFlag()!=null, XhyArticle::getConsoleFlag, article.getConsoleFlag());
        //更新网络资源地址
        wrapper.set(article.getRemoteUrl()!=null, XhyArticle::getRemoteUrl, article.getRemoteUrl());
        //更新资源类型
        wrapper.set(article.getResourceType()!=null, XhyArticle::getResourceType, article.getResourceType());
        //更新文章来源
        wrapper.set(article.getSource()!=null, XhyArticle::getSource, article.getSource());
        //更新页数
        wrapper.set(article.getPage()!=null, XhyArticle::getPage, article.getPage());
        //更新旧网站网页id
        wrapper.set(article.getOldHtmlId()!=null, XhyArticle::getOldHtmlId, article.getOldHtmlId());
        //更新是否展示阅读人员列表
        wrapper.set(article.getShowViews()!=null, XhyArticle::getShowViews, article.getShowViews());
        //更新是否可见
        wrapper.set(article.getVisible()!=null, XhyArticle::getVisible, article.getVisible());
        //更新文章在小程序以h5页面展示
        wrapper.set(article.getMinaShowH5()!=null, XhyArticle::getMinaShowH5, article.getMinaShowH5());
        //更新浏览显示量
        wrapper.set(article.getViewDisplay()!=null, XhyArticle::getViewDisplay, article.getViewDisplay());
        //更新新闻审核状态
        wrapper.set(article.getAuditStatus()!=null, XhyArticle::getAuditStatus, article.getAuditStatus());
        //更新审核拒绝缘由
        wrapper.set(article.getRejectReason()!=null, XhyArticle::getRejectReason, article.getRejectReason());
        //更新当前最新的审核流程ID
        wrapper.set(article.getProcessId()!=null, XhyArticle::getProcessId, article.getProcessId());
        //更新提交人id
        wrapper.set(article.getCommitUser()!=null, XhyArticle::getCommitUser, article.getCommitUser());
        //更新是否已经同步es
        wrapper.set(article.getSyncEs()!=null, XhyArticle::getSyncEs, article.getSyncEs());
        //更新是否软删除
        wrapper.set(article.getDeleted()!=null, XhyArticle::getDeleted, article.getDeleted());
        //更新内容链接
        wrapper.set(article.getContentUrl()!=null, XhyArticle::getContentUrl, article.getContentUrl());
        //更新更新时间
        wrapper.set(XhyArticle::getUpdateTime, new Date());

        return update(wrapper);
    }

    @Override
    public List<XhyArticleBo> getByIdsWithOnlineAndOrderBy(Integer shId, List<Integer> articleIds) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(XhyArticle::getId, articleIds).eq(XhyArticle::getShId, shId)
                .eq(XhyArticle::getPublishStatus, 1)
                .eq(XhyArticle::getDeleted, 0)
                .eq(XhyArticle::getAuditStatus, 1)
                .eq(XhyArticle::getPublicStatus, 1);
        wrapper.orderByDesc(XhyArticle::getIsTop).orderByDesc(XhyArticle::getPublishTime)
                .orderByDesc(XhyArticle::getId);
        return this.selectList(wrapper);
    }

    @Override
    public XhyArticleBo getOneByTitle(Integer shId, String title, Integer id) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId)
                .eq(XhyArticle::getDeleted, 0)
                .eq(XhyArticle::getTitle, title);
        if (id != null) {
            wrapper.ne(XhyArticle::getId, id);
        }
        return this.selectLimitOne(wrapper);
    }

    @Override
    public XhyArticleBo getByOldHtmlId(Integer shId, String oldHtmlId) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId)
                .eq(XhyArticle::getDeleted, 0)
                .eq(XhyArticle::getOldHtmlId, oldHtmlId);
        return this.selectLimitOne(wrapper);
    }

    @Override
    public XhyArticleBo getOneByTitleAndPublishTime(Integer shId, String title, Integer id, Date publishTime) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId)
                .eq(XhyArticle::getDeleted, 0)
                .eq(XhyArticle::getPublishTime, publishTime)
                .eq(XhyArticle::getTitle, title);
        if (id != null) {
            wrapper.ne(XhyArticle::getId, id);
        }
        return this.selectLimitOne(wrapper);
    }

    @Override
    public List<Long> searchTitle4Process(Integer shId, String keyword) {
        LambdaQueryWrapper<XhyArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyArticle::getShId, shId)
                .eq(XhyArticle::getDeleted, 0)
                .gt(XhyArticle::getProcessId, 0)
                .like(XhyArticle::getTitle, keyword);
        return this.selectList(wrapper).stream().map(XhyArticle::getProcessId).collect(Collectors.toList());
    }

}
