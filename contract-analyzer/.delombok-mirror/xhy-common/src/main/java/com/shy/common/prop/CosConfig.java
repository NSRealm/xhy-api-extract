package com.shy.common.prop;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2024年04月09日 09:37:00
 */
@Component
@ConfigurationProperties(prefix = "cos")
public class CosConfig {
    private String secretId;
    private String secretKey;
    private String cosBucket;
    private String cosRegion;
    private String cdnAddress;
    private String transCallBack;
    private String zipCallback;
    private String videoCdnAddress;
    private Integer cosDuration;
    private List<String> whiteIpList;
    /**
     * 没有referer限制的地址 导出时替换为该地址
     */
    private String unlimitedAddress;

    public CosConfig() {
    }

    public String getSecretId() {
        return this.secretId;
    }

    public String getSecretKey() {
        return this.secretKey;
    }

    public String getCosBucket() {
        return this.cosBucket;
    }

    public String getCosRegion() {
        return this.cosRegion;
    }

    public String getCdnAddress() {
        return this.cdnAddress;
    }

    public String getTransCallBack() {
        return this.transCallBack;
    }

    public String getZipCallback() {
        return this.zipCallback;
    }

    public String getVideoCdnAddress() {
        return this.videoCdnAddress;
    }

    public Integer getCosDuration() {
        return this.cosDuration;
    }

    public List<String> getWhiteIpList() {
        return this.whiteIpList;
    }

    /**
     * 没有referer限制的地址 导出时替换为该地址
     */
    public String getUnlimitedAddress() {
        return this.unlimitedAddress;
    }

    public void setSecretId(final String secretId) {
        this.secretId = secretId;
    }

    public void setSecretKey(final String secretKey) {
        this.secretKey = secretKey;
    }

    public void setCosBucket(final String cosBucket) {
        this.cosBucket = cosBucket;
    }

    public void setCosRegion(final String cosRegion) {
        this.cosRegion = cosRegion;
    }

    public void setCdnAddress(final String cdnAddress) {
        this.cdnAddress = cdnAddress;
    }

    public void setTransCallBack(final String transCallBack) {
        this.transCallBack = transCallBack;
    }

    public void setZipCallback(final String zipCallback) {
        this.zipCallback = zipCallback;
    }

    public void setVideoCdnAddress(final String videoCdnAddress) {
        this.videoCdnAddress = videoCdnAddress;
    }

    public void setCosDuration(final Integer cosDuration) {
        this.cosDuration = cosDuration;
    }

    public void setWhiteIpList(final List<String> whiteIpList) {
        this.whiteIpList = whiteIpList;
    }

