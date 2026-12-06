package com.declare.controller;

import com.declare.entity.bo.XhyProjectExpertScoreCategoryBo;
import com.declare.service.ProjectExpertScoreCategoryService;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import com.shy.common.annotation.RequestShId;

/**
 * 专家评审打分类别管理
 */
@RestController
@RequestMapping("/admin/declaration/expert/score/category")
@Tag(name = "【adminApi】项目申报-专家评审打分类别")
public class AdminExpertScoreCategoryController {

    @Resource
    private ProjectExpertScoreCategoryService scoreCategoryService;

    @PostMapping("/add")
    @Operation(summary = "新增专家评审打分类别")
    public ApiResult<Long> add(@RequestShId Integer shId, @RequestBody @Validated(Valid.Create.class) XhyProjectExpertScoreCategoryBo categoryBo) {
        // 打分类别归属协会以登录上下文为准
        categoryBo.setShId(shId);
        return ApiResult.ok(scoreCategoryService.save(categoryBo));
    }

    @PostMapping("/update")
    @Operation(summary = "更新专家评审打分类别")
    public ApiResult<Boolean> update(@RequestShId Integer shId, @RequestBody @Validated(Valid.Update.class) XhyProjectExpertScoreCategoryBo categoryBo) {
        // 更新时用登录协会覆盖请求体，服务层按 id+shId 校验归属
        categoryBo.setShId(shId);
        scoreCategoryService.update(categoryBo);
        return ApiResult.ok();
    }

    @PostMapping("/delete")
    @Operation(summary = "删除专家评审打分类别")
    public ApiResult<Boolean> delete(@RequestShId Integer shId, @RequestParam Long categoryId) {
        return ApiResult.ok(scoreCategoryService.removeById(shId, categoryId));
    }

    @GetMapping("/list")
    @Operation(summary = "申报专家评审类别列表")
    public ApiResult<List<XhyProjectExpertScoreCategoryBo>> list(@RequestShId Integer shId, @RequestParam Long declarationId,
                                                                 @RequestParam Long nodeId, Long projectTypeId) {
        return ApiResult.ok(scoreCategoryService.list(shId, declarationId, projectTypeId, nodeId));
    }

    @GetMapping("/allCategory")
    @Operation(summary = "申报专家评审类别列表")
    public ApiResult<List<XhyProjectExpertScoreCategoryBo>> allCategory(@RequestShId Integer shId, @RequestParam Long declarationId) {
        return ApiResult.ok(scoreCategoryService.list(shId, declarationId, null, null));
    }

    @PostMapping("/move")
    @Operation(summary = "模块排序")
    public ApiResult<Boolean> move(@RequestShId Integer shId, @RequestParam Long id,@RequestParam Integer sortOrder) {
        scoreCategoryService.move(shId, id, sortOrder);
        return ApiResult.ok();
    }
}

