package com.shy.db.service;

import com.shy.db.bo.OrderSearchBo;
import com.shy.db.dto.InvoiceSaveDto;
import com.shy.db.eleInvoice.dto.pst.ArInvoicePreReceiveDto;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyPayLog;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.vo.PayNotifyItem;
import com.shy.db.vo.BatchSyncInvoiceStatusVo;
import com.shy.db.vo.OfflinePayAuditResultVo;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/20
 */
public interface PayNotifyService {

    Integer delete(Integer id);

    void setTitle(List<TkPayNotify> payNotifies);

    TkPayNotify getByTradeNo(String tradeNo);

    void saveOrUpdate(TkPayNotify payNotify);

    Map<String, Object> getWxPayNotifyList(Integer shId, Date startTime, Date endTime, Integer branchId, Integer payType, Integer orderType, Long subjectId, Integer flowType, int page, int rows);

    List<Long> getUserIdsByCondition(String keyword, Integer shId, Long adminId);

    void updateById(TkPayNotify payNotify);

    List<TkPayNotify> getByShIdAndOrderType(Integer shId, Long orderSn, Integer orderType, List<Long> userIds, Long bizId);

    BigDecimal getTotalFee(Integer shId, int orderType, Long orderSn);

    TkPayNotify getById(Integer notifyId);

    /**
     * 按订单 id + 当前登录租户取支付单，供管理端入口校验归属。
     */
    TkPayNotify getByIdAndShId(Integer notifyId, Integer shId);

    /**
     * 管理端入口按订单 id + 当前登录租户校验支付单归属，不存在或不属于当前租户时抛业务异常。
     */
    void validatePayNotify(Integer notifyId, Integer shId);

    /**
     * 按主键加行锁读取支付单（事务内使用）。取消报名、确认到账等「先判状态再写」的流程必须用它，
     * 否则两个事务会各自读到旧值先后覆盖。
     */
    TkPayNotify getByIdForUpdate(Integer notifyId);

    String genOutTradeNo();

    List<PayNotifyItem> getNotifyList(Long userId, Integer orderType, Integer shId, Integer size, Integer page,
                                      Long memberId, Integer notifyId, Boolean needInvoice);

    Map<String, Object> getOfflinePayRecords(Integer shId, Integer payStatus, Integer orderType, String keyword,
                                             Integer page, Integer size, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payOrder, Integer payType);

    Map<Integer, TkPayNotify> getByIds(List<Integer> notifyIds);

    void batchUpdate(List<TkPayNotify> notifies);

    TkPayNotify getNeedAuditMemberFeeOrder(Integer shId, Long memberId, String wxOpenId);

    void checkExistNeedAuditOfflinePay(Integer shId, Long userId, Integer orderType, Long orderSn);

    String exportOfflinePays(Integer shId, Integer payStatus, Integer orderType, String keyword, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payType);

    /**
     * 页面导出。列从协会列配置读取，没保存过则用静态列。全量备份仍走 {@link #exportOfflinePays}。
     */
    String exportOfflinePayPage(Integer shId, Integer payStatus, Integer orderType, String keyword, Date startTime, Date endTime, String memberName, Integer branchId, Long subjectId, Integer payType);

    Map<String, Object> getOrderList(OrderSearchBo searchBo);

    String exportOrderList(OrderSearchBo searchBo);

    /**
     * 页面导出。列从协会列配置读取，没保存过则用静态列。全量备份仍走 {@link #exportOrderList}。
     */
    String exportOrderListPage(OrderSearchBo searchBo);

    /**
     * 更新快递单号
     */
    void updateExpressNo(Integer notifyId, String expressNo);

    void activityFeeReminder(Integer notifyId, String itemName);

    /**
     * 更新这些订单 为拒绝退款
     *
     * @param needUpdatePayNotifyIds 需要更新的订单id
     */
    void updateRefundStatus(List<Integer> needUpdatePayNotifyIds);

    void deleteByIds(List<Integer> ids);

    void batchInsertWithReturnId(List<TkPayNotify> payNotifies);

    String getTitle(TkPayNotify payNotify);

    void updatePayTicket(Integer notifyId, Long invoiceId, String payTicket);

    void adminPayLive(Integer notifyId);

    int getAuditCount(Integer shId);

    Map<String, Object> getPayOrderList(Integer shId, Long userId, Long memberId, Integer page, Integer size);

    ZpInvoiceRecord getInvoiceDetailByNotifyId(TkPayNotify notify, Long invoiceId);

    void saveInvoiceRecord(ZpInvoiceRecord record, Integer notifyId);

    /**
     * 保存开票并通知接收人。编排方法，本体不带 @Transactional：
     * 原子写由 saveInvoiceRecord 的短事务承担，invoiceNotify 的阻塞推送(订阅消息 future.get)在提交后、事务外执行，
     * 避免原 controller 层 @Transactional 把阻塞推送包进事务持锁导致死锁。
     */
    void saveInvoiceRecordAndNotify(InvoiceSaveDto dto);

    void invoiceNotify(Long invoiceId, Integer notifyId) throws ExecutionException, InterruptedException;

    TkPayNotify getByIdWithInvoiceInfo(Integer pyId);

    BigDecimal statFeeData(Integer shId, String startDate, String endDate, Integer payType);

    List<Map<String, Object>> statFeeDataList(Integer shId, Date startDate, Date endDate);

    /**
     * 驳回修改
     * @param notifyId 支付记录id
     * @param tips 驳回理由
     * @param note 备注
     */
    void reject(Integer notifyId, String tips, String note);

    void batchInvoice(Integer shId, List<Integer> notifyIds);

