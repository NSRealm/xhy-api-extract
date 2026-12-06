package com.shy.superAdmin.xinchacha;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * 信查查开放平台配置，密钥放 Nacos {@code xhy-super-admin.properties}。
 */
@Component
@RefreshScope
@ConfigurationProperties(prefix = "xinchacha.openapi")
public class XinChaChaProperties {
    /**
     * 开放平台根地址，不含末尾斜杠
     */
    private String baseUrl = "https://agentapi.xinchacha.com";
    private String accessKeyId;
    private String accessKeySecret;
    /**
     * AutoSsl 账号，一键配置提交订单时使用
     */
    private String autoSslAccount;
    /**
     * 加密算法，默认 RSA
     */
    private String encryptMethod = "RSA";
    /**
     * 域名验证方式。一键配置已固定提交 FILE，此项不再参与提交。
     */
    private String verificationMethod = "FILE";
    /**
     * 申请人姓，未配置时回落订单操作人姓名
     */
    private String applyFirstName;
    /**
     * 申请人名，未配置时回落订单操作人姓名
     */
    private String applyLastName;
    /**
     * 申请单位名称（固定值）
     */
    private String companyName;
    private String country = "中国";
    private String province;
    private String city;
    /**
     * 验证/联系邮箱
     */
    private String email = "zhaoli@xiehuiyi.com";
    /**
     * 为 true 时提交订单用 email 作为 autoSslAccount（验证邮件发到该邮箱账号）
     */
    private boolean autoSslAccountUseEmail = false;
    /**
     * 申请单位电话，未配置时回落操作人手机号
     */
    private String companyTel;
    /**
     * 申请人身份证号，OV 必填
     */
    private String applyIdCardNo;
    /**
     * 身份证正面文件标识（信查查上传接口返回），OV 必填
     */
    private String idCardFrontFile;
    /**
     * 身份证反面文件标识（信查查上传接口返回），OV 必填
     */
    private String idCardBackFile;
    /**
     * 营业执照文件标识（信查查上传接口返回），OV 必填
     */
    private String businessLicenseFile;
    /**
     * 授权书文件标识，非法人申请时必填
     */
    private String authorizationDocumentFile;
    /**
     * 授权人姓名，需与授权文件一致
     */
    private String authorizationName;
    /**
     * 授权日期 yyyy-MM-dd，需与授权文件一致
     */
    private String authorizationDate;
    /**
     * 授权人职位，需与授权文件一致
     */
    private String authorizationPosition;

    public XinChaChaProperties() {
    }

    /**
     * 开放平台根地址，不含末尾斜杠
     */
    public String getBaseUrl() {
        return this.baseUrl;
    }

    public String getAccessKeyId() {
        return this.accessKeyId;
    }

    public String getAccessKeySecret() {
        return this.accessKeySecret;
    }

    /**
     * AutoSsl 账号，一键配置提交订单时使用
     */
    public String getAutoSslAccount() {
        return this.autoSslAccount;
    }

    /**
     * 加密算法，默认 RSA
     */
    public String getEncryptMethod() {
        return this.encryptMethod;
    }

    /**
     * 域名验证方式。一键配置已固定提交 FILE，此项不再参与提交。
     */
    public String getVerificationMethod() {
        return this.verificationMethod;
    }

    /**
     * 申请人姓，未配置时回落订单操作人姓名
     */
    public String getApplyFirstName() {
        return this.applyFirstName;
    }

    /**
     * 申请人名，未配置时回落订单操作人姓名
     */
    public String getApplyLastName() {
        return this.applyLastName;
    }

