package com.shy.db.entity;

import com.shy.common.util.Valid;
import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

@Table(name = "`xhy_cert_audit`")
public class XhyCertAudit implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @NotNull(groups = Valid.Create.class, message = "shId can\'t be null!")
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 证书模板ID
     */
    @NotNull(groups = Valid.Create.class, message = "certId can\'t be null!")
    @Column(name = "`cert_id`")
    private Integer certId;
    /**
     * 证书可添加/编辑字段
     */
    @Column(name = "`permit_ids`")
    private String permitIds;
    /**
     * 流程类型：1 添加证书  2 编辑证书
     */
    @NotNull(groups = Valid.Create.class, message = "type can\'t be null!")
    @Column(name = "`type`")
    private Integer type;
    /**
     * 附加字段表单
     */
    @Column(name = "`form_id`")
    private Long formId;
    /**
     * 流程模板ID
     */
    @NotNull(groups = Valid.Create.class, message = "processTemplateId can\'t be null!")
    @Column(name = "`process_template_id`")
    private Integer processTemplateId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Transient
    private String certName;
    @Transient
    private ZpCert cert;
    @Transient
    private String processTemplateName;
    @Transient
    private String formName;
    @Transient
    private Integer pointRule;

    public XhyCertAudit() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 证书模板ID
     */
    public Integer getCertId() {
        return this.certId;
    }

    /**
     * 证书可添加/编辑字段
     */
    public String getPermitIds() {
        return this.permitIds;
    }

    /**
     * 流程类型：1 添加证书  2 编辑证书
     */
    public Integer getType() {
        return this.type;
    }

    /**
     * 附加字段表单
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 流程模板ID
     */
    public Integer getProcessTemplateId() {
        return this.processTemplateId;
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

    public String getCertName() {
        return this.certName;
    }

    public ZpCert getCert() {
        return this.cert;
    }

    public String getProcessTemplateName() {
        return this.processTemplateName;
    }

    public String getFormName() {
        return this.formName;
    }

    public Integer getPointRule() {
        return this.pointRule;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 证书模板ID
     */
    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    /**
     * 证书可添加/编辑字段
     */
    public void setPermitIds(final String permitIds) {
        this.permitIds = permitIds;
    }

    /**
     * 流程类型：1 添加证书  2 编辑证书
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 附加字段表单
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 流程模板ID
     */
    public void setProcessTemplateId(final Integer processTemplateId) {
        this.processTemplateId = processTemplateId;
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

    public void setCertName(final String certName) {
        this.certName = certName;
    }

    public void setCert(final ZpCert cert) {
        this.cert = cert;
    }

    public void setProcessTemplateName(final String processTemplateName) {
        this.processTemplateName = processTemplateName;
    }

    public void setFormName(final String formName) {
        this.formName = formName;
    }

    public void setPointRule(final Integer pointRule) {
        this.pointRule = pointRule;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyCertAudit)) return false;
        final XhyCertAudit other = (XhyCertAudit) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$processTemplateId = this.getProcessTemplateId();
        final Object other$processTemplateId = other.getProcessTemplateId();
        if (this$processTemplateId == null ? other$processTemplateId != null : !this$processTemplateId.equals(other$processTemplateId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$pointRule = this.getPointRule();
        final Object other$pointRule = other.getPointRule();
        if (this$pointRule == null ? other$pointRule != null : !this$pointRule.equals(other$pointRule)) return false;
        final Object this$permitIds = this.getPermitIds();
        final Object other$permitIds = other.getPermitIds();
        if (this$permitIds == null ? other$permitIds != null : !this$permitIds.equals(other$permitIds)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$certName = this.getCertName();
        final Object other$certName = other.getCertName();
        if (this$certName == null ? other$certName != null : !this$certName.equals(other$certName)) return false;
        final Object this$cert = this.getCert();
        final Object other$cert = other.getCert();
        if (this$cert == null ? other$cert != null : !this$cert.equals(other$cert)) return false;
        final Object this$processTemplateName = this.getProcessTemplateName();
        final Object other$processTemplateName = other.getProcessTemplateName();
        if (this$processTemplateName == null ? other$processTemplateName != null : !this$processTemplateName.equals(other$processTemplateName)) return false;
        final Object this$formName = this.getFormName();
        final Object other$formName = other.getFormName();
        if (this$formName == null ? other$formName != null : !this$formName.equals(other$formName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyCertAudit;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $processTemplateId = this.getProcessTemplateId();
        result = result * PRIME + ($processTemplateId == null ? 43 : $processTemplateId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $pointRule = this.getPointRule();
        result = result * PRIME + ($pointRule == null ? 43 : $pointRule.hashCode());
        final Object $permitIds = this.getPermitIds();
        result = result * PRIME + ($permitIds == null ? 43 : $permitIds.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $certName = this.getCertName();
        result = result * PRIME + ($certName == null ? 43 : $certName.hashCode());
        final Object $cert = this.getCert();
        result = result * PRIME + ($cert == null ? 43 : $cert.hashCode());
        final Object $processTemplateName = this.getProcessTemplateName();
        result = result * PRIME + ($processTemplateName == null ? 43 : $processTemplateName.hashCode());
        final Object $formName = this.getFormName();
        result = result * PRIME + ($formName == null ? 43 : $formName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyCertAudit(id=" + this.getId() + ", shId=" + this.getShId() + ", certId=" + this.getCertId() + ", permitIds=" + this.getPermitIds() + ", type=" + this.getType() + ", formId=" + this.getFormId() + ", processTemplateId=" + this.getProcessTemplateId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", certName=" + this.getCertName() + ", cert=" + this.getCert() + ", processTemplateName=" + this.getProcessTemplateName() + ", formName=" + this.getFormName() + ", pointRule=" + this.getPointRule() + ")";
    }
}
