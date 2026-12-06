package com.info.server;

import com.info.dao.XhyWebDomainSiteDao;
import com.info.entity.bo.*;
import com.info.entity.po.XhyInfoSet;
import com.info.service.*;
import com.shy.common.bo.ArticleBo;
import com.shy.common.bo.InfoSetBo;
import com.shy.common.dto.ArticleDto;
import com.shy.common.dto.export.ArticleExportDto;
import com.shy.common.enums.Constants;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.SearchResultVO;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author
 * @since 2024-02-01
 */
@RestController
@RequestMapping("/info/server/")
public class InfoServer {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InfoServer.class);
    @Resource
    private HomeSlideService homeSlideService;
    @Resource
    private ArticleService articleService;
    @Resource
    private HomeHeadlineService homeHeadlineService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private WbDomainSiteService wbDomainSiteService;
    @Resource
    private XhyWebDomainSiteDao webDomainSiteDao;
    @Resource
    private InfoQueryService infoQueryService;
    @Autowired
    private COSClientUtils cosClientUtils;

    @PostMapping("updateArticleEsSyncStatus")
    public Boolean updateArticleEsSyncStatus(@RequestBody List<Integer> articleIds) {
        return articleService.updateArticleEsSyncStatus(articleIds);
    }

    @GetMapping("findArticleNeedSyncEs")
    public List<XhyArticleBo> findArticleNeedSyncEs() {
        return articleService.findArticleNeedSyncEs();
    }

    @PostMapping("updateInfoSetEsSyncStatus")
    public Boolean updateInfoSetEsSyncStatus(@RequestParam Integer shId, @RequestBody List<Long> ids) {
        return infoQueryService.updateEsSyncStatus(shId, ids);
    }

    @GetMapping("findInfoSetNeedSyncEs")
    public List<XhyInfoSetBo> findInfoSetNeedSyncEs(@RequestParam Integer shId, @RequestParam Integer size) {
        return infoQueryService.findInfoSetNeedSyncEs(shId, size);
    }

    @PostMapping("/homeSlide/deleteByArticleId")
    public void deleteByArticleId(@RequestParam Integer id, @RequestParam Integer parentSn) {
        homeSlideService.deleteByArticleId(id, parentSn);
    }

    @PostMapping("/homeSlide/updatePublishStatusByArticleId")
    void updatePublishStatusByArticleId(@RequestParam Integer id, @RequestParam Integer parentSn, @RequestParam Integer publishStatus) {
        homeSlideService.updatePublishStatusByArticleId(id, parentSn, publishStatus);
    }

    @PostMapping("/homeSlide/batchUpdatePublishStatusByArticleIds")
    void batchUpdatePublishStatusByArticleIds(@RequestParam List<Integer> ids, @RequestParam Integer parentSn, @RequestParam Integer publishStatus) {
        homeSlideService.batchUpdatePublishStatusByArticleIds(ids, parentSn, publishStatus);
    }

    @PostMapping("/homeSlide/batchDeleteByArticleId")
    void batchDeleteByArticleId(@RequestParam List<Integer> ids, @RequestParam Integer parentSn) {
        homeSlideService.batchDeleteByArticleId(ids, parentSn);
    }

    @PostMapping("homeSlide/onlineBySupplyDemand")
    void onlineBySupplyDemand(@RequestParam Long subjectId, @RequestParam Integer online) {
        homeSlideService.onlineBySupplyDemand(subjectId, online);
    }

    @PostMapping("homeSlide/deleteBySupplyDemand")
    void deleteBySupplyDemand(@RequestParam Long subjectId) {
        homeSlideService.deleteBySupplyDemand(subjectId);
    }

    @PostMapping("homeSlide/updatePublishStatusByInfoType")
    void updatePublishStatusByInfoType(@RequestParam Integer articleId, @RequestParam int infoType, @RequestParam int publishStatus) {
        homeSlideService.updatePublishStatusByInfoType(articleId, infoType, publishStatus);
    }

    @PostMapping("homeSlide/deleteByInfoType")
    void deleteByInfoType(Integer articleId, int infoType) {
        homeSlideService.deleteByInfoType(articleId, infoType);
    }

    @PostMapping("homeSlide/updateWxPathAndSlideImg")
    void updateWxPathAndSlideImg(Integer shId, long articleId, String appId, String thumbImg, int infoType, int slideType) {
        homeSlideService.updateWxPathAndSlideImg(shId, articleId, appId, thumbImg, infoType, slideType);
    }

    @GetMapping("homeSlide/getWxList")
    List<XhyHomeSlideBo> getWxList(@RequestParam Integer shId, @RequestParam Integer homeSlideNum) {
        return homeSlideService.getWxList(shId, homeSlideNum);
    }

    @GetMapping("/headLine/deleteByLinkId")
    void deleteByLinkId(@RequestParam String linkId, @RequestParam int type, @RequestParam Integer shId) {
        homeHeadlineService.deleteByLinkId(linkId, type, shId);
    }

    @PostMapping("/headLine/updatePublishStatusByLinkId")
    void updatePublishStatusByLinkId(@RequestParam Integer shId, @RequestParam Integer linkId, @RequestParam int type, @RequestParam Integer publishStatus) {
        homeHeadlineService.updatePublishStatusByLinkId(shId, linkId, type, publishStatus);
    }

    @PostMapping("article/auditArticle")
    void auditArticle(@RequestParam int articleId, @RequestParam int status, @RequestParam(required = false) String remark) {
        articleService.auditArticle(articleId, status, remark);
    }

    @GetMapping("article/getApplySubject")
    Map<Long, String> getApplySubject(@RequestParam Integer shId, @RequestParam List<Long> subjectIds) {
        List<XhyArticleBo> articles = articleService.findByIds(subjectIds.stream().map(Long::intValue).collect(Collectors.toList()));
        if (CommonUtil.collectionIsNotNull(articles)) {
            return articles.stream().filter(e -> StringUtils.isNotBlank(e.getTitle())).collect(Collectors.toMap(e -> e.getId().longValue(), XhyArticleBo::getTitle, (a, b) -> a));
        }
        return null;
    }

    @GetMapping("article/getArticleTitle")
    String getArticleTitle(@RequestParam Integer shId, @RequestParam int articleId) {
        XhyArticleBo articleBo = articleService.findById(articleId);
        return articleBo == null ? null : articleBo.getTitle();
    }

    @PostMapping("article/exportArticlesWithNoZip")
    void exportArticlesWithNoZip(@RequestBody ArticleExportDto exportDto, @RequestParam String saveKey) {
        articleService.exportArticlesWithNoZip(exportDto, saveKey);
    }

    @PostMapping("article/exportArticleList")
    void exportArticleList(@RequestBody ArticleExportDto exportDto, @RequestParam String saveKey) {
        articleService.exportArticleList(exportDto, saveKey);
    }

    @GetMapping("article/countByPublishTime")
    Integer countByPublishTime(@RequestParam Integer shId, @RequestParam Date startTime, @RequestParam Date endTime) {
        return articleService.countByPublishTime(shId, startTime, endTime);
    }

    @GetMapping("article/countByShId")
    @Operation(summary = "统计协会文章总数")
    Integer countByShId(@RequestParam Integer shId) {
        return articleService.countByShId(shId);
    }

    @GetMapping("article/searchArticleByEs")
    List<SearchResultVO> searchArticleByEs(@RequestParam Integer shId, @RequestParam String keyword, Integer requestType) {
        return articleService.searchArticleByEs(shId, keyword, requestType);
    }

    @GetMapping("article/getForwardToMina")
    XhyArticleBo getForwardToMina(@RequestParam Integer shId) {
        return articleService.getForwardToMina(shId);
    }

    @GetMapping("article/searchTitle")
    List<SearchResultVO> searchTitle(@RequestParam Integer shId, @RequestParam String keyword, @RequestParam Integer roleCode, @RequestParam Integer requestType, @RequestParam(required = false) Integer parentSn) {
        return articleService.searchTitle(shId, keyword, roleCode, requestType, parentSn);
    }

    @GetMapping("article/searchTitle4Process")
    List<Long> searchTitle4Process(@RequestParam Integer shId, @RequestParam String keyword) {
        return articleService.searchTitle4Process(shId, keyword);
    }

    @GetMapping("category/getByCategorySns")
    Map<Integer, XhyCategoryBo> getByCategorySns(@RequestParam Integer shId, @RequestParam List<Integer> categorySns, @RequestParam Integer branchId, @RequestParam int type) {
        return categoryService.getByCategorySns(shId, categorySns, branchId, type);
    }

    @GetMapping("category/getByCategorySn")
    XhyCategoryBo getByCategorySn(@RequestParam Integer shId, @RequestParam Integer categorySn, @RequestParam Integer branchId, @RequestParam Integer type) {
        return categoryService.getCategoryByCategorySn(shId, categorySn, branchId, type);
    }

    @PostMapping("category/initCategory")
    void initCategory(@RequestParam Integer shId, @RequestParam Integer branchId, @RequestParam Integer chamberType) {
        categoryService.initCategory(shId, branchId, chamberType);
    }

    @PostMapping("category/deleteCategoryByBranch")
    void deleteCategoryByBranch(@RequestParam Integer shId, @RequestParam Integer branchId) {
        categoryService.deleteCategoryByBranch(shId, branchId);
    }

    @GetMapping("category/getCategoryByParentSn")
    List<XhyCategoryBo> getCategoryByParentSn(@RequestParam Integer shId, @RequestParam Integer parentSn, @RequestParam Integer online, @RequestParam Integer branchId, @RequestParam Integer type, @RequestParam(required = false) Integer isList, @RequestParam(required = false) Integer publishTerm) {
        return categoryService.getCategoryByParentSn(shId, parentSn, online, branchId, type, isList, publishTerm);
    }

    @GetMapping("category/getCategoryTree")
    List<XhyCategoryBo> getCategoryTree(Integer shId) {
        return categoryService.getCategoryTreeByParentSn(shId, 0, 0, false, false, Constants.PUBLISH_TERM_ALL, 1, true);
    }

    @GetMapping("getArticleByOldHtmlId")
    Boolean getArticleByOldHtmlId(@RequestParam Integer shId, @RequestParam String oldHtmlId) {
        return articleService.getArticleByOldHtmlId(shId, oldHtmlId);
    }

    @PostMapping("pushArticle")
    Integer pushArticle(@RequestBody XhyArticleBo articleBo) {
        articleService.pushArticle(articleBo);
        return articleBo.getId();
    }

    @PostMapping("updateArticleByAi")
    Integer updateArticleByAi(@RequestBody XhyArticleBo articleBo) {
        articleService.updateArticleByAi(articleBo);
        return articleBo.getId();
    }

    @GetMapping("getArticleById")
    XhyArticleBo getArticleById(@RequestParam Integer articleId) {
        return articleService.findById(articleId);
    }

    @GetMapping("category/getLeaveList")
    List<Integer> getLeaveList(@RequestParam Integer shId, @RequestParam Integer publishTermAll, @RequestParam Integer parentSn, @RequestParam int type) {
        return categoryService.getLeaveList(shId, publishTermAll, parentSn, type);
    }

    @GetMapping("category/branchCategory")
    public List<XhyCategoryBo> branchCategory(@RequestParam Integer shId, @RequestParam Integer branchId, @RequestParam(required = false) Boolean branchShow) {
        return categoryService.getBranchCategory(shId, branchId, branchShow);
    }

    @GetMapping("category/getOnlineCategory")
    public List<Integer> getOnlineCategory(@RequestParam Integer shId, @RequestParam Integer type) {
        return categoryService.getOnlineCategory(shId, type);
    }

    @GetMapping("website/getByDomain")
    XhyWebDomainSiteBo getByDomain(@RequestParam String domain) {
        return webDomainSiteDao.getByDomain(domain);
    }

    @GetMapping("website/getMainSiteByShId")
    XhyWebDomainSiteBo getMainSiteByShId(@RequestParam Integer shId) {
        return webDomainSiteDao.getMainSiteByShId(shId);
    }

    @GetMapping("website/getBySiteId")
    XhyWebDomainSiteBo getBySiteId(@RequestParam Integer siteId) {
        return webDomainSiteDao.findById(siteId);
    }

    @GetMapping("website/getSiteByShIds")
    @Operation(summary = "根据shIds获取客户域名站点列表")
    public Map<Integer, List<XhyWebDomainSiteBo>> getSiteByShIds(@RequestParam List<Integer> shIds) {
        return wbDomainSiteService.getSiteByShIds(shIds);
    }

    @PostMapping("homeSlide/copyWebBanner")
    void copyWebBanner(@RequestParam Integer sourceShId, @RequestParam Integer destShId) {
        List<XhyHomeSlideBo> webBanner = homeSlideService.getWebBanner(sourceShId, null);
        if (!webBanner.isEmpty()) {
            webBanner.forEach(e -> {
                e.setId(null);
                e.setArticleId(0L);
                e.setSlideImg(cosClientUtils.copyFile(destShId, e.getSlideImg()));
                e.setShId(destShId);
            });
            homeSlideService.batchInsert(webBanner);
        }
    }
}
