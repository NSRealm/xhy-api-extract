package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 任职投票组关联：机构 + 发起时届数 ↔ 通用表决分组。
 * 只做关联，不存候选人/表决事项映射（事项名称直接取 zp_vote.title）。
 */
@Table(name = "`xhy_member_offer_vote`")
public class XhyMemberOfferVote implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 分支机构id，总会为0
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 发起时机构当前届id（xhy_org_session.id），未配置当前届时为空
     */
    @Column(name = "`session_id`")
    private Long sessionId;
    /**
     * 发起时机构当前届数（xhy_org_session.session_num），未配置当前届时为空
     */
    @Column(name = "`session_num`")
    private Integer sessionNum;
    /**
     * 通用表决分组id（xhy_vote_group.id）
     */
    @Column(name = "`group_id`")
    private Long groupId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;

    public XhyMemberOfferVote() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分支机构id，总会为0
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 发起时机构当前届id（xhy_org_session.id），未配置当前届时为空
     */
    public Long getSessionId() {
        return this.sessionId;
    }

    /**
     * 发起时机构当前届数（xhy_org_session.session_num），未配置当前届时为空
     */
    public Integer getSessionNum() {
        return this.sessionNum;
    }

    /**
     * 通用表决分组id（xhy_vote_group.id）
     */
    public Long getGroupId() {
        return this.groupId;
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

    /**
     * 分支机构id，总会为0
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 发起时机构当前届id（xhy_org_session.id），未配置当前届时为空
     */
    public void setSessionId(final Long sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * 发起时机构当前届数（xhy_org_session.session_num），未配置当前届时为空
     */
    public void setSessionNum(final Integer sessionNum) {
        this.sessionNum = sessionNum;
    }

    /**
     * 通用表决分组id（xhy_vote_group.id）
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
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
        if (!(o instanceof XhyMemberOfferVote)) return false;
        final XhyMemberOfferVote other = (XhyMemberOfferVote) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$sessionId = this.getSessionId();
        final Object other$sessionId = other.getSessionId();
        if (this$sessionId == null ? other$sessionId != null : !this$sessionId.equals(other$sessionId)) return false;
        final Object this$sessionNum = this.getSessionNum();
        final Object other$sessionNum = other.getSessionNum();
        if (this$sessionNum == null ? other$sessionNum != null : !this$sessionNum.equals(other$sessionNum)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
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
        return other instanceof XhyMemberOfferVote;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $sessionId = this.getSessionId();
        result = result * PRIME + ($sessionId == null ? 43 : $sessionId.hashCode());
        final Object $sessionNum = this.getSessionNum();
        result = result * PRIME + ($sessionNum == null ? 43 : $sessionNum.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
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
        return "XhyMemberOfferVote(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", sessionId=" + this.getSessionId() + ", sessionNum=" + this.getSessionNum() + ", groupId=" + this.getGroupId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
