package com.shy.db.bo;

import com.shy.common.vo.CertPermitLevel;
import java.util.List;

public class CertPermitBo {
    private Long permitId;
    private Long levelId;
    private String answer;
    private Long memberCertId;
    private String fieldName;
    private String permitName;
    private String permitLevel;
    private String defaultValue;
    private Integer type;
    private Integer sortOrder;
    private List<CertPermitLevel> levels;
    private Boolean hidden;
    private Boolean must;
    private Boolean publicShow;
    private String certOwn;

    public CertPermitBo() {
    }

    public Long getPermitId() {
        return this.permitId;
    }

    public Long getLevelId() {
        return this.levelId;
    }

    public String getAnswer() {
        return this.answer;
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getPermitName() {
        return this.permitName;
    }

    public String getPermitLevel() {
        return this.permitLevel;
    }

    public String getDefaultValue() {
        return this.defaultValue;
    }

    public Integer getType() {
        return this.type;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public List<CertPermitLevel> getLevels() {
        return this.levels;
    }

    public Boolean getHidden() {
        return this.hidden;
    }

    public Boolean getMust() {
        return this.must;
    }

    public Boolean getPublicShow() {
        return this.publicShow;
    }

    public String getCertOwn() {
        return this.certOwn;
    }

    public void setPermitId(final Long permitId) {
        this.permitId = permitId;
    }

    public void setLevelId(final Long levelId) {
        this.levelId = levelId;
    }

    public void setAnswer(final String answer) {
        this.answer = answer;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setPermitName(final String permitName) {
        this.permitName = permitName;
    }

    public void setPermitLevel(final String permitLevel) {
        this.permitLevel = permitLevel;
    }

    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setLevels(final List<CertPermitLevel> levels) {
        this.levels = levels;
    }

    public void setHidden(final Boolean hidden) {
        this.hidden = hidden;
    }

    public void setMust(final Boolean must) {
        this.must = must;
    }

    public void setPublicShow(final Boolean publicShow) {
        this.publicShow = publicShow;
    }

    public void setCertOwn(final String certOwn) {
        this.certOwn = certOwn;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertPermitBo)) return false;
        final CertPermitBo other = (CertPermitBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$permitId = this.getPermitId();
        final Object other$permitId = other.getPermitId();
        if (this$permitId == null ? other$permitId != null : !this$permitId.equals(other$permitId)) return false;
        final Object this$levelId = this.getLevelId();
        final Object other$levelId = other.getLevelId();
        if (this$levelId == null ? other$levelId != null : !this$levelId.equals(other$levelId)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$hidden = this.getHidden();
        final Object other$hidden = other.getHidden();
        if (this$hidden == null ? other$hidden != null : !this$hidden.equals(other$hidden)) return false;
        final Object this$must = this.getMust();
        final Object other$must = other.getMust();
        if (this$must == null ? other$must != null : !this$must.equals(other$must)) return false;
        final Object this$publicShow = this.getPublicShow();
        final Object other$publicShow = other.getPublicShow();
        if (this$publicShow == null ? other$publicShow != null : !this$publicShow.equals(other$publicShow)) return false;
        final Object this$answer = this.getAnswer();
        final Object other$answer = other.getAnswer();
        if (this$answer == null ? other$answer != null : !this$answer.equals(other$answer)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$permitName = this.getPermitName();
        final Object other$permitName = other.getPermitName();
        if (this$permitName == null ? other$permitName != null : !this$permitName.equals(other$permitName)) return false;
        final Object this$permitLevel = this.getPermitLevel();
        final Object other$permitLevel = other.getPermitLevel();
        if (this$permitLevel == null ? other$permitLevel != null : !this$permitLevel.equals(other$permitLevel)) return false;
        final Object this$defaultValue = this.getDefaultValue();
        final Object other$defaultValue = other.getDefaultValue();
        if (this$defaultValue == null ? other$defaultValue != null : !this$defaultValue.equals(other$defaultValue)) return false;
        final Object this$levels = this.getLevels();
        final Object other$levels = other.getLevels();
        if (this$levels == null ? other$levels != null : !this$levels.equals(other$levels)) return false;
        final Object this$certOwn = this.getCertOwn();
        final Object other$certOwn = other.getCertOwn();
        if (this$certOwn == null ? other$certOwn != null : !this$certOwn.equals(other$certOwn)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertPermitBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $permitId = this.getPermitId();
        result = result * PRIME + ($permitId == null ? 43 : $permitId.hashCode());
        final Object $levelId = this.getLevelId();
        result = result * PRIME + ($levelId == null ? 43 : $levelId.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $hidden = this.getHidden();
        result = result * PRIME + ($hidden == null ? 43 : $hidden.hashCode());
        final Object $must = this.getMust();
        result = result * PRIME + ($must == null ? 43 : $must.hashCode());
        final Object $publicShow = this.getPublicShow();
        result = result * PRIME + ($publicShow == null ? 43 : $publicShow.hashCode());
        final Object $answer = this.getAnswer();
        result = result * PRIME + ($answer == null ? 43 : $answer.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $permitName = this.getPermitName();
        result = result * PRIME + ($permitName == null ? 43 : $permitName.hashCode());
        final Object $permitLevel = this.getPermitLevel();
        result = result * PRIME + ($permitLevel == null ? 43 : $permitLevel.hashCode());
        final Object $defaultValue = this.getDefaultValue();
        result = result * PRIME + ($defaultValue == null ? 43 : $defaultValue.hashCode());
        final Object $levels = this.getLevels();
        result = result * PRIME + ($levels == null ? 43 : $levels.hashCode());
        final Object $certOwn = this.getCertOwn();
        result = result * PRIME + ($certOwn == null ? 43 : $certOwn.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertPermitBo(permitId=" + this.getPermitId() + ", levelId=" + this.getLevelId() + ", answer=" + this.getAnswer() + ", memberCertId=" + this.getMemberCertId() + ", fieldName=" + this.getFieldName() + ", permitName=" + this.getPermitName() + ", permitLevel=" + this.getPermitLevel() + ", defaultValue=" + this.getDefaultValue() + ", type=" + this.getType() + ", sortOrder=" + this.getSortOrder() + ", levels=" + this.getLevels() + ", hidden=" + this.getHidden() + ", must=" + this.getMust() + ", publicShow=" + this.getPublicShow() + ", certOwn=" + this.getCertOwn() + ")";
    }
}
