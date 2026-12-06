package com.shy.common.dto.bizForm;

import com.shy.common.annotation.BizField;
import com.shy.common.annotation.Ignore;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.TenantShIdBody;
import com.shy.common.itfc.BizFormDtoToFieldAnswer;
import java.util.Date;
import java.util.List;

/**
 * @author lxl
 * @Description 表单-单位默认字段映射对象
 * @createTime 2024年06月21日 14:07:00
 */
public class CompanyFormDto implements BizFormDtoToFieldAnswer, TenantShIdBody {
    @Ignore
    private Integer shId;
    @Ignore
    private Long companyId;
    @Ignore
    private Long adminId;
    @Ignore
    private String password;
    private String companyName;
    private String companyType;
    private Date registerTime;
    private String logoPic;
    private String corpName;
    private String corpMobile;
    private String corpIdCard;
    private String creditCode;
    private String companyPhone;
    private String mainProduct;
    private String companyWebsite;
    private String wxPublicAccount;
    private String publicCharity;
    private String listedCode;
    private String workPlace;
    @BizField(BizField.BizType.CLASSIFICATION)
    private List<Integer> industryIds;
    private String totalAssets;
    private String yearSale;
    private String yearTaxes;
    private String totalStaff;
    private String businessLicense;
    private String registerFund;
    private String companyProduct;
    private String companyBrief;
    @Ignore
    private List<FormFieldBo> formAnswers;

    @Override
    public Boolean needAssemblePropertyAnswerMap() {
        return true;
    }

    public CompanyFormDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getAdminId() {
        return this.adminId;
    }

