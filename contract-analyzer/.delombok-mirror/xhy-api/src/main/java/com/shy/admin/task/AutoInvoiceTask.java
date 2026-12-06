package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.Constants;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.eleInvoice.handler.EleInvoiceHandler;
import com.shy.db.entity.*;
import com.shy.db.enums.InvoiceFailStageEnum;
import com.shy.db.enums.InvoiceOperateLogStatusEnum;
import com.shy.db.enums.InvoiceOperateLogTypeEnum;
import com.shy.db.enums.InvoiceRetryFailTypeEnum;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.service.InvoiceRetryService;
import com.shy.db.service.InvoiceService;
import com.shy.db.service.PayNotifyService;
import com.shy.db.service.SubscribeTemplateService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.PreDestroy;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 自动开票轮询开票状态
 * @createTime 2025年11月07日 16:26:00
 */
@Component
public class AutoInvoiceTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AutoInvoiceTask.class);
    /**
     * 并发确认开票线程数。
     * 单个订单的 preview + invoiceConfirm 需串行请求第三方 4~10 次（单次数百毫秒到数秒），
     * 串行处理会让队尾订单等待「前面订单耗时之和」，因此按订单维度并行提交、主线程统一收口。
     * 线程数不宜过大：第三方（票税通/诺诺）存在限流风险，6 是吞吐与限流之间的折中值；如需调整改此常量即可。
     */
    private static final int INVOICE_CONFIRM_POOL_SIZE = 6;
    /**
     * 等待队列容量：只为吸收多租户同一轮提交的突发订单量，超出部分会退化为调用线程串行执行（不丢任务）
     */
    private static final int INVOICE_CONFIRM_QUEUE_SIZE = 200;
    /**
     * 单轮并行确认的总等待上限（秒）。超时后未完成的订单不做任何状态落库，
     * 其 id 仍留在 redis 集合中，由下一轮自然重试，避免「重复确认 + 状态被覆盖」。
     */
    private static final long INVOICE_CONFIRM_TIMEOUT_SECONDS = 120;
    /**
     * 单订单"等第三方出票"的上限（分钟）。起点取发票记录的 update_time（进入「开票中」时写入）：
     * 未超上限时保持「开票中」继续轮询（数电出票要几秒~几十秒，查不到属正常延迟，不是失败）；
     * 超过上限才置「开票失败」+ 原因，避免订单无限期停在「开票中」。
     */
    private static final long INVOICE_WAIT_LIMIT_MINUTES = 10;
    /**
     * 自动开票确认专用线程池。
     * 不复用 @Async 的 taskExecutor 与 COS 的 IO_POOL：前者会与业务异步任务抢线程，
     * 后者带 AbortPolicy 且与图片上传相互影响，容易在高峰期直接抛拒绝异常。
     * 拒绝策略取 CallerRunsPolicy：队列满时由调度线程自身执行，最差退化为原来的串行行为，保证任务不丢失。
     */
    private static final ThreadPoolExecutor INVOICE_CONFIRM_POOL = new ThreadPoolExecutor(INVOICE_CONFIRM_POOL_SIZE, INVOICE_CONFIRM_POOL_SIZE, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(INVOICE_CONFIRM_QUEUE_SIZE), new NamedThreadFactory("auto-invoice-confirm", true), new ThreadPoolExecutor.CallerRunsPolicy());
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private InvoiceRetryService invoiceRetryService;
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;

    /**
     * 容器关闭时优雅停止确认线程池；线程池为应用级单例，不随任务轮次重建
     */
    @PreDestroy
    public void shutdownConfirmPool() {
        INVOICE_CONFIRM_POOL.shutdown();
    }

    /**
     * 自动开票轮询开票状态
     */
    @Scheduled(fixedDelay = 5000)
    public void autoInvoiceTask() {
        //保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        Set<Object> payIds = redisUtil.sGet(Constants.AUTO_INVOICE_ID);
        if (CollUtil.isEmpty(payIds)) {
            return;
        }
        List<Integer> notifyIds = payIds.stream().filter(Objects::nonNull).map(e -> Integer.parseInt(e.toString())).collect(Collectors.toList());
        if (CollUtil.isEmpty(notifyIds)) {
            return;
        }
        // getByIds 已改为按支付单 id 返回 Map，这里只需遍历集合
        List<TkPayNotify> notifyList = new ArrayList<>(payNotifyService.getByIds(notifyIds).values());
        if (CollUtil.isEmpty(notifyList)) {
            return;
        }
        List<Long> invoiceIds = notifyList.stream().map(TkPayNotify::getInvoiceId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, ZpInvoiceRecord> invoiceRecordMap = invoiceService.getByIds(invoiceIds);
        // 并发收集容器：多个订单任务同时写入，必须使用线程安全集合，否则会出现漏记/丢更新
        // finishRecords 只放「状态有变更、需要落库」的记录；removedNotifyIds 只放「需要从redis集合移除」的订单id，两者解耦避免无谓写库
        Queue<ZpInvoiceRecord> finishRecords = new ConcurrentLinkedQueue<>();
        Queue<ZpInvoiceOperateLog> operateLogList = new ConcurrentLinkedQueue<>();
        Queue<Integer> removedNotifyIds = new ConcurrentLinkedQueue<>();
        // 平台票况已明确失败类型的记录（如平台开票状态 2/4/5）：登记重试任务时直接采用，不经文案解析
        Map<Long, InvoiceRetryFailTypeEnum> knownFailTypes = new ConcurrentHashMap<>();
        // 按订单维度并行提交确认开票；每个订单独立处理，互不阻塞
        List<CompletableFuture<Void>> futures = new ArrayList<>(notifyList.size());
        for (TkPayNotify notify : notifyList) {
            futures.add(CompletableFuture.runAsync(() -> confirmInvoiceForNotify(notify, invoiceRecordMap, finishRecords, operateLogList, removedNotifyIds, knownFailTypes), INVOICE_CONFIRM_POOL));
        }
        // 等待本轮全部订单处理完；超时只结束等待，不打断在途请求，未完成的订单留给下一轮重试
        try {
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).get(INVOICE_CONFIRM_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            log.warn("=====自动开票并行确认超时（{}秒），未完成的订单将在下一轮重试，订单数：{}", INVOICE_CONFIRM_TIMEOUT_SECONDS, notifyList.size());
        } catch (InterruptedException e) {
            // 任务被中断时恢复中断标记，避免吞掉线程池/容器的停止信号
            Thread.currentThread().interrupt();
            log.warn("=====自动开票并行确认被中断，订单数：{}", notifyList.size());
        } catch (ExecutionException e) {
            // 单个订单的异常已在任务内部消化，这里仅兜底记录；同时保证后续 setRemove 仍会执行
            log.error("=====自动开票并行确认出现未预期异常", e);
        }
        if (CollUtil.isNotEmpty(finishRecords)) {
            // 先取一份可变列表：落库、流水、失败登记共用同一批记录
            List<ZpInvoiceRecord> finishedRecords = new ArrayList<>(finishRecords);
            //更新状态和发票图片
            invoiceService.batchUpdate(finishedRecords);
            //添加发票操作记录
            if (CollUtil.isNotEmpty(operateLogList)) {
                invoiceService.saveInvoiceOperateLog(new ArrayList<>(operateLogList));
            }
            // 本轮落成「开票失败」的记录登记自动重试：未出票超时、第三方异常会重试，
            // 配置失效/信息错误由分类器过滤（不重试），平台票况已明确类型的直接用带出来的失败类型
            List<ZpInvoiceRecord> failedRecords = finishedRecords.stream().filter(e -> Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), e.getStatus())).collect(Collectors.toList());
            if (CollUtil.isNotEmpty(failedRecords)) {
                invoiceRetryService.recordFailures(InvoiceFailStageEnum.CONFIRM, failedRecords, knownFailTypes);
            }
        }
        // 归还移除已终结（成功/失败/无需确认）的订单id，保证 redis 集合不会持续积压
        if (CollUtil.isNotEmpty(removedNotifyIds)) {
            Object[] removedIdArray = removedNotifyIds.toArray();
            // setRemove 返回值是「实际移除个数」：Redis 异常时 RedisUtil 会吞掉异常并返回 0，
            // 因此这里用返回值与预期个数比对，不一致说明移除失败或订单id已不在集合中，必须留痕
            long removedCount = redisUtil.setRemove(Constants.AUTO_INVOICE_ID, removedIdArray);
            if (removedCount == removedIdArray.length) {
                log.info("=====自动开票归还移除redis订单id：预期{}个，实际移除{}个，订单id：{}", removedIdArray.length, removedCount, Arrays.toString(removedIdArray));
            } else {
                log.warn("=====自动开票归还移除redis订单id数量不一致：预期{}个，实际移除{}个，订单id：{}", removedIdArray.length, removedCount, Arrays.toString(removedIdArray));
            }
        }
    }

    /**
     * 单个订单的开票状态确认（并行执行单元）。
     * 全程异常隔离：任何异常都只影响当前订单，不会中断本轮其它订单，也不会让收尾的批量落库/setRemove 被跳过。
     *
     * @param notify           支付订单（含第三方单号 outTradeNo）
     * @param invoiceRecordMap 发票记录（key=发票id）
     * @param finishRecords    状态有变更、需要落库的记录收集容器
     * @param operateLogList   发票操作日志收集容器
     * @param removedNotifyIds 已终结、需要从 redis 集合移除的订单id收集容器
     * @param knownFailTypes   平台票况已明确失败类型的记录（key=发票记录id）
     */
    private void confirmInvoiceForNotify(TkPayNotify notify, Map<Long, ZpInvoiceRecord> invoiceRecordMap, Queue<ZpInvoiceRecord> finishRecords, Queue<ZpInvoiceOperateLog> operateLogList, Queue<Integer> removedNotifyIds, Map<Long, InvoiceRetryFailTypeEnum> knownFailTypes) {
        long start = System.currentTimeMillis();
        try {
            ZpInvoiceRecord invoiceRecord = invoiceRecordMap.get(notify.getInvoiceId());
            if (invoiceRecord == null) {
                // 发票记录缺失或已删除：redis 中的订单id必须归还移除，否则会永久残留并被反复扫描
                log.error("=====自动开票未查询到发票信息，订单id：{}，发票id：{}", notify.getId(), notify.getInvoiceId());
                removedNotifyIds.add(notify.getId());
                return;
            }
            // 状态前置校验：只有「开票中」才需要轮询第三方确认。
            // 已开票/已红冲中/已红冲/无需开票的记录直接归还移除，避免并发下对同一张票重复确认或覆盖人工/红冲结果
            if (!Objects.equals(invoiceRecord.getStatus(), InvoiceStatusEnum.INVOICING.getInvoiceStatus())) {
                log.info("=====自动开票订单无需确认，直接移除redis，订单id：{}，发票状态：{}", notify.getId(), invoiceRecord.getStatus());
                removedNotifyIds.add(notify.getId());
                return;
            }
            Integer shId = notify.getShId();
            // 取开票处理器：商会未开通/已关闭自动开票、或第三方类型无对应处理器时返回 null，避免抛异常导致整轮收尾逻辑被跳过
            EleInvoiceHandler invoiceHandler = invoiceHandlerContext.getHandler(shId);
            if (invoiceHandler == null) {
                log.error("=====定时任务未找到自动开票处理器：{}", shId);
                fillFailReason(invoiceRecord, notify.getId(), "未开通自动开票或开票配置已变更");
                finishRecords.add(invoiceRecord);
                removedNotifyIds.add(notify.getId());
                return;
            }
            // 开票设备由确认环节从待开查询结果（appid）自行获取，这里不再预取商会配置里的 appId
            String img = invoiceHandler.preview(shId, notify.getOutTradeNo());
            if (StringUtils.isBlank(img)) {
                // 第三方尚未出票（未出票不算失败）：保持「开票中」等下一轮；超过上限才置失败
                handleNotIssuedYet(invoiceRecord, notify, finishRecords, removedNotifyIds);
                return;
            }
            // 第三方已出票：确认开票并取回收票二维码
            InvoiceConfirmResult confirmResult = invoiceHandler.invoiceConfirm(shId, notify.getOutTradeNo());
            if (confirmResult == null) {
                // 已提交开票但第三方还是没出票：同上按"继续等待/超时失败"处理，绝不能当失败直接终结
                handleNotIssuedYet(invoiceRecord, notify, finishRecords, removedNotifyIds);
                return;
            }
            // 按第三方返回的真实票况落库：可能是已开票、已红冲、作废兜底或开票失败（原来一律硬编码成"已开票"）
            Integer invoiceStatus = confirmResult.getInvoiceStatus();
            invoiceRecord.setStatus(invoiceStatus);
            invoiceRecord.setAutoInvoiceReason(StringUtils.defaultString(confirmResult.getReason()));
            invoiceRecord.setOrderId(notify.getId());
            // 平台票况已明确"税局侧开具失败/异常"时把失败类型带出去，重试登记时不再解析这段文案
            if (Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), invoiceStatus) && confirmResult.getFailKind() != null) {
                knownFailTypes.put(invoiceRecord.getId(), confirmResult.getFailKind());
            }
            if (Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), invoiceStatus)) {
                // 只有真正开票成功才写二维码与发票号、标记已通知
                invoiceRecord.setInvoiceNum(confirmResult.getInvoiceNum());
                invoiceRecord.setDownloadUrl(confirmResult.getQrCodeImageUrl());
                invoiceRecord.setNotified(true);
                log.info("==============自动开票：{}，获取到发票地址图片：{}", notify.getId(), confirmResult.getQrCodeImageUrl());
            } else if (Objects.equals(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), invoiceStatus)) {
                // 第三方同步回来是红票：该单号是红字发票号，单独落列，不覆盖蓝票 invoice_num
                invoiceRecord.setRedInvoiceNum(confirmResult.getInvoiceNum());
                invoiceRecord.setDownloadUrl("");
                log.warn("==============自动开票同步到红冲状态，订单id：{}，红字发票号：{}", notify.getId(), confirmResult.getInvoiceNum());
            }
            finishRecords.add(invoiceRecord);
            //添加发票操作记录：只有开票成功记成功，其余（失败/红冲/作废）记失败，避免流水失真；
            //失败原因一并落库，财务在「发票流水」页能直接看到
            ZpInvoiceOperateLog operateLog = ZpInvoiceOperateLog.builder().id(SequenceUtils.getLongSequence()).shId(shId).invoiceRecordId(invoiceRecord.getId()).orderId(Long.valueOf(notify.getId())).invoiceValue(invoiceRecord.getInvoiceValue()).invoiceHeader(invoiceRecord.getInvoiceHeader()).optType(InvoiceOperateLogTypeEnum.INVOICE.getCode()).optStatus(Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), invoiceStatus) ? InvoiceOperateLogStatusEnum.SUCCESS.getCode() : InvoiceOperateLogStatusEnum.FAIL.getCode()).optUser(notify.getUserId()).optTime(new Date()).reason(Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), invoiceStatus) ? null : StrUtil.sub(invoiceRecord.getAutoInvoiceReason(), 0, OPERATE_LOG_REASON_MAX)).build();
            operateLogList.add(operateLog);
            // 开票成功，订单id归还移除，避免 redis 集合积压
            removedNotifyIds.add(notify.getId());
            // 发票消息推送按订单即时推送：push 内部走异步线程池，不会阻塞当前确认任务
            if (Objects.equals(InvoiceStatusEnum.FINISHED.getInvoiceStatus(), invoiceStatus)) {
                pushInvoiceMessage(shId, notify);
            }
        } catch (Exception e) {
            ZpInvoiceRecord invoiceRecord = invoiceRecordMap.get(notify.getInvoiceId());
            // 写动作读超时/网络中断：第三方可能已经开具（实测票税通会在客户端超时后仍然出票），
            // 判失败会让秘书处重开造成重复开票 → 保持「开票中」由下一轮先查票况，超等待上限再按失败收敛
            if (EleInvoiceHandler.isUnknownResult(e)) {
                log.warn("=====自动开票确认结果未知（网络超时等），保持开票中等下一轮，订单id：{}", notify.getId(), e);
                if (invoiceRecord == null) {
                    removedNotifyIds.add(notify.getId());
                    return;
                }
                handleNotIssuedYet(invoiceRecord, notify, finishRecords, removedNotifyIds);
                return;
            }
            // 明确异常（第三方报错、token 失效等）：置为开票失败并归还移除，避免死循环重试
            log.error("=====自动开票确认失败，订单id：{}，耗时：{}ms", notify.getId(), System.currentTimeMillis() - start, e);
            if (invoiceRecord == null) {
                removedNotifyIds.add(notify.getId());
                return;
            }
            // 用户可见原因用可读文案（技术细节已在上面的 error 日志里）
            String failReason = EleInvoiceHandler.friendlyFailReason(e);
            fillFailReason(invoiceRecord, notify.getId(), failReason);
            finishRecords.add(invoiceRecord);
            // 失败也要留一条发票流水（原来只在成功时写），财务在发票流水页能看到原因
            operateLogList.add(ZpInvoiceOperateLog.builder().id(SequenceUtils.getLongSequence()).shId(notify.getShId()).invoiceRecordId(invoiceRecord.getId()).orderId(Long.valueOf(notify.getId())).invoiceValue(invoiceRecord.getInvoiceValue()).invoiceHeader(invoiceRecord.getInvoiceHeader()).optType(InvoiceOperateLogTypeEnum.INVOICE.getCode()).optStatus(InvoiceOperateLogStatusEnum.FAIL.getCode()).optUser(notify.getUserId()).optTime(new Date()).reason(StrUtil.sub(failReason, 0, OPERATE_LOG_REASON_MAX)).build());
            removedNotifyIds.add(notify.getId());
        }
    }

    /**
     * 发票流水原因列长度上限（与 DDL 的 varchar(500) 对齐）
     */
    private static final int OPERATE_LOG_REASON_MAX = 500;

    /**
     * 第三方尚未出票时的处理（等待语义，不是失败）：
     * 未超上限 → 保持「开票中」，订单id留在 redis 由下一轮继续轮询；
     * 超过上限（起点取记录 update_time，即进入「开票中」的时间）→ 置「开票失败」+ 原因并归还 redis，避免无限等待。
     */
    private void handleNotIssuedYet(ZpInvoiceRecord invoiceRecord, TkPayNotify notify, Queue<ZpInvoiceRecord> finishRecords, Queue<Integer> removedNotifyIds) {
        Date enterTime = invoiceRecord.getUpdateTime();
        long waitedMs = enterTime == null ? 0L : System.currentTimeMillis() - enterTime.getTime();
        if (waitedMs < INVOICE_WAIT_LIMIT_MINUTES * 60 * 1000) {
            log.info("=====自动开票第三方尚未出票，保持开票中等下一轮，订单id：{}，已等待：{}ms", notify.getId(), waitedMs);
            return;
        }
        fillFailReason(invoiceRecord, notify.getId(), "第三方长时间未返回开票结果，请稍后重试或联系客服");
        finishRecords.add(invoiceRecord);
        removedNotifyIds.add(notify.getId());
        log.warn("=====自动开票等待超过{}分钟仍未出票，置开票失败，订单id：{}", INVOICE_WAIT_LIMIT_MINUTES, notify.getId());
    }

    /**
     * 标记开票失败并记录失败原因，失败记录会随本轮批量落库并归还移除 redis 订单id，避免无限重试
     */
    private void fillFailReason(ZpInvoiceRecord invoiceRecord, Integer notifyId, String reason) {
        if (invoiceRecord == null) {
            return;
        }
        invoiceRecord.setStatus(InvoiceStatusEnum.FAIL.getInvoiceStatus());
        invoiceRecord.setAutoInvoiceReason(StrUtil.sub(reason, 0, 1000));
        invoiceRecord.setOrderId(notifyId);
    }

    /**
     * 开票成功通知用户（单订单维度推送，内部异步，不占用确认线程）
     */
    private void pushInvoiceMessage(Integer shId, TkPayNotify notify) {
        XhyUserMessage userMessage = new XhyUserMessage();
        userMessage.setUserId(notify.getUserId());
        userMessage.setId(SequenceUtils.getLongSequence());
        userMessage.setShId(shId);
        userMessage.setType(SystemMessageTypeEnum.MY_PAYMENT.getType());
        userMessage.setTitle(SystemMessageTypeEnum.MY_PAYMENT.getTitle());
        userMessage.setSmsContent(SystemMessageTypeEnum.MY_PAYMENT.getTitle());
        subscribeTemplateService.batchPush(shId, SystemMessageTypeEnum.MY_PAYMENT.getType(), Collections.singletonList(userMessage), ReceiptSendTypeEnum.ALL.getId());
    }
}
