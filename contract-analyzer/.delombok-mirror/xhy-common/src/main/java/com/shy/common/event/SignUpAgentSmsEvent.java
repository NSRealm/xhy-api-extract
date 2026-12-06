package com.shy.common.event;

import com.shy.common.enums.SystemMessageTypeEnum;
import org.springframework.context.ApplicationEvent;

/**
 * 代报名短信事件 —— signup 域发布，监听器（SignUpAsyncListener）在事务提交后异步发送代报名短信。
 */
public class SignUpAgentSmsEvent extends ApplicationEvent {
    /**
     * 报名用户 ID
     */
    private final Long signUpUserId;
    /**
     * 消息类型
     */
    private final SystemMessageTypeEnum messageType;

    public SignUpAgentSmsEvent(Long signUpUserId, SystemMessageTypeEnum messageType) {
        super(signUpUserId);
        this.signUpUserId = signUpUserId;
        this.messageType = messageType;
    }

    /**
     * 报名用户 ID
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }

    /**
     * 消息类型
     */
    public SystemMessageTypeEnum getMessageType() {
        return this.messageType;
    }
}
