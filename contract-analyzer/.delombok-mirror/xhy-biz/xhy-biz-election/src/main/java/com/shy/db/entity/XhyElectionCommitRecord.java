package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Table(name = "`xhy_election_commit_record`")
public class XhyElectionCommitRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`election_id`")
    private Long electionId;
    @Column(name = "`user_id`")
    private Long userId;
    @Column(name = "`hand_sign_url`")
    private String handSignUrl;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private List<XhyElectionSubject> subjectList;

    public XhyElectionCommitRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getElectionId() {
        return this.electionId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getHandSignUrl() {
        return this.handSignUrl;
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

    public List<XhyElectionSubject> getSubjectList() {
        return this.subjectList;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setHandSignUrl(final String handSignUrl) {
        this.handSignUrl = handSignUrl;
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

    public void setSubjectList(final List<XhyElectionSubject> subjectList) {
        this.subjectList = subjectList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyElectionCommitRecord)) return false;
        final XhyElectionCommitRecord other = (XhyElectionCommitRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$electionId = this.getElectionId();
        final Object other$electionId = other.getElectionId();
        if (this$electionId == null ? other$electionId != null : !this$electionId.equals(other$electionId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$handSignUrl = this.getHandSignUrl();
        final Object other$handSignUrl = other.getHandSignUrl();
        if (this$handSignUrl == null ? other$handSignUrl != null : !this$handSignUrl.equals(other$handSignUrl)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$subjectList = this.getSubjectList();
        final Object other$subjectList = other.getSubjectList();
        if (this$subjectList == null ? other$subjectList != null : !this$subjectList.equals(other$subjectList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyElectionCommitRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $electionId = this.getElectionId();
        result = result * PRIME + ($electionId == null ? 43 : $electionId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $handSignUrl = this.getHandSignUrl();
        result = result * PRIME + ($handSignUrl == null ? 43 : $handSignUrl.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $subjectList = this.getSubjectList();
        result = result * PRIME + ($subjectList == null ? 43 : $subjectList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyElectionCommitRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", electionId=" + this.getElectionId() + ", userId=" + this.getUserId() + ", handSignUrl=" + this.getHandSignUrl() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", subjectList=" + this.getSubjectList() + ")";
    }
}
