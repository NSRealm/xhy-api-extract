package com.shy.common.process.event;

import org.springframework.context.ApplicationEvent;

/**
 * 节点进入事件（流转到下一节点后发布）。
 * <p>
 * 替代旧 {@code sendAuditMsg()} / {@code dealSpecialNode()} 中的消息推送和专家组分配。
 *
 * @author lxl
 * @since 2026-06-15
 */
public class ProcessNodeEnteredEvent extends ApplicationEvent {
    private final Long processId;
    private final Long nodeId;
    private final String nodeType;
    private final Long subjectId;
    private final Boolean sendMessage;
    private final Integer shId;
    private final Long applyUserId;
    private final Long operateUser;
    private final String operateUserType;
    private final Long formId;

    public ProcessNodeEnteredEvent(Object source, Long processId, Long nodeId, String nodeType, Boolean sendMessage, Long subjectId, Integer shId, Long applyUserId, Long operateUser, String operateUserType, Long formId) {
        super(source);
        this.processId = processId;
        this.nodeId = nodeId;
        this.nodeType = nodeType;
        this.subjectId = subjectId;
        this.sendMessage = sendMessage;
        this.shId = shId;
        this.applyUserId = applyUserId;
        this.operateUser = operateUser;
        this.operateUserType = operateUserType;
        this.formId = formId;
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

    public Boolean getSendMessage() {
        return this.sendMessage;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getApplyUserId() {
        return this.applyUserId;
    }

    public Long getOperateUser() {
        return this.operateUser;
    }

    public String getOperateUserType() {
        return this.operateUserType;
    }

    public Long getFormId() {
        return this.formId;
    }
}
