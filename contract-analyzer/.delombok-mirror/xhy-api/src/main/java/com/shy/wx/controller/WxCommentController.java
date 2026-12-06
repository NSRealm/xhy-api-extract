package com.shy.wx.controller;

import com.shy.common.annotation.*;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.ZpComment;
import com.shy.db.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/22
 */
@RestController
@RequestMapping("${minaCp.name}/comment")
public class WxCommentController {

    @Autowired
    private CommentService commentService;

    @GetMapping("list")
    @DesensitizationData
    public Object list(@RequestParam Long subjectId, @RequestParam Integer type, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "6") Integer size) {
        Map<String, Object> map = commentService.getList(subjectId, type, 1, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("create")
    @Idempotent
    @NeedSecCheck
    public Object create(@RequestBody @Validated ZpComment comment, @LoginInfo XhyPrincipal principal) {
        commentService.create(comment, principal);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    public Object delete(@RequestParam Long id, @RequestUser Long requestUser) {
        commentService.delete(id, requestUser);
        return ResponseUtil.ok();
    }
}
