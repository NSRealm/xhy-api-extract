package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 职业技能认定-评分明细（一行一个评分字段）
 */
@Table(name = "`xhy_skill_exam_score`")
public class XhySkillExamScore implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`exam_user_id`")
    private Long examUserId;
    @Column(name = "`exam_id`")
    private Long examId;
    @Column(name = "`paper_id`")
    private Long paperId;
    /**
     * form_page 大题 id
     */
    @Column(name = "`page_id`")
    private Long pageId;
    /**
     * 评分字段 id（xhy_form_field.id）
     */
    @Column(name = "`field_id`")
    private Long fieldId;
    @Column(name = "`examiner_user_id`")
    private Long examinerUserId;
    /**
     * 字段满分上限
     */
    @Column(name = "`max_score`")
    private BigDecimal maxScore;
    /**
     * 字段得分
     */
    @Column(name = "`field_score`")
    private BigDecimal fieldScore;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String pageName;
    @Transient
    private String fieldName;
    @Transient
    private String examinerName;
    @Transient
    private List<?> formAnswers;
    /**
     * 兼容旧前端：大题页汇总得分
     */
    @Transient
    private BigDecimal pageScore;
    private static final long serialVersionUID = 1L;

    public XhySkillExamScore() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExamUserId() {
        return this.examUserId;
    }

    public Long getExamId() {
        return this.examId;
    }

    public Long getPaperId() {
        return this.paperId;
    }

    /**
     * form_page 大题 id
     */
    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 评分字段 id（xhy_form_field.id）
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    public Long getExaminerUserId() {
        return this.examinerUserId;
    }

    /**
     * 字段满分上限
     */
    public BigDecimal getMaxScore() {
        return this.maxScore;
    }

    /**
     * 字段得分
     */
    public BigDecimal getFieldScore() {
        return this.fieldScore;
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

    public String getPageName() {
        return this.pageName;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getExaminerName() {
        return this.examinerName;
    }

    public List<?> getFormAnswers() {
        return this.formAnswers;
    }

    /**
     * 兼容旧前端：大题页汇总得分
     */
    public BigDecimal getPageScore() {
        return this.pageScore;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExamUserId(final Long examUserId) {
        this.examUserId = examUserId;
    }

    public void setExamId(final Long examId) {
        this.examId = examId;
    }

    public void setPaperId(final Long paperId) {
        this.paperId = paperId;
    }

    /**
     * form_page 大题 id
     */
    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 评分字段 id（xhy_form_field.id）
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    public void setExaminerUserId(final Long examinerUserId) {
        this.examinerUserId = examinerUserId;
    }

    /**
     * 字段满分上限
     */
    public void setMaxScore(final BigDecimal maxScore) {
        this.maxScore = maxScore;
    }

    /**
     * 字段得分
     */
    public void setFieldScore(final BigDecimal fieldScore) {
        this.fieldScore = fieldScore;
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

    public void setPageName(final String pageName) {
        this.pageName = pageName;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setExaminerName(final String examinerName) {
        this.examinerName = examinerName;
    }

    public void setFormAnswers(final List<?> formAnswers) {
        this.formAnswers = formAnswers;
    }

    /**
     * 兼容旧前端：大题页汇总得分
     */
    public void setPageScore(final BigDecimal pageScore) {
        this.pageScore = pageScore;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySkillExamScore)) return false;
        final XhySkillExamScore other = (XhySkillExamScore) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examUserId = this.getExamUserId();
        final Object other$examUserId = other.getExamUserId();
        if (this$examUserId == null ? other$examUserId != null : !this$examUserId.equals(other$examUserId)) return false;
        final Object this$examId = this.getExamId();
        final Object other$examId = other.getExamId();
        if (this$examId == null ? other$examId != null : !this$examId.equals(other$examId)) return false;
        final Object this$paperId = this.getPaperId();
        final Object other$paperId = other.getPaperId();
        if (this$paperId == null ? other$paperId != null : !this$paperId.equals(other$paperId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$examinerUserId = this.getExaminerUserId();
        final Object other$examinerUserId = other.getExaminerUserId();
        if (this$examinerUserId == null ? other$examinerUserId != null : !this$examinerUserId.equals(other$examinerUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$maxScore = this.getMaxScore();
        final Object other$maxScore = other.getMaxScore();
        if (this$maxScore == null ? other$maxScore != null : !this$maxScore.equals(other$maxScore)) return false;
        final Object this$fieldScore = this.getFieldScore();
        final Object other$fieldScore = other.getFieldScore();
        if (this$fieldScore == null ? other$fieldScore != null : !this$fieldScore.equals(other$fieldScore)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$pageName = this.getPageName();
        final Object other$pageName = other.getPageName();
        if (this$pageName == null ? other$pageName != null : !this$pageName.equals(other$pageName)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$examinerName = this.getExaminerName();
        final Object other$examinerName = other.getExaminerName();
        if (this$examinerName == null ? other$examinerName != null : !this$examinerName.equals(other$examinerName)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        final Object this$pageScore = this.getPageScore();
        final Object other$pageScore = other.getPageScore();
        if (this$pageScore == null ? other$pageScore != null : !this$pageScore.equals(other$pageScore)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySkillExamScore;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examUserId = this.getExamUserId();
        result = result * PRIME + ($examUserId == null ? 43 : $examUserId.hashCode());
        final Object $examId = this.getExamId();
        result = result * PRIME + ($examId == null ? 43 : $examId.hashCode());
        final Object $paperId = this.getPaperId();
        result = result * PRIME + ($paperId == null ? 43 : $paperId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $examinerUserId = this.getExaminerUserId();
        result = result * PRIME + ($examinerUserId == null ? 43 : $examinerUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $maxScore = this.getMaxScore();
        result = result * PRIME + ($maxScore == null ? 43 : $maxScore.hashCode());
        final Object $fieldScore = this.getFieldScore();
        result = result * PRIME + ($fieldScore == null ? 43 : $fieldScore.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $pageName = this.getPageName();
        result = result * PRIME + ($pageName == null ? 43 : $pageName.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $examinerName = this.getExaminerName();
        result = result * PRIME + ($examinerName == null ? 43 : $examinerName.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        final Object $pageScore = this.getPageScore();
        result = result * PRIME + ($pageScore == null ? 43 : $pageScore.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySkillExamScore(id=" + this.getId() + ", shId=" + this.getShId() + ", examUserId=" + this.getExamUserId() + ", examId=" + this.getExamId() + ", paperId=" + this.getPaperId() + ", pageId=" + this.getPageId() + ", fieldId=" + this.getFieldId() + ", examinerUserId=" + this.getExaminerUserId() + ", maxScore=" + this.getMaxScore() + ", fieldScore=" + this.getFieldScore() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", pageName=" + this.getPageName() + ", fieldName=" + this.getFieldName() + ", examinerName=" + this.getExaminerName() + ", formAnswers=" + this.getFormAnswers() + ", pageScore=" + this.getPageScore() + ")";
    }
}
