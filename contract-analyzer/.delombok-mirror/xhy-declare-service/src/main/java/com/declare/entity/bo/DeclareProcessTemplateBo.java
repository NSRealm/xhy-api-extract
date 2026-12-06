package com.declare.entity.bo;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.FormParamLimit;
import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;

/**
 * 项目申报流程模板相关bo
 * @author ：ZhaoYuhao
 * @date   ：2025/11/14 17:46
 */
public class DeclareProcessTemplateBo implements Serializable {
    @Schema(description = "模板id")
    private Long templateId;
    /**
     * 模板字段属性
     */
    @Schema(description = "字段名称")
    private String fieldName;
    @Schema(description = "提示说明")
    private String tipMsg;
    @Schema(description = "用户是否可见")
    private Integer onShow;
    @Schema(description = "是否必填")
    private Boolean required;
    @Schema(description = "表单字段限制（允许上传的类型、大小不超过）")
    FormParamLimit formParamLimit;

    public DeclareProcessTemplateBo(XhyProjectDeclarationDocTemplateBo templateBo, FormFieldBo fieldBo) {
        if (templateBo != null) {
            this.templateId = templateBo.getId();
        }
        if (fieldBo != null) {
            this.fieldName = fieldBo.getFieldName();
            this.tipMsg = fieldBo.getTipMsg();
            this.onShow = fieldBo.getOnShow();
            this.required = fieldBo.getRequired();
            this.formParamLimit = fieldBo.getFormParamLimit();
        }
    }

    public FormFieldBo getFiledInfo() {
        FormFieldBo field = new FormFieldBo();
        field.setFieldName(this.getFieldName());
        field.setTipMsg(this.getTipMsg());
        field.setOnShow(this.getOnShow());
        field.setRequired(this.getRequired());
        field.setFormParamLimit(this.getFormParamLimit());
        return field;
    }

    public Long getTemplateId() {
        return this.templateId;
    }

    /**
     * 模板字段属性
     */
    public String getFieldName() {
        return this.fieldName;
    }

    public String getTipMsg() {
        return this.tipMsg;
    }

    public Integer getOnShow() {
        return this.onShow;
    }

    public Boolean getRequired() {
        return this.required;
    }

    public FormParamLimit getFormParamLimit() {
        return this.formParamLimit;
    }

    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 模板字段属性
     */
    public void setFieldName(final String fieldName) {
        this.fieldName = fieldName;
    }

    public void setTipMsg(final String tipMsg) {
        this.tipMsg = tipMsg;
    }

    public void setOnShow(final Integer onShow) {
        this.onShow = onShow;
    }

    public void setRequired(final Boolean required) {
        this.required = required;
    }

    public void setFormParamLimit(final FormParamLimit formParamLimit) {
        this.formParamLimit = formParamLimit;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DeclareProcessTemplateBo)) return false;
        final DeclareProcessTemplateBo other = (DeclareProcessTemplateBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$onShow = this.getOnShow();
        final Object other$onShow = other.getOnShow();
        if (this$onShow == null ? other$onShow != null : !this$onShow.equals(other$onShow)) return false;
        final Object this$required = this.getRequired();
        final Object other$required = other.getRequired();
        if (this$required == null ? other$required != null : !this$required.equals(other$required)) return false;
        final Object this$fieldName = this.getFieldName();
        final Object other$fieldName = other.getFieldName();
        if (this$fieldName == null ? other$fieldName != null : !this$fieldName.equals(other$fieldName)) return false;
        final Object this$tipMsg = this.getTipMsg();
        final Object other$tipMsg = other.getTipMsg();
        if (this$tipMsg == null ? other$tipMsg != null : !this$tipMsg.equals(other$tipMsg)) return false;
        final Object this$formParamLimit = this.getFormParamLimit();
        final Object other$formParamLimit = other.getFormParamLimit();
        if (this$formParamLimit == null ? other$formParamLimit != null : !this$formParamLimit.equals(other$formParamLimit)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DeclareProcessTemplateBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $onShow = this.getOnShow();
        result = result * PRIME + ($onShow == null ? 43 : $onShow.hashCode());
        final Object $required = this.getRequired();
        result = result * PRIME + ($required == null ? 43 : $required.hashCode());
        final Object $fieldName = this.getFieldName();
        result = result * PRIME + ($fieldName == null ? 43 : $fieldName.hashCode());
        final Object $tipMsg = this.getTipMsg();
        result = result * PRIME + ($tipMsg == null ? 43 : $tipMsg.hashCode());
        final Object $formParamLimit = this.getFormParamLimit();
        result = result * PRIME + ($formParamLimit == null ? 43 : $formParamLimit.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DeclareProcessTemplateBo(templateId=" + this.getTemplateId() + ", fieldName=" + this.getFieldName() + ", tipMsg=" + this.getTipMsg() + ", onShow=" + this.getOnShow() + ", required=" + this.getRequired() + ", formParamLimit=" + this.getFormParamLimit() + ")";
    }

    public DeclareProcessTemplateBo() {
    }
}
