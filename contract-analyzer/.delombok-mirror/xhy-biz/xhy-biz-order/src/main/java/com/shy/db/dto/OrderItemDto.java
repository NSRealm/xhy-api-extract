package com.shy.db.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单明细 DTO，用于多产品订单
 *
 * @author system
 */
@Schema(description = "订单明细")
public class OrderItemDto implements Serializable {
    @NotNull(message = "goodsId不能为空")
    @Schema(description = "商品ID，如 610/620/630/710/810/910 等")
    private Integer goodsId;
    @Schema(description = "购买数量/续费年数（支持小数，如 0.5 表示半年）")
    @NotNull(message = "chargeTime不能为空")
    @DecimalMin(value = "0.01", message = "购买数量必须大于0")
    private BigDecimal chargeTime;
    // 新版系统服务费保存录入事实；旧客户端不传时保持原年数量契约。
    @Schema(description = "原始购买数量，与purchaseUnit成对提供")
    private BigDecimal purchaseQuantity;
    @Schema(description = "原始购买单位：年/月")
    private String purchaseUnit;
    @Schema(description = "该明细总金额")
    @NotNull(message = "chargeAmount不能为空")
    private BigDecimal chargeAmount;
    /**
     * 自定义商品/发票行名称，可选。用于 goodsId=1110（其它）等需在前端填写项目名称的场景；
     * 不传时订单明细与开票仍按 {@link com.shy.db.enums.GoodsEnum} 默认名称处理。
     */
    @Schema(description = "自定义项目名称（如其它类商品），可选")
    private String goodsName;
    /**
     * SaaS(610/620/630) 约定合同到期日，格式 yyyy-MM-dd。
     * 付费开票「到期时间」手工调整后传此字段；确认到账时优先据此更新协会合同到期；不传则按原合同到期+购买年数推算。
     */
    @Schema(description = "SaaS 约定合同到期 yyyy-MM-dd，可选；确认到账优先采用")
    private Date contractExpireTime;
    private static final long serialVersionUID = 1L;

    public OrderItemDto() {
    }

    public Integer getGoodsId() {
        return this.goodsId;
    }

    public BigDecimal getChargeTime() {
        return this.chargeTime;
    }

    public BigDecimal getPurchaseQuantity() {
        return this.purchaseQuantity;
    }

    public String getPurchaseUnit() {
        return this.purchaseUnit;
    }

    public BigDecimal getChargeAmount() {
        return this.chargeAmount;
    }

    /**
     * 自定义商品/发票行名称，可选。用于 goodsId=1110（其它）等需在前端填写项目名称的场景；
     * 不传时订单明细与开票仍按 {@link com.shy.db.enums.GoodsEnum} 默认名称处理。
     */
    public String getGoodsName() {
        return this.goodsName;
    }

    /**
     * SaaS(610/620/630) 约定合同到期日，格式 yyyy-MM-dd。
     * 付费开票「到期时间」手工调整后传此字段；确认到账时优先据此更新协会合同到期；不传则按原合同到期+购买年数推算。
     */
    public Date getContractExpireTime() {
        return this.contractExpireTime;
    }

    public void setGoodsId(final Integer goodsId) {
        this.goodsId = goodsId;
    }

    public void setChargeTime(final BigDecimal chargeTime) {
        this.chargeTime = chargeTime;
    }

    public void setPurchaseQuantity(final BigDecimal purchaseQuantity) {
        this.purchaseQuantity = purchaseQuantity;
    }

    public void setPurchaseUnit(final String purchaseUnit) {
        this.purchaseUnit = purchaseUnit;
    }

    public void setChargeAmount(final BigDecimal chargeAmount) {
        this.chargeAmount = chargeAmount;
    }

    /**
     * 自定义商品/发票行名称，可选。用于 goodsId=1110（其它）等需在前端填写项目名称的场景；
     * 不传时订单明细与开票仍按 {@link com.shy.db.enums.GoodsEnum} 默认名称处理。
     */
    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    /**
     * SaaS(610/620/630) 约定合同到期日，格式 yyyy-MM-dd。
     * 付费开票「到期时间」手工调整后传此字段；确认到账时优先据此更新协会合同到期；不传则按原合同到期+购买年数推算。
     */
    public void setContractExpireTime(final Date contractExpireTime) {
        this.contractExpireTime = contractExpireTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof OrderItemDto)) return false;
        final OrderItemDto other = (OrderItemDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$goodsId = this.getGoodsId();
        final Object other$goodsId = other.getGoodsId();
        if (this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId)) return false;
        final Object this$chargeTime = this.getChargeTime();
        final Object other$chargeTime = other.getChargeTime();
        if (this$chargeTime == null ? other$chargeTime != null : !this$chargeTime.equals(other$chargeTime)) return false;
        final Object this$purchaseQuantity = this.getPurchaseQuantity();
        final Object other$purchaseQuantity = other.getPurchaseQuantity();
        if (this$purchaseQuantity == null ? other$purchaseQuantity != null : !this$purchaseQuantity.equals(other$purchaseQuantity)) return false;
        final Object this$purchaseUnit = this.getPurchaseUnit();
        final Object other$purchaseUnit = other.getPurchaseUnit();
        if (this$purchaseUnit == null ? other$purchaseUnit != null : !this$purchaseUnit.equals(other$purchaseUnit)) return false;
        final Object this$chargeAmount = this.getChargeAmount();
        final Object other$chargeAmount = other.getChargeAmount();
        if (this$chargeAmount == null ? other$chargeAmount != null : !this$chargeAmount.equals(other$chargeAmount)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$contractExpireTime = this.getContractExpireTime();
        final Object other$contractExpireTime = other.getContractExpireTime();
        if (this$contractExpireTime == null ? other$contractExpireTime != null : !this$contractExpireTime.equals(other$contractExpireTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof OrderItemDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $goodsId = this.getGoodsId();
        result = result * PRIME + ($goodsId == null ? 43 : $goodsId.hashCode());
        final Object $chargeTime = this.getChargeTime();
        result = result * PRIME + ($chargeTime == null ? 43 : $chargeTime.hashCode());
        final Object $purchaseQuantity = this.getPurchaseQuantity();
        result = result * PRIME + ($purchaseQuantity == null ? 43 : $purchaseQuantity.hashCode());
        final Object $purchaseUnit = this.getPurchaseUnit();
        result = result * PRIME + ($purchaseUnit == null ? 43 : $purchaseUnit.hashCode());
        final Object $chargeAmount = this.getChargeAmount();
        result = result * PRIME + ($chargeAmount == null ? 43 : $chargeAmount.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $contractExpireTime = this.getContractExpireTime();
        result = result * PRIME + ($contractExpireTime == null ? 43 : $contractExpireTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "OrderItemDto(goodsId=" + this.getGoodsId() + ", chargeTime=" + this.getChargeTime() + ", purchaseQuantity=" + this.getPurchaseQuantity() + ", purchaseUnit=" + this.getPurchaseUnit() + ", chargeAmount=" + this.getChargeAmount() + ", goodsName=" + this.getGoodsName() + ", contractExpireTime=" + this.getContractExpireTime() + ")";
    }
}
