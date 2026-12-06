package com.info.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 方正审校地址和密钥。Nacos 修改后下一次请求生效，禁止拷到静态字段。
 */
@Component
@RefreshScope
@ConfigurationProperties(prefix = "proofread.founder")
public class FounderProofreadProperties {
    private String url;
    private String secretId;
    private String secretKey;
    private String callbackBaseUrl;
    /**
     * 审校项。分组用 #，组内用 |。Nacos 没配或留空时不传，由方正按授权项审。
     */
    private String etype;

    public String getUrl() {
        return this.url;
    }

    public String getSecretId() {
        return this.secretId;
    }

    public String getSecretKey() {
        return this.secretKey;
    }

    public String getCallbackBaseUrl() {
        return this.callbackBaseUrl;
    }

    /**
     * 审校项。分组用 #，组内用 |。Nacos 没配或留空时不传，由方正按授权项审。
     */
    public String getEtype() {
        return this.etype;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setSecretId(final String secretId) {
        this.secretId = secretId;
    }

    public void setSecretKey(final String secretKey) {
        this.secretKey = secretKey;
    }

    public void setCallbackBaseUrl(final String callbackBaseUrl) {
        this.callbackBaseUrl = callbackBaseUrl;
    }

    /**
     * 审校项。分组用 #，组内用 |。Nacos 没配或留空时不传，由方正按授权项审。
     */
    public void setEtype(final String etype) {
        this.etype = etype;
    }
}
