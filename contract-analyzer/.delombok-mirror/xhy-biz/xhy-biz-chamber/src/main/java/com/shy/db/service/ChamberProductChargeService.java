package com.shy.db.service;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 商会产品/短信计费业务接口（chamber 域）：产品缴费回写、短信余额变更、购买类型判定。
 * 原 OrderServiceImpl 中直接操作 zp_chamber 的编排逻辑上提至此（chamber 域持商会配置数据）。
 *
 * @author lxl
 */
public interface ChamberProductChargeService {

    /**
     * 产品缴费回写：按主商品续费年数推进商会产品到期时间并回写产品等级。
     *
     * @param purchaseType 购买类型 1-新购 2-续费（新购时只回写产品等级，不推进到期时间）
     */
    void dealProductCharge(Integer shId, Integer productGoodsId, BigDecimal renewalYears, Date contractExpireSnap, Integer purchaseType);

    /**
     * 商会短信余额变更（正数增加、负数扣减）。
     */
    void reduceSmsNumber(Integer shId, Integer number);

    /**
     * 按首次合同开始时间判定购买类型：1 新购（一年内）、2 续费；无数据返回 null。
     */
    Integer resolvePurchaseTypeByFirstContractStart(Integer shId);
}
