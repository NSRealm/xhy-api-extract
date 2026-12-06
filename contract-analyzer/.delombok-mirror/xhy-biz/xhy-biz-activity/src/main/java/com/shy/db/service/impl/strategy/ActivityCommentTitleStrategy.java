package com.shy.db.service.impl.strategy;

import com.shy.db.entity.ZpComment;
import com.shy.db.service.strategy.CommentTitleStrategy;
import com.shy.db.service.support.ActivityTitleQuerySupport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 活动评论标题策略（type=1 及默认）
 *
 * @author lxl
 * @since 2026-07-22
 */
@Component
public class ActivityCommentTitleStrategy implements CommentTitleStrategy {

    // 只取活动标题改走 mapper-only 支撑类：本策略被 CommentServiceImpl 以 List<CommentTitleStrategy> 注入，
    // 而 CommentServiceImpl 与 ActivityServiceImpl 双向依赖，注入 ActivityService 会把这条边闭合成环
    // （xhy Bean 循环依赖治理 #4049 环2，原先靠 @Lazy 遮蔽）
    @Autowired
    private ActivityTitleQuerySupport activityTitleQuerySupport;

    @Override
    public int getType() {
        return 1;
    }

    @Override
    public String getTitle(ZpComment comment) {
        return activityTitleQuerySupport.getTitleById(comment.getSubjectId().intValue());
    }
}
