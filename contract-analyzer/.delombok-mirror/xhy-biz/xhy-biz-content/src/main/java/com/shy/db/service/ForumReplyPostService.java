package com.shy.db.service;

import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.dto.XhyForumReplyPostDto;
import com.shy.db.entity.XhyForumReplyPost;
import java.util.List;

/**
 * 论坛回帖服务接口
 *
 * @author shy
 * @since 2024-04-29
 */
public interface ForumReplyPostService {
    /**
     * 获取主题下的所有回帖
     *
     * @param topicId 主题ID
     * @param shId 协会ID
     * @return 回帖列表
     */
    PageInfo<XhyForumReplyPostDto> getRepliesByTopicId(Long topicId, Integer shId, Long userId, Integer pageNum, Integer pageSize);


    /**
     * 获取点赞最多的热门回复
     *
     * @param topicId 主题ID
     * @param shId 协会ID
     * @return 回帖列表
     */
    List<XhyForumReplyPostDto> getHotReplies(Long topicId, Integer shId, Long userId, Integer limit);

    /**
     * 获取回帖详情
     *
     * @param id 回帖ID
     * @return 回帖详情
     */
    XhyForumReplyPostDto getReplyById(Long id);

    /**
     * 管理端按登录租户获取回帖详情。
     *
     * @param id 回帖ID
     * @param shId 登录协会ID
     * @return 回帖详情
     */
    XhyForumReplyPostDto getReplyById(Long id, Integer shId);

    /**
     * 创建回帖
     *
     * @param reply 回帖信息
     * @return 创建的回帖
     */
    XhyForumReplyPost createReply(XhyForumReplyPost reply);

    /**
     * 更新回帖
     *
     * @param reply 回帖信息
     * @return 更新后的回帖
     */
    XhyForumReplyPost updateReply(XhyForumReplyPost reply);

    /**
     * 删除回帖
     *
     * @param id 回帖ID
     */
    void deleteReply(Long id);

    /**
     * 管理端按登录租户删除回帖。
     *
     * @param id 回帖ID
     * @param shId 登录协会ID
     */
    void deleteReply(Long id, Integer shId);

    /**
     * 点赞回帖
     *
     * @param id 回帖ID
     * @param userId 用户ID
     * @param shId 协会ID
     * @return 更新后的回帖
     */
    Boolean likeReply(Long id, Long userId, Integer shId);

    /**
     * 取消点赞回帖
     *
     * @param id 回帖ID
     * @param userId 用户ID
     * @param shId 协会ID
     * @return 更新后的回帖
     */
    Boolean unlikeReply(Long id, Long userId, Integer shId);

    /**
     * 置顶回帖
     *
     * @param id 回帖ID
     * @param shId 协会ID
     * @return 更新后的回帖
     */
    XhyForumReplyPost topReply(Long id, Integer shId);

    /**
     * 取消置顶回帖
     *
     * @param id 回帖ID
     * @param shId 协会ID
     * @return 更新后的回帖
     */
    XhyForumReplyPost untopReply(Long id, Integer shId);

    void checkDataAuth(XhyPrincipal principal, XhyForumReplyPost existingReply);
}
