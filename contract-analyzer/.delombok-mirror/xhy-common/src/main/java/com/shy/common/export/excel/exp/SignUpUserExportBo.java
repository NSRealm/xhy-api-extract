package com.shy.common.export.excel.exp;

import com.shy.common.annotation.ReflectIgnore;
import com.shy.common.export.excel.itfc.ExportBizProp;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author lxl
 * @Description 导出报名人员
 * @createTime 2025年06月09日 14:31:00
 */
public class SignUpUserExportBo implements ExportBizProp {
    private Long id;
    private String tagName;
    private String jobName;
    private String registrationTime;
    private String checkTime;
    private String cost;
    private String registrationStatus;
    private String adminNote;
    private String checkOutTime;
    private String activityDuration;
    private String committer;
    private String checkButton;
    private String channelSource;
    private String reminder;
    private String adminName;
    private String checkAdminName;
    private String feeNames;
    private String createTime;
    private String expireTime;
    private String validDays;
    private BigDecimal classHours;
    private BigDecimal packageClassHours;
    private BigDecimal packageStudyCredit;
    private String packageCourses;
    private Double score;
    private Integer drawNo;
    private String agendaInfo;
    private String certLevel;
    private String groupInfo;
    private String signPic;
    private String delegateCompanyName;
    private String requestId;
    //活动信息
    private String activityTitle;
    private String branchName;
    private String activityStartTime;
    //订单/支付/开票信息（与订单导出文案对齐）
    private String payTime;
    private String outTradeNo;
    private String orderAmount;
    private String payType;
    private String payResult;
    private String invoice;
    private String invoiceType;
    private String invoiceHeader;
    private String taxNumber;
    /**
     * 开票邮箱（避免与表单静态字段 email 撞名）
     */
    private String invoiceEmail;
    private String registerPlace;
    /**
     * 开票单位电话（避免与表单静态字段 companyPhone 撞名）
     */
    private String invoiceCompanyPhone;
    /**
     * 开票开户银行（避免与表单静态字段 bank 撞名）
     */
    private String invoiceBank;
    private String bankAccount;
    private String invoiceNote;
    private String invoiceContactInfo;
    private String shipUser;
    private String shipMobile;
    /**
     * 收件地址（避免与表单静态字段 address 撞名）
     */
    private String shipAddress;
    private String expressNo;
    private String invoiceNum;
    /**
     * 以下不参与 propValueMap：避免覆盖导出列中的报名表单答案（值仍保留，供附件文件名等使用）
     */
    @ReflectIgnore
    private String companyName;
    @ReflectIgnore
    private String companyJob;
    @ReflectIgnore
    private String mobile;
    @ReflectIgnore
    private String username;
    @ReflectIgnore
    private String idCard;
    @ReflectIgnore
    private String gender;
    @ReflectIgnore
    private Set<String> userProfileFallbackProps;

    @Override
    public Map<String, String> getPropValueMap() {
        Map<String, String> propValueMap = new HashMap<>(ExportBizProp.super.getPropValueMap());
        if (userProfileFallbackProps == null || userProfileFallbackProps.isEmpty()) {
            return propValueMap;
        }
        putProfileFallback(propValueMap, "username", username);
        putProfileFallback(propValueMap, "mobile", mobile);
        putProfileFallback(propValueMap, "companyName", companyName);
        putProfileFallback(propValueMap, "companyJob", companyJob);
        return propValueMap;
    }

    private void putProfileFallback(Map<String, String> propValueMap, String prop, String value) {
        if (userProfileFallbackProps.contains(prop)) {
            propValueMap.put(prop, value == null ? "" : value);
        }
    }

