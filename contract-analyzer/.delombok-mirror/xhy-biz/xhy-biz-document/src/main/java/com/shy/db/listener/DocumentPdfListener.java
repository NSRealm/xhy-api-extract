package com.shy.db.listener;

import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.event.ProcessApprovedEvent;
import com.shy.db.service.DocumentPdfService;
import com.shy.db.service.DocumentSealService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import javax.annotation.Resource;

/**
 * 公文出件监听器：流程通过（事务提交后）生成定稿 PDF，再由盖章服务决定是否接着盖章。
 * <p>
 * 为什么必须放在事务之外（{@code AFTER_COMMIT}）：渲染 PDF 与上传 COS 都是外部耗时动作，
 * 塞进流程事务里就是"持锁等外部"（撞 {@code server/xhy/AGENTS.md} 事务红线 ①⑦）。
 * <p>
 * 事件刻意**不实现** {@code InvokeAsync}：那会被 {@code EventConfig} 在发布时（=提交前）就丢线程池，
 * 破坏 AFTER_COMMIT 语义。
 */
@Component
public class DocumentPdfListener {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DocumentPdfListener.class);
    @Resource
    private DocumentPdfService documentPdfService;
    @Resource
    private DocumentSealService documentSealService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onApproved(ProcessApprovedEvent event) {
        // 第一行就按流程类型过滤：本监听器挂在通用的"流程通过"事件上，不过滤会给所有业务出 PDF
        if (event == null || !Integer.valueOf(ProcessTypeEnum.DOCUMENT_APPLY.getType()).equals(event.getProcessType())) {
            return;
        }
        Long docId = event.getSubjectId();
        Integer shId = event.getShId();
        try {
            // 出件失败不影响"已签发"这个业务事实：列表 hasPdf=false 出「重新生成」入口，由人补
            documentPdfService.getOrCreatePdf(shId, docId);
        } catch (Exception e) {
            log.error("公文出件失败，需人工点「重新生成」 shId={} docId={}", shId, docId, e);
            return;
        }
        // 盖章内部再判「模板没配章 → 不盖」；自动盖章失败只落 status=5 + 原因，不抛回本线程
        documentSealService.updateSealAfterIssued(shId, docId);
    }
}
