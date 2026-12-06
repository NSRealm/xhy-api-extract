package com.shy.db.entity;

import com.shy.common.enums.AuditSubjectOperateEnum;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_audit_record`")
public class XhyAuditRecord implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 分会id
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 审核主体标题
     */
    @Column(name = "`title`")
    private String title;
    /**
     * 提交人id
     */
    @Column(name = "`commit_user`")
    private Long commitUser;
    /**
     * 审核人id
     */
    @Column(name = "`audit_user`")
    private Long auditUser;
    /**
     * 待审核主体id
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 审核记录类型 1 新闻 后续拓展
     * @see AuditSubjectOperateEnum
     */
    @Column(name = "`subject_type`")
    private Integer subjectType;
    /**
     * 操作类型 1-添加 2-编辑 3-删除
     */
    @Column(name = "`operate_type`")
    private Integer operateType;
    /**
     * 审核状态 -1 驳回 0待审核 1通过
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 驳回理由
     */
    @Column(name = "`reject_reason`")
    private String rejectReason;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private Long mcId;
    private static final long serialVersionUID = 1L;

    public XhyAuditRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 分会id
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 审核主体标题
     */
    public String getTitle() {
        return this.title;
    }

    /**
     * 提交人id
     */
    public Long getCommitUser() {
        return this.commitUser;
    }

    /**
     * 审核人id
     */
    public Long getAuditUser() {
        return this.auditUser;
    }

    /**
     * 待审核主体id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 审核记录类型 1 新闻 后续拓展
     * @see AuditSubjectOperateEnum
     */
    public Integer getSubjectType() {
        return this.subjectType;
    }

    /**
     * 操作类型 1-添加 2-编辑 3-删除
     */
    public Integer getOperateType() {
        return this.operateType;
    }

    /**
     * 审核状态 -1 驳回 0待审核 1通过
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 驳回理由
     */
    public String getRejectReason() {
        return this.rejectReason;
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

    public Long getMcId() {
        return this.mcId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 分会id
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 审核主体标题
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 提交人id
     */
    public void setCommitUser(final Long commitUser) {
        this.commitUser = commitUser;
    }

    /**
     * 审核人id
     */
    public void setAuditUser(final Long auditUser) {
        this.auditUser = auditUser;
    }

    /**
     * 待审核主体id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 审核记录类型 1 新闻 后续拓展
     * @see AuditSubjectOperateEnum
     */
    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    /**
     * 操作类型 1-添加 2-编辑 3-删除
     */
    public void setOperateType(final Integer operateType) {
        this.operateType = operateType;
    }

    /**
     * 审核状态 -1 驳回 0待审核 1通过
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 驳回理由
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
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

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyAuditRecord)) return false;
        final XhyAuditRecord other = (XhyAuditRecord) o;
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
        final Object this$commitUser = this.getCommitUser();
        final Object other$commitUser = other.getCommitUser();
        if (this$commitUser == null ? other$commitUser != null : !this$commitUser.equals(other$commitUser)) return false;
        final Object this$auditUser = this.getAuditUser();
        final Object other$auditUser = other.getAuditUser();
        if (this$auditUser == null ? other$auditUser != null : !this$auditUser.equals(other$auditUser)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$operateType = this.getOperateType();
        final Object other$operateType = other.getOperateType();
        if (this$operateType == null ? other$operateType != null : !this$operateType.equals(other$operateType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyAuditRecord;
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
        final Object $commitUser = this.getCommitUser();
        result = result * PRIME + ($commitUser == null ? 43 : $commitUser.hashCode());
        final Object $auditUser = this.getAuditUser();
        result = result * PRIME + ($auditUser == null ? 43 : $auditUser.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $operateType = this.getOperateType();
        result = result * PRIME + ($operateType == null ? 43 : $operateType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyAuditRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", branchId=" + this.getBranchId() + ", title=" + this.getTitle() + ", commitUser=" + this.getCommitUser() + ", auditUser=" + this.getAuditUser() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", operateType=" + this.getOperateType() + ", auditStatus=" + this.getAuditStatus() + ", rejectReason=" + this.getRejectReason() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", mcId=" + this.getMcId() + ")";
    }
}
