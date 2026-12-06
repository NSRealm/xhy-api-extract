package com.shy.common.process.dto;

/**
 * 材料审核退回时，标记有问题的表单字段
 */
public class MaterialRejectFieldMarkDto {
    /**
     * 表单字段模板 id
     */
    private Long fieldId;
    /**
     * 表单页 id（多 Tab）
     */
    private Long pageId;
    /**
     * 多行块下每一行答案实例 id（PageFieldBo.id）
     */
    private Long formAnswerId;
    /**
     * 该项简要说明（可选）
     */
    private String remark;


    public static class MaterialRejectFieldMarkDtoBuilder {
        private Long fieldId;
        private Long pageId;
        private Long formAnswerId;
        private String remark;

        MaterialRejectFieldMarkDtoBuilder() {
        }

        /**
         * 表单字段模板 id
         * @return {@code this}.
         */
        public MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder fieldId(final Long fieldId) {
            this.fieldId = fieldId;
            return this;
        }

        /**
         * 表单页 id（多 Tab）
         * @return {@code this}.
         */
        public MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder pageId(final Long pageId) {
            this.pageId = pageId;
            return this;
        }

        /**
         * 多行块下每一行答案实例 id（PageFieldBo.id）
         * @return {@code this}.
         */
        public MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder formAnswerId(final Long formAnswerId) {
            this.formAnswerId = formAnswerId;
            return this;
        }

        /**
         * 该项简要说明（可选）
         * @return {@code this}.
         */
        public MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder remark(final String remark) {
            this.remark = remark;
            return this;
        }

        public MaterialRejectFieldMarkDto build() {
            return new MaterialRejectFieldMarkDto(this.fieldId, this.pageId, this.formAnswerId, this.remark);
        }

        @Override
        public String toString() {
            return "MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder(fieldId=" + this.fieldId + ", pageId=" + this.pageId + ", formAnswerId=" + this.formAnswerId + ", remark=" + this.remark + ")";
        }
    }

    public static MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder builder() {
        return new MaterialRejectFieldMarkDto.MaterialRejectFieldMarkDtoBuilder();
    }

    /**
     * 表单字段模板 id
     */
    public Long getFieldId() {
        return this.fieldId;
    }

    /**
     * 表单页 id（多 Tab）
     */
    public Long getPageId() {
        return this.pageId;
    }

    /**
     * 多行块下每一行答案实例 id（PageFieldBo.id）
     */
    public Long getFormAnswerId() {
        return this.formAnswerId;
    }

    /**
     * 该项简要说明（可选）
     */
    public String getRemark() {
        return this.remark;
    }

    /**
     * 表单字段模板 id
     */
    public void setFieldId(final Long fieldId) {
        this.fieldId = fieldId;
    }

    /**
     * 表单页 id（多 Tab）
     */
    public void setPageId(final Long pageId) {
        this.pageId = pageId;
    }

    /**
     * 多行块下每一行答案实例 id（PageFieldBo.id）
     */
    public void setFormAnswerId(final Long formAnswerId) {
        this.formAnswerId = formAnswerId;
    }

    /**
     * 该项简要说明（可选）
     */
    public void setRemark(final String remark) {
        this.remark = remark;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MaterialRejectFieldMarkDto)) return false;
        final MaterialRejectFieldMarkDto other = (MaterialRejectFieldMarkDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fieldId = this.getFieldId();
        final Object other$fieldId = other.getFieldId();
        if (this$fieldId == null ? other$fieldId != null : !this$fieldId.equals(other$fieldId)) return false;
        final Object this$pageId = this.getPageId();
        final Object other$pageId = other.getPageId();
        if (this$pageId == null ? other$pageId != null : !this$pageId.equals(other$pageId)) return false;
        final Object this$formAnswerId = this.getFormAnswerId();
        final Object other$formAnswerId = other.getFormAnswerId();
        if (this$formAnswerId == null ? other$formAnswerId != null : !this$formAnswerId.equals(other$formAnswerId)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MaterialRejectFieldMarkDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fieldId = this.getFieldId();
        result = result * PRIME + ($fieldId == null ? 43 : $fieldId.hashCode());
        final Object $pageId = this.getPageId();
        result = result * PRIME + ($pageId == null ? 43 : $pageId.hashCode());
        final Object $formAnswerId = this.getFormAnswerId();
        result = result * PRIME + ($formAnswerId == null ? 43 : $formAnswerId.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MaterialRejectFieldMarkDto(fieldId=" + this.getFieldId() + ", pageId=" + this.getPageId() + ", formAnswerId=" + this.getFormAnswerId() + ", remark=" + this.getRemark() + ")";
    }

    public MaterialRejectFieldMarkDto() {
    }

    public MaterialRejectFieldMarkDto(final Long fieldId, final Long pageId, final Long formAnswerId, final String remark) {
        this.fieldId = fieldId;
        this.pageId = pageId;
        this.formAnswerId = formAnswerId;
        this.remark = remark;
    }
}
