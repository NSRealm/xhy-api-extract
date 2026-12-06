package com.shy.common.dto;

import java.io.Serializable;

/**
 * 扫码签名创建入参；业务字段按场景选填，票据只用于回传签名图，不落业务表。
 */
public class SignQrCreateDto implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 业务类型，如 form / expertReview
     */
    private String bizType;
    /**
     * 业务 id
     */
    private Long bizId;
    /**
     * 表单字段 id（表单签名场景）
     */
    private Long fieldId;
    /**
     * 业务记录 id（表单签名场景）
     */
    private Long recordId;

    public SignQrCreateDto() {
    }

    /**
     * 业务类型，如 form / expertReview
     */
    public String getBizType() {
        return this.bizType;
    }

    /**
     * 业务 id
     */
    public Long getBizId() {
        return this.bizId;
    }

    /**
     * 表单字段 id（表单签名场景）
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 业务记录 id（表单签名场景）
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 业务类型，如 form / expertReview
     */
    public void setBizType(final String bizType) {
        this.bizType = bizType;
    }

    /**
     * 业务 id
     */
    public void setBizId(final Long bizId) {
        this.bizId = bizId;
    }

    /**
     * 表单字段 id（表单签名场景）
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 业务记录 id（表单签名场景）
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignQrCreateDto)) return false;
        final SignQrCreateDto other = (SignQrCreateDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$bizId = this.getBizId();
        final Object other$bizId = other.getBizId();
        if (this$bizId == null ? other$bizId != null : !this$bizId.equals(other$bizId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$bizType = this.getBizType();
        final Object other$bizType = other.getBizType();
        if (this$bizType == null ? other$bizType != null : !this$bizType.equals(other$bizType)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignQrCreateDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $bizId = this.getBizId();
        result = result * PRIME + ($bizId == null ? 43 : $bizId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $bizType = this.getBizType();
        result = result * PRIME + ($bizType == null ? 43 : $bizType.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignQrCreateDto(bizType=" + this.getBizType() + ", bizId=" + this.getBizId() + ", fieldId=" + this.getFieldId() + ", recordId=" + this.getRecordId() + ")";
    }
}
