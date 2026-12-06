package com.declare.service;

import com.shy.common.dto.ExpertReviewMigrationApplyRoundRequest;
import com.shy.common.dto.ExpertReviewMigrationApplyRoundResult;

import java.util.List;

/**
 * 专家评审历史迁移 — declare 库读写。
 */
public interface ExpertReviewMigrationWriteService {

    void applyRound(List<ExpertReviewMigrationApplyRoundRequest> request);
}
