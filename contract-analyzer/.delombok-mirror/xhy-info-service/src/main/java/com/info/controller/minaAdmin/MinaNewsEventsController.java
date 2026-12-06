package com.info.controller.minaAdmin;

import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyCategoryBo;
import com.info.service.ArticleService;
import com.info.service.CategoryService;
import com.info.service.HomeHeadlineService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.ArticleSearchDto;
import com.shy.common.enums.Constants;
import com.shy.common.util.ResponseUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("minaAdmin/${application.prefix}/news_events")
public class MinaNewsEventsController {

    @Resource
    private ArticleService articleService;
    @Autowired
    private HomeHeadlineService homeHeadlineService;
    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Object getList(@RequestShId Integer shId, ArticleSearchDto articleSearchDto) {
        // 租户取登录态，覆盖查询条件里的 shId
        articleSearchDto.setShId(shId);
        Map<String, Object> map = articleService.getListByTitle(articleSearchDto);
        return ResponseUtil.ok(map);
    }

    /**
     * @param id
     * @return
     * @desc 【风采】查看详情
     */
    @RequestMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        return ResponseUtil.ok(articleService.getDetail(shId, id, true, true, false, false));
    }

    /**
     * @return
     * @desc 删除
     */
    @PostMapping("/{id}/delete")
    public Object delete(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        int num = articleService.delete(shId, id);
        return ResponseUtil.ok("删除成功条数", num);
    }

    /**
     * @return
     * @desc 编辑
     */
    @PostMapping("/update")
    public Object update(@RequestShId Integer shId, @RequestBody XhyArticleBo article, HttpServletRequest request) {
        // 租户取登录态，覆盖请求体里的 shId
        article.setShId(shId);
        if (article.getId() == null) {
            return ResponseUtil.badArgument();
        }

        articleService.update(article, request, false);
        return ResponseUtil.ok();
    }

    // 下线
    @RequestMapping("/downline")
    public Object downline(@RequestShId Integer shId, Integer id) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        int num = articleService.online(shId, id, 0);
        return ResponseUtil.ok("下线成功", num);
    }

    // 上线
    @RequestMapping("/upline")
    public Object upline(@RequestShId Integer shId, Integer id) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        int num = articleService.online(shId, id, 1);

        if (0 == num) {
            return ResponseUtil.fail(401, "上线失败，数据补充完整");
        }

        return ResponseUtil.ok("上线成功", num);
    }

    // 置顶
    @RequestMapping("/{id}/ontop")
    public Object top(@PathVariable(value = "id") Integer id, Integer top, @RequestShId Integer shId) {
        if (id == null || top == null) {
            return ResponseUtil.badArgument();
        }

        int num = articleService.setIsTop(shId, top, id);
        return ResponseUtil.ok("置顶成功", num);
    }

    // 置顶
    @RequestMapping("/{id}/cancel_top")
    public Object cancelTop(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        if (id == null) {
            return ResponseUtil.badArgument();
        }

        int num = articleService.setIsTop(shId, 0, id);
        return ResponseUtil.ok("取消置顶成功", num);
    }

    /**
     * @param
     * @return
     * @desc 添加
     */
    @PostMapping("/add")
    public Object add(XhyArticleBo article, HttpServletRequest request) {
        return ResponseUtil.unSupport();
    }

    @RequestMapping("/category_list")
    @ResponseBody
    public Object getCategoryList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<XhyCategoryBo> list = categoryService.getCategoryByParentSn(shId, 13, 1, branchId, 1, null, Constants.PUBLISH_TERM_MNP);
        return ResponseUtil.ok(list);
    }


    // 直接上头条
    @PostMapping("/toHomeHeadline")
    public Object toHomeHeadline(String title, String linkId, @RequestShId Integer shId) {
        if (StringUtils.isEmpty(linkId) || StringUtils.isEmpty(title)) {
            return ResponseUtil.badArgument();
        }

        int num = homeHeadlineService.addHeadline(shId, linkId, title, 2);
        if (-1 == num) {
            return ResponseUtil.fail(-1, "此文章已上过头条");
        }
        return ResponseUtil.ok(num);
    }

}
