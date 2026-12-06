package com.info.controller.wx;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import com.shy.common.client.ApiClient;
import com.shy.common.client.ChamberClient;
import com.shy.common.client.MemberClient;
import com.shy.common.client.UserClient;
import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyCategoryBo;
import com.info.service.ArticleService;
import com.info.service.CategoryService;
import com.shy.common.bo.*;
import com.shy.common.enums.ArticleNewsMappingEnum;
import com.shy.common.enums.Constants;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("${minaCp.name}/wx/${application.prefix}/news_events")
@Tag(name= "微信新闻动态api")
public class WxNewsEventsController {

    @Resource
    private ArticleService articleService;
    @Resource
    private CategoryService categoryService;
    @Resource
    private UserClient userClient;
    @Resource
    private ChamberClient chamberClient;
    @Resource
    private MemberClient memberClient;
    @Resource
    private ApiClient apiClient;

    @GetMapping("/category_list")
    public Object getNewsCategoryList(@RequestParam Integer shId,
                                      @RequestParam(defaultValue = "13") Integer parentSn,
                                      Integer publishStatus,
                                      @RequestParam(defaultValue = "0") Integer branchId,
                                      @RequestParam(defaultValue = "1") Integer type,
                                      @RequestParam(defaultValue = "null") String minaVersion) {
        List<XhyCategoryBo> list;
        // 如果不是新版小程序 且请求的是 在线课堂的栏目 且parentSn为 0 那就直接返回所有上线的在线课堂列表栏目
        if (StrUtil.compareVersion(minaVersion, "3.0.2") < 0
                && Objects.equals(type, 2) && Objects.equals(parentSn, 0)) {
            list = categoryService.getAllOnlineClassroomCategoryList(shId, publishStatus, branchId,
                    Constants.PUBLISH_TERM_MNP);
        } else {
            list = categoryService.getCategoryByParentSn(shId, parentSn, publishStatus, branchId, type,
                    null, Constants.PUBLISH_TERM_MNP);
        }
        return ResponseUtil.ok(list);
    }

    @GetMapping("/branchCategory")
    @Operation(summary = "获取分会可用栏目")
    public Object branchCategory(@RequestParam Integer shId, @RequestParam Integer branchId) {
        List<XhyCategoryBo> categories = categoryService.getBranchCategory(shId, branchId, null);
        return ResponseUtil.ok(categories);
    }

    @GetMapping("categoryDetail")
    public Object categoryDetail(@RequestParam Integer shId,@RequestParam Integer categorySn){
        XhyCategoryBo category = categoryService.getCategoryByCategorySn(shId, categorySn, 0, 1);
        return ResponseUtil.ok(category);
    }

