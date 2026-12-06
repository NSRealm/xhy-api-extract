package com.shy.pcWeb.dto;

/**
 * @author lxl
 * @Description
 * @createTime 2023年08月21日 11:36:00
 */
public class ModuleSetting5 extends ModuleSetting4 {
    //    {"title": "图片轮播", "hasMore": 0, "moreTag": "", "categorySn": [[73]], "moduleWidth": "100%", "titlePosition": 1, "articleGroupStyle": 1}
    private Integer titlePosition;

    public ModuleSetting5() {
    }

    public Integer getTitlePosition() {
        return this.titlePosition;
    }

    public void setTitlePosition(final Integer titlePosition) {
        this.titlePosition = titlePosition;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ModuleSetting5)) return false;
        final ModuleSetting5 other = (ModuleSetting5) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$titlePosition = this.getTitlePosition();
        final Object other$titlePosition = other.getTitlePosition();
        if (this$titlePosition == null ? other$titlePosition != null : !this$titlePosition.equals(other$titlePosition)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ModuleSetting5;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $titlePosition = this.getTitlePosition();
        result = result * PRIME + ($titlePosition == null ? 43 : $titlePosition.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ModuleSetting5(titlePosition=" + this.getTitlePosition() + ")";
    }
}
