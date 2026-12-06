package com.info.dao;

import cn.hutool.core.date.DateTime;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.common.XhyBaseDao;
import com.info.entity.common.XhyPage;
import com.info.entity.po.XhyArticle;
import com.info.entity.vo.CategoryArticleVo;
import com.shy.common.dto.ArticleSearchDto;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author
 * @since 2025-04-23
 */
public interface XhyArticleDao extends XhyBaseDao<XhyArticle, XhyArticleBo> {

    int deleteWithEs(Integer articleId, Integer shId);

    void updatePublishStatus(Integer shId, Integer articleId, Integer publishStatus);

    Map<Integer, XhyArticleBo> getListByCategoryIds(Integer shId, List<Integer> categoryIds);

    XhyPage<XhyArticleBo> getNoCategoryArticle(Integer shId, List<Integer> articleIds, Integer branchId, String keyword, Integer page, Integer size);

    XhyPage<XhyArticleBo> getByTitleForAdmin(ArticleSearchDto articleSearchDto);

    Long getOnlineCount(Integer shId, Integer categorySn, Integer branchId);

    void bathDeletedByIds(Integer shId, List<Integer> ids);

    void clearQuestionnaire(Integer id);

    void cleanRemoteUrl(Integer id);

    List<XhyArticleBo> getArticleByCategoryId(Integer shId, Integer categoryId, int limit);

    void updatePublishTerm(Integer shId, Integer visible, Integer id);

    int updateArticleOuterLink(Integer shId, Integer id, Integer resourceType, String remoteUrl);

    int updateArticleOuterLinkToNull(Integer shId, Integer id);

    List<Integer> getNoAccessNews(List<Integer> newsIds);

    List<XhyArticleBo> getArticleByTitles(Integer shId, List<String> titles);

    List<XhyArticleBo> searchTitle(Integer shId, String keyword, Integer requestType, Integer parentSn);

    List<XhyArticleBo> getHomeNews(Integer shId, List<Integer> articleIds, Integer limit);

    XhyPage<XhyArticleBo> getByTitle(Integer shId, String title, Integer publishStatus, List<Integer> leaveList,
                                     Integer branchId, boolean showEmptyTitle, List<Integer> mnpVisibleList, boolean isAdmin,
                                     Integer tagId, Integer page, Integer size);

    XhyPage<XhyArticleBo> getOtherChamberRecentNews(Integer shId, String title, Integer otherShId, DateTime startTime, Integer page, Integer size);

    int clearArticlesImg(Integer shId, List<Integer> articleIdList);

    List<XhyArticleBo> getByIdsWithOrderBy(Integer shId, List<Integer> articleIds);

    XhyPage<XhyArticleBo> getPage(Integer shId, String title, Integer publishStatus, Integer branchId, Integer page, Integer limit);

    XhyPage<XhyArticleBo> getArticleListByUserId(Integer shId, Long userId, Integer page, Integer size);

    void batchModifyThumbImg(Integer shId, String thumbImg, List<Integer> articleIds);

    List<CategoryArticleVo> categoryArticle(Integer shId, Integer categorySn);

    List<XhyArticleBo> findByPublishTime(Integer shId, Date startTime, Date endTime, Integer offset, Integer limit);

    List<String> getSourceList(String source, Integer shId);

    List<Integer> getIdList(Integer shId, int offset, int pageSize);

    Integer countByPublishTime(Integer shId, Date startTime, Date endTime);

    Integer countByShId(Integer shId);

    /**
     * 更新文章 支持空值更新
     * @param article
     * @return
     */
    boolean updateByIdSupportNull(XhyArticle article);

    List<XhyArticleBo> getByIdsWithOnlineAndOrderBy(Integer shId, List<Integer> articleIds);

    XhyArticleBo getOneByTitle(Integer shId, String title, Integer id);

    XhyArticleBo getByOldHtmlId(Integer shId, String oldHtmlId);

    XhyArticleBo getOneByTitleAndPublishTime(Integer shId, String title, Integer id, Date publishTime);

    List<Long> searchTitle4Process(Integer shId, String keyword);
}
