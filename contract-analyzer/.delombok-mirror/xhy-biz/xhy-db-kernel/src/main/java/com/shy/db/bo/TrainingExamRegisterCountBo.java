package com.shy.db.bo;

/**
 * @author lxl
 * @date 2022/10/10
 * @desc
 */
public class TrainingExamRegisterCountBo {
    private Long suId;
    private Long subjectId;
    private Integer registerCount;
    private Integer partakeNum;
    private Integer passNum;
    private Integer questionNum;

    public TrainingExamRegisterCountBo() {
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public Integer getPartakeNum() {
        return this.partakeNum;
    }

    public Integer getPassNum() {
        return this.passNum;
    }

    public Integer getQuestionNum() {
        return this.questionNum;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setPartakeNum(final Integer partakeNum) {
        this.partakeNum = partakeNum;
    }

    public void setPassNum(final Integer passNum) {
        this.passNum = passNum;
    }

    public void setQuestionNum(final Integer questionNum) {
        this.questionNum = questionNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof TrainingExamRegisterCountBo)) return false;
        final TrainingExamRegisterCountBo other = (TrainingExamRegisterCountBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$partakeNum = this.getPartakeNum();
        final Object other$partakeNum = other.getPartakeNum();
        if (this$partakeNum == null ? other$partakeNum != null : !this$partakeNum.equals(other$partakeNum)) return false;
        final Object this$passNum = this.getPassNum();
        final Object other$passNum = other.getPassNum();
        if (this$passNum == null ? other$passNum != null : !this$passNum.equals(other$passNum)) return false;
        final Object this$questionNum = this.getQuestionNum();
        final Object other$questionNum = other.getQuestionNum();
        if (this$questionNum == null ? other$questionNum != null : !this$questionNum.equals(other$questionNum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof TrainingExamRegisterCountBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $partakeNum = this.getPartakeNum();
        result = result * PRIME + ($partakeNum == null ? 43 : $partakeNum.hashCode());
        final Object $passNum = this.getPassNum();
        result = result * PRIME + ($passNum == null ? 43 : $passNum.hashCode());
        final Object $questionNum = this.getQuestionNum();
        result = result * PRIME + ($questionNum == null ? 43 : $questionNum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "TrainingExamRegisterCountBo(suId=" + this.getSuId() + ", subjectId=" + this.getSubjectId() + ", registerCount=" + this.getRegisterCount() + ", partakeNum=" + this.getPartakeNum() + ", passNum=" + this.getPassNum() + ", questionNum=" + this.getQuestionNum() + ")";
    }
}
