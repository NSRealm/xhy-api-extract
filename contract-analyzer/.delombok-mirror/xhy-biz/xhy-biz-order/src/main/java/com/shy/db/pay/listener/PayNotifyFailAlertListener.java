package com.shy.db.pay.listener;

import cn.hutool.core.date.DateUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.pay.event.PayNotifyEvent;
import com.shy.db.service.QyWxBotMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付回调失败告警监听器 —— 把「钱可能已到账、但业务没跑完」的回调结果推送到企业微信值班群。
 * <p>
 * 为什么需要：回调里先落「已支付」再执行业务（WxPayController#payNotify），业务抛异常时订单已支付，
 * 渠道重投又被「重复回调」直接放行，业务会永久停在未执行状态（TD-018），此前只能靠人工发现。
 * 这里把这类失败主动推给值班群，避免静默丢单。
 * <p>
 * 异步监听：不占用回调线程（微信要求 5 秒内应答）；告警发送失败也不影响回调日志落库与业务主流程。
 */
@Component
public class PayNotifyFailAlertListener {

    private static final Logger logger = LoggerFactory.getLogger(PayNotifyFailAlertListener.class);

    /** 回调结果：未找到对应订单（渠道已回调，本地没有这笔订单） */
    private static final int RESULT_ORDER_NOT_FOUND = -4;

    /** 回调结果：业务处理异常（支付状态已落库，后续业务抛错） */
    private static final int RESULT_BIZ_ERROR = -5;

    /** 同一笔订单的告警抑制窗口（秒），避免渠道重投或多次失败重复刷屏 */
    private static final long ALERT_DEDUPE_SECONDS = 3600L;

    private static final String ALERT_DEDUPE_KEY_PREFIX = "payNotify:failAlert:";

    /** 告警里保留的失败原因最大长度，异常信息过长时截断 */
    private static final int MAX_ERROR_LENGTH = 200;

    @Resource
    private QyWxBotMessageService qyWxBotMessageService;

    @Resource
    private RedisUtil redisUtil;

    @Async
    @EventListener
    public void handlePayNotifyFail(PayNotifyEvent event) {
        Integer resultStatus = event.getResultStatus();
        // 成功、重复回调、支付未成功、解析/参数类失败都不属于「已到账但业务未完成」，不告警
        if (resultStatus == null
                || (resultStatus != RESULT_ORDER_NOT_FOUND && resultStatus != RESULT_BIZ_ERROR)) {
            return;
        }
        String dedupeKey = buildDedupeKey(event);
        if (dedupeKey != null && !Boolean.TRUE.equals(redisUtil.setIfAbsent(dedupeKey, "1", ALERT_DEDUPE_SECONDS))) {
            // 同一订单在窗口内已告警过（或 Redis 异常拿不到锁）：不重复打扰
            return;
        }
        String content = resultStatus == RESULT_BIZ_ERROR
                ? buildBizErrorContent(event)
                : buildOrderNotFoundContent(event);
        try {
            // 复用现有企微机器人 webhook；内容拼成单行，避免机器人 JSON 文本消息因换行解析失败
            qyWxBotMessageService.sendText(content);
        } catch (Exception e) {
            // 回调结果本身已由 PayNotifyEventListener 落 xhy_pay_notify_log，这里只记录告警发送失败
            logger.error("支付回调失败告警发送失败: {}", content, e);
        }
    }

    /**
     * 告警去重键：优先支付单号，其次商户订单号/渠道流水号；都取不到时不抑制。
     */
    private String buildDedupeKey(PayNotifyEvent event) {
        if (event.getNotifyId() != null) {
            return ALERT_DEDUPE_KEY_PREFIX + event.getNotifyId();
        }
        if (event.getOutTradeNo() != null) {
            return ALERT_DEDUPE_KEY_PREFIX + event.getOutTradeNo();
        }
        if (event.getTransactionId() != null) {
            return ALERT_DEDUPE_KEY_PREFIX + event.getTransactionId();
        }
        return null;
    }

    private String buildBizErrorContent(PayNotifyEvent event) {
        return "【支付回调业务失败】租户 " + value(event.getShId())
                + "，支付单 " + value(event.getNotifyId())
                + "，商户订单号 " + value(event.getOutTradeNo())
                + "，金额 " + fenToYuan(event.getTotalFee())
                + "，原因：" + sanitize(event.getErrorMsg())
                + "。订单已置为已支付但后续业务未完成，请人工核对后重跑，时间 " + now();
    }

    private String buildOrderNotFoundContent(PayNotifyEvent event) {
        return "【支付回调订单缺失】租户 " + value(event.getShId())
                + "，商户订单号 " + value(event.getOutTradeNo())
                + "，渠道流水号 " + value(event.getTransactionId())
                + "，金额 " + fenToYuan(event.getTotalFee())
                + "。渠道已回调但本地未找到对应订单，请核对订单/商户配置，时间 " + now();
    }

    /**
     * 金额按分入参，告警里转成元展示，避免值班同学误读。
     */
    private String fenToYuan(BigDecimal totalFee) {
        return totalFee == null ? "未知" : totalFee.movePointLeft(2).toPlainString() + " 元";
    }

    private String value(Object value) {
        return value == null ? "未知" : String.valueOf(value);
    }

    private String now() {
        return DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss");
    }

    /**
     * 企微机器人文本消息是直接拼 JSON 的，内容里的引号、反斜杠、换行会破坏报文，统一清掉。
     */
    private String sanitize(String text) {
        if (text == null || text.trim().isEmpty()) {
            return "未知";
        }
        String cleaned = text.replace("\"", "'")
                .replace("\\", "/")
                .replace("\r", " ")
                .replace("\n", " ")
                .trim();
        return cleaned.length() > MAX_ERROR_LENGTH ? cleaned.substring(0, MAX_ERROR_LENGTH) + "..." : cleaned;
    }
}
