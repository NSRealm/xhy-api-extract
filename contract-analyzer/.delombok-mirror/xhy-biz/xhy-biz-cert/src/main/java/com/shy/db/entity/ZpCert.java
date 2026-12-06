package com.shy.db.entity;

import com.shy.common.dto.TenantShIdBody;
import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Table(name = "`zp_cert`")
public class ZpCert implements Serializable, TenantShIdBody {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @NotNull(groups = Valid.Update.class, message = "id can\'t be null!")
    private Integer id;
    @Column(name = "`sh_id`")
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    private Integer shId;
    @Column(name = "`form_id`")
    private Long formId;
    @Column(name = "`cert_name`")
    @NotBlank(groups = Valid.Create.class, message = "certName can\'t be blank!")
    private String certName;
    @Column(name = "`cert_fee`")
    private BigDecimal certFee;
    /**
     * 证书类型  1企业证书 2人员证书
     */
    @Column(name = "`type`")
    private Integer type;
    @Column(name = "is_only_one")
    private Boolean isOnlyOne;
    /**
     * 是否展示在官网名录
     */
    @Column(name = "directory_show")
    private Boolean directoryShow;
    /**
     * 是否对外可查：官网/小程序证书查询的总开关。关闭后该模板不出现在查询入口，也不返回其证书记录；
     * 只影响"能不能查"，不影响「是否展示在名录」与已配的查询字段
     */
    @Column(name = "search_show")
    private Boolean searchShow;
    @Column(name = "expired_notice")
    private Boolean expiredNotice;
    @Column(name = "notice_rule_day")
    private Integer noticeRuleDay;
    @Column(name = "apply_enable")
    private Boolean applyEnable;
    @Column(name = "template_id")
    private Integer templateId;
    /**
     * 是否开启多模板证书
     */
    @Column(name = "multi_template")
    private Boolean multiTemplate;
    /**
     * 模板类型 1 自定义 2 证书等级
     */
    @Column(name = "multi_type")
    private Integer multiType;
    @Column(name = "default_page_id")
    private Integer defaultPageId;
    @Column(name = "classification_id")
    private Integer classificationId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    /**
     * 有效期限/日
     */
    @Column(name = "`valid_period`")
    private Integer validPeriod;
    /**
     * 是否过期后临时有效
     */
    @Column(name = "`temporary_valid`")
    private Boolean temporaryValid;
    @Transient
    private List<ZpCertPage> pages;
    @Transient
    private List<XhyCertAudit> auditInfos;
    @Transient
    private String text;
    @Transient
    private String defaultPageName;
    @Transient
    private Integer multPageIds;

    public ZpCert() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public String getCertName() {
        return this.certName;
    }

    public BigDecimal getCertFee() {
        return this.certFee;
    }

    /**
     * 证书类型  1企业证书 2人员证书
     */
    public Integer getType() {
        return this.type;
    }

    public Boolean getIsOnlyOne() {
        return this.isOnlyOne;
    }

    /**
     * 是否展示在官网名录
     */
    public Boolean getDirectoryShow() {
        return this.directoryShow;
    }

    /**
     * 是否对外可查：官网/小程序证书查询的总开关。关闭后该模板不出现在查询入口，也不返回其证书记录；
     * 只影响"能不能查"，不影响「是否展示在名录」与已配的查询字段
     */
    public Boolean getSearchShow() {
        return this.searchShow;
    }

    public Boolean getExpiredNotice() {
        return this.expiredNotice;
    }

    public Integer getNoticeRuleDay() {
        return this.noticeRuleDay;
    }

    public Boolean getApplyEnable() {
        return this.applyEnable;
    }

    public Integer getTemplateId() {
        return this.templateId;
    }

    /**
     * 是否开启多模板证书
     */
    public Boolean getMultiTemplate() {
        return this.multiTemplate;
    }

    /**
     * 模板类型 1 自定义 2 证书等级
     */
    public Integer getMultiType() {
        return this.multiType;
    }

    public Integer getDefaultPageId() {
        return this.defaultPageId;
    }

