package com.declare.listener;

import com.declare.event.DeclareRecordNoGenerateEvent;
import com.declare.service.ProjectDeclarationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * 正式提交事务提交后补项目编号。
 * <p>
 * 独立 Listener、不写在 {@code ProjectDeclarationServiceImpl} 上，原因与会员编号
 * {@code MemberEnrichAfterCreateListener} 相同：避免 JDK 动态代理导致监听方法调不到。
 * 使用 {@code @Async}：AFTER_COMMIT 同线程写库会碰到已提交连接仍绑定的问题（会员编号同样如此）。
 * 提交接口可能先返回、编号稍后回写；空号可在详情页点生成。
 */
@Component
public class DeclareRecordNoGenerateListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ProjectDeclarationService projectDeclarationService;

    /**
     * 主事务提交后再取号；无活动事务时（fallback）立即执行，保证仍不进提交写库事务。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void handleDeclareRecordNoGenerate(DeclareRecordNoGenerateEvent event) {
        try {
            // 提交场景未配规则不抛错，失败只记日志，空号可到详情页补
            projectDeclarationService.updateRecordNoIfAbsent(event.getShId(), event.getRecordId(), false);
        } catch (Exception e) {
            logger.error("申报编号生成失败 shId={} recordId={}", event.getShId(), event.getRecordId(), e);
        }
    }
}