    @GetMapping("/categoryTree")
    public Object getCategoryTree(@RequestParam Integer shId, @RequestParam(defaultValue = "13") Integer parentSn,
                                  @RequestParam(defaultValue = "0") Integer branchId) {
        List<XhyCategoryBo> list = categoryService.getCategoryTreeByParentSn(shId, parentSn, branchId, false,
                false, Constants.PUBLISH_TERM_MNP, 1, true);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getSingleArticleByCategorySn")
    public Object getSingleArticleByCategorySn(@RequestParam Integer shId, @RequestParam Integer categorySn,
                                               @RequestParam(defaultValue = "0") Integer branchId) {
        XhyArticleBo detail = articleService.getSingleArticleByCategorySn(shId, categorySn, branchId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("/list_by_categorySn")
    @Operation(summary = "获取新闻列表")
    public Object getListByCategorySn(@RequestParam Integer shId, @RequestParam(defaultValue = "13") Integer categorySn, @RequestParam Integer page,
                                      Integer branchId, @RequestParam Integer limit, String title,
                                      @RequestParam(required = false) Integer tagId,
                                      @RequestParam(required = false) Integer type) {
        return ResponseUtil.ok(articleService.getListByCategorySn(shId, categorySn, page, limit, branchId, title,
                tagId, type));
    }


    @GetMapping("/{id}/detail_v2")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestParam Integer shId,
                            @RequestParam(name = "wx_user_openid", defaultValue = "0") String openId) {
        if (shId == 112) {
            Integer mappingId = ArticleNewsMappingEnum.getArticleIdByNewsId(id);
            if (mappingId != null) {
                id = mappingId;
            }
        }
        LoginBo login = userClient.findLoginByOpenId(shId, openId);
        MinaStyleConfigBo minaStyleConfig = chamberClient.getMinaStyleConfig(shId);
        if (minaStyleConfig == null) {
            return ResponseUtil.badArgument();
        }

        Map<String, Object> map = new HashMap<>();

        if (login == null) {
            XhyArticleBo article = articleService.getDetail(shId, id, true, false, false, false);
            setMap(id, shId, minaStyleConfig, map, article);
            return ResponseUtil.ok(map);
        }
        UserBo user = userClient.findById(login.getUserId());
        // 如果用户不存在 或者 用户为未认证的单位员工
        if (user == null) {
            XhyArticleBo article = articleService.getDetail(shId, id, true, false, false, false);
            setMap(id, shId, minaStyleConfig, map, article);
            return ResponseUtil.ok(map);
        }

        XhyArticleBo article = articleService.getDetailWithBranch(shId, id, login.getMemberId(), login.getUserId());

        setMap(id, shId, minaStyleConfig, map, article);

        Map<String, Object> interactiveMap = apiClient.getStatisticsByArticleId(shId, id.longValue(), login.getWxOpenId(), login.getUserId(), 1);
        map.putAll(interactiveMap);

        return ResponseUtil.ok(map);
    }

    private void setMap(Integer id, Integer shId, MinaStyleConfigBo minaStyleConfig, Map<String, Object> map, XhyArticleBo article) {
        List<ArticleInteractiveBo> articleInteractiveBos;
        if (article == null || article.getPublishStatus() == 0 || article.getDeleted()) {
            throw new ValidateException("新闻已下线！");
        }
        if (article.getShowViews() && minaStyleConfig.getShowArticleViews()) {
            articleInteractiveBos = apiClient.getViewList(Long.valueOf(id), shId, 1);
            map.put("list", articleInteractiveBos);
        }
        if (!minaStyleConfig.getShowArticleViews()) {
            article.setShowViews(false);
        }
        chamberClient.addStatisticsReportTemporaryByShId(shId, 3);
        map.put("article", article);
    }

    @GetMapping("/{id}/home_slide_detail")
    public Object getHomeSlideDetail(@PathVariable(value = "id") Integer id, @RequestParam Integer shId, Integer parentSn) {
        Map<String, Object> map = new HashMap<>();

        if (parentSn != null && 12 == parentSn) {
            MemberGuideBo article = memberClient.getMemberGuide(shId, id);
            map.put("detail", article);
            return ResponseUtil.ok(map);
        }

        XhyArticleBo article = articleService.getDetail(shId, id, false, true, false, false);
        if (null == article) {
            return ResponseUtil.fail(456, "小程序版本暂不支持，请联系系统管理员升级！");
        }

        map.put("detail", article);

        return ResponseUtil.ok(map);
    }

    /**
     * 三级栏目，根据分类显示栏目
     */
    @Operation(summary = "三级栏目，根据分类显示栏目",parameters = {
            @Parameter(name = "isList", description = "0-单篇文章 1-文章列表 2-栏目列表"),
            @Parameter(name = "type", description = "1小程序官网栏目  2在线课堂栏目"),
    })
    @GetMapping("/parent_list")
    public Object getList(@RequestParam Integer shId, @RequestParam Integer parentSn, @RequestParam(defaultValue = "0") Integer branchId,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "30") Integer limit,
                          @RequestParam(defaultValue = "1") Integer type, Integer isList) {
        Map<String, Object> map = categoryService.getListForWx(shId, parentSn, page, limit, branchId, type, isList, null);
        return ResponseUtil.ok(map);
    }

    /**
     * 三级栏目，根据分类显示文章列表
     */
    @Operation(summary = "三级栏目，根据分类显示文章列表")
    @GetMapping("/article_list")
    public Object getArticleList(@RequestParam Integer shId, Integer categorySn, String title, Integer branchId,
                                 @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(articleService.getListByCategorySn(shId, categorySn, page, limit, branchId, title, null, null));
    }

    /**
     * 三级栏目，根据分类显示单篇文章
     */
    @Operation(summary = "三级栏目，根据分类显示单篇文章")
    @GetMapping("getDetailByCategorySn")
    public Object getDetailByCategorySn(@RequestParam Integer shId, @RequestParam Integer categorySn, @RequestParam(defaultValue = "0") Integer branchId) {
        return ResponseUtil.ok(articleService.getDetailByCategorySn(shId, categorySn, branchId));
    }
}
