package com.shy.common.prop;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 官网 JS-SDK 分享配置（wx.share.*）。
 */
@Component
@ConfigurationProperties(prefix = "wx.share")
public class WxShareProperties {

    /**
     * 学会易公众号 appId。用 wx.share 前缀，避免和 Nacos 里已有的 wx.mp.appId（另一套公众号）撞名。
     */
    private String mpAppId;

    /**
     * 学会易公众号 appSecret。空则预览域名不签名。
     */
    private String mpSecret;

    /**
     * 预览域名白名单。命中（含其子域名）则用协会易公众号直连，不再查客户授权。
     * 正式：tencent.xiehuiyi.com、pcweb.xiehuiyi.com。测试：pcweb.zhipingtech.net。
     * xhyweb.zhipingtech.net 不在名单里，用来测客户自有域名自签。
     */
    private List<String> previewDomains = new ArrayList<>();

    /**
     * 授权表里的平台共享公众号 appId 白名单（客户域名签名时排除，取客户自己的号）。
     */
    private List<String> sharedMpAppIds = new ArrayList<>();

    public String getMpAppId() {
        return mpAppId;
    }

    public void setMpAppId(String mpAppId) {
        this.mpAppId = mpAppId;
    }

    public String getMpSecret() {
        return mpSecret;
    }

    public void setMpSecret(String mpSecret) {
        this.mpSecret = mpSecret;
    }

    public List<String> getPreviewDomains() {
        return previewDomains;
    }

    public void setPreviewDomains(List<String> previewDomains) {
        this.previewDomains = previewDomains;
    }

    public List<String> getSharedMpAppIds() {
        return sharedMpAppIds;
    }

    public void setSharedMpAppIds(List<String> sharedMpAppIds) {
        this.sharedMpAppIds = sharedMpAppIds;
    }
}
