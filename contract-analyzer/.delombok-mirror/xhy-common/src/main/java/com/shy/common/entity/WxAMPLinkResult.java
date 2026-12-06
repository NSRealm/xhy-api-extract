package com.shy.common.entity;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/1/14
 */
public class WxAMPLinkResult {

    private String nickname;

    private String headImgUrl;

    private String appId;

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getHeadImgUrl() {
        return headImgUrl;
    }

    public void setHeadImgUrl(String headImgUrl) {
        this.headImgUrl = headImgUrl;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }
}
