package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 活动签到码生成事件。
 * <p>
 * 由 signup 域发布，监听器（SignUpAsyncListener）在事务提交后生成二维码并回写报名记录，
 * 避免腾讯云 COS 上传等网络耗时拖住数据库事务、长时间持有行锁。
 */
public class ActivityUserScanCodeEvent extends ApplicationEvent {
    /**
     * 报名用户 ID
     */
    private final Long signUpUserId;

    public ActivityUserScanCodeEvent(Long signUpUserId) {
        super(signUpUserId);
        this.signUpUserId = signUpUserId;
    }

    /**
     * 报名用户 ID
     */
    public Long getSignUpUserId() {
        return this.signUpUserId;
    }
}
