package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_sign_up_info`")
public class XhySignUpInfo implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId不能为空")
    private Integer shId;
    /**
     * 报名事项
     */
    @Column(name = "`title`")
    private String title;
    @Column(name = "`fee_desc`")
    private String feeDesc;
    /**
     * 费用说明/备注（与 feeDesc 拆分：feeDesc 放金额文案，feeRemark 放说明详情）
     */
    @Column(name = "`fee_remark`")
    private String feeRemark;
    /**
     * 分账延迟天数 默认15 [0 - 90]
     */
    @Column(name = "`divide_delay_day`")
    private Integer divideDelayDay;
    /**
     * 1 活动 2 培训  3 考试
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 1 活动 2 培训  3 考试 4 展会 5 继续教育
     */
    @Column(name = "`type`")
    private Integer type;
    /**
     * 报名表单id
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 专家提交表单
     */
    @Column(name = "`expert_form`")
    private Long expertForm;
    /**
     * 是否展示专家
     */
    @Column(name = "`expert_show`")
    private Boolean expertShow;
    /**
     * 专家提交码
     */
    @Column(name = "`expert_code`")
    private String expertCode;
    /**
     * 专家提交表单后是否需要签署劳务合同
     */
    @Column(name = "`expert_contract_enabled`")
    private Boolean expertContractEnabled;
    /**
     * 专家提交表单后是否需要申请劳务发票代开
     */
    @Column(name = "`expert_invoice_enabled`")
    private Boolean expertInvoiceEnabled;
    /**
     * 报名黑名单标签
     */
    @Column(name = "`blacklist_tag`")
    private Integer blacklistTag;
    /**
     * 报名开始时间
     */
    @Column(name = "`start_time`")
    private Date startTime;
    /**
     * 报名结束时间
     */
    @Column(name = "`end_time`")
    private Date endTime;
    /**
     * 报名缴费时段开始（每天 HH:mm，空表示不限制）
     */
    @Column(name = "`reg_pay_start_time`")
    private String regPayStartTime;
    /**
     * 报名缴费时段结束（每天 HH:mm，空表示不限制）
     */
    @Column(name = "`reg_pay_end_time`")
    private String regPayEndTime;
    /**
     * 0-不用审核，1-非会员需要审核 2-所有人需要审核 3-仅会员可报名（非会员引导入会）
     */
    @Column(name = "`need_audit`")
    private Integer needAudit;
    /**
     * 现场扫签到码报名是否开启审核
     */
    @Column(name = "`live_audit`")
    private Boolean liveAudit;
    @Column(name = "`registration_limit`")
    private Integer registrationLimit;
    /**
     * 有效期天数
     */
    @Column(name = "`valid_days`")
    private Integer validDays;
    /**
     * 允许取消报名
     */
    @Column(name = "`can_cancel`")
    private Boolean canCancel;
    /**
     * 允许多人报名
     */
    @Column(name = "`can_multi_register`")
    private Boolean canMultiRegister;
    /**
     * 允许会员端批量导入报名；null 沿用历史允许导入的行为。
     */
    @Column(name = "`can_import_register`")
    private Boolean canImportRegister;
    /**
     * 允许本人报名
     */
    @Column(name = "`can_self_register`")
    private Boolean canSelfRegister;
    /**
     * 是否开启单位报名
     */
    @Column(name = "`can_company_register`")
    private Boolean canCompanyRegister;
    /**
     * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
     */
    @Column(name = "`company_audit_required`")
    private Boolean companyAuditRequired;
    /**
     * 审核通过后支付报名费用
     */
    @Column(name = "`pay_after_audit`")
    private Boolean payAfterAudit;
    /**
     * 是否可以购买企业码
     */
    @Column(name = "`can_code_buy`")
    private Boolean canCodeBuy;
    /**
     * 是否开启折扣
     */
    @Column(name = "`open_discount`")
    private Boolean openDiscount;
    /**
     * 是否开启任职折扣（在任任职享受报名折扣）；与会员折扣各自独立开关，两者不叠加取更优
     */
    @Column(name = "`open_offer_discount`")
    private Boolean openOfferDiscount;
    /**
     * 是否开启团购折扣
     */
    @Column(name = "`group_discount_enable`")
    private Boolean groupDiscountEnable;
    /**
     * 团购折扣人数门槛
     */
    @Column(name = "`group_discount_num`")
    private Integer groupDiscountNum;
    /**
     * 团购折扣
     */
    @Column(name = "`group_discount`")
    private BigDecimal groupDiscount;
    /**
     * 团购优惠类型：1折扣 2价格
     */
    @Column(name = "`group_prefer_type`")
    private Integer groupPreferType;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`cert_id`")
    private Integer certId;
    /**
     * 是否签到后颁证，签到后才能颁发证书
     */
    @Column(name = "`need_sign_credit`")
    private Boolean needSignCredit;
    /**
     * 自动发证条件，仅活动(type=1)和在线培训(type=2)使用：0不自动颁发 1报名成功后 2考试通过后 3签到成功后。
     * 活动取值 3 时 needSignCredit 同步为 true，签到链路仍按 needSignCredit 入队。
     */
    @Column(name = "`cert_award_condition`")
    private Integer certAwardCondition;
    /**
     * 是否至少选择一条附加费用 false
     */
    @Column(name = "add_fee_required")
    private Boolean addFeeRequired;
    /**
     * 多人报名人数限制
     */
    @Column(name = "multi_register_limit")
    private Integer multiRegisterLimit;
    /**
     * 报名时必须具有的证书id
     */
    @Column(name = "`need_cert_id`")
    private Integer needCertId;
    @Transient
    private Long examId;
    @Transient
    private Integer activityType;
    @Transient
    private Integer auditStatus;
    @Transient
    private Integer pointRuleId;
    /**
     * 证书名称
     */
    @Transient
    private String certName;
    @Transient
    private String needCertName;
    private static final long serialVersionUID = 1L;

    public XhySignUpInfo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名事项
     */
    public String getTitle() {
        return this.title;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    /**
     * 费用说明/备注（与 feeDesc 拆分：feeDesc 放金额文案，feeRemark 放说明详情）
     */
    public String getFeeRemark() {
        return this.feeRemark;
    }

    /**
     * 分账延迟天数 默认15 [0 - 90]
     */
    public Integer getDivideDelayDay() {
        return this.divideDelayDay;
    }

    /**
     * 1 活动 2 培训  3 考试
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 1 活动 2 培训  3 考试 4 展会 5 继续教育
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 报名表单id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 专家提交表单
     */
    public Long getExpertForm() {
        return this.expertForm;
    }

    /**
     * 是否展示专家
     */
    public Boolean getExpertShow() {
        return this.expertShow;
    }

    /**
     * 专家提交码
     */
    public String getExpertCode() {
        return this.expertCode;
    }

    /**
     * 专家提交表单后是否需要签署劳务合同
     */
    public Boolean getExpertContractEnabled() {
        return this.expertContractEnabled;
    }

    /**
     * 专家提交表单后是否需要申请劳务发票代开
     */
    public Boolean getExpertInvoiceEnabled() {
        return this.expertInvoiceEnabled;
    }

    /**
     * 报名黑名单标签
     */
    public Integer getBlacklistTag() {
        return this.blacklistTag;
    }

    /**
     * 报名开始时间
     */
    public Date getStartTime() {
        return this.startTime;
    }

    /**
     * 报名结束时间
     */
    public Date getEndTime() {
        return this.endTime;
    }

    /**
     * 报名缴费时段开始（每天 HH:mm，空表示不限制）
     */
    public String getRegPayStartTime() {
        return this.regPayStartTime;
    }

    /**
     * 报名缴费时段结束（每天 HH:mm，空表示不限制）
     */
    public String getRegPayEndTime() {
        return this.regPayEndTime;
    }

    /**
     * 0-不用审核，1-非会员需要审核 2-所有人需要审核 3-仅会员可报名（非会员引导入会）
     */
    public Integer getNeedAudit() {
        return this.needAudit;
    }

    /**
     * 现场扫签到码报名是否开启审核
     */
    public Boolean getLiveAudit() {
        return this.liveAudit;
    }

    public Integer getRegistrationLimit() {
        return this.registrationLimit;
    }

    /**
     * 有效期天数
     */
    public Integer getValidDays() {
        return this.validDays;
    }

    /**
     * 允许取消报名
     */
    public Boolean getCanCancel() {
        return this.canCancel;
    }

    /**
     * 允许多人报名
     */
    public Boolean getCanMultiRegister() {
        return this.canMultiRegister;
    }

    /**
     * 允许会员端批量导入报名；null 沿用历史允许导入的行为。
     */
    public Boolean getCanImportRegister() {
        return this.canImportRegister;
    }

    /**
     * 允许本人报名
     */
    public Boolean getCanSelfRegister() {
        return this.canSelfRegister;
    }

    /**
     * 是否开启单位报名
     */
    public Boolean getCanCompanyRegister() {
        return this.canCompanyRegister;
    }

    /**
     * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
     */
    public Boolean getCompanyAuditRequired() {
        return this.companyAuditRequired;
    }

    /**
     * 审核通过后支付报名费用
     */
    public Boolean getPayAfterAudit() {
        return this.payAfterAudit;
    }

    /**
     * 是否可以购买企业码
     */
    public Boolean getCanCodeBuy() {
        return this.canCodeBuy;
    }

    /**
     * 是否开启折扣
     */
    public Boolean getOpenDiscount() {
        return this.openDiscount;
    }

    /**
     * 是否开启任职折扣（在任任职享受报名折扣）；与会员折扣各自独立开关，两者不叠加取更优
     */
    public Boolean getOpenOfferDiscount() {
        return this.openOfferDiscount;
    }

    /**
     * 是否开启团购折扣
     */
    public Boolean getGroupDiscountEnable() {
        return this.groupDiscountEnable;
    }

    /**
     * 团购折扣人数门槛
     */
    public Integer getGroupDiscountNum() {
        return this.groupDiscountNum;
    }

    /**
     * 团购折扣
     */
    public BigDecimal getGroupDiscount() {
        return this.groupDiscount;
    }

    /**
     * 团购优惠类型：1折扣 2价格
     */
    public Integer getGroupPreferType() {
        return this.groupPreferType;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 是否签到后颁证，签到后才能颁发证书
     */
    public Boolean getNeedSignCredit() {
        return this.needSignCredit;
    }

    /**
     * 自动发证条件，仅活动(type=1)和在线培训(type=2)使用：0不自动颁发 1报名成功后 2考试通过后 3签到成功后。
     * 活动取值 3 时 needSignCredit 同步为 true，签到链路仍按 needSignCredit 入队。
     */
    public Integer getCertAwardCondition() {
        return this.certAwardCondition;
    }

    /**
     * 是否至少选择一条附加费用 false
     */
    public Boolean getAddFeeRequired() {
        return this.addFeeRequired;
    }

    /**
     * 多人报名人数限制
     */
    public Integer getMultiRegisterLimit() {
        return this.multiRegisterLimit;
    }

    /**
     * 报名时必须具有的证书id
     */
    public Integer getNeedCertId() {
        return this.needCertId;
    }

    public Long getExamId() {
        return this.examId;
    }

    public Integer getActivityType() {
        return this.activityType;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Integer getPointRuleId() {
        return this.pointRuleId;
    }

    /**
     * 证书名称
     */
    public String getCertName() {
        return this.certName;
    }

    public String getNeedCertName() {
        return this.needCertName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 报名事项
     */
    public void setTitle(final String title) {
        this.title = title;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    /**
     * 费用说明/备注（与 feeDesc 拆分：feeDesc 放金额文案，feeRemark 放说明详情）
     */
    public void setFeeRemark(final String feeRemark) {
        this.feeRemark = feeRemark;
    }

    /**
     * 分账延迟天数 默认15 [0 - 90]
     */
    public void setDivideDelayDay(final Integer divideDelayDay) {
        this.divideDelayDay = divideDelayDay;
    }

    /**
     * 1 活动 2 培训  3 考试
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 1 活动 2 培训  3 考试 4 展会 5 继续教育
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 报名表单id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 专家提交表单
     */
    public void setExpertForm(final Long expertForm) {
        this.expertForm = expertForm;
    }

    /**
     * 是否展示专家
     */
    public void setExpertShow(final Boolean expertShow) {
        this.expertShow = expertShow;
    }

    /**
     * 专家提交码
     */
    public void setExpertCode(final String expertCode) {
        this.expertCode = expertCode;
    }

    /**
     * 专家提交表单后是否需要签署劳务合同
     */
    public void setExpertContractEnabled(final Boolean expertContractEnabled) {
        this.expertContractEnabled = expertContractEnabled;
    }

    /**
     * 专家提交表单后是否需要申请劳务发票代开
     */
    public void setExpertInvoiceEnabled(final Boolean expertInvoiceEnabled) {
        this.expertInvoiceEnabled = expertInvoiceEnabled;
    }

    /**
     * 报名黑名单标签
     */
    public void setBlacklistTag(final Integer blacklistTag) {
        this.blacklistTag = blacklistTag;
    }

    /**
     * 报名开始时间
     */
    public void setStartTime(final Date startTime) {
        this.startTime = startTime;
    }

    /**
     * 报名结束时间
     */
    public void setEndTime(final Date endTime) {
        this.endTime = endTime;
    }

    /**
     * 报名缴费时段开始（每天 HH:mm，空表示不限制）
     */
    public void setRegPayStartTime(final String regPayStartTime) {
        this.regPayStartTime = regPayStartTime;
    }

    /**
     * 报名缴费时段结束（每天 HH:mm，空表示不限制）
     */
    public void setRegPayEndTime(final String regPayEndTime) {
        this.regPayEndTime = regPayEndTime;
    }

    /**
     * 0-不用审核，1-非会员需要审核 2-所有人需要审核 3-仅会员可报名（非会员引导入会）
     */
    public void setNeedAudit(final Integer needAudit) {
        this.needAudit = needAudit;
    }

    /**
     * 现场扫签到码报名是否开启审核
     */
    public void setLiveAudit(final Boolean liveAudit) {
        this.liveAudit = liveAudit;
    }

    public void setRegistrationLimit(final Integer registrationLimit) {
        this.registrationLimit = registrationLimit;
    }

    /**
     * 有效期天数
     */
    public void setValidDays(final Integer validDays) {
        this.validDays = validDays;
    }

    /**
     * 允许取消报名
     */
    public void setCanCancel(final Boolean canCancel) {
        this.canCancel = canCancel;
    }

    /**
     * 允许多人报名
     */
    public void setCanMultiRegister(final Boolean canMultiRegister) {
        this.canMultiRegister = canMultiRegister;
    }

    /**
     * 允许会员端批量导入报名；null 沿用历史允许导入的行为。
     */
    public void setCanImportRegister(final Boolean canImportRegister) {
        this.canImportRegister = canImportRegister;
    }

    /**
     * 允许本人报名
     */
    public void setCanSelfRegister(final Boolean canSelfRegister) {
        this.canSelfRegister = canSelfRegister;
    }

    /**
     * 是否开启单位报名
     */
    public void setCanCompanyRegister(final Boolean canCompanyRegister) {
        this.canCompanyRegister = canCompanyRegister;
    }

    /**
     * 单位报名是否必须由单位审核；1=预报名审核，0=直接单位报名
     */
    public void setCompanyAuditRequired(final Boolean companyAuditRequired) {
        this.companyAuditRequired = companyAuditRequired;
    }

    /**
     * 审核通过后支付报名费用
     */
    public void setPayAfterAudit(final Boolean payAfterAudit) {
        this.payAfterAudit = payAfterAudit;
    }

    /**
     * 是否可以购买企业码
     */
    public void setCanCodeBuy(final Boolean canCodeBuy) {
        this.canCodeBuy = canCodeBuy;
    }

    /**
     * 是否开启折扣
     */
    public void setOpenDiscount(final Boolean openDiscount) {
        this.openDiscount = openDiscount;
    }

    /**
     * 是否开启任职折扣（在任任职享受报名折扣）；与会员折扣各自独立开关，两者不叠加取更优
     */
    public void setOpenOfferDiscount(final Boolean openOfferDiscount) {
        this.openOfferDiscount = openOfferDiscount;
    }

    /**
     * 是否开启团购折扣
     */
    public void setGroupDiscountEnable(final Boolean groupDiscountEnable) {
        this.groupDiscountEnable = groupDiscountEnable;
    }

    /**
     * 团购折扣人数门槛
     */
    public void setGroupDiscountNum(final Integer groupDiscountNum) {
        this.groupDiscountNum = groupDiscountNum;
    }

    /**
     * 团购折扣
     */
    public void setGroupDiscount(final BigDecimal groupDiscount) {
        this.groupDiscount = groupDiscount;
    }

    /**
     * 团购优惠类型：1折扣 2价格
     */
    public void setGroupPreferType(final Integer groupPreferType) {
        this.groupPreferType = groupPreferType;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 是否签到后颁证，签到后才能颁发证书
     */
    public void setNeedSignCredit(final Boolean needSignCredit) {
        this.needSignCredit = needSignCredit;
    }

    /**
     * 自动发证条件，仅活动(type=1)和在线培训(type=2)使用：0不自动颁发 1报名成功后 2考试通过后 3签到成功后。
     * 活动取值 3 时 needSignCredit 同步为 true，签到链路仍按 needSignCredit 入队。
     */
    public void setCertAwardCondition(final Integer certAwardCondition) {
        this.certAwardCondition = certAwardCondition;
    }

    /**
     * 是否至少选择一条附加费用 false
     */
    public void setAddFeeRequired(final Boolean addFeeRequired) {
        this.addFeeRequired = addFeeRequired;
    }

    /**
     * 多人报名人数限制
     */
    public void setMultiRegisterLimit(final Integer multiRegisterLimit) {
        this.multiRegisterLimit = multiRegisterLimit;
    }

    /**
     * 报名时必须具有的证书id
     */
    public void setNeedCertId(final Integer needCertId) {
        this.needCertId = needCertId;
    }

    public void setExamId(final Long examId) {
        this.examId = examId;
    }

    public void setActivityType(final Integer activityType) {
        this.activityType = activityType;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setPointRuleId(final Integer pointRuleId) {
        this.pointRuleId = pointRuleId;
    }

    /**
     * 证书名称
     */
    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setNeedCertName(final String needCertName) {
        this.needCertName = needCertName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhySignUpInfo)) return false;
        final XhySignUpInfo other = (XhySignUpInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$divideDelayDay = this.getDivideDelayDay();
        final Object other$divideDelayDay = other.getDivideDelayDay();
        if (this$divideDelayDay == null ? other$divideDelayDay != null : !this$divideDelayDay.equals(other$divideDelayDay)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$expertForm = this.getExpertForm();
        final Object other$expertForm = other.getExpertForm();
        if (this$expertForm == null ? other$expertForm != null : !this$expertForm.equals(other$expertForm)) return false;
        final Object this$expertShow = this.getExpertShow();
        final Object other$expertShow = other.getExpertShow();
        if (this$expertShow == null ? other$expertShow != null : !this$expertShow.equals(other$expertShow)) return false;
        final Object this$expertContractEnabled = this.getExpertContractEnabled();
        final Object other$expertContractEnabled = other.getExpertContractEnabled();
        if (this$expertContractEnabled == null ? other$expertContractEnabled != null : !this$expertContractEnabled.equals(other$expertContractEnabled)) return false;
        final Object this$expertInvoiceEnabled = this.getExpertInvoiceEnabled();
        final Object other$expertInvoiceEnabled = other.getExpertInvoiceEnabled();
        if (this$expertInvoiceEnabled == null ? other$expertInvoiceEnabled != null : !this$expertInvoiceEnabled.equals(other$expertInvoiceEnabled)) return false;
        final Object this$blacklistTag = this.getBlacklistTag();
        final Object other$blacklistTag = other.getBlacklistTag();
        if (this$blacklistTag == null ? other$blacklistTag != null : !this$blacklistTag.equals(other$blacklistTag)) return false;
        final Object this$needAudit = this.getNeedAudit();
        final Object other$needAudit = other.getNeedAudit();
        if (this$needAudit == null ? other$needAudit != null : !this$needAudit.equals(other$needAudit)) return false;
        final Object this$liveAudit = this.getLiveAudit();
        final Object other$liveAudit = other.getLiveAudit();
        if (this$liveAudit == null ? other$liveAudit != null : !this$liveAudit.equals(other$liveAudit)) return false;
        final Object this$registrationLimit = this.getRegistrationLimit();
        final Object other$registrationLimit = other.getRegistrationLimit();
        if (this$registrationLimit == null ? other$registrationLimit != null : !this$registrationLimit.equals(other$registrationLimit)) return false;
        final Object this$validDays = this.getValidDays();
        final Object other$validDays = other.getValidDays();
        if (this$validDays == null ? other$validDays != null : !this$validDays.equals(other$validDays)) return false;
        final Object this$canCancel = this.getCanCancel();
        final Object other$canCancel = other.getCanCancel();
        if (this$canCancel == null ? other$canCancel != null : !this$canCancel.equals(other$canCancel)) return false;
        final Object this$canMultiRegister = this.getCanMultiRegister();
        final Object other$canMultiRegister = other.getCanMultiRegister();
        if (this$canMultiRegister == null ? other$canMultiRegister != null : !this$canMultiRegister.equals(other$canMultiRegister)) return false;
        final Object this$canImportRegister = this.getCanImportRegister();
        final Object other$canImportRegister = other.getCanImportRegister();
        if (this$canImportRegister == null ? other$canImportRegister != null : !this$canImportRegister.equals(other$canImportRegister)) return false;
        final Object this$canSelfRegister = this.getCanSelfRegister();
        final Object other$canSelfRegister = other.getCanSelfRegister();
        if (this$canSelfRegister == null ? other$canSelfRegister != null : !this$canSelfRegister.equals(other$canSelfRegister)) return false;
        final Object this$canCompanyRegister = this.getCanCompanyRegister();
        final Object other$canCompanyRegister = other.getCanCompanyRegister();
        if (this$canCompanyRegister == null ? other$canCompanyRegister != null : !this$canCompanyRegister.equals(other$canCompanyRegister)) return false;
        final Object this$companyAuditRequired = this.getCompanyAuditRequired();
        final Object other$companyAuditRequired = other.getCompanyAuditRequired();
        if (this$companyAuditRequired == null ? other$companyAuditRequired != null : !this$companyAuditRequired.equals(other$companyAuditRequired)) return false;
        final Object this$payAfterAudit = this.getPayAfterAudit();
        final Object other$payAfterAudit = other.getPayAfterAudit();
        if (this$payAfterAudit == null ? other$payAfterAudit != null : !this$payAfterAudit.equals(other$payAfterAudit)) return false;
        final Object this$canCodeBuy = this.getCanCodeBuy();
        final Object other$canCodeBuy = other.getCanCodeBuy();
        if (this$canCodeBuy == null ? other$canCodeBuy != null : !this$canCodeBuy.equals(other$canCodeBuy)) return false;
        final Object this$openDiscount = this.getOpenDiscount();
        final Object other$openDiscount = other.getOpenDiscount();
        if (this$openDiscount == null ? other$openDiscount != null : !this$openDiscount.equals(other$openDiscount)) return false;
        final Object this$openOfferDiscount = this.getOpenOfferDiscount();
        final Object other$openOfferDiscount = other.getOpenOfferDiscount();
        if (this$openOfferDiscount == null ? other$openOfferDiscount != null : !this$openOfferDiscount.equals(other$openOfferDiscount)) return false;
        final Object this$groupDiscountEnable = this.getGroupDiscountEnable();
        final Object other$groupDiscountEnable = other.getGroupDiscountEnable();
        if (this$groupDiscountEnable == null ? other$groupDiscountEnable != null : !this$groupDiscountEnable.equals(other$groupDiscountEnable)) return false;
        final Object this$groupDiscountNum = this.getGroupDiscountNum();
        final Object other$groupDiscountNum = other.getGroupDiscountNum();
        if (this$groupDiscountNum == null ? other$groupDiscountNum != null : !this$groupDiscountNum.equals(other$groupDiscountNum)) return false;
        final Object this$groupPreferType = this.getGroupPreferType();
        final Object other$groupPreferType = other.getGroupPreferType();
        if (this$groupPreferType == null ? other$groupPreferType != null : !this$groupPreferType.equals(other$groupPreferType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$needSignCredit = this.getNeedSignCredit();
        final Object other$needSignCredit = other.getNeedSignCredit();
        if (this$needSignCredit == null ? other$needSignCredit != null : !this$needSignCredit.equals(other$needSignCredit)) return false;
        final Object this$certAwardCondition = this.getCertAwardCondition();
        final Object other$certAwardCondition = other.getCertAwardCondition();
        if (this$certAwardCondition == null ? other$certAwardCondition != null : !this$certAwardCondition.equals(other$certAwardCondition)) return false;
        final Object this$addFeeRequired = this.getAddFeeRequired();
        final Object other$addFeeRequired = other.getAddFeeRequired();
        if (this$addFeeRequired == null ? other$addFeeRequired != null : !this$addFeeRequired.equals(other$addFeeRequired)) return false;
        final Object this$multiRegisterLimit = this.getMultiRegisterLimit();
        final Object other$multiRegisterLimit = other.getMultiRegisterLimit();
        if (this$multiRegisterLimit == null ? other$multiRegisterLimit != null : !this$multiRegisterLimit.equals(other$multiRegisterLimit)) return false;
        final Object this$needCertId = this.getNeedCertId();
        final Object other$needCertId = other.getNeedCertId();
        if (this$needCertId == null ? other$needCertId != null : !this$needCertId.equals(other$needCertId)) return false;
        final Object this$examId = this.getExamId();
        final Object other$examId = other.getExamId();
        if (this$examId == null ? other$examId != null : !this$examId.equals(other$examId)) return false;
        final Object this$activityType = this.getActivityType();
        final Object other$activityType = other.getActivityType();
        if (this$activityType == null ? other$activityType != null : !this$activityType.equals(other$activityType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$pointRuleId = this.getPointRuleId();
        final Object other$pointRuleId = other.getPointRuleId();
        if (this$pointRuleId == null ? other$pointRuleId != null : !this$pointRuleId.equals(other$pointRuleId)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$feeRemark = this.getFeeRemark();
        final Object other$feeRemark = other.getFeeRemark();
        if (this$feeRemark == null ? other$feeRemark != null : !this$feeRemark.equals(other$feeRemark)) return false;
        final Object this$expertCode = this.getExpertCode();
        final Object other$expertCode = other.getExpertCode();
        if (this$expertCode == null ? other$expertCode != null : !this$expertCode.equals(other$expertCode)) return false;
        final Object this$startTime = this.getStartTime();
        final Object other$startTime = other.getStartTime();
        if (this$startTime == null ? other$startTime != null : !this$startTime.equals(other$startTime)) return false;
        final Object this$endTime = this.getEndTime();
        final Object other$endTime = other.getEndTime();
        if (this$endTime == null ? other$endTime != null : !this$endTime.equals(other$endTime)) return false;
        final Object this$regPayStartTime = this.getRegPayStartTime();
        final Object other$regPayStartTime = other.getRegPayStartTime();
        if (this$regPayStartTime == null ? other$regPayStartTime != null : !this$regPayStartTime.equals(other$regPayStartTime)) return false;
        final Object this$regPayEndTime = this.getRegPayEndTime();
        final Object other$regPayEndTime = other.getRegPayEndTime();
        if (this$regPayEndTime == null ? other$regPayEndTime != null : !this$regPayEndTime.equals(other$regPayEndTime)) return false;
        final Object this$groupDiscount = this.getGroupDiscount();
        final Object other$groupDiscount = other.getGroupDiscount();
        if (this$groupDiscount == null ? other$groupDiscount != null : !this$groupDiscount.equals(other$groupDiscount)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$needCertName = this.getNeedCertName();
        final Object other$needCertName = other.getNeedCertName();
        if (this$needCertName == null ? other$needCertName != null : !this$needCertName.equals(other$needCertName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhySignUpInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $divideDelayDay = this.getDivideDelayDay();
        result = result * PRIME + ($divideDelayDay == null ? 43 : $divideDelayDay.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $expertForm = this.getExpertForm();
        result = result * PRIME + ($expertForm == null ? 43 : $expertForm.hashCode());
        final Object $expertShow = this.getExpertShow();
        result = result * PRIME + ($expertShow == null ? 43 : $expertShow.hashCode());
        final Object $expertContractEnabled = this.getExpertContractEnabled();
        result = result * PRIME + ($expertContractEnabled == null ? 43 : $expertContractEnabled.hashCode());
        final Object $expertInvoiceEnabled = this.getExpertInvoiceEnabled();
        result = result * PRIME + ($expertInvoiceEnabled == null ? 43 : $expertInvoiceEnabled.hashCode());
        final Object $blacklistTag = this.getBlacklistTag();
        result = result * PRIME + ($blacklistTag == null ? 43 : $blacklistTag.hashCode());
        final Object $needAudit = this.getNeedAudit();
        result = result * PRIME + ($needAudit == null ? 43 : $needAudit.hashCode());
        final Object $liveAudit = this.getLiveAudit();
        result = result * PRIME + ($liveAudit == null ? 43 : $liveAudit.hashCode());
        final Object $registrationLimit = this.getRegistrationLimit();
        result = result * PRIME + ($registrationLimit == null ? 43 : $registrationLimit.hashCode());
        final Object $validDays = this.getValidDays();
        result = result * PRIME + ($validDays == null ? 43 : $validDays.hashCode());
        final Object $canCancel = this.getCanCancel();
        result = result * PRIME + ($canCancel == null ? 43 : $canCancel.hashCode());
        final Object $canMultiRegister = this.getCanMultiRegister();
        result = result * PRIME + ($canMultiRegister == null ? 43 : $canMultiRegister.hashCode());
        final Object $canImportRegister = this.getCanImportRegister();
        result = result * PRIME + ($canImportRegister == null ? 43 : $canImportRegister.hashCode());
        final Object $canSelfRegister = this.getCanSelfRegister();
        result = result * PRIME + ($canSelfRegister == null ? 43 : $canSelfRegister.hashCode());
        final Object $canCompanyRegister = this.getCanCompanyRegister();
        result = result * PRIME + ($canCompanyRegister == null ? 43 : $canCompanyRegister.hashCode());
        final Object $companyAuditRequired = this.getCompanyAuditRequired();
        result = result * PRIME + ($companyAuditRequired == null ? 43 : $companyAuditRequired.hashCode());
        final Object $payAfterAudit = this.getPayAfterAudit();
        result = result * PRIME + ($payAfterAudit == null ? 43 : $payAfterAudit.hashCode());
        final Object $canCodeBuy = this.getCanCodeBuy();
        result = result * PRIME + ($canCodeBuy == null ? 43 : $canCodeBuy.hashCode());
        final Object $openDiscount = this.getOpenDiscount();
        result = result * PRIME + ($openDiscount == null ? 43 : $openDiscount.hashCode());
        final Object $openOfferDiscount = this.getOpenOfferDiscount();
        result = result * PRIME + ($openOfferDiscount == null ? 43 : $openOfferDiscount.hashCode());
        final Object $groupDiscountEnable = this.getGroupDiscountEnable();
        result = result * PRIME + ($groupDiscountEnable == null ? 43 : $groupDiscountEnable.hashCode());
        final Object $groupDiscountNum = this.getGroupDiscountNum();
        result = result * PRIME + ($groupDiscountNum == null ? 43 : $groupDiscountNum.hashCode());
        final Object $groupPreferType = this.getGroupPreferType();
        result = result * PRIME + ($groupPreferType == null ? 43 : $groupPreferType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $needSignCredit = this.getNeedSignCredit();
        result = result * PRIME + ($needSignCredit == null ? 43 : $needSignCredit.hashCode());
        final Object $certAwardCondition = this.getCertAwardCondition();
        result = result * PRIME + ($certAwardCondition == null ? 43 : $certAwardCondition.hashCode());
        final Object $addFeeRequired = this.getAddFeeRequired();
        result = result * PRIME + ($addFeeRequired == null ? 43 : $addFeeRequired.hashCode());
        final Object $multiRegisterLimit = this.getMultiRegisterLimit();
        result = result * PRIME + ($multiRegisterLimit == null ? 43 : $multiRegisterLimit.hashCode());
        final Object $needCertId = this.getNeedCertId();
        result = result * PRIME + ($needCertId == null ? 43 : $needCertId.hashCode());
        final Object $examId = this.getExamId();
        result = result * PRIME + ($examId == null ? 43 : $examId.hashCode());
        final Object $activityType = this.getActivityType();
        result = result * PRIME + ($activityType == null ? 43 : $activityType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $pointRuleId = this.getPointRuleId();
        result = result * PRIME + ($pointRuleId == null ? 43 : $pointRuleId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $feeRemark = this.getFeeRemark();
        result = result * PRIME + ($feeRemark == null ? 43 : $feeRemark.hashCode());
        final Object $expertCode = this.getExpertCode();
        result = result * PRIME + ($expertCode == null ? 43 : $expertCode.hashCode());
        final Object $startTime = this.getStartTime();
        result = result * PRIME + ($startTime == null ? 43 : $startTime.hashCode());
        final Object $endTime = this.getEndTime();
        result = result * PRIME + ($endTime == null ? 43 : $endTime.hashCode());
        final Object $regPayStartTime = this.getRegPayStartTime();
        result = result * PRIME + ($regPayStartTime == null ? 43 : $regPayStartTime.hashCode());
        final Object $regPayEndTime = this.getRegPayEndTime();
        result = result * PRIME + ($regPayEndTime == null ? 43 : $regPayEndTime.hashCode());
        final Object $groupDiscount = this.getGroupDiscount();
        result = result * PRIME + ($groupDiscount == null ? 43 : $groupDiscount.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $needCertName = this.getNeedCertName();
        result = result * PRIME + ($needCertName == null ? 43 : $needCertName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhySignUpInfo(id=" + this.getId() + ", shId=" + this.getShId() + ", title=" + this.getTitle() + ", feeDesc=" + this.getFeeDesc() + ", feeRemark=" + this.getFeeRemark() + ", divideDelayDay=" + this.getDivideDelayDay() + ", subjectId=" + this.getSubjectId() + ", type=" + this.getType() + ", formId=" + this.getFormId() + ", expertForm=" + this.getExpertForm() + ", expertShow=" + this.getExpertShow() + ", expertCode=" + this.getExpertCode() + ", expertContractEnabled=" + this.getExpertContractEnabled() + ", expertInvoiceEnabled=" + this.getExpertInvoiceEnabled() + ", blacklistTag=" + this.getBlacklistTag() + ", startTime=" + this.getStartTime() + ", endTime=" + this.getEndTime() + ", regPayStartTime=" + this.getRegPayStartTime() + ", regPayEndTime=" + this.getRegPayEndTime() + ", needAudit=" + this.getNeedAudit() + ", liveAudit=" + this.getLiveAudit() + ", registrationLimit=" + this.getRegistrationLimit() + ", validDays=" + this.getValidDays() + ", canCancel=" + this.getCanCancel() + ", canMultiRegister=" + this.getCanMultiRegister() + ", canImportRegister=" + this.getCanImportRegister() + ", canSelfRegister=" + this.getCanSelfRegister() + ", canCompanyRegister=" + this.getCanCompanyRegister() + ", companyAuditRequired=" + this.getCompanyAuditRequired() + ", payAfterAudit=" + this.getPayAfterAudit() + ", canCodeBuy=" + this.getCanCodeBuy() + ", openDiscount=" + this.getOpenDiscount() + ", openOfferDiscount=" + this.getOpenOfferDiscount() + ", groupDiscountEnable=" + this.getGroupDiscountEnable() + ", groupDiscountNum=" + this.getGroupDiscountNum() + ", groupDiscount=" + this.getGroupDiscount() + ", groupPreferType=" + this.getGroupPreferType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", certId=" + this.getCertId() + ", needSignCredit=" + this.getNeedSignCredit() + ", certAwardCondition=" + this.getCertAwardCondition() + ", addFeeRequired=" + this.getAddFeeRequired() + ", multiRegisterLimit=" + this.getMultiRegisterLimit() + ", needCertId=" + this.getNeedCertId() + ", examId=" + this.getExamId() + ", activityType=" + this.getActivityType() + ", auditStatus=" + this.getAuditStatus() + ", pointRuleId=" + this.getPointRuleId() + ", certName=" + this.getCertName() + ", needCertName=" + this.getNeedCertName() + ")";
    }
}
