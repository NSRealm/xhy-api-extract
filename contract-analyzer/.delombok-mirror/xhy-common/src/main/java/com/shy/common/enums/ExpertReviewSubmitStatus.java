package com.shy.common.enums;

/**
 * 专家评审提交状态（与 xhy_expert_review_submission.submit_status 一致）。
 */
public final class ExpertReviewSubmitStatus {

    public static final int SUBMITTED = 1;
    public static final int CANCELLED = -1;

    private ExpertReviewSubmitStatus() {
    }
}
