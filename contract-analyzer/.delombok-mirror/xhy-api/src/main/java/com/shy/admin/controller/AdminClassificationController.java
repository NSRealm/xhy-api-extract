package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.ClassificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 分类api
 * @author liujinhua
 * @since 2.7.4
 */
@RestController
@RequestMapping("/admin/classification/")
@Tag(name = "分类管理")
public class AdminClassificationController {

    @Autowired
    private ClassificationService classificationService;


    @Operation(summary = "获取分类标签", parameters = {
            @Parameter(name = "shId", description = "协会id"),
            @Parameter(name = "page", description = "分页起始页"),
            @Parameter(name = "type", description = "标签类型 @see ClassificationTypeEnum"),
            @Parameter(name = "size", description = "分页页数，查询全部时置为0")
    })
    @GetMapping("getList")
    public Object getList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size, @RequestParam Integer type, @RequestParam(defaultValue = "0") Integer parentId,
                          String sortField, String sortType) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, type, parentId, page, size, sortField, sortType);
        return ResponseUtil.ok(map);
    }

    @PostMapping("addOne")
    @Operation(summary = "添加分类标签")
    public Object addOne(@Validated(Valid.Create.class) XhyClassification record, @RequestShId Integer shId) {
        // 分类归属只认登录租户，忽略表单传入的 shId
        record.setShId(shId);
        classificationService.addOne(record);
        return ResponseUtil.ok();
    }

    @PostMapping("updateOne")
    @Operation(summary = "修改分类标签")
    public Object updateOne(@Validated(Valid.Update.class) XhyClassification record, @RequestShId Integer shId) {
        classificationService.updateOne(record, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteOne")
    @Operation(summary = "删除分类标签")
    public Object deleteOne(@RequestParam Integer id, @RequestShId Integer shId) {
        classificationService.logicDeleteOne(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("move")
    @Operation(summary = "上移下移")
    public Object move(@RequestParam Integer id, @RequestParam Integer sortOrder, @RequestShId Integer shId) {
        classificationService.moveUpOrDown(id, sortOrder, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateShowState")
    @Operation(summary = "修改是否展示状态")
    public Object updateShowState(@RequestBody List<XhyClassification> tagList, @RequestShId Integer shId) {
        classificationService.batchUpdate(tagList, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("sortByWord")
    @Operation(summary = "根据分类名排序")
    public Object sortByWord(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer type) {
        classificationService.sortByWord(shId, type);
        return ResponseUtil.ok();
    }

    @PostMapping("isShow")
    @Operation(summary = "切换标签是否显示")
    public Object updateIsShowStatus(@RequestParam Integer id, @RequestParam(defaultValue = "true") Boolean isShow, @RequestShId Integer shId) {
        classificationService.updateIsShowStatus(id, isShow, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/getClassificationDataSource")
    @Operation(summary = "数据源选择分类")
    public Object getClassificationDataSource(@RequestShId Integer shId, @RequestParam Integer type) {
        return ResponseUtil.ok(classificationService.getClassificationDataSource(shId, type, 0));
    }

    @GetMapping("tagTree")
    @Operation(summary = "获取分类树（一级+二级）", parameters = {
            @Parameter(name = "shId", description = "协会id"),
            @Parameter(name = "type", description = "标签类型 @see ClassificationTypeEnum")
    })
    public Object tagTree(@RequestShId Integer shId, @RequestParam Integer type) {
        return ResponseUtil.ok(classificationService.getTagTree(shId, type));
    }

}
