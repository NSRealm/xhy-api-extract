package com.shy.db.event;

import java.util.List;

/**
 * 「缴纳会费后找不到入会流程实例」事件（member 域内部事件）。
 * <p>
 * 背景（技术债 TD-018-风险）：微信支付回调先把订单置为已支付（`WxPayController`，无事务、立即提交），
 * 再调业务自动审核；原先业务对"有订单但无流程"的申请直接抛 {@code BizException}，回调返回失败，
 * 而渠道重投又会命中"重复回调、订单已支付"直接返回成功 → **业务永久未执行**。
 * <p>
 * 现在改为：跳过该申请的自动审核（不抛错，回调正常返回），并发布本事件在**事务提交后**异步告警，
 * 由人工补流程或按"无需审核"补跑。告警走提交后事件的原因是：企微 HTTP 调用不能放在事务里。
 */
public class MemberApplyNoProcessEvent {
    /**
     * 商会 ID
     */
    private final Integer shId;
    /**
     * 支付单 ID
     */
    private final Integer payId;
    /**
     * 缺流程实例的申请 ID 列表
     */
    private final List<Long> applyIds;

    public MemberApplyNoProcessEvent(Integer shId, Integer payId, List<Long> applyIds) {
        this.shId = shId;
        this.payId = payId;
        this.applyIds = applyIds;
    }

    /**
     * 商会 ID
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 支付单 ID
     */
    public Integer getPayId() {
        return this.payId;
    }

    /**
     * 缺流程实例的申请 ID 列表
     */
    public List<Long> getApplyIds() {
        return this.applyIds;
    }
}
