package com.info.controller.admin;

import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.bo.XhyHomeSlideBo;
import com.info.enums.CategoryEnum;
import com.info.service.ArticleService;
import com.info.service.CategoryService;
import com.info.service.HomeSlideService;
import com.shy.common.bo.GuideBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.MemberClient;
import com.shy.common.annotation.RequestShId;
import com.shy.common.enums.Constants;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/${application.prefix}/homeSlide")
@Tag(name = "首页轮播图管理")
public class AdminHomeSlideController {

    @Autowired
    private HomeSlideService homeSlideService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private ArticleService articleService;
    @Resource
    private MemberClient memberClient;
    @Resource
    private ApiClient apiClient;

    @GetMapping("/list")
    @Operation(
            summary = "轮播图列表",
            description = "获取首页轮播图列表，按 slideType 区分小程序/官网轮播"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功，返回轮播图列表")
    })
    public Object getList(
            @Parameter(description = "协会ID", required = true) @RequestShId Integer shId,
            @Parameter(description = "轮播类型：0小程序 1官网", required = true) @RequestParam Integer slideType) {
        Map<String, Object> map = homeSlideService.getList(shId, slideType);
        return ResponseUtil.ok(map);
    }

    /**
     * 栏目选择列表
     *
     * @param shId
     * @param isHomeSlide
     * @return
     */
    @GetMapping("/categoryList")
    @Operation(summary = "获取栏目列表")
    public Object getCategoryList(@RequestShId Integer shId, @RequestParam(defaultValue = "false") Boolean isHomeSlide) {
        List<XhyCategoryBo> list = categoryService.getPcNavigationList(shId, 0, false, false,
                Constants.PUBLISH_TERM_WEB);
        if (isHomeSlide) {
            //如果是轮播栏目选择需移除相册
            list.removeIf(e -> CategoryEnum.notArticleColumn().contains(e.getCategorySn()));
        }
        categoryService.setMemberGuideColumn(list, shId, 0);

        list.removeIf(e -> e.getIsList() == 2 && e.getList() == null);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/articleOrNewsList")
    @Operation(summary = "根据类别获取文章列表")
    public Object getArticleOrNewsList(@RequestShId Integer shId, @RequestParam Integer categorySn, Integer parentSn) {
        if (CategoryEnum.MEMBER_GUIDE.getCategorySn().equals(parentSn)) {
            List<GuideBo> list = memberClient.selectListByJobId(shId, categorySn);
            return ResponseUtil.ok(list);
        }
        // 协会活动栏目：轮播要选的是「活动」而不是文章，改取活动域已发布活动（跨服务，活动分类在活动域维护）
        // categorySn 传活动分类 id；传 0/空表示不限分类，用常量哨兵值传给活动域
        if (CategoryEnum.ACTIVITY.getCategorySn().equals(parentSn)) {
            Integer activityCategoryId = (categorySn == null || categorySn <= 0) ? Constants.ACTIVITY_CATEGORY_ALL : categorySn;
            return ResponseUtil.ok(apiClient.getByCategorySnForHomeSlide(shId, activityCategoryId));
        }
        List<XhyArticleBo> list = articleService.getByCategorySnForHomeSlide(shId, categorySn);
        return ResponseUtil.ok(list);
    }


    @GetMapping("/detail")
    @Operation(summary = "获取轮播图详情")
    public Object getDetailById(@RequestParam Integer id, @RequestShId Integer shId) {
        return ResponseUtil.ok(homeSlideService.getDetailById(shId, id));
    }


    @PostMapping("/{id}/delete")
    @Operation(
            summary = "删除轮播图",
            description = "删除指定的首页轮播图"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功，返回删除条数"),
            @ApiResponse(responseCode = "400", description = "参数错误或轮播图不存在")
    })
    public Object delete(
            @Parameter(description = "轮播图ID", required = true) @PathVariable(value = "id") Integer id,
            @Parameter(description = "协会ID", required = true) @RequestShId Integer shId) {
        int num = homeSlideService.delete(shId, id);
        return ResponseUtil.ok("成功更新的条数", num);
    }

    @PostMapping("/update")
    @Operation(summary = "更新轮播图")
    public Object update(@RequestShId Integer shId, @RequestBody XhyHomeSlideBo homeSlide) {
        // 租户取登录态，覆盖请求体里的 shId
        homeSlide.setShId(shId);
        int num = homeSlideService.update(shId, homeSlide);
        return ResponseUtil.ok("更新成功条数", num);
    }

    @PostMapping("/add")
    @Operation(
            summary = "添加轮播图",
            description = "新增首页轮播图。小程序轮播(slideType=0)必须传 articleId；官网轮播可仅展示图片不跳转"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "成功，返回新增轮播图ID"),
            @ApiResponse(responseCode = "400", description = "参数错误（小程序轮播需传 articleId）")
    })
    public Object add(@RequestShId Integer shId, @RequestBody XhyHomeSlideBo homeSlide) {
        // 租户取登录态，覆盖请求体里的 shId
        homeSlide.setShId(shId);
        //小程序轮播必须选择跳转的新闻活动等，即articleId必传
        //官网轮播可以仅展示轮播图，不跳转
        if (homeSlide.getSlideType() == 0 && homeSlide.getArticleId() == null) {
            return ResponseUtil.badArgument();
        }

        Integer id = homeSlideService.insertNew(homeSlide);
        return ResponseUtil.ok(id);
    }

    @PostMapping("/online")
    @Operation(summary = "轮播图上下线")
    public Object online(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer publishStatus) {
        homeSlideService.online(shId, id, publishStatus);
        return ResponseUtil.ok();
    }

    @PostMapping("/move")
    @Operation(summary = "轮播图上下移")
    public Object move(@RequestShId Integer shId, @RequestParam Integer id, @RequestParam Integer sortOrder) {
        homeSlideService.move(shId, id, sortOrder);
        return ResponseUtil.ok();
    }

}
