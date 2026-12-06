package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_process_group_user`")
public class XhyProcessGroupUser implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 流程用户组ID
     */
    @Column(name = "`group_id`")
    private Long groupId;
    /**
     * 用户ID / 单位ID
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 是否为校对员
     */
    @Column(name = "`is_checker`")
    private Boolean isChecker;
    /**
     * 是否为主评
     */
    @Column(name = "`is_leader`")
    private Boolean isLeader;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyProcessGroupUser() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程用户组ID
     */
    public Long getGroupId() {
        return this.groupId;
    }

    /**
     * 用户ID / 单位ID
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 是否为校对员
     */
    public Boolean getIsChecker() {
        return this.isChecker;
    }

    /**
     * 是否为主评
     */
    public Boolean getIsLeader() {
        return this.isLeader;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程用户组ID
     */
    public void setGroupId(final Long groupId) {
        this.groupId = groupId;
    }

    /**
     * 用户ID / 单位ID
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 是否为校对员
     */
    public void setIsChecker(final Boolean isChecker) {
        this.isChecker = isChecker;
    }

    /**
     * 是否为主评
     */
    public void setIsLeader(final Boolean isLeader) {
        this.isLeader = isLeader;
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
        if (!(o instanceof XhyProcessGroupUser)) return false;
        final XhyProcessGroupUser other = (XhyProcessGroupUser) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$groupId = this.getGroupId();
        final Object other$groupId = other.getGroupId();
        if (this$groupId == null ? other$groupId != null : !this$groupId.equals(other$groupId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$isChecker = this.getIsChecker();
        final Object other$isChecker = other.getIsChecker();
        if (this$isChecker == null ? other$isChecker != null : !this$isChecker.equals(other$isChecker)) return false;
        final Object this$isLeader = this.getIsLeader();
        final Object other$isLeader = other.getIsLeader();
        if (this$isLeader == null ? other$isLeader != null : !this$isLeader.equals(other$isLeader)) return false;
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
        return other instanceof XhyProcessGroupUser;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $groupId = this.getGroupId();
        result = result * PRIME + ($groupId == null ? 43 : $groupId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $isChecker = this.getIsChecker();
        result = result * PRIME + ($isChecker == null ? 43 : $isChecker.hashCode());
        final Object $isLeader = this.getIsLeader();
        result = result * PRIME + ($isLeader == null ? 43 : $isLeader.hashCode());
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
        return "XhyProcessGroupUser(id=" + this.getId() + ", shId=" + this.getShId() + ", groupId=" + this.getGroupId() + ", subjectId=" + this.getSubjectId() + ", isChecker=" + this.getIsChecker() + ", isLeader=" + this.getIsLeader() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
