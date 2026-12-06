package com.shy.db.service;

import com.github.pagehelper.PageInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.dto.XhyForumTopicPostDto;
import com.shy.db.entity.XhyForumTopicPost;

/**
 * 主题帖服务接口
 * 提供主题帖的业务操作
 *
 * @author shy
 * @since 2024-04-29
 */
public interface ForumTopicPostService {
    /**
     * 根据板块ID和协会ID获取主题帖列表（分页）
     *
     * @param categoryId 板块ID
     * @param shId 协会ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 分页主题帖列表
     */
    PageInfo<XhyForumTopicPostDto> getTopicPostsByCategory(Long categoryId, Integer shId, int pageNum, int pageSize, Long userId);

    /**
     * 根据ID和协会ID获取主题帖
     *
     * @param id 主题帖ID
     * @return 主题帖信息
     */
    XhyForumTopicPostDto getTopicPostById(Long id);

    /**
     * 管理端按登录租户获取主题帖详情。
     *
     * @param id 主题帖ID
     * @param shId 登录协会ID
     * @return 主题帖详情
     */
    XhyForumTopicPostDto getTopicPostById(Long id, Integer shId);

    /**
     * 创建主题帖
     *
     * @param xhyForumTopicPost 主题帖信息
     */
    void createTopicPost(XhyForumTopicPost xhyForumTopicPost);

    /**
     * 更新主题帖
     *
     * @param xhyForumTopicPost 主题帖信息
     */
    void updateTopicPost(XhyForumTopicPost xhyForumTopicPost);

    /**
     * 删除主题帖
     *
     * @param id 主题帖ID
     */
    void deleteTopicPost(Long id);

    /**
     * 管理端按登录租户删除主题帖。
     *
     * @param id 主题帖ID
     * @param shId 登录协会ID
     */
    void deleteTopicPost(Long id, Integer shId);

    /**
     * 点赞主题帖
     *
     * @param userId 用户ID
     * @param topicId 主题帖ID
     * @param shId 协会ID
     * @return 是否点赞成功
     */
    boolean likeTopic(Long userId, Long topicId, Integer shId);

    /**
     * 取消点赞主题帖
     *
     * @param userId 用户ID
     * @param topicId 主题帖ID
     * @param shId 协会ID
     * @return 是否取消点赞成功
     */
    boolean unlikeTopic(Long userId, Long topicId, Integer shId);

    /**
     * 置顶主题帖
     *
     * @param id 主题帖ID
     * @param shId 协会ID
     * @return 更新后的主题帖
     */
    XhyForumTopicPost topTopic(Long id, Integer shId);

    /**
     * 取消置顶主题帖
     *
     * @param id 主题帖ID
     * @param shId 协会ID
     * @return 更新后的主题帖
     */
    XhyForumTopicPost untopTopic(Long id, Integer shId);

    void checkDataAuth(XhyPrincipal principal, XhyForumTopicPost topicPost);
}
