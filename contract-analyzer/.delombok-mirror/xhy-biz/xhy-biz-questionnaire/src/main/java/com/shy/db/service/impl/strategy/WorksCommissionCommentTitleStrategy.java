package com.shy.db.service.impl.strategy;

import com.shy.db.dao.XhyWorksCommissionMapper;
import com.shy.db.entity.ZpComment;
import com.shy.db.service.strategy.CommentTitleStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 作品征集评论标题策略（type=6）
 *
 * @author lxl
 * @since 2026-07-22
 */
@Component
public class WorksCommissionCommentTitleStrategy implements CommentTitleStrategy {

    // 只按主键取标题：直查 mapper（原 WorksCommissionService.getById 是一行透传），
    // 避免策略回指 CommentService（CommentService 注入本策略集合）形成 Bean 环（#4049）
    @Autowired
    private XhyWorksCommissionMapper worksCommissionMapper;

    @Override
    public int getType() {
        return 6;
    }

    @Override
    public String getTitle(ZpComment comment) {
        return worksCommissionMapper.selectByPrimaryKey(comment.getSubjectId()).getTitle();
    }
}
