package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_exercise`")
public class XhyExercise implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`questionnaire_ids`")
    private String questionnaireIds;
    /**
     * 练习题目来源：0 题库，1 试卷
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    /**
     * 练习试卷 id，多个逗号分隔，顺序即刷题顺序。source_type=1 时生效
     */
    @Column(name = "`paper_ids`")
    private String paperIds;
    @Column(name = "`open_on`")
    private Boolean openOn;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyExercise() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getQuestionnaireIds() {
        return this.questionnaireIds;
    }

    /**
     * 练习题目来源：0 题库，1 试卷
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    /**
     * 练习试卷 id，多个逗号分隔，顺序即刷题顺序。source_type=1 时生效
     */
    public String getPaperIds() {
        return this.paperIds;
    }

    public Boolean getOpenOn() {
        return this.openOn;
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

    public void setQuestionnaireIds(final String questionnaireIds) {
        this.questionnaireIds = questionnaireIds;
    }

    /**
     * 练习题目来源：0 题库，1 试卷
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    /**
     * 练习试卷 id，多个逗号分隔，顺序即刷题顺序。source_type=1 时生效
     */
    public void setPaperIds(final String paperIds) {
        this.paperIds = paperIds;
    }

    public void setOpenOn(final Boolean openOn) {
        this.openOn = openOn;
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
        if (!(o instanceof XhyExercise)) return false;
        final XhyExercise other = (XhyExercise) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$openOn = this.getOpenOn();
        final Object other$openOn = other.getOpenOn();
        if (this$openOn == null ? other$openOn != null : !this$openOn.equals(other$openOn)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$questionnaireIds = this.getQuestionnaireIds();
        final Object other$questionnaireIds = other.getQuestionnaireIds();
        if (this$questionnaireIds == null ? other$questionnaireIds != null : !this$questionnaireIds.equals(other$questionnaireIds)) return false;
        final Object this$paperIds = this.getPaperIds();
        final Object other$paperIds = other.getPaperIds();
        if (this$paperIds == null ? other$paperIds != null : !this$paperIds.equals(other$paperIds)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyExercise;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $openOn = this.getOpenOn();
        result = result * PRIME + ($openOn == null ? 43 : $openOn.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $questionnaireIds = this.getQuestionnaireIds();
        result = result * PRIME + ($questionnaireIds == null ? 43 : $questionnaireIds.hashCode());
        final Object $paperIds = this.getPaperIds();
        result = result * PRIME + ($paperIds == null ? 43 : $paperIds.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyExercise(id=" + this.getId() + ", shId=" + this.getShId() + ", questionnaireIds=" + this.getQuestionnaireIds() + ", sourceType=" + this.getSourceType() + ", paperIds=" + this.getPaperIds() + ", openOn=" + this.getOpenOn() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