    /**
     * 没有referer限制的地址 导出时替换为该地址
     */
    public void setUnlimitedAddress(final String unlimitedAddress) {
        this.unlimitedAddress = unlimitedAddress;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CosConfig)) return false;
        final CosConfig other = (CosConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$cosDuration = this.getCosDuration();
        final Object other$cosDuration = other.getCosDuration();
        if (this$cosDuration == null ? other$cosDuration != null : !this$cosDuration.equals(other$cosDuration)) return false;
        final Object this$secretId = this.getSecretId();
        final Object other$secretId = other.getSecretId();
        if (this$secretId == null ? other$secretId != null : !this$secretId.equals(other$secretId)) return false;
        final Object this$secretKey = this.getSecretKey();
        final Object other$secretKey = other.getSecretKey();
        if (this$secretKey == null ? other$secretKey != null : !this$secretKey.equals(other$secretKey)) return false;
        final Object this$cosBucket = this.getCosBucket();
        final Object other$cosBucket = other.getCosBucket();
        if (this$cosBucket == null ? other$cosBucket != null : !this$cosBucket.equals(other$cosBucket)) return false;
        final Object this$cosRegion = this.getCosRegion();
        final Object other$cosRegion = other.getCosRegion();
        if (this$cosRegion == null ? other$cosRegion != null : !this$cosRegion.equals(other$cosRegion)) return false;
        final Object this$cdnAddress = this.getCdnAddress();
        final Object other$cdnAddress = other.getCdnAddress();
        if (this$cdnAddress == null ? other$cdnAddress != null : !this$cdnAddress.equals(other$cdnAddress)) return false;
        final Object this$transCallBack = this.getTransCallBack();
        final Object other$transCallBack = other.getTransCallBack();
        if (this$transCallBack == null ? other$transCallBack != null : !this$transCallBack.equals(other$transCallBack)) return false;
        final Object this$zipCallback = this.getZipCallback();
        final Object other$zipCallback = other.getZipCallback();
        if (this$zipCallback == null ? other$zipCallback != null : !this$zipCallback.equals(other$zipCallback)) return false;
        final Object this$videoCdnAddress = this.getVideoCdnAddress();
        final Object other$videoCdnAddress = other.getVideoCdnAddress();
        if (this$videoCdnAddress == null ? other$videoCdnAddress != null : !this$videoCdnAddress.equals(other$videoCdnAddress)) return false;
        final Object this$whiteIpList = this.getWhiteIpList();
        final Object other$whiteIpList = other.getWhiteIpList();
        if (this$whiteIpList == null ? other$whiteIpList != null : !this$whiteIpList.equals(other$whiteIpList)) return false;
        final Object this$unlimitedAddress = this.getUnlimitedAddress();
        final Object other$unlimitedAddress = other.getUnlimitedAddress();
        if (this$unlimitedAddress == null ? other$unlimitedAddress != null : !this$unlimitedAddress.equals(other$unlimitedAddress)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CosConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $cosDuration = this.getCosDuration();
        result = result * PRIME + ($cosDuration == null ? 43 : $cosDuration.hashCode());
        final Object $secretId = this.getSecretId();
        result = result * PRIME + ($secretId == null ? 43 : $secretId.hashCode());
        final Object $secretKey = this.getSecretKey();
        result = result * PRIME + ($secretKey == null ? 43 : $secretKey.hashCode());
        final Object $cosBucket = this.getCosBucket();
        result = result * PRIME + ($cosBucket == null ? 43 : $cosBucket.hashCode());
        final Object $cosRegion = this.getCosRegion();
        result = result * PRIME + ($cosRegion == null ? 43 : $cosRegion.hashCode());
        final Object $cdnAddress = this.getCdnAddress();
        result = result * PRIME + ($cdnAddress == null ? 43 : $cdnAddress.hashCode());
        final Object $transCallBack = this.getTransCallBack();
        result = result * PRIME + ($transCallBack == null ? 43 : $transCallBack.hashCode());
        final Object $zipCallback = this.getZipCallback();
        result = result * PRIME + ($zipCallback == null ? 43 : $zipCallback.hashCode());
        final Object $videoCdnAddress = this.getVideoCdnAddress();
        result = result * PRIME + ($videoCdnAddress == null ? 43 : $videoCdnAddress.hashCode());
        final Object $whiteIpList = this.getWhiteIpList();
        result = result * PRIME + ($whiteIpList == null ? 43 : $whiteIpList.hashCode());
        final Object $unlimitedAddress = this.getUnlimitedAddress();
        result = result * PRIME + ($unlimitedAddress == null ? 43 : $unlimitedAddress.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CosConfig(secretId=" + this.getSecretId() + ", secretKey=" + this.getSecretKey() + ", cosBucket=" + this.getCosBucket() + ", cosRegion=" + this.getCosRegion() + ", cdnAddress=" + this.getCdnAddress() + ", transCallBack=" + this.getTransCallBack() + ", zipCallback=" + this.getZipCallback() + ", videoCdnAddress=" + this.getVideoCdnAddress() + ", cosDuration=" + this.getCosDuration() + ", whiteIpList=" + this.getWhiteIpList() + ", unlimitedAddress=" + this.getUnlimitedAddress() + ")";
    }
}
