package com.shy.db.service.strategy;

import com.shy.db.entity.ZpComment;

/**
 * 评论标题获取策略接口
 *
 * @author lxl
 * @since 2026-07-22
 */
public interface CommentTitleStrategy {

    /**
     * 该策略支持的评论类型
     */
    int getType();

    /**
     * 根据评论获取标题
     */
    String getTitle(ZpComment comment);
}
