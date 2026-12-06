package com.shy.db.bo;

import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @date 2022/4/15
 * @desc
 */
public class CorrectExaminationBo {

    @NotNull(message = "questionId can't be null!")
    private Integer questionId;

    @NotNull(message = "score can't be null!")
    private Double score;

    public Integer getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Integer questionId) {
        this.questionId = questionId;
    }

    public Double getScore() {
        return score;
    }

    public void setScore(Double score) {
        this.score = score;
    }
}
