package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting16 {
    // {"hasMore": 1, "moreTag": "了解更多 →", "categorySn": [[13]]}
    private Integer hasMore;
    private String moreTag;
    private String categorySn;

    public ModuleSetting16() {
    }

    public Integer getHasMore() {
        return this.hasMore;
    }

    public String getMoreTag() {
        return this.moreTag;
    }

    public String getCategorySn() {
        return this.categorySn;
    }

    public void setHasMore(final Integer hasMore) {
        this.hasMore = hasMore;
    }

    public void setMoreTag(final String moreTag) {
        this.moreTag = moreTag;
    }

    public void setCategorySn(final String categorySn) {
        this.categorySn = categorySn;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting16)) return false;
        final ModuleSetting16 other = (ModuleSetting16) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasMore = this.getHasMore();
        final Object other$hasMore = other.getHasMore();
        if (this$hasMore == null ? other$hasMore != null : !this$hasMore.equals(other$hasMore)) return false;
        final Object this$moreTag = this.getMoreTag();
        final Object other$moreTag = other.getMoreTag();
        if (this$moreTag == null ? other$moreTag != null : !this$moreTag.equals(other$moreTag)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting16;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasMore = this.getHasMore();
        result = result * PRIME + ($hasMore == null ? 43 : $hasMore.hashCode());
        final Object $moreTag = this.getMoreTag();
        result = result * PRIME + ($moreTag == null ? 43 : $moreTag.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting16(hasMore=" + this.getHasMore() + ", moreTag=" + this.getMoreTag() + ", categorySn=" + this.getCategorySn() + ")";
    }
}
