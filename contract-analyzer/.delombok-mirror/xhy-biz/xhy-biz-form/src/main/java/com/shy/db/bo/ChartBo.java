package com.shy.db.bo;

import java.util.List;

/**
 * @author zhaoli
 * @desc
 */
public class ChartBo {
    private String title;
    // 1 折线图 2 柱状图 3 饼状图
    private Integer type;
    private String unitX;
    private String unitY;
    private Long fieldX;
    private Integer showNum;
    private List<ChartY> fieldYList;


    static class ChartY {
        private String fieldY;
        private String name;
        private String color;

        public void setFieldY(final String fieldY) {
            this.fieldY = fieldY;
        }

        public void setName(final String name) {
            this.name = name;
        }

        public void setColor(final String color) {
            this.color = color;
        }

        public String getFieldY() {
            return this.fieldY;
        }

        public String getName() {
            return this.name;
        }

        public String getColor() {
            return this.color;
        }
    }

    public ChartBo() {
    }

    public String getTitle() {
        return this.title;
    }

    public Integer getType() {
        return this.type;
    }

    public String getUnitX() {
        return this.unitX;
    }

    public String getUnitY() {
        return this.unitY;
    }

    public Long getFieldX() {
        return this.fieldX;
    }

    public Integer getShowNum() {
        return this.showNum;
    }

    public List<ChartY> getFieldYList() {
        return this.fieldYList;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setUnitX(final String unitX) {
        this.unitX = unitX;
    }

    public void setUnitY(final String unitY) {
        this.unitY = unitY;
    }

    public void setFieldX(final Long fieldX) {
        this.fieldX = fieldX;
    }

    public void setShowNum(final Integer showNum) {
        this.showNum = showNum;
    }

    public void setFieldYList(final List<ChartY> fieldYList) {
        this.fieldYList = fieldYList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ChartBo)) return false;
        final ChartBo other = (ChartBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$fieldX = this.getFieldX();
        final Object other$fieldX = other.getFieldX();
        if (this$fieldX == null ? other$fieldX != null : !this$fieldX.equals(other$fieldX)) return false;
        final Object this$showNum = this.getShowNum();
        final Object other$showNum = other.getShowNum();
        if (this$showNum == null ? other$showNum != null : !this$showNum.equals(other$showNum)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$unitX = this.getUnitX();
        final Object other$unitX = other.getUnitX();
        if (this$unitX == null ? other$unitX != null : !this$unitX.equals(other$unitX)) return false;
        final Object this$unitY = this.getUnitY();
        final Object other$unitY = other.getUnitY();
        if (this$unitY == null ? other$unitY != null : !this$unitY.equals(other$unitY)) return false;
        final Object this$fieldYList = this.getFieldYList();
        final Object other$fieldYList = other.getFieldYList();
        if (this$fieldYList == null ? other$fieldYList != null : !this$fieldYList.equals(other$fieldYList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ChartBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $fieldX = this.getFieldX();
        result = result * PRIME + ($fieldX == null ? 43 : $fieldX.hashCode());
        final Object $showNum = this.getShowNum();
        result = result * PRIME + ($showNum == null ? 43 : $showNum.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $unitX = this.getUnitX();
        result = result * PRIME + ($unitX == null ? 43 : $unitX.hashCode());
        final Object $unitY = this.getUnitY();
        result = result * PRIME + ($unitY == null ? 43 : $unitY.hashCode());
        final Object $fieldYList = this.getFieldYList();
        result = result * PRIME + ($fieldYList == null ? 43 : $fieldYList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ChartBo(title=" + this.getTitle() + ", type=" + this.getType() + ", unitX=" + this.getUnitX() + ", unitY=" + this.getUnitY() + ", fieldX=" + this.getFieldX() + ", showNum=" + this.getShowNum() + ", fieldYList=" + this.getFieldYList() + ")";
    }
}