    /**
     * 修改订单开票信息
     * @param notifyId 订单id
     * @param invoiceImage 发票图片，如果是空的，则开票状态变为待开票
     */
    void updateInvoice(Integer notifyId, String invoiceImage);

    /**
     * 自动开票（异步）：支付成功回调侧使用，不关心执行结果。
     * @param notify 订单
     */
    void autoInvoice(TkPayNotify notify);

    /**
     * 自动开票（同步）：提交待开并返回是否提交成功，供"失败重试任务"判断结果。
     * <p>
     * 与 {@link #autoInvoice(TkPayNotify)} 完全同一条链路（失败同样落「开票失败」+ 原因 + 流水 + 登记重试任务），
     * 区别只是不以异步方式执行、且把结果返回给调用方。
     *
     * @param notify 订单
     * @return true=已提交成功（状态置「开票中」，由确认任务收敛）；false=未提交（无需开票/配置不满足/已开票/提交失败）
     */
    boolean doAutoInvoice(TkPayNotify notify);

    ArInvoicePreReceiveDto autoInvoiceData(Integer notifyId);

    String exportWxPayRecord(Integer shId, Date startTime, Date endTime, Integer branchId, Integer orderType, Long subjectId, Integer payType, Integer flowType);

    void batchAutoInvoice(Integer shId, List<Integer> notifyIds, Long optUserId, String appId);

    XhyPayLog createPayLog(Integer shId, Integer pyId, BigDecimal totalFee, List<Long> subjectIds, int status, int type);

    void updatePayLog(XhyPayLog payLog);

    void cleanupFailedPartRefund(XhyPayLog payLog, List<Long> subjectIds);

    void noPayOrderInform(List<Integer> notifyIds);

    XhyPayLog getPayLogById(Long id);

    XhyPayLog getPayLogByPayId(Integer shId, Integer payNotifyId);

    void updateInvoiceStatus(TkPayNotify notify);

    void uploadPayTicket(Integer notifyId, String payTicket);

    String invoiceConfirm(Integer shId, String billNumber, String appid, Integer invoiceTo, Long optUserId);

    /**
     * 批量从第三方同步开票状态并回写 {@code zp_invoice_record}；单条失败不影响其余条数，不抛异常，在返回值中汇总成功/失败数量。
     */
    BatchSyncInvoiceStatusVo batchSyncInvoiceStatusFromThirdParty(Integer shId, List<Integer> notifyIds);

    void redPunch(Integer shId, Integer notifyId, Long optUserId, String appId);

    /**
     * 获取订单详情；orderType 为 1、14 时返回含订单编号/开票状态/备注的对象，其余类型返回明细列表。
     */
    Object getOrderDetail(Integer shId, Integer notifyId);

    /**
     * 统一退款发起入口。
     * <ul>
     *     <li>refundStatus 已为 3（已退款）或 5（退款中）：直接返回，避免重复发起；</li>
     *     <li>非小程序/微信支付：直接 doRefund（同步完成）；</li>
     *     <li>小程序/微信支付：调用 preRefund 发起；同步成功则 doRefund，否则落 refundStatus=5 等待回调。</li>
     * </ul>
     */
    void initiateOrderRefund(TkPayNotify notify);

    /**
     * 对公转账审核结果落地（事务内只做本地写）：更新支付单审核字段；确认到账时再触发对应支付类型的
     * 到账后业务（{@code PayHandler#doAfterOfflinePayRec}）并记一条支付流水。
     * <p>
     * 由审核入口（Controller）下沉，避免 Controller 持事务；各支付类型的到账后差异仍由 PayHandler 承担。
     *
     * @param notifyId    支付单 id
     * @param payStatus   审核后的支付状态（1=确认到账）
     * @param payTicket   支付凭证
     * @param note        备注
     * @param tips        提示/驳回理由
     * @param totalFee    实收金额
     * @param auditUserId 审核人用户 id
     */
    void handleOfflinePayAudit(Integer notifyId, Integer payStatus, String payTicket, String note, String tips,
                               BigDecimal totalFee, Long auditUserId);

    /**
     * 快捷审核选中订单，保留原金额、凭证及备注，每笔独立提交，失败后继续处理。
     *
     * @param shId        已通过管理端权限校验的目标协会
     * @param notifyIds   支付单 ID，最多 100 个，重复 ID 只处理一次
     * @param payStatus   1 确认到账、-3 终止、-4 驳回修改
     * @param tips        可选的统一驳回提示，为空时保留原提示
     * @param auditUserId 当前审核人的用户 ID
     * @return 逐笔审核成功数量及失败原因
     */
    OfflinePayAuditResultVo batchAuditOfflinePay(Integer shId, List<Integer> notifyIds, Integer payStatus,
                                                String tips, Long auditUserId);

    /**
     * 获取当前登录人指定时间段的订单信息，带发票信息；
     * title 为可选的缴费项目名称关键词（服务端过滤——标题由业务侧派生非表字段，组装后过滤；
     * 由 agent 侧透传，避免其在内存筛选因分页漏数据）
     */
    List<PayNotifyItem> getNotifyList(Integer shId, Long userId, String title, Date startTime, Date endTime);

    /**
     * 对公转账待补凭证订单：payType=3（对公转账）且 payStatus IN (0 对公待审核, -3 对公审核未到账, -4 对公驳回)。
     * title 为可选的缴费项目名称关键词（组装后过滤，标题由业务侧派生非表字段）；
     * startTime/endTime 为可选的创建时间范围。供自建 agent 引导用户「补对公转账凭证」。
     */
    List<PayNotifyItem> getPendingProofList(Integer shId, Long userId, String title, Date startTime, Date endTime);

    void updateTotalFee(Integer payId, BigDecimal payment);
}
