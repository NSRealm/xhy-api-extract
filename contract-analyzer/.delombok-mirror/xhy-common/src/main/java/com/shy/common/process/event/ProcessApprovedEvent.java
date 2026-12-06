package com.shy.common.process.event;

import org.springframework.context.ApplicationEvent;

/**
 * 流程通过事件。
 * <p>
 * 替代旧 {@code approveEnd()}：入会通过 / 申报通过 / 文章通过 / 证书变更生效等。
 *
 * @author lxl
 * @since 2026-06-15
 */
public class ProcessApprovedEvent extends ApplicationEvent {
    private final Long processId;
    private final Long subjectId;
    private final Integer shId;
    private final Integer processType;
    private final String remark;
    private final Long applyUserId;
    /**
     * 结束节点「消息通知」开关，仅为 false 时不向申请人发送结果通知。
     */
    private final Boolean sendMessage;

    public ProcessApprovedEvent(Object source, Long processId, Long subjectId, Integer shId, Integer processType, String remark, Long applyUserId, Boolean sendMessage) {
        super(source);
        this.processId = processId;
        this.subjectId = subjectId;
        this.shId = shId;
        this.processType = processType;
        this.remark = remark;
        this.applyUserId = applyUserId;
        this.sendMessage = sendMessage;
    }

    public Long getProcessId() {
        return this.processId;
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

    public String getRemark() {
        return this.remark;
    }

    public Long getApplyUserId() {
        return this.applyUserId;
    }

    /**
     * 结束节点「消息通知」开关，仅为 false 时不向申请人发送结果通知。
     */
    public Boolean getSendMessage() {
        return this.sendMessage;
    }
}
