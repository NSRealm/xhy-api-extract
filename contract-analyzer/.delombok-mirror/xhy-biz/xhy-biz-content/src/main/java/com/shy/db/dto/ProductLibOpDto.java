package com.shy.db.dto;

import java.io.Serializable;

/**
 * 产品库单条操作入参（上下线 / 置顶 / 删除）。
 */
public class ProductLibOpDto implements Serializable {
    private Integer shId;
    private Long id;
    private Boolean online;
    private Boolean onTop;
    private static final long serialVersionUID = 1L;

    public ProductLibOpDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getId() {
        return this.id;
    }

    public Boolean getOnline() {
        return this.online;
    }

    public Boolean getOnTop() {
        return this.onTop;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setOnline(final Boolean online) {
        this.online = online;
    }

    public void setOnTop(final Boolean onTop) {
        this.onTop = onTop;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ProductLibOpDto)) return false;
        final ProductLibOpDto other = (ProductLibOpDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$online = this.getOnline();
        final Object other$online = other.getOnline();
        if (this$online == null ? other$online != null : !this$online.equals(other$online)) return false;
        final Object this$onTop = this.getOnTop();
        final Object other$onTop = other.getOnTop();
        if (this$onTop == null ? other$onTop != null : !this$onTop.equals(other$onTop)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ProductLibOpDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $online = this.getOnline();
        result = result * PRIME + ($online == null ? 43 : $online.hashCode());
        final Object $onTop = this.getOnTop();
        result = result * PRIME + ($onTop == null ? 43 : $onTop.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ProductLibOpDto(shId=" + this.getShId() + ", id=" + this.getId() + ", online=" + this.getOnline() + ", onTop=" + this.getOnTop() + ")";
    }
}
