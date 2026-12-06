package com.shy.common.process.event;

import org.springframework.context.ApplicationEvent;

/**
 * 节点离开事件（记录日志后、流转前发布）。
 * <p>
 * 替代旧 {@code dealSpecialNode()} 中专家结果保存等副作用。
 *
 * @author lxl
 * @since 2026-06-15
 */
public class ProcessNodeLeftEvent extends ApplicationEvent {
    private final Long processId;
    private final Long nodeId;
    private final String nodeType;
    private final Long subjectId;
    private final Integer shId;
    private final Integer processType;
    private final Long userId;
    private final Integer auditStatus;
    /**
     * 专家节点评审结果类型 ID（保存结果用）
     */
    private final Long resultTypeId;
    /**
     * 即将进入的下一节点类型（驳回回 START 等副作用用）
     */
    private final String nextNodeType;
    /**
     * 审批备注（驳回时业务回调用）
     */
    private final String auditRemark;

    public ProcessNodeLeftEvent(Object source, Long processId, Long nodeId, String nodeType, Long subjectId, Integer shId, Integer processType, Long userId, Integer auditStatus, Long resultTypeId, String nextNodeType, String auditRemark) {
        super(source);
        this.processId = processId;
        this.nodeId = nodeId;
        this.nodeType = nodeType;
        this.subjectId = subjectId;
        this.shId = shId;
        this.processType = processType;
        this.userId = userId;
        this.auditStatus = auditStatus;
        this.resultTypeId = resultTypeId;
        this.nextNodeType = nextNodeType;
        this.auditRemark = auditRemark;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getNodeId() {
        return this.nodeId;
    }

    public String getNodeType() {
        return this.nodeType;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getProcessType() {
        return this.processType;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 专家节点评审结果类型 ID（保存结果用）
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 即将进入的下一节点类型（驳回回 START 等副作用用）
     */
    public String getNextNodeType() {
        return this.nextNodeType;
    }

    /**
     * 审批备注（驳回时业务回调用）
     */
    public String getAuditRemark() {
        return this.auditRemark;
    }
}
