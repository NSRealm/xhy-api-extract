package com.shy.common.dto;

import com.shy.common.vo.SearchFieldVo;
import java.util.List;

public class FormSearchBo {
    private Integer shId;
    private Long formId;
    private List<SearchFieldVo> searchCondition;
    /**
     * 查询结果为空是否抛出异常
     */
    private Boolean throwException = false;

    public FormSearchBo() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public List<SearchFieldVo> getSearchCondition() {
        return this.searchCondition;
    }

    /**
     * 查询结果为空是否抛出异常
     */
    public Boolean getThrowException() {
        return this.throwException;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setSearchCondition(final List<SearchFieldVo> searchCondition) {
        this.searchCondition = searchCondition;
    }

    /**
     * 查询结果为空是否抛出异常
     */
    public void setThrowException(final Boolean throwException) {
        this.throwException = throwException;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormSearchBo)) return false;
        final FormSearchBo other = (FormSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$throwException = this.getThrowException();
        final Object other$throwException = other.getThrowException();
        if (this$throwException == null ? other$throwException != null : !this$throwException.equals(other$throwException)) return false;
        final Object this$searchCondition = this.getSearchCondition();
        final Object other$searchCondition = other.getSearchCondition();
        if (this$searchCondition == null ? other$searchCondition != null : !this$searchCondition.equals(other$searchCondition)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $throwException = this.getThrowException();
        result = result * PRIME + ($throwException == null ? 43 : $throwException.hashCode());
        final Object $searchCondition = this.getSearchCondition();
        result = result * PRIME + ($searchCondition == null ? 43 : $searchCondition.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormSearchBo(shId=" + this.getShId() + ", formId=" + this.getFormId() + ", searchCondition=" + this.getSearchCondition() + ", throwException=" + this.getThrowException() + ")";
    }
}
