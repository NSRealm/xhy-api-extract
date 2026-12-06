package com.shy.db.event;

import com.shy.common.event.SignUpOfflinePayConfirmedEvent;
import com.shy.db.service.ActivityUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import javax.annotation.Resource;

/**
 * 现场扫码报名单变为「已报名」后自动签到（activity 域）。
 * <p>
 * 为什么是监听器而不是在支付/报名域直接调：报名状态写在支付或审核事务里，签到是活动域的写操作，
 * 必须等本地事务提交之后再执行（{@link TransactionPhase#AFTER_COMMIT}），否则读不到已提交数据、
 * 也可能和报名事务互相等锁。签到失败只记日志，不回滚已经成功的到账或审核，漏签由后台签到列表补。
 */
@Component
public class SignUpOfflinePaidCheckListener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Resource
    private ActivityUserService activityUserService;

    /**
     * 报名状态提交后异步执行：线上单、培训/考试/展会、要求本人签到、活动已结束都不签。
     * 支付到账只签多人报名单（本人报名单的本人由详情页 /sign 自己签）；
     * 对公到账、审核通过整单签（含提交人本人）。
     */
    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void onOfflinePayConfirmed(SignUpOfflinePayConfirmedEvent event) {
        try {
            // 只有对公到账、审核通过才签「本人报名单」（确认/审核时人可能已离场）；
            // 支付到账不签：本人由详情页 /sign 自己签，后端签了会和它重复。
            // 用白名单而不是 !SCENE_PAY 反选：将来新增场景默认不签本人单，避免误签。
            boolean signSingleOrder = SignUpOfflinePayConfirmedEvent.SCENE_OFFLINE.equals(event.getScene())
                    || SignUpOfflinePayConfirmedEvent.SCENE_AUDIT.equals(event.getScene());
            int signed = activityUserService.updateCheckStatusByOfflinePaid(
                    event.getRequestId(), event.getOperatorUserId(), signSingleOrder);
            logger.info("现场报名自动签到 scene={}, shId={}, requestId={}, notifyId={}, operator={}, signSingleOrder={}, signed={}",
                    event.getScene(), event.getShId(), event.getRequestId(), event.getNotifyId(),
                    event.getOperatorUserId(), signSingleOrder, signed);
        } catch (Exception e) {
            // 到账或审核已在别的域提交，这里失败只影响自动签到，不能把异常抛回财务/审核操作
            logger.error("现场报名自动签到失败 scene={}, shId={}, requestId={}, notifyId={}",
                    event.getScene(), event.getShId(), event.getRequestId(), event.getNotifyId(), e);
        }
    }
}
