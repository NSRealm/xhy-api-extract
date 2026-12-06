package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_task`")
public class XhyTask implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 任务关联类型
     */
    @Column(name = "`link_type`")
    @NotNull(message = "linkType不能为空")
    private Integer linkType;
    /**
     * 任务关联功能的id
     */
    @Column(name = "`link_id`")
    private Long linkId;
    /**
     * 表决任务业务类型：finalCommentVote 终评议事表决 / normalVote 普通议事表决。
     * 由表决侧在创建任务时写入（冗余字段），task 域无需反查表决域即可区分终评任务
     */
    @Column(name = "`source_biz_type`")
    private String sourceBizType;
    @Column(name = "`title`")
    @NotBlank(message = "title不能为空")
    private String title;
    @Column(name = "`start_time`")
    private Date startTime;
    @Column(name = "`end_time`")
    @NotNull(message = "endTime不能为空")
    private Date endTime;
    /**
     * 执行对象 0用户 1会员 2任职 3分支机构 4用户组 5专家组
     */
    @Column(name = "`execute_type`")
    @NotNull(message = "executeType不能为空")
    private Integer executeType;
    /**
     * 组织架构id，历史字段。新逻辑优先使用 targetId。
     */
    @Column(name = "`org_id`")
    private Integer orgId;
    /**
     * 执行目标id：组织架构id/分支机构id/用户组id
     */
    @Column(name = "`target_id`")
    private Long targetId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyTask() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 任务关联类型
     */
    public Integer getLinkType() {
        return this.linkType;
    }

    /**
     * 任务关联功能的id
     */
    public Long getLinkId() {
        return this.linkId;
    }

    /**
     * 表决任务业务类型：finalCommentVote 终评议事表决 / normalVote 普通议事表决。
     * 由表决侧在创建任务时写入（冗余字段），task 域无需反查表决域即可区分终评任务
     */
    public String getSourceBizType() {
        return this.sourceBizType;
    }

    public String getTitle() {
        return this.title;
    }

    public Date getStartTime() {
        return this.startTime;
    }

    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 执行对象 0用户 1会员 2任职 3分支机构 4用户组 5专家组
     */
    public Integer getExecuteType() {
        return this.executeType;
    }

    /**
     * 组织架构id，历史字段。新逻辑优先使用 targetId。
     */
    public Integer getOrgId() {
        return this.orgId;
    }

    /**
     * 执行目标id：组织架构id/分支机构id/用户组id
     */
    public Long getTargetId() {
        return this.targetId;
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
     * 任务关联类型
     */
    public void setLinkType(final Integer linkType) {
        this.linkType = linkType;
    }

    /**
     * 任务关联功能的id
     */
    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    /**
     * 表决任务业务类型：finalCommentVote 终评议事表决 / normalVote 普通议事表决。
     * 由表决侧在创建任务时写入（冗余字段），task 域无需反查表决域即可区分终评任务
     */
    public void setSourceBizType(final String sourceBizType) {
        this.sourceBizType = sourceBizType;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 执行对象 0用户 1会员 2任职 3分支机构 4用户组 5专家组
     */
    public void setExecuteType(final Integer executeType) {
        this.executeType = executeType;
    }

    /**
     * 组织架构id，历史字段。新逻辑优先使用 targetId。
     */
    public void setOrgId(final Integer orgId) {
        this.orgId = orgId;
    }

    /**
     * 执行目标id：组织架构id/分支机构id/用户组id
     */
    public void setTargetId(final Long targetId) {
        this.targetId = targetId;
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
        if (!(o instanceof XhyTask)) return false;
        final XhyTask other = (XhyTask) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$linkType = this.getLinkType();
        final Object other$linkType = other.getLinkType();
        if (this$linkType == null ? other$linkType != null : !this$linkType.equals(other$linkType)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        final Object this$executeType = this.getExecuteType();
        final Object other$executeType = other.getExecuteType();
        if (this$executeType == null ? other$executeType != null : !this$executeType.equals(other$executeType)) return false;
        final Object this$orgId = this.getOrgId();
        final Object other$orgId = other.getOrgId();
        if (this$orgId == null ? other$orgId != null : !this$orgId.equals(other$orgId)) return false;
        final Object this$targetId = this.getTargetId();
        final Object other$targetId = other.getTargetId();
        if (this$targetId == null ? other$targetId != null : !this$targetId.equals(other$targetId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$sourceBizType = this.getSourceBizType();
        final Object other$sourceBizType = other.getSourceBizType();
        if (this$sourceBizType == null ? other$sourceBizType != null : !this$sourceBizType.equals(other$sourceBizType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyTask;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $linkType = this.getLinkType();
        result = result * PRIME + ($linkType == null ? 43 : $linkType.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $executeType = this.getExecuteType();
        result = result * PRIME + ($executeType == null ? 43 : $executeType.hashCode());
        final Object $orgId = this.getOrgId();
        result = result * PRIME + ($orgId == null ? 43 : $orgId.hashCode());
        final Object $targetId = this.getTargetId();
        result = result * PRIME + ($targetId == null ? 43 : $targetId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $sourceBizType = this.getSourceBizType();
        result = result * PRIME + ($sourceBizType == null ? 43 : $sourceBizType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyTask(id=" + this.getId() + ", shId=" + this.getShId() + ", linkType=" + this.getLinkType() + ", linkId=" + this.getLinkId() + ", sourceBizType=" + this.getSourceBizType() + ", title=" + this.getTitle() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", executeType=" + this.getExecuteType() + ", orgId=" + this.getOrgId() + ", targetId=" + this.getTargetId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
