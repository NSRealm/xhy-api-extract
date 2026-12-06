package com.shy.common.enums;

/**
 * 专家评审轮次状态（与 xhy_expert_review_round.status 一致）。
 */
public final class ExpertReviewRoundStatus {

    public static final int ASSIGNED = 0;
    public static final int OPEN = 1;
    public static final int CLOSED = 2;
    public static final int CANCELLED = 3;

    private ExpertReviewRoundStatus() {
    }
}
