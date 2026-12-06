package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting3 extends ModuleSetting2 {
    // {"title": "文章列表", "hasMore": 1, "moreTag": "更多", "showTime": 1, "categorySn": [[13]], "moduleWidth": "61.8%", "articleGroupStyle": 1}
    private Integer showTime = 1;

    public ModuleSetting3() {
    }

    public Integer getShowTime() {
        return this.showTime;
    }

    public void setShowTime(final Integer showTime) {
        this.showTime = showTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting3)) return false;
        final ModuleSetting3 other = (ModuleSetting3) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$showTime = this.getShowTime();
        final Object other$showTime = other.getShowTime();
        if (this$showTime == null ? other$showTime != null : !this$showTime.equals(other$showTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting3;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $showTime = this.getShowTime();
        result = result * PRIME + ($showTime == null ? 43 : $showTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting3(showTime=" + this.getShowTime() + ")";
    }
}
