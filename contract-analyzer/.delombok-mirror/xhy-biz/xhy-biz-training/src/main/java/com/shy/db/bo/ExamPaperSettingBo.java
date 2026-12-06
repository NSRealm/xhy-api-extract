package com.shy.db.bo;

import com.shy.db.enums.ExaminationQuestionType;
import java.io.Serializable;

/**
 * 随机抽取组卷的题型规则（仅作为接口入参 / 详情回显使用，不落库）。
 * 题目生成后事实数据存于 zp_exam_paper_question，规则可由固定题目反推。
 * 计分字段与 ZpExaminationSetting 保持一致，便于复用考试题型设置组件。
 */
public class ExamPaperSettingBo implements Serializable {
    /**
     * 关联题库id：0 表示不限题库统一抽题，非 0 表示各题库分开抽题时对应的题库 id
     */
    private Integer questionnaireId;
    /**
     * 题型
     */
    private Integer questionType;
    /**
     * 题型数量
     */
    private Integer num;
    /**
     * 题目分值
     */
    private Double score;
    private Integer sortOrder;
    /**
     * 每空分数（填空题）
     */
    private Double itemScore;

    public Double getItemScore() {
        if ((itemScore == null || itemScore == 0) && score != null && questionType != null) {
            if (ExaminationQuestionType.FILL.getQuestionType() == questionType) {
                itemScore = score;
            } else if (ExaminationQuestionType.FILL_TWO.getQuestionType() == questionType) {
                itemScore = score / 2;
            } else if (ExaminationQuestionType.FILL_THREE.getQuestionType() == questionType) {
                itemScore = score / 3;
            } else if (ExaminationQuestionType.FILL_FOUR.getQuestionType() == questionType) {
                itemScore = score / 4;
            } else if (ExaminationQuestionType.FILL_FIVE.getQuestionType() == questionType) {
                itemScore = score / 5;
            }
        }
        return itemScore;
    }

    public Double getScore() {
        if ((score == null || score == 0) && itemScore != null && questionType != null) {
            if (ExaminationQuestionType.FILL.getQuestionType() == questionType) {
                score = itemScore;
            } else if (ExaminationQuestionType.FILL_TWO.getQuestionType() == questionType) {
                score = itemScore * 2;
            } else if (ExaminationQuestionType.FILL_THREE.getQuestionType() == questionType) {
                score = itemScore * 3;
            } else if (ExaminationQuestionType.FILL_FOUR.getQuestionType() == questionType) {
                score = itemScore * 4;
            } else if (ExaminationQuestionType.FILL_FIVE.getQuestionType() == questionType) {
                score = itemScore * 5;
            }
        }
        return score;
    }

    private static final long serialVersionUID = 1L;

    public ExamPaperSettingBo() {
    }

    /**
     * 关联题库id：0 表示不限题库统一抽题，非 0 表示各题库分开抽题时对应的题库 id
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 题型
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    /**
     * 题型数量
     */
    public Integer getNum() {
        return this.num;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 关联题库id：0 表示不限题库统一抽题，非 0 表示各题库分开抽题时对应的题库 id
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 题型
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    /**
     * 题型数量
     */
    public void setNum(final Integer num) {
        this.num = num;
    }

    /**
     * 题目分值
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 每空分数（填空题）
     */
    public void setItemScore(final Double itemScore) {
        this.itemScore = itemScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExamPaperSettingBo)) return false;
        final ExamPaperSettingBo other = (ExamPaperSettingBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$num = this.getNum();
        final Object other$num = other.getNum();
        if (this$num == null ? other$num != null : !this$num.equals(other$num)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$itemScore = this.getItemScore();
        final Object other$itemScore = other.getItemScore();
        if (this$itemScore == null ? other$itemScore != null : !this$itemScore.equals(other$itemScore)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExamPaperSettingBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $num = this.getNum();
        result = result * PRIME + ($num == null ? 43 : $num.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $itemScore = this.getItemScore();
        result = result * PRIME + ($itemScore == null ? 43 : $itemScore.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExamPaperSettingBo(questionnaireId=" + this.getQuestionnaireId() + ", questionType=" + this.getQuestionType() + ", num=" + this.getNum() + ", score=" + this.getScore() + ", sortOrder=" + this.getSortOrder() + ", itemScore=" + this.getItemScore() + ")";
    }
}
