package com.shy.db.entity;

import java.io.Serializable;
import java.util.Date;
import javax.persistence.*;

@Table(name = "`xhy_oa_apply`")
public class xhyOaApply implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 流程ID
     */
    @Column(name = "`process_id`")
    private Long processId;
    /**
     * 申请用户ID
     */
    @Column(name = "`apply_user`")
    private Long applyUser;
    /**
     * 表单ID
     */
    @Column(name = "`apply_template_id`")
    private Long applyTemplateId;
    /**
     * 申请事项
     */
    @Column(name = "`apply_reason`")
    private String applyReason;
    /**
     * 申请附件
     */
    @Column(name = "`attachment`")
    private String attachment;
    /**
     * 发起分会id：0=总会，>0=具体分支机构。
     * 提交时由登录身份的当前机构写入，运行期「分支机构任职/管理员」节点据此取人。
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    @Column(name = "`status`")
    private Integer status;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public xhyOaApply() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 申请用户ID
     */
    public Long getApplyUser() {
        return this.applyUser;
    }

    /**
     * 表单ID
     */
    public Long getApplyTemplateId() {
        return this.applyTemplateId;
    }

    /**
     * 申请事项
     */
    public String getApplyReason() {
        return this.applyReason;
    }

    /**
     * 申请附件
     */
    public String getAttachment() {
        return this.attachment;
    }

    /**
     * 发起分会id：0=总会，>0=具体分支机构。
     * 提交时由登录身份的当前机构写入，运行期「分支机构任职/管理员」节点据此取人。
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    public Integer getStatus() {
        return this.status;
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
     * 流程ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 申请用户ID
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
    }

    /**
     * 表单ID
     */
    public void setApplyTemplateId(final Long applyTemplateId) {
        this.applyTemplateId = applyTemplateId;
    }

    /**
     * 申请事项
     */
    public void setApplyReason(final String applyReason) {
        this.applyReason = applyReason;
    }

    /**
     * 申请附件
     */
    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    /**
     * 发起分会id：0=总会，>0=具体分支机构。
     * 提交时由登录身份的当前机构写入，运行期「分支机构任职/管理员」节点据此取人。
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    public void setStatus(final Integer status) {
        this.status = status;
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
        if (!(o instanceof xhyOaApply)) return false;
        final xhyOaApply other = (xhyOaApply) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$applyTemplateId = this.getApplyTemplateId();
        final Object other$applyTemplateId = other.getApplyTemplateId();
        if (this$applyTemplateId == null ? other$applyTemplateId != null : !this$applyTemplateId.equals(other$applyTemplateId)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$applyReason = this.getApplyReason();
        final Object other$applyReason = other.getApplyReason();
        if (this$applyReason == null ? other$applyReason != null : !this$applyReason.equals(other$applyReason)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof xhyOaApply;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $applyTemplateId = this.getApplyTemplateId();
        result = result * PRIME + ($applyTemplateId == null ? 43 : $applyTemplateId.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $applyReason = this.getApplyReason();
        result = result * PRIME + ($applyReason == null ? 43 : $applyReason.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "xhyOaApply(id=" + this.getId() + ", shId=" + this.getShId() + ", processId=" + this.getProcessId() + ", applyUser=" + this.getApplyUser() + ", applyTemplateId=" + this.getApplyTemplateId() + ", applyReason=" + this.getApplyReason() + ", attachment=" + this.getAttachment() + ", branchId=" + this.getBranchId() + ", status=" + this.getStatus() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
