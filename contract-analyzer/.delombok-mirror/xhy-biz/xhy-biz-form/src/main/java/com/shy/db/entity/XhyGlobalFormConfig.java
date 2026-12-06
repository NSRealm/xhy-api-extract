package com.shy.db.entity;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.SubjectEnum;
import javax.persistence.*;
import java.io.Serializable;
import java.util.Arrays;
import java.util.Date;
import static com.shy.common.enums.SubjectEnum.PERSON_FIELD_FORM;

@Table(name = "`xhy_global_form_config`")
public class XhyGlobalFormConfig implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    /**
     * 会员字段池表单id
     */
    @Column(name = "`member_pool`")
    private Long memberPool;
    /**
     * 用户字段池表单id
     */
    @Column(name = "`user_pool`")
    private Long userPool;
    /**
     * 单位字段池表单id
     */
    @Column(name = "`company_pool`")
    private Long companyPool;
    /**
     * 会员任职表单
     */
    @Column(name = "`offer_form`")
    private Long offerForm;
    /**
     * 单位会员表单id
     */
    @Column(name = "`company_member_form`")
    private Long companyMemberForm;
    /**
     * 个人会员表单id
     */
    @Column(name = "`personal_member_form`")
    private Long personalMemberForm;
    /**
     * 用户表单id
     */
    @Column(name = "`user_form`")
    private Long userForm;
    /**
     * 单位表单id
     */
    @Column(name = "`company_form`")
    private Long companyForm;
    /**
     * 单位会员表单id
     */
    @Column(name = "`member_form`")
    private Long memberForm;
    /**
     * 代表人表单id，已弃用
     */
    @Column(name = "`delegate_form`")
    private Long delegateForm;
    /**
     * 联系人表单id，已弃用
     */
    @Column(name = "`contact_form`")
    private Long contactForm;
    /**
     * 专家表单id
     */
    @Column(name = "`expert_form`")
    private Long expertForm;
    /**
     * 产品库字段表单id
     */
    @Column(name = "`product_form`")
    private Long productForm;
    /**
     * 入驻申请表单
     */
    @Column(name = "`settle_apply_form`")
    private Long settleApplyForm;
    /**
     * 完善信息表单
     */
    @Column(name = "`user_basic_info_form`")
    private Long userBasicInfoForm;
    /**
     * 单位普票表单id
     */
    @Column(name = "`invoice_company_normal_form`")
    private Long invoiceCompanyNormalForm;
    /**
     * 单位专票表单id
     */
    @Column(name = "`invoice_company_special_form`")
    private Long invoiceCompanySpecialForm;
    /**
     * 个人普票表单id
     */
    @Column(name = "`invoice_person_normal_form`")
    private Long invoicePersonNormalForm;
    /**
     * 活动文档表单
     */
    @Column(name = "`activity_doc_form`")
    private Long activityDocForm;
    /**
     * 发票接收表单id
     */
    @Column(name = "`invoice_receiver_form`")
    private Long invoiceReceiverForm;
    /**
     * 报名默认表单
     */
    @Column(name = "`default_sign_form`")
    private Long defaultSignForm;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    /**
     * 兼容小程序3.2.3
     * @return 专家申请表单id
     */
    public Long getExpertApplyForm() {
        return expertForm;
    }

    public Long subjectPoolForm(SubjectEnum subjectEnum) {
        switch (subjectEnum) {
        case PERSON_FIELD_FORM: 
        case CONTACT_FIELD_FORM: 
            return this.getUserPool();
        case MEMBER_FIELD_FORM: 
        case MEMBER_OFFER_FORM: 
            return this.getMemberPool();
        case COMPANY_FIELD_FORM: 
            return this.getCompanyPool();
        case EXPERT_FIELD_FORM: 
            return this.getExpertForm();
        case PRODUCT_LIB: 
            return this.getProductForm();
        default: 
            throw new UnsupportedOperationException("不支持的表单类型！");
        }
    }

    public Long refForm(Integer flag) {
        switch (flag) {
        case 4: 
        case 5: 
        case 24: 
            return this.getMemberPool();
        case 25: 
            return this.getCompanyPool();
        case 26: 
        case 27: 
            return this.getUserPool();
        default: 
            throw new UnsupportedOperationException("不支持的表单类型！");
        }
    }

    private SubjectEnum invoiceSubject(Long formId) {
        if (formId.equals(this.invoiceCompanyNormalForm)) {
            return SubjectEnum.INVOICE_COMPANY_NORMAL;
        } else if (formId.equals(this.invoiceReceiverForm)) {
            return SubjectEnum.INVOICE_RECEIVER;
        } else if (formId.equals(this.invoiceCompanySpecialForm)) {
            return SubjectEnum.INVOICE_COMPANY_SPECIAL;
        } else if (formId.equals(this.invoicePersonNormalForm)) {
            return SubjectEnum.INVOICE_PERSON_NORMAL;
        }
        return null;
    }

    public SubjectEnum poolType(Long formId, boolean throwException) {
        if (formId.equals(this.userPool)) {
            return PERSON_FIELD_FORM;
        } else if (formId.equals(this.memberPool)) {
            return SubjectEnum.MEMBER_FIELD_FORM;
        } else if (formId.equals(this.companyPool)) {
            return SubjectEnum.COMPANY_FIELD_FORM;
        } else if (formId.equals(this.expertForm)) {
            return SubjectEnum.EXPERT_FIELD_FORM;
        } else if (this.productForm != null && formId.equals(this.productForm)) {
            return SubjectEnum.PRODUCT_LIB;
        }
        SubjectEnum invoiceCompanyNormal = invoiceSubject(formId);
        if (invoiceCompanyNormal != null) return invoiceCompanyNormal;
        if (throwException) {
            throw new ValidateException("暂不支持该类型！");
        }
        return null;
    }

    public Long subjectPoolForm(Long formId) {
        if (this.userForm.equals(formId)) {
            return this.userPool;
        } else if (formId.equals(this.memberForm)) {
            return this.memberPool;
        } else if (formId.equals(this.companyForm)) {
            return this.companyPool;
        } else if (formId.equals(this.expertForm)) {
            return this.expertForm;
        } else if (formId.equals(this.productForm)) {
            return this.productForm;
        }
        return formId;
    }

    public Long memberForm(Integer memberType) {
        return memberType == 1 ? personalMemberForm : companyMemberForm;
    }

    public boolean inPoolField(Long formId) {
        return Arrays.asList(memberPool, userPool, companyPool).contains(formId);
    }

    public XhyGlobalFormConfig() {
    }

    public Integer getId() {
        return this.id;
    }

    /**
     * 会员字段池表单id
     */
    public Long getMemberPool() {
        return this.memberPool;
    }

    /**
     * 用户字段池表单id
     */
    public Long getUserPool() {
        return this.userPool;
    }

    /**
     * 单位字段池表单id
     */
    public Long getCompanyPool() {
        return this.companyPool;
    }

    /**
     * 会员任职表单
     */
    public Long getOfferForm() {
        return this.offerForm;
    }

    /**
     * 单位会员表单id
     */
    public Long getCompanyMemberForm() {
        return this.companyMemberForm;
    }

    /**
     * 个人会员表单id
     */
    public Long getPersonalMemberForm() {
        return this.personalMemberForm;
    }

    /**
     * 用户表单id
     */
    public Long getUserForm() {
        return this.userForm;
    }

    /**
     * 单位表单id
     */
    public Long getCompanyForm() {
        return this.companyForm;
    }

    /**
     * 单位会员表单id
     */
    public Long getMemberForm() {
        return this.memberForm;
    }

    /**
     * 代表人表单id，已弃用
     */
    public Long getDelegateForm() {
        return this.delegateForm;
    }

    /**
     * 联系人表单id，已弃用
     */
    public Long getContactForm() {
        return this.contactForm;
    }

    /**
     * 专家表单id
     */
    public Long getExpertForm() {
        return this.expertForm;
    }

    /**
     * 产品库字段表单id
     */
    public Long getProductForm() {
        return this.productForm;
    }

    /**
     * 入驻申请表单
     */
    public Long getSettleApplyForm() {
        return this.settleApplyForm;
    }

    /**
     * 完善信息表单
     */
    public Long getUserBasicInfoForm() {
        return this.userBasicInfoForm;
    }

    /**
     * 单位普票表单id
     */
    public Long getInvoiceCompanyNormalForm() {
        return this.invoiceCompanyNormalForm;
    }

    /**
     * 单位专票表单id
     */
    public Long getInvoiceCompanySpecialForm() {
        return this.invoiceCompanySpecialForm;
    }

    /**
     * 个人普票表单id
     */
    public Long getInvoicePersonNormalForm() {
        return this.invoicePersonNormalForm;
    }

    /**
     * 活动文档表单
     */
    public Long getActivityDocForm() {
        return this.activityDocForm;
    }

    /**
     * 发票接收表单id
     */
    public Long getInvoiceReceiverForm() {
        return this.invoiceReceiverForm;
    }

    /**
     * 报名默认表单
     */
    public Long getDefaultSignForm() {
        return this.defaultSignForm;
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

    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 会员字段池表单id
     */
    public void setMemberPool(final Long memberPool) {
        this.memberPool = memberPool;
    }

    /**
     * 用户字段池表单id
     */
    public void setUserPool(final Long userPool) {
        this.userPool = userPool;
    }

    /**
     * 单位字段池表单id
     */
    public void setCompanyPool(final Long companyPool) {
        this.companyPool = companyPool;
    }

    /**
     * 会员任职表单
     */
    public void setOfferForm(final Long offerForm) {
        this.offerForm = offerForm;
    }

    /**
     * 单位会员表单id
     */
    public void setCompanyMemberForm(final Long companyMemberForm) {
        this.companyMemberForm = companyMemberForm;
    }

    /**
     * 个人会员表单id
     */
    public void setPersonalMemberForm(final Long personalMemberForm) {
        this.personalMemberForm = personalMemberForm;
    }

    /**
     * 用户表单id
     */
    public void setUserForm(final Long userForm) {
        this.userForm = userForm;
    }

    /**
     * 单位表单id
     */
    public void setCompanyForm(final Long companyForm) {
        this.companyForm = companyForm;
    }

    /**
     * 单位会员表单id
     */
    public void setMemberForm(final Long memberForm) {
        this.memberForm = memberForm;
    }

    /**
     * 代表人表单id，已弃用
     */
    public void setDelegateForm(final Long delegateForm) {
        this.delegateForm = delegateForm;
    }

    /**
     * 联系人表单id，已弃用
     */
    public void setContactForm(final Long contactForm) {
        this.contactForm = contactForm;
    }

    /**
     * 专家表单id
     */
    public void setExpertForm(final Long expertForm) {
        this.expertForm = expertForm;
    }

    /**
     * 产品库字段表单id
     */
    public void setProductForm(final Long productForm) {
        this.productForm = productForm;
    }

    /**
     * 入驻申请表单
     */
    public void setSettleApplyForm(final Long settleApplyForm) {
        this.settleApplyForm = settleApplyForm;
    }

    /**
     * 完善信息表单
     */
    public void setUserBasicInfoForm(final Long userBasicInfoForm) {
        this.userBasicInfoForm = userBasicInfoForm;
    }

    /**
     * 单位普票表单id
     */
    public void setInvoiceCompanyNormalForm(final Long invoiceCompanyNormalForm) {
        this.invoiceCompanyNormalForm = invoiceCompanyNormalForm;
    }

    /**
     * 单位专票表单id
     */
    public void setInvoiceCompanySpecialForm(final Long invoiceCompanySpecialForm) {
        this.invoiceCompanySpecialForm = invoiceCompanySpecialForm;
    }

    /**
     * 个人普票表单id
     */
    public void setInvoicePersonNormalForm(final Long invoicePersonNormalForm) {
        this.invoicePersonNormalForm = invoicePersonNormalForm;
    }

    /**
     * 活动文档表单
     */
    public void setActivityDocForm(final Long activityDocForm) {
        this.activityDocForm = activityDocForm;
    }

    /**
     * 发票接收表单id
     */
    public void setInvoiceReceiverForm(final Long invoiceReceiverForm) {
        this.invoiceReceiverForm = invoiceReceiverForm;
    }

    /**
     * 报名默认表单
     */
    public void setDefaultSignForm(final Long defaultSignForm) {
        this.defaultSignForm = defaultSignForm;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyGlobalFormConfig)) return false;
        final XhyGlobalFormConfig other = (XhyGlobalFormConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$memberPool = this.getMemberPool();
        final Object other$memberPool = other.getMemberPool();
        if (this$memberPool == null ? other$memberPool != null : !this$memberPool.equals(other$memberPool)) return false;
        final Object this$userPool = this.getUserPool();
        final Object other$userPool = other.getUserPool();
        if (this$userPool == null ? other$userPool != null : !this$userPool.equals(other$userPool)) return false;
        final Object this$companyPool = this.getCompanyPool();
        final Object other$companyPool = other.getCompanyPool();
        if (this$companyPool == null ? other$companyPool != null : !this$companyPool.equals(other$companyPool)) return false;
        final Object this$offerForm = this.getOfferForm();
        final Object other$offerForm = other.getOfferForm();
        if (this$offerForm == null ? other$offerForm != null : !this$offerForm.equals(other$offerForm)) return false;
        final Object this$companyMemberForm = this.getCompanyMemberForm();
        final Object other$companyMemberForm = other.getCompanyMemberForm();
        if (this$companyMemberForm == null ? other$companyMemberForm != null : !this$companyMemberForm.equals(other$companyMemberForm)) return false;
        final Object this$personalMemberForm = this.getPersonalMemberForm();
        final Object other$personalMemberForm = other.getPersonalMemberForm();
        if (this$personalMemberForm == null ? other$personalMemberForm != null : !this$personalMemberForm.equals(other$personalMemberForm)) return false;
        final Object this$userForm = this.getUserForm();
        final Object other$userForm = other.getUserForm();
        if (this$userForm == null ? other$userForm != null : !this$userForm.equals(other$userForm)) return false;
        final Object this$companyForm = this.getCompanyForm();
        final Object other$companyForm = other.getCompanyForm();
        if (this$companyForm == null ? other$companyForm != null : !this$companyForm.equals(other$companyForm)) return false;
        final Object this$memberForm = this.getMemberForm();
        final Object other$memberForm = other.getMemberForm();
        if (this$memberForm == null ? other$memberForm != null : !this$memberForm.equals(other$memberForm)) return false;
        final Object this$delegateForm = this.getDelegateForm();
        final Object other$delegateForm = other.getDelegateForm();
        if (this$delegateForm == null ? other$delegateForm != null : !this$delegateForm.equals(other$delegateForm)) return false;
        final Object this$contactForm = this.getContactForm();
        final Object other$contactForm = other.getContactForm();
        if (this$contactForm == null ? other$contactForm != null : !this$contactForm.equals(other$contactForm)) return false;
        final Object this$expertForm = this.getExpertForm();
        final Object other$expertForm = other.getExpertForm();
        if (this$expertForm == null ? other$expertForm != null : !this$expertForm.equals(other$expertForm)) return false;
        final Object this$productForm = this.getProductForm();
        final Object other$productForm = other.getProductForm();
        if (this$productForm == null ? other$productForm != null : !this$productForm.equals(other$productForm)) return false;
        final Object this$settleApplyForm = this.getSettleApplyForm();
        final Object other$settleApplyForm = other.getSettleApplyForm();
        if (this$settleApplyForm == null ? other$settleApplyForm != null : !this$settleApplyForm.equals(other$settleApplyForm)) return false;
        final Object this$userBasicInfoForm = this.getUserBasicInfoForm();
        final Object other$userBasicInfoForm = other.getUserBasicInfoForm();
        if (this$userBasicInfoForm == null ? other$userBasicInfoForm != null : !this$userBasicInfoForm.equals(other$userBasicInfoForm)) return false;
        final Object this$invoiceCompanyNormalForm = this.getInvoiceCompanyNormalForm();
        final Object other$invoiceCompanyNormalForm = other.getInvoiceCompanyNormalForm();
        if (this$invoiceCompanyNormalForm == null ? other$invoiceCompanyNormalForm != null : !this$invoiceCompanyNormalForm.equals(other$invoiceCompanyNormalForm)) return false;
        final Object this$invoiceCompanySpecialForm = this.getInvoiceCompanySpecialForm();
        final Object other$invoiceCompanySpecialForm = other.getInvoiceCompanySpecialForm();
        if (this$invoiceCompanySpecialForm == null ? other$invoiceCompanySpecialForm != null : !this$invoiceCompanySpecialForm.equals(other$invoiceCompanySpecialForm)) return false;
        final Object this$invoicePersonNormalForm = this.getInvoicePersonNormalForm();
        final Object other$invoicePersonNormalForm = other.getInvoicePersonNormalForm();
        if (this$invoicePersonNormalForm == null ? other$invoicePersonNormalForm != null : !this$invoicePersonNormalForm.equals(other$invoicePersonNormalForm)) return false;
        final Object this$activityDocForm = this.getActivityDocForm();
        final Object other$activityDocForm = other.getActivityDocForm();
        if (this$activityDocForm == null ? other$activityDocForm != null : !this$activityDocForm.equals(other$activityDocForm)) return false;
        final Object this$invoiceReceiverForm = this.getInvoiceReceiverForm();
        final Object other$invoiceReceiverForm = other.getInvoiceReceiverForm();
        if (this$invoiceReceiverForm == null ? other$invoiceReceiverForm != null : !this$invoiceReceiverForm.equals(other$invoiceReceiverForm)) return false;
        final Object this$defaultSignForm = this.getDefaultSignForm();
        final Object other$defaultSignForm = other.getDefaultSignForm();
        if (this$defaultSignForm == null ? other$defaultSignForm != null : !this$defaultSignForm.equals(other$defaultSignForm)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyGlobalFormConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $memberPool = this.getMemberPool();
        result = result * PRIME + ($memberPool == null ? 43 : $memberPool.hashCode());
        final Object $userPool = this.getUserPool();
        result = result * PRIME + ($userPool == null ? 43 : $userPool.hashCode());
        final Object $companyPool = this.getCompanyPool();
        result = result * PRIME + ($companyPool == null ? 43 : $companyPool.hashCode());
        final Object $offerForm = this.getOfferForm();
        result = result * PRIME + ($offerForm == null ? 43 : $offerForm.hashCode());
        final Object $companyMemberForm = this.getCompanyMemberForm();
        result = result * PRIME + ($companyMemberForm == null ? 43 : $companyMemberForm.hashCode());
        final Object $personalMemberForm = this.getPersonalMemberForm();
        result = result * PRIME + ($personalMemberForm == null ? 43 : $personalMemberForm.hashCode());
        final Object $userForm = this.getUserForm();
        result = result * PRIME + ($userForm == null ? 43 : $userForm.hashCode());
        final Object $companyForm = this.getCompanyForm();
        result = result * PRIME + ($companyForm == null ? 43 : $companyForm.hashCode());
        final Object $memberForm = this.getMemberForm();
        result = result * PRIME + ($memberForm == null ? 43 : $memberForm.hashCode());
        final Object $delegateForm = this.getDelegateForm();
        result = result * PRIME + ($delegateForm == null ? 43 : $delegateForm.hashCode());
        final Object $contactForm = this.getContactForm();
        result = result * PRIME + ($contactForm == null ? 43 : $contactForm.hashCode());
        final Object $expertForm = this.getExpertForm();
        result = result * PRIME + ($expertForm == null ? 43 : $expertForm.hashCode());
        final Object $productForm = this.getProductForm();
        result = result * PRIME + ($productForm == null ? 43 : $productForm.hashCode());
        final Object $settleApplyForm = this.getSettleApplyForm();
        result = result * PRIME + ($settleApplyForm == null ? 43 : $settleApplyForm.hashCode());
        final Object $userBasicInfoForm = this.getUserBasicInfoForm();
        result = result * PRIME + ($userBasicInfoForm == null ? 43 : $userBasicInfoForm.hashCode());
        final Object $invoiceCompanyNormalForm = this.getInvoiceCompanyNormalForm();
        result = result * PRIME + ($invoiceCompanyNormalForm == null ? 43 : $invoiceCompanyNormalForm.hashCode());
        final Object $invoiceCompanySpecialForm = this.getInvoiceCompanySpecialForm();
        result = result * PRIME + ($invoiceCompanySpecialForm == null ? 43 : $invoiceCompanySpecialForm.hashCode());
        final Object $invoicePersonNormalForm = this.getInvoicePersonNormalForm();
        result = result * PRIME + ($invoicePersonNormalForm == null ? 43 : $invoicePersonNormalForm.hashCode());
        final Object $activityDocForm = this.getActivityDocForm();
        result = result * PRIME + ($activityDocForm == null ? 43 : $activityDocForm.hashCode());
        final Object $invoiceReceiverForm = this.getInvoiceReceiverForm();
        result = result * PRIME + ($invoiceReceiverForm == null ? 43 : $invoiceReceiverForm.hashCode());
        final Object $defaultSignForm = this.getDefaultSignForm();
        result = result * PRIME + ($defaultSignForm == null ? 43 : $defaultSignForm.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyGlobalFormConfig(id=" + this.getId() + ", memberPool=" + this.getMemberPool() + ", userPool=" + this.getUserPool() + ", companyPool=" + this.getCompanyPool() + ", offerForm=" + this.getOfferForm() + ", companyMemberForm=" + this.getCompanyMemberForm() + ", personalMemberForm=" + this.getPersonalMemberForm() + ", userForm=" + this.getUserForm() + ", companyForm=" + this.getCompanyForm() + ", memberForm=" + this.getMemberForm() + ", delegateForm=" + this.getDelegateForm() + ", contactForm=" + this.getContactForm() + ", expertForm=" + this.getExpertForm() + ", productForm=" + this.getProductForm() + ", settleApplyForm=" + this.getSettleApplyForm() + ", userBasicInfoForm=" + this.getUserBasicInfoForm() + ", invoiceCompanyNormalForm=" + this.getInvoiceCompanyNormalForm() + ", invoiceCompanySpecialForm=" + this.getInvoiceCompanySpecialForm() + ", invoicePersonNormalForm=" + this.getInvoicePersonNormalForm() + ", activityDocForm=" + this.getActivityDocForm() + ", invoiceReceiverForm=" + this.getInvoiceReceiverForm() + ", defaultSignForm=" + this.getDefaultSignForm() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
