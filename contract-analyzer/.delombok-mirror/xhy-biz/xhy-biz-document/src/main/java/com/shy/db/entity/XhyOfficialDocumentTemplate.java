package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 公文-模板配置（协会自己维护，系统不做任何初始化插入；一个协会可多条，不设唯一键）。
 */
@Table(name = "`xhy_official_document_template`")
public class XhyOfficialDocumentTemplate implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 模板名称（配置页展示与保存必填）
     */
    @Column(name = "`name`")
    private String name;
    /**
     * 红头文字，如「XX协会文件」
     */
    @Column(name = "`head_text`")
    private String headText;
    /**
     * 落款机关默认名称：也是二期盖章定位落款的关键字兜底（sign_org 为空时用它）
     */
    @Column(name = "`org_name`")
    private String orgName;
    /**
     * 文号前缀默认值，如「川建监〔2026〕第」；建议文号按它分号段，非空强制
     */
    @Column(name = "`no_prefix`")
    private String noPrefix;
    /**
     * 文号后缀默认值
     */
    @Column(name = "`no_suffix`")
    private String noSuffix;
    /**
     * 序号补零位数（1~6）
     */
    @Column(name = "`no_length`")
    private Integer noLength;
    /**
     * 二期：该模板盖章用的爱签印章ID（选填）。空 = 该模板发出的公文不盖章（不做默认章兜底）。
     */
    @Column(name = "`asign_seal_id`")
    private String asignSealId;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    /**
     * 软删标记：模板允许删除，但被公文引用时禁止删
     */
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyOfficialDocumentTemplate() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 模板名称（配置页展示与保存必填）
     */
    public String getName() {
        return this.name;
    }

    /**
     * 红头文字，如「XX协会文件」
     */
    public String getHeadText() {
        return this.headText;
    }

    /**
     * 落款机关默认名称：也是二期盖章定位落款的关键字兜底（sign_org 为空时用它）
     */
    public String getOrgName() {
        return this.orgName;
    }

    /**
     * 文号前缀默认值，如「川建监〔2026〕第」；建议文号按它分号段，非空强制
     */
    public String getNoPrefix() {
        return this.noPrefix;
    }

    /**
     * 文号后缀默认值
     */
    public String getNoSuffix() {
        return this.noSuffix;
    }

    /**
     * 序号补零位数（1~6）
     */
    public Integer getNoLength() {
        return this.noLength;
    }

    /**
     * 二期：该模板盖章用的爱签印章ID（选填）。空 = 该模板发出的公文不盖章（不做默认章兜底）。
     */
    public String getAsignSealId() {
        return this.asignSealId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    /**
     * 软删标记：模板允许删除，但被公文引用时禁止删
     */
    public Boolean getDeleted() {
        return this.deleted;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 模板名称（配置页展示与保存必填）
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 红头文字，如「XX协会文件」
     */
    public void setHeadText(final String headText) {
        this.headText = headText;
    }

    /**
     * 落款机关默认名称：也是二期盖章定位落款的关键字兜底（sign_org 为空时用它）
     */
    public void setOrgName(final String orgName) {
        this.orgName = orgName;
    }

    /**
     * 文号前缀默认值，如「川建监〔2026〕第」；建议文号按它分号段，非空强制
     */
    public void setNoPrefix(final String noPrefix) {
        this.noPrefix = noPrefix;
    }

    /**
     * 文号后缀默认值
     */
    public void setNoSuffix(final String noSuffix) {
        this.noSuffix = noSuffix;
    }

    /**
     * 序号补零位数（1~6）
     */
    public void setNoLength(final Integer noLength) {
        this.noLength = noLength;
    }

    /**
     * 二期：该模板盖章用的爱签印章ID（选填）。空 = 该模板发出的公文不盖章（不做默认章兜底）。
     */
    public void setAsignSealId(final String asignSealId) {
        this.asignSealId = asignSealId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    /**
     * 软删标记：模板允许删除，但被公文引用时禁止删
     */
    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyOfficialDocumentTemplate)) return false;
        final XhyOfficialDocumentTemplate other = (XhyOfficialDocumentTemplate) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$noLength = this.getNoLength();
        final Object other$noLength = other.getNoLength();
        if (this$noLength == null ? other$noLength != null : !this$noLength.equals(other$noLength)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$headText = this.getHeadText();
        final Object other$headText = other.getHeadText();
        if (this$headText == null ? other$headText != null : !this$headText.equals(other$headText)) return false;
        final Object this$orgName = this.getOrgName();
        final Object other$orgName = other.getOrgName();
        if (this$orgName == null ? other$orgName != null : !this$orgName.equals(other$orgName)) return false;
        final Object this$noPrefix = this.getNoPrefix();
        final Object other$noPrefix = other.getNoPrefix();
        if (this$noPrefix == null ? other$noPrefix != null : !this$noPrefix.equals(other$noPrefix)) return false;
        final Object this$noSuffix = this.getNoSuffix();
        final Object other$noSuffix = other.getNoSuffix();
        if (this$noSuffix == null ? other$noSuffix != null : !this$noSuffix.equals(other$noSuffix)) return false;
        final Object this$asignSealId = this.getAsignSealId();
        final Object other$asignSealId = other.getAsignSealId();
        if (this$asignSealId == null ? other$asignSealId != null : !this$asignSealId.equals(other$asignSealId)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOfficialDocumentTemplate;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $noLength = this.getNoLength();
        result = result * PRIME + ($noLength == null ? 43 : $noLength.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $headText = this.getHeadText();
        result = result * PRIME + ($headText == null ? 43 : $headText.hashCode());
        final Object $orgName = this.getOrgName();
        result = result * PRIME + ($orgName == null ? 43 : $orgName.hashCode());
        final Object $noPrefix = this.getNoPrefix();
        result = result * PRIME + ($noPrefix == null ? 43 : $noPrefix.hashCode());
        final Object $noSuffix = this.getNoSuffix();
        result = result * PRIME + ($noSuffix == null ? 43 : $noSuffix.hashCode());
        final Object $asignSealId = this.getAsignSealId();
        result = result * PRIME + ($asignSealId == null ? 43 : $asignSealId.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOfficialDocumentTemplate(id=" + this.getId() + ", shId=" + this.getShId() + ", name=" + this.getName() + ", headText=" + this.getHeadText() + ", orgName=" + this.getOrgName() + ", noPrefix=" + this.getNoPrefix() + ", noSuffix=" + this.getNoSuffix() + ", noLength=" + this.getNoLength() + ", asignSealId=" + this.getAsignSealId() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
