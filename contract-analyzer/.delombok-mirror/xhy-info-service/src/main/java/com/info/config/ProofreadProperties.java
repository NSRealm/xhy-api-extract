package com.info.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 审校厂商选择。每次调用时读取，不在启动时缓存。
 */
@Component
@RefreshScope
@ConfigurationProperties(prefix = "proofread")
public class ProofreadProperties {
    private String vendor = "founder";

    public String getVendor() {
        return this.vendor;
    }

    public void setVendor(final String vendor) {
        this.vendor = vendor;
    }
}
