package com.shy.db.dto;

/**
 * 公文模板保存入参（接口 11）。
 */
public class DocumentTemplateSaveDto {
    /**
     * 空 = 新增
     */
    private Long id;
    private String name;
    private String headText;
    private String orgName;
    /**
     * 文号前缀：**必填**（空前缀会让多个模板共享同一号段）
     */
    private String noPrefix;
    private String noSuffix;
    /**
     * 序号补零位数（1~6）
     */
    private Integer noLength;
    /**
     * 二期：盖章用爱签印章ID（选填；空串 = 不盖章）
     */
    private String asignSealId;

    public DocumentTemplateSaveDto() {
    }

    /**
     * 空 = 新增
     */
    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getHeadText() {
        return this.headText;
    }

    public String getOrgName() {
        return this.orgName;
    }

    /**
     * 文号前缀：**必填**（空前缀会让多个模板共享同一号段）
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
     * 二期：盖章用爱签印章ID（选填；空串 = 不盖章）
     */
    public String getAsignSealId() {
        return this.asignSealId;
    }

    /**
     * 空 = 新增
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setHeadText(final String headText) {
        this.headText = headText;
    }

    public void setOrgName(final String orgName) {
        this.orgName = orgName;
    }

    /**
     * 文号前缀：**必填**（空前缀会让多个模板共享同一号段）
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
     * 二期：盖章用爱签印章ID（选填；空串 = 不盖章）
     */
    public void setAsignSealId(final String asignSealId) {
        this.asignSealId = asignSealId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentTemplateSaveDto)) return false;
        final DocumentTemplateSaveDto other = (DocumentTemplateSaveDto) o;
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
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentTemplateSaveDto;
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
        return result;
    }

    @Override
    public String toString() {
        return "DocumentTemplateSaveDto(id=" + this.getId() + ", name=" + this.getName() + ", headText=" + this.getHeadText() + ", orgName=" + this.getOrgName() + ", noPrefix=" + this.getNoPrefix() + ", noSuffix=" + this.getNoSuffix() + ", noLength=" + this.getNoLength() + ", asignSealId=" + this.getAsignSealId() + ")";
    }
}
