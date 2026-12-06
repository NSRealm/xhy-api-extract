package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 职业技能认定-考卷
 */
@Table(name = "`xhy_skill_exam_paper`")
public class XhySkillExamPaper implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`exam_id`")
    @NotNull(groups = Valid.Create.class, message = "examId can\'t be null!")
    private Long examId;
    @Column(name = "`title`")
    @NotBlank(groups = Valid.Create.class, message = "title can\'t be null!")
    private String title;
    /**
     * 打分表单 form_id
     */
    @Column(name = "`form_id`")
    private Long formId;
    @Column(name = "`full_score`")
    private BigDecimal fullScore;
    @Column(name = "`pass_score`")
    private BigDecimal passScore;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhySkillExamPaper() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getExamId() {
        return this.examId;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 打分表单 form_id
     */
    public Long getFormId() {
        return this.formId;
    }

    public BigDecimal getFullScore() {
        return this.fullScore;
    }

    public BigDecimal getPassScore() {
        return this.passScore;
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

    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setExamId(final Long examId) {
        this.examId = examId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 打分表单 form_id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setFullScore(final BigDecimal fullScore) {
        this.fullScore = fullScore;
    }

    public void setPassScore(final BigDecimal passScore) {
        this.passScore = passScore;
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

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySkillExamPaper)) return false;
        final XhySkillExamPaper other = (XhySkillExamPaper) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$examId = this.getExamId();
        final Object other$examId = other.getExamId();
        if (this$examId == null ? other$examId != null : !this$examId.equals(other$examId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$fullScore = this.getFullScore();
        final Object other$fullScore = other.getFullScore();
        if (this$fullScore == null ? other$fullScore != null : !this$fullScore.equals(other$fullScore)) return false;
        final Object this$passScore = this.getPassScore();
        final Object other$passScore = other.getPassScore();
        if (this$passScore == null ? other$passScore != null : !this$passScore.equals(other$passScore)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySkillExamPaper;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $examId = this.getExamId();
        result = result * PRIME + ($examId == null ? 43 : $examId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $fullScore = this.getFullScore();
        result = result * PRIME + ($fullScore == null ? 43 : $fullScore.hashCode());
        final Object $passScore = this.getPassScore();
        result = result * PRIME + ($passScore == null ? 43 : $passScore.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySkillExamPaper(id=" + this.getId() + ", shId=" + this.getShId() + ", examId=" + this.getExamId() + ", title=" + this.getTitle() + ", formId=" + this.getFormId() + ", fullScore=" + this.getFullScore() + ", passScore=" + this.getPassScore() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
