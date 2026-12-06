package com.shy.common.prop;

import com.github.binarywang.wxpay.config.WxPayConfig;
import com.shy.common.util.UUIDGen;
import org.springframework.beans.BeanUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * wx pay properties.
 * @author lxl
 */
@Configuration
@ConfigurationProperties(prefix = "wx.pay")
public class WxPayProperties {
    /**
     * 设置微信公众号或者小程序等的appid
     */
    private String appId;
    private String appSecret;
    /**
     * 微信支付商户号
     */
    private String mchId;
    /**
     * 微信支付商户密钥
     */
    private String mchKey;
    /**
     * 服务商模式下的子商户公众账号ID，普通模式请不要配置
     */
    private String subAppId;
    /**
     * 服务商模式下的子商户号，普通模式请不要配置
     */
    private String subMchId;
    /**
     * 支付回调地址
     */
    private String notifyUrl;
    /**
     * 私钥地址
     */
    private String privateKeyPath;
    /**
     * 证书文件地址
     */
    private String certUrl;
    /**
     * 公钥id
     */
    private String publicKeyId;
    /**
     * 公钥url
     */
    private String publicKeyPath;
    /**
     * APIv3密钥
     */
    private String apiV3Key;
    /**
     * 退款回调地址
     */
    private String refundNotifyUrl;
    /**
     * 部分退款回调地址
     */
    private String partRefundNotifyUrl;
    /**
     * 移领退款回调地址
     */
    private String refundNotifyUrlThird;

    public WxPayConfig copy2Config() {
        WxPayConfig payConfig = new WxPayConfig();
        BeanUtils.copyProperties(this, payConfig);
        payConfig.setKeyPath(this.getCertUrl());
        payConfig.setTradeType("JSAPI");
        payConfig.setSignType("MD5");
        return payConfig;
    }

    public WxPayProperties() {
    }

    /**
     * 设置微信公众号或者小程序等的appid
     */
    public String getAppId() {
        return this.appId;
    }

    public String getAppSecret() {
        return this.appSecret;
    }

    /**
     * 微信支付商户号
     */
    public String getMchId() {
        return this.mchId;
    }

    /**
     * 微信支付商户密钥
     */
    public String getMchKey() {
        return this.mchKey;
    }

    /**
     * 服务商模式下的子商户公众账号ID，普通模式请不要配置
     */
    public String getSubAppId() {
        return this.subAppId;
    }

    /**
     * 服务商模式下的子商户号，普通模式请不要配置
     */
    public String getSubMchId() {
        return this.subMchId;
    }

    /**
     * 支付回调地址
     */
    public String getNotifyUrl() {
        return this.notifyUrl;
    }

    /**
     * 私钥地址
     */
    public String getPrivateKeyPath() {
        return this.privateKeyPath;
    }

    /**
     * 证书文件地址
     */
    public String getCertUrl() {
        return this.certUrl;
    }

    /**
     * 公钥id
     */
    public String getPublicKeyId() {
        return this.publicKeyId;
    }

    /**
     * 公钥url
     */
    public String getPublicKeyPath() {
        return this.publicKeyPath;
    }

    /**
     * APIv3密钥
     */
    public String getApiV3Key() {
        return this.apiV3Key;
    }

    /**
     * 退款回调地址
     */
    public String getRefundNotifyUrl() {
        return this.refundNotifyUrl;
    }

    /**
     * 部分退款回调地址
     */
    public String getPartRefundNotifyUrl() {
        return this.partRefundNotifyUrl;
    }

    /**
     * 移领退款回调地址
     */
    public String getRefundNotifyUrlThird() {
        return this.refundNotifyUrlThird;
    }

    /**
     * 设置微信公众号或者小程序等的appid
     */
    public void setAppId(final String appId) {
        this.appId = appId;
    }

    public void setAppSecret(final String appSecret) {
        this.appSecret = appSecret;
    }

    /**
     * 微信支付商户号
     */
    public void setMchId(final String mchId) {
        this.mchId = mchId;
    }

    /**
     * 微信支付商户密钥
     */
    public void setMchKey(final String mchKey) {
        this.mchKey = mchKey;
    }

    /**
     * 服务商模式下的子商户公众账号ID，普通模式请不要配置
     */
    public void setSubAppId(final String subAppId) {
        this.subAppId = subAppId;
    }

