package com.shy.db.spi.order;

import com.shy.common.bo.InvoiceRecordBo;
import com.shy.common.bo.TkPayNotifyBo;

import java.util.List;
import java.util.Map;

/**
 * 报名支付 SPI —— 供 signup 域调用支付/订单/退款/开票能力，解除 signup -> order 的编译期依赖。
 * 由 xhy-db 装配层实现（委托 PayNotifyService / InvoiceService / PayHandlerContext）。
 * <p>
 * 设计约定：读单/下单返回或接收 {@link TkPayNotifyBo} 投影；退款/开票等有副作用的操作下沉为实现侧动作，
 * 业务判断（是否退款、是否现场支付等）留在 signup 侧，用 xhy-db-kernel 的枚举做判断。
 */
public interface SignUpPaySpi {

    /** 生成商户订单号 */
    String genOutTradeNo();

    /** 保存/更新支付单（saveOrUpdate） */
    void saveOrder(TkPayNotifyBo order);

    /**
     * 批量插入支付单并回填自增 id（对应 batchInsertWithReturnId）。
     *
     * @param orders 待插入的支付单（id 为空，插入后回填）
     * @return 插入后的支付单列表（含回填的 id）
     */
    List<TkPayNotifyBo> batchInsertOrders(List<TkPayNotifyBo> orders);

    /**
     * 微信/小程序支付自动退款（审核拒绝、秘书处取消等场景）。
     * 实现侧负责读支付单、取 orderType 找到对应 PayHandler 发起 autoRefund。
     * <p>
     * 注意：只做渠道受理，不含幂等与支持性校验；业务发起退款请用 {@link #initiateOrderRefund(Integer)}。
     */
    void autoRefund(Integer pyId);

    /**
     * 统一退款发起入口：委托 PayNotifyService.initiateOrderRefund ——
     * 内含「已退款(3)/退款中(5) 直接返回」的幂等判断与 supportRefund 校验，
     * 并按支付类型分流：非微信/小程序同步退款，微信/小程序走渠道受理 + 等回调。
     */
    void initiateOrderRefund(Integer pyId);

    /** 将支付单置为「等待退款」（refundStatus=WAIT_REFUND + refundTime），非微信支付的退款走此动作 */
    void markWaitRefund(Integer pyId);

    /** 自动开票 */
    void autoInvoice(Integer pyId);

    /** 回写支付单的收货地址 ID */
    void updateAddressId(Integer pyId, Integer addressId);

    /** 删除支付单 */
    void deletePayNotify(Integer pyId);

    /** 批量删除支付单 */
    void deletePayNotifies(List<Integer> pyIds);

    /**
     * 根据订单创建开票记录。
     * 金额取订单实付 {@code totalFee}，开票项目名称取支付发票设置。
     */
    void createInvoice(TkPayNotifyBo order, InvoiceRecordBo invoiceRecord);

    /**
     * 批量创建开票记录（抬头信息相同）。
     * 每张发票金额取对应订单实付 {@code totalFee}，开票项目名称取支付发票设置。
     */
    void batchCreateInvoices(List<TkPayNotifyBo> orders, InvoiceRecordBo invoiceRecord);

    /**
     * 批量查询发票状态（invoiceId -> status）。
     * 极窄只读，供报名订单详情展示开票状态。
     */
    Map<Long, Integer> getInvoiceStatuses(List<Long> invoiceIds);
}
