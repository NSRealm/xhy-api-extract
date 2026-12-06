package com.shy.admin.controller;

import com.shy.common.annotation.RequestShId;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.Valid;
import com.shy.db.entity.XhyForumCategory;
import com.shy.db.service.ForumCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 板块分类控制器
 * 提供板块分类相关的RESTful API
 *
 * @author shy
 * @since 2024-04-29
 */
@Tag(name = "论坛板块分类管理", description = "提供板块分类的增删改查接口")
@RestController
@RequestMapping("/admin/forum/category")
public class AdminForumCategoryController {

    @Autowired
    private ForumCategoryService forumCategoryService;

    /**
     * 获取所有板块分类
     *
     * @param shId 协会ID
     * @return 板块分类列表
     */
    @Operation(summary = "获取所有板块分类", description = "获取当前登录协会下所有未被删除的板块分类列表")
    @GetMapping("/list")
    public ApiResult<List<XhyForumCategory>> getAllCategories(@RequestShId Integer shId) {
        return ApiResult.ok(forumCategoryService.getAllCategories(shId));
    }

    /**
     * 根据ID获取板块分类
     *
     * @param id 板块ID
     * @param shId 协会ID
     * @return 板块分类信息
     */
    @Operation(summary = "获取板块分类详情", description = "根据板块ID获取当前登录协会的板块分类详细信息")
    @Parameter(name = "id", description = "板块ID", required = true)
    @GetMapping("/detail")
    public ApiResult<XhyForumCategory> getCategoryById(@RequestParam Long id, @RequestShId Integer shId) {
        XhyForumCategory xhyForumCategory = forumCategoryService.getCategoryById(id, shId);
        return xhyForumCategory != null ? ApiResult.ok(xhyForumCategory) : ApiResult.fail(404, "板块不存在");
    }

    /**
     * 创建板块分类
     *
     * @param xhyForumCategory 板块分类信息
     * @return 响应结果
     */
    @Operation(summary = "创建板块分类", description = "创建新的板块分类")
    @PostMapping("/create")
    public ApiResult<Void> createCategory(@RequestBody @Validated(Valid.Create.class) XhyForumCategory xhyForumCategory) {
        forumCategoryService.createCategory(xhyForumCategory);
        return ApiResult.ok();
    }

    /**
     * 更新板块分类
     *
     * @param xhyForumCategory 板块分类信息
     * @return 响应结果
     */
    @Operation(summary = "更新板块分类", description = "根据板块ID更新板块分类信息")
    @PostMapping("/update")
    public ApiResult<Void> updateCategory(@RequestBody @Validated(Valid.Update.class) XhyForumCategory xhyForumCategory) {
        forumCategoryService.updateCategory(xhyForumCategory);
        return ApiResult.ok();
    }

    /**
     * 删除板块分类
     *
     * @param id 板块ID
     * @return 响应结果
     */
    @Operation(summary = "删除板块分类", description = "根据板块ID删除当前登录协会的板块分类（软删除）")
    @Parameter(name = "id", description = "板块ID", required = true)
    @GetMapping("/delete")
    public ApiResult<Void> deleteCategory(@RequestParam Long id, @RequestShId Integer shId) {
        forumCategoryService.deleteCategory(id, shId);
        return ApiResult.ok();
    }

}
