package com.shy.db.dto;

import com.shy.common.bo.QuestionAndAnswerBo;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 咨询记录详情DTO
 */
@Schema(description = "咨询记录详情DTO")
public class MemberConsultDto implements Serializable {
    @Schema(description = "咨询记录id")
    private Long id;
    @Schema(description = "协会id")
    private Integer shId;
    @Schema(description = "咨询服务id")
    private Integer serviceId;
    @Schema(description = "咨询问题")
    private String question;
    @Schema(description = "接待人回复")
    private String answer;
    @Schema(description = "提问回答列表")
    private List<QuestionAndAnswerBo> questionAndAnswerList;
    @Schema(description = "会员评价服务得分")
    private Byte score;
    @Schema(description = "\'0 正常的服务窗口提交 1 产品展示的咨询提交 2 供求的咨询提交")
    private Integer subjectType;
    @Schema(description = "创建时间")
    private Date createTime;
    @Schema(description = "回复时间")
    private Date replyTime;
    @Schema(description = "是否为精选问答")
    private Boolean isQuality;


    public static class MemberConsultDtoBuilder {
        private Long id;
        private Integer shId;
        private Integer serviceId;
        private String question;
        private String answer;
        private List<QuestionAndAnswerBo> questionAndAnswerList;
        private Byte score;
        private Integer subjectType;
        private Date createTime;
        private Date replyTime;
        private Boolean isQuality;

        MemberConsultDtoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder serviceId(final Integer serviceId) {
            this.serviceId = serviceId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder question(final String question) {
            this.question = question;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder answer(final String answer) {
            this.answer = answer;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder questionAndAnswerList(final List<QuestionAndAnswerBo> questionAndAnswerList) {
            this.questionAndAnswerList = questionAndAnswerList;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder score(final Byte score) {
            this.score = score;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder subjectType(final Integer subjectType) {
            this.subjectType = subjectType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder createTime(final Date createTime) {
            this.createTime = createTime;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder replyTime(final Date replyTime) {
            this.replyTime = replyTime;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public MemberConsultDto.MemberConsultDtoBuilder isQuality(final Boolean isQuality) {
            this.isQuality = isQuality;
            return this;
        }

        public MemberConsultDto build() {
            return new MemberConsultDto(this.id, this.shId, this.serviceId, this.question, this.answer, this.questionAndAnswerList, this.score, this.subjectType, this.createTime, this.replyTime, this.isQuality);
        }

        @Override
        public String toString() {
            return "MemberConsultDto.MemberConsultDtoBuilder(id=" + this.id + ", shId=" + this.shId + ", serviceId=" + this.serviceId + ", question=" + this.question + ", answer=" + this.answer + ", questionAndAnswerList=" + this.questionAndAnswerList + ", score=" + this.score + ", subjectType=" + this.subjectType + ", createTime=" + this.createTime + ", replyTime=" + this.replyTime + ", isQuality=" + this.isQuality + ")";
        }
    }

    public static MemberConsultDto.MemberConsultDtoBuilder builder() {
        return new MemberConsultDto.MemberConsultDtoBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getServiceId() {
        return this.serviceId;
    }

    public String getQuestion() {
        return this.question;
    }

    public String getAnswer() {
        return this.answer;
    }

    public List<QuestionAndAnswerBo> getQuestionAndAnswerList() {
        return this.questionAndAnswerList;
    }

    public Byte getScore() {
        return this.score;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getReplyTime() {
        return this.replyTime;
    }

    public Boolean getIsQuality() {
        return this.isQuality;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setServiceId(final Integer serviceId) {
        this.serviceId = serviceId;
    }

    public void setQuestion(final String question) {
        this.question = question;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    public void setQuestionAndAnswerList(final List<QuestionAndAnswerBo> questionAndAnswerList) {
        this.questionAndAnswerList = questionAndAnswerList;
    }

    public void setScore(final Byte score) {
        this.score = score;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setReplyTime(final Date replyTime) {
        this.replyTime = replyTime;
    }

    public void setIsQuality(final Boolean isQuality) {
        this.isQuality = isQuality;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberConsultDto)) return false;
        final MemberConsultDto other = (MemberConsultDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$serviceId = this.getServiceId();
        final Object other$serviceId = other.getServiceId();
        if (this$serviceId == null ? other$serviceId != null : !this$serviceId.equals(other$serviceId)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$isQuality = this.getIsQuality();
        final Object other$isQuality = other.getIsQuality();
        if (this$isQuality == null ? other$isQuality != null : !this$isQuality.equals(other$isQuality)) return false;
        final Object this$question = this.getQuestion();
        final Object other$question = other.getQuestion();
        if (this$question == null ? other$question != null : !this$question.equals(other$question)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$questionAndAnswerList = this.getQuestionAndAnswerList();
        final Object other$questionAndAnswerList = other.getQuestionAndAnswerList();
        if (this$questionAndAnswerList == null ? other$questionAndAnswerList != null : !this$questionAndAnswerList.equals(other$questionAndAnswerList)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$replyTime = this.getReplyTime();
        final Object other$replyTime = other.getReplyTime();
        if (this$replyTime == null ? other$replyTime != null : !this$replyTime.equals(other$replyTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberConsultDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $serviceId = this.getServiceId();
        result = result * PRIME + ($serviceId == null ? 43 : $serviceId.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $isQuality = this.getIsQuality();
        result = result * PRIME + ($isQuality == null ? 43 : $isQuality.hashCode());
        final Object $question = this.getQuestion();
        result = result * PRIME + ($question == null ? 43 : $question.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $questionAndAnswerList = this.getQuestionAndAnswerList();
        result = result * PRIME + ($questionAndAnswerList == null ? 43 : $questionAndAnswerList.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $replyTime = this.getReplyTime();
        result = result * PRIME + ($replyTime == null ? 43 : $replyTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberConsultDto(id=" + this.getId() + ", shId=" + this.getShId() + ", serviceId=" + this.getServiceId() + ", question=" + this.getQuestion() + ", answer=" + this.getAnswer() + ", questionAndAnswerList=" + this.getQuestionAndAnswerList() + ", score=" + this.getScore() + ", subjectType=" + this.getSubjectType() + ", createTime=" + this.getCreateTime() + ", replyTime=" + this.getReplyTime() + ", isQuality=" + this.getIsQuality() + ")";
    }

    public MemberConsultDto() {
    }

    public MemberConsultDto(final Long id, final Integer shId, final Integer serviceId, final String question, final String answer, final List<QuestionAndAnswerBo> questionAndAnswerList, final Byte score, final Integer subjectType, final Date createTime, final Date replyTime, final Boolean isQuality) {
        this.id = id;
        this.shId = shId;
        this.serviceId = serviceId;
        this.question = question;
        this.answer = answer;
        this.questionAndAnswerList = questionAndAnswerList;
        this.score = score;
        this.subjectType = subjectType;
        this.createTime = createTime;
        this.replyTime = replyTime;
        this.isQuality = isQuality;
    }
}
