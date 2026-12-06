package com.shy.admin.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import com.shy.common.exception.BizException;
import com.shy.common.util.Valid;
import com.shy.db.dto.XhyForumTopicPostDto;
import com.shy.db.entity.XhyForumTopicPost;
import com.shy.db.service.ForumTopicPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

/**
 * 主题帖控制器
 * 提供主题帖相关的RESTful API
 *
 * @author shy
 * @since 2024-04-29
 */
@Tag(name = "论坛主题帖管理", description = "提供主题帖的增删改查和点赞相关接口")
@RestController
@RequestMapping("/admin/forum/topic")
public class AdminForumTopicPostController {

    @Autowired
    private ForumTopicPostService forumTopicPostService;

    /**
     * 根据板块ID获取主题帖列表（分页）
     *
     * @param categoryId 板块ID
     * @param shId 协会ID
     * @param pageNum 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页主题帖列表
     */
    @Operation(summary = "根据板块获取主题帖", description = "分页获取指定板块下的主题帖列表")
    @Parameter(name = "categoryId", description = "板块ID")
    @Parameter(name = "shId", description = "协会ID")
    @Parameter(name = "pageNum", description = "页码，默认1")
    @Parameter(name = "pageSize", description = "每页大小，默认10")
    @Parameter(name = "userId", description = "用户ID")
    @GetMapping("/list")
    public ApiResult<PageInfo<XhyForumTopicPostDto>> getTopicPostsByCategory(
            @RequestParam(required = false) Long categoryId,
            @RequestShId Integer shId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestUser(value = false) Long userId) {
        return ApiResult.ok(forumTopicPostService.getTopicPostsByCategory(categoryId, shId, pageNum, pageSize, userId));
    }

    /**
     * 获取主题帖详情
     *
     * @param id 主题帖ID
     * @return 主题帖详情
     */
    @Operation(summary = "获取主题帖详情", description = "根据ID获取主题帖详细信息")
    @Parameter(name = "id", description = "主题帖ID")
    @GetMapping("/detail")
    public ApiResult<XhyForumTopicPost> getTopicPost(@RequestParam Long id, @RequestShId Integer shId) {
        return ApiResult.ok(forumTopicPostService.getTopicPostById(id, shId));
    }

    /**
     * 创建主题帖
     *
     * @param xhyForumTopicPost 主题帖信息
     * @return 创建结果
     */
    @Operation(summary = "创建主题帖", description = "创建新的主题帖")
    @PostMapping("/create")
    public ApiResult<Void> createTopicPost(@RequestBody @Validated(Valid.Create.class) XhyForumTopicPost xhyForumTopicPost) {
        forumTopicPostService.createTopicPost(xhyForumTopicPost);
        return ApiResult.ok();
    }

    /**
     * 更新主题帖
     *
     * @param xhyForumTopicPost 主题帖信息
     * @param principal 用户ID
     * @return 更新结果
     */
    @Operation(summary = "更新主题帖", description = "更新现有主题帖信息")
    @Parameter(name = "userId", description = "用户ID")
    @PostMapping("/update")
    public ApiResult<Void> updateTopicPost(
            @RequestBody @Validated(Valid.Update.class) XhyForumTopicPost xhyForumTopicPost,
            @LoginInfo XhyPrincipal principal,
            @RequestShId Integer shId) {
        // 管理端修改主题帖时按登录租户校验归属，避免仅凭 id 修改其他协会的数据
        xhyForumTopicPost.setShId(shId);
        XhyForumTopicPost existingPost = forumTopicPostService.getTopicPostById(xhyForumTopicPost.getId(), shId);
        if (existingPost == null) {
            return ApiResult.fail(404, "主题帖不存在");
        }

        // 检查权限：只有创建者或管理员可以修改
        if (!Objects.equals(existingPost.getUserId(), principal.getUserId()) && principal.getIsAdmin()==0) {
            throw new BizException("无权限修改此主题帖");
        }

        forumTopicPostService.updateTopicPost(xhyForumTopicPost);
        return ApiResult.ok();
    }

