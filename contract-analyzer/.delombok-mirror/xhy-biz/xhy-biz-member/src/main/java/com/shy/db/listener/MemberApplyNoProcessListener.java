package com.shy.db.listener;

import com.shy.db.event.MemberApplyNoProcessEvent;
import com.shy.db.service.QyWxBotMessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * 「缴纳会费后找不到入会流程实例」的告警监听器。
 * <p>
 * 提交后 + 异步：既不占用支付回调事务，也不会因为告警失败反过来影响订单已支付的落库
 * （企微 HTTP 调用绝不能放在事务内，见仓库事务硬规则①）。
 */
@Component
public class MemberApplyNoProcessListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private QyWxBotMessageService qyWxBotMessageService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleMemberApplyNoProcess(MemberApplyNoProcessEvent event) {
        String content = "【入会缴费-流程缺失】商会 " + event.getShId() + " 支付单 " + event.getPayId()
                + " 对应的入会申请未找到流程实例，已跳过自动审核，请人工处理。applyIds=" + event.getApplyIds();
        logger.error(content);
        try {
            qyWxBotMessageService.sendText(content);
        } catch (Exception e) {
            logger.error("流程缺失告警发送失败: {}", content, e);
        }
    }
}