    public String getPassword() {
        return this.password;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyType() {
        return this.companyType;
    }

    public Date getRegisterTime() {
        return this.registerTime;
    }

    public String getLogoPic() {
        return this.logoPic;
    }

    public String getCorpName() {
        return this.corpName;
    }

    public String getCorpMobile() {
        return this.corpMobile;
    }

    public String getCorpIdCard() {
        return this.corpIdCard;
    }

    public String getCreditCode() {
        return this.creditCode;
    }

    public String getCompanyPhone() {
        return this.companyPhone;
    }

    public String getMainProduct() {
        return this.mainProduct;
    }

    public String getCompanyWebsite() {
        return this.companyWebsite;
    }

    public String getWxPublicAccount() {
        return this.wxPublicAccount;
    }

    public String getPublicCharity() {
        return this.publicCharity;
    }

    public String getListedCode() {
        return this.listedCode;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public List<Integer> getIndustryIds() {
        return this.industryIds;
    }

    public String getTotalAssets() {
        return this.totalAssets;
    }

    public String getYearSale() {
        return this.yearSale;
    }

    public String getYearTaxes() {
        return this.yearTaxes;
    }

    public String getTotalStaff() {
        return this.totalStaff;
    }

    public String getBusinessLicense() {
        return this.businessLicense;
    }

    public String getRegisterFund() {
        return this.registerFund;
    }

    public String getCompanyProduct() {
        return this.companyProduct;
    }

    public String getCompanyBrief() {
        return this.companyBrief;
    }

    public List<FormFieldBo> getFormAnswers() {
        return this.formAnswers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setAdminId(final Long adminId) {
        this.adminId = adminId;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyType(final String companyType) {
        this.companyType = companyType;
    }

    public void setRegisterTime(final Date registerTime) {
        this.registerTime = registerTime;
    }

    public void setLogoPic(final String logoPic) {
        this.logoPic = logoPic;
    }

    public void setCorpName(final String corpName) {
        this.corpName = corpName;
    }

    public void setCorpMobile(final String corpMobile) {
        this.corpMobile = corpMobile;
    }

    public void setCorpIdCard(final String corpIdCard) {
        this.corpIdCard = corpIdCard;
    }

    public void setCreditCode(final String creditCode) {
        this.creditCode = creditCode;
    }

    public void setCompanyPhone(final String companyPhone) {
        this.companyPhone = companyPhone;
    }

    public void setMainProduct(final String mainProduct) {
        this.mainProduct = mainProduct;
    }

    public void setCompanyWebsite(final String companyWebsite) {
        this.companyWebsite = companyWebsite;
    }

    public void setWxPublicAccount(final String wxPublicAccount) {
        this.wxPublicAccount = wxPublicAccount;
    }

    public void setPublicCharity(final String publicCharity) {
        this.publicCharity = publicCharity;
    }

    public void setListedCode(final String listedCode) {
        this.listedCode = listedCode;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setIndustryIds(final List<Integer> industryIds) {
        this.industryIds = industryIds;
    }

    public void setTotalAssets(final String totalAssets) {
        this.totalAssets = totalAssets;
    }

    public void setYearSale(final String yearSale) {
        this.yearSale = yearSale;
    }

    public void setYearTaxes(final String yearTaxes) {
        this.yearTaxes = yearTaxes;
    }

    public void setTotalStaff(final String totalStaff) {
        this.totalStaff = totalStaff;
    }

    public void setBusinessLicense(final String businessLicense) {
        this.businessLicense = businessLicense;
    }

    public void setRegisterFund(final String registerFund) {
        this.registerFund = registerFund;
    }

    public void setCompanyProduct(final String companyProduct) {
        this.companyProduct = companyProduct;
    }

    public void setCompanyBrief(final String companyBrief) {
        this.companyBrief = companyBrief;
    }

    public void setFormAnswers(final List<FormFieldBo> formAnswers) {
        this.formAnswers = formAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyFormDto)) return false;
        final CompanyFormDto other = (CompanyFormDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$adminId = this.getAdminId();
        final Object other$adminId = other.getAdminId();
        if (this$adminId == null ? other$adminId != null : !this$adminId.equals(other$adminId)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyType = this.getCompanyType();
        final Object other$companyType = other.getCompanyType();
        if (this$companyType == null ? other$companyType != null : !this$companyType.equals(other$companyType)) return false;
        final Object this$registerTime = this.getRegisterTime();
        final Object other$registerTime = other.getRegisterTime();
        if (this$registerTime == null ? other$registerTime != null : !this$registerTime.equals(other$registerTime)) return false;
        final Object this$logoPic = this.getLogoPic();
        final Object other$logoPic = other.getLogoPic();
        if (this$logoPic == null ? other$logoPic != null : !this$logoPic.equals(other$logoPic)) return false;
        final Object this$corpName = this.getCorpName();
        final Object other$corpName = other.getCorpName();
        if (this$corpName == null ? other$corpName != null : !this$corpName.equals(other$corpName)) return false;
        final Object this$corpMobile = this.getCorpMobile();
        final Object other$corpMobile = other.getCorpMobile();
        if (this$corpMobile == null ? other$corpMobile != null : !this$corpMobile.equals(other$corpMobile)) return false;
        final Object this$corpIdCard = this.getCorpIdCard();
        final Object other$corpIdCard = other.getCorpIdCard();
        if (this$corpIdCard == null ? other$corpIdCard != null : !this$corpIdCard.equals(other$corpIdCard)) return false;
        final Object this$creditCode = this.getCreditCode();
        final Object other$creditCode = other.getCreditCode();
        if (this$creditCode == null ? other$creditCode != null : !this$creditCode.equals(other$creditCode)) return false;
        final Object this$companyPhone = this.getCompanyPhone();
        final Object other$companyPhone = other.getCompanyPhone();
        if (this$companyPhone == null ? other$companyPhone != null : !this$companyPhone.equals(other$companyPhone)) return false;
        final Object this$mainProduct = this.getMainProduct();
        final Object other$mainProduct = other.getMainProduct();
        if (this$mainProduct == null ? other$mainProduct != null : !this$mainProduct.equals(other$mainProduct)) return false;
        final Object this$companyWebsite = this.getCompanyWebsite();
        final Object other$companyWebsite = other.getCompanyWebsite();
        if (this$companyWebsite == null ? other$companyWebsite != null : !this$companyWebsite.equals(other$companyWebsite)) return false;
        final Object this$wxPublicAccount = this.getWxPublicAccount();
        final Object other$wxPublicAccount = other.getWxPublicAccount();
        if (this$wxPublicAccount == null ? other$wxPublicAccount != null : !this$wxPublicAccount.equals(other$wxPublicAccount)) return false;
        final Object this$publicCharity = this.getPublicCharity();
        final Object other$publicCharity = other.getPublicCharity();
        if (this$publicCharity == null ? other$publicCharity != null : !this$publicCharity.equals(other$publicCharity)) return false;
        final Object this$listedCode = this.getListedCode();
        final Object other$listedCode = other.getListedCode();
        if (this$listedCode == null ? other$listedCode != null : !this$listedCode.equals(other$listedCode)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$industryIds = this.getIndustryIds();
        final Object other$industryIds = other.getIndustryIds();
        if (this$industryIds == null ? other$industryIds != null : !this$industryIds.equals(other$industryIds)) return false;
        final Object this$totalAssets = this.getTotalAssets();
        final Object other$totalAssets = other.getTotalAssets();
        if (this$totalAssets == null ? other$totalAssets != null : !this$totalAssets.equals(other$totalAssets)) return false;
        final Object this$yearSale = this.getYearSale();
        final Object other$yearSale = other.getYearSale();
        if (this$yearSale == null ? other$yearSale != null : !this$yearSale.equals(other$yearSale)) return false;
        final Object this$yearTaxes = this.getYearTaxes();
        final Object other$yearTaxes = other.getYearTaxes();
        if (this$yearTaxes == null ? other$yearTaxes != null : !this$yearTaxes.equals(other$yearTaxes)) return false;
        final Object this$totalStaff = this.getTotalStaff();
        final Object other$totalStaff = other.getTotalStaff();
        if (this$totalStaff == null ? other$totalStaff != null : !this$totalStaff.equals(other$totalStaff)) return false;
        final Object this$businessLicense = this.getBusinessLicense();
        final Object other$businessLicense = other.getBusinessLicense();
        if (this$businessLicense == null ? other$businessLicense != null : !this$businessLicense.equals(other$businessLicense)) return false;
        final Object this$registerFund = this.getRegisterFund();
        final Object other$registerFund = other.getRegisterFund();
        if (this$registerFund == null ? other$registerFund != null : !this$registerFund.equals(other$registerFund)) return false;
        final Object this$companyProduct = this.getCompanyProduct();
        final Object other$companyProduct = other.getCompanyProduct();
        if (this$companyProduct == null ? other$companyProduct != null : !this$companyProduct.equals(other$companyProduct)) return false;
        final Object this$companyBrief = this.getCompanyBrief();
        final Object other$companyBrief = other.getCompanyBrief();
        if (this$companyBrief == null ? other$companyBrief != null : !this$companyBrief.equals(other$companyBrief)) return false;
        final Object this$formAnswers = this.getFormAnswers();
        final Object other$formAnswers = other.getFormAnswers();
        if (this$formAnswers == null ? other$formAnswers != null : !this$formAnswers.equals(other$formAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyFormDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $adminId = this.getAdminId();
        result = result * PRIME + ($adminId == null ? 43 : $adminId.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyType = this.getCompanyType();
        result = result * PRIME + ($companyType == null ? 43 : $companyType.hashCode());
        final Object $registerTime = this.getRegisterTime();
        result = result * PRIME + ($registerTime == null ? 43 : $registerTime.hashCode());
        final Object $logoPic = this.getLogoPic();
        result = result * PRIME + ($logoPic == null ? 43 : $logoPic.hashCode());
        final Object $corpName = this.getCorpName();
        result = result * PRIME + ($corpName == null ? 43 : $corpName.hashCode());
        final Object $corpMobile = this.getCorpMobile();
        result = result * PRIME + ($corpMobile == null ? 43 : $corpMobile.hashCode());
        final Object $corpIdCard = this.getCorpIdCard();
        result = result * PRIME + ($corpIdCard == null ? 43 : $corpIdCard.hashCode());
        final Object $creditCode = this.getCreditCode();
        result = result * PRIME + ($creditCode == null ? 43 : $creditCode.hashCode());
        final Object $companyPhone = this.getCompanyPhone();
        result = result * PRIME + ($companyPhone == null ? 43 : $companyPhone.hashCode());
        final Object $mainProduct = this.getMainProduct();
        result = result * PRIME + ($mainProduct == null ? 43 : $mainProduct.hashCode());
        final Object $companyWebsite = this.getCompanyWebsite();
        result = result * PRIME + ($companyWebsite == null ? 43 : $companyWebsite.hashCode());
        final Object $wxPublicAccount = this.getWxPublicAccount();
        result = result * PRIME + ($wxPublicAccount == null ? 43 : $wxPublicAccount.hashCode());
        final Object $publicCharity = this.getPublicCharity();
        result = result * PRIME + ($publicCharity == null ? 43 : $publicCharity.hashCode());
        final Object $listedCode = this.getListedCode();
        result = result * PRIME + ($listedCode == null ? 43 : $listedCode.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $industryIds = this.getIndustryIds();
        result = result * PRIME + ($industryIds == null ? 43 : $industryIds.hashCode());
        final Object $totalAssets = this.getTotalAssets();
        result = result * PRIME + ($totalAssets == null ? 43 : $totalAssets.hashCode());
        final Object $yearSale = this.getYearSale();
        result = result * PRIME + ($yearSale == null ? 43 : $yearSale.hashCode());
        final Object $yearTaxes = this.getYearTaxes();
        result = result * PRIME + ($yearTaxes == null ? 43 : $yearTaxes.hashCode());
        final Object $totalStaff = this.getTotalStaff();
        result = result * PRIME + ($totalStaff == null ? 43 : $totalStaff.hashCode());
        final Object $businessLicense = this.getBusinessLicense();
        result = result * PRIME + ($businessLicense == null ? 43 : $businessLicense.hashCode());
        final Object $registerFund = this.getRegisterFund();
        result = result * PRIME + ($registerFund == null ? 43 : $registerFund.hashCode());
        final Object $companyProduct = this.getCompanyProduct();
        result = result * PRIME + ($companyProduct == null ? 43 : $companyProduct.hashCode());
        final Object $companyBrief = this.getCompanyBrief();
        result = result * PRIME + ($companyBrief == null ? 43 : $companyBrief.hashCode());
        final Object $formAnswers = this.getFormAnswers();
        result = result * PRIME + ($formAnswers == null ? 43 : $formAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyFormDto(shId=" + this.getShId() + ", companyId=" + this.getCompanyId() + ", adminId=" + this.getAdminId() + ", password=" + this.getPassword() + ", companyName=" + this.getCompanyName() + ", companyType=" + this.getCompanyType() + ", registerTime=" + this.getRegisterTime() + ", logoPic=" + this.getLogoPic() + ", corpName=" + this.getCorpName() + ", corpMobile=" + this.getCorpMobile() + ", corpIdCard=" + this.getCorpIdCard() + ", creditCode=" + this.getCreditCode() + ", companyPhone=" + this.getCompanyPhone() + ", mainProduct=" + this.getMainProduct() + ", companyWebsite=" + this.getCompanyWebsite() + ", wxPublicAccount=" + this.getWxPublicAccount() + ", publicCharity=" + this.getPublicCharity() + ", listedCode=" + this.getListedCode() + ", workPlace=" + this.getWorkPlace() + ", industryIds=" + this.getIndustryIds() + ", totalAssets=" + this.getTotalAssets() + ", yearSale=" + this.getYearSale() + ", yearTaxes=" + this.getYearTaxes() + ", totalStaff=" + this.getTotalStaff() + ", businessLicense=" + this.getBusinessLicense() + ", registerFund=" + this.getRegisterFund() + ", companyProduct=" + this.getCompanyProduct() + ", companyBrief=" + this.getCompanyBrief() + ", formAnswers=" + this.getFormAnswers() + ")";
    }
}
