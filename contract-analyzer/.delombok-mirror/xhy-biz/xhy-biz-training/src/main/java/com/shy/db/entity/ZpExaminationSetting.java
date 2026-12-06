package com.shy.db.entity;

import com.shy.db.enums.ExaminationQuestionType;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`zp_examination_setting`")
public class ZpExaminationSetting implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 考试id
     */
    @Column(name = "`examination_id`")
    private Long examinationId;
    /**
     * 考试类型 1正式考试 0模拟考试
     */
    @Column(name = "`examination_type`")
    private Integer examinationType;
    /**
     * 关联题库id：0 表示不限题库统一抽题（跨题库合并配置），非 0 表示各题库分开抽题时对应的题库 id
     */
    @Column(name = "`questionnaire_id`")
    private Integer questionnaireId;
    /**
     * 题型
     */
    @Column(name = "`question_type`")
    private Integer questionType;
    /**
     * 题型数量
     */
    @Column(name = "`num`")
    private Integer num;
    /**
     * 题目分值
     */
    @Column(name = "`score`")
    private Double score;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private Integer questionCount;
    /**
     * 每空分数
     */
    @Transient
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

    public ZpExaminationSetting() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 考试id
     */
    public Long getExaminationId() {
        return this.examinationId;
    }

    /**
     * 考试类型 1正式考试 0模拟考试
     */
    public Integer getExaminationType() {
        return this.examinationType;
    }

    /**
     * 关联题库id：0 表示不限题库统一抽题（跨题库合并配置），非 0 表示各题库分开抽题时对应的题库 id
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

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Integer getQuestionCount() {
        return this.questionCount;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 考试id
     */
    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    /**
     * 考试类型 1正式考试 0模拟考试
     */
    public void setExaminationType(final Integer examinationType) {
        this.examinationType = examinationType;
    }

    /**
     * 关联题库id：0 表示不限题库统一抽题（跨题库合并配置），非 0 表示各题库分开抽题时对应的题库 id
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

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setQuestionCount(final Integer questionCount) {
        this.questionCount = questionCount;
    }

    /**
     * 每空分数
     */
    public void setItemScore(final Double itemScore) {
        this.itemScore = itemScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpExaminationSetting)) return false;
        final ZpExaminationSetting other = (ZpExaminationSetting) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$examinationType = this.getExaminationType();
        final Object other$examinationType = other.getExaminationType();
        if (this$examinationType == null ? other$examinationType != null : !this$examinationType.equals(other$examinationType)) return false;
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
        final Object this$questionCount = this.getQuestionCount();
        final Object other$questionCount = other.getQuestionCount();
        if (this$questionCount == null ? other$questionCount != null : !this$questionCount.equals(other$questionCount)) return false;
        final Object this$itemScore = this.getItemScore();
        final Object other$itemScore = other.getItemScore();
        if (this$itemScore == null ? other$itemScore != null : !this$itemScore.equals(other$itemScore)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpExaminationSetting;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $examinationType = this.getExaminationType();
        result = result * PRIME + ($examinationType == null ? 43 : $examinationType.hashCode());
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
        final Object $questionCount = this.getQuestionCount();
        result = result * PRIME + ($questionCount == null ? 43 : $questionCount.hashCode());
        final Object $itemScore = this.getItemScore();
        result = result * PRIME + ($itemScore == null ? 43 : $itemScore.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpExaminationSetting(id=" + this.getId() + ", shId=" + this.getShId() + ", examinationId=" + this.getExaminationId() + ", examinationType=" + this.getExaminationType() + ", questionnaireId=" + this.getQuestionnaireId() + ", questionType=" + this.getQuestionType() + ", num=" + this.getNum() + ", score=" + this.getScore() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", questionCount=" + this.getQuestionCount() + ", itemScore=" + this.getItemScore() + ")";
    }
}
