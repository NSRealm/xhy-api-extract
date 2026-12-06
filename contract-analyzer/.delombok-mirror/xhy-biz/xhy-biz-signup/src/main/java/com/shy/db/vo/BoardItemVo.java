package com.shy.db.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 活动看板饼图通用条目
 * @author xhy
 */
public class BoardItemVo implements Serializable {
    /**
     * 分组名称（如：自报名、推荐人A、微信支付）
     */
    private String name;
    /**
     * 分组值（数量或金额，金额饼图为订单金额元）
     */
    private BigDecimal value;
    private static final long serialVersionUID = 1L;

    /**
     * 分组名称（如：自报名、推荐人A、微信支付）
     */
    public String getName() {
        return this.name;
    }

    /**
     * 分组值（数量或金额，金额饼图为订单金额元）
     */
    public BigDecimal getValue() {
        return this.value;
    }

    /**
     * 分组名称（如：自报名、推荐人A、微信支付）
     */
    public void setName(final String name) {
        this.name = name;
    }

    /**
     * 分组值（数量或金额，金额饼图为订单金额元）
     */
    public void setValue(final BigDecimal value) {
        this.value = value;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BoardItemVo)) return false;
        final BoardItemVo other = (BoardItemVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$name = this.getName();
        final Object other$name = other.getName();
        if (this$name == null ? other$name != null : !this$name.equals(other$name)) return false;
        final Object this$value = this.getValue();
        final Object other$value = other.getValue();
        if (this$value == null ? other$value != null : !this$value.equals(other$value)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BoardItemVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $name = this.getName();
        result = result * PRIME + ($name == null ? 43 : $name.hashCode());
        final Object $value = this.getValue();
        result = result * PRIME + ($value == null ? 43 : $value.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BoardItemVo(name=" + this.getName() + ", value=" + this.getValue() + ")";
    }

    public BoardItemVo() {
    }

    public BoardItemVo(final String name, final BigDecimal value) {
        this.name = name;
        this.value = value;
    }
}
