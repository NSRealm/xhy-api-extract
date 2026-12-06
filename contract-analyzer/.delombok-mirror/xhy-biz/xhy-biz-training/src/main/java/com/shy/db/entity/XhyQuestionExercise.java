package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_question_exercise`")
public class XhyQuestionExercise implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull(message = "shId can\'t be null!")
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 练习记录id
     */
    @Column(name = "`record_id`")
    @NotNull(message = "recordId can\'t be null!")
    private Long recordId;
    /**
     * 练习记录id
     */
    @Column(name = "`exercise_id`")
    private Long exerciseId;
    /**
     * 练习记录id
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 题目ID
     */
    @NotNull(message = "questionId can\'t be null!")
    @Column(name = "`question_id`")
    private Integer questionId;
    /**
     * 选项答案
     */
    @Column(name = "`select_option`")
    private String selectOption;
    /**
     * 答案
     */
    @Column(name = "`other_option`")
    private String otherOption;
    @Column(name = "`correct`")
    private Boolean correct;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;
    @Transient
    private Long examinationId;

    public XhyQuestionExercise() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 练习记录id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 练习记录id
     */
    public Long getExerciseId() {
        return this.exerciseId;
    }

    /**
     * 练习记录id
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 题目ID
     */
    public Integer getQuestionId() {
        return this.questionId;
    }

    /**
     * 选项答案
     */
    public String getSelectOption() {
        return this.selectOption;
    }

    /**
     * 答案
     */
    public String getOtherOption() {
        return this.otherOption;
    }

    public Boolean getCorrect() {
        return this.correct;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Long getExaminationId() {
        return this.examinationId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 练习记录id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 练习记录id
     */
    public void setExerciseId(final Long exerciseId) {
        this.exerciseId = exerciseId;
    }

    /**
     * 练习记录id
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 题目ID
     */
    public void setQuestionId(final Integer questionId) {
        this.questionId = questionId;
    }

    /**
     * 选项答案
     */
    public void setSelectOption(final String selectOption) {
        this.selectOption = selectOption;
    }

    /**
     * 答案
     */
    public void setOtherOption(final String otherOption) {
        this.otherOption = otherOption;
    }

    public void setCorrect(final Boolean correct) {
        this.correct = correct;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setExaminationId(final Long examinationId) {
        this.examinationId = examinationId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyQuestionExercise)) return false;
        final XhyQuestionExercise other = (XhyQuestionExercise) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$exerciseId = this.getExerciseId();
        final Object other$exerciseId = other.getExerciseId();
        if (this$exerciseId == null ? other$exerciseId != null : !this$exerciseId.equals(other$exerciseId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$questionId = this.getQuestionId();
        final Object other$questionId = other.getQuestionId();
        if (this$questionId == null ? other$questionId != null : !this$questionId.equals(other$questionId)) return false;
        final Object this$correct = this.getCorrect();
        final Object other$correct = other.getCorrect();
        if (this$correct == null ? other$correct != null : !this$correct.equals(other$correct)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$examinationId = this.getExaminationId();
        final Object other$examinationId = other.getExaminationId();
        if (this$examinationId == null ? other$examinationId != null : !this$examinationId.equals(other$examinationId)) return false;
        final Object this$selectOption = this.getSelectOption();
        final Object other$selectOption = other.getSelectOption();
        if (this$selectOption == null ? other$selectOption != null : !this$selectOption.equals(other$selectOption)) return false;
        final Object this$otherOption = this.getOtherOption();
        final Object other$otherOption = other.getOtherOption();
        if (this$otherOption == null ? other$otherOption != null : !this$otherOption.equals(other$otherOption)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyQuestionExercise;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $exerciseId = this.getExerciseId();
        result = result * PRIME + ($exerciseId == null ? 43 : $exerciseId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $questionId = this.getQuestionId();
        result = result * PRIME + ($questionId == null ? 43 : $questionId.hashCode());
        final Object $correct = this.getCorrect();
        result = result * PRIME + ($correct == null ? 43 : $correct.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $examinationId = this.getExaminationId();
        result = result * PRIME + ($examinationId == null ? 43 : $examinationId.hashCode());
        final Object $selectOption = this.getSelectOption();
        result = result * PRIME + ($selectOption == null ? 43 : $selectOption.hashCode());
        final Object $otherOption = this.getOtherOption();
        result = result * PRIME + ($otherOption == null ? 43 : $otherOption.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyQuestionExercise(id=" + this.getId() + ", shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", exerciseId=" + this.getExerciseId() + ", userId=" + this.getUserId() + ", questionId=" + this.getQuestionId() + ", selectOption=" + this.getSelectOption() + ", otherOption=" + this.getOtherOption() + ", correct=" + this.getCorrect() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", examinationId=" + this.getExaminationId() + ")";
    }
}
