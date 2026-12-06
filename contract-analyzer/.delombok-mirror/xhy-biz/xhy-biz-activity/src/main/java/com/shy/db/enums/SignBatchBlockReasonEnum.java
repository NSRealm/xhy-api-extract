package com.shy.db.enums;

/**
 * 现场多人报名「整单代签」的拦截原因：{@code SignBatchResultBo.blockReason} 的唯一取值来源。
 * <p>
 * 为什么单独成枚举：blockReason 是小程序按 key 匹配提示文案的对外契约。原先 8 个字符串常量散在
 * SignBatchResultBo 里，加一个值、改一个 key 都没有编译期约束，前端只能靠人肉同步；集中到这里后
 * 只有一处定义（下发给前端的仍是这些字符串，JSON 结构不变、前端零改动），每种情况的业务口径
 * 就写在对应常量上，新增原因必须落在枚举内。改动 key 等于改接口。
 */
public enum SignBatchBlockReasonEnum {
    /**
     * 无阻断：能签的都签了（或本来就没有待签的人）
     */
    NONE("none"), /**
     * 活动要求本人现场签到（手写签名/拍照打卡/定位/入场码），不批量代签
     */
    SELF_CHECK_IN("selfCheckIn"), /**
     * 报名单提交超过 60 分钟，且没有支付单可走自动签到：只防拿旧单号直调
     */
    EXPIRED("expired"), /**
     * 已超过当场代签窗口，但已有支付单：到账监听会整单补签，页面不要再叫用户去签到处
     */
    AUTO_SIGN("autoSign"), /**
     * 对公待复核(4)：当场不签，确认到账后由监听整单补签
     */
    OFFLINE_AUDIT("offlineAudit"), /**
     * 现场支付(6)：秘书处逐人确认收款时才签到
     */
    LIVE_PAY("livePay"), /**
     * 待支付(3)
     */
    PENDING_PAY("pendingPay"), /**
     * 待审核(-1/5)：审核通过后由监听整单补签
     */
    AUDITING("auditing");
    /**
     * 前端契约值（blockReason 原样下发），改动即改接口
     */
    private final String key;

    public static SignBatchBlockReasonEnum getByKey(String key) {
        for (SignBatchBlockReasonEnum value : values()) {
            if (value.key.equals(key)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 前端契约值（blockReason 原样下发），改动即改接口
     */
    public String getKey() {
        return this.key;
    }

    private SignBatchBlockReasonEnum(final String key) {
        this.key = key;
    }
}
