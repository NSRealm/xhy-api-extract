package com.shy.minaAdmin.controller;

import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpComment;
import com.shy.db.service.CommentService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/minaAdmin/comment")
public class MinaCommentController {

    @Autowired
    private CommentService commentService;

    /**
     * 显示评论
     *
     * @param id     评论id
     * @param onShow 小程序端是否展示
     */
    @PostMapping("onShow")
    public Object onShow(@RequestParam Long id, @RequestParam Integer onShow) {
        commentService.onShow(id, onShow);
        return ResponseUtil.ok();
    }

    /**
     * 删除评论
     *
     * @param id 评论id
     */
    @PostMapping("delete")
    public Object delete(@RequestParam Long id) {
        commentService.delete(id, null);

        return ResponseUtil.ok();
    }

    /**
     * 获取待审核评论列表
     *
     * @param shId 商会id
     * @param page 页码
     * @param size 页面大小
     */
    @GetMapping("auditList")
    public Object auditList( @RequestParam Integer shId,
                            @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> auditList = commentService.getAuditList(shId, null, null, page, size);
        return ResponseUtil.ok(auditList);
    }

    /**
     * 根据评论id 查询评论详情
     *
     * @param id 评论id
     */
    @GetMapping("commentDetail")
    public Object commentDetail( @RequestParam Long id) {
        ZpComment comment = commentService.getCommentDetail(id);
        return ResponseUtil.ok(comment);
    }
}
