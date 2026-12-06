package com.shy.db.pay.listener;

import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyPayNotifyLogMapper;
import com.shy.db.entity.XhyPayNotifyLog;
import com.shy.db.pay.event.PayNotifyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 支付回调事件监听器 — 异步将每次回调的处理结果持久化到 zp_pay_notify_log。
 * <p>
 * 不阻塞微信回调的响应（微信要求 5 秒内应答），使用 {@link Async} 异步执行。
 *
 * @author lxl
 * @since 2026-07-31
 */
@Component
public class PayNotifyEventListener {

    private static final Logger logger = LoggerFactory.getLogger(PayNotifyEventListener.class);

    /** notify_parsed / notify_raw 字段最大长度限制，超长截断 */
    private static final int MAX_TEXT_LENGTH = 4000;

    @Autowired
    private XhyPayNotifyLogMapper payNotifyLogMapper;

    @Async
    @EventListener
    public void handlePayNotify(PayNotifyEvent event) {
        try {
            XhyPayNotifyLog log = new XhyPayNotifyLog();
            log.setId(SequenceUtils.getLongSequence());
            log.setShId(event.getShId());
            log.setOutTradeNo(event.getOutTradeNo());
            log.setTransactionId(event.getTransactionId());
            log.setNotifyId(event.getNotifyId());
            log.setResultStatus(event.getResultStatus());
            log.setErrorMsg(event.getErrorMsg());
            log.setTotalFee(event.getTotalFee());
            log.setPayType(event.getPayType());
            log.setCostMs((int) event.getCostMs());
            log.setCreateTime(new Date());
            log.setNotifyParsed(event.getParsedBody());
            log.setNotifyRaw(event.getRawBody());
            payNotifyLogMapper.insertSelective(log);
        } catch (Exception e) {
            // 回调日志落库失败不应影响主流程，仅记录错误
            logger.error("支付回调日志落库失败: event={}", event, e);
        }
    }
}
