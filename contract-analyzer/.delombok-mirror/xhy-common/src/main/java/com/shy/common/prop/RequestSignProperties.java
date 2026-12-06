package com.shy.common.prop;

import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;
import org.springframework.util.DigestUtils;
import java.nio.charset.StandardCharsets;

/**
 * 请求验签密钥配置（Nacos 热更新）
 */
@Component
@RefreshScope
@ConfigurationProperties(prefix = "request.sign")
public class RequestSignProperties {
    /**
     * 首个支持 RSA 动态下发 {@link #minaSecretKey} 的小程序发版号。
     * <p>
     * 写死在代码中、不放入 Nacos：该阈值在首次发版确定后不再变更；
     * 低于此版本的旧包仍使用 config.js 硬编码密钥（历史上与 {@link #secretKey} 一致），
     * 未升级用户无需发版即可继续访问。
     * <p>
     * 须与 mina 首次上线动态密钥功能时的 {@code utils/version.js} 版本号保持一致。
     */
    public static final String MINA_DYNAMIC_SIGN_MIN_VERSION = "5.6.0";
    /**
     * Console/MMS 等客户端验签密钥；亦作为旧版小程序（minaVersion &lt; {@link #MINA_DYNAMIC_SIGN_MIN_VERSION}）验签密钥
     */
    private String secretKey;
    /**
     * 新版小程序专用验签密钥（minaVersion &gt;= {@link #MINA_DYNAMIC_SIGN_MIN_VERSION}，经 RSA 接口下发）
     */
    private String minaSecretKey;
    /**
     * 小程序密钥 RSA 私钥 PEM
     */
    private String minaRsaPrivateKey;
    /**
     * 小程序密钥 RSA 公钥 PEM
     */
    private String minaRsaPublicKey;
    /**
     * 下发给小程序的密钥缓存 TTL（秒）
     */
    private long minaKeyExpireSeconds = 86400L;

    /**
     * 密钥版本号，Nacos 修改 minaSecretKey 后立即变化
     */
    public String getKeyVersion() {
        if (StringUtils.isBlank(minaSecretKey)) {
            return "";
        }
        String md5 = DigestUtils.md5DigestAsHex(minaSecretKey.getBytes(StandardCharsets.UTF_8));
        return md5.length() >= 8 ? md5.substring(0, 8) : md5;
    }

    /**
     * 按客户端类型及小程序版本取验签密钥
     *
     * @param isMina      是否小程序请求
     * @param minaVersion  请求参数 minaVersion，非小程序可传 null
     */
    public String resolveSecretKey(boolean isMina, String minaVersion) {
        if (!isMina) {
            return StringUtils.defaultString(secretKey);
        }
        if (StringUtils.isNotBlank(minaVersion) && StrUtil.compareVersion(minaVersion, MINA_DYNAMIC_SIGN_MIN_VERSION) >= 0) {
            return StringUtils.defaultString(minaSecretKey);
        }
        // 旧版小程序：硬编码密钥与 request.sign.secretKey 相同
        return StringUtils.defaultString(secretKey);
    }

    public RequestSignProperties() {
    }

    /**
     * Console/MMS 等客户端验签密钥；亦作为旧版小程序（minaVersion &lt; {@link #MINA_DYNAMIC_SIGN_MIN_VERSION}）验签密钥
     */
    public String getSecretKey() {
        return this.secretKey;
    }

    /**
     * 新版小程序专用验签密钥（minaVersion &gt;= {@link #MINA_DYNAMIC_SIGN_MIN_VERSION}，经 RSA 接口下发）
     */
    public String getMinaSecretKey() {
        return this.minaSecretKey;
    }

    /**
     * 小程序密钥 RSA 私钥 PEM
     */
    public String getMinaRsaPrivateKey() {
        return this.minaRsaPrivateKey;
    }

    /**
     * 小程序密钥 RSA 公钥 PEM
     */
    public String getMinaRsaPublicKey() {
        return this.minaRsaPublicKey;
    }

    /**
     * 下发给小程序的密钥缓存 TTL（秒）
     */
    public long getMinaKeyExpireSeconds() {
        return this.minaKeyExpireSeconds;
    }

