package com.shy.db.util;

import com.shy.db.enums.RefundStatusEnum;

import java.math.BigDecimal;

/**
 * 支付/订单展示用文案（原 {@code SignUpRequestOrderVo#getPayResult} 静态逻辑），供订单域、报名域等共用，避免 VO 互相依赖。
 */
public final class PayResultDescriptions {

    private PayResultDescriptions() {
    }

    /**
     * @param offlinePayed 0 表示对公转账待审核语义分支，1 表示非该分支（与历史 SignUpRequestOrderVo 一致）
     */
    public static String describe(Integer payType, Integer refundStatus, Integer payStatus, BigDecimal totalFee, int offlinePayed) {
        if (totalFee == null) {
            totalFee = BigDecimal.ZERO;
        }
        if (totalFee.compareTo(BigDecimal.ZERO) == 0) {
            return "无需付款";
        }

        if (refundStatus != null && refundStatus > 0) {
            return RefundStatusEnum.getDescByStatus(refundStatus);
        }
        if (payType != null && payType == 7) {
            return "现场支付";
        }
        if (offlinePayed == 0) {
            return "对公转账待审核";
        }
        if (payStatus == null || payStatus == 0 || payStatus == -2) {
            return "待支付";
        }
        if (payStatus == -4) {
            return "对公转账驳回";
        }

        if (payStatus == -3) {
            return "未到账";
        }
        if (totalFee.compareTo(BigDecimal.ZERO) > 0) {
            return "已到账";
        }
        return "";
    }
}
