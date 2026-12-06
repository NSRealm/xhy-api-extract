package com.shy.common.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 表单信息
 * @createTime 2023年01月10日 17:21:00
 */
public class SimpleFormInfo {
    /**
     * 表单名称
     */
    @NotBlank(message = "formName can\'t be blank!")
    private String formName;
    /**
     * 1 常规表单 3打分表单
     */
    @NotNull(message = "useTo can\'t be blank!")
    private Integer useTo;
    /**
     * 表单tab信息
     */
    @NotEmpty(message = "pageInfos can\'t be empty!")
    private List<SimplePageInfo> pageInfos;

    public SimpleFormInfo() {
    }

    /**
     * 表单名称
     */
    public String getFormName() {
        return this.formName;
    }

    /**
     * 1 常规表单 3打分表单
     */
    public Integer getUseTo() {
        return this.useTo;
    }

    /**
     * 表单tab信息
     */
    public List<SimplePageInfo> getPageInfos() {
        return this.pageInfos;
    }

    /**
     * 表单名称
     */
    public void setFormName(final String formName) {
        this.formName = formName;
    }

    /**
     * 1 常规表单 3打分表单
     */
    public void setUseTo(final Integer useTo) {
        this.useTo = useTo;
    }

    /**
     * 表单tab信息
     */
    public void setPageInfos(final List<SimplePageInfo> pageInfos) {
        this.pageInfos = pageInfos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SimpleFormInfo)) return false;
        final SimpleFormInfo other = (SimpleFormInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$useTo = this.getUseTo();
        final Object other$useTo = other.getUseTo();
        if (this$useTo == null ? other$useTo != null : !this$useTo.equals(other$useTo)) return false;
        final Object this$formName = this.getFormName();
        final Object other$formName = other.getFormName();
        if (this$formName == null ? other$formName != null : !this$formName.equals(other$formName)) return false;
        final Object this$pageInfos = this.getPageInfos();
        final Object other$pageInfos = other.getPageInfos();
        if (this$pageInfos == null ? other$pageInfos != null : !this$pageInfos.equals(other$pageInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SimpleFormInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $useTo = this.getUseTo();
        result = result * PRIME + ($useTo == null ? 43 : $useTo.hashCode());
        final Object $formName = this.getFormName();
        result = result * PRIME + ($formName == null ? 43 : $formName.hashCode());
        final Object $pageInfos = this.getPageInfos();
        result = result * PRIME + ($pageInfos == null ? 43 : $pageInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SimpleFormInfo(formName=" + this.getFormName() + ", useTo=" + this.getUseTo() + ", pageInfos=" + this.getPageInfos() + ")";
    }
}
