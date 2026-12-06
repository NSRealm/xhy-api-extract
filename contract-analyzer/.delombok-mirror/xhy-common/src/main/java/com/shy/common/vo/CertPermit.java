package com.shy.common.vo;

import cn.hutool.core.util.RandomUtil;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.enums.FormFieldTypeEnum;
import java.io.Serializable;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class CertPermit implements Serializable {
    private Long id;
    private Integer shId;
    private Integer certId;
    private String permitName;
    private String fieldName;
    private String defaultValue;
    private Integer sortOrder;
    private Boolean hidden;
    private Boolean must;
    /**
     * 是否对外公开显示
     */
    private Boolean publicShow;
    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    private Integer type;
    private Date createTime;
    private Date updateTime;
    private Boolean deleted;
    private List<CertPermitLevel> levels;
    private static final long serialVersionUID = 1L;

    public void fill(FormFieldBo fieldBo) {
        this.id = fieldBo.getId();
        this.shId = fieldBo.getShId();
        this.permitName = fieldBo.getFieldName();
        this.fieldName = fieldBo.getFieldProperty();
        this.defaultValue = fieldBo.getDefaultValue();
        this.must = fieldBo.getRequired();
        this.publicShow = fieldBo.getOnShow() == 1;
        this.type = FormFieldTypeEnum.getCertFieldType(fieldBo.getParamType());
        if (fieldBo.getOption() != null) {
            AtomicInteger sort = new AtomicInteger();
            this.levels = fieldBo.getOption().stream().map(e -> {
                CertPermitLevel level = new CertPermitLevel();
                level.fill(e);
                level.setPermitId(this.id);
                level.setSortOrder(sort.incrementAndGet());
                return level;
            }).collect(Collectors.toList());
        }
    }

    public CertPermit() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public String getPermitName() {
        return this.permitName;
    }

    public String getFieldName() {
        return this.fieldName;
    }

    public String getDefaultValue() {
        return this.defaultValue;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    public Boolean getHidden() {
        return this.hidden;
    }

    public Boolean getMust() {
        return this.must;
    }

    /**
     * 是否对外公开显示
     */
    public Boolean getPublicShow() {
        return this.publicShow;
    }

    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    public Integer getType() {
        return this.type;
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

    public List<CertPermitLevel> getLevels() {
        return this.levels;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setPermitName(final String permitName) {
        this.permitName = permitName;
    }

    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setDefaultValue(final String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setHidden(final Boolean hidden) {
        this.hidden = hidden;
    }

    public void setMust(final Boolean must) {
        this.must = must;
    }

    /**
     * 是否对外公开显示
     */
    public void setPublicShow(final Boolean publicShow) {
        this.publicShow = publicShow;
    }

    /**
     * 1选择 2填空 3图片上传 4日期选择 5数字填空
     */
    public void setType(final Integer type) {
        this.type = type;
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

    public void setLevels(final List<CertPermitLevel> levels) {
        this.levels = levels;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertPermit)) return false;
        final CertPermit other = (CertPermit) o;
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
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$permitName = this.getPermitName();
        final Object other$permitName = other.getPermitName();
        if (this$permitName == null ? other$permitName != null : !this$permitName.equals(other$permitName)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$defaultValue = this.getDefaultValue();
        final Object other$defaultValue = other.getDefaultValue();
        if (this$defaultValue == null ? other$defaultValue != null : !this$defaultValue.equals(other$defaultValue)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$levels = this.getLevels();
        final Object other$levels = other.getLevels();
        if (this$levels == null ? other$levels != null : !this$levels.equals(other$levels)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertPermit;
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
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $hidden = this.getHidden();
        result = result * PRIME + ($hidden == null ? 43 : $hidden.hashCode());
        final Object $must = this.getMust();
        result = result * PRIME + ($must == null ? 43 : $must.hashCode());
        final Object $publicShow = this.getPublicShow();
        result = result * PRIME + ($publicShow == null ? 43 : $publicShow.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $permitName = this.getPermitName();
        result = result * PRIME + ($permitName == null ? 43 : $permitName.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $defaultValue = this.getDefaultValue();
        result = result * PRIME + ($defaultValue == null ? 43 : $defaultValue.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $levels = this.getLevels();
        result = result * PRIME + ($levels == null ? 43 : $levels.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertPermit(id=" + this.getId() + ", shId=" + this.getShId() + ", certId=" + this.getCertId() + ", permitName=" + this.getPermitName() + ", fieldName=" + this.getFieldName() + ", defaultValue=" + this.getDefaultValue() + ", sortOrder=" + this.getSortOrder() + ", hidden=" + this.getHidden() + ", must=" + this.getMust() + ", publicShow=" + this.getPublicShow() + ", type=" + this.getType() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", levels=" + this.getLevels() + ")";
    }
}
