package com.shy.db.order.listener;

import com.shy.db.order.event.SslConfigAfterPaidEvent;
import com.shy.db.spi.order.SslConfigSpi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * order 域支付成功后的异步副作用监听器：SSL 证书订单自动一键配置。
 * <p>
 * SPI 实现只在超管应用存在（{@code SuperSslConfigService}），其它应用取不到实现时跳过（与原实现一致）。
 * 必须提交后触发：SPI 内部会另起线程按 orderId 回查订单，提交前回查读不到已支付状态。
 */
@Component
public class SslConfigAfterPaidListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 实现仅在 super-admin 进程存在。不可用 @Autowired(required=false)+@Lazy：
     * 无 Bean 时 Spring 仍会抛 Optional dependency not present for lazy injection point。
     */
    @Autowired
    private ObjectProvider<SslConfigSpi> sslConfigSpiProvider;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleSslConfigAfterPaid(SslConfigAfterPaidEvent event) {
        try {
            SslConfigSpi sslConfigSpi = sslConfigSpiProvider.getIfAvailable();
            if (sslConfigSpi == null) {
                logger.info("当前进程无 SslConfigSpi 实现，跳过 SSL 自动一键配置 orderId={}", event.getOrderId());
                return;
            }
            sslConfigSpi.configSslAfterPaid(event.getOrderId());
        } catch (Exception e) {
            logger.error("SSL自动一键配置失败，不影响支付结果 orderId={}", event.getOrderId(), e);
        }
    }
}
