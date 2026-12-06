package com.shy.db.vo;

/**
 * @Description 题目统计
 */
public class StatQuestionVo {
    /**
     * 题目ID
     */
    private Integer questionId;
    /**
     * 回答次数
     */
    private Integer num;
    /**
     * 正确次数
     */
    private Integer rightNum;

    public StatQuestionVo() {
    }

    /**
     * 题目ID
     */
    public Integer getQuestionId() {
        return this.questionId;
    }

    /**
     * 回答次数
     */
    public Integer getNum() {
        return this.num;
    }

    /**
     * 正确次数
     */
    public Integer getRightNum() {
        return this.rightNum;
    }

    /**
     * 题目ID
     */
    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    /**
     * 回答次数
     */
    public void setNum(final Integer num) {
        this.num = num;
    }

    /**
     * 正确次数
     */
    public void setRightNum(final Integer rightNum) {
        this.rightNum = rightNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StatQuestionVo)) return false;
        final StatQuestionVo other = (StatQuestionVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$num = this.getNum();
        final Object other$num = other.getNum();
        if (this$num == null ? other$num != null : !this$num.equals(other$num)) return false;
        final Object this$rightNum = this.getRightNum();
        final Object other$rightNum = other.getRightNum();
        if (this$rightNum == null ? other$rightNum != null : !this$rightNum.equals(other$rightNum)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StatQuestionVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $num = this.getNum();
        result = result * PRIME + ($num == null ? 43 : $num.hashCode());
        final Object $rightNum = this.getRightNum();
        result = result * PRIME + ($rightNum == null ? 43 : $rightNum.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StatQuestionVo(questionId=" + this.getQuestionId() + ", num=" + this.getNum() + ", rightNum=" + this.getRightNum() + ")";
    }
}
