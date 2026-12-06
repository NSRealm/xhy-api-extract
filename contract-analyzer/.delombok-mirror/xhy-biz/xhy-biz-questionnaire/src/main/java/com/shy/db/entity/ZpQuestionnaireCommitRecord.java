package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.shy.common.annotation.Desensitization;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.itfc.TaskCommitSupport;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_questionnaire_commit_record`")
public class ZpQuestionnaireCommitRecord implements Serializable, TaskCommitSupport {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "SELECT LAST_INSERT_ID()")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`open_id`")
    @JsonIgnore
    private String openId;
    @Column(name = "`questionnaire_id`")
    @NotNull
    private Integer questionnaireId;
    /**
     * 答题用时，单位秒，由前端按本次打开计时后提交；每次提交（含再次提交、覆盖提交）重新写入
     */
    @Column(name = "`time_used`")
    private Integer timeUsed;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Long formId;
    @Transient
    @NotNull
    private List<FormFieldBo> answers;
    @Transient
    private Long executorId;
    /**
     * 是否再次提交（与前端 hasAgain 对应）。
     */
    @Transient
    private Boolean again;
    private static final long serialVersionUID = 1L;

    /**
     * 兼容 3.2.3
     */
    public Long getRecordId() {
        return id;
    }

    public ZpQuestionnaireCommitRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getOpenId() {
        return this.openId;
    }

    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 答题用时，单位秒，由前端按本次打开计时后提交；每次提交（含再次提交、覆盖提交）重新写入
     */
    public Integer getTimeUsed() {
        return this.timeUsed;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Long getFormId() {
        return this.formId;
    }

    public List<FormFieldBo> getAnswers() {
        return this.answers;
    }

    public Long getExecutorId() {
        return this.executorId;
    }

    /**
     * 是否再次提交（与前端 hasAgain 对应）。
     */
    public Boolean getAgain() {
        return this.again;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    @JsonIgnore
    public void setOpenId(final String openId) {
        this.openId = openId;
    }

    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 答题用时，单位秒，由前端按本次打开计时后提交；每次提交（含再次提交、覆盖提交）重新写入
     */
    public void setTimeUsed(final Integer timeUsed) {
        this.timeUsed = timeUsed;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setAnswers(final List<FormFieldBo> answers) {
        this.answers = answers;
    }

    public void setExecutorId(final Long executorId) {
        this.executorId = executorId;
    }

    /**
     * 是否再次提交（与前端 hasAgain 对应）。
     */
    public void setAgain(final Boolean again) {
        this.again = again;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpQuestionnaireCommitRecord)) return false;
        final ZpQuestionnaireCommitRecord other = (ZpQuestionnaireCommitRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$timeUsed = this.getTimeUsed();
        final Object other$timeUsed = other.getTimeUsed();
        if (this$timeUsed == null ? other$timeUsed != null : !this$timeUsed.equals(other$timeUsed)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$executorId = this.getExecutorId();
        final Object other$executorId = other.getExecutorId();
        if (this$executorId == null ? other$executorId != null : !this$executorId.equals(other$executorId)) return false;
        final Object this$again = this.getAgain();
        final Object other$again = other.getAgain();
        if (this$again == null ? other$again != null : !this$again.equals(other$again)) return false;
        final Object this$openId = this.getOpenId();
        final Object other$openId = other.getOpenId();
        if (this$openId == null ? other$openId != null : !this$openId.equals(other$openId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$answers = this.getAnswers();
        final Object other$answers = other.getAnswers();
        if (this$answers == null ? other$answers != null : !this$answers.equals(other$answers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpQuestionnaireCommitRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $timeUsed = this.getTimeUsed();
        result = result * PRIME + ($timeUsed == null ? 43 : $timeUsed.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $executorId = this.getExecutorId();
        result = result * PRIME + ($executorId == null ? 43 : $executorId.hashCode());
        final Object $again = this.getAgain();
        result = result * PRIME + ($again == null ? 43 : $again.hashCode());
        final Object $openId = this.getOpenId();
        result = result * PRIME + ($openId == null ? 43 : $openId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $answers = this.getAnswers();
        result = result * PRIME + ($answers == null ? 43 : $answers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpQuestionnaireCommitRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", openId=" + this.getOpenId() + ", questionnaireId=" + this.getQuestionnaireId() + ", timeUsed=" + this.getTimeUsed() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", formId=" + this.getFormId() + ", answers=" + this.getAnswers() + ", executorId=" + this.getExecutorId() + ", again=" + this.getAgain() + ")";
    }
}
