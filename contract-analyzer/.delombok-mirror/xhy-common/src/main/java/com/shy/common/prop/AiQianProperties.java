package com.shy.common.prop;

import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 爱签（电子签章）平台接入配置。
 * <p>
 * 密钥只在 Nacos、禁止落库、禁止入参、日志脱敏（二期设计 R12）。
 * 注意：本项目**没有 Jasypt/ENC() 解密能力**（全仓无 jasypt 依赖、无 StringEncryptor），
 * 所以 {@code api-secret} 是**明文**配置，与 {@code WxPayProperties.appSecret}、{@code CosConfig.secretId}
 * 同一处理方式，靠 Nacos 访问控制保管。写 {@code ENC(xxx)} 会把字面量当密钥去算签名，爱签必然验签失败。
 * <p>
 * 鉴权方式固定 **SIGNATURE**（每请求现算签名），不使用 OAuthToken —— 两条路互斥二选一，
 * 公文盖章是低频调用，不需要 token 存储/续期/分布式一致性。
 */
@Component
@ConfigurationProperties(prefix = "shy.asign")
public class AiQianProperties {
    /**
     * 爱签开放平台网关地址，如 https://saas.asign.cn
     */
    private String host;
    /**
     * 平台级应用 appId（全平台共用一个应用，每协会一个爱签企业账号）
     */
    private String appId;
    /**
     * 平台级应用密钥（明文，见类注释：本项目无 ENC() 解密能力）
     */
    private String apiSecret;
    /**
     * console 站点根地址，用于认证完成后的回跳（redirectUrl）
     */
    private String consoleUrl;
    /**
     * 本服务对外根地址，用于拼两个回调地址（notifyUrl 必须公网可达）
     */
    private String apiUrl;
    /**
     * 授权完成回调路径（personId 只能从这里拿到）。
     * 挂 {@code /admin/document/notify/**} 而非 {@code /server/**}：后者在本项目是服务间 Feign 内部通道，
     * 公网第三方回调的既有落点都在 {@code /admin/**}（如 /admin/pay_notify/refund/notify）。
     */
    public static final String AUTH_NOTIFY_PATH = "/admin/document/notify/asignAuth";
    /**
     * 盖章结果回调路径（同上，走 /admin 公网惯例路径）
     */
    public static final String SEAL_NOTIFY_PATH = "/admin/document/notify/asignSeal";

    /**
     * 是否已配置：三要素齐全才调爱签。
     * <p>
     * **不设 {@code enabled} 开关**：项目里 COS/微信支付/企业微信等第三方配置都是"配了就用"，
     * 没有一处 enabled（此前这里多出的开关会与"host 为空"表达同一件事，反而出现
     * "明明配了地址却提示未启用"的误导）。要临时停用，清空任一要素即可。
     */
    public boolean isConfigured() {
        return StringUtils.isNotBlank(host) && StringUtils.isNotBlank(appId) && StringUtils.isNotBlank(apiSecret);
    }

    public AiQianProperties() {
    }

    /**
     * 爱签开放平台网关地址，如 https://saas.asign.cn
     */
    public String getHost() {
        return this.host;
    }

    /**
     * 平台级应用 appId（全平台共用一个应用，每协会一个爱签企业账号）
     */
    public String getAppId() {
        return this.appId;
    }

    /**
     * 平台级应用密钥（明文，见类注释：本项目无 ENC() 解密能力）
     */
    public String getApiSecret() {
        return this.apiSecret;
    }

    /**
     * console 站点根地址，用于认证完成后的回跳（redirectUrl）
     */
    public String getConsoleUrl() {
        return this.consoleUrl;
    }

    /**
     * 本服务对外根地址，用于拼两个回调地址（notifyUrl 必须公网可达）
     */
    public String getApiUrl() {
        return this.apiUrl;
    }

    /**
     * 爱签开放平台网关地址，如 https://saas.asign.cn
     */
    public void setHost(final String host) {
        this.host = host;
    }

    /**
     * 平台级应用 appId（全平台共用一个应用，每协会一个爱签企业账号）
     */
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    /**
     * 平台级应用密钥（明文，见类注释：本项目无 ENC() 解密能力）
     */
    public void setApiSecret(final String apiSecret) {
        this.apiSecret = apiSecret;
    }

    /**
     * console 站点根地址，用于认证完成后的回跳（redirectUrl）
     */
    public void setConsoleUrl(final String consoleUrl) {
        this.consoleUrl = consoleUrl;
    }

    /**
     * 本服务对外根地址，用于拼两个回调地址（notifyUrl 必须公网可达）
     */
    public void setApiUrl(final String apiUrl) {
        this.apiUrl = apiUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof AiQianProperties)) return false;
        final AiQianProperties other = (AiQianProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$host = this.getHost();
        final Object other$host = other.getHost();
        if (this$host == null ? other$host != null : !this$host.equals(other$host)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$apiSecret = this.getApiSecret();
        final Object other$apiSecret = other.getApiSecret();
        if (this$apiSecret == null ? other$apiSecret != null : !this$apiSecret.equals(other$apiSecret)) return false;
        final Object this$consoleUrl = this.getConsoleUrl();
        final Object other$consoleUrl = other.getConsoleUrl();
        if (this$consoleUrl == null ? other$consoleUrl != null : !this$consoleUrl.equals(other$consoleUrl)) return false;
        final Object this$apiUrl = this.getApiUrl();
        final Object other$apiUrl = other.getApiUrl();
        if (this$apiUrl == null ? other$apiUrl != null : !this$apiUrl.equals(other$apiUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof AiQianProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $host = this.getHost();
        result = result * PRIME + ($host == null ? 43 : $host.hashCode());
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $apiSecret = this.getApiSecret();
        result = result * PRIME + ($apiSecret == null ? 43 : $apiSecret.hashCode());
        final Object $consoleUrl = this.getConsoleUrl();
        result = result * PRIME + ($consoleUrl == null ? 43 : $consoleUrl.hashCode());
        final Object $apiUrl = this.getApiUrl();
        result = result * PRIME + ($apiUrl == null ? 43 : $apiUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "AiQianProperties(host=" + this.getHost() + ", appId=" + this.getAppId() + ", apiSecret=" + this.getApiSecret() + ", consoleUrl=" + this.getConsoleUrl() + ", apiUrl=" + this.getApiUrl() + ")";
    }
}
