package com.shy.common.prop;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 企业微信服务商配置
 * @author <a href="https://github.com/007gzs">007</a>
 */
@Component
@ConfigurationProperties(prefix = "wechat.work")
public class WechatWorkProperties {
    public String corpId;
    //服务商密钥
    public String corpSecret;
    //第三方应用ID
    public String suiteId;
    //suite_secret
    public String suiteSecret;
    public String redirectUrl;
    public String authRedirectUrl;
    public String sEncodingAESKey;
    public String sToken;
    /**
     * 内部自建应用：企业ID / AgentId / Secret，用于群侧边栏 JS-SDK，不再走第三方授权
     */
    public String internalCorpId;
    public String internalAgentId;
    public String internalSecret;

    public WechatWorkProperties() {
    }

    public String getCorpId() {
        return this.corpId;
    }

    public String getCorpSecret() {
        return this.corpSecret;
    }

    public String getSuiteId() {
        return this.suiteId;
    }

    public String getSuiteSecret() {
        return this.suiteSecret;
    }

    public String getRedirectUrl() {
        return this.redirectUrl;
    }

    public String getAuthRedirectUrl() {
        return this.authRedirectUrl;
    }

    public String getSEncodingAESKey() {
        return this.sEncodingAESKey;
    }

    public String getSToken() {
        return this.sToken;
    }

    /**
     * 内部自建应用：企业ID / AgentId / Secret，用于群侧边栏 JS-SDK，不再走第三方授权
     */
    public String getInternalCorpId() {
        return this.internalCorpId;
    }

    public String getInternalAgentId() {
        return this.internalAgentId;
    }

    public String getInternalSecret() {
        return this.internalSecret;
    }

    public void setCorpId(final String corpId) {
        this.corpId = corpId;
    }

    public void setCorpSecret(final String corpSecret) {
        this.corpSecret = corpSecret;
    }

    public void setSuiteId(final String suiteId) {
        this.suiteId = suiteId;
    }

    public void setSuiteSecret(final String suiteSecret) {
        this.suiteSecret = suiteSecret;
    }

