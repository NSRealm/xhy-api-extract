package com.shy.db.enums;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/11/26
 */
public enum SubscribeTemplateEnum {

    CONTRACT_NOTICE(3, "会员名片联系", 1,
            "发送人：{{name1.DATA}},发送时间：{{time3.DATA}},消息内容：{{thing2.DATA}},消息类型：{{phrase8.DATA}}",
            "1185", "消息未读提醒", "信息查询", "pages/mine/toolbar/message/mymessage");

    private Integer scenarioId;
    private String scenairoName;
    private Integer templateType;
    private String templateParams;
    private String templateNo;
    private String templateTitle;
    private String templateCategory;
    private String page;

    SubscribeTemplateEnum(Integer scenarioId, String scenairoName, Integer templateType, String templateParams,
                          String templateNo, String templateTitle, String templateCategory, String page) {
        this.scenarioId = scenarioId;
        this.scenairoName = scenairoName;
        this.templateType = templateType;
        this.templateParams = templateParams;
        this.templateNo = templateNo;
        this.templateTitle = templateTitle;
        this.templateCategory = templateCategory;
        this.page = page;
    }

    public Integer getScenarioId() {
        return scenarioId;
    }

    public String getScenairoName() {
        return scenairoName;
    }

    public Integer getTemplateType() {
        return templateType;
    }

    public String getTemplateParams() {
        return templateParams;
    }

    public String getTemplateNo() {
        return templateNo;
    }

    public String getTemplateTitle() {
        return templateTitle;
    }

    public String getTemplateCategory() {
        return templateCategory;
    }

    public String getPage() {
        return page;
    }

    public static SubscribeTemplateEnum getTemplateByScenarioId(Integer scenarioId) {
        for (SubscribeTemplateEnum value : SubscribeTemplateEnum.values()) {
            if (value.scenarioId.equals(scenarioId)) {
                return value;
            }
        }
        return null;
    }
}
