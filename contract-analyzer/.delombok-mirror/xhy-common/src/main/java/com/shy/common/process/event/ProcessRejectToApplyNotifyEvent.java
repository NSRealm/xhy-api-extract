package com.shy.common.process.event;

import com.shy.common.enums.SystemMessageTypeEnum;
import org.springframework.context.ApplicationEvent;

/**
 * 「驳回回起点」的业务通知事件（事务提交后异步发送）。
 * <p>
 * 由各业务域 {@code ProcessCallbackSpi#onRejectToApply} 在事务内发布，交由
 * {@code ProcessNotifyListener} 在**事务提交后**推送 —— 修正原先"callback 内直接调用
 * {@code subscribeTemplateService.push}"的两个问题：① push 虽是 {@code @Async}，但调用即入队，
 * 事务随后回滚通知也会发出；② 通知相关的入队动作占用流程审批事务。
 * <p>
 * 载荷刻意只带字符串：本事件位于 xhy-common（最底层模块），而 {@code VarReplaceBo} 在消息域，
 * 由监听器侧组装，避免底层模块反向依赖。
 *
 * @author lxl
 * @since 2026-09-14
 */
public class ProcessRejectToApplyNotifyEvent extends ApplicationEvent {
    private final Integer shId;
    private final Long userId;
    /**
     * 消息跳转关联 id（各域语义不同：申请 id / 退会申请 id / 流程 subjectId）
     */
    private final Long linkId;
    private final SystemMessageTypeEnum messageType;
    /**
     * 通知正文，可为空（走消息模板默认文案）
     */
    private final String content;
    private final String reason;

    public ProcessRejectToApplyNotifyEvent(Object source, Integer shId, Long userId, Long linkId, SystemMessageTypeEnum messageType, String content, String reason) {
        super(source);
        this.shId = shId;
        this.userId = userId;
        this.linkId = linkId;
        this.messageType = messageType;
        this.content = content;
        this.reason = reason;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 消息跳转关联 id（各域语义不同：申请 id / 退会申请 id / 流程 subjectId）
     */
    public Long getLinkId() {
        return this.linkId;
    }

    public SystemMessageTypeEnum getMessageType() {
        return this.messageType;
    }

    /**
     * 通知正文，可为空（走消息模板默认文案）
     */
    public String getContent() {
        return this.content;
    }

    public String getReason() {
        return this.reason;
    }
}
