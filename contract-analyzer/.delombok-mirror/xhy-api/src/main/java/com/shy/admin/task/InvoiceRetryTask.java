package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.util.CommonUtil;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.LoginAuthState;
import com.shy.db.eleInvoice.support.InvoiceRetryPolicy;
import com.shy.db.entity.TkPayNotify;
import com.shy.db.entity.XhyEleInvoiceInfo;
import com.shy.db.entity.XhyInvoiceRetry;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.enums.InvoiceFailStageEnum;
import com.shy.db.enums.InvoiceRetryFailTypeEnum;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.service.InvoiceRetryService;
import com.shy.db.service.InvoiceService;
import com.shy.db.service.PayNotifyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 全自动开票失败重试任务。
 * <p>
 * 每 30 秒扫一次到期任务（xhy_invoice_retry）：
 * <ul>
 *     <li><b>临时异常</b>：直接重新提交待开，提交成功后由 {@link AutoInvoiceTask} 确认开具；</li>
 *     <li><b>需重新授权</b>：先探测开票账号登录态，<b>确认恢复才提交</b>，没恢复只推迟、不打扰第三方。</li>
 * </ul>
 * 执行前以发票记录状态为准（非「开票失败」即作废任务），并按 retry_count 抢占，避免多实例重复提交。
 * 提交成功后任务行保留一个"确认观察窗"（{@link #submitAndReschedule}）：确认阶段再失败时续用同一份重试次数。
 * <p>
 * 用<b>独立调度器</b>而不是 {@code @Scheduled}：重试要串行调第三方（单轮最坏几十秒），
 * 共用默认单线程调度器会拖住 5 秒一次的 {@link AutoInvoiceTask} 确认任务。
 */
@Component
public class InvoiceRetryTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InvoiceRetryTask.class);
    /**
     * 扫描间隔（毫秒）：队列只存"待重试"的行，空队列时就是一次带索引的空查询
     */
    private static final long RETRY_SCAN_INTERVAL_MILLIS = 30 * 1000L;
    @Autowired
    private InvoiceRetryService invoiceRetryService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;
    /**
     * 本任务的独立调度器（单线程：重试本身要串行控制第三方调用量）
     */
    private ThreadPoolTaskScheduler retryScheduler;

    @PostConstruct
    public void startRetryScheduler() {
        try {
            retryScheduler = new ThreadPoolTaskScheduler();
            retryScheduler.setPoolSize(1);
            retryScheduler.setThreadNamePrefix("invoice-retry-");
            retryScheduler.setRemoveOnCancelPolicy(true);
            retryScheduler.initialize();
            retryScheduler.scheduleWithFixedDelay(this::retryInvoiceTask, RETRY_SCAN_INTERVAL_MILLIS);
        } catch (Exception e) {
            // 重试是兜底能力：调度器起不来只记录错误，不能阻断应用启动
            log.error("自动开票失败重试任务调度器启动失败", e);
        }
    }

    @PreDestroy
    public void stopRetryScheduler() {
        if (retryScheduler != null) {
            retryScheduler.shutdown();
        }
    }

    /**
     * 单轮扫描并处理到期任务。
     */
    public void retryInvoiceTask() {
        // 多实例部署时只让一台跑（与 AutoInvoiceTask / RedPunchConfirmTask 同款守卫）
        if (!CommonUtil.isAppOne()) {
            return;
        }
        List<XhyInvoiceRetry> tasks = invoiceRetryService.findDueTasks(new Date(), InvoiceRetryPolicy.SCAN_BATCH_SIZE);
        if (CollUtil.isEmpty(tasks)) {
            return;
        }
        // 授权态是协会级：同一协会本轮只探一次，避免一单一次第三方调用
        Map<Integer, LoginAuthState> authStateCache = new HashMap<>(4);
        // 单协会本轮已重提单数：授权恢复后避免集中打满第三方，超出部分留给下一轮
        Map<Integer, Integer> tenantAttempts = new HashMap<>(4);
        // 协会开票配置本轮只查一次（一批失败单往往同属一个协会）
        Map<Integer, Boolean> configOkCache = new HashMap<>(4);
        for (XhyInvoiceRetry task : tasks) {
            try {
                processOne(task, authStateCache, tenantAttempts, configOkCache);
            } catch (Exception e) {
                // 单条异常不影响本轮其它任务：任务行保留，下一轮继续
                log.error("自动开票重试任务异常 taskId={} invoiceRecordId={}", task.getId(), task.getInvoiceRecordId(), e);
            }
        }
    }

    /**
     * 处理单条重试任务。
     */
    private void processOne(XhyInvoiceRetry task, Map<Integer, LoginAuthState> authStateCache, Map<Integer, Integer> tenantAttempts, Map<Integer, Boolean> configOkCache) {
        ZpInvoiceRecord record = invoiceService.getById(task.getInvoiceRecordId());
        if (record == null || !Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), record.getStatus())) {
            // 已被人工开出/红冲/删除，或正处在确认中：任务作废，绝不重复提交
            invoiceRetryService.clear(task.getInvoiceRecordId());
            return;
        }
        TkPayNotify notify = payNotifyService.getById(task.getNotifyId());
        if (notify == null) {
            invoiceRetryService.clear(task.getInvoiceRecordId());
            return;
        }
        // 订单已退款/未支付：不需要再开票（与「批量开票」的前置口径一致），任务作废
        if (notify.getPayStatus() == null || notify.getPayStatus() != 1) {
            log.info("自动开票重试：订单已非已支付状态，放弃重试 invoiceRecordId={} payStatus={}", task.getInvoiceRecordId(), notify.getPayStatus());
            invoiceRetryService.clear(task.getInvoiceRecordId());
            return;
        }
        // 协会已关闭自动开票（或配置不完整）时不再重试：重试也提交不出去
        if (!configOkCache.computeIfAbsent(task.getShId(), this::isAutoInvoiceEnabled)) {
            log.info("自动开票重试：协会已关闭自动开票或配置不完整，放弃重试 invoiceRecordId={} shId={}", task.getInvoiceRecordId(), task.getShId());
            invoiceRetryService.clear(task.getInvoiceRecordId());
            return;
        }
        // 抢占：按 retry_count 做乐观条件，多实例/重复调度时只有一个能执行
        if (!invoiceRetryService.claim(task)) {
            return;
        }
        if (Objects.equals(InvoiceRetryFailTypeEnum.AUTH.getCode(), task.getFailType())) {
            LoginAuthState state = authStateCache.computeIfAbsent(task.getShId(), invoiceRetryService::probeAuthState);
            if (LoginAuthState.AUTHORIZED != state) {
                // 授权没恢复：只探测、不提交（探不到状态时由服务层按慢速兜底并计轮次）
                invoiceRetryService.postponeAuth(task, state);
                return;
            }
            int attempts = tenantAttempts.getOrDefault(task.getShId(), 0);
            if (attempts >= InvoiceRetryPolicy.AUTH_ATTEMPT_PER_TENANT) {
                // 本协会本轮重提已够数：不动任务行（仍到期），下一轮优先处理剩下的单
                return;
            }
            tenantAttempts.put(task.getShId(), attempts + 1);
        }
        submitAndReschedule(task, notify);
    }

    /**
     * 重新提交待开并按结果排期：
     * 提交成功 → 保留任务行走"确认观察窗"（确认阶段仍由 AutoInvoiceTask 收敛）；
     * 提交失败 → 按新原因重新分类排期，信息错误/配置问题/次数用尽则删除任务。
     */
    private void submitAndReschedule(XhyInvoiceRetry task, TkPayNotify notify) {
        // 复用支付后的自动开票链路：失败已在该方法内落库并重新登记（同一任务行续用重试次数）
        if (payNotifyService.doAutoInvoice(notify)) {
            invoiceRetryService.watch(task);
            return;
        }
        ZpInvoiceRecord latest = invoiceService.getById(task.getInvoiceRecordId());
        if (latest == null) {
            invoiceRetryService.clear(task.getInvoiceRecordId());
            return;
        }
        if (!Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), latest.getStatus())) {
            // 已开票 / 无需开票 / 已红冲：没有需要重试的失败态
            invoiceRetryService.clear(task.getInvoiceRecordId());
            return;
        }
        invoiceRetryService.rescheduleAfterFailure(task, InvoiceFailStageEnum.SUBMIT, latest.getAutoInvoiceReason());
    }

    /**
     * 协会是否仍开启全自动开票且开票配置完整（重试提交的前置条件，与 doAutoInvoice 的校验口径一致）。
     */
    private boolean isAutoInvoiceEnabled(Integer shId) {
        XhyEleInvoiceInfo invoiceInfo = invoiceHandlerContext.getEleInvoiceInfo(shId);
        if (invoiceInfo == null || invoiceInfo.getOpenOn() == null || invoiceInfo.getOpenOn() == 0 || invoiceInfo.getAutoInvoice() == null || invoiceInfo.getAutoInvoice() == 0) {
            return false;
        }
        return invoiceInfo.getSpecialInfo() != null;
    }
}
