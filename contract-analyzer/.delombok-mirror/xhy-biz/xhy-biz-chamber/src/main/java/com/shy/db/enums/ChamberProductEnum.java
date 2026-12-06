package com.shy.db.enums;

/**
 * 协会产品等级
 */
public enum ChamberProductEnum {
    NORMAL(0, "普通版", GoodsEnum.PRODUCT_CHARGE_NORMAL), PREMIUM(1, "高级版", GoodsEnum.PRODUCT_CHARGE_PREMIUM), ULTIMATE(2, "旗舰版", GoodsEnum.PRODUCT_CHARGE_ULTIMATE);
    private final Integer productId;
    private final String description;
    private final GoodsEnum goodsEnum;

    public static ChamberProductEnum getByProductId(Integer productId) {
        for (ChamberProductEnum enu : ChamberProductEnum.values()) {
            if (enu.productId.equals(productId)) {
                return enu;
            }
        }
        return null;
    }

    public static ChamberProductEnum getByGoodsId(Integer goodsId) {
        for (ChamberProductEnum enu : ChamberProductEnum.values()) {
            if (enu.goodsEnum.getGoodsId().equals(goodsId)) {
                return enu;
            }
        }
        return null;
    }

    public Integer getProductId() {
        return this.productId;
    }

    public String getDescription() {
        return this.description;
    }

    public GoodsEnum getGoodsEnum() {
        return this.goodsEnum;
    }

    private ChamberProductEnum(final Integer productId, final String description, final GoodsEnum goodsEnum) {
        this.productId = productId;
        this.description = description;
        this.goodsEnum = goodsEnum;
    }
}
