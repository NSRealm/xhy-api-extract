package com.shy.db.service.impl.strategy;

import com.shy.common.client.InfoClient;
import com.shy.db.entity.ZpComment;
import com.shy.db.service.strategy.CommentTitleStrategy;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * 文章/新闻评论标题策略（type=2）
 *
 * @author lxl
 * @since 2026-07-22
 */
@Component
public class ArticleCommentTitleStrategy implements CommentTitleStrategy {

    @Resource
    private InfoClient infoClient;

    @Override
    public int getType() {
        return 2;
    }

    @Override
    public String getTitle(ZpComment comment) {
        return infoClient.getArticleTitle(comment.getShId(), comment.getSubjectId().intValue());
    }
}
