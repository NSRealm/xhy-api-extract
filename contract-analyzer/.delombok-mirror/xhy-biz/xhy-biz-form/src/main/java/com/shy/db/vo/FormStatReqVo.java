package com.shy.db.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.io.Serializable;
import java.util.List;

/**
 * 表单统计请求vo
 * @author ：ZhaoYuhao
 * @date   ：2025/7/3 16:19
 */
public class FormStatReqVo implements Serializable {
    private Integer shId;
    @Schema(description = "统计表id")
    private Integer formStatId;
    @Schema(description = "字段查询条件集合")
    private List<FormStatSearchVo> searchVos;

    public Integer getShId() {
        return this.shId;
    }

    public Integer getFormStatId() {
        return this.formStatId;
    }

    public List<FormStatSearchVo> getSearchVos() {
        return this.searchVos;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormStatId(final Integer formStatId) {
        this.formStatId = formStatId;
    }

    public void setSearchVos(final List<FormStatSearchVo> searchVos) {
        this.searchVos = searchVos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormStatReqVo)) return false;
        final FormStatReqVo other = (FormStatReqVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formStatId = this.getFormStatId();
        final Object other$formStatId = other.getFormStatId();
        if (this$formStatId == null ? other$formStatId != null : !this$formStatId.equals(other$formStatId)) return false;
        final Object this$searchVos = this.getSearchVos();
        final Object other$searchVos = other.getSearchVos();
        if (this$searchVos == null ? other$searchVos != null : !this$searchVos.equals(other$searchVos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormStatReqVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formStatId = this.getFormStatId();
        result = result * PRIME + ($formStatId == null ? 43 : $formStatId.hashCode());
        final Object $searchVos = this.getSearchVos();
        result = result * PRIME + ($searchVos == null ? 43 : $searchVos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormStatReqVo(shId=" + this.getShId() + ", formStatId=" + this.getFormStatId() + ", searchVos=" + this.getSearchVos() + ")";
    }

    public FormStatReqVo() {
    }

    public FormStatReqVo(final Integer shId, final Integer formStatId, final List<FormStatSearchVo> searchVos) {
        this.shId = shId;
        this.formStatId = formStatId;
        this.searchVos = searchVos;
    }
}