    /**
     * 删除主题帖
     *
     * @param id 主题帖ID
     * @param principal 用户ID
     * @return 删除结果
     */
    @Operation(summary = "删除主题帖", description = "删除指定的主题帖")
    @Parameter(name = "id", description = "主题帖ID")
    @Parameter(name = "userId", description = "用户ID")
    @Parameter(name = "shId", description = "协会ID")
    @GetMapping("/delete")
    public ApiResult<Void> deleteTopicPost(
            @RequestParam Long id,
            @LoginInfo XhyPrincipal principal,
            @RequestShId Integer shId) {
        // 管理端删除主题帖时按登录租户校验归属，避免跨租户删除
        XhyForumTopicPost existingPost = forumTopicPostService.getTopicPostById(id, shId);
        if (existingPost == null) {
            return ApiResult.fail(404, "主题帖不存在");
        }

        // 检查权限：只有创建者或管理员可以删除
        if (!Objects.equals(existingPost.getUserId(), principal.getUserId()) && principal.getIsAdmin()==0) {
            throw new BizException("无权限删除此主题帖");
        }

        forumTopicPostService.deleteTopicPost(id, shId);
        return ApiResult.ok();
    }

    /**
     * 点赞主题帖
     *
     * @param id 主题帖ID
     * @param userId 用户ID
     * @param shId 协会ID
     * @return 点赞结果
     */
    @Operation(summary = "点赞主题帖", description = "对指定主题帖进行点赞")
    @Parameter(name = "id", description = "主题帖ID")
    @Parameter(name = "userId", description = "用户ID")
    @Parameter(name = "shId", description = "协会ID")
    @GetMapping("/like")
    public ApiResult<Boolean> likeTopic(
            @RequestParam Long id,
            @RequestUser Long userId,
            @RequestShId Integer shId) {
        return ApiResult.ok(forumTopicPostService.likeTopic(userId, id, shId));
    }

    /**
     * 取消点赞主题帖
     *
     * @param id 主题帖ID
     * @param userId 用户ID
     * @param shId 协会ID
     * @return 取消点赞结果
     */
    @Operation(summary = "取消点赞主题帖", description = "取消对指定主题帖的点赞")
    @Parameter(name = "id", description = "主题帖ID")
    @Parameter(name = "userId", description = "用户ID")
    @Parameter(name = "shId", description = "协会ID")
    @GetMapping("/unlike")
    public ApiResult<Boolean> unlikeTopic(
            @RequestParam Long id,
            @RequestUser Long userId,
            @RequestShId Integer shId) {
        return ApiResult.ok(forumTopicPostService.unlikeTopic(userId, id, shId));
    }

    /**
     * 置顶主题帖
     *
     * @param id 主题帖ID
     * @param shId 协会ID
     * @return 置顶结果
     */
    @Operation(summary = "置顶主题帖", description = "将指定主题帖置顶")
    @Parameter(name = "id", description = "主题帖ID")
    @Parameter(name = "shId", description = "协会ID")
    @GetMapping("/top")
    public ApiResult<XhyForumTopicPost> topTopic(
            @RequestParam Long id,
            @RequestShId Integer shId) {
        try {
            XhyForumTopicPost topicPost = forumTopicPostService.topTopic(id, shId);
            return ApiResult.ok(topicPost);
        } catch (Exception e) {
            return ApiResult.fail(-1, e.getMessage());
        }
    }

    /**
     * 取消置顶主题帖
     *
     * @param id 主题帖ID
     * @param shId 协会ID
     * @return 取消置顶结果
     */
    @Operation(summary = "取消置顶主题帖", description = "取消指定主题帖的置顶")
    @Parameter(name = "id", description = "主题帖ID")
    @Parameter(name = "shId", description = "协会ID")
    @GetMapping("/untop")
    public ApiResult<XhyForumTopicPost> untopTopic(
            @RequestParam Long id,
            @RequestShId Integer shId) {
        try {
            XhyForumTopicPost topicPost = forumTopicPostService.untopTopic(id, shId);
            return ApiResult.ok(topicPost);
        } catch (Exception e) {
            return ApiResult.fail(-1, e.getMessage());
        }
    }

}
