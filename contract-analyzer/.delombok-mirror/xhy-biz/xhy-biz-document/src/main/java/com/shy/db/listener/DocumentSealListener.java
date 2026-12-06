package com.shy.db.listener;

import com.shy.db.event.DocumentSealRequestedEvent;
import com.shy.db.service.DocumentSealService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import javax.annotation.Resource;

/**
 * 公文盖章异步执行监听器：普通发起时占位已在请求线程写好，本类只负责换线程跑爱签调用链
 * （出件 → 传文件 → 定位落款 → 发起）；「盖章失败且已有合同号」的续用检查也在这里异步执行，
 * 避免请求线程被爱签状态查询/盖章件下载拖住。
 * <p>
 * 与 {@link DocumentPdfListener} 同一套范式（{@code @Async + AFTER_COMMIT}）。用事件解耦而不是让执行器反向注入
 * 盖章服务，是为了避免「盖章服务 ↔ 执行器」Bean 循环依赖（Spring Boot 2.7 默认禁止循环引用，启动即失败）。
 * <p>
 * 事件刻意**不实现** {@code InvokeAsync}：那会被 {@code EventConfig} 在发布时（=提交前）就丢线程池，
 * 破坏 AFTER_COMMIT 语义（占位事务未提交，异步线程可能读不到 status=4 而直接 return）。
 */
@Component
public class DocumentSealListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentSealListener.class);
    @Resource
    private DocumentSealService documentSealService;

    /**
     * 事务提交后异步执行盖章。盖章服务内部已把失败落到 status=5 + 中文原因，
     * 这里只兜异常：异步线程抛出去没人接，还会污染线程池的异常日志。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onSealRequested(DocumentSealRequestedEvent event) {
        // 事件字段判空：缺任一维度都没法定位副本，直接放弃（正常发布路径两者必传）
        if (event == null || event.getShId() == null || event.getDocId() == null) {
            return;
        }
        try {
            if (event.isResume()) {
                // status=5 且已有合同号：先异步查旧合同（查询/取件都是外部调用，不能放请求线程）
                documentSealService.updateSealResume(event.getShId(), event.getDocId());
            } else {
                documentSealService.updateSealExecute(event.getShId(), event.getDocId());
            }
        } catch (Exception e) {
            log.error("异步盖章执行异常 shId={} docId={} resume={}", event.getShId(), event.getDocId(), event.isResume(), e);
        }
    }
}