    /**
     * 服务商模式下的子商户号，普通模式请不要配置
     */
    public void setSubMchId(final String subMchId) {
        this.subMchId = subMchId;
    }

    /**
     * 支付回调地址
     */
    public void setNotifyUrl(final String notifyUrl) {
        this.notifyUrl = notifyUrl;
    }

    /**
     * 私钥地址
     */
    public void setPrivateKeyPath(final String privateKeyPath) {
        this.privateKeyPath = privateKeyPath;
    }

    /**
     * 证书文件地址
     */
    public void setCertUrl(final String certUrl) {
        this.certUrl = certUrl;
    }

    /**
     * 公钥id
     */
    public void setPublicKeyId(final String publicKeyId) {
        this.publicKeyId = publicKeyId;
    }

    /**
     * 公钥url
     */
    public void setPublicKeyPath(final String publicKeyPath) {
        this.publicKeyPath = publicKeyPath;
    }

    /**
     * APIv3密钥
     */
    public void setApiV3Key(final String apiV3Key) {
        this.apiV3Key = apiV3Key;
    }

    /**
     * 退款回调地址
     */
    public void setRefundNotifyUrl(final String refundNotifyUrl) {
        this.refundNotifyUrl = refundNotifyUrl;
    }

    /**
     * 部分退款回调地址
     */
    public void setPartRefundNotifyUrl(final String partRefundNotifyUrl) {
        this.partRefundNotifyUrl = partRefundNotifyUrl;
    }

