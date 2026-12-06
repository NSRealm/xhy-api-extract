package com.shy.db.vo;

/**
 * 官网活动类型（活动分类）展示项。
 * <p>
 * 供官网活动列表页的类型行使用：只暴露前端展示需要的字段，不直接返回 {@link com.shy.db.entity.XhyClassification} 实体，
 * 避免把 shId、deleted、createTime 等内部字段带到公开接口。
 */
public class PcActivityTagVo {
    /**
     * 活动分类 id（= 列表接口的 categorySn 入参）
     */
    private Integer id;
    /**
     * 分类名称
     */
    private String tagName;
    /**
     * 上级分类 id（0 表示一级）
     */
    private Integer parentId;
    /**
     * 排序号
     */
    private Integer sortOrder;

    public PcActivityTagVo() {
    }

    /**
     * 活动分类 id（= 列表接口的 categorySn 入参）
     */
    public Integer getId() {
        return this.id;
    }

    /**
     * 分类名称
     */
    public String getTagName() {
        return this.tagName;
    }

    /**
     * 上级分类 id（0 表示一级）
     */
    public Integer getParentId() {
        return this.parentId;
    }

    /**
     * 排序号
     */
    public Integer getSortOrder() {
        return this.sortOrder;
    }

    /**
     * 活动分类 id（= 列表接口的 categorySn 入参）
     */
    public void setId(final Integer id) {
        this.id = id;
    }

    /**
     * 分类名称
     */
    public void setTagName(final String tagName) {
        this.tagName = tagName;
    }

    /**
     * 上级分类 id（0 表示一级）
     */
    public void setParentId(final Integer parentId) {
        this.parentId = parentId;
    }

    /**
     * 排序号
     */
    public void setSortOrder(final Integer sortOrder) {
        this.sortOrder = sortOrder;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PcActivityTagVo)) return false;
        final PcActivityTagVo other = (PcActivityTagVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$parentId = this.getParentId();
        final Object other$parentId = other.getParentId();
        if (this$parentId == null ? other$parentId != null : !this$parentId.equals(other$parentId)) return false;
        final Object this$sortOrder = this.getSortOrder();
        final Object other$sortOrder = other.getSortOrder();
        if (this$sortOrder == null ? other$sortOrder != null : !this$sortOrder.equals(other$sortOrder)) return false;
        final Object this$tagName = this.getTagName();
        final Object other$tagName = other.getTagName();
        if (this$tagName == null ? other$tagName != null : !this$tagName.equals(other$tagName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PcActivityTagVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $parentId = this.getParentId();
        result = result * PRIME + ($parentId == null ? 43 : $parentId.hashCode());
        final Object $sortOrder = this.getSortOrder();
        result = result * PRIME + ($sortOrder == null ? 43 : $sortOrder.hashCode());
        final Object $tagName = this.getTagName();
        result = result * PRIME + ($tagName == null ? 43 : $tagName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PcActivityTagVo(id=" + this.getId() + ", tagName=" + this.getTagName() + ", parentId=" + this.getParentId() + ", sortOrder=" + this.getSortOrder() + ")";
    }
}
