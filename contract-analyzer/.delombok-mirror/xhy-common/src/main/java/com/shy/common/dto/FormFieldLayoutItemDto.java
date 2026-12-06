package com.shy.common.dto;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 服务内部使用：由 {@link FormFieldLayoutParamsRowDto} 解析 id 后写入持久化前的单行（id、sortOrder、width）。
 */
public class FormFieldLayoutItemDto {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotNull(message = "sortOrder不能为空")
    @Min(value = 1, message = "sortOrder须大于等于1")
    private Integer sortOrder;
    /**
     * 写入 {@code xhy_form_field.width}。
     * <ul>
     *   <li>3–100：排版宽度百分比（自定义拖宽；Console 排版保存时，老数据 1/2 会先按字段类型折成 50 或 100 再提交）</li>
     *   <li>1、2：库内历史约定（标准/双倍），接口仍兼容，其它客户端可直接写入</li>
     * </ul>
     */
    @NotNull(message = "width不能为空")
    private Integer width;

    public FormFieldLayoutItemDto() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 写入 {@code xhy_form_field.width}。
     * <ul>
     *   <li>3–100：排版宽度百分比（自定义拖宽；Console 排版保存时，老数据 1/2 会先按字段类型折成 50 或 100 再提交）</li>
     *   <li>1、2：库内历史约定（标准/双倍），接口仍兼容，其它客户端可直接写入</li>
     * </ul>
     */
    public Integer getWidth() {
        return this.width;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    /**
     * 写入 {@code xhy_form_field.width}。
     * <ul>
     *   <li>3–100：排版宽度百分比（自定义拖宽；Console 排版保存时，老数据 1/2 会先按字段类型折成 50 或 100 再提交）</li>
     *   <li>1、2：库内历史约定（标准/双倍），接口仍兼容，其它客户端可直接写入</li>
     * </ul>
     */
    public void setWidth(final Integer width) {
        this.width = width;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof FormFieldLayoutItemDto)) return false;
        final FormFieldLayoutItemDto other = (FormFieldLayoutItemDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$width = this.getWidth();
        final Object other$width = other.getWidth();
        if (this$width == null ? other$width != null : !this$width.equals(other$width)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof FormFieldLayoutItemDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $width = this.getWidth();
        result = result * PRIME + ($width == null ? 43 : $width.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "FormFieldLayoutItemDto(id=" + this.getId() + ", sortOrder=" + this.getSortOrder() + ", width=" + this.getWidth() + ")";
    }
}