    public void setRedirectUrl(final String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public void setAuthRedirectUrl(final String authRedirectUrl) {
        this.authRedirectUrl = authRedirectUrl;
    }

    public void setSEncodingAESKey(final String sEncodingAESKey) {
        this.sEncodingAESKey = sEncodingAESKey;
    }

    public void setSToken(final String sToken) {
        this.sToken = sToken;
    }

    /**
     * 内部自建应用：企业ID / AgentId / Secret，用于群侧边栏 JS-SDK，不再走第三方授权
     */
    public void setInternalCorpId(final String internalCorpId) {
        this.internalCorpId = internalCorpId;
    }

    public void setInternalAgentId(final String internalAgentId) {
        this.internalAgentId = internalAgentId;
    }

    public void setInternalSecret(final String internalSecret) {
        this.internalSecret = internalSecret;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WechatWorkProperties)) return false;
        final WechatWorkProperties other = (WechatWorkProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$corpId = this.getCorpId();
        final Object other$corpId = other.getCorpId();
        if (this$corpId == null ? other$corpId != null : !this$corpId.equals(other$corpId)) return false;
        final Object this$corpSecret = this.getCorpSecret();
        final Object other$corpSecret = other.getCorpSecret();
        if (this$corpSecret == null ? other$corpSecret != null : !this$corpSecret.equals(other$corpSecret)) return false;
        final Object this$suiteId = this.getSuiteId();
        final Object other$suiteId = other.getSuiteId();
        if (this$suiteId == null ? other$suiteId != null : !this$suiteId.equals(other$suiteId)) return false;
        final Object this$suiteSecret = this.getSuiteSecret();
        final Object other$suiteSecret = other.getSuiteSecret();
        if (this$suiteSecret == null ? other$suiteSecret != null : !this$suiteSecret.equals(other$suiteSecret)) return false;
        final Object this$redirectUrl = this.getRedirectUrl();
        final Object other$redirectUrl = other.getRedirectUrl();
        if (this$redirectUrl == null ? other$redirectUrl != null : !this$redirectUrl.equals(other$redirectUrl)) return false;
        final Object this$authRedirectUrl = this.getAuthRedirectUrl();
        final Object other$authRedirectUrl = other.getAuthRedirectUrl();
        if (this$authRedirectUrl == null ? other$authRedirectUrl != null : !this$authRedirectUrl.equals(other$authRedirectUrl)) return false;
        final Object this$sEncodingAESKey = this.getSEncodingAESKey();
        final Object other$sEncodingAESKey = other.getSEncodingAESKey();
        if (this$sEncodingAESKey == null ? other$sEncodingAESKey != null : !this$sEncodingAESKey.equals(other$sEncodingAESKey)) return false;
        final Object this$sToken = this.getSToken();
        final Object other$sToken = other.getSToken();
        if (this$sToken == null ? other$sToken != null : !this$sToken.equals(other$sToken)) return false;
        final Object this$internalCorpId = this.getInternalCorpId();
        final Object other$internalCorpId = other.getInternalCorpId();
        if (this$internalCorpId == null ? other$internalCorpId != null : !this$internalCorpId.equals(other$internalCorpId)) return false;
        final Object this$internalAgentId = this.getInternalAgentId();
        final Object other$internalAgentId = other.getInternalAgentId();
        if (this$internalAgentId == null ? other$internalAgentId != null : !this$internalAgentId.equals(other$internalAgentId)) return false;
        final Object this$internalSecret = this.getInternalSecret();
        final Object other$internalSecret = other.getInternalSecret();
        if (this$internalSecret == null ? other$internalSecret != null : !this$internalSecret.equals(other$internalSecret)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WechatWorkProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $corpId = this.getCorpId();
        result = result * PRIME + ($corpId == null ? 43 : $corpId.hashCode());
        final Object $corpSecret = this.getCorpSecret();
        result = result * PRIME + ($corpSecret == null ? 43 : $corpSecret.hashCode());
        final Object $suiteId = this.getSuiteId();
        result = result * PRIME + ($suiteId == null ? 43 : $suiteId.hashCode());
        final Object $suiteSecret = this.getSuiteSecret();
        result = result * PRIME + ($suiteSecret == null ? 43 : $suiteSecret.hashCode());
        final Object $redirectUrl = this.getRedirectUrl();
        result = result * PRIME + ($redirectUrl == null ? 43 : $redirectUrl.hashCode());
        final Object $authRedirectUrl = this.getAuthRedirectUrl();
        result = result * PRIME + ($authRedirectUrl == null ? 43 : $authRedirectUrl.hashCode());
        final Object $sEncodingAESKey = this.getSEncodingAESKey();
        result = result * PRIME + ($sEncodingAESKey == null ? 43 : $sEncodingAESKey.hashCode());
        final Object $sToken = this.getSToken();
        result = result * PRIME + ($sToken == null ? 43 : $sToken.hashCode());
        final Object $internalCorpId = this.getInternalCorpId();
        result = result * PRIME + ($internalCorpId == null ? 43 : $internalCorpId.hashCode());
        final Object $internalAgentId = this.getInternalAgentId();
        result = result * PRIME + ($internalAgentId == null ? 43 : $internalAgentId.hashCode());
        final Object $internalSecret = this.getInternalSecret();
        result = result * PRIME + ($internalSecret == null ? 43 : $internalSecret.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WechatWorkProperties(corpId=" + this.getCorpId() + ", corpSecret=" + this.getCorpSecret() + ", suiteId=" + this.getSuiteId() + ", suiteSecret=" + this.getSuiteSecret() + ", redirectUrl=" + this.getRedirectUrl() + ", authRedirectUrl=" + this.getAuthRedirectUrl() + ", sEncodingAESKey=" + this.getSEncodingAESKey() + ", sToken=" + this.getSToken() + ", internalCorpId=" + this.getInternalCorpId() + ", internalAgentId=" + this.getInternalAgentId() + ", internalSecret=" + this.getInternalSecret() + ")";
    }
}
