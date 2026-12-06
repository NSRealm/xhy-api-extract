package com.shy.superAdmin.xinchacha.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "信查查提交证书订单请求")
public class XinChaChaSubmitOrderReq {
    @Schema(description = "产品 ID，通过 getProduct 获取")
    private String productId;
    @Schema(description = "根级类型，信查查固定为 xcc")
    private String level2;
    @Schema(description = "加密算法，RSA 或 ECC")
    private String encryptMethod;
    @Schema(description = "申请域名列表")
    private List<String> domains;
    @Schema(description = "域名验证方式，TXT、CNAME 或 FILE")
    private String verificationMethod;
    @Schema(description = "AutoSsl 账号")
    private String autoSslAccount;
    @Schema(description = "申请单位名称")
    private String companyName;
    @Schema(description = "申请人姓")
    private String applyFirstName;
    @Schema(description = "申请人名")
    private String applyLastName;
    @Schema(description = "申请人身份证号")
    private String applyIdCardNo;
    @Schema(description = "申请单位所在国家")
    private String country;
    @Schema(description = "申请单位所在省份")
    private String province;
    @Schema(description = "申请单位所在城市")
    private String city;
    @Schema(description = "申请单位电话")
    private String companyTel;
    @Schema(description = "验证/联系邮箱")
    private String email;
    @Schema(description = "申请人/验证邮箱（信查查部分环境字段名）")
    private String applyEmail;
    @Schema(description = "身份证正面文件标识，OV/EV 必传，来自文件上传接口")
    private String idCardFile;
    @Schema(description = "身份证反面文件标识，OV/EV 必传，来自文件上传接口")
    private String idCardBackFile;
    @Schema(description = "营业执照文件标识，OV/EV 必传，来自文件上传接口")
    private String businessLicenseFile;
    @Schema(description = "授权书文件标识，非法人申请必传，来自文件上传接口")
    private String authorizationDocumentFile;
    @Schema(description = "授权人姓名，需与授权文件一致")
    private String authorizationName;
    @Schema(description = "授权日期 yyyy-MM-dd，需与授权文件一致")
    private String authorizationDate;
    @Schema(description = "授权人职位，需与授权文件一致")
    private String authorizationPosition;
    @Schema(description = "域名证书文件标识，EV 必传，来自文件上传接口")
    private String domainCartFile;

    @JsonSetter
    public void setProductId(Object productId) {
        if (productId == null) {
            this.productId = null;
            return;
        }
        this.productId = String.valueOf(productId).trim();
    }

    public XinChaChaSubmitOrderReq() {
    }

    public String getProductId() {
        return this.productId;
    }

    public String getLevel2() {
        return this.level2;
    }

    public String getEncryptMethod() {
        return this.encryptMethod;
    }

    public List<String> getDomains() {
        return this.domains;
    }

    public String getVerificationMethod() {
        return this.verificationMethod;
    }

