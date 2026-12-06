package com.shy.admin.controller;

import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.entity.ApiResult;
import com.shy.common.util.Valid;
import com.shy.db.dto.XhyForumReplyPostDto;
import com.shy.db.entity.XhyForumReplyPost;
import com.shy.db.entity.XhyForumTopicPost;
import com.shy.db.service.ForumReplyPostService;
import com.shy.db.service.ForumTopicPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.Max;
import java.util.List;


/**
 * 回帖控制器
 * 处理回帖相关的请求
 *
 * @author shy
 * @since 2024-04-29
 */
@Tag(name = "论坛回帖管理", description = "提供回帖的增删改查和点赞相关接口")
@RestController
@RequestMapping("/admin/forum/reply")
@Validated
public class AdminForumReplyPostController {
    @Autowired
    private ForumReplyPostService forumReplyPostService;

    @Autowired
    private ForumTopicPostService forumTopicPostService;

    /**
     * 获取主题帖下的回帖列表
     *
     * @param topicId 主题帖ID
     * @param shId 协会ID
     * @return 回帖列表
     */
    @Operation(summary = "获取主题帖回帖列表", description = "获取指定主题帖下的所有回帖")
    @Parameter(name = "topicId", description = "主题帖ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @Parameter(name = "userId", description = "用户ID")
    @Parameter(name = "pageNum", description = "页码，默认1")
    @Parameter(name = "pageSize", description = "每页大小，默认10")
    @GetMapping("/list")
    public ApiResult<PageInfo<XhyForumReplyPostDto>> getRepliesByTopicId(
            @RequestParam Long topicId,
            @RequestShId Integer shId,
            @RequestUser(value = false) Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResult.ok(forumReplyPostService.getRepliesByTopicId(topicId, shId, userId, pageNum, pageSize));
    }

    /**
     * 获取点赞最多的热门回复
     *
     * @param topicId 主题帖ID
     * @param shId 协会ID
     * @return 回帖列表
     */
    @Operation(summary = "获取点赞最多的热门回复", description = "获取指定主题帖下的点赞最多的热门回复")
    @Parameter(name = "topicId", description = "主题帖ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @Parameter(name = "userId", description = "用户ID")
    @Parameter(name = "limit", description = "获取多少条热门回复，默认3")
    @GetMapping("/hotList")
    public ApiResult<List<XhyForumReplyPostDto>> getHotReplies(
            @RequestParam Long topicId,
            @RequestShId Integer shId,
            @RequestUser(value = false) Long userId,
            @RequestParam(defaultValue = "3") @Max(value = 20, message = "超过最大条数") int limit) {
        return ApiResult.ok(forumReplyPostService.getHotReplies(topicId, shId, userId, limit));
    }

    /**
     * 获取回帖详情
     *
     * @param id 回帖ID
     * @return 回帖详情
     */
    @Operation(summary = "获取回帖详情", description = "根据回帖ID获取详细信息")
    @Parameter(name = "id", description = "回帖ID", required = true)
    @GetMapping("/detail")
    public ApiResult<XhyForumReplyPost> getReplyById(@RequestParam Long id, @RequestShId Integer shId) {
        return ApiResult.ok(forumReplyPostService.getReplyById(id, shId));
    }

    /**
     * 创建回帖
     *
     * @param xhyForumReplyPost 回帖信息
     * @return 创建的回帖
     */
    @Operation(summary = "创建回帖", description = "创建新的回帖")
    @Parameter(name = "shId", description = "协会ID", required = true)
    @PostMapping("/create")
    public ApiResult<XhyForumReplyPost> createReply(
            @RequestBody @Validated(Valid.Create.class) XhyForumReplyPost xhyForumReplyPost) {
        return ApiResult.ok(forumReplyPostService.createReply(xhyForumReplyPost));
    }

    /**
     * 更新回帖
     *
     * @param xhyForumReplyPost 回帖信息
     * @param principal 用户ID
     * @return 更新后的回帖
     */
    @Operation(summary = "更新回帖", description = "根据回帖ID更新回帖信息")
    @Parameter(name = "userId", description = "用户ID", required = true)
    @PostMapping("/update")
    public ApiResult<XhyForumReplyPost> updateReply(
            @RequestBody @Validated(Valid.Update.class) XhyForumReplyPost xhyForumReplyPost,
            @LoginInfo XhyPrincipal principal,
            @RequestShId Integer shId) {
        // 管理端修改回帖时按登录租户校验归属，避免仅凭 id 修改其他协会的数据
        xhyForumReplyPost.setShId(shId);
        XhyForumReplyPost existingReply = forumReplyPostService.getReplyById(xhyForumReplyPost.getId(), shId);
        if (existingReply == null) {
            return ApiResult.fail(404, "回帖不存在");
        }
        forumReplyPostService.checkDataAuth(principal, existingReply);


        return ApiResult.ok(forumReplyPostService.updateReply(xhyForumReplyPost));
    }

    /**
     * 删除回帖
     *
     * @param id 回帖ID
     * @param principal 用户ID
     * @return 删除结果
     */
    @Operation(summary = "删除回帖", description = "根据回帖ID删除回帖（软删除）")
    @Parameter(name = "id", description = "回帖ID", required = true)
    @Parameter(name = "userId", description = "用户ID", required = true)
    @GetMapping("/delete")
    public ApiResult<Void> deleteReply(
            @RequestParam Long id,
            @LoginInfo XhyPrincipal principal,
            @RequestShId Integer shId) {
        // 管理端删除回帖时按登录租户校验归属，避免跨租户删除
        XhyForumReplyPost existingReply = forumReplyPostService.getReplyById(id, shId);
        if (existingReply == null) {
            return ApiResult.fail(404, "回帖不存在");
        }
        forumReplyPostService.checkDataAuth(principal, existingReply);


        forumReplyPostService.deleteReply(id, shId);
        return ApiResult.ok();
    }

    /**
     * 点赞回帖
     *
     * @param id 回帖ID
     * @param userId 用户ID
     * @param shId 协会ID
     * @return 点赞后的回帖
     */
    @Operation(summary = "点赞回帖", description = "用户对回帖进行点赞")
    @Parameter(name = "id", description = "回帖ID", required = true)
    @Parameter(name = "userId", description = "用户ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @GetMapping("/like")
    public ApiResult<Boolean> likeReply(
            @RequestParam Long id,
            @RequestUser Long userId,
            @RequestShId Integer shId) {
        return ApiResult.ok(forumReplyPostService.likeReply(id, userId, shId));
    }

    /**
     * 取消点赞回帖
     *
     * @param id 回帖ID
     * @param userId 用户ID
     * @param shId 协会ID
     * @return 取消点赞后的回帖
     */
    @Operation(summary = "取消点赞回帖", description = "用户取消对回帖的点赞")
    @Parameter(name = "id", description = "回帖ID", required = true)
    @Parameter(name = "userId", description = "用户ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @GetMapping("/unlike")
    public ApiResult<Boolean> unlikeReply(
            @RequestParam Long id,
            @RequestUser Long userId,
            @RequestShId Integer shId) {
        return ApiResult.ok(forumReplyPostService.unlikeReply(id, userId, shId));
    }

    /**
     * 置顶回帖
     *
     * @param id 回帖ID
     * @param principal 用户ID
     * @param shId 协会ID
     * @return 置顶结果
     */
    @Operation(summary = "置顶回帖", description = "将指定回帖置顶")
    @Parameter(name = "id", description = "回帖ID", required = true)
    @Parameter(name = "userId", description = "用户ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @GetMapping("/top")
    public ApiResult<XhyForumReplyPost> topReply(
            @RequestParam Long id,
            @LoginInfo XhyPrincipal principal,
            @RequestShId Integer shId) {
        // 获取回帖信息时按登录租户校验归属
        XhyForumReplyPost existingReply = forumReplyPostService.getReplyById(id, shId);
        if (existingReply == null) {
            return ApiResult.fail(404, "回帖不存在");
        }

        // 获取主题帖信息时同样按登录租户校验
        XhyForumTopicPost topicPost = forumTopicPostService.getTopicPostById(existingReply.getTopicId(), shId);
        forumTopicPostService.checkDataAuth(principal, topicPost);

        try {
            return ApiResult.ok(forumReplyPostService.topReply(id, shId));
        } catch (Exception e) {
            return ApiResult.fail(-1, e.getMessage());
        }
    }

    /**
     * 取消置顶回帖
     *
     * @param id 回帖ID
     * @param principal 用户ID
     * @param shId 协会ID
     * @return 取消置顶结果
     */
    @Operation(summary = "取消置顶回帖", description = "取消指定回帖的置顶")
    @Parameter(name = "id", description = "回帖ID", required = true)
    @Parameter(name = "userId", description = "用户ID", required = true)
    @Parameter(name = "shId", description = "协会ID", required = true)
    @GetMapping("/untop")
    public ApiResult<XhyForumReplyPost> untopReply(
            @RequestParam Long id,
            @LoginInfo XhyPrincipal principal,
            @RequestShId Integer shId) {
        // 获取回帖信息时按登录租户校验归属
        XhyForumReplyPost existingReply = forumReplyPostService.getReplyById(id, shId);
        if (existingReply == null) {
            return ApiResult.fail(404, "回帖不存在");
        }

        // 获取主题帖信息时同样按登录租户校验
        XhyForumTopicPost topicPost = forumTopicPostService.getTopicPostById(existingReply.getTopicId(), shId);
        forumTopicPostService.checkDataAuth(principal, topicPost);

        try {
            return ApiResult.ok(forumReplyPostService.untopReply(id, shId));
        } catch (Exception e) {
            return ApiResult.fail(-1, e.getMessage());
        }
    }
}
