package com.shy.db.service;

import com.shy.db.entity.XhyCertApply;
import com.shy.db.spi.order.ShipAddressCmd;

import java.util.List;
import java.util.Map;

/**
 * 证书申领域：实体证书邮寄/申领记录。
 * <p>
 * 职责包括：申领记录创建与支付关联、生效状态更新、快递单号维护、按商会/实例查询申领列表、
 * 免费申领（零费用证书 + 收货地址）。
 */
public interface CertApplyService {

    void addApplyRecord(Integer shId, Long mcId, Long userId, Integer addressId, Integer payId);

    void freeApply(ShipAddressCmd address, Long userId);

    void updateApplyEffective(Integer shId, Integer payId, boolean effective);

    void deleteApplyRecord(Integer shId, Integer payId);

    Map<String, Object> getApplyRecordsByShId(Integer shId, Integer page, Integer size);

    void updateExpressNo(Long applyId, String expressNo, Integer shId);

    List<XhyCertApply> getApplyRecordsByMcId(Integer shId, Long userId, Long mcId);
}
