package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.eleInvoice.context.EleInvoiceHandlerContext;
import com.shy.db.eleInvoice.dto.InvoiceConfirmResult;
import com.shy.db.entity.ZpInvoiceRecord;
import com.shy.db.enums.InvoiceStatusEnum;
import com.shy.db.service.InvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.Objects;
import java.util.Set;

/**
 * 票税通红冲"已受理"回查任务。
 *
 * 背景：数电红冲常常不是"立即完成"——票税通转入红字确认单流程（返回 code=400 + 确认单编号），
 * 确认单走完才真正红冲。本地把这类记录保持在「红冲处理中」并放进 Redis 队列，由本任务按票况收敛：
 * · 已红冲 → 置「已红冲」并落红字发票号；
 * · 受理超过 30 分钟仍无明确结果 → 回到「已开票」+ 原因（请到票税通后台核实），不再无限等待。
 *
 * 为什么以"发票查询"为准而不是查确认单状态：确认单各状态码未在文档中给全，猜错会把"还在审核"判成失败；
 * 而发票查询的 invoiceRed / invoiceStatus / 红票号是文档明确口径，能直接判定"是否已红冲"。
 * 确认单编号仍落库并写进提示文案，供秘书处到票税通后台人工核实。
 */
@Component
public class RedPunchConfirmTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(RedPunchConfirmTask.class);
    /**
     * 回查窗口（分钟）：与设计说明书 §1 时长口径一致（红冲 30 分钟）
     */
    private static final long CONFIRM_WINDOW_MINUTES = 30;
    /**
     * 退避分档阈值（分钟）：距受理时长 <5 分钟、5~15 分钟、>15 分钟
     */
    private static final long STAGE_FAST_MINUTES = 5;
    private static final long STAGE_MIDDLE_MINUTES = 15;
    /**
     * 各档回查间隔（秒）
     */
    private static final long INTERVAL_FAST_SECONDS = 60;
    private static final long INTERVAL_MIDDLE_SECONDS = 120;
    private static final long INTERVAL_SLOW_SECONDS = 300;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private InvoiceService invoiceService;
    @Autowired
    private EleInvoiceHandlerContext invoiceHandlerContext;

    /**
     * 每分钟调度一次；单实例守卫与自动开票轮询一致（避免多实例重复回查）。
     * 队列为空时直接返回，不做任何第三方调用。
     */
    @Scheduled(fixedDelay = 60000)
    public void redPunchConfirmTask() {
        if (!CommonUtil.isAppOne()) {
            return;
        }
        Set<Object> members = redisUtil.sGet(Constants.INVOICE_RED_CONFIRM_ID);
        if (CollUtil.isEmpty(members)) {
            return;
        }
        for (Object member : members) {
            try {
                confirmOne(String.valueOf(member));
            } catch (Exception e) {
                // 单条失败不影响其它记录：保留在队列里，下一档继续回查
                log.error("红冲受理回查异常 member={}", member, e);
            }
        }
    }

    /**
     * 处理单条受理记录（队列成员格式：记录id|订单号）
     */
    private void confirmOne(String member) {
        String[] parts = member.split("\\|", 3);
        Long recordId = parseRecordId(parts[0]);
        String billNumber = parts.length > 1 ? parts[1] : null;
        // 支付订单id（写发票流水的订单号）：历史成员可能没有这一段，取不到时按 null 处理
        Integer notifyId = parts.length > 2 ? parseNotifyId(parts[2]) : null;
        if (recordId == null || StrUtil.isBlank(billNumber)) {
            // 成员格式异常（老数据/人工写入）：出队，避免每分钟空转；状态可由人工「同步发票状态」收敛
            log.warn("红冲回查队列成员格式异常，出队 member={}", member);
            redisUtil.setRemove(Constants.INVOICE_RED_CONFIRM_ID, member);
            return;
        }
        ZpInvoiceRecord record = invoiceService.getById(recordId);
        // 记录已删除或已被其它路径收敛（人工同步/自动开票确认）：出队
        if (record == null || !Objects.equals(InvoiceStatusEnum.RED_PUNCH_ING.getInvoiceStatus(), record.getStatus())) {
            redisUtil.setRemove(Constants.INVOICE_RED_CONFIRM_ID, member);
            return;
        }
        // 受理时间缺失（并发写入等）时用 update_time 兜底，避免这条记录永远等不到超时
        long acceptedAt = record.getRedReqTime() != null ? record.getRedReqTime().getTime() : record.getUpdateTime().getTime();
        long minutes = (System.currentTimeMillis() - acceptedAt) / 60000L;
        if (minutes >= CONFIRM_WINDOW_MINUTES) {
            // 超时兜底：回到「已开票」+ 人工核实提示（不判失败，原蓝票仍有效、红冲可能仍在进行），并写一条失败流水
            invoiceService.updateRedPunchTimeout(record.getShId(), recordId, notifyId, record.getRedReqBillNo());
            redisUtil.setRemove(Constants.INVOICE_RED_CONFIRM_ID, member);
            return;
        }
        // 节流：同一记录按档位间隔回查一次（TTL 未到期说明本轮刚查过）
        String throttleKey = Constants.INVOICE_RED_CONFIRM_CHECK + recordId;
        if (redisUtil.hasKey(throttleKey)) {
            return;
        }
        redisUtil.set(throttleKey, 1, intervalSeconds(minutes));
        // 回查票况：第三方还没红冲完时返回 null，保持「红冲处理中」等下一档
        InvoiceConfirmResult result = invoiceHandlerContext.getHandler(record.getShId()).syncInvoiceData(record.getShId(), billNumber);
        if (result == null) {
            return;
        }
        if (Objects.equals(InvoiceStatusEnum.RED_PUNCH.getInvoiceStatus(), result.getInvoiceStatus())) {
            // 已红冲：落「已红冲」+ 红字发票号（流水由实现侧记，原因列写红字发票号）
            invoiceService.updateRedPunchStatus(record.getShId(), recordId, true, notifyId, null, null, result.getInvoiceNum());
            redisUtil.setRemove(Constants.INVOICE_RED_CONFIRM_ID, member);
            log.info("红冲受理回查确认已红冲 recordId={} 红字发票号={}", recordId, result.getInvoiceNum());
            return;
        }
        if (Objects.equals(InvoiceStatusEnum.FAIL.getInvoiceStatus(), result.getInvoiceStatus())) {
            // 第三方明确"开具失败"：回到「已开票」+ 失败原因（同时写失败流水），让秘书处可重试
            invoiceService.updateRedPunchStatus(record.getShId(), recordId, false, notifyId, null, StrUtil.blankToDefault(result.getReason(), "票税通红冲失败"), null);
            redisUtil.setRemove(Constants.INVOICE_RED_CONFIRM_ID, member);
            return;
        }
        // 仍是蓝票正常状态：确认单还没走完，保持「红冲处理中」等下一档
        log.info("红冲受理回查仍未完成 recordId={} 已等待{}分钟", recordId, minutes);
    }

    /**
     * 退避间隔（秒）：越接近窗口上限查得越稀，降低第三方调用量
     */
    private long intervalSeconds(long minutes) {
        if (minutes < STAGE_FAST_MINUTES) {
            return INTERVAL_FAST_SECONDS;
        }
        if (minutes < STAGE_MIDDLE_MINUTES) {
            return INTERVAL_MIDDLE_SECONDS;
        }
        return INTERVAL_SLOW_SECONDS;
    }

    private Long parseRecordId(String value) {
        try {
            return Long.valueOf(value.trim());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 解析支付订单id（队列成员第三段）；空串/非法值返回 null，流水写不出来但不影响状态收敛
     */
    private Integer parseNotifyId(String value) {
        try {
            return StrUtil.isBlank(value) ? null : Integer.valueOf(value.trim());
        } catch (Exception e) {
            return null;
        }
    }
}
