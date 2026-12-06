package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_chamber_order_item`")
public class XhyChamberOrderItem implements Serializable {
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "`order_id`")
    private Integer orderId;
    @Column(name = "`goods_id`")
    private Integer goodsId;
    @Column(name = "`goods_name`")
    private String goodsName;
    @Column(name = "`buy_num`")
    private BigDecimal buyNum;
    /**
     * 原始购买数量/单位快照，避免月数经过小数年截断后丢失。
     */
    @Column(name = "`origin_num`")
    private BigDecimal purchaseQuantity;
    @Column(name = "`buy_unit`")
    private String purchaseUnit;
    @Column(name = "`goods_price`")
    private BigDecimal goodsPrice;
    @Column(name = "`total_fee`")
    private BigDecimal totalFee;
    @Column(name = "`contract_expire_time`")
    private Date contractExpireTime;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    private static final long serialVersionUID = 1L;

    public XhyChamberOrderItem() {
    }

    public Integer getId() {
        return this.id;
    }

    public Integer getOrderId() {
        return this.orderId;
    }

    public Integer getGoodsId() {
        return this.goodsId;
    }

    public String getGoodsName() {
        return this.goodsName;
    }

    public BigDecimal getBuyNum() {
        return this.buyNum;
    }

    /**
     * 原始购买数量/单位快照，避免月数经过小数年截断后丢失。
     */
    public BigDecimal getPurchaseQuantity() {
        return this.purchaseQuantity;
    }

    public String getPurchaseUnit() {
        return this.purchaseUnit;
    }

    public BigDecimal getGoodsPrice() {
        return this.goodsPrice;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public Date getContractExpireTime() {
        return this.contractExpireTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Integer id) {
        this.id = id;
    }

    public void setOrderId(final Integer orderId) {
        this.orderId = orderId;
    }

    public void setGoodsId(final Integer goodsId) {
        this.goodsId = goodsId;
    }

    public void setGoodsName(final String goodsName) {
        this.goodsName = goodsName;
    }

    public void setBuyNum(final BigDecimal buyNum) {
        this.buyNum = buyNum;
    }

    /**
     * 原始购买数量/单位快照，避免月数经过小数年截断后丢失。
     */
    public void setPurchaseQuantity(final BigDecimal purchaseQuantity) {
        this.purchaseQuantity = purchaseQuantity;
    }

    public void setPurchaseUnit(final String purchaseUnit) {
        this.purchaseUnit = purchaseUnit;
    }

    public void setGoodsPrice(final BigDecimal goodsPrice) {
        this.goodsPrice = goodsPrice;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setContractExpireTime(final Date contractExpireTime) {
        this.contractExpireTime = contractExpireTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyChamberOrderItem)) return false;
        final XhyChamberOrderItem other = (XhyChamberOrderItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$orderId = this.getOrderId();
        final Object other$orderId = other.getOrderId();
        if (this$orderId == null ? other$orderId != null : !this$orderId.equals(other$orderId)) return false;
        final Object this$goodsId = this.getGoodsId();
        final Object other$goodsId = other.getGoodsId();
        if (this$goodsId == null ? other$goodsId != null : !this$goodsId.equals(other$goodsId)) return false;
        final Object this$goodsName = this.getGoodsName();
        final Object other$goodsName = other.getGoodsName();
        if (this$goodsName == null ? other$goodsName != null : !this$goodsName.equals(other$goodsName)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$purchaseQuantity = this.getPurchaseQuantity();
        final Object other$purchaseQuantity = other.getPurchaseQuantity();
        if (this$purchaseQuantity == null ? other$purchaseQuantity != null : !this$purchaseQuantity.equals(other$purchaseQuantity)) return false;
        final Object this$purchaseUnit = this.getPurchaseUnit();
        final Object other$purchaseUnit = other.getPurchaseUnit();
        if (this$purchaseUnit == null ? other$purchaseUnit != null : !this$purchaseUnit.equals(other$purchaseUnit)) return false;
        final Object this$goodsPrice = this.getGoodsPrice();
        final Object other$goodsPrice = other.getGoodsPrice();
        if (this$goodsPrice == null ? other$goodsPrice != null : !this$goodsPrice.equals(other$goodsPrice)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$contractExpireTime = this.getContractExpireTime();
        final Object other$contractExpireTime = other.getContractExpireTime();
        if (this$contractExpireTime == null ? other$contractExpireTime != null : !this$contractExpireTime.equals(other$contractExpireTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyChamberOrderItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $orderId = this.getOrderId();
        result = result * PRIME + ($orderId == null ? 43 : $orderId.hashCode());
        final Object $goodsId = this.getGoodsId();
        result = result * PRIME + ($goodsId == null ? 43 : $goodsId.hashCode());
        final Object $goodsName = this.getGoodsName();
        result = result * PRIME + ($goodsName == null ? 43 : $goodsName.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $purchaseQuantity = this.getPurchaseQuantity();
        result = result * PRIME + ($purchaseQuantity == null ? 43 : $purchaseQuantity.hashCode());
        final Object $purchaseUnit = this.getPurchaseUnit();
        result = result * PRIME + ($purchaseUnit == null ? 43 : $purchaseUnit.hashCode());
        final Object $goodsPrice = this.getGoodsPrice();
        result = result * PRIME + ($goodsPrice == null ? 43 : $goodsPrice.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $contractExpireTime = this.getContractExpireTime();
        result = result * PRIME + ($contractExpireTime == null ? 43 : $contractExpireTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyChamberOrderItem(id=" + this.getId() + ", orderId=" + this.getOrderId() + ", goodsId=" + this.getGoodsId() + ", goodsName=" + this.getGoodsName() + ", buyNum=" + this.getBuyNum() + ", purchaseQuantity=" + this.getPurchaseQuantity() + ", purchaseUnit=" + this.getPurchaseUnit() + ", goodsPrice=" + this.getGoodsPrice() + ", totalFee=" + this.getTotalFee() + ", contractExpireTime=" + this.getContractExpireTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