    public String getAutoSslAccount() {
        return this.autoSslAccount;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getApplyFirstName() {
        return this.applyFirstName;
    }

    public String getApplyLastName() {
        return this.applyLastName;
    }

    public String getApplyIdCardNo() {
        return this.applyIdCardNo;
    }

    public String getCountry() {
        return this.country;
    }

    public String getProvince() {
        return this.province;
    }

    public String getCity() {
        return this.city;
    }

    public String getCompanyTel() {
        return this.companyTel;
    }

    public String getEmail() {
        return this.email;
    }

    public String getApplyEmail() {
        return this.applyEmail;
    }

    public String getIdCardFile() {
        return this.idCardFile;
    }

    public String getIdCardBackFile() {
        return this.idCardBackFile;
    }

    public String getBusinessLicenseFile() {
        return this.businessLicenseFile;
    }

    public String getAuthorizationDocumentFile() {
        return this.authorizationDocumentFile;
    }

    public String getAuthorizationName() {
        return this.authorizationName;
    }

    public String getAuthorizationDate() {
        return this.authorizationDate;
    }

    public String getAuthorizationPosition() {
        return this.authorizationPosition;
    }

    public String getDomainCartFile() {
        return this.domainCartFile;
    }

    public void setLevel2(final String level2) {
        this.level2 = level2;
    }

    public void setEncryptMethod(final String encryptMethod) {
        this.encryptMethod = encryptMethod;
    }

    public void setDomains(final List<String> domains) {
        this.domains = domains;
    }

    public void setVerificationMethod(final String verificationMethod) {
        this.verificationMethod = verificationMethod;
    }

    public void setAutoSslAccount(final String autoSslAccount) {
        this.autoSslAccount = autoSslAccount;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setApplyFirstName(final String applyFirstName) {
        this.applyFirstName = applyFirstName;
    }

    public void setApplyLastName(final String applyLastName) {
        this.applyLastName = applyLastName;
    }

    public void setApplyIdCardNo(final String applyIdCardNo) {
        this.applyIdCardNo = applyIdCardNo;
    }

    public void setCountry(final String country) {
        this.country = country;
    }

    public void setProvince(final String province) {
        this.province = province;
    }

    public void setCity(final String city) {
        this.city = city;
    }

    public void setCompanyTel(final String companyTel) {
        this.companyTel = companyTel;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setApplyEmail(final String applyEmail) {
        this.applyEmail = applyEmail;
    }

    public void setIdCardFile(final String idCardFile) {
        this.idCardFile = idCardFile;
    }

    public void setIdCardBackFile(final String idCardBackFile) {
        this.idCardBackFile = idCardBackFile;
    }

    public void setBusinessLicenseFile(final String businessLicenseFile) {
        this.businessLicenseFile = businessLicenseFile;
    }

    public void setAuthorizationDocumentFile(final String authorizationDocumentFile) {
        this.authorizationDocumentFile = authorizationDocumentFile;
    }

    public void setAuthorizationName(final String authorizationName) {
        this.authorizationName = authorizationName;
    }

    public void setAuthorizationDate(final String authorizationDate) {
        this.authorizationDate = authorizationDate;
    }

    public void setAuthorizationPosition(final String authorizationPosition) {
        this.authorizationPosition = authorizationPosition;
    }

    public void setDomainCartFile(final String domainCartFile) {
        this.domainCartFile = domainCartFile;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XinChaChaSubmitOrderReq)) return false;
        final XinChaChaSubmitOrderReq other = (XinChaChaSubmitOrderReq) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$productId = this.getProductId();
        final Object other$productId = other.getProductId();
        if (this$productId == null ? other$productId != null : !this$productId.equals(other$productId)) return false;
        final Object this$level2 = this.getLevel2();
        final Object other$level2 = other.getLevel2();
        if (this$level2 == null ? other$level2 != null : !this$level2.equals(other$level2)) return false;
        final Object this$encryptMethod = this.getEncryptMethod();
        final Object other$encryptMethod = other.getEncryptMethod();
        if (this$encryptMethod == null ? other$encryptMethod != null : !this$encryptMethod.equals(other$encryptMethod)) return false;
        final Object this$domains = this.getDomains();
        final Object other$domains = other.getDomains();
        if (this$domains == null ? other$domains != null : !this$domains.equals(other$domains)) return false;
        final Object this$verificationMethod = this.getVerificationMethod();
        final Object other$verificationMethod = other.getVerificationMethod();
        if (this$verificationMethod == null ? other$verificationMethod != null : !this$verificationMethod.equals(other$verificationMethod)) return false;
        final Object this$autoSslAccount = this.getAutoSslAccount();
        final Object other$autoSslAccount = other.getAutoSslAccount();
        if (this$autoSslAccount == null ? other$autoSslAccount != null : !this$autoSslAccount.equals(other$autoSslAccount)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$applyFirstName = this.getApplyFirstName();
        final Object other$applyFirstName = other.getApplyFirstName();
        if (this$applyFirstName == null ? other$applyFirstName != null : !this$applyFirstName.equals(other$applyFirstName)) return false;
        final Object this$applyLastName = this.getApplyLastName();
        final Object other$applyLastName = other.getApplyLastName();
        if (this$applyLastName == null ? other$applyLastName != null : !this$applyLastName.equals(other$applyLastName)) return false;
        final Object this$applyIdCardNo = this.getApplyIdCardNo();
        final Object other$applyIdCardNo = other.getApplyIdCardNo();
        if (this$applyIdCardNo == null ? other$applyIdCardNo != null : !this$applyIdCardNo.equals(other$applyIdCardNo)) return false;
        final Object this$country = this.getCountry();
        final Object other$country = other.getCountry();
        if (this$country == null ? other$country != null : !this$country.equals(other$country)) return false;
        final Object this$province = this.getProvince();
        final Object other$province = other.getProvince();
        if (this$province == null ? other$province != null : !this$province.equals(other$province)) return false;
        final Object this$city = this.getCity();
        final Object other$city = other.getCity();
        if (this$city == null ? other$city != null : !this$city.equals(other$city)) return false;
        final Object this$companyTel = this.getCompanyTel();
        final Object other$companyTel = other.getCompanyTel();
        if (this$companyTel == null ? other$companyTel != null : !this$companyTel.equals(other$companyTel)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$applyEmail = this.getApplyEmail();
        final Object other$applyEmail = other.getApplyEmail();
        if (this$applyEmail == null ? other$applyEmail != null : !this$applyEmail.equals(other$applyEmail)) return false;
        final Object this$idCardFile = this.getIdCardFile();
        final Object other$idCardFile = other.getIdCardFile();
        if (this$idCardFile == null ? other$idCardFile != null : !this$idCardFile.equals(other$idCardFile)) return false;
        final Object this$idCardBackFile = this.getIdCardBackFile();
        final Object other$idCardBackFile = other.getIdCardBackFile();
        if (this$idCardBackFile == null ? other$idCardBackFile != null : !this$idCardBackFile.equals(other$idCardBackFile)) return false;
        final Object this$businessLicenseFile = this.getBusinessLicenseFile();
        final Object other$businessLicenseFile = other.getBusinessLicenseFile();
        if (this$businessLicenseFile == null ? other$businessLicenseFile != null : !this$businessLicenseFile.equals(other$businessLicenseFile)) return false;
        final Object this$authorizationDocumentFile = this.getAuthorizationDocumentFile();
        final Object other$authorizationDocumentFile = other.getAuthorizationDocumentFile();
        if (this$authorizationDocumentFile == null ? other$authorizationDocumentFile != null : !this$authorizationDocumentFile.equals(other$authorizationDocumentFile)) return false;
        final Object this$authorizationName = this.getAuthorizationName();
        final Object other$authorizationName = other.getAuthorizationName();
        if (this$authorizationName == null ? other$authorizationName != null : !this$authorizationName.equals(other$authorizationName)) return false;
        final Object this$authorizationDate = this.getAuthorizationDate();
        final Object other$authorizationDate = other.getAuthorizationDate();
        if (this$authorizationDate == null ? other$authorizationDate != null : !this$authorizationDate.equals(other$authorizationDate)) return false;
        final Object this$authorizationPosition = this.getAuthorizationPosition();
        final Object other$authorizationPosition = other.getAuthorizationPosition();
        if (this$authorizationPosition == null ? other$authorizationPosition != null : !this$authorizationPosition.equals(other$authorizationPosition)) return false;
        final Object this$domainCartFile = this.getDomainCartFile();
        final Object other$domainCartFile = other.getDomainCartFile();
        if (this$domainCartFile == null ? other$domainCartFile != null : !this$domainCartFile.equals(other$domainCartFile)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XinChaChaSubmitOrderReq;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $productId = this.getProductId();
        result = result * PRIME + ($productId == null ? 43 : $productId.hashCode());
        final Object $level2 = this.getLevel2();
        result = result * PRIME + ($level2 == null ? 43 : $level2.hashCode());
        final Object $encryptMethod = this.getEncryptMethod();
        result = result * PRIME + ($encryptMethod == null ? 43 : $encryptMethod.hashCode());
        final Object $domains = this.getDomains();
        result = result * PRIME + ($domains == null ? 43 : $domains.hashCode());
        final Object $verificationMethod = this.getVerificationMethod();
        result = result * PRIME + ($verificationMethod == null ? 43 : $verificationMethod.hashCode());
        final Object $autoSslAccount = this.getAutoSslAccount();
        result = result * PRIME + ($autoSslAccount == null ? 43 : $autoSslAccount.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $applyFirstName = this.getApplyFirstName();
        result = result * PRIME + ($applyFirstName == null ? 43 : $applyFirstName.hashCode());
        final Object $applyLastName = this.getApplyLastName();
        result = result * PRIME + ($applyLastName == null ? 43 : $applyLastName.hashCode());
        final Object $applyIdCardNo = this.getApplyIdCardNo();
        result = result * PRIME + ($applyIdCardNo == null ? 43 : $applyIdCardNo.hashCode());
        final Object $country = this.getCountry();
        result = result * PRIME + ($country == null ? 43 : $country.hashCode());
        final Object $province = this.getProvince();
        result = result * PRIME + ($province == null ? 43 : $province.hashCode());
        final Object $city = this.getCity();
        result = result * PRIME + ($city == null ? 43 : $city.hashCode());
        final Object $companyTel = this.getCompanyTel();
        result = result * PRIME + ($companyTel == null ? 43 : $companyTel.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $applyEmail = this.getApplyEmail();
        result = result * PRIME + ($applyEmail == null ? 43 : $applyEmail.hashCode());
        final Object $idCardFile = this.getIdCardFile();
        result = result * PRIME + ($idCardFile == null ? 43 : $idCardFile.hashCode());
        final Object $idCardBackFile = this.getIdCardBackFile();
        result = result * PRIME + ($idCardBackFile == null ? 43 : $idCardBackFile.hashCode());
        final Object $businessLicenseFile = this.getBusinessLicenseFile();
        result = result * PRIME + ($businessLicenseFile == null ? 43 : $businessLicenseFile.hashCode());
        final Object $authorizationDocumentFile = this.getAuthorizationDocumentFile();
        result = result * PRIME + ($authorizationDocumentFile == null ? 43 : $authorizationDocumentFile.hashCode());
        final Object $authorizationName = this.getAuthorizationName();
        result = result * PRIME + ($authorizationName == null ? 43 : $authorizationName.hashCode());
        final Object $authorizationDate = this.getAuthorizationDate();
        result = result * PRIME + ($authorizationDate == null ? 43 : $authorizationDate.hashCode());
        final Object $authorizationPosition = this.getAuthorizationPosition();
        result = result * PRIME + ($authorizationPosition == null ? 43 : $authorizationPosition.hashCode());
        final Object $domainCartFile = this.getDomainCartFile();
        result = result * PRIME + ($domainCartFile == null ? 43 : $domainCartFile.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XinChaChaSubmitOrderReq(productId=" + this.getProductId() + ", level2=" + this.getLevel2() + ", encryptMethod=" + this.getEncryptMethod() + ", domains=" + this.getDomains() + ", verificationMethod=" + this.getVerificationMethod() + ", autoSslAccount=" + this.getAutoSslAccount() + ", companyName=" + this.getCompanyName() + ", applyFirstName=" + this.getApplyFirstName() + ", applyLastName=" + this.getApplyLastName() + ", applyIdCardNo=" + this.getApplyIdCardNo() + ", country=" + this.getCountry() + ", province=" + this.getProvince() + ", city=" + this.getCity() + ", companyTel=" + this.getCompanyTel() + ", email=" + this.getEmail() + ", applyEmail=" + this.getApplyEmail() + ", idCardFile=" + this.getIdCardFile() + ", idCardBackFile=" + this.getIdCardBackFile() + ", businessLicenseFile=" + this.getBusinessLicenseFile() + ", authorizationDocumentFile=" + this.getAuthorizationDocumentFile() + ", authorizationName=" + this.getAuthorizationName() + ", authorizationDate=" + this.getAuthorizationDate() + ", authorizationPosition=" + this.getAuthorizationPosition() + ", domainCartFile=" + this.getDomainCartFile() + ")";
    }
}
