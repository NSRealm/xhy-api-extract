package com.shy.common.vo;

public class ProcessAuditStatVo {
    /**
     * 申报ID
     */
    private Long parentSubjectId;
    /**
     * 已评审数量
     */
    private Integer reviewNum = 0;
    /**
     * 未评审数量
     */
    private Integer unReviewNum = 0;

    /**
     * 申报ID
     */
    public void setParentSubjectId(final Long parentSubjectId) {
        this.parentSubjectId = parentSubjectId;
    }

    /**
     * 已评审数量
     */
    public void setReviewNum(final Integer reviewNum) {
        this.reviewNum = reviewNum;
    }

    /**
     * 未评审数量
     */
    public void setUnReviewNum(final Integer unReviewNum) {
        this.unReviewNum = unReviewNum;
    }

    /**
     * 申报ID
     */
    public Long getParentSubjectId() {
        return this.parentSubjectId;
    }

    /**
     * 已评审数量
     */
    public Integer getReviewNum() {
        return this.reviewNum;
    }

    /**
     * 未评审数量
     */
    public Integer getUnReviewNum() {
        return this.unReviewNum;
    }
}
