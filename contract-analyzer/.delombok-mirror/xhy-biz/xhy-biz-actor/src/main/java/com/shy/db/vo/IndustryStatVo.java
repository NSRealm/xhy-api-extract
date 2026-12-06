package com.shy.db.vo;

public class IndustryStatVo {
    private String industry;
    private Integer num;

    public IndustryStatVo() {
    }

    public String getIndustry() {
        return this.industry;
    }

    public Integer getNum() {
        return this.num;
    }

    public void setIndustry(final String industry) {
        this.industry = industry;
    }

    public void setNum(final Integer num) {
        this.num = num;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof IndustryStatVo)) return false;
        final IndustryStatVo other = (IndustryStatVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$num = this.getNum();
        final Object other$num = other.getNum();
        if (this$num == null ? other$num != null : !this$num.equals(other$num)) return false;
        final Object this$industry = this.getIndustry();
        final Object other$industry = other.getIndustry();
        if (this$industry == null ? other$industry != null : !this$industry.equals(other$industry)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof IndustryStatVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $num = this.getNum();
        result = result * PRIME + ($num == null ? 43 : $num.hashCode());
        final Object $industry = this.getIndustry();
        result = result * PRIME + ($industry == null ? 43 : $industry.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "IndustryStatVo(industry=" + this.getIndustry() + ", num=" + this.getNum() + ")";
    }
}
