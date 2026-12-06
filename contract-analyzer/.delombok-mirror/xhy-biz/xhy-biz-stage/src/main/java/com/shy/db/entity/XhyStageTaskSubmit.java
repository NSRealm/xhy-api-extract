package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-任务提交记录（xhy_stage_task_submit）：一份一条（多份任务分多次提交即多条，seq 从 1 递增）。
 * 表单答案按 form_id（任务表单）+ record_id（本表 id）落在 xhy_form_answer，天然与任务/份数隔离。
 */
@Table(name = "`xhy_stage_task_submit`")
public class XhyStageTaskSubmit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    /**
     * 协会id
     */
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 阶段流实例id
     */
    @Column(name = "`instance_id`")
    private Long instanceId;
    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    @Column(name = "`instance_task_id`")
    private Long instanceTaskId;
    /**
     * 第几份，从1开始
     */
    @Column(name = "`seq`")
    private Integer seq;
    /**
     * 提交说明（选填）
     */
    @Column(name = "`remark`")
    private String remark;
    /**
     * 提交人用户id
     */
    @Column(name = "`submit_user_id`")
    private Long submitUserId;
    /**
     * 提交人姓名快照
     */
    @Column(name = "`submit_user_name`")
    private String submitUserName;
    /**
     * 提交时间
     */
    @Column(name = "`submit_time`")
    private Date submitTime;
    /**
     * 记录状态：-1草稿 1待确认 2已确认 3已退回（StageTaskStatusEnum；草稿只用于本表，不占份）
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * 确认/退回操作人用户id
     */
    @Column(name = "`confirm_user_id`")
    private Long confirmUserId;
    /**
     * 确认/退回操作人姓名快照
     */
    @Column(name = "`confirm_user_name`")
    private String confirmUserName;
    /**
     * 确认/退回时间
     */
    @Column(name = "`confirm_time`")
    private Date confirmTime;
    /**
     * 确认意见 / 退回原因（退回必填）
     */
    @Column(name = "`confirm_remark`")
    private String confirmRemark;
    /**
     * 逻辑删除
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyStageTaskSubmit() {
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 协会id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 阶段流实例id
     */
    public Long getInstanceId() {
        return this.instanceId;
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    public Long getInstanceTaskId() {
        return this.instanceTaskId;
    }

    /**
     * 第几份，从1开始
     */
    public Integer getSeq() {
        return this.seq;
    }

    /**
     * 提交说明（选填）
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 提交人用户id
     */
    public Long getSubmitUserId() {
        return this.submitUserId;
    }

    /**
     * 提交人姓名快照
     */
    public String getSubmitUserName() {
        return this.submitUserName;
    }

    /**
     * 提交时间
     */
    public Date getSubmitTime() {
        return this.submitTime;
    }

    /**
     * 记录状态：-1草稿 1待确认 2已确认 3已退回（StageTaskStatusEnum；草稿只用于本表，不占份）
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 确认/退回操作人用户id
     */
    public Long getConfirmUserId() {
        return this.confirmUserId;
    }

    /**
     * 确认/退回操作人姓名快照
     */
    public String getConfirmUserName() {
        return this.confirmUserName;
    }

    /**
     * 确认/退回时间
     */
    public Date getConfirmTime() {
        return this.confirmTime;
    }

    /**
     * 确认意见 / 退回原因（退回必填）
     */
    public String getConfirmRemark() {
        return this.confirmRemark;
    }

    /**
     * 逻辑删除
     */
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

    /**
     * 协会id
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 阶段流实例id
     */
    public void setInstanceId(final Long instanceId) {
        this.instanceId = instanceId;
    }

    /**
     * 实例任务id（xhy_stage_instance_task_snapshot.id）
     */
    public void setInstanceTaskId(final Long instanceTaskId) {
        this.instanceTaskId = instanceTaskId;
    }

    /**
     * 第几份，从1开始
     */
    public void setSeq(final Integer seq) {
        this.seq = seq;
    }

    /**
     * 提交说明（选填）
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 提交人用户id
     */
    public void setSubmitUserId(final Long submitUserId) {
        this.submitUserId = submitUserId;
    }

    /**
     * 提交人姓名快照
     */
    public void setSubmitUserName(final String submitUserName) {
        this.submitUserName = submitUserName;
    }

    /**
     * 提交时间
     */
    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    /**
     * 记录状态：-1草稿 1待确认 2已确认 3已退回（StageTaskStatusEnum；草稿只用于本表，不占份）
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 确认/退回操作人用户id
     */
    public void setConfirmUserId(final Long confirmUserId) {
        this.confirmUserId = confirmUserId;
    }

    /**
     * 确认/退回操作人姓名快照
     */
    public void setConfirmUserName(final String confirmUserName) {
        this.confirmUserName = confirmUserName;
    }

    /**
     * 确认/退回时间
     */
    public void setConfirmTime(final Date confirmTime) {
        this.confirmTime = confirmTime;
    }

    /**
     * 确认意见 / 退回原因（退回必填）
     */
    public void setConfirmRemark(final String confirmRemark) {
        this.confirmRemark = confirmRemark;
    }

    /**
     * 逻辑删除
     */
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
        if (!(o instanceof XhyStageTaskSubmit)) return false;
        final XhyStageTaskSubmit other = (XhyStageTaskSubmit) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$instanceId = this.getInstanceId();
        final Object other$instanceId = other.getInstanceId();
        if (this$instanceId == null ? other$instanceId != null : !this$instanceId.equals(other$instanceId)) return false;
        final Object this$instanceTaskId = this.getInstanceTaskId();
        final Object other$instanceTaskId = other.getInstanceTaskId();
        if (this$instanceTaskId == null ? other$instanceTaskId != null : !this$instanceTaskId.equals(other$instanceTaskId)) return false;
        final Object this$seq = this.getSeq();
        final Object other$seq = other.getSeq();
        if (this$seq == null ? other$seq != null : !this$seq.equals(other$seq)) return false;
        final Object this$submitUserId = this.getSubmitUserId();
        final Object other$submitUserId = other.getSubmitUserId();
        if (this$submitUserId == null ? other$submitUserId != null : !this$submitUserId.equals(other$submitUserId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$confirmUserId = this.getConfirmUserId();
        final Object other$confirmUserId = other.getConfirmUserId();
        if (this$confirmUserId == null ? other$confirmUserId != null : !this$confirmUserId.equals(other$confirmUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$submitUserName = this.getSubmitUserName();
        final Object other$submitUserName = other.getSubmitUserName();
        if (this$submitUserName == null ? other$submitUserName != null : !this$submitUserName.equals(other$submitUserName)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        final Object this$confirmUserName = this.getConfirmUserName();
        final Object other$confirmUserName = other.getConfirmUserName();
        if (this$confirmUserName == null ? other$confirmUserName != null : !this$confirmUserName.equals(other$confirmUserName)) return false;
        final Object this$confirmTime = this.getConfirmTime();
        final Object other$confirmTime = other.getConfirmTime();
        if (this$confirmTime == null ? other$confirmTime != null : !this$confirmTime.equals(other$confirmTime)) return false;
        final Object this$confirmRemark = this.getConfirmRemark();
        final Object other$confirmRemark = other.getConfirmRemark();
        if (this$confirmRemark == null ? other$confirmRemark != null : !this$confirmRemark.equals(other$confirmRemark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStageTaskSubmit;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $instanceId = this.getInstanceId();
        result = result * PRIME + ($instanceId == null ? 43 : $instanceId.hashCode());
        final Object $instanceTaskId = this.getInstanceTaskId();
        result = result * PRIME + ($instanceTaskId == null ? 43 : $instanceTaskId.hashCode());
        final Object $seq = this.getSeq();
        result = result * PRIME + ($seq == null ? 43 : $seq.hashCode());
        final Object $submitUserId = this.getSubmitUserId();
        result = result * PRIME + ($submitUserId == null ? 43 : $submitUserId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $confirmUserId = this.getConfirmUserId();
        result = result * PRIME + ($confirmUserId == null ? 43 : $confirmUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $submitUserName = this.getSubmitUserName();
        result = result * PRIME + ($submitUserName == null ? 43 : $submitUserName.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        final Object $confirmUserName = this.getConfirmUserName();
        result = result * PRIME + ($confirmUserName == null ? 43 : $confirmUserName.hashCode());
        final Object $confirmTime = this.getConfirmTime();
        result = result * PRIME + ($confirmTime == null ? 43 : $confirmTime.hashCode());
        final Object $confirmRemark = this.getConfirmRemark();
        result = result * PRIME + ($confirmRemark == null ? 43 : $confirmRemark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStageTaskSubmit(id=" + this.getId() + ", shId=" + this.getShId() + ", instanceId=" + this.getInstanceId() + ", instanceTaskId=" + this.getInstanceTaskId() + ", seq=" + this.getSeq() + ", remark=" + this.getRemark() + ", submitUserId=" + this.getSubmitUserId() + ", submitUserName=" + this.getSubmitUserName() + ", submitTime=" + this.getSubmitTime() + ", status=" + this.getStatus() + ", confirmUserId=" + this.getConfirmUserId() + ", confirmUserName=" + this.getConfirmUserName() + ", confirmTime=" + this.getConfirmTime() + ", confirmRemark=" + this.getConfirmRemark() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