    public Integer getClassificationId() {
        return this.classificationId;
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

    /**
     * 有效期限/日
     */
    public Integer getValidPeriod() {
        return this.validPeriod;
    }

    /**
     * 是否过期后临时有效
     */
    public Boolean getTemporaryValid() {
        return this.temporaryValid;
    }

    public List<ZpCertPage> getPages() {
        return this.pages;
    }

    public List<XhyCertAudit> getAuditInfos() {
        return this.auditInfos;
    }

    public String getText() {
        return this.text;
    }

    public String getDefaultPageName() {
        return this.defaultPageName;
    }

    public Integer getMultPageIds() {
        return this.multPageIds;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCertFee(final BigDecimal certFee) {
        this.certFee = certFee;
    }

    /**
     * 证书类型  1企业证书 2人员证书
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    public void setIsOnlyOne(final Boolean isOnlyOne) {
        this.isOnlyOne = isOnlyOne;
    }

    /**
     * 是否展示在官网名录
     */
    public void setDirectoryShow(final Boolean directoryShow) {
        this.directoryShow = directoryShow;
    }

    /**
     * 是否对外可查：官网/小程序证书查询的总开关。关闭后该模板不出现在查询入口，也不返回其证书记录；
     * 只影响"能不能查"，不影响「是否展示在名录」与已配的查询字段
     */
    public void setSearchShow(final Boolean searchShow) {
        this.searchShow = searchShow;
    }

    public void setExpiredNotice(final Boolean expiredNotice) {
        this.expiredNotice = expiredNotice;
    }

    public void setNoticeRuleDay(final Integer noticeRuleDay) {
        this.noticeRuleDay = noticeRuleDay;
    }

    public void setApplyEnable(final Boolean applyEnable) {
        this.applyEnable = applyEnable;
    }

    public void setTemplateId(final Integer templateId) {
        this.templateId = templateId;
    }

    /**
     * 是否开启多模板证书
     */
    public void setMultiTemplate(final Boolean multiTemplate) {
        this.multiTemplate = multiTemplate;
    }

    /**
     * 模板类型 1 自定义 2 证书等级
     */
    public void setMultiType(final Integer multiType) {
        this.multiType = multiType;
    }

    public void setDefaultPageId(final Integer defaultPageId) {
        this.defaultPageId = defaultPageId;
    }

    public void setClassificationId(final Integer classificationId) {
        this.classificationId = classificationId;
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

    /**
     * 有效期限/日
     */
    public void setValidPeriod(final Integer validPeriod) {
        this.validPeriod = validPeriod;
    }

    /**
     * 是否过期后临时有效
     */
    public void setTemporaryValid(final Boolean temporaryValid) {
        this.temporaryValid = temporaryValid;
    }

    public void setPages(final List<ZpCertPage> pages) {
        this.pages = pages;
    }

    public void setAuditInfos(final List<XhyCertAudit> auditInfos) {
        this.auditInfos = auditInfos;
    }

    public void setText(final String text) {
        this.text = text;
    }

    public void setDefaultPageName(final String defaultPageName) {
        this.defaultPageName = defaultPageName;
    }

    public void setMultPageIds(final Integer multPageIds) {
        this.multPageIds = multPageIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpCert)) return false;
        final ZpCert other = (ZpCert) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$isOnlyOne = this.getIsOnlyOne();
        final Object other$isOnlyOne = other.getIsOnlyOne();
        if (this$isOnlyOne == null ? other$isOnlyOne != null : !this$isOnlyOne.equals(other$isOnlyOne)) return false;
        final Object this$directoryShow = this.getDirectoryShow();
        final Object other$directoryShow = other.getDirectoryShow();
        if (this$directoryShow == null ? other$directoryShow != null : !this$directoryShow.equals(other$directoryShow)) return false;
        final Object this$searchShow = this.getSearchShow();
        final Object other$searchShow = other.getSearchShow();
        if (this$searchShow == null ? other$searchShow != null : !this$searchShow.equals(other$searchShow)) return false;
        final Object this$expiredNotice = this.getExpiredNotice();
        final Object other$expiredNotice = other.getExpiredNotice();
        if (this$expiredNotice == null ? other$expiredNotice != null : !this$expiredNotice.equals(other$expiredNotice)) return false;
        final Object this$noticeRuleDay = this.getNoticeRuleDay();
        final Object other$noticeRuleDay = other.getNoticeRuleDay();
        if (this$noticeRuleDay == null ? other$noticeRuleDay != null : !this$noticeRuleDay.equals(other$noticeRuleDay)) return false;
        final Object this$applyEnable = this.getApplyEnable();
        final Object other$applyEnable = other.getApplyEnable();
        if (this$applyEnable == null ? other$applyEnable != null : !this$applyEnable.equals(other$applyEnable)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$multiTemplate = this.getMultiTemplate();
        final Object other$multiTemplate = other.getMultiTemplate();
        if (this$multiTemplate == null ? other$multiTemplate != null : !this$multiTemplate.equals(other$multiTemplate)) return false;
        final Object this$multiType = this.getMultiType();
        final Object other$multiType = other.getMultiType();
        if (this$multiType == null ? other$multiType != null : !this$multiType.equals(other$multiType)) return false;
        final Object this$defaultPageId = this.getDefaultPageId();
        final Object other$defaultPageId = other.getDefaultPageId();
        if (this$defaultPageId == null ? other$defaultPageId != null : !this$defaultPageId.equals(other$defaultPageId)) return false;
        final Object this$classificationId = this.getClassificationId();
        final Object other$classificationId = other.getClassificationId();
        if (this$classificationId == null ? other$classificationId != null : !this$classificationId.equals(other$classificationId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$validPeriod = this.getValidPeriod();
        final Object other$validPeriod = other.getValidPeriod();
        if (this$validPeriod == null ? other$validPeriod != null : !this$validPeriod.equals(other$validPeriod)) return false;
        final Object this$temporaryValid = this.getTemporaryValid();
        final Object other$temporaryValid = other.getTemporaryValid();
        if (this$temporaryValid == null ? other$temporaryValid != null : !this$temporaryValid.equals(other$temporaryValid)) return false;
        final Object this$multPageIds = this.getMultPageIds();
        final Object other$multPageIds = other.getMultPageIds();
        if (this$multPageIds == null ? other$multPageIds != null : !this$multPageIds.equals(other$multPageIds)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$certFee = this.getCertFee();
        final Object other$certFee = other.getCertFee();
        if (this$certFee == null ? other$certFee != null : !this$certFee.equals(other$certFee)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$pages = this.getPages();
        final Object other$pages = other.getPages();
        if (this$pages == null ? other$pages != null : !this$pages.equals(other$pages)) return false;
        final Object this$auditInfos = this.getAuditInfos();
        final Object other$auditInfos = other.getAuditInfos();
        if (this$auditInfos == null ? other$auditInfos != null : !this$auditInfos.equals(other$auditInfos)) return false;
        final Object this$text = this.getText();
        final Object other$text = other.getText();
        if (this$text == null ? other$text != null : !this$text.equals(other$text)) return false;
        final Object this$defaultPageName = this.getDefaultPageName();
        final Object other$defaultPageName = other.getDefaultPageName();
        if (this$defaultPageName == null ? other$defaultPageName != null : !this$defaultPageName.equals(other$defaultPageName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpCert;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $isOnlyOne = this.getIsOnlyOne();
        result = result * PRIME + ($isOnlyOne == null ? 43 : $isOnlyOne.hashCode());
        final Object $directoryShow = this.getDirectoryShow();
        result = result * PRIME + ($directoryShow == null ? 43 : $directoryShow.hashCode());
        final Object $searchShow = this.getSearchShow();
        result = result * PRIME + ($searchShow == null ? 43 : $searchShow.hashCode());
        final Object $expiredNotice = this.getExpiredNotice();
        result = result * PRIME + ($expiredNotice == null ? 43 : $expiredNotice.hashCode());
        final Object $noticeRuleDay = this.getNoticeRuleDay();
        result = result * PRIME + ($noticeRuleDay == null ? 43 : $noticeRuleDay.hashCode());
        final Object $applyEnable = this.getApplyEnable();
        result = result * PRIME + ($applyEnable == null ? 43 : $applyEnable.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $multiTemplate = this.getMultiTemplate();
        result = result * PRIME + ($multiTemplate == null ? 43 : $multiTemplate.hashCode());
        final Object $multiType = this.getMultiType();
        result = result * PRIME + ($multiType == null ? 43 : $multiType.hashCode());
        final Object $defaultPageId = this.getDefaultPageId();
        result = result * PRIME + ($defaultPageId == null ? 43 : $defaultPageId.hashCode());
        final Object $classificationId = this.getClassificationId();
        result = result * PRIME + ($classificationId == null ? 43 : $classificationId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $validPeriod = this.getValidPeriod();
        result = result * PRIME + ($validPeriod == null ? 43 : $validPeriod.hashCode());
        final Object $temporaryValid = this.getTemporaryValid();
        result = result * PRIME + ($temporaryValid == null ? 43 : $temporaryValid.hashCode());
        final Object $multPageIds = this.getMultPageIds();
        result = result * PRIME + ($multPageIds == null ? 43 : $multPageIds.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $certFee = this.getCertFee();
        result = result * PRIME + ($certFee == null ? 43 : $certFee.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $pages = this.getPages();
        result = result * PRIME + ($pages == null ? 43 : $pages.hashCode());
        final Object $auditInfos = this.getAuditInfos();
        result = result * PRIME + ($auditInfos == null ? 43 : $auditInfos.hashCode());
        final Object $text = this.getText();
        result = result * PRIME + ($text == null ? 43 : $text.hashCode());
        final Object $defaultPageName = this.getDefaultPageName();
        result = result * PRIME + ($defaultPageName == null ? 43 : $defaultPageName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpCert(id=" + this.getId() + ", shId=" + this.getShId() + ", formId=" + this.getFormId() + ", certName=" + this.getCertName() + ", certFee=" + this.getCertFee() + ", type=" + this.getType() + ", isOnlyOne=" + this.getIsOnlyOne() + ", directoryShow=" + this.getDirectoryShow() + ", searchShow=" + this.getSearchShow() + ", expiredNotice=" + this.getExpiredNotice() + ", noticeRuleDay=" + this.getNoticeRuleDay() + ", applyEnable=" + this.getApplyEnable() + ", templateId=" + this.getTemplateId() + ", multiTemplate=" + this.getMultiTemplate() + ", multiType=" + this.getMultiType() + ", defaultPageId=" + this.getDefaultPageId() + ", classificationId=" + this.getClassificationId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", validPeriod=" + this.getValidPeriod() + ", temporaryValid=" + this.getTemporaryValid() + ", pages=" + this.getPages() + ", auditInfos=" + this.getAuditInfos() + ", text=" + this.getText() + ", defaultPageName=" + this.getDefaultPageName() + ", multPageIds=" + this.getMultPageIds() + ")";
    }
}
