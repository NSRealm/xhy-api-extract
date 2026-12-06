package com.shy.db.vo;

/**
 * @author lxl
 * @Description 证书审核vo
 * @createTime 2023年02月27日 10:34:00
 */
public class CertAuditVo {
    private Long certChangeId;
    private Long memberCertId;
    private Integer certId;
    private Integer certType;
    private String certName;
    private String certNo;
    private String username;
    private String mobile;
    private String companyName;
    private String changeType;
    private Long originalId;

    public String getChangeType() {
        return originalId == 0 ? "添加" : originalId == -1 ? "删除" : "变更";
    }

    public void setChangeType(String changeType) {
        this.changeType = changeType;
    }

    public CertAuditVo() {
    }

    public Long getCertChangeId() {
        return this.certChangeId;
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Integer getCertType() {
        return this.certType;
    }

    public String getCertName() {
        return this.certName;
    }

    public String getCertNo() {
        return this.certNo;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public Long getOriginalId() {
        return this.originalId;
    }

    public void setCertChangeId(final Long certChangeId) {
        this.certChangeId = certChangeId;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setCertType(final Integer certType) {
        this.certType = certType;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertNo(final String certNo) {
        this.certNo = certNo;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setOriginalId(final Long originalId) {
        this.originalId = originalId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertAuditVo)) return false;
        final CertAuditVo other = (CertAuditVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$certChangeId = this.getCertChangeId();
        final Object other$certChangeId = other.getCertChangeId();
        if (this$certChangeId == null ? other$certChangeId != null : !this$certChangeId.equals(other$certChangeId)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$certType = this.getCertType();
        final Object other$certType = other.getCertType();
        if (this$certType == null ? other$certType != null : !this$certType.equals(other$certType)) return false;
        final Object this$originalId = this.getOriginalId();
        final Object other$originalId = other.getOriginalId();
        if (this$originalId == null ? other$originalId != null : !this$originalId.equals(other$originalId)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$certNo = this.getCertNo();
        final Object other$certNo = other.getCertNo();
        if (this$certNo == null ? other$certNo != null : !this$certNo.equals(other$certNo)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$changeType = this.getChangeType();
        final Object other$changeType = other.getChangeType();
        if (this$changeType == null ? other$changeType != null : !this$changeType.equals(other$changeType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertAuditVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $certChangeId = this.getCertChangeId();
        result = result * PRIME + ($certChangeId == null ? 43 : $certChangeId.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $certType = this.getCertType();
        result = result * PRIME + ($certType == null ? 43 : $certType.hashCode());
        final Object $originalId = this.getOriginalId();
        result = result * PRIME + ($originalId == null ? 43 : $originalId.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $certNo = this.getCertNo();
        result = result * PRIME + ($certNo == null ? 43 : $certNo.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $changeType = this.getChangeType();
        result = result * PRIME + ($changeType == null ? 43 : $changeType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertAuditVo(certChangeId=" + this.getCertChangeId() + ", memberCertId=" + this.getMemberCertId() + ", certId=" + this.getCertId() + ", certType=" + this.getCertType() + ", certName=" + this.getCertName() + ", certNo=" + this.getCertNo() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", companyName=" + this.getCompanyName() + ", changeType=" + this.getChangeType() + ", originalId=" + this.getOriginalId() + ")";
    }
}
