package com.shy.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * 现场扫码报名单「可以签到了」事件。
 * <p>
 * 微信支付到账、对公确认到账、审核通过变成已报名时，会在各自事务里发布
 * （免费报名没有支付回调，由报名页调 /signBatch 触发）。
 * activity 域在事务提交后再按 {@code is_live} 决定签不签：报名数据必须先提交，
 * 签到事务才能读到「已报名」，也不会和报名事务互相等锁。
 * 签谁由 activity 域按单类型和场景决定：多人报名单整单签（含提交人本人）；
 * 本人报名单只在支付到账以外的场景（对公到账、审核通过）签——支付到账时本人会回详情页自己签。
 */
public class SignUpOfflinePayConfirmedEvent extends ApplicationEvent {
    /**
     * 财务确认对公到账
     */
    public static final String SCENE_OFFLINE = "offline";
    /**
     * 微信/支付宝/免费等支付到账（不含现场支付、对公）
     */
    public static final String SCENE_PAY = "pay";
    /**
     * 审核通过且报名状态已是已报名
     */
    public static final String SCENE_AUDIT = "audit";
    /**
     * 协会 id
     */
    private final Integer shId;
    /**
     * 报名申请单 id（xhy_sign_up_request.id）
     */
    private final Long requestId;
    /**
     * 支付单 id（zp_pay_notify.id），审核时尚无订单时为空，只用于日志追溯
     */
    private final Integer notifyId;
    /**
     * 签到人 check_admin：对公/审核记操作人，支付到账记报名单提交人
     */
    private final Long operatorUserId;
    /**
     * 触发场景，取值见本类 SCENE_*：用于日志，也用于判断要不要签「本人报名单」（只有对公到账、审核通过签）
     */
    private final String scene;

    public SignUpOfflinePayConfirmedEvent(Integer shId, Long requestId, Integer notifyId, Long operatorUserId, String scene) {
        super(requestId);
        this.shId = shId;
        this.requestId = requestId;
        this.notifyId = notifyId;
        this.operatorUserId = operatorUserId;
        this.scene = scene;
    }

    /**
     * 协会 id
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 报名申请单 id（xhy_sign_up_request.id）
     */
    public Long getRequestId() {
        return this.requestId;
    }

    /**
     * 支付单 id（zp_pay_notify.id），审核时尚无订单时为空，只用于日志追溯
     */
    public Integer getNotifyId() {
        return this.notifyId;
    }

    /**
     * 签到人 check_admin：对公/审核记操作人，支付到账记报名单提交人
     */
    public Long getOperatorUserId() {
        return this.operatorUserId;
    }

    /**
     * 触发场景，取值见本类 SCENE_*：用于日志，也用于判断要不要签「本人报名单」（只有对公到账、审核通过签）
     */
    public String getScene() {
        return this.scene;
    }
}
