package com.shy.db.service.impl;

import com.shy.common.event.WxCodeGenEvent;
import com.shy.db.service.ActivityWxacodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * 业务小程序码生成监听器：把"微信生成码 + 上传 COS"从保存事务里挪到事务提交之后。
 *
 * <p>为什么提交后：微信接口与 COS 都是外部调用，放在保存事务里会把事务拖住（2026-09-24 线上
 * DAS「事务未提交」现场就是活动保存事务内调微信生成码）；为什么异步：AFTER_COMMIT 同线程写库会碰到
 * 已提交连接仍绑定的坑（与 {@code DeclareRecordNoGenerateListener} 的经验一致）。</p>
 *
 * <p>失败处理交给 {@code tryGenCode}：它内部已 catch + 记 ERROR，失败只留空码、不回滚业务
 * （2026-09-28 需求方确认口径：码失败继续、不回滚），所以这里不再重复包一层 try/catch。</p>
 */
@Component
public class WxCodeGenListener {

    @Autowired
    private ActivityWxacodeService wxCodeService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onWxCodeGen(WxCodeGenEvent event) {
        wxCodeService.tryGenCode(event.getShId(), event.getWxCodeType(), event.getSubjectId());
    }
}
