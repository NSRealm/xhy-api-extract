package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/18
 */
public enum WxMpTemplateShortIdEnum {

    MSG_SEND_NOTICE("服务回执确认通知", "OPENTM206907918", "s-daWu5-ri29X0vnMdGXPBFAn_DivOB71IlcBp1vhLU",
            "pages/mine/toolbar/message/mymessage", "thing3,thing7",
            "服务类型：{{thing3.DATA}}\n" +
                    "服务项目：{{thing7.DATA}}\n"),;

    private final String title;

    private final String shortId;

    private final String templateId;

    private final String params;

    private final String content;

    private final String pagePath;

    WxMpTemplateShortIdEnum(String title, String shortId, String templateId, String pagePath, String params, String content) {
        this.title = title;
        this.shortId = shortId;
        this.templateId = templateId;
        this.params = params;
        this.content = content;
        this.pagePath = pagePath;
    }

    public String getContent() {
        return content;
    }

    public String getPagePath() {
        return pagePath;
    }

    public String getParams() {
        return params;
    }

    public String getTitle() {
        return title;
    }

    public String getShortId() {
        return shortId;
    }

    public String getTemplateId() {
        return templateId;
    }

}
