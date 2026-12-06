package com.shy.common.bo;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class QuestionAndAnswerBo implements Serializable {
    //提问
    /**
     * 用户提问信息
     */
    private String question;
    //提问时间
    private Date questionTime;
    //回复
    /**
     * 秘书处回复信息
     */
    private String answer;
    //回复时间
    private Date replyTime;
    //回复人userId
    private Long replyUserId;
    //回复人用户名称
    private String replyUserName;
    /**
     * 图片地址 提问和回复都可携带
     */
    private List<String> pics;

    public QuestionAndAnswerBo() {
    }

    /**
     * 用户提问信息
     */
    public String getQuestion() {
        return this.question;
    }

    public Date getQuestionTime() {
        return this.questionTime;
    }

    /**
     * 秘书处回复信息
     */
    public String getAnswer() {
        return this.answer;
    }

    public Date getReplyTime() {
        return this.replyTime;
    }

    public Long getReplyUserId() {
        return this.replyUserId;
    }

    public String getReplyUserName() {
        return this.replyUserName;
    }

    /**
     * 图片地址 提问和回复都可携带
     */
    public List<String> getPics() {
        return this.pics;
    }

    /**
     * 用户提问信息
     */
    public void setQuestion(final String question) {
        this.question = question;
    }

    public void setQuestionTime(final Date questionTime) {
        this.questionTime = questionTime;
    }

    /**
     * 秘书处回复信息
     */
    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    public void setReplyTime(final Date replyTime) {
        this.replyTime = replyTime;
    }

    public void setReplyUserId(final Long replyUserId) {
        this.replyUserId = replyUserId;
    }

    public void setReplyUserName(final String replyUserName) {
        this.replyUserName = replyUserName;
    }

    /**
     * 图片地址 提问和回复都可携带
     */
    public void setPics(final List<String> pics) {
        this.pics = pics;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionAndAnswerBo)) return false;
        final QuestionAndAnswerBo other = (QuestionAndAnswerBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$replyUserId = this.getReplyUserId();
        final Object other$replyUserId = other.getReplyUserId();
        if (this$replyUserId == null ? other$replyUserId != null : !this$replyUserId.equals(other$replyUserId)) return false;
        final Object this$question = this.getQuestion();
        final Object other$question = other.getQuestion();
        if (this$question == null ? other$question != null : !this$question.equals(other$question)) return false;
        final Object this$questionTime = this.getQuestionTime();
        final Object other$questionTime = other.getQuestionTime();
        if (this$questionTime == null ? other$questionTime != null : !this$questionTime.equals(other$questionTime)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$replyTime = this.getReplyTime();
        final Object other$replyTime = other.getReplyTime();
        if (this$replyTime == null ? other$replyTime != null : !this$replyTime.equals(other$replyTime)) return false;
        final Object this$replyUserName = this.getReplyUserName();
        final Object other$replyUserName = other.getReplyUserName();
        if (this$replyUserName == null ? other$replyUserName != null : !this$replyUserName.equals(other$replyUserName)) return false;
        final Object this$pics = this.getPics();
        final Object other$pics = other.getPics();
        if (this$pics == null ? other$pics != null : !this$pics.equals(other$pics)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionAndAnswerBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $replyUserId = this.getReplyUserId();
        result = result * PRIME + ($replyUserId == null ? 43 : $replyUserId.hashCode());
        final Object $question = this.getQuestion();
        result = result * PRIME + ($question == null ? 43 : $question.hashCode());
        final Object $questionTime = this.getQuestionTime();
        result = result * PRIME + ($questionTime == null ? 43 : $questionTime.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $replyTime = this.getReplyTime();
        result = result * PRIME + ($replyTime == null ? 43 : $replyTime.hashCode());
        final Object $replyUserName = this.getReplyUserName();
        result = result * PRIME + ($replyUserName == null ? 43 : $replyUserName.hashCode());
        final Object $pics = this.getPics();
        result = result * PRIME + ($pics == null ? 43 : $pics.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionAndAnswerBo(question=" + this.getQuestion() + ", questionTime=" + this.getQuestionTime() + ", answer=" + this.getAnswer() + ", replyTime=" + this.getReplyTime() + ", replyUserId=" + this.getReplyUserId() + ", replyUserName=" + this.getReplyUserName() + ", pics=" + this.getPics() + ")";
    }
}
