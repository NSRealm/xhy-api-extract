package com.shy.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 模板签署合成入参。
 *
 * <p>前端先上传签名图，再把签名图地址交给服务端；服务端读取字段配置的模板，
 * 替换签名区后合成 PDF。recordId / answerId 允许为空：新建表单可能还没保存答案就先签署。</p>
 */
public class FormSignComposeDto implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 表单 id
     */
    @NotNull(message = "formId不能为空")
    private Long formId;
    /**
     * 模板签署字段 id
     */
    @NotNull(message = "fieldId不能为空")
    private Long fieldId;
    /**
     * 业务记录 id（可为空）
     */
    private Long recordId;
    /**
     * 表单答案 id（可为空；合成不依赖答案 id，保留给调用方定位）
     */
    private Long answerId;
    /**
     * 手写签名图地址（COS）
     */
    @NotBlank(message = "签名文件不能为空")
    private String signatureUrl;

    public FormSignComposeDto() {
    }

    /**
     * 表单 id
     */
    public Long getFormId() {
        return this.formId;
    }

    /**
     * 模板签署字段 id
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 业务记录 id（可为空）
     */
    public Long getRecordId() {
        return this.recordId;
    }

    /**
     * 表单答案 id（可为空；合成不依赖答案 id，保留给调用方定位）
     */
    public Long getAnswerId() {
        return this.answerId;
    }

    /**
     * 手写签名图地址（COS）
     */
    public String getSignatureUrl() {
        return this.signatureUrl;
    }

    /**
     * 表单 id
     */
    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    /**
     * 模板签署字段 id
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 业务记录 id（可为空）
     */
    public void setRecordId(final Long recordId) {
        this.recordId = recordId;
    }

    /**
     * 表单答案 id（可为空；合成不依赖答案 id，保留给调用方定位）
     */
    public void setAnswerId(final Long answerId) {
        this.answerId = answerId;
    }

    /**
     * 手写签名图地址（COS）
     */
    public void setSignatureUrl(final String signatureUrl) {
        this.signatureUrl = signatureUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormSignComposeDto)) return false;
        final FormSignComposeDto other = (FormSignComposeDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$recordId = this.getRecordId();
        final Object other$recordId = other.getRecordId();
        if (this$recordId == null ? other$recordId != null : !this$recordId.equals(other$recordId)) return false;
        final Object this$answerId = this.getAnswerId();
        final Object other$answerId = other.getAnswerId();
        if (this$answerId == null ? other$answerId != null : !this$answerId.equals(other$answerId)) return false;
        final Object this$signatureUrl = this.getSignatureUrl();
        final Object other$signatureUrl = other.getSignatureUrl();
        if (this$signatureUrl == null ? other$signatureUrl != null : !this$signatureUrl.equals(other$signatureUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormSignComposeDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $recordId = this.getRecordId();
        result = result * PRIME + ($recordId == null ? 43 : $recordId.hashCode());
        final Object $answerId = this.getAnswerId();
        result = result * PRIME + ($answerId == null ? 43 : $answerId.hashCode());
        final Object $signatureUrl = this.getSignatureUrl();
        result = result * PRIME + ($signatureUrl == null ? 43 : $signatureUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormSignComposeDto(formId=" + this.getFormId() + ", fieldId=" + this.getFieldId() + ", recordId=" + this.getRecordId() + ", answerId=" + this.getAnswerId() + ", signatureUrl=" + this.getSignatureUrl() + ")";
    }
}
