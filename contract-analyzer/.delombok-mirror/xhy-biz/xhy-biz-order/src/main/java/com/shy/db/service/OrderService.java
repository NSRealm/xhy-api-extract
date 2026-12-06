package com.shy.db.service;

import com.shy.common.dto.ChamberOrderDto;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.dto.ServiceOrderItemExportDto;
import com.shy.db.entity.XhyChamberOrder;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.vo.ChamberOrderRespVo;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/9/11
 */
public interface OrderService {

    XhyChamberOrder getById(Integer id);

    XhyChamberOrder getByOrderSn(String orderSn);

    /**
     * 按信查查证书订单 ID 查询本地订单
     */
    XhyChamberOrder getBySslXinOrderId(String sslXinOrderId);

    /**
     * 按信查查证书 ID 查询本地订单
     */
    XhyChamberOrder getByCertId(String certId);

    void updateOrder(XhyChamberOrder order, boolean isPaid);

    void insertOrder(XhyChamberOrder order);

    Map<String, Object> getList(Integer shId, Integer orderType, Integer page, Integer size);

    /**
     * 获取协会缴费列表 带发票信息
     * @param page
     * @param size
     * @return
     */
    List<ChamberOrderRespVo> getOrderListWithInvoice(Integer page, Integer size, Integer orderType, Integer payStatus,
                                                     Integer purchaseType, String chamberName, String startTime,
                                                     String endTime, String payStartTime, String payEndTime,
                                                     Long adminId, Long salesOwnerUserId, Boolean onlyInvalid,
                                                     Integer sslConfigStatus);

    /**
     * 按多个产品类型查订单。orderTypes 为空表示不按类型过滤。
     * <p>
     * 排序固定为创建时间倒序；SSL 证书列表改走 {@link #getSslOrderListWithInvoice}。
     *
     * @param payStartTime 财务填报支付时间（pay_time_manual）起，yyyy-MM-dd，可空
     * @param payEndTime   财务填报支付时间（pay_time_manual）止，yyyy-MM-dd，可空
     */
    List<ChamberOrderRespVo> getOrderListWithInvoice(Integer page, Integer size, List<Integer> orderTypes, Integer payStatus,
                                                     Integer purchaseType, String chamberName, String startTime,
                                                     String endTime, String payStartTime, String payEndTime,
                                                     Long adminId, Long salesOwnerUserId, Boolean onlyInvalid,
                                                     Integer sslConfigStatus);

    /**
     * SSL 证书订单列表：排序由后端固定为购买时间（系统 pay_time）倒序，不对外开放排序参数。
     * <p>
     * 单独入口是为了不改动 {@link #getOrderListWithInvoice} 的默认排序（服务订单页筛 SSL 时仍按创建时间）。
     */
    List<ChamberOrderRespVo> getSslOrderListWithInvoice(Integer page, Integer size, Integer payStatus,
                                                        Integer sslConfigStatus, Long adminId, Long salesOwnerUserId);

    /**
     * 统计订单总金额（与列表同条件）
     */
    java.math.BigDecimal sumOrderTotalFee(Integer orderType, Integer payStatus, Integer purchaseType, String chamberName,
                                          String startTime, String endTime, String payStartTime, String payEndTime,
                                          Long adminId, Long salesOwnerUserId, Boolean onlyInvalid, Integer sslConfigStatus);

    java.math.BigDecimal sumOrderTotalFee(List<Integer> orderTypes, Integer payStatus, Integer purchaseType, String chamberName,
                                          String startTime, String endTime, String payStartTime, String payEndTime,
                                          Long adminId, Long salesOwnerUserId, Boolean onlyInvalid, Integer sslConfigStatus);

    /**
     * 财务填报支付时间/收款方：只更新这两列（允许置空），不触发业务逻辑
     *
     * @param orderId 订单ID
     * @param payTime 财务填报支付时间 yyyy-MM-dd，空表示清空
     * @param payee   收款方 1-6，null 表示清空
     */
    Boolean updateFinanceInfo(Integer orderId, String payTime, Integer payee);

    /** 提交三方前核对整单金额及税额，并补齐一致的单价。 */
    void checkInvoiceAmounts(Integer invoiceCompanyId, ArInvoicePreReceiveDto invoice);

    ZpInvoiceRecord getLastInvoiceInfo(Integer shId);

    /**
     * 获取自动开票数据
     * @param orderId
     * @return
     */
    ArInvoicePreReceiveDto autoInvoiceData(Integer orderId, Integer shId);

    /**
     * 取上一次提交发票记录 填充税号、发票抬头、注册地址、邮箱、手机号、开户行、银行账号
     * @param orderShId
     * @param record
     * @return
     */
    void buildInvoiceByLast(Integer orderShId, ZpInvoiceRecord record);

    /**
     * 获取可用的外部交易编号
     * @return
     */
    String getAvailablePayNo();

    /**
     * 根据交易单号获取订单对象
     * @param payNo
     */
    XhyChamberOrder getByPayNo(String payNo);

    /**
     * 获取订单首个商品的 goodsId（从 order_item 取）
     * @param orderId 订单ID
     * @return 首个商品ID，无明细时返回 null
     */
    Integer getFirstGoodsId(Integer orderId);

    /**
     * 处理订单相关业务逻辑
     * @param orderId
     * @return
     */
    Boolean dealBusiness(Integer orderId);

    /**
     * 支付宝回调成功处理（事务内只做本地写）：订单置为已支付 + 执行订单业务处理（dealBusiness）。
     * <p>
     * 由回调入口（Controller）下沉：原先把这两步包在 Controller 的 @Transactional 里，
     * 违反「Controller 不持事务」；验签、报文解析等非事务逻辑仍留在 Controller。
     *
     * @param outTradeNo 商户订单号
     * @param tradeNo    支付宝交易号
     */
    void handleAliPaySuccess(String outTradeNo, String tradeNo);

    /**
     * 确认订单已到账
     * @param id
     * @param proofUrls
     * @param remark
     */
    Boolean confirmPayment(Integer id, String proofUrls, String remark);

    /**
     * 更新订单备注
     * @param orderId 订单ID
     * @param note 备注内容
     */
    Boolean updateOrderNote(Integer orderId, String note);

    XhyChamberOrder insertOrder(ChamberOrderDto orderDto, Long userId);

    /**
     * 按购买项导出服务订单，一条订单多个购买项时每个购买项导出为一行
     * @param orderType 订单类型
     * @param payStatus 支付状态
     * @param purchaseType 购买类型 1-新购 2-续费
     * @param payStartTime 财务填报支付时间起 yyyy-MM-dd
     * @param payEndTime 财务填报支付时间止 yyyy-MM-dd
     * @return 导出数据列表
     */
    List<ServiceOrderItemExportDto> exportServiceOrderItems(Integer orderType, Integer payStatus, Integer purchaseType,
                                                            String chamberName, String startTime, String endTime,
                                                            String payStartTime, String payEndTime, Long adminId,
                                                            Long salesOwnerUserId, Boolean onlyInvalid);

    /**
     * 作废订单（软标记，非删除）
     */
    Boolean voidOrder(Integer orderId);

    /**
     * 更改购买类型 1-新购 2-续费
     */
    Boolean updatePurchaseType(Integer orderId, Integer purchaseType);

    Map<String, Object> getSmSRechargeList(Integer shId, Integer page, Integer limit);

    Map<String, Object> getSmSRechargeList4Super(Integer page, Integer limit, Long saleId, String month);
}