    /**
     * 移领退款回调地址
     */
    public void setRefundNotifyUrlThird(final String refundNotifyUrlThird) {
        this.refundNotifyUrlThird = refundNotifyUrlThird;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof WxPayProperties)) return false;
        final WxPayProperties other = (WxPayProperties) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$appId = this.getAppId();
        final Object other$appId = other.getAppId();
        if (this$appId == null ? other$appId != null : !this$appId.equals(other$appId)) return false;
        final Object this$appSecret = this.getAppSecret();
        final Object other$appSecret = other.getAppSecret();
        if (this$appSecret == null ? other$appSecret != null : !this$appSecret.equals(other$appSecret)) return false;
        final Object this$mchId = this.getMchId();
        final Object other$mchId = other.getMchId();
        if (this$mchId == null ? other$mchId != null : !this$mchId.equals(other$mchId)) return false;
        final Object this$mchKey = this.getMchKey();
        final Object other$mchKey = other.getMchKey();
        if (this$mchKey == null ? other$mchKey != null : !this$mchKey.equals(other$mchKey)) return false;
        final Object this$subAppId = this.getSubAppId();
        final Object other$subAppId = other.getSubAppId();
        if (this$subAppId == null ? other$subAppId != null : !this$subAppId.equals(other$subAppId)) return false;
        final Object this$subMchId = this.getSubMchId();
        final Object other$subMchId = other.getSubMchId();
        if (this$subMchId == null ? other$subMchId != null : !this$subMchId.equals(other$subMchId)) return false;
        final Object this$notifyUrl = this.getNotifyUrl();
        final Object other$notifyUrl = other.getNotifyUrl();
        if (this$notifyUrl == null ? other$notifyUrl != null : !this$notifyUrl.equals(other$notifyUrl)) return false;
        final Object this$privateKeyPath = this.getPrivateKeyPath();
        final Object other$privateKeyPath = other.getPrivateKeyPath();
        if (this$privateKeyPath == null ? other$privateKeyPath != null : !this$privateKeyPath.equals(other$privateKeyPath)) return false;
        final Object this$certUrl = this.getCertUrl();
        final Object other$certUrl = other.getCertUrl();
        if (this$certUrl == null ? other$certUrl != null : !this$certUrl.equals(other$certUrl)) return false;
        final Object this$publicKeyId = this.getPublicKeyId();
        final Object other$publicKeyId = other.getPublicKeyId();
        if (this$publicKeyId == null ? other$publicKeyId != null : !this$publicKeyId.equals(other$publicKeyId)) return false;
        final Object this$publicKeyPath = this.getPublicKeyPath();
        final Object other$publicKeyPath = other.getPublicKeyPath();
        if (this$publicKeyPath == null ? other$publicKeyPath != null : !this$publicKeyPath.equals(other$publicKeyPath)) return false;
        final Object this$apiV3Key = this.getApiV3Key();
        final Object other$apiV3Key = other.getApiV3Key();
        if (this$apiV3Key == null ? other$apiV3Key != null : !this$apiV3Key.equals(other$apiV3Key)) return false;
        final Object this$refundNotifyUrl = this.getRefundNotifyUrl();
        final Object other$refundNotifyUrl = other.getRefundNotifyUrl();
        if (this$refundNotifyUrl == null ? other$refundNotifyUrl != null : !this$refundNotifyUrl.equals(other$refundNotifyUrl)) return false;
        final Object this$partRefundNotifyUrl = this.getPartRefundNotifyUrl();
        final Object other$partRefundNotifyUrl = other.getPartRefundNotifyUrl();
        if (this$partRefundNotifyUrl == null ? other$partRefundNotifyUrl != null : !this$partRefundNotifyUrl.equals(other$partRefundNotifyUrl)) return false;
        final Object this$refundNotifyUrlThird = this.getRefundNotifyUrlThird();
        final Object other$refundNotifyUrlThird = other.getRefundNotifyUrlThird();
        if (this$refundNotifyUrlThird == null ? other$refundNotifyUrlThird != null : !this$refundNotifyUrlThird.equals(other$refundNotifyUrlThird)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof WxPayProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $appId = this.getAppId();
        result = result * PRIME + ($appId == null ? 43 : $appId.hashCode());
        final Object $appSecret = this.getAppSecret();
        result = result * PRIME + ($appSecret == null ? 43 : $appSecret.hashCode());
        final Object $mchId = this.getMchId();
        result = result * PRIME + ($mchId == null ? 43 : $mchId.hashCode());
        final Object $mchKey = this.getMchKey();
        result = result * PRIME + ($mchKey == null ? 43 : $mchKey.hashCode());
        final Object $subAppId = this.getSubAppId();
        result = result * PRIME + ($subAppId == null ? 43 : $subAppId.hashCode());
        final Object $subMchId = this.getSubMchId();
        result = result * PRIME + ($subMchId == null ? 43 : $subMchId.hashCode());
        final Object $notifyUrl = this.getNotifyUrl();
        result = result * PRIME + ($notifyUrl == null ? 43 : $notifyUrl.hashCode());
        final Object $privateKeyPath = this.getPrivateKeyPath();
        result = result * PRIME + ($privateKeyPath == null ? 43 : $privateKeyPath.hashCode());
        final Object $certUrl = this.getCertUrl();
        result = result * PRIME + ($certUrl == null ? 43 : $certUrl.hashCode());
        final Object $publicKeyId = this.getPublicKeyId();
        result = result * PRIME + ($publicKeyId == null ? 43 : $publicKeyId.hashCode());
        final Object $publicKeyPath = this.getPublicKeyPath();
        result = result * PRIME + ($publicKeyPath == null ? 43 : $publicKeyPath.hashCode());
        final Object $apiV3Key = this.getApiV3Key();
        result = result * PRIME + ($apiV3Key == null ? 43 : $apiV3Key.hashCode());
        final Object $refundNotifyUrl = this.getRefundNotifyUrl();
        result = result * PRIME + ($refundNotifyUrl == null ? 43 : $refundNotifyUrl.hashCode());
        final Object $partRefundNotifyUrl = this.getPartRefundNotifyUrl();
        result = result * PRIME + ($partRefundNotifyUrl == null ? 43 : $partRefundNotifyUrl.hashCode());
        final Object $refundNotifyUrlThird = this.getRefundNotifyUrlThird();
        result = result * PRIME + ($refundNotifyUrlThird == null ? 43 : $refundNotifyUrlThird.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "WxPayProperties(appId=" + this.getAppId() + ", appSecret=" + this.getAppSecret() + ", mchId=" + this.getMchId() + ", mchKey=" + this.getMchKey() + ", subAppId=" + this.getSubAppId() + ", subMchId=" + this.getSubMchId() + ", notifyUrl=" + this.getNotifyUrl() + ", privateKeyPath=" + this.getPrivateKeyPath() + ", certUrl=" + this.getCertUrl() + ", publicKeyId=" + this.getPublicKeyId() + ", publicKeyPath=" + this.getPublicKeyPath() + ", apiV3Key=" + this.getApiV3Key() + ", refundNotifyUrl=" + this.getRefundNotifyUrl() + ", partRefundNotifyUrl=" + this.getPartRefundNotifyUrl() + ", refundNotifyUrlThird=" + this.getRefundNotifyUrlThird() + ")";
    }
}
