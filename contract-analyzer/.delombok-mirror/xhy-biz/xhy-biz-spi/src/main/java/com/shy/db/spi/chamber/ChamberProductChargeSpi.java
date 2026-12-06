package com.shy.db.spi.chamber;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商会产品/短信计费写 SPI：order 域的商会订单流程（产品续费/短信充值）需要回写商会配置
 * （zp_chamber 产品到期时间/短信余额），业务逻辑上提 chamber 域实现，order 只经 SPI 触发。
 * 依赖方向：order → spi ← chamber。
 *
 * @author lxl
 */
public interface ChamberProductChargeSpi {

    /**
     * 产品缴费回写：按主商品续费年数推进商会产品到期时间并回写产品等级。
     *
     * @param shId             商会 id
     * @param productGoodsId   产品商品 id（GoodsEnum 的产品缴费类）
     * @param renewalYears     续费年数（订单主商品购买数量）
     * @param contractExpireSnap 订单明细约定的合同到期快照（null 时按年数推算）
     * @param purchaseType     购买类型 1-新购 2-续费（新购时只回写产品等级，不推进到期时间）
     */
    default void dealProductCharge(Integer shId, Integer productGoodsId, BigDecimal renewalYears, Date contractExpireSnap, Integer purchaseType) {
    }

    /**
     * 商会短信余额变更（正数增加、负数扣减）。
     */
    default void reduceSmsNumber(Integer shId, Integer number) {
    }

    /**
     * 按首次合同开始时间判定购买类型：1 新购（一年内）、2 续费；无数据返回 null。
     */
    default Integer resolvePurchaseTypeByFirstContractStart(Integer shId) {
        return null;
    }
}
