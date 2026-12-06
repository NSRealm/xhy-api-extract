package com.shy.wx.controller;

import com.shy.common.entity.ApiResult;
import com.shy.db.entity.XhyForumCategory;
import com.shy.db.service.ForumCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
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
@RequestMapping("${minaCp.name}/wx/forum/category")
public class WxForumCategoryController {

    @Autowired
    private ForumCategoryService forumCategoryService;

    /**
     * 获取所有板块分类
     *
     * @param shId 协会ID
     * @return 板块分类列表
     */
    @Operation(summary = "获取所有板块分类", description = "获取指定协会下所有未被删除的板块分类列表")
    @Parameter(name = "shId", description = "协会ID", required = true)
    @GetMapping("/list")
    public ApiResult<List<XhyForumCategory>> getAllCategories(@RequestParam Integer shId) {
        return ApiResult.ok(forumCategoryService.getAllCategories(shId));
    }

    /**
     * 根据ID获取板块分类
     *
     * @param id 板块ID
     * @param shId 协会ID
     * @return 板块分类信息
     */
    @Operation(summary = "获取板块分类详情", description = "根据板块ID获取板块分类的详细信息")
    @Parameter(name = "id", description = "板块ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @GetMapping("/detail")
    public ApiResult<XhyForumCategory> getCategoryById(@RequestParam Long id, @RequestParam Integer shId) {
        XhyForumCategory xhyForumCategory = forumCategoryService.getCategoryById(id, shId);
        return xhyForumCategory != null ? ApiResult.ok(xhyForumCategory) : ApiResult.fail(404, "板块不存在");
    }


}
