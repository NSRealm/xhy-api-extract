package com.shy.db.service.impl.strategy;

import com.shy.db.entity.ZpComment;
import com.shy.db.service.SupplyDemandService;
import com.shy.db.service.strategy.CommentTitleStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 供求评论标题策略（type=4）
 *
 * @author lxl
 * @since 2026-07-22
 */
@Component
public class SupplyDemandCommentTitleStrategy implements CommentTitleStrategy {

    @Autowired
    private SupplyDemandService supplyDemandService;

    @Override
    public int getType() {
        return 4;
    }

    @Override
    public String getTitle(ZpComment comment) {
        return supplyDemandService.findById(comment.getSubjectId()).getTitle();
    }
}
