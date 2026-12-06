package com.shy.mms.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpArticleInteractive;
import com.shy.db.service.ArticleInteractiveService;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController
@RequestMapping("/mms/news_events")
public class MmsNewsEventsController {

    @Resource
    private ArticleInteractiveService articleInteractiveService;

    @PostMapping("/addInteractive")
    public Object addInteractive(@RequestParam Integer shId,
                                 @RequestParam Long articleId, @RequestParam(defaultValue = "1") Integer type,
                                 Integer duration, @RequestUser Long loginUserId) {
        ZpArticleInteractive record = new ZpArticleInteractive();
        record.setShId(shId);
        // 身份取登录主体：学习时间事件会写学员表，请求里的 userId 可被伪造成他人，不能信客户端
        record.setUserId(loginUserId);
        record.setType(type);
        record.setDuration(duration);
        record.setArticleId(articleId);
        articleInteractiveService.addInteractive(record);

        return ResponseUtil.ok(record.getId());
    }
}
