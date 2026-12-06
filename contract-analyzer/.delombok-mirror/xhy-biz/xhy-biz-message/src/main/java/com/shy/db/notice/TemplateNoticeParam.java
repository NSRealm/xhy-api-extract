package com.shy.db.notice;

import me.chanjar.weixin.mp.bean.template.WxMpTemplateMessage;

/**
 * 模板消息通知的实体参数
 */
public class TemplateNoticeParam {
    private String templateId;
    private WxMpTemplateMessage message;

    public void setTemplateId(final String templateId) {
        this.templateId = templateId;
    }

    public void setMessage(final WxMpTemplateMessage message) {
        this.message = message;
    }

    public String getTemplateId() {
        return this.templateId;
    }

    public WxMpTemplateMessage getMessage() {
        return this.message;
    }
}
