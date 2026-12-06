package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 报名企业码二维码生成事件 —— signup 域发布，监听器（SignUpAsyncListener）在事务提交后生成小程序码。
 */
public class SignUpQrCodeEvent extends ApplicationEvent {
    /**
     * 报名码 ID（xhy_sign_up_code.id）
     */
    private final Long codeId;
    /**
     * 主体 ID（活动/培训等）
     */
    private final Long subjectId;
    /**
     * 报名类型
     */
    private final Integer type;

    public SignUpQrCodeEvent(Long codeId, Long subjectId, Integer type) {
        super(codeId);
        this.codeId = codeId;
        this.subjectId = subjectId;
        this.type = type;
    }

    /**
     * 报名码 ID（xhy_sign_up_code.id）
     */
    public Long getCodeId() {
        return this.codeId;
    }

    /**
     * 主体 ID（活动/培训等）
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 报名类型
     */
    public Integer getType() {
        return this.type;
    }
}
