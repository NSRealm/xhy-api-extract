package com.shy.db.service.impl;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.shy.common.util.AssertUtils;
import com.shy.db.entity.TkChamber;
import com.shy.db.enums.ChamberProductEnum;
import com.shy.db.service.ChamberProductChargeService;
import com.shy.db.service.ChamberService;
import com.shy.db.spi.chamber.ChamberProductChargeSpi;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;

/**
 * 商会产品/短信计费实现（chamber 域）：
 * 原 OrderServiceImpl 中直接回写 zp_chamber 的编排逻辑（产品续费/短信余额/购买类型判定）上提至此，
 * 同时实现 ChamberProductChargeSpi 供 order 域商会订单流程经 SPI 触发。
 */
@Service
public class ChamberProductChargeServiceImpl implements ChamberProductChargeService, ChamberProductChargeSpi {

    @Resource
    private ChamberService chamberService;

    @Override
    public void dealProductCharge(Integer shId, Integer productGoodsId, BigDecimal renewalYears, Date contractExpireSnap, Integer purchaseType) {
        TkChamber chamber = chamberService.findById(shId);
        AssertUtils.error(chamber == null, "商会不存在！");
        ChamberProductEnum productEnum = ChamberProductEnum.getByGoodsId(productGoodsId);
        AssertUtils.error(productEnum == null, "该产品类型不存在，请确认参数是否正确！");
        TkChamber updateChamber = new TkChamber();
        updateChamber.setId(shId);
        updateChamber.setProductId(productEnum.getProductId());
        // 新购（购买类型=1）只回写产品等级，不更新到期时间：协会易SaaS首次购买无既有合同到期可续
        if (!Integer.valueOf(1).equals(purchaseType)) {
            // 空或非法续费年数按 1 兜底
            BigDecimal years = (renewalYears == null || renewalYears.compareTo(BigDecimal.ZERO) <= 0)
                    ? BigDecimal.ONE : renewalYears;
            DateTime newExpireTime;
            if (contractExpireSnap != null) {
                // 订单明细约定合同到期快照优先，不再按年数推算
                newExpireTime = DateUtil.beginOfDay(DateUtil.date(contractExpireSnap));
            } else {
                newExpireTime = addContractDuration(chamber.getContractExpireTime(), years);
            }
            updateChamber.setContractExpireTime(newExpireTime);
            // 产品实际到期时间只向后推进、不回退
            if (chamber.getExpireTime() != null && DateUtil.compare(newExpireTime, chamber.getExpireTime()) > 0) {
                updateChamber.setExpireTime(newExpireTime);
            }
        }
        chamberService.updateById(updateChamber);
    }

    @Override
    public void reduceSmsNumber(Integer shId, Integer number) {
        chamberService.reduceChamberSmsNumber(shId, number);
    }

    @Override
    public Integer resolvePurchaseTypeByFirstContractStart(Integer shId) {
        if (shId == null) {
            return null;
        }
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null || chamber.getFirstContractStartTime() == null) {
            return null;
        }
        Date start = DateUtil.beginOfDay(chamber.getFirstContractStartTime());
        Date deadline = DateUtil.endOfDay(DateUtil.offset(start, DateField.YEAR, 1));
        return new Date().compareTo(deadline) <= 0 ? 1 : 2;
    }

    /**
     * 与前端一致的续费时长：整年 + 小数部分折算月数（四舍五入），随产品续费逻辑上提自 OrderServiceImpl。
     */
    private static DateTime addContractDuration(Date baseDate, BigDecimal yearsDecimal) {
        BigDecimal y = yearsDecimal == null || yearsDecimal.compareTo(BigDecimal.ZERO) <= 0
                ? BigDecimal.ONE : yearsDecimal;
        int fullYears = y.intValue();
        BigDecimal frac = y.subtract(new BigDecimal(fullYears));
        int months = frac.multiply(BigDecimal.valueOf(12)).setScale(0, RoundingMode.HALF_UP).intValue();
        DateTime dt = DateUtil.date(baseDate);
        dt = DateUtil.offset(dt, DateField.YEAR, fullYears);
        dt = DateUtil.offset(dt, DateField.MONTH, months);
        return dt;
    }
}
