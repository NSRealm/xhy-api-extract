package com.shy.admin.controller;

import com.alibaba.fastjson.JSON;
import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.AcitivityTagDto;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.TkActivityTag;
import com.shy.db.service.ActivityTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/admin/activityTag")
public class AdminActivityTagController {

    @Resource
    private ActivityTagService activityTagService;

    @GetMapping("/list")
    @Operation(summary = "活动标签列表 type 1-活动标签 2-活动身份 3-赛事身份")
    public Object getTagList(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer type) {
        List<TkActivityTag> list = activityTagService.getList(shId, type);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/updateTagById")
    public Object updateTagById(@Validated(Valid.Update.class) TkActivityTag record, @RequestShId Integer shId) {
        // 表单绑定不走 RequestBodyAdvice，必须显式用登录租户覆盖
        record.setShId(shId);
        int result = activityTagService.updateActivityTagById(record, shId);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/addTag")
    public Object addTag(@Validated(Valid.Create.class) TkActivityTag record, @RequestShId Integer shId) {
        record.setShId(shId);
        int result = activityTagService.addTag(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/deleteTag")
    public Object deleteTag(@RequestShId Integer shId, @RequestParam Long id) {
        int result = activityTagService.deleteLogic(shId, id);
        return ResponseUtil.ok(result);
    }

    @Operation(summary="自动根据职务生成标签")
    @GetMapping("syncJob")
    public Object syncJob(@RequestShId Integer shId) {
        activityTagService.syncJob(shId);
        return ResponseUtil.ok(activityTagService.getList(shId, 2));
    }

    @Operation(summary = "标签排序保存")
    @PostMapping("saveTagSort")
    public Object saveTagSort(@RequestParam String tags, @RequestShId Integer shId) {
        List<TkActivityTag> list = JSON.parseArray(tags, TkActivityTag.class);
        list.forEach(tag -> tag.setShId(shId));
        activityTagService.saveTagSort(list, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchAddTags")
    @Operation(summary = "批量给主体添加标签")
    public Object batchAddTags(@RequestBody @Validated AcitivityTagDto acitivityTagDto) {
        activityTagService.batchAddTags(acitivityTagDto);
        return ResponseUtil.ok();
    }

    @PostMapping("batchDeleteTags")
    @Operation(summary = "批量删除主体标签")
    public Object batchDeleteTags(@RequestBody @Validated AcitivityTagDto acitivityTagDto) {
        activityTagService.batchDeleteTags(acitivityTagDto);
        return ResponseUtil.ok();
    }

    @GetMapping("getCommonTags")
    @Operation(summary = "批量获取公共标签信息", parameters = {
            @Parameter(name = "signUserIds", description = "报名用户ID")
    })
    public Object getCommonTags(@RequestShId Integer shId, @RequestParam List<Long> signUserIds) {
        return ResponseUtil.ok(activityTagService.getCommonTags(shId, signUserIds));
    }


}
