package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 试卷固定题目：引用式关联 zp_questionnaire_questions，不快照题干内容。
 */
@Table(name = "`zp_exam_paper_question`")
public class ZpExamPaperQuestion implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 所属试卷id
     */
    @Column(name = "`paper_id`")
    private Long paperId;
    /**
     * 题目来源题库id
     */
    @Column(name = "`questionnaire_id`")
    private Integer questionnaireId;
    /**
     * 题目id，引用 zp_questionnaire_questions.id
     */
    @Column(name = "`question_id`")
    private Integer questionId;
    /**
     * 题型（冗余，便于统计/排序）
     */
    @Column(name = "`question_type`")
    private Integer questionType;
    /**
     * 该题在本卷的分值
     */
    @Column(name = "`score`")
    private Double score;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    private static final long serialVersionUID = 1L;

    public ZpExamPaperQuestion() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 所属试卷id
     */
    public Long getPaperId() {
        return this.paperId;
    }

    /**
     * 题目来源题库id
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 题目id，引用 zp_questionnaire_questions.id
     */
    public Integer getQuestionId() {
        return this.questionId;
    }

    /**
     * 题型（冗余，便于统计/排序）
     */
    public Integer getQuestionType() {
        return this.questionType;
    }

    /**
     * 该题在本卷的分值
     */
    public Double getScore() {
        return this.score;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 所属试卷id
     */
    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    /**
     * 题目来源题库id
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 题目id，引用 zp_questionnaire_questions.id
     */
    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    /**
     * 题型（冗余，便于统计/排序）
     */
    public void setQuestionType(final Integer questionType) {
        this.questionType = questionType;
    }

    /**
     * 该题在本卷的分值
     */
    public void setScore(final Double score) {
        this.score = score;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExamPaperQuestion)) return false;
        final ZpExamPaperQuestion other = (ZpExamPaperQuestion) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$questionType = this.getQuestionType();
        final Object other$questionType = other.getQuestionType();
        if (this$questionType == null ? other$questionType != null : !this$questionType.equals(other$questionType)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExamPaperQuestion;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $questionType = this.getQuestionType();
        result = result * PRIME + ($questionType == null ? 43 : $questionType.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExamPaperQuestion(id=" + this.getId() + ", shId=" + this.getShId() + ", paperId=" + this.getPaperId() + ", questionnaireId=" + this.getQuestionnaireId() + ", questionId=" + this.getQuestionId() + ", questionType=" + this.getQuestionType() + ", score=" + this.getScore() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ")";
    }
}
