package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_setup_checklist`")
public class XhySetupChecklist implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`has_official_account`")
    private Integer hasOfficialAccount;
    @Column(name = "`status`")
    private Integer status;
    @Column(name = "`submit_time`")
    private Date submitTime;
    // Step1: 小程序搭建材料
    @Column(name = "`mina_account_email`")
    private String minaAccountEmail;
    @Column(name = "`mina_account_password`")
    private String minaAccountPassword;
    @Column(name = "`gzh_account_email`")
    private String gzhAccountEmail;
    @Column(name = "`gzh_account_password`")
    private String gzhAccountPassword;
    @Column(name = "`chamber_name`")
    private String chamberName;
    @Column(name = "`chamber_short_name`")
    private String chamberShortName;
    @Column(name = "`chamber_purpose`")
    private String chamberPurpose;
    @Column(name = "`corp_account_bank_name`")
    private String corpAccountBankName;
    @Column(name = "`corp_account_account_name`")
    private String corpAccountAccountName;
    @Column(name = "`corp_account_account`")
    private String corpAccountAccount;
    @Column(name = "`mina_admin_name`")
    private String minaAdminName;
    @Column(name = "`mina_admin_mobile`")
    private String minaAdminMobile;
    @Column(name = "`mina_admin_id_card`")
    private String minaAdminIdCard;
    @Column(name = "`mina_admin_telephone`")
    private String minaAdminTelephone;
    @Column(name = "`cert_logo`")
    private String certLogo;
    @Column(name = "`cert_register_cert_img`")
    private String certRegisterCertImg;
    @Column(name = "`cert_apply_form_file`")
    private String certApplyFormFile;
    @Column(name = "`contact_contact_user`")
    private String contactContactUser;
    @Column(name = "`contact_contact_mobile`")
    private String contactContactMobile;
    @Column(name = "`contact_address`")
    private String contactAddress;
    @Column(name = "`site_bd_stat_code`")
    private String siteBdStatCode;
    // Step2: 备案材料
    @Column(name = "`filing_legal_id_front`")
    private String filingLegalIdFront;
    @Column(name = "`filing_legal_id_back`")
    private String filingLegalIdBack;
    @Column(name = "`filing_legal_mobile`")
    private String filingLegalMobile;
    @Column(name = "`filing_legal_email`")
    private String filingLegalEmail;
    @Column(name = "`filing_legal_emergency_mobile`")
    private String filingLegalEmergencyMobile;
    @Column(name = "`filing_admin_id_front`")
    private String filingAdminIdFront;
    @Column(name = "`filing_admin_id_back`")
    private String filingAdminIdBack;
    @Column(name = "`filing_admin_mobile`")
    private String filingAdminMobile;
    @Column(name = "`filing_admin_email`")
    private String filingAdminEmail;
    @Column(name = "`filing_admin_emergency_mobile`")
    private String filingAdminEmergencyMobile;
    @Column(name = "`filing_mina_auth_letter`")
    private String filingMinaAuthLetter;
    @Column(name = "`filing_guangdong_service_commitment`")
    private String filingGuangdongServiceCommitment;
    @Column(name = "`filing_website_auth_letter_shanghai`")
    private String filingWebsiteAuthLetterShanghai;
    @Column(name = "`filing_website_auth_letter_non_shanghai`")
    private String filingWebsiteAuthLetterNonShanghai;
    // Step3: 管理员列表 JSON
    @Column(name = "`admin_list`")
    private String adminList;
    // Step4: 分支机构及职务 JSON
    @Column(name = "`branch_list`")
    private String branchList;
    // Step5: 微信支付
    @Column(name = "`payment_register_cert`")
    private String paymentRegisterCert;
    @Column(name = "`payment_bank_name`")
    private String paymentBankName;
    @Column(name = "`payment_account_name`")
    private String paymentAccountName;
    @Column(name = "`payment_account_no`")
    private String paymentAccountNo;
    @Column(name = "`payment_merchant_phone`")
    private String paymentMerchantPhone;
    @Column(name = "`payment_offline_photo`")
    private String paymentOfflinePhoto;
    @Column(name = "`payment_legal_name`")
    private String paymentLegalName;
    @Column(name = "`payment_legal_mobile`")
    private String paymentLegalMobile;
    @Column(name = "`payment_legal_email`")
    private String paymentLegalEmail;
    @Column(name = "`payment_legal_id_front`")
    private String paymentLegalIdFront;
    @Column(name = "`payment_legal_id_back`")
    private String paymentLegalIdBack;
    @Column(name = "`payment_need_agent`")
    private Integer paymentNeedAgent;
    @Column(name = "`payment_agent_name`")
    private String paymentAgentName;
    @Column(name = "`payment_agent_mobile`")
    private String paymentAgentMobile;
    @Column(name = "`payment_agent_email`")
    private String paymentAgentEmail;
    @Column(name = "`payment_agent_id_front`")
    private String paymentAgentIdFront;
    @Column(name = "`payment_agent_id_back`")
    private String paymentAgentIdBack;
    @Column(name = "`payment_auth_letter`")
    private String paymentAuthLetter;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhySetupChecklist() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getHasOfficialAccount() {
        return this.hasOfficialAccount;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Date getSubmitTime() {
        return this.submitTime;
    }

    public String getMinaAccountEmail() {
        return this.minaAccountEmail;
    }

    public String getMinaAccountPassword() {
        return this.minaAccountPassword;
    }

    public String getGzhAccountEmail() {
        return this.gzhAccountEmail;
    }

    public String getGzhAccountPassword() {
        return this.gzhAccountPassword;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public String getChamberShortName() {
        return this.chamberShortName;
    }

    public String getChamberPurpose() {
        return this.chamberPurpose;
    }

    public String getCorpAccountBankName() {
        return this.corpAccountBankName;
    }

    public String getCorpAccountAccountName() {
        return this.corpAccountAccountName;
    }

    public String getCorpAccountAccount() {
        return this.corpAccountAccount;
    }

    public String getMinaAdminName() {
        return this.minaAdminName;
    }

    public String getMinaAdminMobile() {
        return this.minaAdminMobile;
    }

    public String getMinaAdminIdCard() {
        return this.minaAdminIdCard;
    }

    public String getMinaAdminTelephone() {
        return this.minaAdminTelephone;
    }

    public String getCertLogo() {
        return this.certLogo;
    }

    public String getCertRegisterCertImg() {
        return this.certRegisterCertImg;
    }

    public String getCertApplyFormFile() {
        return this.certApplyFormFile;
    }

    public String getContactContactUser() {
        return this.contactContactUser;
    }

    public String getContactContactMobile() {
        return this.contactContactMobile;
    }

    public String getContactAddress() {
        return this.contactAddress;
    }

    public String getSiteBdStatCode() {
        return this.siteBdStatCode;
    }

    public String getFilingLegalIdFront() {
        return this.filingLegalIdFront;
    }

    public String getFilingLegalIdBack() {
        return this.filingLegalIdBack;
    }

    public String getFilingLegalMobile() {
        return this.filingLegalMobile;
    }

    public String getFilingLegalEmail() {
        return this.filingLegalEmail;
    }

    public String getFilingLegalEmergencyMobile() {
        return this.filingLegalEmergencyMobile;
    }

    public String getFilingAdminIdFront() {
        return this.filingAdminIdFront;
    }

    public String getFilingAdminIdBack() {
        return this.filingAdminIdBack;
    }

    public String getFilingAdminMobile() {
        return this.filingAdminMobile;
    }

    public String getFilingAdminEmail() {
        return this.filingAdminEmail;
    }

    public String getFilingAdminEmergencyMobile() {
        return this.filingAdminEmergencyMobile;
    }

    public String getFilingMinaAuthLetter() {
        return this.filingMinaAuthLetter;
    }

    public String getFilingGuangdongServiceCommitment() {
        return this.filingGuangdongServiceCommitment;
    }

    public String getFilingWebsiteAuthLetterShanghai() {
        return this.filingWebsiteAuthLetterShanghai;
    }

    public String getFilingWebsiteAuthLetterNonShanghai() {
        return this.filingWebsiteAuthLetterNonShanghai;
    }

    public String getAdminList() {
        return this.adminList;
    }

    public String getBranchList() {
        return this.branchList;
    }

    public String getPaymentRegisterCert() {
        return this.paymentRegisterCert;
    }

    public String getPaymentBankName() {
        return this.paymentBankName;
    }

    public String getPaymentAccountName() {
        return this.paymentAccountName;
    }

    public String getPaymentAccountNo() {
        return this.paymentAccountNo;
    }

    public String getPaymentMerchantPhone() {
        return this.paymentMerchantPhone;
    }

    public String getPaymentOfflinePhoto() {
        return this.paymentOfflinePhoto;
    }

    public String getPaymentLegalName() {
        return this.paymentLegalName;
    }

    public String getPaymentLegalMobile() {
        return this.paymentLegalMobile;
    }

    public String getPaymentLegalEmail() {
        return this.paymentLegalEmail;
    }

    public String getPaymentLegalIdFront() {
        return this.paymentLegalIdFront;
    }

    public String getPaymentLegalIdBack() {
        return this.paymentLegalIdBack;
    }

    public Integer getPaymentNeedAgent() {
        return this.paymentNeedAgent;
    }

    public String getPaymentAgentName() {
        return this.paymentAgentName;
    }

    public String getPaymentAgentMobile() {
        return this.paymentAgentMobile;
    }

    public String getPaymentAgentEmail() {
        return this.paymentAgentEmail;
    }

    public String getPaymentAgentIdFront() {
        return this.paymentAgentIdFront;
    }

    public String getPaymentAgentIdBack() {
        return this.paymentAgentIdBack;
    }

    public String getPaymentAuthLetter() {
        return this.paymentAuthLetter;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setHasOfficialAccount(final Integer hasOfficialAccount) {
        this.hasOfficialAccount = hasOfficialAccount;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setSubmitTime(final Date submitTime) {
        this.submitTime = submitTime;
    }

    public void setMinaAccountEmail(final String minaAccountEmail) {
        this.minaAccountEmail = minaAccountEmail;
    }

    public void setMinaAccountPassword(final String minaAccountPassword) {
        this.minaAccountPassword = minaAccountPassword;
    }

    public void setGzhAccountEmail(final String gzhAccountEmail) {
        this.gzhAccountEmail = gzhAccountEmail;
    }

    public void setGzhAccountPassword(final String gzhAccountPassword) {
        this.gzhAccountPassword = gzhAccountPassword;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setChamberShortName(final String chamberShortName) {
        this.chamberShortName = chamberShortName;
    }

    public void setChamberPurpose(final String chamberPurpose) {
        this.chamberPurpose = chamberPurpose;
    }

    public void setCorpAccountBankName(final String corpAccountBankName) {
        this.corpAccountBankName = corpAccountBankName;
    }

    public void setCorpAccountAccountName(final String corpAccountAccountName) {
        this.corpAccountAccountName = corpAccountAccountName;
    }

    public void setCorpAccountAccount(final String corpAccountAccount) {
        this.corpAccountAccount = corpAccountAccount;
    }

    public void setMinaAdminName(final String minaAdminName) {
        this.minaAdminName = minaAdminName;
    }

    public void setMinaAdminMobile(final String minaAdminMobile) {
        this.minaAdminMobile = minaAdminMobile;
    }

    public void setMinaAdminIdCard(final String minaAdminIdCard) {
        this.minaAdminIdCard = minaAdminIdCard;
    }

    public void setMinaAdminTelephone(final String minaAdminTelephone) {
        this.minaAdminTelephone = minaAdminTelephone;
    }

    public void setCertLogo(final String certLogo) {
        this.certLogo = certLogo;
    }

    public void setCertRegisterCertImg(final String certRegisterCertImg) {
        this.certRegisterCertImg = certRegisterCertImg;
    }

    public void setCertApplyFormFile(final String certApplyFormFile) {
        this.certApplyFormFile = certApplyFormFile;
    }

    public void setContactContactUser(final String contactContactUser) {
        this.contactContactUser = contactContactUser;
    }

    public void setContactContactMobile(final String contactContactMobile) {
        this.contactContactMobile = contactContactMobile;
    }

    public void setContactAddress(final String contactAddress) {
        this.contactAddress = contactAddress;
    }

    public void setSiteBdStatCode(final String siteBdStatCode) {
        this.siteBdStatCode = siteBdStatCode;
    }

    public void setFilingLegalIdFront(final String filingLegalIdFront) {
        this.filingLegalIdFront = filingLegalIdFront;
    }

    public void setFilingLegalIdBack(final String filingLegalIdBack) {
        this.filingLegalIdBack = filingLegalIdBack;
    }

    public void setFilingLegalMobile(final String filingLegalMobile) {
        this.filingLegalMobile = filingLegalMobile;
    }

    public void setFilingLegalEmail(final String filingLegalEmail) {
        this.filingLegalEmail = filingLegalEmail;
    }

    public void setFilingLegalEmergencyMobile(final String filingLegalEmergencyMobile) {
        this.filingLegalEmergencyMobile = filingLegalEmergencyMobile;
    }

    public void setFilingAdminIdFront(final String filingAdminIdFront) {
        this.filingAdminIdFront = filingAdminIdFront;
    }

    public void setFilingAdminIdBack(final String filingAdminIdBack) {
        this.filingAdminIdBack = filingAdminIdBack;
    }

    public void setFilingAdminMobile(final String filingAdminMobile) {
        this.filingAdminMobile = filingAdminMobile;
    }

    public void setFilingAdminEmail(final String filingAdminEmail) {
        this.filingAdminEmail = filingAdminEmail;
    }

    public void setFilingAdminEmergencyMobile(final String filingAdminEmergencyMobile) {
        this.filingAdminEmergencyMobile = filingAdminEmergencyMobile;
    }

    public void setFilingMinaAuthLetter(final String filingMinaAuthLetter) {
        this.filingMinaAuthLetter = filingMinaAuthLetter;
    }

    public void setFilingGuangdongServiceCommitment(final String filingGuangdongServiceCommitment) {
        this.filingGuangdongServiceCommitment = filingGuangdongServiceCommitment;
    }

    public void setFilingWebsiteAuthLetterShanghai(final String filingWebsiteAuthLetterShanghai) {
        this.filingWebsiteAuthLetterShanghai = filingWebsiteAuthLetterShanghai;
    }

    public void setFilingWebsiteAuthLetterNonShanghai(final String filingWebsiteAuthLetterNonShanghai) {
        this.filingWebsiteAuthLetterNonShanghai = filingWebsiteAuthLetterNonShanghai;
    }

    public void setAdminList(final String adminList) {
        this.adminList = adminList;
    }

    public void setBranchList(final String branchList) {
        this.branchList = branchList;
    }

    public void setPaymentRegisterCert(final String paymentRegisterCert) {
        this.paymentRegisterCert = paymentRegisterCert;
    }

    public void setPaymentBankName(final String paymentBankName) {
        this.paymentBankName = paymentBankName;
    }

    public void setPaymentAccountName(final String paymentAccountName) {
        this.paymentAccountName = paymentAccountName;
    }

    public void setPaymentAccountNo(final String paymentAccountNo) {
        this.paymentAccountNo = paymentAccountNo;
    }

    public void setPaymentMerchantPhone(final String paymentMerchantPhone) {
        this.paymentMerchantPhone = paymentMerchantPhone;
    }

    public void setPaymentOfflinePhoto(final String paymentOfflinePhoto) {
        this.paymentOfflinePhoto = paymentOfflinePhoto;
    }

    public void setPaymentLegalName(final String paymentLegalName) {
        this.paymentLegalName = paymentLegalName;
    }

    public void setPaymentLegalMobile(final String paymentLegalMobile) {
        this.paymentLegalMobile = paymentLegalMobile;
    }

    public void setPaymentLegalEmail(final String paymentLegalEmail) {
        this.paymentLegalEmail = paymentLegalEmail;
    }

    public void setPaymentLegalIdFront(final String paymentLegalIdFront) {
        this.paymentLegalIdFront = paymentLegalIdFront;
    }

    public void setPaymentLegalIdBack(final String paymentLegalIdBack) {
        this.paymentLegalIdBack = paymentLegalIdBack;
    }

    public void setPaymentNeedAgent(final Integer paymentNeedAgent) {
        this.paymentNeedAgent = paymentNeedAgent;
    }

    public void setPaymentAgentName(final String paymentAgentName) {
        this.paymentAgentName = paymentAgentName;
    }

    public void setPaymentAgentMobile(final String paymentAgentMobile) {
        this.paymentAgentMobile = paymentAgentMobile;
    }

    public void setPaymentAgentEmail(final String paymentAgentEmail) {
        this.paymentAgentEmail = paymentAgentEmail;
    }

    public void setPaymentAgentIdFront(final String paymentAgentIdFront) {
        this.paymentAgentIdFront = paymentAgentIdFront;
    }

    public void setPaymentAgentIdBack(final String paymentAgentIdBack) {
        this.paymentAgentIdBack = paymentAgentIdBack;
    }

    public void setPaymentAuthLetter(final String paymentAuthLetter) {
        this.paymentAuthLetter = paymentAuthLetter;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySetupChecklist)) return false;
        final XhySetupChecklist other = (XhySetupChecklist) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$hasOfficialAccount = this.getHasOfficialAccount();
        final Object other$hasOfficialAccount = other.getHasOfficialAccount();
        if (this$hasOfficialAccount == null ? other$hasOfficialAccount != null : !this$hasOfficialAccount.equals(other$hasOfficialAccount)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$paymentNeedAgent = this.getPaymentNeedAgent();
        final Object other$paymentNeedAgent = other.getPaymentNeedAgent();
        if (this$paymentNeedAgent == null ? other$paymentNeedAgent != null : !this$paymentNeedAgent.equals(other$paymentNeedAgent)) return false;
        final Object this$submitTime = this.getSubmitTime();
        final Object other$submitTime = other.getSubmitTime();
        if (this$submitTime == null ? other$submitTime != null : !this$submitTime.equals(other$submitTime)) return false;
        final Object this$minaAccountEmail = this.getMinaAccountEmail();
        final Object other$minaAccountEmail = other.getMinaAccountEmail();
        if (this$minaAccountEmail == null ? other$minaAccountEmail != null : !this$minaAccountEmail.equals(other$minaAccountEmail)) return false;
        final Object this$minaAccountPassword = this.getMinaAccountPassword();
        final Object other$minaAccountPassword = other.getMinaAccountPassword();
        if (this$minaAccountPassword == null ? other$minaAccountPassword != null : !this$minaAccountPassword.equals(other$minaAccountPassword)) return false;
        final Object this$gzhAccountEmail = this.getGzhAccountEmail();
        final Object other$gzhAccountEmail = other.getGzhAccountEmail();
        if (this$gzhAccountEmail == null ? other$gzhAccountEmail != null : !this$gzhAccountEmail.equals(other$gzhAccountEmail)) return false;
        final Object this$gzhAccountPassword = this.getGzhAccountPassword();
        final Object other$gzhAccountPassword = other.getGzhAccountPassword();
        if (this$gzhAccountPassword == null ? other$gzhAccountPassword != null : !this$gzhAccountPassword.equals(other$gzhAccountPassword)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$chamberShortName = this.getChamberShortName();
        final Object other$chamberShortName = other.getChamberShortName();
        if (this$chamberShortName == null ? other$chamberShortName != null : !this$chamberShortName.equals(other$chamberShortName)) return false;
        final Object this$chamberPurpose = this.getChamberPurpose();
        final Object other$chamberPurpose = other.getChamberPurpose();
        if (this$chamberPurpose == null ? other$chamberPurpose != null : !this$chamberPurpose.equals(other$chamberPurpose)) return false;
        final Object this$corpAccountBankName = this.getCorpAccountBankName();
        final Object other$corpAccountBankName = other.getCorpAccountBankName();
        if (this$corpAccountBankName == null ? other$corpAccountBankName != null : !this$corpAccountBankName.equals(other$corpAccountBankName)) return false;
        final Object this$corpAccountAccountName = this.getCorpAccountAccountName();
        final Object other$corpAccountAccountName = other.getCorpAccountAccountName();
        if (this$corpAccountAccountName == null ? other$corpAccountAccountName != null : !this$corpAccountAccountName.equals(other$corpAccountAccountName)) return false;
        final Object this$corpAccountAccount = this.getCorpAccountAccount();
        final Object other$corpAccountAccount = other.getCorpAccountAccount();
        if (this$corpAccountAccount == null ? other$corpAccountAccount != null : !this$corpAccountAccount.equals(other$corpAccountAccount)) return false;
        final Object this$minaAdminName = this.getMinaAdminName();
        final Object other$minaAdminName = other.getMinaAdminName();
        if (this$minaAdminName == null ? other$minaAdminName != null : !this$minaAdminName.equals(other$minaAdminName)) return false;
        final Object this$minaAdminMobile = this.getMinaAdminMobile();
        final Object other$minaAdminMobile = other.getMinaAdminMobile();
        if (this$minaAdminMobile == null ? other$minaAdminMobile != null : !this$minaAdminMobile.equals(other$minaAdminMobile)) return false;
        final Object this$minaAdminIdCard = this.getMinaAdminIdCard();
        final Object other$minaAdminIdCard = other.getMinaAdminIdCard();
        if (this$minaAdminIdCard == null ? other$minaAdminIdCard != null : !this$minaAdminIdCard.equals(other$minaAdminIdCard)) return false;
        final Object this$minaAdminTelephone = this.getMinaAdminTelephone();
        final Object other$minaAdminTelephone = other.getMinaAdminTelephone();
        if (this$minaAdminTelephone == null ? other$minaAdminTelephone != null : !this$minaAdminTelephone.equals(other$minaAdminTelephone)) return false;
        final Object this$certLogo = this.getCertLogo();
        final Object other$certLogo = other.getCertLogo();
        if (this$certLogo == null ? other$certLogo != null : !this$certLogo.equals(other$certLogo)) return false;
        final Object this$certRegisterCertImg = this.getCertRegisterCertImg();
        final Object other$certRegisterCertImg = other.getCertRegisterCertImg();
        if (this$certRegisterCertImg == null ? other$certRegisterCertImg != null : !this$certRegisterCertImg.equals(other$certRegisterCertImg)) return false;
        final Object this$certApplyFormFile = this.getCertApplyFormFile();
        final Object other$certApplyFormFile = other.getCertApplyFormFile();
        if (this$certApplyFormFile == null ? other$certApplyFormFile != null : !this$certApplyFormFile.equals(other$certApplyFormFile)) return false;
        final Object this$contactContactUser = this.getContactContactUser();
        final Object other$contactContactUser = other.getContactContactUser();
        if (this$contactContactUser == null ? other$contactContactUser != null : !this$contactContactUser.equals(other$contactContactUser)) return false;
        final Object this$contactContactMobile = this.getContactContactMobile();
        final Object other$contactContactMobile = other.getContactContactMobile();
        if (this$contactContactMobile == null ? other$contactContactMobile != null : !this$contactContactMobile.equals(other$contactContactMobile)) return false;
        final Object this$contactAddress = this.getContactAddress();
        final Object other$contactAddress = other.getContactAddress();
        if (this$contactAddress == null ? other$contactAddress != null : !this$contactAddress.equals(other$contactAddress)) return false;
        final Object this$siteBdStatCode = this.getSiteBdStatCode();
        final Object other$siteBdStatCode = other.getSiteBdStatCode();
        if (this$siteBdStatCode == null ? other$siteBdStatCode != null : !this$siteBdStatCode.equals(other$siteBdStatCode)) return false;
        final Object this$filingLegalIdFront = this.getFilingLegalIdFront();
        final Object other$filingLegalIdFront = other.getFilingLegalIdFront();
        if (this$filingLegalIdFront == null ? other$filingLegalIdFront != null : !this$filingLegalIdFront.equals(other$filingLegalIdFront)) return false;
        final Object this$filingLegalIdBack = this.getFilingLegalIdBack();
        final Object other$filingLegalIdBack = other.getFilingLegalIdBack();
        if (this$filingLegalIdBack == null ? other$filingLegalIdBack != null : !this$filingLegalIdBack.equals(other$filingLegalIdBack)) return false;
        final Object this$filingLegalMobile = this.getFilingLegalMobile();
        final Object other$filingLegalMobile = other.getFilingLegalMobile();
        if (this$filingLegalMobile == null ? other$filingLegalMobile != null : !this$filingLegalMobile.equals(other$filingLegalMobile)) return false;
        final Object this$filingLegalEmail = this.getFilingLegalEmail();
        final Object other$filingLegalEmail = other.getFilingLegalEmail();
        if (this$filingLegalEmail == null ? other$filingLegalEmail != null : !this$filingLegalEmail.equals(other$filingLegalEmail)) return false;
        final Object this$filingLegalEmergencyMobile = this.getFilingLegalEmergencyMobile();
        final Object other$filingLegalEmergencyMobile = other.getFilingLegalEmergencyMobile();
        if (this$filingLegalEmergencyMobile == null ? other$filingLegalEmergencyMobile != null : !this$filingLegalEmergencyMobile.equals(other$filingLegalEmergencyMobile)) return false;
        final Object this$filingAdminIdFront = this.getFilingAdminIdFront();
        final Object other$filingAdminIdFront = other.getFilingAdminIdFront();
        if (this$filingAdminIdFront == null ? other$filingAdminIdFront != null : !this$filingAdminIdFront.equals(other$filingAdminIdFront)) return false;
        final Object this$filingAdminIdBack = this.getFilingAdminIdBack();
        final Object other$filingAdminIdBack = other.getFilingAdminIdBack();
        if (this$filingAdminIdBack == null ? other$filingAdminIdBack != null : !this$filingAdminIdBack.equals(other$filingAdminIdBack)) return false;
        final Object this$filingAdminMobile = this.getFilingAdminMobile();
        final Object other$filingAdminMobile = other.getFilingAdminMobile();
        if (this$filingAdminMobile == null ? other$filingAdminMobile != null : !this$filingAdminMobile.equals(other$filingAdminMobile)) return false;
        final Object this$filingAdminEmail = this.getFilingAdminEmail();
        final Object other$filingAdminEmail = other.getFilingAdminEmail();
        if (this$filingAdminEmail == null ? other$filingAdminEmail != null : !this$filingAdminEmail.equals(other$filingAdminEmail)) return false;
        final Object this$filingAdminEmergencyMobile = this.getFilingAdminEmergencyMobile();
        final Object other$filingAdminEmergencyMobile = other.getFilingAdminEmergencyMobile();
        if (this$filingAdminEmergencyMobile == null ? other$filingAdminEmergencyMobile != null : !this$filingAdminEmergencyMobile.equals(other$filingAdminEmergencyMobile)) return false;
        final Object this$filingMinaAuthLetter = this.getFilingMinaAuthLetter();
        final Object other$filingMinaAuthLetter = other.getFilingMinaAuthLetter();
        if (this$filingMinaAuthLetter == null ? other$filingMinaAuthLetter != null : !this$filingMinaAuthLetter.equals(other$filingMinaAuthLetter)) return false;
        final Object this$filingGuangdongServiceCommitment = this.getFilingGuangdongServiceCommitment();
        final Object other$filingGuangdongServiceCommitment = other.getFilingGuangdongServiceCommitment();
        if (this$filingGuangdongServiceCommitment == null ? other$filingGuangdongServiceCommitment != null : !this$filingGuangdongServiceCommitment.equals(other$filingGuangdongServiceCommitment)) return false;
        final Object this$filingWebsiteAuthLetterShanghai = this.getFilingWebsiteAuthLetterShanghai();
        final Object other$filingWebsiteAuthLetterShanghai = other.getFilingWebsiteAuthLetterShanghai();
        if (this$filingWebsiteAuthLetterShanghai == null ? other$filingWebsiteAuthLetterShanghai != null : !this$filingWebsiteAuthLetterShanghai.equals(other$filingWebsiteAuthLetterShanghai)) return false;
        final Object this$filingWebsiteAuthLetterNonShanghai = this.getFilingWebsiteAuthLetterNonShanghai();
        final Object other$filingWebsiteAuthLetterNonShanghai = other.getFilingWebsiteAuthLetterNonShanghai();
        if (this$filingWebsiteAuthLetterNonShanghai == null ? other$filingWebsiteAuthLetterNonShanghai != null : !this$filingWebsiteAuthLetterNonShanghai.equals(other$filingWebsiteAuthLetterNonShanghai)) return false;
        final Object this$adminList = this.getAdminList();
        final Object other$adminList = other.getAdminList();
        if (this$adminList == null ? other$adminList != null : !this$adminList.equals(other$adminList)) return false;
        final Object this$branchList = this.getBranchList();
        final Object other$branchList = other.getBranchList();
        if (this$branchList == null ? other$branchList != null : !this$branchList.equals(other$branchList)) return false;
        final Object this$paymentRegisterCert = this.getPaymentRegisterCert();
        final Object other$paymentRegisterCert = other.getPaymentRegisterCert();
        if (this$paymentRegisterCert == null ? other$paymentRegisterCert != null : !this$paymentRegisterCert.equals(other$paymentRegisterCert)) return false;
        final Object this$paymentBankName = this.getPaymentBankName();
        final Object other$paymentBankName = other.getPaymentBankName();
        if (this$paymentBankName == null ? other$paymentBankName != null : !this$paymentBankName.equals(other$paymentBankName)) return false;
        final Object this$paymentAccountName = this.getPaymentAccountName();
        final Object other$paymentAccountName = other.getPaymentAccountName();
        if (this$paymentAccountName == null ? other$paymentAccountName != null : !this$paymentAccountName.equals(other$paymentAccountName)) return false;
        final Object this$paymentAccountNo = this.getPaymentAccountNo();
        final Object other$paymentAccountNo = other.getPaymentAccountNo();
        if (this$paymentAccountNo == null ? other$paymentAccountNo != null : !this$paymentAccountNo.equals(other$paymentAccountNo)) return false;
        final Object this$paymentMerchantPhone = this.getPaymentMerchantPhone();
        final Object other$paymentMerchantPhone = other.getPaymentMerchantPhone();
        if (this$paymentMerchantPhone == null ? other$paymentMerchantPhone != null : !this$paymentMerchantPhone.equals(other$paymentMerchantPhone)) return false;
        final Object this$paymentOfflinePhoto = this.getPaymentOfflinePhoto();
        final Object other$paymentOfflinePhoto = other.getPaymentOfflinePhoto();
        if (this$paymentOfflinePhoto == null ? other$paymentOfflinePhoto != null : !this$paymentOfflinePhoto.equals(other$paymentOfflinePhoto)) return false;
        final Object this$paymentLegalName = this.getPaymentLegalName();
        final Object other$paymentLegalName = other.getPaymentLegalName();
        if (this$paymentLegalName == null ? other$paymentLegalName != null : !this$paymentLegalName.equals(other$paymentLegalName)) return false;
        final Object this$paymentLegalMobile = this.getPaymentLegalMobile();
        final Object other$paymentLegalMobile = other.getPaymentLegalMobile();
        if (this$paymentLegalMobile == null ? other$paymentLegalMobile != null : !this$paymentLegalMobile.equals(other$paymentLegalMobile)) return false;
        final Object this$paymentLegalEmail = this.getPaymentLegalEmail();
        final Object other$paymentLegalEmail = other.getPaymentLegalEmail();
        if (this$paymentLegalEmail == null ? other$paymentLegalEmail != null : !this$paymentLegalEmail.equals(other$paymentLegalEmail)) return false;
        final Object this$paymentLegalIdFront = this.getPaymentLegalIdFront();
        final Object other$paymentLegalIdFront = other.getPaymentLegalIdFront();
        if (this$paymentLegalIdFront == null ? other$paymentLegalIdFront != null : !this$paymentLegalIdFront.equals(other$paymentLegalIdFront)) return false;
        final Object this$paymentLegalIdBack = this.getPaymentLegalIdBack();
        final Object other$paymentLegalIdBack = other.getPaymentLegalIdBack();
        if (this$paymentLegalIdBack == null ? other$paymentLegalIdBack != null : !this$paymentLegalIdBack.equals(other$paymentLegalIdBack)) return false;
        final Object this$paymentAgentName = this.getPaymentAgentName();
        final Object other$paymentAgentName = other.getPaymentAgentName();
        if (this$paymentAgentName == null ? other$paymentAgentName != null : !this$paymentAgentName.equals(other$paymentAgentName)) return false;
        final Object this$paymentAgentMobile = this.getPaymentAgentMobile();
        final Object other$paymentAgentMobile = other.getPaymentAgentMobile();
        if (this$paymentAgentMobile == null ? other$paymentAgentMobile != null : !this$paymentAgentMobile.equals(other$paymentAgentMobile)) return false;
        final Object this$paymentAgentEmail = this.getPaymentAgentEmail();
        final Object other$paymentAgentEmail = other.getPaymentAgentEmail();
        if (this$paymentAgentEmail == null ? other$paymentAgentEmail != null : !this$paymentAgentEmail.equals(other$paymentAgentEmail)) return false;
        final Object this$paymentAgentIdFront = this.getPaymentAgentIdFront();
        final Object other$paymentAgentIdFront = other.getPaymentAgentIdFront();
        if (this$paymentAgentIdFront == null ? other$paymentAgentIdFront != null : !this$paymentAgentIdFront.equals(other$paymentAgentIdFront)) return false;
        final Object this$paymentAgentIdBack = this.getPaymentAgentIdBack();
        final Object other$paymentAgentIdBack = other.getPaymentAgentIdBack();
        if (this$paymentAgentIdBack == null ? other$paymentAgentIdBack != null : !this$paymentAgentIdBack.equals(other$paymentAgentIdBack)) return false;
        final Object this$paymentAuthLetter = this.getPaymentAuthLetter();
        final Object other$paymentAuthLetter = other.getPaymentAuthLetter();
        if (this$paymentAuthLetter == null ? other$paymentAuthLetter != null : !this$paymentAuthLetter.equals(other$paymentAuthLetter)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySetupChecklist;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $hasOfficialAccount = this.getHasOfficialAccount();
        result = result * PRIME + ($hasOfficialAccount == null ? 43 : $hasOfficialAccount.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $paymentNeedAgent = this.getPaymentNeedAgent();
        result = result * PRIME + ($paymentNeedAgent == null ? 43 : $paymentNeedAgent.hashCode());
        final Object $submitTime = this.getSubmitTime();
        result = result * PRIME + ($submitTime == null ? 43 : $submitTime.hashCode());
        final Object $minaAccountEmail = this.getMinaAccountEmail();
        result = result * PRIME + ($minaAccountEmail == null ? 43 : $minaAccountEmail.hashCode());
        final Object $minaAccountPassword = this.getMinaAccountPassword();
        result = result * PRIME + ($minaAccountPassword == null ? 43 : $minaAccountPassword.hashCode());
        final Object $gzhAccountEmail = this.getGzhAccountEmail();
        result = result * PRIME + ($gzhAccountEmail == null ? 43 : $gzhAccountEmail.hashCode());
        final Object $gzhAccountPassword = this.getGzhAccountPassword();
        result = result * PRIME + ($gzhAccountPassword == null ? 43 : $gzhAccountPassword.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $chamberShortName = this.getChamberShortName();
        result = result * PRIME + ($chamberShortName == null ? 43 : $chamberShortName.hashCode());
        final Object $chamberPurpose = this.getChamberPurpose();
        result = result * PRIME + ($chamberPurpose == null ? 43 : $chamberPurpose.hashCode());
        final Object $corpAccountBankName = this.getCorpAccountBankName();
        result = result * PRIME + ($corpAccountBankName == null ? 43 : $corpAccountBankName.hashCode());
        final Object $corpAccountAccountName = this.getCorpAccountAccountName();
        result = result * PRIME + ($corpAccountAccountName == null ? 43 : $corpAccountAccountName.hashCode());
        final Object $corpAccountAccount = this.getCorpAccountAccount();
        result = result * PRIME + ($corpAccountAccount == null ? 43 : $corpAccountAccount.hashCode());
        final Object $minaAdminName = this.getMinaAdminName();
        result = result * PRIME + ($minaAdminName == null ? 43 : $minaAdminName.hashCode());
        final Object $minaAdminMobile = this.getMinaAdminMobile();
        result = result * PRIME + ($minaAdminMobile == null ? 43 : $minaAdminMobile.hashCode());
        final Object $minaAdminIdCard = this.getMinaAdminIdCard();
        result = result * PRIME + ($minaAdminIdCard == null ? 43 : $minaAdminIdCard.hashCode());
        final Object $minaAdminTelephone = this.getMinaAdminTelephone();
        result = result * PRIME + ($minaAdminTelephone == null ? 43 : $minaAdminTelephone.hashCode());
        final Object $certLogo = this.getCertLogo();
        result = result * PRIME + ($certLogo == null ? 43 : $certLogo.hashCode());
        final Object $certRegisterCertImg = this.getCertRegisterCertImg();
        result = result * PRIME + ($certRegisterCertImg == null ? 43 : $certRegisterCertImg.hashCode());
        final Object $certApplyFormFile = this.getCertApplyFormFile();
        result = result * PRIME + ($certApplyFormFile == null ? 43 : $certApplyFormFile.hashCode());
        final Object $contactContactUser = this.getContactContactUser();
        result = result * PRIME + ($contactContactUser == null ? 43 : $contactContactUser.hashCode());
        final Object $contactContactMobile = this.getContactContactMobile();
        result = result * PRIME + ($contactContactMobile == null ? 43 : $contactContactMobile.hashCode());
        final Object $contactAddress = this.getContactAddress();
        result = result * PRIME + ($contactAddress == null ? 43 : $contactAddress.hashCode());
        final Object $siteBdStatCode = this.getSiteBdStatCode();
        result = result * PRIME + ($siteBdStatCode == null ? 43 : $siteBdStatCode.hashCode());
        final Object $filingLegalIdFront = this.getFilingLegalIdFront();
        result = result * PRIME + ($filingLegalIdFront == null ? 43 : $filingLegalIdFront.hashCode());
        final Object $filingLegalIdBack = this.getFilingLegalIdBack();
        result = result * PRIME + ($filingLegalIdBack == null ? 43 : $filingLegalIdBack.hashCode());
        final Object $filingLegalMobile = this.getFilingLegalMobile();
        result = result * PRIME + ($filingLegalMobile == null ? 43 : $filingLegalMobile.hashCode());
        final Object $filingLegalEmail = this.getFilingLegalEmail();
        result = result * PRIME + ($filingLegalEmail == null ? 43 : $filingLegalEmail.hashCode());
        final Object $filingLegalEmergencyMobile = this.getFilingLegalEmergencyMobile();
        result = result * PRIME + ($filingLegalEmergencyMobile == null ? 43 : $filingLegalEmergencyMobile.hashCode());
        final Object $filingAdminIdFront = this.getFilingAdminIdFront();
        result = result * PRIME + ($filingAdminIdFront == null ? 43 : $filingAdminIdFront.hashCode());
        final Object $filingAdminIdBack = this.getFilingAdminIdBack();
        result = result * PRIME + ($filingAdminIdBack == null ? 43 : $filingAdminIdBack.hashCode());
        final Object $filingAdminMobile = this.getFilingAdminMobile();
        result = result * PRIME + ($filingAdminMobile == null ? 43 : $filingAdminMobile.hashCode());
        final Object $filingAdminEmail = this.getFilingAdminEmail();
        result = result * PRIME + ($filingAdminEmail == null ? 43 : $filingAdminEmail.hashCode());
        final Object $filingAdminEmergencyMobile = this.getFilingAdminEmergencyMobile();
        result = result * PRIME + ($filingAdminEmergencyMobile == null ? 43 : $filingAdminEmergencyMobile.hashCode());
        final Object $filingMinaAuthLetter = this.getFilingMinaAuthLetter();
        result = result * PRIME + ($filingMinaAuthLetter == null ? 43 : $filingMinaAuthLetter.hashCode());
        final Object $filingGuangdongServiceCommitment = this.getFilingGuangdongServiceCommitment();
        result = result * PRIME + ($filingGuangdongServiceCommitment == null ? 43 : $filingGuangdongServiceCommitment.hashCode());
        final Object $filingWebsiteAuthLetterShanghai = this.getFilingWebsiteAuthLetterShanghai();
        result = result * PRIME + ($filingWebsiteAuthLetterShanghai == null ? 43 : $filingWebsiteAuthLetterShanghai.hashCode());
        final Object $filingWebsiteAuthLetterNonShanghai = this.getFilingWebsiteAuthLetterNonShanghai();
        result = result * PRIME + ($filingWebsiteAuthLetterNonShanghai == null ? 43 : $filingWebsiteAuthLetterNonShanghai.hashCode());
        final Object $adminList = this.getAdminList();
        result = result * PRIME + ($adminList == null ? 43 : $adminList.hashCode());
        final Object $branchList = this.getBranchList();
        result = result * PRIME + ($branchList == null ? 43 : $branchList.hashCode());
        final Object $paymentRegisterCert = this.getPaymentRegisterCert();
        result = result * PRIME + ($paymentRegisterCert == null ? 43 : $paymentRegisterCert.hashCode());
        final Object $paymentBankName = this.getPaymentBankName();
        result = result * PRIME + ($paymentBankName == null ? 43 : $paymentBankName.hashCode());
        final Object $paymentAccountName = this.getPaymentAccountName();
        result = result * PRIME + ($paymentAccountName == null ? 43 : $paymentAccountName.hashCode());
        final Object $paymentAccountNo = this.getPaymentAccountNo();
        result = result * PRIME + ($paymentAccountNo == null ? 43 : $paymentAccountNo.hashCode());
        final Object $paymentMerchantPhone = this.getPaymentMerchantPhone();
        result = result * PRIME + ($paymentMerchantPhone == null ? 43 : $paymentMerchantPhone.hashCode());
        final Object $paymentOfflinePhoto = this.getPaymentOfflinePhoto();
        result = result * PRIME + ($paymentOfflinePhoto == null ? 43 : $paymentOfflinePhoto.hashCode());
        final Object $paymentLegalName = this.getPaymentLegalName();
        result = result * PRIME + ($paymentLegalName == null ? 43 : $paymentLegalName.hashCode());
        final Object $paymentLegalMobile = this.getPaymentLegalMobile();
        result = result * PRIME + ($paymentLegalMobile == null ? 43 : $paymentLegalMobile.hashCode());
        final Object $paymentLegalEmail = this.getPaymentLegalEmail();
        result = result * PRIME + ($paymentLegalEmail == null ? 43 : $paymentLegalEmail.hashCode());
        final Object $paymentLegalIdFront = this.getPaymentLegalIdFront();
        result = result * PRIME + ($paymentLegalIdFront == null ? 43 : $paymentLegalIdFront.hashCode());
        final Object $paymentLegalIdBack = this.getPaymentLegalIdBack();
        result = result * PRIME + ($paymentLegalIdBack == null ? 43 : $paymentLegalIdBack.hashCode());
        final Object $paymentAgentName = this.getPaymentAgentName();
        result = result * PRIME + ($paymentAgentName == null ? 43 : $paymentAgentName.hashCode());
        final Object $paymentAgentMobile = this.getPaymentAgentMobile();
        result = result * PRIME + ($paymentAgentMobile == null ? 43 : $paymentAgentMobile.hashCode());
        final Object $paymentAgentEmail = this.getPaymentAgentEmail();
        result = result * PRIME + ($paymentAgentEmail == null ? 43 : $paymentAgentEmail.hashCode());
        final Object $paymentAgentIdFront = this.getPaymentAgentIdFront();
        result = result * PRIME + ($paymentAgentIdFront == null ? 43 : $paymentAgentIdFront.hashCode());
        final Object $paymentAgentIdBack = this.getPaymentAgentIdBack();
        result = result * PRIME + ($paymentAgentIdBack == null ? 43 : $paymentAgentIdBack.hashCode());
        final Object $paymentAuthLetter = this.getPaymentAuthLetter();
        result = result * PRIME + ($paymentAuthLetter == null ? 43 : $paymentAuthLetter.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySetupChecklist(id=" + this.getId() + ", shId=" + this.getShId() + ", hasOfficialAccount=" + this.getHasOfficialAccount() + ", status=" + this.getStatus() + ", submitTime=" + this.getSubmitTime() + ", minaAccountEmail=" + this.getMinaAccountEmail() + ", minaAccountPassword=" + this.getMinaAccountPassword() + ", gzhAccountEmail=" + this.getGzhAccountEmail() + ", gzhAccountPassword=" + this.getGzhAccountPassword() + ", chamberName=" + this.getChamberName() + ", chamberShortName=" + this.getChamberShortName() + ", chamberPurpose=" + this.getChamberPurpose() + ", corpAccountBankName=" + this.getCorpAccountBankName() + ", corpAccountAccountName=" + this.getCorpAccountAccountName() + ", corpAccountAccount=" + this.getCorpAccountAccount() + ", minaAdminName=" + this.getMinaAdminName() + ", minaAdminMobile=" + this.getMinaAdminMobile() + ", minaAdminIdCard=" + this.getMinaAdminIdCard() + ", minaAdminTelephone=" + this.getMinaAdminTelephone() + ", certLogo=" + this.getCertLogo() + ", certRegisterCertImg=" + this.getCertRegisterCertImg() + ", certApplyFormFile=" + this.getCertApplyFormFile() + ", contactContactUser=" + this.getContactContactUser() + ", contactContactMobile=" + this.getContactContactMobile() + ", contactAddress=" + this.getContactAddress() + ", siteBdStatCode=" + this.getSiteBdStatCode() + ", filingLegalIdFront=" + this.getFilingLegalIdFront() + ", filingLegalIdBack=" + this.getFilingLegalIdBack() + ", filingLegalMobile=" + this.getFilingLegalMobile() + ", filingLegalEmail=" + this.getFilingLegalEmail() + ", filingLegalEmergencyMobile=" + this.getFilingLegalEmergencyMobile() + ", filingAdminIdFront=" + this.getFilingAdminIdFront() + ", filingAdminIdBack=" + this.getFilingAdminIdBack() + ", filingAdminMobile=" + this.getFilingAdminMobile() + ", filingAdminEmail=" + this.getFilingAdminEmail() + ", filingAdminEmergencyMobile=" + this.getFilingAdminEmergencyMobile() + ", filingMinaAuthLetter=" + this.getFilingMinaAuthLetter() + ", filingGuangdongServiceCommitment=" + this.getFilingGuangdongServiceCommitment() + ", filingWebsiteAuthLetterShanghai=" + this.getFilingWebsiteAuthLetterShanghai() + ", filingWebsiteAuthLetterNonShanghai=" + this.getFilingWebsiteAuthLetterNonShanghai() + ", adminList=" + this.getAdminList() + ", branchList=" + this.getBranchList() + ", paymentRegisterCert=" + this.getPaymentRegisterCert() + ", paymentBankName=" + this.getPaymentBankName() + ", paymentAccountName=" + this.getPaymentAccountName() + ", paymentAccountNo=" + this.getPaymentAccountNo() + ", paymentMerchantPhone=" + this.getPaymentMerchantPhone() + ", paymentOfflinePhoto=" + this.getPaymentOfflinePhoto() + ", paymentLegalName=" + this.getPaymentLegalName() + ", paymentLegalMobile=" + this.getPaymentLegalMobile() + ", paymentLegalEmail=" + this.getPaymentLegalEmail() + ", paymentLegalIdFront=" + this.getPaymentLegalIdFront() + ", paymentLegalIdBack=" + this.getPaymentLegalIdBack() + ", paymentNeedAgent=" + this.getPaymentNeedAgent() + ", paymentAgentName=" + this.getPaymentAgentName() + ", paymentAgentMobile=" + this.getPaymentAgentMobile() + ", paymentAgentEmail=" + this.getPaymentAgentEmail() + ", paymentAgentIdFront=" + this.getPaymentAgentIdFront() + ", paymentAgentIdBack=" + this.getPaymentAgentIdBack() + ", paymentAuthLetter=" + this.getPaymentAuthLetter() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
