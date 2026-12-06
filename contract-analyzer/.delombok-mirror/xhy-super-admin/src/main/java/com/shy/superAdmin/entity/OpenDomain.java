package com.shy.superAdmin.entity;

import me.chanjar.weixin.open.bean.message.WxOpenMaSubmitAuditMessage;


public class OpenDomain extends WxOpenMaSubmitAuditMessage {

    /**
     *
     */
    private static final long serialVersionUID = -6358583115579803080L;

    private Integer shId;
    private String appId;
    private String templateId;
    private String templateName;
    private String shName;
    private String appVersion;
    private String lastVersion;

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getTemplateId() {
        return templateId;
    }

    public void setTemplateId(String templateId) {
        this.templateId = templateId;
    }

    public String getTemplateName() {
        return templateName;
    }

    public void setTemplateName(String templateName) {
        this.templateName = templateName;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }

    public String getLastVersion() {
        return lastVersion;
    }

    public void setLastVersion(String lastVersion) {
        this.lastVersion = lastVersion;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public String getShName() {
        return shName;
    }

    public void setShName(String shName) {
        this.shName = shName;
    }
}
