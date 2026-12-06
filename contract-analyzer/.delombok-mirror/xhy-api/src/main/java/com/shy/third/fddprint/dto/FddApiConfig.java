package com.shy.third.fddprint.dto;

/**
 * @author liujinhua
 * @since 2.8.4
 */
public class FddApiConfig {
    private String appId;
    private String appSecret;
    private String printerId;

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }
    public String getAppSecret() {
        return appSecret;
    }
    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }

    public String getPrinterId() {
        return printerId;
    }

    public void setPrinterId(String printerId) {
        this.printerId = printerId;
    }
}
