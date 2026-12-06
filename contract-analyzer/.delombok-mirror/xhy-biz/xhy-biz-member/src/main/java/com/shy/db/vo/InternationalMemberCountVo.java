package com.shy.db.vo;

/**
 * 国际会员统计 VO - 按国际代码聚合单位会员数量
 */
public class InternationalMemberCountVo {
    /**
     * 国际区号（纯数字，如 86、81）
     */
    private String code;
    /**
     * 国家/地区名称（用于地图展示）
     */
    private String name;
    /**
     * 会员数量
     */
    private Integer count;

    public InternationalMemberCountVo() {
    }

    /**
     * 国际区号（纯数字，如 86、81）
     */
    public String getCode() {
        return this.code;
    }

    /**
     * 国家/地区名称（用于地图展示）
     */
    public String getName() {
        return this.name;
    }

    /**
     * 会员数量
     */
    public Integer getCount() {
        return this.count;
    }

    /**
     * 国际区号（纯数字，如 86、81）
     */
    public void setCode(final String code) {
        this.code = code;
    }

    /**
     * 国家/地区名称（用于地图展示）
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 会员数量
     */
    public void setCount(final Integer count) {
        this.count = count;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof InternationalMemberCountVo)) return false;
        final InternationalMemberCountVo other = (InternationalMemberCountVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$count = this.getCount();
        final Object other$count = other.getCount();
        if (this$count == null ? other$count != null : !this$count.equals(other$count)) return false;
        final Object this$code = this.getCode();
        final Object other$code = other.getCode();
        if (this$code == null ? other$code != null : !this$code.equals(other$code)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof InternationalMemberCountVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $count = this.getCount();
        result = result * PRIME + ($count == null ? 43 : $count.hashCode());
        final Object $code = this.getCode();
        result = result * PRIME + ($code == null ? 43 : $code.hashCode());
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "InternationalMemberCountVo(code=" + this.getCode() + ", name=" + this.getName() + ", count=" + this.getCount() + ")";
    }
}
