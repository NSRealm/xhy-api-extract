package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_election_subject`")
public class XhyElectionSubject implements Serializable, TenantShIdBody {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotNull(message = "shId不能为空")
    @Column(name = "`sh_id`")
    private Integer shId;
    @NotNull(message = "electionId不能为空")
    @Column(name = "`election_id`")
    private Long electionId;
    /**
     * 候选对象
     */
    @NotNull(message = "subjectName不能为空")
    @Column(name = "`subject_name`")
    private String subjectName;
    /**
     * 候选对象详情描述
     */
    @Column(name = "`subject_desc`")
    private String subjectDesc;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Transient
    private Long answerId;

    public XhyElectionSubject() {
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

    /**
     * 候选对象
     */
    public String getSubjectName() {
        return this.subjectName;
    }

    /**
     * 候选对象详情描述
     */
    public String getSubjectDesc() {
        return this.subjectDesc;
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

    public Long getAnswerId() {
        return this.answerId;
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

    /**
     * 候选对象
     */
    public void setSubjectName(final String subjectName) {
        this.subjectName = subjectName;
    }

    /**
     * 候选对象详情描述
     */
    public void setSubjectDesc(final String subjectDesc) {
        this.subjectDesc = subjectDesc;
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

    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyElectionSubject)) return false;
        final XhyElectionSubject other = (XhyElectionSubject) o;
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
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$subjectName = this.getSubjectName();
        final Object other$subjectName = other.getSubjectName();
        if (this$subjectName == null ? other$subjectName != null : !this$subjectName.equals(other$subjectName)) return false;
        final Object this$subjectDesc = this.getSubjectDesc();
        final Object other$subjectDesc = other.getSubjectDesc();
        if (this$subjectDesc == null ? other$subjectDesc != null : !this$subjectDesc.equals(other$subjectDesc)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyElectionSubject;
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
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $subjectName = this.getSubjectName();
        result = result * PRIME + ($subjectName == null ? 43 : $subjectName.hashCode());
        final Object $subjectDesc = this.getSubjectDesc();
        result = result * PRIME + ($subjectDesc == null ? 43 : $subjectDesc.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyElectionSubject(id=" + this.getId() + ", shId=" + this.getShId() + ", electionId=" + this.getElectionId() + ", subjectName=" + this.getSubjectName() + ", subjectDesc=" + this.getSubjectDesc() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", answerId=" + this.getAnswerId() + ")";
    }
}
