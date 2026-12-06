package com.shy.common.vo;

/**
 * 小程序签名密钥下发 VO
 */
public class MinaSignSecretKeyVo {
    /**
     * RSA 私钥加密后的 Base64 密文
     */
    private String encryptedSecret;
    /**
     * 建议客户端缓存过期时间戳（毫秒）
     */
    private Long expireAt;
    /**
     * 密钥版本，minaSecretKey 变更后立即变化
     */
    private String keyVersion;

    public MinaSignSecretKeyVo() {
    }

    /**
     * RSA 私钥加密后的 Base64 密文
     */
    public String getEncryptedSecret() {
        return this.encryptedSecret;
    }

    /**
     * 建议客户端缓存过期时间戳（毫秒）
     */
    public Long getExpireAt() {
        return this.expireAt;
    }

    /**
     * 密钥版本，minaSecretKey 变更后立即变化
     */
    public String getKeyVersion() {
        return this.keyVersion;
    }

    /**
     * RSA 私钥加密后的 Base64 密文
     */
    public void setEncryptedSecret(final String encryptedSecret) {
        this.encryptedSecret = encryptedSecret;
    }

    /**
     * 建议客户端缓存过期时间戳（毫秒）
     */
    public void setExpireAt(final Long expireAt) {
        this.expireAt = expireAt;
    }

    /**
     * 密钥版本，minaSecretKey 变更后立即变化
     */
    public void setKeyVersion(final String keyVersion) {
        this.keyVersion = keyVersion;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MinaSignSecretKeyVo)) return false;
        final MinaSignSecretKeyVo other = (MinaSignSecretKeyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$expireAt = this.getExpireAt();
        final Object other$expireAt = other.getExpireAt();
        if (this$expireAt == null ? other$expireAt != null : !this$expireAt.equals(other$expireAt)) return false;
        final Object this$encryptedSecret = this.getEncryptedSecret();
        final Object other$encryptedSecret = other.getEncryptedSecret();
        if (this$encryptedSecret == null ? other$encryptedSecret != null : !this$encryptedSecret.equals(other$encryptedSecret)) return false;
        final Object this$keyVersion = this.getKeyVersion();
        final Object other$keyVersion = other.getKeyVersion();
        if (this$keyVersion == null ? other$keyVersion != null : !this$keyVersion.equals(other$keyVersion)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MinaSignSecretKeyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $expireAt = this.getExpireAt();
        result = result * PRIME + ($expireAt == null ? 43 : $expireAt.hashCode());
        final Object $encryptedSecret = this.getEncryptedSecret();
        result = result * PRIME + ($encryptedSecret == null ? 43 : $encryptedSecret.hashCode());
        final Object $keyVersion = this.getKeyVersion();
        result = result * PRIME + ($keyVersion == null ? 43 : $keyVersion.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MinaSignSecretKeyVo(encryptedSecret=" + this.getEncryptedSecret() + ", expireAt=" + this.getExpireAt() + ", keyVersion=" + this.getKeyVersion() + ")";
    }
}
