package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.dto.SubjectTagDto;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyTag;
import com.shy.db.entity.XhyTagGroup;
import com.shy.db.entity.XhyTagSubject;
import com.shy.db.service.TagService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;

import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 标签api
 * @author lxl
 * @since 3.0.9
 */
@RestController
@RequestMapping("/admin/tag/")
@Tag(name = "标签api")
public class AdminTagController {

    @Autowired
    private TagService tagService;

    @Operation(summary = "获取标签分组，带组内标签信息",parameters = {
            @Parameter(name = "shId", description = "商会id"),
            @Parameter(name = "page", description = "分页起始页"),
            @Parameter(name = "size", description = "分页页数，查询全部时置为0")
    })
    @GetMapping("groupList")
    public Object groupList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> map = tagService.groupList(shId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("addGroup")
    @Operation(summary = "添加标签组")
    public Object addGroup(@RequestBody @Validated(Valid.Create.class) XhyTagGroup record) {
        tagService.addGroup(record);
        return ResponseUtil.ok();
    }

    @PostMapping("updateGroup")
    @Operation(summary = "编辑标签组")
    public Object updateGroup(@RequestBody @Validated(Valid.Update.class) XhyTagGroup record) {
        tagService.updateGroup(record);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteGroup")
    @Operation(summary = "删除标签组")
    public Object deleteOne(@RequestParam Integer groupId, @RequestShId Integer shId) {
        tagService.deleteGroup(groupId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("moveGroup")
    @Operation(summary = "调整分组排序")
    public Object moveGroup(@RequestShId Integer shId, @RequestParam Integer groupId, @RequestParam Integer sortOrder) {
        tagService.moveGroup(shId, groupId, sortOrder);
        return ResponseUtil.ok();
    }

    @PostMapping("addTag")
    @Operation(summary = "添加标签")
    public Object addTag(@RequestBody @Validated(Valid.Create.class) XhyTag tag){
        tagService.addTag(tag);
        return ResponseUtil.ok();
    }

    @PostMapping("updateTag")
    @Operation(summary = "编辑标签")
    public Object updateTag(@RequestBody @Validated(Valid.Update.class) XhyTag tag){
        tagService.updateTag(tag);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteTag")
    @Operation(summary = "删除标签")
    public Object deleteTag(@RequestParam Integer tagId, @RequestShId Integer shId){
        tagService.deleteTag(tagId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("addSubjectTag")
    @Operation(summary = "给主体添加标签,subjectType 1会员 2单位 3个人")
    public Object addSubjectTag(@RequestBody @Validated XhyTagSubject tagSubject) {
        tagService.addSubjectTag(tagSubject);
        return ResponseUtil.ok();
    }

    @PostMapping("batchAddSubjectTags")
    @Operation(summary = "批量给主体添加标签,subjectType 1会员 2单位 3个人")
    public Object batchAddSubjectTags(@RequestBody @Validated SubjectTagDto subjectTagDto) {
        tagService.batchAddSubjectTags(subjectTagDto);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteSubjectTag")
    @Operation(summary = "删除主体标签")
    public Object deleteSubjectTag(@RequestParam Long tsId, @RequestShId Integer shId) {
        tagService.deleteSubjectTag(tsId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchDeleteSubjectTags")
    @Operation(summary = "批量删除主体标签")
    public Object batchDeleteSubjectTags(@RequestBody @Validated SubjectTagDto subjectTagDto) {
        tagService.batchDeleteSubjectTags(subjectTagDto);
        return ResponseUtil.ok();
    }

    @GetMapping("getSubjectTags")
    @Operation(summary = "获取主体标签信息",parameters = {
            @Parameter(name = "subjectId", description = "主体id，memberId/userId/companyId"),
            @Parameter(name = "subjectType", description = "主体类型 1 会员 2 单位 3 个人")
    })
    public Object getSubjectTags(@RequestParam Long subjectId, @RequestParam Integer subjectType,
                                 @RequestShId Integer shId) {
        List<XhyTagSubject> tagInfos = tagService.getTagInfos(subjectId, subjectType, shId);
        return ResponseUtil.ok(tagInfos);
    }

    @GetMapping("batchGetSubjectTags")
    @Operation(summary = "批量获取主体标签信息",parameters = {
            @Parameter(name = "subjectIds", description = "主体id，memberId/userId/companyId"),
            @Parameter(name = "subjectType", description = "主体类型 1 会员 2 单位 3 个人")
    })
    public Object batchGetSubjectTags(@RequestShId Integer shId, @RequestParam List<Long> subjectIds, @RequestParam Integer subjectType) {
        return ResponseUtil.ok(tagService.batchGetSubjectTags(shId, subjectIds, subjectType));
    }

}
