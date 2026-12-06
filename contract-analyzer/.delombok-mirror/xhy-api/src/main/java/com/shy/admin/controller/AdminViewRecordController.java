package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.ArticleInteractiveService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * @author lxl
 * @Description 浏览记录
 * @createTime 2023年11月16日 11:36:00
 */
@RequestMapping("/admin/views")
@RestController
public class AdminViewRecordController {

    @Autowired
    private ArticleInteractiveService articleInteractiveService;

    @GetMapping("list")
    @Operation(summary = "浏览记录列表",parameters = {
            @Parameter(name = "type", description = "1 新闻  2 相册 3 活动 4 企业展示 5 在线课程 6 作品投稿 7 课程视频 8文件库 9 供求  10 活动"),
            @Parameter(name = "excludeSignedUp", description = "活动(type=3)时：true 排除已报名用户（看板意向口径）"),
    })
    public Object list(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer type, @RequestParam Integer page,
                       @RequestParam Integer size,
                       @RequestParam(required = false) Boolean excludeSignedUp) {
        Map<String, Object> map = articleInteractiveService.getViewListWithPage(shId, subjectId, type, page, size, excludeSignedUp);
        return ResponseUtil.ok(map);
    }

}
