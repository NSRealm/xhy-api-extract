package com.shy.common.process.event;

import org.springframework.context.ApplicationEvent;

/**
 * 流程取消事件。
 * <p>
 * 替代旧 {@code cancel()} 中缺失的业务清理逻辑。
 *
 * @author lxl
 * @since 2026-06-15
 */
public class ProcessCancelledEvent extends ApplicationEvent {
    private final Long processId;
    private final Long subjectId;
    private final Integer shId;
    private final Integer processType;
    private final Long applyUserId;

    public ProcessCancelledEvent(Object source, Long processId, Long subjectId, Integer shId, Integer processType, Long applyUserId) {
        super(source);
        this.processId = processId;
        this.subjectId = subjectId;
        this.shId = shId;
        this.processType = processType;
        this.applyUserId = applyUserId;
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

    public Long getApplyUserId() {
        return this.applyUserId;
    }
}
