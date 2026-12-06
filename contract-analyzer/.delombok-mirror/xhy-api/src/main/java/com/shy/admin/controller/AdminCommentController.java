package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.CommentService;
import com.shy.db.service.WorksCommissionService;
import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/3/22
 */
@RestController
@RequestMapping("/admin/comment")
@Tag(name= "评论管理")
public class AdminCommentController {

    @Autowired
    private CommentService commentService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private WorksCommissionService worksCommissionService;

    @GetMapping("list")
    @Operation(summary = "评论列表")
    public Object list(@RequestShId Integer shId, @RequestParam Long subjectId, @RequestParam Integer type, @RequestParam(defaultValue = "1") Integer page,
                       @RequestParam(defaultValue = "6") Integer size) {
        Map<String, Object> map = commentService.getList(subjectId, type, null, page, size, shId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("onShow")
    @Operation(summary = "评论上下线")
    public Object onShow(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Integer onShow) {
        commentService.onShow(id, onShow, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("delete")
    @Operation(summary = "评论删除")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id) {
        commentService.delete(id, null, shId);

        return ResponseUtil.ok();
    }

    @GetMapping("albumComments")
    @Operation(summary = "相册评论列表")
    public Object albumComments(@RequestShId Integer shId, @RequestParam Integer albumId, @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = commentService.getAlbumComments(shId, albumId, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("showType")
    @Operation(summary = "评论展示配置")
    public Object commentShow(@RequestShId Integer shId) {
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
        return ResponseUtil.ok(config.getCommentType());
    }

    @GetMapping("auditList")
    @Operation(summary = "评论审核列表")
    public Object auditList(@RequestShId Integer shId, Boolean onShow, String keyword, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> auditList = commentService.getAuditList(shId, keyword, onShow, page, size);
        return ResponseUtil.ok(auditList);
    }

    /**
     * 查询主体详情
     *
     * @param shId      协会id
     * @param subjectId 主体id
     * @param type      主体类型
     */
    @GetMapping("getSubjectDetail")
    @Operation(summary="查询主体详情")
    public Object getSubjectDetail( @RequestShId Integer shId,
                                    @RequestParam Long subjectId,
                                    @RequestParam Integer type) {
        Map<String, Object> map = worksCommissionService.getFormDetail(shId, subjectId, type);
        return ResponseUtil.ok(map);
    }
}
