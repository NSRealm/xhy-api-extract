package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * AI 智能体「可申请证书」列表项：只暴露小程序申请页需要的三个字段。
 * <p>
 * 数据来源为后台的证书申请流程配置（{@code xhy_cert_audit} 中"添加证书"类型），
 * 人员证书与企业证书共用同一定义，{@code certType} 用于前端/文案区分。
 */
public class CertApplyAgentItemVo {
    @Schema(description = "证书模板 id（小程序证书申请页 certAdd?certId=）")
    private Integer certId;
    @Schema(description = "证书名称")
    private String certName;
    @Schema(description = "证书类型：1 企业证书，2 人员证书")
    private Integer certType;

    public CertApplyAgentItemVo() {
    }

    public Integer getCertId() {
        return this.certId;
    }

    public String getCertName() {
        return this.certName;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertApplyAgentItemVo)) return false;
        final CertApplyAgentItemVo other = (CertApplyAgentItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertApplyAgentItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertApplyAgentItemVo(certId=" + this.getCertId() + ", certName=" + this.getCertName() + ", certType=" + this.getCertType() + ")";
    }
}
