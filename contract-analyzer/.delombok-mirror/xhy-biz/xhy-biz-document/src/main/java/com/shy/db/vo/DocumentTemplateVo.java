package com.shy.db.vo;

import java.util.Date;

/**
 * 公文模板列表项（发文配置页）。
 */
public class DocumentTemplateVo {
    private Long id;
    private String name;
    /**
     * 红头文字
     */
    private String headText;
    /**
     * 落款机关默认名称
     */
    private String orgName;
    /**
     * 文号前缀（建议文号按它分号段）
     */
    private String noPrefix;
    private String noSuffix;
    /**
     * 序号补零位数（1~6）
     */
    private Integer noLength;
    /**
     * 二期：该模板盖章用的爱签印章ID，空 = 不盖章
     */
    private String asignSealId;
    /**
     * 印章名称：实时查爱签回填，查失败留空（不影响列表展示）
     */
    private String sealName;
    private Date createTime;

    public DocumentTemplateVo() {
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    /**
     * 红头文字
     */
    public String getHeadText() {
        return this.headText;
    }

    /**
     * 落款机关默认名称
     */
    public String getOrgName() {
        return this.orgName;
    }

    /**
     * 文号前缀（建议文号按它分号段）
     */
    public String getNoPrefix() {
        return this.noPrefix;
    }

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
     * 二期：该模板盖章用的爱签印章ID，空 = 不盖章
     */
    public String getAsignSealId() {
        return this.asignSealId;
    }

    /**
     * 印章名称：实时查爱签回填，查失败留空（不影响列表展示）
     */
    public String getSealName() {
        return this.sealName;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 红头文字
     */
    public void setHeadText(final String headText) {
        this.headText = headText;
    }

    /**
     * 落款机关默认名称
     */
    public void setOrgName(final String orgName) {
        this.orgName = orgName;
    }

    /**
     * 文号前缀（建议文号按它分号段）
     */
    public void setNoPrefix(final String noPrefix) {
        this.noPrefix = noPrefix;
    }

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
     * 二期：该模板盖章用的爱签印章ID，空 = 不盖章
     */
    public void setAsignSealId(final String asignSealId) {
        this.asignSealId = asignSealId;
    }

    /**
     * 印章名称：实时查爱签回填，查失败留空（不影响列表展示）
     */
    public void setSealName(final String sealName) {
        this.sealName = sealName;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentTemplateVo)) return false;
        final DocumentTemplateVo other = (DocumentTemplateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$noLength = this.getNoLength();
        final Object other$noLength = other.getNoLength();
        if (this$noLength == null ? other$noLength != null : !this$noLength.equals(other$noLength)) return false;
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
        final Object this$sealName = this.getSealName();
        final Object other$sealName = other.getSealName();
        if (this$sealName == null ? other$sealName != null : !this$sealName.equals(other$sealName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentTemplateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $noLength = this.getNoLength();
        result = result * PRIME + ($noLength == null ? 43 : $noLength.hashCode());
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
        final Object $sealName = this.getSealName();
        result = result * PRIME + ($sealName == null ? 43 : $sealName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentTemplateVo(id=" + this.getId() + ", name=" + this.getName() + ", headText=" + this.getHeadText() + ", orgName=" + this.getOrgName() + ", noPrefix=" + this.getNoPrefix() + ", noSuffix=" + this.getNoSuffix() + ", noLength=" + this.getNoLength() + ", asignSealId=" + this.getAsignSealId() + ", sealName=" + this.getSealName() + ", createTime=" + this.getCreateTime() + ")";
    }
}