    /**
     * Console/MMS 等客户端验签密钥；亦作为旧版小程序（minaVersion &lt; {@link #MINA_DYNAMIC_SIGN_MIN_VERSION}）验签密钥
     */
    public void setSecretKey(final String secretKey) {
        this.secretKey = secretKey;
    }

    /**
     * 新版小程序专用验签密钥（minaVersion &gt;= {@link #MINA_DYNAMIC_SIGN_MIN_VERSION}，经 RSA 接口下发）
     */
    public void setMinaSecretKey(final String minaSecretKey) {
        this.minaSecretKey = minaSecretKey;
    }

    /**
     * 小程序密钥 RSA 私钥 PEM
     */
    public void setMinaRsaPrivateKey(final String minaRsaPrivateKey) {
        this.minaRsaPrivateKey = minaRsaPrivateKey;
    }

    /**
     * 小程序密钥 RSA 公钥 PEM
     */
    public void setMinaRsaPublicKey(final String minaRsaPublicKey) {
        this.minaRsaPublicKey = minaRsaPublicKey;
    }

    /**
     * 下发给小程序的密钥缓存 TTL（秒）
     */
    public void setMinaKeyExpireSeconds(final long minaKeyExpireSeconds) {
        this.minaKeyExpireSeconds = minaKeyExpireSeconds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RequestSignProperties)) return false;
        final RequestSignProperties other = (RequestSignProperties) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getMinaKeyExpireSeconds() != other.getMinaKeyExpireSeconds()) return false;
        final Object this$secretKey = this.getSecretKey();
        final Object other$secretKey = other.getSecretKey();
        if (this$secretKey == null ? other$secretKey != null : !this$secretKey.equals(other$secretKey)) return false;
        final Object this$minaSecretKey = this.getMinaSecretKey();
        final Object other$minaSecretKey = other.getMinaSecretKey();
        if (this$minaSecretKey == null ? other$minaSecretKey != null : !this$minaSecretKey.equals(other$minaSecretKey)) return false;
        final Object this$minaRsaPrivateKey = this.getMinaRsaPrivateKey();
        final Object other$minaRsaPrivateKey = other.getMinaRsaPrivateKey();
        if (this$minaRsaPrivateKey == null ? other$minaRsaPrivateKey != null : !this$minaRsaPrivateKey.equals(other$minaRsaPrivateKey)) return false;
        final Object this$minaRsaPublicKey = this.getMinaRsaPublicKey();
        final Object other$minaRsaPublicKey = other.getMinaRsaPublicKey();
        if (this$minaRsaPublicKey == null ? other$minaRsaPublicKey != null : !this$minaRsaPublicKey.equals(other$minaRsaPublicKey)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RequestSignProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final long $minaKeyExpireSeconds = this.getMinaKeyExpireSeconds();
        result = result * PRIME + (int) ($minaKeyExpireSeconds >>> 32 ^ $minaKeyExpireSeconds);
        final Object $secretKey = this.getSecretKey();
        result = result * PRIME + ($secretKey == null ? 43 : $secretKey.hashCode());
        final Object $minaSecretKey = this.getMinaSecretKey();
        result = result * PRIME + ($minaSecretKey == null ? 43 : $minaSecretKey.hashCode());
        final Object $minaRsaPrivateKey = this.getMinaRsaPrivateKey();
        result = result * PRIME + ($minaRsaPrivateKey == null ? 43 : $minaRsaPrivateKey.hashCode());
        final Object $minaRsaPublicKey = this.getMinaRsaPublicKey();
        result = result * PRIME + ($minaRsaPublicKey == null ? 43 : $minaRsaPublicKey.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RequestSignProperties(secretKey=" + this.getSecretKey() + ", minaSecretKey=" + this.getMinaSecretKey() + ", minaRsaPrivateKey=" + this.getMinaRsaPrivateKey() + ", minaRsaPublicKey=" + this.getMinaRsaPublicKey() + ", minaKeyExpireSeconds=" + this.getMinaKeyExpireSeconds() + ")";
    }
}
