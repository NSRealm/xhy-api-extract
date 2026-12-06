package com.shy.db.entity;

import com.shy.common.mybatis.typeHandler.StringMapTypeHandler;
import com.shy.common.process.ProcessUserGroupBo;
import tk.mybatis.mapper.annotation.ColumnType;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Table(name = "`xhy_process_node`")
public class XhyProcessNode implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 流程模板ID
     */
    @Column(name = "`template_id`")
    private Integer templateId;
    /**
     * 节点名称
     */
    @Column(name = "`name`")
    private String name;
    /**
     * 节点类型，参考ProcessNodeTypeEnum
     */
    @Column(name = "`type`")
    private String type;
    /**
     * 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点
     */
    @Column(name = "`audit_type`")
    private String auditType;
    /**
     * 驳回节点
     */
    @Column(name = "`reject_id`")
    private Long rejectId;
    /**
     * 审核表单
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 取消表单时暂存原编号，再次配置时恢复。
     */
    @Column(name = "`backup_form_id`")
    private Long backupFormId;
    /**
     * 操作人ID：可能是userId/groupId
     */
    @Column(name = "`operate_user_id`")
    private Long operateUserId;
    @Column(name = "`operate_user_name`")
    private String operateUserName;
    /**
     * 操作人类型
     */
    @Column(name = "`operate_user_type`")
    private String operateUserType;
    /**
     * 仅供前端回显使用
     */
    @Column(name = "`operate_user_select`")
    private String operateUserSelect;
    @Column(name = "`send_message`")
    private Boolean sendMessage;
    /**
     * 判断类型：branch / committee
     */
    @Column(name = "`fork_type`")
    private String forkType;
    @Column(name = "`sort_order`")
    private Integer sortOrder;
    @Column(name = "`on_show`")
    private Boolean onShow;
    /**
     * 审批开始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 审批结束时间
     */
    @Column(name = "`end_time`")
    private Date endTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 通过节点
     */
    @Column(name = "`pass_id`")
    private Long passId;
    /**
     * 判断节点
     */
    @Column(name = "`fork_nodes`")
    @ColumnType(typeHandler = StringMapTypeHandler.class)
    private Map<String, String> forkNodes;
    /**
     * 是否为一次性节点
     */
    @Column(name = "`once_node`")
    private Boolean onceNode;
    /**
     * 缴费金额
     */
    @Column(name = "`fee_amount`")
    private BigDecimal feeAmount;
    @Transient
    private ProcessUserGroupBo groupBo;
    private static final long serialVersionUID = 1L;

    public XhyProcessNode() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 流程模板ID
     */
    public Integer getTemplateId() {
        return this.templateId;
    }

    /**
     * 节点名称
     */
    public String getName() {
        return this.name;
    }

    /**
     * 节点类型，参考ProcessNodeTypeEnum
     */
    public String getType() {
        return this.type;
    }

    /**
     * 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点
     */
    public String getAuditType() {
        return this.auditType;
    }

    /**
     * 驳回节点
     */
    public Long getRejectId() {
        return this.rejectId;
    }

    /**
     * 审核表单
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 取消表单时暂存原编号，再次配置时恢复。
     */
    public Long getBackupFormId() {
        return this.backupFormId;
    }

    /**
     * 操作人ID：可能是userId/groupId
     */
    public Long getOperateUserId() {
        return this.operateUserId;
    }

    public String getOperateUserName() {
        return this.operateUserName;
    }

    /**
     * 操作人类型
     */
    public String getOperateUserType() {
        return this.operateUserType;
    }

    /**
     * 仅供前端回显使用
     */
    public String getOperateUserSelect() {
        return this.operateUserSelect;
    }

    public Boolean getSendMessage() {
        return this.sendMessage;
    }

    /**
     * 判断类型：branch / committee
     */
    public String getForkType() {
        return this.forkType;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getOnShow() {
        return this.onShow;
    }

    /**
     * 审批开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 审批结束时间
     */
    public Date getEndTime() {
        return this.endTime;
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

    /**
     * 通过节点
     */
    public Long getPassId() {
        return this.passId;
    }

    /**
     * 判断节点
     */
    public Map<String, String> getForkNodes() {
        return this.forkNodes;
    }

    /**
     * 是否为一次性节点
     */
    public Boolean getOnceNode() {
        return this.onceNode;
    }

    /**
     * 缴费金额
     */
    public BigDecimal getFeeAmount() {
        return this.feeAmount;
    }

    public ProcessUserGroupBo getGroupBo() {
        return this.groupBo;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 流程模板ID
     */
    public void setTemplateId(final Integer templateId) {
        this.templateId = templateId;
    }

    /**
     * 节点名称
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 节点类型，参考ProcessNodeTypeEnum
     */
    public void setType(final String type) {
        this.type = type;
    }

    /**
     * 会签类型： and 所有人审批才流转到下一个节点 ，or 只要有一个人审批就流转到下一个节点
     */
    public void setAuditType(final String auditType) {
        this.auditType = auditType;
    }

    /**
     * 驳回节点
     */
    public void setRejectId(final Long rejectId) {
        this.rejectId = rejectId;
    }

    /**
     * 审核表单
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 取消表单时暂存原编号，再次配置时恢复。
     */
    public void setBackupFormId(final Long backupFormId) {
        this.backupFormId = backupFormId;
    }

    /**
     * 操作人ID：可能是userId/groupId
     */
    public void setOperateUserId(final Long operateUserId) {
        this.operateUserId = operateUserId;
    }

    public void setOperateUserName(final String operateUserName) {
        this.operateUserName = operateUserName;
    }

    /**
     * 操作人类型
     */
    public void setOperateUserType(final String operateUserType) {
        this.operateUserType = operateUserType;
    }

    /**
     * 仅供前端回显使用
     */
    public void setOperateUserSelect(final String operateUserSelect) {
        this.operateUserSelect = operateUserSelect;
    }

    public void setSendMessage(final Boolean sendMessage) {
        this.sendMessage = sendMessage;
    }

    /**
     * 判断类型：branch / committee
     */
    public void setForkType(final String forkType) {
        this.forkType = forkType;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setOnShow(final Boolean onShow) {
        this.onShow = onShow;
    }

    /**
     * 审批开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 审批结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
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

    /**
     * 通过节点
     */
    public void setPassId(final Long passId) {
        this.passId = passId;
    }

    /**
     * 判断节点
     */
    public void setForkNodes(final Map<String, String> forkNodes) {
        this.forkNodes = forkNodes;
    }

    /**
     * 是否为一次性节点
     */
    public void setOnceNode(final Boolean onceNode) {
        this.onceNode = onceNode;
    }

    /**
     * 缴费金额
     */
    public void setFeeAmount(final BigDecimal feeAmount) {
        this.feeAmount = feeAmount;
    }

    public void setGroupBo(final ProcessUserGroupBo groupBo) {
        this.groupBo = groupBo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProcessNode)) return false;
        final XhyProcessNode other = (XhyProcessNode) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$rejectId = this.getRejectId();
        final Object other$rejectId = other.getRejectId();
        if (this$rejectId == null ? other$rejectId != null : !this$rejectId.equals(other$rejectId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$backupFormId = this.getBackupFormId();
        final Object other$backupFormId = other.getBackupFormId();
        if (this$backupFormId == null ? other$backupFormId != null : !this$backupFormId.equals(other$backupFormId)) return false;
        final Object this$operateUserId = this.getOperateUserId();
        final Object other$operateUserId = other.getOperateUserId();
        if (this$operateUserId == null ? other$operateUserId != null : !this$operateUserId.equals(other$operateUserId)) return false;
        final Object this$sendMessage = this.getSendMessage();
        final Object other$sendMessage = other.getSendMessage();
        if (this$sendMessage == null ? other$sendMessage != null : !this$sendMessage.equals(other$sendMessage)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$passId = this.getPassId();
        final Object other$passId = other.getPassId();
        if (this$passId == null ? other$passId != null : !this$passId.equals(other$passId)) return false;
        final Object this$onceNode = this.getOnceNode();
        final Object other$onceNode = other.getOnceNode();
        if (this$onceNode == null ? other$onceNode != null : !this$onceNode.equals(other$onceNode)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$auditType = this.getAuditType();
        final Object other$auditType = other.getAuditType();
        if (this$auditType == null ? other$auditType != null : !this$auditType.equals(other$auditType)) return false;
        final Object this$operateUserName = this.getOperateUserName();
        final Object other$operateUserName = other.getOperateUserName();
        if (this$operateUserName == null ? other$operateUserName != null : !this$operateUserName.equals(other$operateUserName)) return false;
        final Object this$operateUserType = this.getOperateUserType();
        final Object other$operateUserType = other.getOperateUserType();
        if (this$operateUserType == null ? other$operateUserType != null : !this$operateUserType.equals(other$operateUserType)) return false;
        final Object this$operateUserSelect = this.getOperateUserSelect();
        final Object other$operateUserSelect = other.getOperateUserSelect();
        if (this$operateUserSelect == null ? other$operateUserSelect != null : !this$operateUserSelect.equals(other$operateUserSelect)) return false;
        final Object this$forkType = this.getForkType();
        final Object other$forkType = other.getForkType();
        if (this$forkType == null ? other$forkType != null : !this$forkType.equals(other$forkType)) return false;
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
        final Object this$forkNodes = this.getForkNodes();
        final Object other$forkNodes = other.getForkNodes();
        if (this$forkNodes == null ? other$forkNodes != null : !this$forkNodes.equals(other$forkNodes)) return false;
        final Object this$feeAmount = this.getFeeAmount();
        final Object other$feeAmount = other.getFeeAmount();
        if (this$feeAmount == null ? other$feeAmount != null : !this$feeAmount.equals(other$feeAmount)) return false;
        final Object this$groupBo = this.getGroupBo();
        final Object other$groupBo = other.getGroupBo();
        if (this$groupBo == null ? other$groupBo != null : !this$groupBo.equals(other$groupBo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProcessNode;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $rejectId = this.getRejectId();
        result = result * PRIME + ($rejectId == null ? 43 : $rejectId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $backupFormId = this.getBackupFormId();
        result = result * PRIME + ($backupFormId == null ? 43 : $backupFormId.hashCode());
        final Object $operateUserId = this.getOperateUserId();
        result = result * PRIME + ($operateUserId == null ? 43 : $operateUserId.hashCode());
        final Object $sendMessage = this.getSendMessage();
        result = result * PRIME + ($sendMessage == null ? 43 : $sendMessage.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $passId = this.getPassId();
        result = result * PRIME + ($passId == null ? 43 : $passId.hashCode());
        final Object $onceNode = this.getOnceNode();
        result = result * PRIME + ($onceNode == null ? 43 : $onceNode.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $auditType = this.getAuditType();
        result = result * PRIME + ($auditType == null ? 43 : $auditType.hashCode());
        final Object $operateUserName = this.getOperateUserName();
        result = result * PRIME + ($operateUserName == null ? 43 : $operateUserName.hashCode());
        final Object $operateUserType = this.getOperateUserType();
        result = result * PRIME + ($operateUserType == null ? 43 : $operateUserType.hashCode());
        final Object $operateUserSelect = this.getOperateUserSelect();
        result = result * PRIME + ($operateUserSelect == null ? 43 : $operateUserSelect.hashCode());
        final Object $forkType = this.getForkType();
        result = result * PRIME + ($forkType == null ? 43 : $forkType.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $forkNodes = this.getForkNodes();
        result = result * PRIME + ($forkNodes == null ? 43 : $forkNodes.hashCode());
        final Object $feeAmount = this.getFeeAmount();
        result = result * PRIME + ($feeAmount == null ? 43 : $feeAmount.hashCode());
        final Object $groupBo = this.getGroupBo();
        result = result * PRIME + ($groupBo == null ? 43 : $groupBo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProcessNode(id=" + this.getId() + ", shId=" + this.getShId() + ", templateId=" + this.getTemplateId() + ", name=" + this.getName() + ", type=" + this.getType() + ", auditType=" + this.getAuditType() + ", rejectId=" + this.getRejectId() + ", formId=" + this.getFormId() + ", backupFormId=" + this.getBackupFormId() + ", operateUserId=" + this.getOperateUserId() + ", operateUserName=" + this.getOperateUserName() + ", operateUserType=" + this.getOperateUserType() + ", operateUserSelect=" + this.getOperateUserSelect() + ", sendMessage=" + this.getSendMessage() + ", forkType=" + this.getForkType() + ", sortOrder=" + this.getSortOrder() + ", onShow=" + this.getOnShow() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", passId=" + this.getPassId() + ", forkNodes=" + this.getForkNodes() + ", onceNode=" + this.getOnceNode() + ", feeAmount=" + this.getFeeAmount() + ", groupBo=" + this.getGroupBo() + ")";
    }
}
