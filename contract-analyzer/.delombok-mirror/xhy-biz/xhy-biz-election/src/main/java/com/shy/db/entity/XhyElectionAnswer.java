package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_election_answer`")
public class XhyElectionAnswer implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`record_id`")
    private Long recordId;
    /**
     * 选举ID
     */
    @Column(name = "`election_id`")
    private Long electionId;
    /**
     * 候选对象ID
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 提交人ID
     */
    @Column(name = "`user_id`")
    private Long userId;
    /**
     * 选票ID
     */
    @Column(name = "`option_id`")
    private Long optionId;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;

    @Transient
    public String getSubjectOption() {
        if (optionId != null && subjectId != null) {
            return subjectId + "_" + optionId;
        }
        return null;
    }

    @Transient
    public String getSubjectUser() {
        if (userId != null && subjectId != null) {
            return subjectId + "_" + userId;
        }
        return null;
    }

    public XhyElectionAnswer() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 选举ID
     */
    public Long getElectionId() {
        return this.electionId;
    }

    /**
     * 候选对象ID
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 提交人ID
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 选票ID
     */
    public Long getOptionId() {
        return this.optionId;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 选举ID
     */
    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    /**
     * 候选对象ID
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 提交人ID
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 选票ID
     */
    public void setOptionId(final Long optionId) {
        this.optionId = optionId;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyElectionAnswer)) return false;
        final XhyElectionAnswer other = (XhyElectionAnswer) o;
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
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$optionId = this.getOptionId();
        final Object other$optionId = other.getOptionId();
        if (this$optionId == null ? other$optionId != null : !this$optionId.equals(other$optionId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyElectionAnswer;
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
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $optionId = this.getOptionId();
        result = result * PRIME + ($optionId == null ? 43 : $optionId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyElectionAnswer(id=" + this.getId() + ", shId=" + this.getShId() + ", recordId=" + this.getRecordId() + ", electionId=" + this.getElectionId() + ", subjectId=" + this.getSubjectId() + ", userId=" + this.getUserId() + ", optionId=" + this.getOptionId() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
