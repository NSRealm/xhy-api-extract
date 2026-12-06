package com.shy.db.service;

import com.shy.db.entity.XhyForumLike;

import java.util.List;

/**
 * 点赞服务接口
 */
public interface ForumLikeService {

    /**
     * 点赞主题帖或回复帖
     *
     * @param userId 用户ID
     * @param targetId 目标ID（主题帖或回复帖ID）
     * @param targetType 目标类型（1：主题帖，2：回复帖）
     * @return 点赞记录
     */
    Boolean like(Long userId, Long targetId, Integer targetType);

    /**
     * 取消点赞
     *
     * @param userId 用户ID
     * @param targetId 目标ID（主题帖或回复帖ID）
     * @param targetType 目标类型（1：主题帖，2：回复帖）
     */
    Boolean unlike(Long userId, Long targetId, Integer targetType);

    /**
     * 根据id和类型查询点赞记录
     * @param userId 用户id
     * @param targetId 业务id
     * @param targetType 1:主题帖 2:回复
     * @return
     */
    List<XhyForumLike> selectByIdAndType(Long userId, Long targetId, Integer targetType);

    /**
     * 根据id和类型查询点赞记录 包括已删除的记录
     * @param userId 用户id
     * @param targetId 业务id
     * @param targetType 1:主题帖 2:回复
     * @return
     */
    List<XhyForumLike> selectByIdAndTypeWithDeleted(Long userId, Long targetId, Integer targetType);

    /**
     * 插入点赞记录
     * @param xhyForumLike
     * @return
     */
    int insertSelective(XhyForumLike xhyForumLike);

    /**
     * 根据id更新点赞记录
     * @param xhyForumLike
     * @return
     */
    int updateSelectiveById(XhyForumLike xhyForumLike);
}
