package com.shy.common.dto;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * 按 paramsList 批量更新多页字段排序与宽度（单请求、单事务），每项见 {@link FormFieldLayoutParamsRowDto}。
 */
public class FormFieldLayoutParamsListDto {
    @NotEmpty(message = "paramsList不能为空")
    @Valid
    private List<FormFieldLayoutParamsRowDto> paramsList;

    public FormFieldLayoutParamsListDto() {
    }

    public List<FormFieldLayoutParamsRowDto> getParamsList() {
        return this.paramsList;
    }

    public void setParamsList(final List<FormFieldLayoutParamsRowDto> paramsList) {
        this.paramsList = paramsList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormFieldLayoutParamsListDto)) return false;
        final FormFieldLayoutParamsListDto other = (FormFieldLayoutParamsListDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$paramsList = this.getParamsList();
        final Object other$paramsList = other.getParamsList();
        if (this$paramsList == null ? other$paramsList != null : !this$paramsList.equals(other$paramsList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormFieldLayoutParamsListDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $paramsList = this.getParamsList();
        result = result * PRIME + ($paramsList == null ? 43 : $paramsList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormFieldLayoutParamsListDto(paramsList=" + this.getParamsList() + ")";
    }
}