    /**
     * 申请单位名称（固定值）
     */
    public String getCompanyName() {
        return this.companyName;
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

    /**
     * 验证/联系邮箱
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * 为 true 时提交订单用 email 作为 autoSslAccount（验证邮件发到该邮箱账号）
     */
    public boolean isAutoSslAccountUseEmail() {
        return this.autoSslAccountUseEmail;
    }

    /**
     * 申请单位电话，未配置时回落操作人手机号
     */
    public String getCompanyTel() {
        return this.companyTel;
    }

    /**
     * 申请人身份证号，OV 必填
     */
    public String getApplyIdCardNo() {
        return this.applyIdCardNo;
    }

    /**
     * 身份证正面文件标识（信查查上传接口返回），OV 必填
     */
    public String getIdCardFrontFile() {
        return this.idCardFrontFile;
    }

    /**
     * 身份证反面文件标识（信查查上传接口返回），OV 必填
     */
    public String getIdCardBackFile() {
        return this.idCardBackFile;
    }

    /**
     * 营业执照文件标识（信查查上传接口返回），OV 必填
     */
    public String getBusinessLicenseFile() {
        return this.businessLicenseFile;
    }

    /**
     * 授权书文件标识，非法人申请时必填
     */
    public String getAuthorizationDocumentFile() {
        return this.authorizationDocumentFile;
    }

    /**
     * 授权人姓名，需与授权文件一致
     */
    public String getAuthorizationName() {
        return this.authorizationName;
    }

    /**
     * 授权日期 yyyy-MM-dd，需与授权文件一致
     */
    public String getAuthorizationDate() {
        return this.authorizationDate;
    }

    /**
     * 授权人职位，需与授权文件一致
     */
    public String getAuthorizationPosition() {
        return this.authorizationPosition;
    }

    /**
     * 开放平台根地址，不含末尾斜杠
     */
    public void setBaseUrl(final String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public void setAccessKeyId(final String accessKeyId) {
        this.accessKeyId = accessKeyId;
    }

    public void setAccessKeySecret(final String accessKeySecret) {
        this.accessKeySecret = accessKeySecret;
    }

    /**
     * AutoSsl 账号，一键配置提交订单时使用
     */
    public void setAutoSslAccount(final String autoSslAccount) {
        this.autoSslAccount = autoSslAccount;
    }

    /**
     * 加密算法，默认 RSA
     */
    public void setEncryptMethod(final String encryptMethod) {
        this.encryptMethod = encryptMethod;
    }

    /**
     * 域名验证方式。一键配置已固定提交 FILE，此项不再参与提交。
     */
    public void setVerificationMethod(final String verificationMethod) {
        this.verificationMethod = verificationMethod;
    }

    /**
     * 申请人姓，未配置时回落订单操作人姓名
     */
    public void setApplyFirstName(final String applyFirstName) {
        this.applyFirstName = applyFirstName;
    }

    /**
     * 申请人名，未配置时回落订单操作人姓名
     */
    public void setApplyLastName(final String applyLastName) {
        this.applyLastName = applyLastName;
    }

    /**
     * 申请单位名称（固定值）
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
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

    /**
     * 验证/联系邮箱
     */
    public void setEmail(final String email) {
        this.email = email;
    }

    /**
     * 为 true 时提交订单用 email 作为 autoSslAccount（验证邮件发到该邮箱账号）
     */
    public void setAutoSslAccountUseEmail(final boolean autoSslAccountUseEmail) {
        this.autoSslAccountUseEmail = autoSslAccountUseEmail;
    }

    /**
     * 申请单位电话，未配置时回落操作人手机号
     */
    public void setCompanyTel(final String companyTel) {
        this.companyTel = companyTel;
    }

    /**
     * 申请人身份证号，OV 必填
     */
    public void setApplyIdCardNo(final String applyIdCardNo) {
        this.applyIdCardNo = applyIdCardNo;
    }

    /**
     * 身份证正面文件标识（信查查上传接口返回），OV 必填
     */
    public void setIdCardFrontFile(final String idCardFrontFile) {
        this.idCardFrontFile = idCardFrontFile;
    }

    /**
     * 身份证反面文件标识（信查查上传接口返回），OV 必填
     */
    public void setIdCardBackFile(final String idCardBackFile) {
        this.idCardBackFile = idCardBackFile;
    }

    /**
     * 营业执照文件标识（信查查上传接口返回），OV 必填
     */
    public void setBusinessLicenseFile(final String businessLicenseFile) {
        this.businessLicenseFile = businessLicenseFile;
    }

    /**
     * 授权书文件标识，非法人申请时必填
     */
    public void setAuthorizationDocumentFile(final String authorizationDocumentFile) {
        this.authorizationDocumentFile = authorizationDocumentFile;
    }

    /**
     * 授权人姓名，需与授权文件一致
     */
    public void setAuthorizationName(final String authorizationName) {
        this.authorizationName = authorizationName;
    }

    /**
     * 授权日期 yyyy-MM-dd，需与授权文件一致
     */
    public void setAuthorizationDate(final String authorizationDate) {
        this.authorizationDate = authorizationDate;
    }

    /**
     * 授权人职位，需与授权文件一致
     */
    public void setAuthorizationPosition(final String authorizationPosition) {
        this.authorizationPosition = authorizationPosition;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XinChaChaProperties)) return false;
        final XinChaChaProperties other = (XinChaChaProperties) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isAutoSslAccountUseEmail() != other.isAutoSslAccountUseEmail()) return false;
        final Object this$baseUrl = this.getBaseUrl();
        final Object other$baseUrl = other.getBaseUrl();
        if (this$baseUrl == null ? other$baseUrl != null : !this$baseUrl.equals(other$baseUrl)) return false;
        final Object this$accessKeyId = this.getAccessKeyId();
        final Object other$accessKeyId = other.getAccessKeyId();
        if (this$accessKeyId == null ? other$accessKeyId != null : !this$accessKeyId.equals(other$accessKeyId)) return false;
        final Object this$accessKeySecret = this.getAccessKeySecret();
        final Object other$accessKeySecret = other.getAccessKeySecret();
        if (this$accessKeySecret == null ? other$accessKeySecret != null : !this$accessKeySecret.equals(other$accessKeySecret)) return false;
        final Object this$autoSslAccount = this.getAutoSslAccount();
        final Object other$autoSslAccount = other.getAutoSslAccount();
        if (this$autoSslAccount == null ? other$autoSslAccount != null : !this$autoSslAccount.equals(other$autoSslAccount)) return false;
        final Object this$encryptMethod = this.getEncryptMethod();
        final Object other$encryptMethod = other.getEncryptMethod();
        if (this$encryptMethod == null ? other$encryptMethod != null : !this$encryptMethod.equals(other$encryptMethod)) return false;
        final Object this$verificationMethod = this.getVerificationMethod();
        final Object other$verificationMethod = other.getVerificationMethod();
        if (this$verificationMethod == null ? other$verificationMethod != null : !this$verificationMethod.equals(other$verificationMethod)) return false;
        final Object this$applyFirstName = this.getApplyFirstName();
        final Object other$applyFirstName = other.getApplyFirstName();
        if (this$applyFirstName == null ? other$applyFirstName != null : !this$applyFirstName.equals(other$applyFirstName)) return false;
        final Object this$applyLastName = this.getApplyLastName();
        final Object other$applyLastName = other.getApplyLastName();
        if (this$applyLastName == null ? other$applyLastName != null : !this$applyLastName.equals(other$applyLastName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$country = this.getCountry();
        final Object other$country = other.getCountry();
        if (this$country == null ? other$country != null : !this$country.equals(other$country)) return false;
        final Object this$province = this.getProvince();
        final Object other$province = other.getProvince();
        if (this$province == null ? other$province != null : !this$province.equals(other$province)) return false;
        final Object this$city = this.getCity();
        final Object other$city = other.getCity();
        if (this$city == null ? other$city != null : !this$city.equals(other$city)) return false;
        final Object this$email = this.getEmail();
        final Object other$email = other.getEmail();
        if (this$email == null ? other$email != null : !this$email.equals(other$email)) return false;
        final Object this$companyTel = this.getCompanyTel();
        final Object other$companyTel = other.getCompanyTel();
        if (this$companyTel == null ? other$companyTel != null : !this$companyTel.equals(other$companyTel)) return false;
        final Object this$applyIdCardNo = this.getApplyIdCardNo();
        final Object other$applyIdCardNo = other.getApplyIdCardNo();
        if (this$applyIdCardNo == null ? other$applyIdCardNo != null : !this$applyIdCardNo.equals(other$applyIdCardNo)) return false;
        final Object this$idCardFrontFile = this.getIdCardFrontFile();
        final Object other$idCardFrontFile = other.getIdCardFrontFile();
        if (this$idCardFrontFile == null ? other$idCardFrontFile != null : !this$idCardFrontFile.equals(other$idCardFrontFile)) return false;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XinChaChaProperties;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isAutoSslAccountUseEmail() ? 79 : 97);
        final Object $baseUrl = this.getBaseUrl();
        result = result * PRIME + ($baseUrl == null ? 43 : $baseUrl.hashCode());
        final Object $accessKeyId = this.getAccessKeyId();
        result = result * PRIME + ($accessKeyId == null ? 43 : $accessKeyId.hashCode());
        final Object $accessKeySecret = this.getAccessKeySecret();
        result = result * PRIME + ($accessKeySecret == null ? 43 : $accessKeySecret.hashCode());
        final Object $autoSslAccount = this.getAutoSslAccount();
        result = result * PRIME + ($autoSslAccount == null ? 43 : $autoSslAccount.hashCode());
        final Object $encryptMethod = this.getEncryptMethod();
        result = result * PRIME + ($encryptMethod == null ? 43 : $encryptMethod.hashCode());
        final Object $verificationMethod = this.getVerificationMethod();
        result = result * PRIME + ($verificationMethod == null ? 43 : $verificationMethod.hashCode());
        final Object $applyFirstName = this.getApplyFirstName();
        result = result * PRIME + ($applyFirstName == null ? 43 : $applyFirstName.hashCode());
        final Object $applyLastName = this.getApplyLastName();
        result = result * PRIME + ($applyLastName == null ? 43 : $applyLastName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $country = this.getCountry();
        result = result * PRIME + ($country == null ? 43 : $country.hashCode());
        final Object $province = this.getProvince();
        result = result * PRIME + ($province == null ? 43 : $province.hashCode());
        final Object $city = this.getCity();
        result = result * PRIME + ($city == null ? 43 : $city.hashCode());
        final Object $email = this.getEmail();
        result = result * PRIME + ($email == null ? 43 : $email.hashCode());
        final Object $companyTel = this.getCompanyTel();
        result = result * PRIME + ($companyTel == null ? 43 : $companyTel.hashCode());
        final Object $applyIdCardNo = this.getApplyIdCardNo();
        result = result * PRIME + ($applyIdCardNo == null ? 43 : $applyIdCardNo.hashCode());
        final Object $idCardFrontFile = this.getIdCardFrontFile();
        result = result * PRIME + ($idCardFrontFile == null ? 43 : $idCardFrontFile.hashCode());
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
        return result;
    }

    @Override
    public String toString() {
        return "XinChaChaProperties(baseUrl=" + this.getBaseUrl() + ", accessKeyId=" + this.getAccessKeyId() + ", accessKeySecret=" + this.getAccessKeySecret() + ", autoSslAccount=" + this.getAutoSslAccount() + ", encryptMethod=" + this.getEncryptMethod() + ", verificationMethod=" + this.getVerificationMethod() + ", applyFirstName=" + this.getApplyFirstName() + ", applyLastName=" + this.getApplyLastName() + ", companyName=" + this.getCompanyName() + ", country=" + this.getCountry() + ", province=" + this.getProvince() + ", city=" + this.getCity() + ", email=" + this.getEmail() + ", autoSslAccountUseEmail=" + this.isAutoSslAccountUseEmail() + ", companyTel=" + this.getCompanyTel() + ", applyIdCardNo=" + this.getApplyIdCardNo() + ", idCardFrontFile=" + this.getIdCardFrontFile() + ", idCardBackFile=" + this.getIdCardBackFile() + ", businessLicenseFile=" + this.getBusinessLicenseFile() + ", authorizationDocumentFile=" + this.getAuthorizationDocumentFile() + ", authorizationName=" + this.getAuthorizationName() + ", authorizationDate=" + this.getAuthorizationDate() + ", authorizationPosition=" + this.getAuthorizationPosition() + ")";
    }
}
