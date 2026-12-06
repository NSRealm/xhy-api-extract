package com.shy.superAdmin.xinchacha.dto;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "信查查证书信息")
public class XinChaChaCertificate {
    @Schema(description = "证书序列号")
    private String serialNumber;
    @Schema(description = "证书内容（PEM）")
    private String cert;
    @JSONField(name = "cert_start_time")
    @Schema(description = "证书生效时间")
    private String certStartTime;
    @JSONField(name = "cert_end_time")
    @Schema(description = "证书到期时间")
    private String certEndTime;
    @JSONField(name = "cert_product_end_time")
    @Schema(description = "产品到期时间")
    private String certProductEndTime;
    @JSONField(name = "cert_key")
    @Schema(description = "证书私钥")
    private String certKey;
    @JSONField(name = "san_list")
    @Schema(description = "证书域名列表")
    private Object sanList;

    public XinChaChaCertificate() {
    }

    public String getSerialNumber() {
        return this.serialNumber;
    }

    public String getCert() {
        return this.cert;
    }

    public String getCertStartTime() {
        return this.certStartTime;
    }

    public String getCertEndTime() {
        return this.certEndTime;
    }

    public String getCertProductEndTime() {
        return this.certProductEndTime;
    }

    public String getCertKey() {
        return this.certKey;
    }

    public Object getSanList() {
        return this.sanList;
    }

    public void setSerialNumber(final String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public void setCert(final String cert) {
        this.cert = cert;
    }

    public void setCertStartTime(final String certStartTime) {
        this.certStartTime = certStartTime;
    }

    public void setCertEndTime(final String certEndTime) {
        this.certEndTime = certEndTime;
    }

    public void setCertProductEndTime(final String certProductEndTime) {
        this.certProductEndTime = certProductEndTime;
    }

    public void setCertKey(final String certKey) {
        this.certKey = certKey;
    }

    public void setSanList(final Object sanList) {
        this.sanList = sanList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XinChaChaCertificate)) return false;
        final XinChaChaCertificate other = (XinChaChaCertificate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$serialNumber = this.getSerialNumber();
        final Object other$serialNumber = other.getSerialNumber();
        if (this$serialNumber == null ? other$serialNumber != null : !this$serialNumber.equals(other$serialNumber)) return false;
        final Object this$cert = this.getCert();
        final Object other$cert = other.getCert();
        if (this$cert == null ? other$cert != null : !this$cert.equals(other$cert)) return false;
        final Object this$certStartTime = this.getCertStartTime();
        final Object other$certStartTime = other.getCertStartTime();
        if (this$certStartTime == null ? other$certStartTime != null : !this$certStartTime.equals(other$certStartTime)) return false;
        final Object this$certEndTime = this.getCertEndTime();
        final Object other$certEndTime = other.getCertEndTime();
        if (this$certEndTime == null ? other$certEndTime != null : !this$certEndTime.equals(other$certEndTime)) return false;
        final Object this$certProductEndTime = this.getCertProductEndTime();
        final Object other$certProductEndTime = other.getCertProductEndTime();
        if (this$certProductEndTime == null ? other$certProductEndTime != null : !this$certProductEndTime.equals(other$certProductEndTime)) return false;
        final Object this$certKey = this.getCertKey();
        final Object other$certKey = other.getCertKey();
        if (this$certKey == null ? other$certKey != null : !this$certKey.equals(other$certKey)) return false;
        final Object this$sanList = this.getSanList();
        final Object other$sanList = other.getSanList();
        if (this$sanList == null ? other$sanList != null : !this$sanList.equals(other$sanList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XinChaChaCertificate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $serialNumber = this.getSerialNumber();
        result = result * PRIME + ($serialNumber == null ? 43 : $serialNumber.hashCode());
        final Object $cert = this.getCert();
        result = result * PRIME + ($cert == null ? 43 : $cert.hashCode());
        final Object $certStartTime = this.getCertStartTime();
        result = result * PRIME + ($certStartTime == null ? 43 : $certStartTime.hashCode());
        final Object $certEndTime = this.getCertEndTime();
        result = result * PRIME + ($certEndTime == null ? 43 : $certEndTime.hashCode());
        final Object $certProductEndTime = this.getCertProductEndTime();
        result = result * PRIME + ($certProductEndTime == null ? 43 : $certProductEndTime.hashCode());
        final Object $certKey = this.getCertKey();
        result = result * PRIME + ($certKey == null ? 43 : $certKey.hashCode());
        final Object $sanList = this.getSanList();
        result = result * PRIME + ($sanList == null ? 43 : $sanList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XinChaChaCertificate(serialNumber=" + this.getSerialNumber() + ", cert=" + this.getCert() + ", certStartTime=" + this.getCertStartTime() + ", certEndTime=" + this.getCertEndTime() + ", certProductEndTime=" + this.getCertProductEndTime() + ", certKey=" + this.getCertKey() + ", sanList=" + this.getSanList() + ")";
    }
}
