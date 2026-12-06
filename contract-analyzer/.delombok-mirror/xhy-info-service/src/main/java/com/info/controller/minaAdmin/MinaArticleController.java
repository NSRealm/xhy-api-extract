package com.info.controller.minaAdmin;

import com.info.service.ArticleService;
import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("minaAdmin/${application.prefix}/article")
@Tag(name= "移动管理文章api")
public class MinaArticleController {

    @Autowired
    private ArticleService articleService;

    @Operation(summary="根据文章id查询文章信息")
    @GetMapping("/{id}/detail")
    public Object getDetail(@PathVariable(value = "id") Integer id, @RequestShId Integer shId) {
        return ResponseUtil.ok(articleService.getDetail(shId, id, true, true, true, false));
    }
}
