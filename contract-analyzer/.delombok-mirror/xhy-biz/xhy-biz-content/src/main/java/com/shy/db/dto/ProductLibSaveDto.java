package com.shy.db.dto;

import com.shy.common.bo.FormFieldBo;
import java.io.Serializable;
import java.util.List;

/**
 * 产品库新增/编辑入参：主表锚点字段 + 表单字段答案。
 */
public class ProductLibSaveDto implements Serializable {
    private Integer shId;
    private Long id;
    /**
     * 发布单位id
     */
    private Long companyId;
    /**
     * 表单字段答案（配图/简介/介绍/联络人/联系方式/申请附件/三个维度/自定义字段）
     */
    private List<FormFieldBo> fieldAnswers;
    private static final long serialVersionUID = 1L;

    public ProductLibSaveDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getId() {
        return this.id;
    }

    /**
     * 发布单位id
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 表单字段答案（配图/简介/介绍/联络人/联系方式/申请附件/三个维度/自定义字段）
     */
    public List<FormFieldBo> getFieldAnswers() {
        return this.fieldAnswers;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    /**
     * 发布单位id
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 表单字段答案（配图/简介/介绍/联络人/联系方式/申请附件/三个维度/自定义字段）
     */
    public void setFieldAnswers(final List<FormFieldBo> fieldAnswers) {
        this.fieldAnswers = fieldAnswers;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProductLibSaveDto)) return false;
        final ProductLibSaveDto other = (ProductLibSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$fieldAnswers = this.getFieldAnswers();
        final Object other$fieldAnswers = other.getFieldAnswers();
        if (this$fieldAnswers == null ? other$fieldAnswers != null : !this$fieldAnswers.equals(other$fieldAnswers)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProductLibSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $fieldAnswers = this.getFieldAnswers();
        result = result * PRIME + ($fieldAnswers == null ? 43 : $fieldAnswers.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProductLibSaveDto(shId=" + this.getShId() + ", id=" + this.getId() + ", companyId=" + this.getCompanyId() + ", fieldAnswers=" + this.getFieldAnswers() + ")";
    }
}
