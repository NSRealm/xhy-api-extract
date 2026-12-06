package com.info.controller.superAdmin;

import com.info.entity.bo.XhyArticleBo;
import com.info.service.ArticleService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.dto.ArticleSearchDto;
import com.shy.common.util.ResponseUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/6/8
 */
@RestController
@RequestMapping("superAdmin/${application.prefix}/article")
public class SuperArticleController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(SuperArticleController.class);
    @Autowired
    private ArticleService articleService;

    @GetMapping("/listByCategorySn")
    public Object getList(ArticleSearchDto articleSearchDto) {
        Map<String, Object> map = articleService.getListByTitle(articleSearchDto);
        return ResponseUtil.ok(map);
    }

    @GetMapping("{id}/detail")
    public Object detail(@PathVariable Integer id) {
        return ResponseUtil.ok(articleService.getDetail(0, id, true, true, false, false));
    }

    @PostMapping("/{id}/delete")
    public Object delete(@PathVariable("id") Integer id) {
        int num = articleService.delete(null, id);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/update")
    public Object update(@RequestBody XhyArticleBo news, HttpServletRequest request) {
        if (news.getId() == null) {
            return ResponseUtil.badArgument();
        }
        articleService.update(news, request, false);
        return ResponseUtil.ok();
    }

    @PostMapping("/online")
    public Object online(Integer shId, @RequestParam Integer id, @RequestParam Integer publishStatus) {
        int num = articleService.online(shId, id, publishStatus);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/{id}/onTop")
    public Object top(@PathVariable("id") Integer id, @RequestParam Integer top) {
        int num = articleService.setIsTop(top, id);
        return ResponseUtil.ok(num);
    }

    @PostMapping("/add")
    @Idempotent
    public Object add(@RequestBody XhyArticleBo article, HttpServletRequest request) {
        if (article.getShId() == null || article.getCategoryIds() == null) {
            return ResponseUtil.badArgument();
        }
        int id = articleService.add(article, request, false);
        return ResponseUtil.ok(id);
    }
}
