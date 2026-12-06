package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @Description 会员搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class FormStatSearchBo extends BaseSearchBo {
    @NotNull(message = "formStatId can\'t be null!")
    private Integer formStatId;

    public FormStatSearchBo() {
    }

    public Integer getFormStatId() {
        return this.formStatId;
    }

    public void setFormStatId(final Integer formStatId) {
        this.formStatId = formStatId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormStatSearchBo)) return false;
        final FormStatSearchBo other = (FormStatSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$formStatId = this.getFormStatId();
        final Object other$formStatId = other.getFormStatId();
        if (this$formStatId == null ? other$formStatId != null : !this$formStatId.equals(other$formStatId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormStatSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $formStatId = this.getFormStatId();
        result = result * PRIME + ($formStatId == null ? 43 : $formStatId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormStatSearchBo(formStatId=" + this.getFormStatId() + ")";
    }
}
