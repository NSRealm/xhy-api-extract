package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.XhyForumReplyPostDto;
import com.shy.db.entity.XhyForumReplyPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 回帖数据访问接口
 * 提供回帖的增删改查操作
 *
 * @author shy
 * @since 2024-04-29
 */
@Mapper
public interface XhyForumReplyPostMapper extends CustomerMapper<XhyForumReplyPost> {

    /**
     * 增加回帖点赞数
     *
     * @param id 回帖ID
     * @return 更新影响的行数
     */
    int incrementLikeCount(Long id);

    /**
     * 减少回帖点赞数
     *
     * @param id 回帖ID
     * @return 更新影响的行数
     */
    int decrementLikeCount(Long id);

    /**
     * 根据协会ID和主题帖ID查询回复帖列表，并关联点赞表获取点赞状态
     *
     * @param shId 协会ID
     * @param topicId 主题帖ID
     * @param userId 用户ID（用于判断是否已点赞）
     * @return 回复帖列表（包含点赞状态）
     */
    List<XhyForumReplyPostDto> selectReplyPostsWithLike(
            @Param("shId") Integer shId,
            @Param("topicId") Long topicId,
            @Param("userId") Long userId);

    /**
     * 获取点赞最多的热门回复
     *
     * @param topicId 主题ID
     * @param shId 协会ID
     * @return 回帖列表
     */
    List<XhyForumReplyPostDto> getHotReplies(Long topicId, Integer shId, Long userId, Integer limit);

    /**
     * 根据ID查询回复详情
     */
    XhyForumReplyPostDto selectReplyById(@Param("id") Long id);

    /**
     * 管理端按 id + 协会ID 查询回帖详情，避免跨租户读取。
     */
    XhyForumReplyPostDto selectReplyByIdWithShId(@Param("id") Long id, @Param("shId") Integer shId);
}
