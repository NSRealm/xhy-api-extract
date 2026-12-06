package com.shy.common.vo;

import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2026年02月27日 10:17:00
 */
public class CategoryVo {
    private String categoryName;
    private Integer id;
    private List<CategoryVo> list;

    public CategoryVo() {
    }

    public String getCategoryName() {
        return this.categoryName;
    }

    public Integer getId() {
        return this.id;
    }

    public List<CategoryVo> getList() {
        return this.list;
    }

    public void setCategoryName(final String categoryName) {
        this.categoryName = categoryName;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setList(final List<CategoryVo> list) {
        this.list = list;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CategoryVo)) return false;
        final CategoryVo other = (CategoryVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$categoryName = this.getCategoryName();
        final Object other$categoryName = other.getCategoryName();
        if (this$categoryName == null ? other$categoryName != null : !this$categoryName.equals(other$categoryName)) return false;
        final Object this$list = this.getList();
        final Object other$list = other.getList();
        if (this$list == null ? other$list != null : !this$list.equals(other$list)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CategoryVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $categoryName = this.getCategoryName();
        result = result * PRIME + ($categoryName == null ? 43 : $categoryName.hashCode());
        final Object $list = this.getList();
        result = result * PRIME + ($list == null ? 43 : $list.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CategoryVo(categoryName=" + this.getCategoryName() + ", id=" + this.getId() + ", list=" + this.getList() + ")";
    }
}
