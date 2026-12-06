package com.shy.common.process.event;

import org.springframework.context.ApplicationEvent;
import java.util.List;

/**
 * 流程抄送通知事件。
 * <p>
 * 由 {@code ProcessEventCoordinator} 在抄送记录落库（{@code processService.copySend}）之后发布，
 * 由 {@code ProcessNotifyListener} 在**事务提交后**异步发出通知。
 * <p>
 * 刻意携带抄送人列表：保证「收到抄送通知的人」与「落库的抄送记录」是同一份用户列表，
 * 避免提交后重新解析抄送组导致人数/成员不一致。
 *
 * @author lxl
 * @since 2026-09-14
 */
public class ProcessCcNotifyEvent extends ApplicationEvent {
    private final Long processId;
    private final Long subjectId;
    /**
     * 取模板的 shId（与原抄送通知实现一致）
     */
    private final Integer shId;
    private final List<Long> ccUserIds;

    public ProcessCcNotifyEvent(Object source, Long processId, Long subjectId, Integer shId, List<Long> ccUserIds) {
        super(source);
        this.processId = processId;
        this.subjectId = subjectId;
        this.shId = shId;
        this.ccUserIds = ccUserIds;
    }

    public Long getProcessId() {
        return this.processId;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 取模板的 shId（与原抄送通知实现一致）
     */
    public Integer getShId() {
        return this.shId;
    }

    public List<Long> getCcUserIds() {
        return this.ccUserIds;
    }
}