    public SignUpUserExportBo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getTagName() {
        return this.tagName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getRegistrationTime() {
        return this.registrationTime;
    }

    public String getCheckTime() {
        return this.checkTime;
    }

    public String getCost() {
        return this.cost;
    }

    public String getRegistrationStatus() {
        return this.registrationStatus;
    }

    public String getAdminNote() {
        return this.adminNote;
    }

    public String getCheckOutTime() {
        return this.checkOutTime;
    }

    public String getActivityDuration() {
        return this.activityDuration;
    }

    public String getCommitter() {
        return this.committer;
    }

    public String getCheckButton() {
        return this.checkButton;
    }

    public String getChannelSource() {
        return this.channelSource;
    }

    public String getReminder() {
        return this.reminder;
    }

    public String getAdminName() {
        return this.adminName;
    }

    public String getCheckAdminName() {
        return this.checkAdminName;
    }

    public String getFeeNames() {
        return this.feeNames;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public String getExpireTime() {
        return this.expireTime;
    }

    public String getValidDays() {
        return this.validDays;
    }

    public BigDecimal getClassHours() {
        return this.classHours;
    }

    public BigDecimal getPackageClassHours() {
        return this.packageClassHours;
    }

    public BigDecimal getPackageStudyCredit() {
        return this.packageStudyCredit;
    }

    public String getPackageCourses() {
        return this.packageCourses;
    }

    public Double getScore() {
        return this.score;
    }

    public Integer getDrawNo() {
        return this.drawNo;
    }

    public String getAgendaInfo() {
        return this.agendaInfo;
    }

    public String getCertLevel() {
        return this.certLevel;
    }

    public String getGroupInfo() {
        return this.groupInfo;
    }

    public String getSignPic() {
        return this.signPic;
    }

    public String getDelegateCompanyName() {
        return this.delegateCompanyName;
    }

    public String getRequestId() {
        return this.requestId;
    }

    public String getActivityTitle() {
        return this.activityTitle;
    }

    public String getBranchName() {
        return this.branchName;
    }

    public String getActivityStartTime() {
        return this.activityStartTime;
    }

    public String getPayTime() {
        return this.payTime;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public String getOrderAmount() {
        return this.orderAmount;
    }

    public String getPayType() {
        return this.payType;
    }

    public String getPayResult() {
        return this.payResult;
    }

    public String getInvoice() {
        return this.invoice;
    }

    public String getInvoiceType() {
        return this.invoiceType;
    }

    public String getInvoiceHeader() {
        return this.invoiceHeader;
    }

    public String getTaxNumber() {
        return this.taxNumber;
    }

    /**
     * 开票邮箱（避免与表单静态字段 email 撞名）
     */
    public String getInvoiceEmail() {
        return this.invoiceEmail;
    }

    public String getRegisterPlace() {
        return this.registerPlace;
    }

    /**
     * 开票单位电话（避免与表单静态字段 companyPhone 撞名）
     */
    public String getInvoiceCompanyPhone() {
        return this.invoiceCompanyPhone;
    }

    /**
     * 开票开户银行（避免与表单静态字段 bank 撞名）
     */
    public String getInvoiceBank() {
        return this.invoiceBank;
    }

    public String getBankAccount() {
        return this.bankAccount;
    }

    public String getInvoiceNote() {
        return this.invoiceNote;
    }

    public String getInvoiceContactInfo() {
        return this.invoiceContactInfo;
    }

    public String getShipUser() {
        return this.shipUser;
    }

    public String getShipMobile() {
        return this.shipMobile;
    }

    /**
     * 收件地址（避免与表单静态字段 address 撞名）
     */
    public String getShipAddress() {
        return this.shipAddress;
    }

    public String getExpressNo() {
        return this.expressNo;
    }

    public String getInvoiceNum() {
        return this.invoiceNum;
    }

    /**
     * 以下不参与 propValueMap：避免覆盖导出列中的报名表单答案（值仍保留，供附件文件名等使用）
     */
    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getUsername() {
        return this.username;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getGender() {
        return this.gender;
    }

    public Set<String> getUserProfileFallbackProps() {
        return this.userProfileFallbackProps;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setRegistrationTime(final String registrationTime) {
        this.registrationTime = registrationTime;
    }

    public void setCheckTime(final String checkTime) {
        this.checkTime = checkTime;
    }

    public void setCost(final String cost) {
        this.cost = cost;
    }

    public void setRegistrationStatus(final String registrationStatus) {
        this.registrationStatus = registrationStatus;
    }

    public void setAdminNote(final String adminNote) {
        this.adminNote = adminNote;
    }

    public void setCheckOutTime(final String checkOutTime) {
        this.checkOutTime = checkOutTime;
    }

    public void setActivityDuration(final String activityDuration) {
        this.activityDuration = activityDuration;
    }

    public void setCommitter(final String committer) {
        this.committer = committer;
    }

    public void setCheckButton(final String checkButton) {
        this.checkButton = checkButton;
    }

    public void setChannelSource(final String channelSource) {
        this.channelSource = channelSource;
    }

    public void setReminder(final String reminder) {
        this.reminder = reminder;
    }

    public void setAdminName(final String adminName) {
        this.adminName = adminName;
    }

    public void setCheckAdminName(final String checkAdminName) {
        this.checkAdminName = checkAdminName;
    }

    public void setFeeNames(final String feeNames) {
        this.feeNames = feeNames;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    public void setExpireTime(final String expireTime) {
        this.expireTime = expireTime;
    }

    public void setValidDays(final String validDays) {
        this.validDays = validDays;
    }

    public void setClassHours(final BigDecimal classHours) {
        this.classHours = classHours;
    }

    public void setPackageClassHours(final BigDecimal packageClassHours) {
        this.packageClassHours = packageClassHours;
    }

    public void setPackageStudyCredit(final BigDecimal packageStudyCredit) {
        this.packageStudyCredit = packageStudyCredit;
    }

    public void setPackageCourses(final String packageCourses) {
        this.packageCourses = packageCourses;
    }

    public void setScore(final Double score) {
        this.score = score;
    }

    public void setDrawNo(final Integer drawNo) {
        this.drawNo = drawNo;
    }

    public void setAgendaInfo(final String agendaInfo) {
        this.agendaInfo = agendaInfo;
    }

    public void setCertLevel(final String certLevel) {
        this.certLevel = certLevel;
    }

    public void setGroupInfo(final String groupInfo) {
        this.groupInfo = groupInfo;
    }

    public void setSignPic(final String signPic) {
        this.signPic = signPic;
    }

    public void setDelegateCompanyName(final String delegateCompanyName) {
        this.delegateCompanyName = delegateCompanyName;
    }

    public void setRequestId(final String requestId) {
        this.requestId = requestId;
    }

    public void setActivityTitle(final String activityTitle) {
        this.activityTitle = activityTitle;
    }

    public void setBranchName(final String branchName) {
        this.branchName = branchName;
    }

    public void setActivityStartTime(final String activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    public void setPayTime(final String payTime) {
        this.payTime = payTime;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setOrderAmount(final String orderAmount) {
        this.orderAmount = orderAmount;
    }

    public void setPayType(final String payType) {
        this.payType = payType;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    public void setInvoice(final String invoice) {
        this.invoice = invoice;
    }

    public void setInvoiceType(final String invoiceType) {
        this.invoiceType = invoiceType;
    }

    public void setInvoiceHeader(final String invoiceHeader) {
        this.invoiceHeader = invoiceHeader;
    }

    public void setTaxNumber(final String taxNumber) {
        this.taxNumber = taxNumber;
    }

    /**
     * 开票邮箱（避免与表单静态字段 email 撞名）
     */
    public void setInvoiceEmail(final String invoiceEmail) {
        this.invoiceEmail = invoiceEmail;
    }

    public void setRegisterPlace(final String registerPlace) {
        this.registerPlace = registerPlace;
    }

    /**
     * 开票单位电话（避免与表单静态字段 companyPhone 撞名）
     */
    public void setInvoiceCompanyPhone(final String invoiceCompanyPhone) {
        this.invoiceCompanyPhone = invoiceCompanyPhone;
    }

    /**
     * 开票开户银行（避免与表单静态字段 bank 撞名）
     */
    public void setInvoiceBank(final String invoiceBank) {
        this.invoiceBank = invoiceBank;
    }

    public void setBankAccount(final String bankAccount) {
        this.bankAccount = bankAccount;
    }

    public void setInvoiceNote(final String invoiceNote) {
        this.invoiceNote = invoiceNote;
    }

    public void setInvoiceContactInfo(final String invoiceContactInfo) {
        this.invoiceContactInfo = invoiceContactInfo;
    }

    public void setShipUser(final String shipUser) {
        this.shipUser = shipUser;
    }

    public void setShipMobile(final String shipMobile) {
        this.shipMobile = shipMobile;
    }

    /**
     * 收件地址（避免与表单静态字段 address 撞名）
     */
    public void setShipAddress(final String shipAddress) {
        this.shipAddress = shipAddress;
    }

    public void setExpressNo(final String expressNo) {
        this.expressNo = expressNo;
    }

    public void setInvoiceNum(final String invoiceNum) {
        this.invoiceNum = invoiceNum;
    }

    /**
     * 以下不参与 propValueMap：避免覆盖导出列中的报名表单答案（值仍保留，供附件文件名等使用）
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setUserProfileFallbackProps(final Set<String> userProfileFallbackProps) {
        this.userProfileFallbackProps = userProfileFallbackProps;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpUserExportBo)) return false;
        final SignUpUserExportBo other = (SignUpUserExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$score = this.getScore();
        final Object other$score = other.getScore();
        if (this$score == null ? other$score != null : !this$score.equals(other$score)) return false;
        final Object this$drawNo = this.getDrawNo();
        final Object other$drawNo = other.getDrawNo();
        if (this$drawNo == null ? other$drawNo != null : !this$drawNo.equals(other$drawNo)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$registrationTime = this.getRegistrationTime();
        final Object other$registrationTime = other.getRegistrationTime();
        if (this$registrationTime == null ? other$registrationTime != null : !this$registrationTime.equals(other$registrationTime)) return false;
        final Object this$checkTime = this.getCheckTime();
        final Object other$checkTime = other.getCheckTime();
        if (this$checkTime == null ? other$checkTime != null : !this$checkTime.equals(other$checkTime)) return false;
        final Object this$cost = this.getCost();
        final Object other$cost = other.getCost();
        if (this$cost == null ? other$cost != null : !this$cost.equals(other$cost)) return false;
        final Object this$registrationStatus = this.getRegistrationStatus();
        final Object other$registrationStatus = other.getRegistrationStatus();
        if (this$registrationStatus == null ? other$registrationStatus != null : !this$registrationStatus.equals(other$registrationStatus)) return false;
        final Object this$adminNote = this.getAdminNote();
        final Object other$adminNote = other.getAdminNote();
        if (this$adminNote == null ? other$adminNote != null : !this$adminNote.equals(other$adminNote)) return false;
        final Object this$checkOutTime = this.getCheckOutTime();
        final Object other$checkOutTime = other.getCheckOutTime();
        if (this$checkOutTime == null ? other$checkOutTime != null : !this$checkOutTime.equals(other$checkOutTime)) return false;
        final Object this$activityDuration = this.getActivityDuration();
        final Object other$activityDuration = other.getActivityDuration();
        if (this$activityDuration == null ? other$activityDuration != null : !this$activityDuration.equals(other$activityDuration)) return false;
        final Object this$committer = this.getCommitter();
        final Object other$committer = other.getCommitter();
        if (this$committer == null ? other$committer != null : !this$committer.equals(other$committer)) return false;
        final Object this$checkButton = this.getCheckButton();
        final Object other$checkButton = other.getCheckButton();
        if (this$checkButton == null ? other$checkButton != null : !this$checkButton.equals(other$checkButton)) return false;
        final Object this$channelSource = this.getChannelSource();
        final Object other$channelSource = other.getChannelSource();
        if (this$channelSource == null ? other$channelSource != null : !this$channelSource.equals(other$channelSource)) return false;
        final Object this$reminder = this.getReminder();
        final Object other$reminder = other.getReminder();
        if (this$reminder == null ? other$reminder != null : !this$reminder.equals(other$reminder)) return false;
        final Object this$adminName = this.getAdminName();
        final Object other$adminName = other.getAdminName();
        if (this$adminName == null ? other$adminName != null : !this$adminName.equals(other$adminName)) return false;
        final Object this$checkAdminName = this.getCheckAdminName();
        final Object other$checkAdminName = other.getCheckAdminName();
        if (this$checkAdminName == null ? other$checkAdminName != null : !this$checkAdminName.equals(other$checkAdminName)) return false;
        final Object this$feeNames = this.getFeeNames();
        final Object other$feeNames = other.getFeeNames();
        if (this$feeNames == null ? other$feeNames != null : !this$feeNames.equals(other$feeNames)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$validDays = this.getValidDays();
        final Object other$validDays = other.getValidDays();
        if (this$validDays == null ? other$validDays != null : !this$validDays.equals(other$validDays)) return false;
        final Object this$classHours = this.getClassHours();
        final Object other$classHours = other.getClassHours();
        if (this$classHours == null ? other$classHours != null : !this$classHours.equals(other$classHours)) return false;
        final Object this$packageClassHours = this.getPackageClassHours();
        final Object other$packageClassHours = other.getPackageClassHours();
        if (this$packageClassHours == null ? other$packageClassHours != null : !this$packageClassHours.equals(other$packageClassHours)) return false;
        final Object this$packageStudyCredit = this.getPackageStudyCredit();
        final Object other$packageStudyCredit = other.getPackageStudyCredit();
        if (this$packageStudyCredit == null ? other$packageStudyCredit != null : !this$packageStudyCredit.equals(other$packageStudyCredit)) return false;
        final Object this$packageCourses = this.getPackageCourses();
        final Object other$packageCourses = other.getPackageCourses();
        if (this$packageCourses == null ? other$packageCourses != null : !this$packageCourses.equals(other$packageCourses)) return false;
        final Object this$agendaInfo = this.getAgendaInfo();
        final Object other$agendaInfo = other.getAgendaInfo();
        if (this$agendaInfo == null ? other$agendaInfo != null : !this$agendaInfo.equals(other$agendaInfo)) return false;
        final Object this$certLevel = this.getCertLevel();
        final Object other$certLevel = other.getCertLevel();
        if (this$certLevel == null ? other$certLevel != null : !this$certLevel.equals(other$certLevel)) return false;
        final Object this$groupInfo = this.getGroupInfo();
        final Object other$groupInfo = other.getGroupInfo();
        if (this$groupInfo == null ? other$groupInfo != null : !this$groupInfo.equals(other$groupInfo)) return false;
        final Object this$signPic = this.getSignPic();
        final Object other$signPic = other.getSignPic();
        if (this$signPic == null ? other$signPic != null : !this$signPic.equals(other$signPic)) return false;
        final Object this$delegateCompanyName = this.getDelegateCompanyName();
        final Object other$delegateCompanyName = other.getDelegateCompanyName();
        if (this$delegateCompanyName == null ? other$delegateCompanyName != null : !this$delegateCompanyName.equals(other$delegateCompanyName)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$activityTitle = this.getActivityTitle();
        final Object other$activityTitle = other.getActivityTitle();
        if (this$activityTitle == null ? other$activityTitle != null : !this$activityTitle.equals(other$activityTitle)) return false;
        final Object this$branchName = this.getBranchName();
        final Object other$branchName = other.getBranchName();
        if (this$branchName == null ? other$branchName != null : !this$branchName.equals(other$branchName)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$payTime = this.getPayTime();
        final Object other$payTime = other.getPayTime();
        if (this$payTime == null ? other$payTime != null : !this$payTime.equals(other$payTime)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$orderAmount = this.getOrderAmount();
        final Object other$orderAmount = other.getOrderAmount();
        if (this$orderAmount == null ? other$orderAmount != null : !this$orderAmount.equals(other$orderAmount)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        final Object this$invoice = this.getInvoice();
        final Object other$invoice = other.getInvoice();
        if (this$invoice == null ? other$invoice != null : !this$invoice.equals(other$invoice)) return false;
        final Object this$invoiceType = this.getInvoiceType();
        final Object other$invoiceType = other.getInvoiceType();
        if (this$invoiceType == null ? other$invoiceType != null : !this$invoiceType.equals(other$invoiceType)) return false;
        final Object this$invoiceHeader = this.getInvoiceHeader();
        final Object other$invoiceHeader = other.getInvoiceHeader();
        if (this$invoiceHeader == null ? other$invoiceHeader != null : !this$invoiceHeader.equals(other$invoiceHeader)) return false;
        final Object this$taxNumber = this.getTaxNumber();
        final Object other$taxNumber = other.getTaxNumber();
        if (this$taxNumber == null ? other$taxNumber != null : !this$taxNumber.equals(other$taxNumber)) return false;
        final Object this$invoiceEmail = this.getInvoiceEmail();
        final Object other$invoiceEmail = other.getInvoiceEmail();
        if (this$invoiceEmail == null ? other$invoiceEmail != null : !this$invoiceEmail.equals(other$invoiceEmail)) return false;
        final Object this$registerPlace = this.getRegisterPlace();
        final Object other$registerPlace = other.getRegisterPlace();
        if (this$registerPlace == null ? other$registerPlace != null : !this$registerPlace.equals(other$registerPlace)) return false;
        final Object this$invoiceCompanyPhone = this.getInvoiceCompanyPhone();
        final Object other$invoiceCompanyPhone = other.getInvoiceCompanyPhone();
        if (this$invoiceCompanyPhone == null ? other$invoiceCompanyPhone != null : !this$invoiceCompanyPhone.equals(other$invoiceCompanyPhone)) return false;
        final Object this$invoiceBank = this.getInvoiceBank();
        final Object other$invoiceBank = other.getInvoiceBank();
        if (this$invoiceBank == null ? other$invoiceBank != null : !this$invoiceBank.equals(other$invoiceBank)) return false;
        final Object this$bankAccount = this.getBankAccount();
        final Object other$bankAccount = other.getBankAccount();
        if (this$bankAccount == null ? other$bankAccount != null : !this$bankAccount.equals(other$bankAccount)) return false;
        final Object this$invoiceNote = this.getInvoiceNote();
        final Object other$invoiceNote = other.getInvoiceNote();
        if (this$invoiceNote == null ? other$invoiceNote != null : !this$invoiceNote.equals(other$invoiceNote)) return false;
        final Object this$invoiceContactInfo = this.getInvoiceContactInfo();
        final Object other$invoiceContactInfo = other.getInvoiceContactInfo();
        if (this$invoiceContactInfo == null ? other$invoiceContactInfo != null : !this$invoiceContactInfo.equals(other$invoiceContactInfo)) return false;
        final Object this$shipUser = this.getShipUser();
        final Object other$shipUser = other.getShipUser();
        if (this$shipUser == null ? other$shipUser != null : !this$shipUser.equals(other$shipUser)) return false;
        final Object this$shipMobile = this.getShipMobile();
        final Object other$shipMobile = other.getShipMobile();
        if (this$shipMobile == null ? other$shipMobile != null : !this$shipMobile.equals(other$shipMobile)) return false;
        final Object this$shipAddress = this.getShipAddress();
        final Object other$shipAddress = other.getShipAddress();
        if (this$shipAddress == null ? other$shipAddress != null : !this$shipAddress.equals(other$shipAddress)) return false;
        final Object this$expressNo = this.getExpressNo();
        final Object other$expressNo = other.getExpressNo();
        if (this$expressNo == null ? other$expressNo != null : !this$expressNo.equals(other$expressNo)) return false;
        final Object this$invoiceNum = this.getInvoiceNum();
        final Object other$invoiceNum = other.getInvoiceNum();
        if (this$invoiceNum == null ? other$invoiceNum != null : !this$invoiceNum.equals(other$invoiceNum)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$userProfileFallbackProps = this.getUserProfileFallbackProps();
        final Object other$userProfileFallbackProps = other.getUserProfileFallbackProps();
        if (this$userProfileFallbackProps == null ? other$userProfileFallbackProps != null : !this$userProfileFallbackProps.equals(other$userProfileFallbackProps)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpUserExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $score = this.getScore();
        result = result * PRIME + ($score == null ? 43 : $score.hashCode());
        final Object $drawNo = this.getDrawNo();
        result = result * PRIME + ($drawNo == null ? 43 : $drawNo.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $registrationTime = this.getRegistrationTime();
        result = result * PRIME + ($registrationTime == null ? 43 : $registrationTime.hashCode());
        final Object $checkTime = this.getCheckTime();
        result = result * PRIME + ($checkTime == null ? 43 : $checkTime.hashCode());
        final Object $cost = this.getCost();
        result = result * PRIME + ($cost == null ? 43 : $cost.hashCode());
        final Object $registrationStatus = this.getRegistrationStatus();
        result = result * PRIME + ($registrationStatus == null ? 43 : $registrationStatus.hashCode());
        final Object $adminNote = this.getAdminNote();
        result = result * PRIME + ($adminNote == null ? 43 : $adminNote.hashCode());
        final Object $checkOutTime = this.getCheckOutTime();
        result = result * PRIME + ($checkOutTime == null ? 43 : $checkOutTime.hashCode());
        final Object $activityDuration = this.getActivityDuration();
        result = result * PRIME + ($activityDuration == null ? 43 : $activityDuration.hashCode());
        final Object $committer = this.getCommitter();
        result = result * PRIME + ($committer == null ? 43 : $committer.hashCode());
        final Object $checkButton = this.getCheckButton();
        result = result * PRIME + ($checkButton == null ? 43 : $checkButton.hashCode());
        final Object $channelSource = this.getChannelSource();
        result = result * PRIME + ($channelSource == null ? 43 : $channelSource.hashCode());
        final Object $reminder = this.getReminder();
        result = result * PRIME + ($reminder == null ? 43 : $reminder.hashCode());
        final Object $adminName = this.getAdminName();
        result = result * PRIME + ($adminName == null ? 43 : $adminName.hashCode());
        final Object $checkAdminName = this.getCheckAdminName();
        result = result * PRIME + ($checkAdminName == null ? 43 : $checkAdminName.hashCode());
        final Object $feeNames = this.getFeeNames();
        result = result * PRIME + ($feeNames == null ? 43 : $feeNames.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $validDays = this.getValidDays();
        result = result * PRIME + ($validDays == null ? 43 : $validDays.hashCode());
        final Object $classHours = this.getClassHours();
        result = result * PRIME + ($classHours == null ? 43 : $classHours.hashCode());
        final Object $packageClassHours = this.getPackageClassHours();
        result = result * PRIME + ($packageClassHours == null ? 43 : $packageClassHours.hashCode());
        final Object $packageStudyCredit = this.getPackageStudyCredit();
        result = result * PRIME + ($packageStudyCredit == null ? 43 : $packageStudyCredit.hashCode());
        final Object $packageCourses = this.getPackageCourses();
        result = result * PRIME + ($packageCourses == null ? 43 : $packageCourses.hashCode());
        final Object $agendaInfo = this.getAgendaInfo();
        result = result * PRIME + ($agendaInfo == null ? 43 : $agendaInfo.hashCode());
        final Object $certLevel = this.getCertLevel();
        result = result * PRIME + ($certLevel == null ? 43 : $certLevel.hashCode());
        final Object $groupInfo = this.getGroupInfo();
        result = result * PRIME + ($groupInfo == null ? 43 : $groupInfo.hashCode());
        final Object $signPic = this.getSignPic();
        result = result * PRIME + ($signPic == null ? 43 : $signPic.hashCode());
        final Object $delegateCompanyName = this.getDelegateCompanyName();
        result = result * PRIME + ($delegateCompanyName == null ? 43 : $delegateCompanyName.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $activityTitle = this.getActivityTitle();
        result = result * PRIME + ($activityTitle == null ? 43 : $activityTitle.hashCode());
        final Object $branchName = this.getBranchName();
        result = result * PRIME + ($branchName == null ? 43 : $branchName.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $payTime = this.getPayTime();
        result = result * PRIME + ($payTime == null ? 43 : $payTime.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $orderAmount = this.getOrderAmount();
        result = result * PRIME + ($orderAmount == null ? 43 : $orderAmount.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $invoiceType = this.getInvoiceType();
        result = result * PRIME + ($invoiceType == null ? 43 : $invoiceType.hashCode());
        final Object $invoiceHeader = this.getInvoiceHeader();
        result = result * PRIME + ($invoiceHeader == null ? 43 : $invoiceHeader.hashCode());
        final Object $taxNumber = this.getTaxNumber();
        result = result * PRIME + ($taxNumber == null ? 43 : $taxNumber.hashCode());
        final Object $invoiceEmail = this.getInvoiceEmail();
        result = result * PRIME + ($invoiceEmail == null ? 43 : $invoiceEmail.hashCode());
        final Object $registerPlace = this.getRegisterPlace();
        result = result * PRIME + ($registerPlace == null ? 43 : $registerPlace.hashCode());
        final Object $invoiceCompanyPhone = this.getInvoiceCompanyPhone();
        result = result * PRIME + ($invoiceCompanyPhone == null ? 43 : $invoiceCompanyPhone.hashCode());
        final Object $invoiceBank = this.getInvoiceBank();
        result = result * PRIME + ($invoiceBank == null ? 43 : $invoiceBank.hashCode());
        final Object $bankAccount = this.getBankAccount();
        result = result * PRIME + ($bankAccount == null ? 43 : $bankAccount.hashCode());
        final Object $invoiceNote = this.getInvoiceNote();
        result = result * PRIME + ($invoiceNote == null ? 43 : $invoiceNote.hashCode());
        final Object $invoiceContactInfo = this.getInvoiceContactInfo();
        result = result * PRIME + ($invoiceContactInfo == null ? 43 : $invoiceContactInfo.hashCode());
        final Object $shipUser = this.getShipUser();
        result = result * PRIME + ($shipUser == null ? 43 : $shipUser.hashCode());
        final Object $shipMobile = this.getShipMobile();
        result = result * PRIME + ($shipMobile == null ? 43 : $shipMobile.hashCode());
        final Object $shipAddress = this.getShipAddress();
        result = result * PRIME + ($shipAddress == null ? 43 : $shipAddress.hashCode());
        final Object $expressNo = this.getExpressNo();
        result = result * PRIME + ($expressNo == null ? 43 : $expressNo.hashCode());
        final Object $invoiceNum = this.getInvoiceNum();
        result = result * PRIME + ($invoiceNum == null ? 43 : $invoiceNum.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $userProfileFallbackProps = this.getUserProfileFallbackProps();
        result = result * PRIME + ($userProfileFallbackProps == null ? 43 : $userProfileFallbackProps.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpUserExportBo(id=" + this.getId() + ", tagName=" + this.getTagName() + ", jobName=" + this.getJobName() + ", registrationTime=" + this.getRegistrationTime() + ", checkTime=" + this.getCheckTime() + ", cost=" + this.getCost() + ", registrationStatus=" + this.getRegistrationStatus() + ", adminNote=" + this.getAdminNote() + ", checkOutTime=" + this.getCheckOutTime() + ", activityDuration=" + this.getActivityDuration() + ", committer=" + this.getCommitter() + ", checkButton=" + this.getCheckButton() + ", channelSource=" + this.getChannelSource() + ", reminder=" + this.getReminder() + ", adminName=" + this.getAdminName() + ", checkAdminName=" + this.getCheckAdminName() + ", feeNames=" + this.getFeeNames() + ", createTime=" + this.getCreateTime() + ", expireTime=" + this.getExpireTime() + ", validDays=" + this.getValidDays() + ", classHours=" + this.getClassHours() + ", packageClassHours=" + this.getPackageClassHours() + ", packageStudyCredit=" + this.getPackageStudyCredit() + ", packageCourses=" + this.getPackageCourses() + ", score=" + this.getScore() + ", drawNo=" + this.getDrawNo() + ", agendaInfo=" + this.getAgendaInfo() + ", certLevel=" + this.getCertLevel() + ", groupInfo=" + this.getGroupInfo() + ", signPic=" + this.getSignPic() + ", delegateCompanyName=" + this.getDelegateCompanyName() + ", requestId=" + this.getRequestId() + ", activityTitle=" + this.getActivityTitle() + ", branchName=" + this.getBranchName() + ", activityStartTime=" + this.getActivityStartTime() + ", payTime=" + this.getPayTime() + ", outTradeNo=" + this.getOutTradeNo() + ", orderAmount=" + this.getOrderAmount() + ", payType=" + this.getPayType() + ", payResult=" + this.getPayResult() + ", invoice=" + this.getInvoice() + ", invoiceType=" + this.getInvoiceType() + ", invoiceHeader=" + this.getInvoiceHeader() + ", taxNumber=" + this.getTaxNumber() + ", invoiceEmail=" + this.getInvoiceEmail() + ", registerPlace=" + this.getRegisterPlace() + ", invoiceCompanyPhone=" + this.getInvoiceCompanyPhone() + ", invoiceBank=" + this.getInvoiceBank() + ", bankAccount=" + this.getBankAccount() + ", invoiceNote=" + this.getInvoiceNote() + ", invoiceContactInfo=" + this.getInvoiceContactInfo() + ", shipUser=" + this.getShipUser() + ", shipMobile=" + this.getShipMobile() + ", shipAddress=" + this.getShipAddress() + ", expressNo=" + this.getExpressNo() + ", invoiceNum=" + this.getInvoiceNum() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", mobile=" + this.getMobile() + ", username=" + this.getUsername() + ", idCard=" + this.getIdCard() + ", gender=" + this.getGender() + ", userProfileFallbackProps=" + this.getUserProfileFallbackProps() + ")";
    }
}
