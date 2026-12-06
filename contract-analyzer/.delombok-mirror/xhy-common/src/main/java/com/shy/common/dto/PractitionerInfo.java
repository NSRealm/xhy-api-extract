package com.shy.common.dto;

import cn.hutool.core.lang.Pair;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.itfc.FormAnswerTransfer;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 14:41:00
 */
public class PractitionerInfo implements FormAnswerTransfer {
    private Long mcId;
    private Integer certId;
    private Long userId;
    private Long companyId;
    private Long id;
    private Long type;
    private String typeName;
    private Long formId;
    private Integer auditStatus;
    /**
     * 从业机构记录创建时间（证书回填类型名时按此倒序，最新在前）
     */
    private Date createTime;
    private PractitionerRegistrationFormDto registration;
    /**
     * 3.1.1使用此字段
     */
    private List<FormFieldBo> fieldAnswers;
    /**
     * 3.1.1之后弃用此字段
     */
    private Map<String, String> fieldValue;
    private Map<String, Pair<String, String>> fieldValueMap;
    /**
     * 单位信息
     */
    private String companyName;
    private String companyAddress;
    private String lng;
    private String lat;
    private BigDecimal distance;

    public Map<String, String> getFieldValue() {
        return fieldValue != null ? fieldValue : transferToExtValues();
    }

    public List<FormFieldBo> getFieldAnswers() {
        if (fieldAnswers != null) {
            return fieldAnswers;
        }
        return fieldValue == null ? null : fieldValue.entrySet().stream().map(entry -> {
            FormFieldBo fieldBo = new FormFieldBo();
            fieldBo.setId(Long.parseLong(entry.getKey()));
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(entry.getValue())));
            return fieldBo;
        }).collect(Collectors.toList());
    }

    public PractitionerInfo() {
    }

    public Long getMcId() {
        return this.mcId;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public Long getId() {
        return this.id;
    }

    public Long getType() {
        return this.type;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 从业机构记录创建时间（证书回填类型名时按此倒序，最新在前）
     */
    public Date getCreateTime() {
        return this.createTime;
    }

    public PractitionerRegistrationFormDto getRegistration() {
        return this.registration;
    }

    public Map<String, Pair<String, String>> getFieldValueMap() {
        return this.fieldValueMap;
    }

    /**
     * 单位信息
     */
    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyAddress() {
        return this.companyAddress;
    }

    public String getLng() {
        return this.lng;
    }

    public String getLat() {
        return this.lat;
    }

    public BigDecimal getDistance() {
        return this.distance;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setType(final Long type) {
        this.type = type;
    }

    public void setTypeName(final String typeName) {
        this.typeName = typeName;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 从业机构记录创建时间（证书回填类型名时按此倒序，最新在前）
     */
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setRegistration(final PractitionerRegistrationFormDto registration) {
        this.registration = registration;
    }

    /**
     * 3.1.1使用此字段
     */
    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    /**
     * 3.1.1之后弃用此字段
     */
    public void setFieldValue(final Map<String, String> fieldValue) {
        this.fieldValue = fieldValue;
    }

    public void setFieldValueMap(final Map<String, Pair<String, String>> fieldValueMap) {
        this.fieldValueMap = fieldValueMap;
    }

    /**
     * 单位信息
     */
    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyAddress(final String companyAddress) {
        this.companyAddress = companyAddress;
    }

    public void setLng(final String lng) {
        this.lng = lng;
    }

    public void setLat(final String lat) {
        this.lat = lat;
    }

    public void setDistance(final BigDecimal distance) {
        this.distance = distance;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerInfo)) return false;
        final PractitionerInfo other = (PractitionerInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$typeName = this.getTypeName();
        final Object other$typeName = other.getTypeName();
        if (this$typeName == null ? other$typeName != null : !this$typeName.equals(other$typeName)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$registration = this.getRegistration();
        final Object other$registration = other.getRegistration();
        if (this$registration == null ? other$registration != null : !this$registration.equals(other$registration)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        final Object this$fieldValue = this.getFieldValue();
        final Object other$fieldValue = other.getFieldValue();
        if (this$fieldValue == null ? other$fieldValue != null : !this$fieldValue.equals(other$fieldValue)) return false;
        final Object this$fieldValueMap = this.getFieldValueMap();
        final Object other$fieldValueMap = other.getFieldValueMap();
        if (this$fieldValueMap == null ? other$fieldValueMap != null : !this$fieldValueMap.equals(other$fieldValueMap)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyAddress = this.getCompanyAddress();
        final Object other$companyAddress = other.getCompanyAddress();
        if (this$companyAddress == null ? other$companyAddress != null : !this$companyAddress.equals(other$companyAddress)) return false;
        final Object this$lng = this.getLng();
        final Object other$lng = other.getLng();
        if (this$lng == null ? other$lng != null : !this$lng.equals(other$lng)) return false;
        final Object this$lat = this.getLat();
        final Object other$lat = other.getLat();
        if (this$lat == null ? other$lat != null : !this$lat.equals(other$lat)) return false;
        final Object this$distance = this.getDistance();
        final Object other$distance = other.getDistance();
        if (this$distance == null ? other$distance != null : !this$distance.equals(other$distance)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $typeName = this.getTypeName();
        result = result * PRIME + ($typeName == null ? 43 : $typeName.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $registration = this.getRegistration();
        result = result * PRIME + ($registration == null ? 43 : $registration.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        final Object $fieldValue = this.getFieldValue();
        result = result * PRIME + ($fieldValue == null ? 43 : $fieldValue.hashCode());
        final Object $fieldValueMap = this.getFieldValueMap();
        result = result * PRIME + ($fieldValueMap == null ? 43 : $fieldValueMap.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyAddress = this.getCompanyAddress();
        result = result * PRIME + ($companyAddress == null ? 43 : $companyAddress.hashCode());
        final Object $lng = this.getLng();
        result = result * PRIME + ($lng == null ? 43 : $lng.hashCode());
        final Object $lat = this.getLat();
        result = result * PRIME + ($lat == null ? 43 : $lat.hashCode());
        final Object $distance = this.getDistance();
        result = result * PRIME + ($distance == null ? 43 : $distance.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerInfo(mcId=" + this.getMcId() + ", certId=" + this.getCertId() + ", userId=" + this.getUserId() + ", companyId=" + this.getCompanyId() + ", id=" + this.getId() + ", type=" + this.getType() + ", typeName=" + this.getTypeName() + ", formId=" + this.getFormId() + ", auditStatus=" + this.getAuditStatus() + ", createTime=" + this.getCreateTime() + ", registration=" + this.getRegistration() + ", fieldAnswers=" + this.getFieldAnswers() + ", fieldValue=" + this.getFieldValue() + ", fieldValueMap=" + this.getFieldValueMap() + ", companyName=" + this.getCompanyName() + ", companyAddress=" + this.getCompanyAddress() + ", lng=" + this.getLng() + ", lat=" + this.getLat() + ", distance=" + this.getDistance() + ")";
    }
}
