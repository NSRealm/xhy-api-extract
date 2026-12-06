package com.shy.common.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/12/21
 */
public enum WxMpTemplateMsgEnum {
    PENDING(1, "JMd-N9XPALX9FuW8s--O3X9f0kGuXPitBDuYThQ6TmU", "待审核事项提醒", "first,keyword1,keyword2,keyword3,remark"),
    SMS_OVERAGE(2, "MKsJNDrqchoU4ku99MJreMhsGlUqxKx9O3w0zeRjhyg", "短信不足提醒", "first,keyword1,keyword2,remark"),
    PAY_NOTIFY(3, "eliSK3yBipKscJP_va9ULMa35riEsy-TolOk4Wm1jX0", "缴费成功通知", "first,keyword1,keyword2,keyword3,keyword4,keyword5,remark"),
    REGISTER(4, "ZcuxQ2N5N0FKydHrgxwyYw1BUcAYcf8ERc-BvIQ_1zA", "注册申请通知", "first,keyword1,keyword2,keyword3,remark"),
    CONSULT(6, "nQIdCCepQY1gwjuP7wFSBGh_MB5F8CXascvLmh8MGOQ", "用户咨询通知", "first,keyword1,keyword2,keyword3,remark"),
    TRIAL_APPLICATION(5, "d8VcbLdL_rtVNkAuWpr6YPDoKSSnhDGwjZUcCct6jUk", "软件试用待审批提醒", "first,keyword1,keyword2,keyword3,keyword4,remark");

    private final Integer no;

    private final String templateId;

    private final String title;

    private final String params;

    WxMpTemplateMsgEnum(Integer no, String templateId, String title, String params) {
        this.no = no;
        this.templateId = templateId;
        this.title = title;
        this.params = params;
    }

    public Integer getNo() {
        return no;
    }

    public String getTemplateId() {
        return templateId;
    }

    public String getTitle() {
        return title;
    }

    public String getParams() {
        return params;
    }

}
