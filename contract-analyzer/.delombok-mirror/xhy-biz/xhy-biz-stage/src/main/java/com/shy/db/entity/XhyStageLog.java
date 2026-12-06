package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-操作留痕（xhy_stage_log）：阶段推进/特批推进/回退/任务提交确认退回/完成全流程留痕。
 * 详情页"操作流水"直接按 oper_time 分页展示本表。
 */
@Table(name = "`xhy_stage_log`")
public class XhyStageLog implements Serializable {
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
     * 相关实例阶段id
     */
    @Column(name = "`instance_stage_id`")
    private Long instanceStageId;
    /**
     * 操作类型：1提交任务 2确认任务 3退回任务 4推进阶段 5特批推进 6回退阶段 7完成（StageActionEnum）
     */
    @Column(name = "`action`")
    private Integer action;
    /**
     * 操作内容（如：提交《场地合同申请表》第2份）
     */
    @Column(name = "`content`")
    private String content;
    /**
     * 操作说明 / 推进说明 / 退回原因
     */
    @Column(name = "`remark`")
    private String remark;
    /**
     * 操作人用户id
     */
    @Column(name = "`oper_user_id`")
    private Long operUserId;
    /**
     * 操作人姓名快照
     */
    @Column(name = "`oper_user_name`")
    private String operUserName;
    /**
     * 操作时间
     */
    @Column(name = "`oper_time`")
    private Date operTime;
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

    public XhyStageLog() {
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
     * 相关实例阶段id
     */
    public Long getInstanceStageId() {
        return this.instanceStageId;
    }

    /**
     * 操作类型：1提交任务 2确认任务 3退回任务 4推进阶段 5特批推进 6回退阶段 7完成（StageActionEnum）
     */
    public Integer getAction() {
        return this.action;
    }

    /**
     * 操作内容（如：提交《场地合同申请表》第2份）
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 操作说明 / 推进说明 / 退回原因
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 操作人用户id
     */
    public Long getOperUserId() {
        return this.operUserId;
    }

    /**
     * 操作人姓名快照
     */
    public String getOperUserName() {
        return this.operUserName;
    }

    /**
     * 操作时间
     */
    public Date getOperTime() {
        return this.operTime;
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
     * 相关实例阶段id
     */
    public void setInstanceStageId(final Long instanceStageId) {
        this.instanceStageId = instanceStageId;
    }

    /**
     * 操作类型：1提交任务 2确认任务 3退回任务 4推进阶段 5特批推进 6回退阶段 7完成（StageActionEnum）
     */
    public void setAction(final Integer action) {
        this.action = action;
    }

    /**
     * 操作内容（如：提交《场地合同申请表》第2份）
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 操作说明 / 推进说明 / 退回原因
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    /**
     * 操作人用户id
     */
    public void setOperUserId(final Long operUserId) {
        this.operUserId = operUserId;
    }

    /**
     * 操作人姓名快照
     */
    public void setOperUserName(final String operUserName) {
        this.operUserName = operUserName;
    }

    /**
     * 操作时间
     */
    public void setOperTime(final Date operTime) {
        this.operTime = operTime;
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
        if (!(o instanceof XhyStageLog)) return false;
        final XhyStageLog other = (XhyStageLog) o;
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
        final Object this$instanceStageId = this.getInstanceStageId();
        final Object other$instanceStageId = other.getInstanceStageId();
        if (this$instanceStageId == null ? other$instanceStageId != null : !this$instanceStageId.equals(other$instanceStageId)) return false;
        final Object this$action = this.getAction();
        final Object other$action = other.getAction();
        if (this$action == null ? other$action != null : !this$action.equals(other$action)) return false;
        final Object this$operUserId = this.getOperUserId();
        final Object other$operUserId = other.getOperUserId();
        if (this$operUserId == null ? other$operUserId != null : !this$operUserId.equals(other$operUserId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$operUserName = this.getOperUserName();
        final Object other$operUserName = other.getOperUserName();
        if (this$operUserName == null ? other$operUserName != null : !this$operUserName.equals(other$operUserName)) return false;
        final Object this$operTime = this.getOperTime();
        final Object other$operTime = other.getOperTime();
        if (this$operTime == null ? other$operTime != null : !this$operTime.equals(other$operTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyStageLog;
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
        final Object $instanceStageId = this.getInstanceStageId();
        result = result * PRIME + ($instanceStageId == null ? 43 : $instanceStageId.hashCode());
        final Object $action = this.getAction();
        result = result * PRIME + ($action == null ? 43 : $action.hashCode());
        final Object $operUserId = this.getOperUserId();
        result = result * PRIME + ($operUserId == null ? 43 : $operUserId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $operUserName = this.getOperUserName();
        result = result * PRIME + ($operUserName == null ? 43 : $operUserName.hashCode());
        final Object $operTime = this.getOperTime();
        result = result * PRIME + ($operTime == null ? 43 : $operTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyStageLog(id=" + this.getId() + ", shId=" + this.getShId() + ", instanceId=" + this.getInstanceId() + ", instanceStageId=" + this.getInstanceStageId() + ", action=" + this.getAction() + ", content=" + this.getContent() + ", remark=" + this.getRemark() + ", operUserId=" + this.getOperUserId() + ", operUserName=" + this.getOperUserName() + ", operTime=" + this.getOperTime() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
