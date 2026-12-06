package com.shy.common.client;

import com.shy.common.bo.*;
import com.shy.common.dto.ArticleDto;
import com.shy.common.vo.CategoryVo;
import com.shy.common.vo.SearchResultVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(value = "xhy-info-service", path = "/info/server")
public interface InfoClient {

    @PostMapping("homeSlide/deleteByArticleId")
    void deleteByArticleId(@RequestParam Integer id, @RequestParam Integer parentSn);

    @PostMapping("homeSlide/updatePublishStatusByArticleId")
    void updatePublishStatusByArticleId(@RequestParam Integer id, @RequestParam Integer parentSn, @RequestParam Integer publishStatus);

    @PostMapping("homeSlide/batchUpdatePublishStatusByArticleIds")
    void batchUpdatePublishStatusByArticleIds(@RequestParam List<Integer> ids, @RequestParam Integer parentSn, @RequestParam Integer publishStatus);

    @PostMapping("homeSlide/batchDeleteByArticleId")
    void batchDeleteByArticleId(@RequestParam List<Integer> ids, @RequestParam Integer parentSn);

    @PostMapping("homeSlide/onlineBySupplyDemand")
    void onlineBySupplyDemand(@RequestParam Long subjectId, @RequestParam Integer online);

    @PostMapping("homeSlide/deleteBySupplyDemand")
    void deleteBySupplyDemand(@RequestParam Long subjectId);

    @PostMapping("homeSlide/updatePublishStatusByInfoType")
    void updatePublishStatusByInfoType(@RequestParam Integer articleId, @RequestParam int infoType, @RequestParam int publishStatus);

    @PostMapping("homeSlide/deleteByInfoType")
    void deleteByInfoType(@RequestParam Integer articleId, @RequestParam int infoType);

    @PostMapping("homeSlide/copyWebBanner")
    void copyWebBanner(@RequestParam Integer sourceShId, @RequestParam Integer destShId);

    @PostMapping("homeSlide/updateWxPathAndSlideImg")
    void updateWxPathAndSlideImg(@RequestParam Integer shId, @RequestParam long articleId, @RequestParam String appId
            , @RequestParam String thumbImg, @RequestParam int infoType, @RequestParam int slideType);

    @GetMapping("homeSlide/getWxList")
    List<HomeSlideBo> getWxList(@RequestParam Integer shId, @RequestParam Integer homeSlideNum);

    @GetMapping("headLine/deleteByLinkId")
    void deleteByLinkId(@RequestParam String linkId, @RequestParam int type, @RequestParam Integer shId);

    @PostMapping("headLine/updatePublishStatusByLinkId")
    void updatePublishStatusByLinkId(@RequestParam Integer shId, @RequestParam Integer linkId, @RequestParam int type, @RequestParam Integer publishStatus);

    @GetMapping("article/getApplySubject")
    Map<Long, String> getApplySubject(@RequestParam Integer shId, @RequestParam List<Long> subjectIds);

    @GetMapping("article/getArticleTitle")
    String getArticleTitle(@RequestParam Integer shId, @RequestParam int articleId);

    /**
     * 时间传 yyyy-MM-dd HH:mm:ss。Feign 把 Date 转成 toString()，对端解析失败会当成缺参。
     */
    @GetMapping("article/countByPublishTime")
    Integer countByPublishTime(@RequestParam Integer shId, @RequestParam String startTime, @RequestParam String endTime);

    @GetMapping("article/countByShId")
    Integer countArticleByShId(@RequestParam Integer shId);

    @GetMapping("article/searchArticleByEs")
    List<SearchResultVO> searchArticleByEs(@RequestParam Integer shId, @RequestParam String keyword, @RequestParam(required = false) Integer requestType);

    @GetMapping("article/getForwardToMina")
    ArticleBo getForwardToMina(@RequestParam Integer shId);

    @GetMapping("article/searchTitle")
    List<SearchResultVO> searchTitle(@RequestParam Integer shId, @RequestParam String keyword, @RequestParam Integer roleCode, @RequestParam Integer requestType, @RequestParam(required = false) Integer parentSn);

    @GetMapping("article/searchTitle4Process")
    List<Long> searchTitle4Process(@RequestParam Integer shId, @RequestParam String keyword);

    @GetMapping("category/getByCategorySns")
    Map<Integer, CategoryBo> getByCategorySns(@RequestParam Integer shId, @RequestParam List<Integer> categorySns, @RequestParam Integer branchId, @RequestParam int type);

    @PostMapping("category/initCategory")
    void initCategory(@RequestParam Integer shId, @RequestParam Integer branchId,@RequestParam Integer chamberType);

    @PostMapping("category/deleteCategoryByBranch")
    void deleteCategoryByBranch(@RequestParam Integer shId, @RequestParam Integer branchId);

    @GetMapping("category/getCategoryByParentSn")
    List<CategoryBo> getCategoryByParentSn(@RequestParam Integer shId, @RequestParam Integer parentSn, @RequestParam Integer online,
                                           @RequestParam Integer branchId, @RequestParam Integer type, @RequestParam(required = false) Integer isList,
                                           @RequestParam(required = false) Integer publishTerm);

    @GetMapping("category/getLeaveList")
    List<Integer> getLeaveList(@RequestParam Integer shId, @RequestParam Integer branchId, @RequestParam Integer publishTermAll, @RequestParam Integer parentSn, @RequestParam int type);

    @GetMapping("category/branchCategory")
    List<CategoryBo> branchCategory(@RequestParam Integer shId, @RequestParam Integer branchId,
                                    @RequestParam(required = false) Boolean branchShow);

    @GetMapping("website/getByDomain")
    WebDomainSiteBo getByDomain(@RequestParam String domain);

    @GetMapping("website/getMainSiteByShId")
    WebDomainSiteBo getMainSiteByShId(@RequestParam Integer shId);

    @GetMapping("website/getBySiteId")
    WebDomainSiteBo getBySiteId(@RequestParam Integer siteId);

    @GetMapping("website/getSiteByShIds")
    Map<Integer, List<WebDomainSiteBo>> getSiteByShIds(@RequestParam List<Integer> shIds);

    @GetMapping("category/getOnlineCategory")
    List<Integer> getOnlineCategory(@RequestParam Integer shId, @RequestParam Integer type);

    @GetMapping("category/getByCategorySn")
    CategoryBo getByCategorySn(@RequestParam Integer shId, @RequestParam Integer categorySn, @RequestParam Integer branchId, @RequestParam Integer type);

    @GetMapping("category/getCategoryTree")
    List<CategoryVo> getCategoryTree(@RequestParam Integer shId);

    @GetMapping("getArticleByOldHtmlId")
    Boolean getArticleByOldHtmlId(@RequestParam Integer shId, @RequestParam String oldHtmlId);

    @GetMapping("getArticleById")
    ArticleBo getArticleById(@RequestParam Integer articleId);

    @PostMapping("updateArticleByAi")
    Integer updateArticleByAi(@RequestBody ArticleDto articleBo);

    @GetMapping("findInfoSetNeedSyncEs")
    List<InfoSetBo> findInfoSetNeedSyncEs(@RequestParam Integer shId, @RequestParam Integer size);

    @PostMapping("updateInfoSetEsSyncStatus")
    Boolean updateInfoSetEsSyncStatus(@RequestParam Integer shId, @RequestBody List<Long> ids);

    @GetMapping("findArticleNeedSyncEs")
    List<ArticleBo> findArticleNeedSyncEs();

    @PostMapping("updateArticleEsSyncStatus")
    Boolean updateArticleEsSyncStatus(@RequestBody List<Integer> articleIds);
}
