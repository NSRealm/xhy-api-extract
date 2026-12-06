package com.shy.common.bo;

/**
 * 分支机构栏目展示
 */
public class BranchColumnConfig {
    private Boolean isShow;
    private String label;
    private String text;
    /**
     * 栏目分类编号
     */
    private Integer categorySn;
    /**
     * 栏目类型 com.shy.db.enums.BranchColumnTypeEnum
     */
    private Integer type;

    public BranchColumnConfig() {
    }

    public Boolean getIsShow() {
        return this.isShow;
    }

    public String getLabel() {
        return this.label;
    }

    public String getText() {
        return this.text;
    }

    /**
     * 栏目分类编号
     */
    public Integer getCategorySn() {
        return this.categorySn;
    }

    /**
     * 栏目类型 com.shy.db.enums.BranchColumnTypeEnum
     */
    public Integer getType() {
        return this.type;
    }

    public void setIsShow(final Boolean isShow) {
        this.isShow = isShow;
    }

    public void setLabel(final String label) {
        this.label = label;
    }

    public void setText(final String text) {
        this.text = text;
    }

    /**
     * 栏目分类编号
     */
    public void setCategorySn(final Integer categorySn) {
        this.categorySn = categorySn;
    }

    /**
     * 栏目类型 com.shy.db.enums.BranchColumnTypeEnum
     */
    public void setType(final Integer type) {
        this.type = type;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BranchColumnConfig)) return false;
        final BranchColumnConfig other = (BranchColumnConfig) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$isShow = this.getIsShow();
        final Object other$isShow = other.getIsShow();
        if (this$isShow == null ? other$isShow != null : !this$isShow.equals(other$isShow)) return false;
        final Object this$categorySn = this.getCategorySn();
        final Object other$categorySn = other.getCategorySn();
        if (this$categorySn == null ? other$categorySn != null : !this$categorySn.equals(other$categorySn)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        final Object this$text = this.getText();
        final Object other$text = other.getText();
        if (this$text == null ? other$text != null : !this$text.equals(other$text)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BranchColumnConfig;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $isShow = this.getIsShow();
        result = result * PRIME + ($isShow == null ? 43 : $isShow.hashCode());
        final Object $categorySn = this.getCategorySn();
        result = result * PRIME + ($categorySn == null ? 43 : $categorySn.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        final Object $text = this.getText();
        result = result * PRIME + ($text == null ? 43 : $text.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BranchColumnConfig(isShow=" + this.getIsShow() + ", label=" + this.getLabel() + ", text=" + this.getText() + ", categorySn=" + this.getCategorySn() + ", type=" + this.getType() + ")";
    }
}
