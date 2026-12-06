package com.shy.db.vo;

/**
 * 证书分类「列表字段」的可选字段（分类下各模板字段的交集）。
 * <p>
 * key 是三层键（pool/prop/name），不是字段 id —— 分类下各模板的自定义字段 id 各不相同，
 * 只有逻辑键才能在模板之间对齐。
 */
public class CertClassificationFieldCandidateVo {
    /**
     * 三层键：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    private String key;
    /**
     * 字段名称（表头展示用）
     */
    private String label;

    public CertClassificationFieldCandidateVo() {
    }

    /**
     * 三层键：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    public String getKey() {
        return this.key;
    }

    /**
     * 字段名称（表头展示用）
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * 三层键：pool:{池字段id} / prop:{静态字段属性} / name:{字段名}
     */
    public void setKey(final String key) {
        this.key = key;
    }

    /**
     * 字段名称（表头展示用）
     */
    public void setLabel(final String label) {
        this.label = label;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertClassificationFieldCandidateVo)) return false;
        final CertClassificationFieldCandidateVo other = (CertClassificationFieldCandidateVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$key = this.getKey();
        final Object other$key = other.getKey();
        if (this$key == null ? other$key != null : !this$key.equals(other$key)) return false;
        final Object this$label = this.getLabel();
        final Object other$label = other.getLabel();
        if (this$label == null ? other$label != null : !this$label.equals(other$label)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertClassificationFieldCandidateVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $key = this.getKey();
        result = result * PRIME + ($key == null ? 43 : $key.hashCode());
        final Object $label = this.getLabel();
        result = result * PRIME + ($label == null ? 43 : $label.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertClassificationFieldCandidateVo(key=" + this.getKey() + ", label=" + this.getLabel() + ")";
    }
}
