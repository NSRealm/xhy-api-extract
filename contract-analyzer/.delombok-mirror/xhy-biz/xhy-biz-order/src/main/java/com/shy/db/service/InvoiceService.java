package com.shy.db.service;

import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.ZpInvoiceOperateLog;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.eleInvoice.dto.CostDto;
import com.shy.db.enums.InvoiceOperateLogStatusEnum;
import com.shy.db.enums.InvoiceOperateLogTypeEnum;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

public interface InvoiceService {

    void addRecord(ZpInvoiceRecord record);

    Map<Long, ZpInvoiceRecord> getByIds(List<Long> ids);

    void saveRecord(ZpInvoiceRecord record, boolean needCheck);

    void batchInsert(List<ZpInvoiceRecord> recordList);

    ZpInvoiceRecord getById(Long invoiceId);

    ZpInvoiceRecord getByIdWithForm(Long invoiceId);

    /**
     * 管理端按当前登录租户查询发票及表单答案，避免按 id 跨租户读取。
     */
    ZpInvoiceRecord getByIdWithForm(Long invoiceId, Integer shId);

    void updateById(ZpInvoiceRecord invoiceRecord, boolean needUpdateForm);

    ZpInvoiceRecord getInvoiceDetailByOrder(TkPayNotify notify);

    /**
     * 计算金额
     *
     * @param sum  数量
     * @param vat  税率
     * @param cost 含税金额
     * @return 其他详细金额
     */
    CostDto calculateCost(Integer sum, Double vat, Double cost);

    void batchUpdate(List<ZpInvoiceRecord> invoicedList);

    Map<Long, ZpInvoiceRecord> getByIdsWithFormAnswer(Integer shId, List<Long> invoiceIds);

    void markNotRequire(Long invoiceId);

    /**
     * 管理端按当前登录租户标记发票无需开具，避免按 id 跨租户修改。
     */
    void markNotRequire(Long invoiceId, Integer shId);

    /**
     * 写入发票操作记录 zp_invoice_operate_log，失败不影响主流程。
     */
    void saveInvoiceOperateLog(Integer shId, Long invoiceRecordId, Long orderId, BigDecimal invoiceValue, String invoiceHeader,
                               InvoiceOperateLogTypeEnum optType, InvoiceOperateLogStatusEnum optStatus, Long optUser);

    /**
     * 写入发票操作记录（带失败/结果原因）。
     *
     * @param reason 失败原因（已清洗成用户可读文案）或红冲成功的红字发票号；成功且无补充信息时传 null
     */
    void saveInvoiceOperateLog(Integer shId, Long invoiceRecordId, Long orderId, BigDecimal invoiceValue, String invoiceHeader,
                               InvoiceOperateLogTypeEnum optType, InvoiceOperateLogStatusEnum optStatus, Long optUser, String reason);

    void saveInvoiceOperateLog(List<ZpInvoiceOperateLog> operateLogList);

    Map<String, Object> getInvoiceOperateLogList(Integer shId, Date startTime, Date endTime, Integer page, Integer limit);

    String exportInvoiceOperateLog(Integer shId, Date startTime, Date endTime);

    /**
     * 红冲终态回写：成功 → 已冲红（并落红字发票号）；失败 → 回到已开票 + 写失败原因（列表可见）
     *
     * @param redInvoiceNum 红字发票号码（成功时有值；写入 red_invoice_num，不覆盖蓝票 invoice_num）
     */
    void updateRedPunchStatus(Integer shId, Long recordId, boolean isSuccess, Integer notifyId, Long optUserId, String reason, String redInvoiceNum);

    /**
     * 发起红冲：置「红冲处理中」+ 写提示 + **入回查队列**。
     *
     * 入队放在"发起"这一刻，而不是等异步调用返回：入队代表"我们要冲这张票"的持久意图，
     * 与后面那次 HTTP 调用是否拿到响应无关（实测票税通会在客户端读超时后仍然冲红成功）。
     * 状态一旦离开「红冲处理中」（成功/失败/超时兜底），回查任务下一轮会自动把它出队。
     *
     * @param billNumber 订单号（回查任务按订单号查票况）
     * @param notifyId   支付订单id（回查收敛时写发票流水的订单号要用，随队列成员带出）
     */
    void startRedPunch(Integer shId, Long recordId, Integer notifyId, String billNumber);

    /**
     * 红冲"已受理"回写：票税通转入红字确认单流程时保持「红冲处理中」并落确认单号与受理时间
     * （受理不等于完成，最终由回查任务按票况收敛；入队已在 startRedPunch 完成）
     */
    void updateRedPunchAccepted(Integer shId, Long recordId, Integer notifyId, Long optUserId, String reqBillNo);

    /**
     * 红冲受理超时兜底：回到「已开票」+ 原因提示人工核实（不判失败：原蓝票仍有效，红冲可能仍在进行），
     * 同时写一条失败流水，让财务在发票流水里能看到这个终态
     *
     * @param notifyId 订单id（流水需要订单号；由回查队列成员带出，取不到时传 null）
     * @param reqBillNo 红字确认单编号（可能为空，文案由实现侧拼装，避免多处维护同一句用户可见文案）
     */
    void updateRedPunchTimeout(Integer shId, Long recordId, Integer notifyId, String reqBillNo);
}
