package com.info.service;

import com.info.entity.bo.XhyArticleBo;
import com.info.entity.common.XhyPage;
import com.info.entity.dto.ArticleUpdateDto;
import com.info.entity.vo.CategoryArticleVo;
import com.info.entity.vo.HomeModuleItem;
import com.info.entity.vo.WxHomeArticle;
import com.shy.common.bo.ArticleBo;
import com.shy.common.dto.ArticleSearchDto;
import com.shy.common.dto.export.ArticleExportDto;
import com.shy.common.vo.SearchResultVO;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface ArticleService {

    Map<String, Object> getListByTitle(ArticleSearchDto articleSearchDto);

    XhyArticleBo getDetail(Integer shId, Integer id, boolean withCategoryInfo, boolean withContent, boolean withProcessUser, boolean withTag);

    XhyArticleBo getDetail(Integer shId, Integer id, Long userId, boolean checkAuth, boolean withBranchName, boolean withCategoryInfo, boolean withContent,
                           boolean withCollectionInfo, boolean withProcessUser, boolean withTag);

    int add(XhyArticleBo article, HttpServletRequest request, boolean mmsCommit);

    int delete(Integer shId, Integer articleId);

    void batchDelete(Integer shId, List<Integer> ids);

    void update(XhyArticleBo article, HttpServletRequest request, boolean mmsCommit);

    int setIsTop(Integer top, Integer id);

    /**
     * 管理端按登录协会置顶/取消置顶，先校验文章归属
     */
    int setIsTop(Integer shId, Integer top, Integer id);

    List<XhyArticleBo> getByCategorySnForHomeSlide(Integer shId, Integer categorySn);

    int updatePublishTerm(Integer shId, Integer id, Integer visible);

    int updateOuterLink(Integer shId, Integer id, String remoteUrl);

    void genQrCode(XhyArticleBo articleBo);

    XhyArticleBo getDetailWithBranch(Integer shId, Integer id, Long memberId, Long userId);

    List<Integer> getNoAccessNews(List<Integer> newsIds);

    Map<String, Object> getArticleNew(Integer shId, String url, String content);

    void batchGetArticle(List<Long> materialIds, Integer shId, Integer online, List<Integer> categoryIds, Integer branchId, String appId);

    List<SearchResultVO> searchTitle(Integer shId, String keyword, Integer roleCode, Integer requestType, Integer parentSn);

    List<XhyArticleBo> getWxHomeNewsWithRoleCode(Integer shId);

    XhyPage<XhyArticleBo> getListByCategorySn(Integer shId, Integer categorySn, Integer page, Integer limit, Integer branchId, String title, Integer tagId, Integer type);

    int online(Integer shId, Integer id, Integer publishStatus);

    /**
     * 批量上下线
     *
     * @param ids           文章id
     * @param publishStatus 在线状态 0-下线 1-上线
     * @param shId
     */
    void batchOnline(List<Integer> ids, Integer publishStatus, Integer shId);

    XhyPage<XhyArticleBo> getRecentNews(Integer id, String title, Integer shId, Integer page, Integer size);

    void copyNews(Integer shId, Integer articleId, List<Integer> categoyId, Integer publishStatus);

    void updateCategorySn(Integer shId, List<Integer> articleIds, List<Integer> categoryIds);

    XhyArticleBo getSingleArticleByCategorySn(Integer shId, Integer categorySn, Integer branchId);

    /**
     * PC 官网文章详情：已有 contentUrl 时不回填 article，由前端走 CDN。
     */
    XhyArticleBo getPcWebDetail(Integer shId, Integer id, Long userId);

    /**
     * PC 官网栏目单篇文章：已有 contentUrl 时不回填 article，由前端走 CDN。
     */
    XhyArticleBo getPcWebDetailByCategorySn(Integer shId, Integer categorySn, Integer branchId);

    List<SearchResultVO> searchAssociationTitle(Integer shId, String keyword, Integer roleCode, Integer requestType);

    /**
     * 校验同步的公众号是否合法
     *
     * @param articleId
     */
    List<Integer> checkSyncArticle(Integer shId, List<Integer> articleId);

    int clearArticlesImg(Integer shId, List<Integer> articleIdList);

    void auditArticle(Integer articleId, Integer auditStatus, String rejectReason);

    XhyPage<HomeModuleItem> getArticleByCategorySnsWithCache(Integer shId, List<Integer> categorySns, Integer branchId, Integer page, Integer size);

    /**
     * 去重结果集
     */
    XhyPage<XhyArticleBo> getDistinctListByTitle(Integer shId, String title, Integer page, Integer limit, Integer publishStatus, Integer branchId);


    /**
     * 查询用户提交的文章记录
     *
     * @param shId   商会id
     * @param userId 用户id
     * @param page   页码
     * @param limit  页面大小
     */
    XhyPage<XhyArticleBo> getArticleList(Integer shId, Long userId, Integer page, Integer limit);

    List<SearchResultVO> searchArticleByEs(Integer shIdMapping, String keyword, Integer requestType);

    void batchModifyThumbImg(ArticleUpdateDto articleUpdateDto);

    List<CategoryArticleVo> categoryArticle(Integer mappingShId, Integer categorySn);

    /**
     * 导出文章 并压缩到目标路径
     * @param exportDto 导出参数dto
     * @param taskId 任务id
     * @param saveKey 对象存储保存路径
     * @return
     */
    String exportArticles(ArticleExportDto exportDto, Long taskId, String saveKey);

    /**
     * 导出文章 不带压缩包 直接将数据导出到目标路径
     * @param exportDto 导出参数dto
     * @param saveKey 对象存储保存路径
     */
    void exportArticlesWithNoZip(ArticleExportDto exportDto, String saveKey);

    /**
     * 只导出文章列表 Excel。
     */
    void exportArticleList(ArticleExportDto exportDto, String saveKey);

    List<String> getSourceList(String source, Integer shId);

    List<HomeModuleItem> getHomeItemList(Integer shId, List<Integer> ids);

    Map<Integer, XhyArticleBo> getByIds(List<Integer> articleIds);

    List<XhyArticleBo> findByIds(List<Integer> articleIds);

    XhyArticleBo findById(int articleId);

    Integer countByPublishTime(Integer shId, Date startTime, Date endTime);

    Integer countByShId(Integer shId);

    XhyArticleBo getDetailByCategorySn(Integer shId, Integer categorySn, Integer branchId);

    WxHomeArticle getHomeArticle(Integer shId, String openId, Long subjectId);

    XhyArticleBo getForwardToMina(Integer shId);

    void pushArticle(XhyArticleBo articleBo);

    Boolean getArticleByOldHtmlId(Integer shId, String oldHtmlId);

    void updateArticleByAi(XhyArticleBo articleBo);

    List<Long> searchTitle4Process(Integer shId, String keyword);

    List<XhyArticleBo> findArticleNeedSyncEs();

    Boolean updateArticleEsSyncStatus(List<Integer> articleIds);
}
