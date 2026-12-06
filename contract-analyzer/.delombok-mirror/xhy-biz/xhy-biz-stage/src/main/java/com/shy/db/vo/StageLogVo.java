package com.shy.db.vo;

import java.io.Serializable;
import java.util.Date;

/**
 * 通用阶段任务-操作流水 VO（GET /admin/stage/instance/log 的 list 元素）。
 */
public class StageLogVo implements Serializable {
    /**
     * 相关实例阶段id
     */
    private Long instanceStageId;
    /**
     * 相关实例阶段名称快照（按阶段名回填，stage_name 为空时前端不展示）
     */
    private String stageName;
    /**
     * 操作类型（StageActionEnum）：1提交任务 2确认任务 3退回任务 4推进阶段 5特批推进 6回退阶段 7完成
     */
    private Integer action;
    /**
     * 操作类型名称（由 action 派生，前端直接展示）
     */
    private String actionName;
    /**
     * 操作内容（如：提交《场地合同申请表》第2份）
     */
    private String content;
    /**
     * 操作说明 / 推进说明 / 退回原因
     */
    private String remark;
    /**
     * 操作人姓名快照
     */
    private String operUserName;
    /**
     * 操作时间
     */
    private Date operTime;
    private static final long serialVersionUID = 1L;

    public StageLogVo() {
    }

    /**
     * 相关实例阶段id
     */
    public Long getInstanceStageId() {
        return this.instanceStageId;
    }

    /**
     * 相关实例阶段名称快照（按阶段名回填，stage_name 为空时前端不展示）
     */
    public String getStageName() {
        return this.stageName;
    }

    /**
     * 操作类型（StageActionEnum）：1提交任务 2确认任务 3退回任务 4推进阶段 5特批推进 6回退阶段 7完成
     */
    public Integer getAction() {
        return this.action;
    }

    /**
     * 操作类型名称（由 action 派生，前端直接展示）
     */
    public String getActionName() {
        return this.actionName;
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
     * 相关实例阶段id
     */
    public void setInstanceStageId(final Long instanceStageId) {
        this.instanceStageId = instanceStageId;
    }

    /**
     * 相关实例阶段名称快照（按阶段名回填，stage_name 为空时前端不展示）
     */
    public void setStageName(final String stageName) {
        this.stageName = stageName;
    }

    /**
     * 操作类型（StageActionEnum）：1提交任务 2确认任务 3退回任务 4推进阶段 5特批推进 6回退阶段 7完成
     */
    public void setAction(final Integer action) {
        this.action = action;
    }

    /**
     * 操作类型名称（由 action 派生，前端直接展示）
     */
    public void setActionName(final String actionName) {
        this.actionName = actionName;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageLogVo)) return false;
        final StageLogVo other = (StageLogVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$instanceStageId = this.getInstanceStageId();
        final Object other$instanceStageId = other.getInstanceStageId();
        if (this$instanceStageId == null ? other$instanceStageId != null : !this$instanceStageId.equals(other$instanceStageId)) return false;
        final Object this$action = this.getAction();
        final Object other$action = other.getAction();
        if (this$action == null ? other$action != null : !this$action.equals(other$action)) return false;
        final Object this$stageName = this.getStageName();
        final Object other$stageName = other.getStageName();
        if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
        final Object this$actionName = this.getActionName();
        final Object other$actionName = other.getActionName();
        if (this$actionName == null ? other$actionName != null : !this$actionName.equals(other$actionName)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageLogVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $instanceStageId = this.getInstanceStageId();
        result = result * PRIME + ($instanceStageId == null ? 43 : $instanceStageId.hashCode());
        final Object $action = this.getAction();
        result = result * PRIME + ($action == null ? 43 : $action.hashCode());
        final Object $stageName = this.getStageName();
        result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
        final Object $actionName = this.getActionName();
        result = result * PRIME + ($actionName == null ? 43 : $actionName.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $operUserName = this.getOperUserName();
        result = result * PRIME + ($operUserName == null ? 43 : $operUserName.hashCode());
        final Object $operTime = this.getOperTime();
        result = result * PRIME + ($operTime == null ? 43 : $operTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageLogVo(instanceStageId=" + this.getInstanceStageId() + ", stageName=" + this.getStageName() + ", action=" + this.getAction() + ", actionName=" + this.getActionName() + ", content=" + this.getContent() + ", remark=" + this.getRemark() + ", operUserName=" + this.getOperUserName() + ", operTime=" + this.getOperTime() + ")";
    }
}
