package com.info.controller.mms;

import com.info.entity.bo.XhyArticleBo;
import com.info.entity.bo.XhyArticlePublishRecordBo;
import com.info.service.ArticlePublishRecordService;
import com.info.service.ArticleService;
import com.info.service.NewsTemplateService;
import com.shy.common.annotation.Idempotent;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("mms/${application.prefix}")
public class MmsArticleController {

    @Autowired
    private ArticleService articleService;
    @Autowired
    private ArticlePublishRecordService publishRecordService;
    @Autowired
    private NewsTemplateService newsTemplateService;

    /**
     * mms 根据 文章id查询 文章详情
     */
    @Operation(summary="根据文章id查询文章信息")
    @GetMapping("/{id}/detail")
    public Object getDetail(@RequestParam Integer shId,
                            @PathVariable(value = "id") Integer id) {
        return ResponseUtil.ok(articleService.getDetail(shId, id, true, true, true, false));
    }

    /**
     * 获取该用户发布的文章列表
     */
    @GetMapping("article/list")
    public Object getList( @RequestParam Integer shId,
                           @RequestParam Long userId,
                          @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(articleService.getArticleList(shId, userId, page, limit));
    }

    /**
     * 编辑文章
     */
    @PostMapping("article/update")
    public Object update(@RequestBody XhyArticleBo guide, HttpServletRequest request) {
        if (guide.getShId() == null || guide.getId() == null) {
            return ResponseUtil.badArgument();
        }

        articleService.update(guide, request, true);
        return ResponseUtil.ok();
    }

    /**
     * 添加文章
     */
    @PostMapping("article/add")
    @Idempotent
    public Object add(@RequestBody @Validated(Valid.Create.class) XhyArticleBo article, HttpServletRequest request) {
        int articleId = articleService.add(article, request, true);
        return ResponseUtil.ok(articleId);
    }

    @PostMapping("article/addArticleRecord")
    @Operation(summary = "添加文章发布记录")
    public Object addArticleRecord(@RequestBody XhyArticlePublishRecordBo record) {
        publishRecordService.addOrUpdatePublishRecord(record);
        return ResponseUtil.ok();
    }

    @GetMapping("article/templates")
    @Operation(summary = "模板列表",parameters = {
            @Parameter(name = "shId", description = "商会id"),
            @Parameter(name = "type", description = "新闻类型 1商会要闻 2公告通知 3招商资讯 4党建活动 5工作报告"),
    })
    public Object list(Integer shId, Integer type, Integer useType, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(newsTemplateService.findByShIdAndType(shId, type, useType, 1, page, size));
    }

}
