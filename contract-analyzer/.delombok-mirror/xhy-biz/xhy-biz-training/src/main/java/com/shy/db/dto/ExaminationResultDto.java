package com.shy.db.dto;

import com.shy.db.entity.TkQuestionnaireQuestions;
import org.springframework.beans.factory.annotation.Autowired;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @date 2022/4/18
 * @desc
 */
public class ExaminationResultDto {
    @NotEmpty
    private List<TkQuestionnaireQuestions> questions;
    @NotNull
    private Long resultId;
    private Long paperId;
    /**
     * 实际答卷关联试卷的当前名称；不从考试配置推断历史试卷。
     */
    private String paperTitle;
    private Date endTime;
    /**
     * 防切屏，开启后正式考试切屏或接听电话将自动交卷
     */
    private Boolean preventLeave;


    public static class ExaminationResultDtoBuilder {
        private List<TkQuestionnaireQuestions> questions;
        private Long resultId;
        private Long paperId;
        private String paperTitle;
        private Date endTime;
        private Boolean preventLeave;

        ExaminationResultDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ExaminationResultDto.ExaminationResultDtoBuilder questions(final List<TkQuestionnaireQuestions> questions) {
            this.questions = questions;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ExaminationResultDto.ExaminationResultDtoBuilder resultId(final Long resultId) {
            this.resultId = resultId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ExaminationResultDto.ExaminationResultDtoBuilder paperId(final Long paperId) {
            this.paperId = paperId;
            return this;
        }

        /**
         * 实际答卷关联试卷的当前名称；不从考试配置推断历史试卷。
         * @return {@code this}.
         */
        public ExaminationResultDto.ExaminationResultDtoBuilder paperTitle(final String paperTitle) {
            this.paperTitle = paperTitle;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ExaminationResultDto.ExaminationResultDtoBuilder endTime(final Date endTime) {
            this.endTime = endTime;
            return this;
        }

        /**
         * 防切屏，开启后正式考试切屏或接听电话将自动交卷
         * @return {@code this}.
         */
        public ExaminationResultDto.ExaminationResultDtoBuilder preventLeave(final Boolean preventLeave) {
            this.preventLeave = preventLeave;
            return this;
        }

        public ExaminationResultDto build() {
            return new ExaminationResultDto(this.questions, this.resultId, this.paperId, this.paperTitle, this.endTime, this.preventLeave);
        }

        @Override
        public String toString() {
            return "ExaminationResultDto.ExaminationResultDtoBuilder(questions=" + this.questions + ", resultId=" + this.resultId + ", paperId=" + this.paperId + ", paperTitle=" + this.paperTitle + ", endTime=" + this.endTime + ", preventLeave=" + this.preventLeave + ")";
        }
    }

    public static ExaminationResultDto.ExaminationResultDtoBuilder builder() {
        return new ExaminationResultDto.ExaminationResultDtoBuilder();
    }

    public List<TkQuestionnaireQuestions> getQuestions() {
        return this.questions;
    }

    public Long getResultId() {
        return this.resultId;
    }

    public Long getPaperId() {
        return this.paperId;
    }

    /**
     * 实际答卷关联试卷的当前名称；不从考试配置推断历史试卷。
     */
    public String getPaperTitle() {
        return this.paperTitle;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 防切屏，开启后正式考试切屏或接听电话将自动交卷
     */
    public Boolean getPreventLeave() {
        return this.preventLeave;
    }

    public void setQuestions(final List<TkQuestionnaireQuestions> questions) {
        this.questions = questions;
    }

    public void setResultId(final Long resultId) {
        this.resultId = resultId;
    }

    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    /**
     * 实际答卷关联试卷的当前名称；不从考试配置推断历史试卷。
     */
    public void setPaperTitle(final String paperTitle) {
        this.paperTitle = paperTitle;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 防切屏，开启后正式考试切屏或接听电话将自动交卷
     */
    public void setPreventLeave(final Boolean preventLeave) {
        this.preventLeave = preventLeave;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ExaminationResultDto)) return false;
        final ExaminationResultDto other = (ExaminationResultDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$resultId = this.getResultId();
        final Object other$resultId = other.getResultId();
        if (this$resultId == null ? other$resultId != null : !this$resultId.equals(other$resultId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$preventLeave = this.getPreventLeave();
        final Object other$preventLeave = other.getPreventLeave();
        if (this$preventLeave == null ? other$preventLeave != null : !this$preventLeave.equals(other$preventLeave)) return false;
        final Object this$questions = this.getQuestions();
        final Object other$questions = other.getQuestions();
        if (this$questions == null ? other$questions != null : !this$questions.equals(other$questions)) return false;
        final Object this$paperTitle = this.getPaperTitle();
        final Object other$paperTitle = other.getPaperTitle();
        if (this$paperTitle == null ? other$paperTitle != null : !this$paperTitle.equals(other$paperTitle)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ExaminationResultDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $resultId = this.getResultId();
        result = result * PRIME + ($resultId == null ? 43 : $resultId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $preventLeave = this.getPreventLeave();
        result = result * PRIME + ($preventLeave == null ? 43 : $preventLeave.hashCode());
        final Object $questions = this.getQuestions();
        result = result * PRIME + ($questions == null ? 43 : $questions.hashCode());
        final Object $paperTitle = this.getPaperTitle();
        result = result * PRIME + ($paperTitle == null ? 43 : $paperTitle.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ExaminationResultDto(questions=" + this.getQuestions() + ", resultId=" + this.getResultId() + ", paperId=" + this.getPaperId() + ", paperTitle=" + this.getPaperTitle() + ", endTime=" + this.getEndTime() + ", preventLeave=" + this.getPreventLeave() + ")";
    }

    public ExaminationResultDto() {
    }

    public ExaminationResultDto(final List<TkQuestionnaireQuestions> questions, final Long resultId, final Long paperId, final String paperTitle, final Date endTime, final Boolean preventLeave) {
        this.questions = questions;
        this.resultId = resultId;
        this.paperId = paperId;
        this.paperTitle = paperTitle;
        this.endTime = endTime;
        this.preventLeave = preventLeave;
    }
}
