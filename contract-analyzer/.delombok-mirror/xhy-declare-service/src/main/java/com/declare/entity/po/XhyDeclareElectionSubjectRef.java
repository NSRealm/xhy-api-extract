package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

@TableName("xhy_declare_election_subject_ref")
public class XhyDeclareElectionSubjectRef implements Serializable {
    private Long id;
    private Integer shId;
    private Long electionId;
    private Long subjectId;
    private Long recordId;
    private Long resultTypeIdSnapshot;
    private String resultTypeNameSnapshot;
    private Boolean resultModified;
    private Integer sortOrder;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;

    public XhyDeclareElectionSubjectRef() {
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

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Long getRecordId() {
        return this.recordId;
    }

    public Long getResultTypeIdSnapshot() {
        return this.resultTypeIdSnapshot;
    }

    public String getResultTypeNameSnapshot() {
        return this.resultTypeNameSnapshot;
    }

    public Boolean getResultModified() {
        return this.resultModified;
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

    public void setElectionId(final Long electionId) {
        this.electionId = electionId;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    public void setResultTypeIdSnapshot(final Long resultTypeIdSnapshot) {
        this.resultTypeIdSnapshot = resultTypeIdSnapshot;
    }

    public void setResultTypeNameSnapshot(final String resultTypeNameSnapshot) {
        this.resultTypeNameSnapshot = resultTypeNameSnapshot;
    }

    public void setResultModified(final Boolean resultModified) {
        this.resultModified = resultModified;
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
        if (!(o instanceof XhyDeclareElectionSubjectRef)) return false;
        final XhyDeclareElectionSubjectRef other = (XhyDeclareElectionSubjectRef) o;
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
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$resultTypeIdSnapshot = this.getResultTypeIdSnapshot();
        final Object other$resultTypeIdSnapshot = other.getResultTypeIdSnapshot();
        if (this$resultTypeIdSnapshot == null ? other$resultTypeIdSnapshot != null : !this$resultTypeIdSnapshot.equals(other$resultTypeIdSnapshot)) return false;
        final Object this$resultModified = this.getResultModified();
        final Object other$resultModified = other.getResultModified();
        if (this$resultModified == null ? other$resultModified != null : !this$resultModified.equals(other$resultModified)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$resultTypeNameSnapshot = this.getResultTypeNameSnapshot();
        final Object other$resultTypeNameSnapshot = other.getResultTypeNameSnapshot();
        if (this$resultTypeNameSnapshot == null ? other$resultTypeNameSnapshot != null : !this$resultTypeNameSnapshot.equals(other$resultTypeNameSnapshot)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyDeclareElectionSubjectRef;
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
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $resultTypeIdSnapshot = this.getResultTypeIdSnapshot();
        result = result * PRIME + ($resultTypeIdSnapshot == null ? 43 : $resultTypeIdSnapshot.hashCode());
        final Object $resultModified = this.getResultModified();
        result = result * PRIME + ($resultModified == null ? 43 : $resultModified.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $resultTypeNameSnapshot = this.getResultTypeNameSnapshot();
        result = result * PRIME + ($resultTypeNameSnapshot == null ? 43 : $resultTypeNameSnapshot.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyDeclareElectionSubjectRef(id=" + this.getId() + ", shId=" + this.getShId() + ", electionId=" + this.getElectionId() + ", subjectId=" + this.getSubjectId() + ", recordId=" + this.getRecordId() + ", resultTypeIdSnapshot=" + this.getResultTypeIdSnapshot() + ", resultTypeNameSnapshot=" + this.getResultTypeNameSnapshot() + ", resultModified=" + this.getResultModified() + ", sortOrder=" + this.getSortOrder() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
