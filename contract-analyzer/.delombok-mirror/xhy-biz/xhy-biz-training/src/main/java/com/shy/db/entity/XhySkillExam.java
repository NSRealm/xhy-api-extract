package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 职业技能认定-考试批次
 */
@Table(name = "`xhy_skill_exam`")
public class XhySkillExam implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`title`")
    @NotBlank(groups = {Valid.Create.class, Valid.Update.class}, message = "title can\'t be null!")
    private String title;
    /**
     * 考试内容/介绍
     */
    @Column(name = "`exam_content`")
    private String examContent;
    @Column(name = "`exam_start_time`")
    private Date examStartTime;
    @Column(name = "`exam_end_time`")
    private Date examEndTime;
    /**
     * 0下线 1上线
     */
    @Column(name = "`publish_status`")
    private Boolean publishStatus;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private XhySignUpInfo signUpInfo;
    private static final long serialVersionUID = 1L;

    public XhySkillExam() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 考试内容/介绍
     */
    public String getExamContent() {
        return this.examContent;
    }

    public Date getExamStartTime() {
        return this.examStartTime;
    }

    public Date getExamEndTime() {
        return this.examEndTime;
    }

    /**
     * 0下线 1上线
     */
    public Boolean getPublishStatus() {
        return this.publishStatus;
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

    public XhySignUpInfo getSignUpInfo() {
        return this.signUpInfo;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 考试内容/介绍
     */
    public void setExamContent(final String examContent) {
        this.examContent = examContent;
    }

    public void setExamStartTime(final Date examStartTime) {
        this.examStartTime = examStartTime;
    }

    public void setExamEndTime(final Date examEndTime) {
        this.examEndTime = examEndTime;
    }

    /**
     * 0下线 1上线
     */
    public void setPublishStatus(final Boolean publishStatus) {
        this.publishStatus = publishStatus;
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

    public void setSignUpInfo(final XhySignUpInfo signUpInfo) {
        this.signUpInfo = signUpInfo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySkillExam)) return false;
        final XhySkillExam other = (XhySkillExam) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$publishStatus = this.getPublishStatus();
        final Object other$publishStatus = other.getPublishStatus();
        if (this$publishStatus == null ? other$publishStatus != null : !this$publishStatus.equals(other$publishStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$examContent = this.getExamContent();
        final Object other$examContent = other.getExamContent();
        if (this$examContent == null ? other$examContent != null : !this$examContent.equals(other$examContent)) return false;
        final Object this$examStartTime = this.getExamStartTime();
        final Object other$examStartTime = other.getExamStartTime();
        if (this$examStartTime == null ? other$examStartTime != null : !this$examStartTime.equals(other$examStartTime)) return false;
        final Object this$examEndTime = this.getExamEndTime();
        final Object other$examEndTime = other.getExamEndTime();
        if (this$examEndTime == null ? other$examEndTime != null : !this$examEndTime.equals(other$examEndTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$signUpInfo = this.getSignUpInfo();
        final Object other$signUpInfo = other.getSignUpInfo();
        if (this$signUpInfo == null ? other$signUpInfo != null : !this$signUpInfo.equals(other$signUpInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySkillExam;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $publishStatus = this.getPublishStatus();
        result = result * PRIME + ($publishStatus == null ? 43 : $publishStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $examContent = this.getExamContent();
        result = result * PRIME + ($examContent == null ? 43 : $examContent.hashCode());
        final Object $examStartTime = this.getExamStartTime();
        result = result * PRIME + ($examStartTime == null ? 43 : $examStartTime.hashCode());
        final Object $examEndTime = this.getExamEndTime();
        result = result * PRIME + ($examEndTime == null ? 43 : $examEndTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $signUpInfo = this.getSignUpInfo();
        result = result * PRIME + ($signUpInfo == null ? 43 : $signUpInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySkillExam(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", examContent=" + this.getExamContent() + ", examStartTime=" + this.getExamStartTime() + ", examEndTime=" + this.getExamEndTime() + ", publishStatus=" + this.getPublishStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", signUpInfo=" + this.getSignUpInfo() + ")";
    }
}
