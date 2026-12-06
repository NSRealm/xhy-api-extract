package com.info.controller.wx;

import com.info.entity.bo.XhyCategoryBo;
import com.info.entity.bo.XhyHomeHeadlineBo;
import com.info.service.ArticleService;
import com.info.service.CategoryService;
import com.info.service.HomeHeadlineService;
import com.info.service.HomeSlideService;
import com.shy.common.enums.Constants;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchResultVO;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author tanglc 后台管理服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx/${application.prefix}")
public class WxHomeController {

    @Resource
    private HomeSlideService homeSlideService;
    @Resource
    private HomeHeadlineService homeHeadlineService;
    @Resource
    private ArticleService articleService;
    @Resource
    private CategoryService categoryService;

    @GetMapping("/home_article")
    public Object getHomeArticle(@RequestParam String openId, @RequestParam Integer shId,
                            @RequestParam(required = false) Long subjectId) {
        return ResponseUtil.ok(articleService.getHomeArticle(shId, openId, subjectId));
    }

    @GetMapping("searchHomeSide")
    public Object searchHomeSide(@RequestParam Integer shId, @RequestParam Integer type) {
        return ResponseUtil.ok(homeSlideService.getWebBanner(shId, type));
    }

    @GetMapping("/getHomeHeadline")
    public Object getHomeHeadline(@RequestParam Integer shId) {
        List<XhyHomeHeadlineBo> list = homeHeadlineService.getHomeHeadlineByShId(shId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("searchEvents")
    public Object searchEvents(@RequestParam Integer shId, String keyword, @RequestParam(defaultValue = "6") Integer roleCode) {
        List<SearchResultVO> news = articleService.searchAssociationTitle(shId, keyword, roleCode, 1);
        return ResponseUtil.ok(news);
    }

    @GetMapping("home/news")
    public Object homeNews(@RequestParam Integer shId) {
        return ResponseUtil.ok(articleService.getWxHomeNewsWithRoleCode(shId));
    }

    @GetMapping("/extendCategory")
    public Object getExpandCategoryNameList(@RequestParam Integer shId) {
        List<XhyCategoryBo> list = categoryService.getPcNavigationList(shId, 0, false, true, Constants.PUBLISH_TERM_MNP);
        return ResponseUtil.ok(list);
    }

}
