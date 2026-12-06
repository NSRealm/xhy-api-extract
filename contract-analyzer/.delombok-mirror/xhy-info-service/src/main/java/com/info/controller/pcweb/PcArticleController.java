package com.info.controller.pcweb;

import cn.hutool.core.collection.CollUtil;
import com.info.config.anno.DomainMapping;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyHomeSlideBo;
import com.info.entity.vo.CategoryArticleVo;
import com.info.entity.vo.HomeModuleItem;
import com.info.service.ArticleService;
import com.info.service.HomeSlideService;
import com.info.service.PcArticleStatAsyncService;
import com.shy.common.annotation.RequestUser;
import com.shy.common.bo.ArticleInteractiveData;
import com.shy.common.client.ApiClient;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 新闻api
 * @createTime 2023年08月16日 16:06:00
 */
@RestController()
@RequestMapping("pcWeb/${application.prefix}/article")
@Tag(name= "官网新闻api")
public class PcArticleController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private ApiClient apiClient;
    @Resource
    private HomeSlideService homeSlideService;
    @Resource
    private PcArticleStatAsyncService pcArticleStatAsyncService;

    @GetMapping("categoryArticle")
    @Operation(summary = "获取父栏目下所有子栏目以及子栏目下的文章")
    public Object categoryArticle(@DomainMapping Integer mappingShId, @RequestParam Integer categorySn) {
        List<CategoryArticleVo> categoryArticle = articleService.categoryArticle(mappingShId, categorySn);
        return ResponseUtil.ok(categoryArticle);
    }

    @GetMapping("list")
    public Object list(@DomainMapping Integer mappingShId, @RequestParam List<Integer> categorySns, Integer branchId,
                       @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(articleService.getArticleByCategorySnsWithCache(mappingShId, categorySns, branchId, page, size));
    }

    @GetMapping("getListByIds")
    public Object getListByIds(@RequestParam List<Integer> ids,@DomainMapping Integer mappingShId) {
        if (ids.isEmpty()) {
            return ResponseUtil.ok();
        }
        List<HomeModuleItem> list = articleService.getHomeItemList(mappingShId, ids);
        return ResponseUtil.ok(list);
    }

    @GetMapping("detail")
    public Object getDetailById(@DomainMapping Integer mappingShId, Integer id, @RequestUser(false) Long userId) {
        XhyArticleBo detail = articleService.getPcWebDetail(mappingShId, id, userId);
        if (null == detail || detail.getDeleted()) {
            return ResponseUtil.ok();
        }
        if ((!detail.getShId().equals(mappingShId) && detail.getShId() != 0)) {
            return ResponseUtil.ok();
        }

        ArticleInteractiveData interactiveData = apiClient.addViews(mappingShId, id, userId);
        // 官网文章阅读计入运营统计(type=3)：走 Redis 异步累加 + 每日 04:00 定时落库，口径与小程序文章详情一致；
        // 放在归属/状态校验之后，已删除或不属于本站点的文章不计数
        // 官网文章阅读计入运营统计(type=3)：异步提交，xhy-api 抖动时不再拖垮详情页
        pcArticleStatAsyncService.addReadStat(mappingShId);

        Map<String, Object> map = new HashMap<>();
        detail.setViewDisplay(interactiveData.getViews());
        map.put("detail", detail);
        map.put("views", interactiveData.getViews());
        map.put("viewDisplay", interactiveData.getViews());
        return ResponseUtil.ok(map);
    }

    @GetMapping("detailByCategorySn")
    public Object getDetailByCategorySn(@DomainMapping Integer mappingShId, @RequestParam Integer categorySn,
                                        @RequestParam(defaultValue = "0") Integer branchId, @RequestUser(false) Long userId) {
        XhyArticleBo detail = articleService.getPcWebDetailByCategorySn(mappingShId, categorySn, branchId);
        if (null == detail || detail.getDeleted()) {
            return ResponseUtil.ok();
        }
        if ((!detail.getShId().equals(mappingShId))) {
            return ResponseUtil.ok();
        }

        ArticleInteractiveData interactiveData = apiClient.addViews(mappingShId, detail.getId(), userId);

        detail.setViewDisplay(interactiveData.getViews());
        Map<String, Object> map = new HashMap<>();
        map.put("detail", detail);
        map.put("views", interactiveData.getViews());
        map.put("viewDisplay", interactiveData.getViews());
        return ResponseUtil.ok(map);
    }

    @GetMapping("/banner")
    public Object getBanner(@DomainMapping Integer shIdMapping) {
        List<XhyHomeSlideBo> webBanner = homeSlideService.getWebBanner(shIdMapping, 1);
        //设置新闻类的前言
        List<Integer> articleIds = webBanner.stream().filter(e -> e.getArticleId() != null && e.getInfoType() != null && e.getInfoType() > 10)
                .map(e -> e.getArticleId().intValue()).collect(Collectors.toList());
        Map<Integer, XhyArticleBo> articleMap = CollUtil.isEmpty(articleIds) ? new HashMap<>() : articleService.getByIds(articleIds);
        List<HomeModuleItem> list = webBanner.stream().map(e -> {
            XhyArticleBo article = null;
            if (e.getArticleId() != null) {
                article = articleMap.get(e.getArticleId().intValue());
                if (article != null) {
                    article.setCategorySn(e.getInfoType());
                }
            }
            HomeModuleItem item = new HomeModuleItem();
            item.fromBanner(e, article);
            return item;
        }).collect(Collectors.toList());

        return ResponseUtil.ok(list);
    }

}
