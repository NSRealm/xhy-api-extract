package com.shy.db.service;

import com.shy.db.eleInvoice.dto.LoginAuthState;
import com.shy.db.entity.XhyInvoiceRetry;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.enums.InvoiceFailStageEnum;
import com.shy.db.enums.InvoiceRetryFailTypeEnum;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 全自动开票失败重试任务（xhy_invoice_retry）。
 * <p>
 * 职责：失败登记（分类 + 去重）、到期任务查询、执行抢占、结果重排期、授权态探测。
 * 真正的"重新提交开票"由调用方（定时任务）走 {@code PayNotifyService#doAutoInvoice} 完成，本服务不碰开票链路。
 */
public interface InvoiceRetryService {

    /**
     * 登记一条开票失败重试任务：内部按阶段/异常/授权探测分类，信息错误与配置问题不登记（并清理历史任务）。
     *
     * @param stage           失败阶段
     * @param error           失败异常（用于识别网络超时等特征），可空
     * @param shId            协会id
     * @param invoiceRecordId 发票记录id
     * @param notifyId        支付订单id
     * @param reason          写入发票记录的可读失败原因
     */
    void recordFailure(InvoiceFailStageEnum stage, Throwable error,
                       Integer shId, Long invoiceRecordId, Integer notifyId, String reason);

    /**
     * 批量登记（批量开票/确认阶段一轮失败）：同一批只对每个协会探测一次授权态。
     *
     * @param defaultStage 默认失败阶段（按记录原因可细化为"等待出票超时/配置问题"）
     * @param records      发票记录（只处理 status=-2 的，其余忽略）
     * @param knownTypes   平台票况已明确失败类型的记录（key=发票记录id），可空
     */
    void recordFailures(InvoiceFailStageEnum defaultStage, List<ZpInvoiceRecord> records,
                        Map<Long, InvoiceRetryFailTypeEnum> knownTypes);

    /** 清理某发票记录的重试任务（记录已被人工开出、已红冲、删除或不再可重试） */
    void clear(Long invoiceRecordId);

    /** 取到期任务（按下次执行时间升序） */
    List<XhyInvoiceRetry> findDueTasks(Date now, int limit);

    /** 执行前抢占：成功返回 true，false 表示已被其它线程处理 */
    boolean claim(XhyInvoiceRetry task);

    /** 提交成功：保留任务行进入确认观察窗（不提交，只等确认阶段结果），次数不清零 */
    void watch(XhyInvoiceRetry task);

    /**
     * 重试提交后仍失败：重新分类并排下一次（或达到上限删除）。
     *
     * @return true 表示已排下一次；false 表示已放弃（任务删除）
     */
    boolean rescheduleAfterFailure(XhyInvoiceRetry task, InvoiceFailStageEnum stage, String reason);

    /**
     * 授权类尚未恢复时的推迟：明确需登录/需人脸按探测间隔等待；探不到状态按慢速兜底并计轮次。
     */
    void postponeAuth(XhyInvoiceRetry task, LoginAuthState state);

    /** 查询协会开票账号授权态；任何异常都按 UNKNOWN 返回，不影响主流程 */
    LoginAuthState probeAuthState(Integer shId);
}
