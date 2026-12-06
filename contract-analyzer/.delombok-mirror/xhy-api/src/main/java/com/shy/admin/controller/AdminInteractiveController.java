package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ArticleInteractiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/interactive")
public class AdminInteractiveController {

    @Autowired
    private ArticleInteractiveService articleInteractiveService;

    @PostMapping("/updateArticleViewDisplay")
    public Object updateArticleViewDisplay(@RequestParam Long id, @RequestShId Integer shId, @RequestParam Integer viewDisplay,
                                           @RequestParam(defaultValue = "1") Integer type) {
        articleInteractiveService.updateInteractiveDisplay(id, shId, viewDisplay, type, null);
        return ResponseUtil.ok();
    }

    @GetMapping("list")
    @Operation(summary = "浏览记录列表",parameters = {
            @Parameter(name = "type", description = "1 新闻  2 相册 3 活动 4 企业展示 5 在线课程 6 作品投稿 7 课程视频 8文件库 9 供求  10 活动"),
            @Parameter(name = "excludeSignedUp", description = "活动(type=3)时：true 排除已报名用户（看板意向口径）"),
    })
    public Object list(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer type, @RequestParam Integer page,
                       @RequestParam Integer size,
                       @RequestParam(required = false) Boolean excludeSignedUp) {
        return ResponseUtil.ok(articleInteractiveService.getViewListWithPage(shId, subjectId, type, page, size, excludeSignedUp));
    }

}
