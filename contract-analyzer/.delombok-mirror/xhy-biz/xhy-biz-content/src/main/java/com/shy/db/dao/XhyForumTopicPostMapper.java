package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.XhyForumTopicPostDto;
import com.shy.db.entity.XhyForumTopicPost;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 主题帖数据访问接口
 * 提供主题帖的增删改查操作
 *
 * @author shy
 * @since 2024-04-29
 */
@Mapper
public interface XhyForumTopicPostMapper extends CustomerMapper<XhyForumTopicPost> {

    /**
     * 增加帖子评论数
     *
     * @param id 帖子ID
     * @return 影响的行数
     */
    int incrementCommentCount(@Param("id") Long id);

    /**
     * 减少帖子评论数
     *
     * @param id 帖子ID
     * @return 影响的行数
     */
    int decrementCommentCount(@Param("id") Long id);

    /**
     * 增加帖子点赞数
     *
     * @param id 帖子ID
     * @return 影响的行数
     */
    int incrementLikeCount(@Param("id") Long id);

    /**
     * 减少帖子点赞数
     *
     * @param id 帖子ID
     * @return 影响的行数
     */
    int decrementLikeCount(@Param("id") Long id);

    /**
     * 增加帖子浏览数
     *
     * @param id 帖子ID
     * @return 影响的行数
     */
    int incrementViewCount(@Param("id") Long id);


    /**
     * 根据协会ID和板块ID查询主题帖列表，并关联点赞表获取点赞状态
     *
     * @param shId 协会ID
     * @param categoryId 板块ID（可选）
     * @param userId 用户ID（用于判断是否已点赞）
     * @return 主题帖列表（包含点赞状态）
     */
    List<XhyForumTopicPostDto> selectTopicPostsWithLike(
            @Param("shId") Integer shId,
            @Param("categoryId") Long categoryId,
            @Param("userId") Long userId);

    /**
     * 根据id查询主题帖详情
     */
    XhyForumTopicPostDto selectTopicPostById(@Param("id") Long id);

    /**
     * 管理端按 id + 协会ID 查询主题帖详情，避免跨租户读取。
     */
    XhyForumTopicPostDto selectTopicPostByIdWithShId(@Param("id") Long id, @Param("shId") Integer shId);
}
