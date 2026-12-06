package com.shy.common.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 问卷信息dto
 * @author ：ZhaoYuhao
 * @date   ：2025/4/8 15:28
 */
public class QuestionnaireInfoDto implements Serializable {
    /**
     * 问卷id
     */
    private Integer questionnaireId;
    /**
     * 表单id
     */
    private Long formId;
    /**
     * 问卷调查主题
     */
    private String title;
    /**
     * 问卷提交记录id
     */
    private Long recordId;
    /**
     * 问卷类型
     */
    private Integer type;
    /**
     * 发布时间
     */
    private Date publishTime;
    /**
     * 开始时间
     */
    private Date startTime;
    /**
     * 结束时间
     */
    private Date endTime;

    public QuestionnaireInfoDto() {
    }

    /**
     * 问卷id
     */
    public Integer getQuestionnaireId() {
        return this.questionnaireId;
    }

    /**
     * 表单id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 问卷调查主题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 问卷提交记录id
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 问卷类型
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 发布时间
     */
    public Date getPublishTime() {
        return this.publishTime;
    }

    /**
     * 开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 问卷id
     */
    public void setQuestionnaireId(final Integer questionnaireId) {
        this.questionnaireId = questionnaireId;
    }

    /**
     * 表单id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 问卷调查主题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 问卷提交记录id
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 问卷类型
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 发布时间
     */
    public void setPublishTime(final Date publishTime) {
        this.publishTime = publishTime;
    }

    /**
     * 开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof QuestionnaireInfoDto)) return false;
        final QuestionnaireInfoDto other = (QuestionnaireInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$questionnaireId = this.getQuestionnaireId();
        final Object other$questionnaireId = other.getQuestionnaireId();
        if (this$questionnaireId == null ? other$questionnaireId != null : !this$questionnaireId.equals(other$questionnaireId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$publishTime = this.getPublishTime();
        final Object other$publishTime = other.getPublishTime();
        if (this$publishTime == null ? other$publishTime != null : !this$publishTime.equals(other$publishTime)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof QuestionnaireInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $questionnaireId = this.getQuestionnaireId();
        result = result * PRIME + ($questionnaireId == null ? 43 : $questionnaireId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $publishTime = this.getPublishTime();
        result = result * PRIME + ($publishTime == null ? 43 : $publishTime.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "QuestionnaireInfoDto(questionnaireId=" + this.getQuestionnaireId() + ", formId=" + this.getFormId() + ", title=" + this.getTitle() + ", recordId=" + this.getRecordId() + ", type=" + this.getType() + ", publishTime=" + this.getPublishTime() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ")";
    }
}
