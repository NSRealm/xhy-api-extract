package com.shy.db.pay.event;

import java.math.BigDecimal;

/**
 * 支付回调事件 — 每次微信/第三方支付回调无论成功失败都发布此事件，
 * 由 {@link com.shy.db.pay.listener.PayNotifyEventListener} 异步持久化到 zp_pay_notify_log 表。
 *
 * @author lxl
 * @since 2026-07-31
 */
public class PayNotifyEvent {
    /**
     * 商户订单号（从解析结果中提取，解析失败时可能为空）
     */
    private String outTradeNo;
    /**
     * 回调原始请求体（XML/JSON），解析失败时最重要的排查依据
     */
    private String rawBody;
    /**
     * 微信/第三方支付订单号
     */
    private String transactionId;
    /**
     * 关联 zp_pay_notify.id（能关联到时填写）
     */
    private Integer notifyId;
    /**
     * 商会 ID（能关联到时填写）
     */
    private Integer shId;
    /**
     * 回调解析后的参数 JSON（PayNotifyRequestBo 序列化）
     */
    private String parsedBody;
    /**
     * 处理结果状态码：
     * <ul>
     *   <li>1  — 成功</li>
     *   <li>0  — 重复回调（幂等放行）</li>
     *   <li>-1 — 请求解析失败（requestBo == null）</li>
     *   <li>-2 — 支付未成功（微信返回非 SUCCESS）</li>
     *   <li>-3 — 核心参数缺失</li>
     *   <li>-4 — 数据库中未找到对应订单</li>
     *   <li>-5 — 业务处理异常</li>
     * </ul>
     */
    private Integer resultStatus;
    /**
     * 失败原因（成功时为空）
     */
    private String errorMsg;
    /**
     * 支付金额（分），从 requestBo 中提取
     */
    private BigDecimal totalFee;
    /**
     * 支付类型：1-微信小程序 2-华夏银行 3-汇付天下 4-富友 5-翼令
     */
    private Integer payType;
    /**
     * 处理耗时（毫秒）
     */
    private long costMs;

    public PayNotifyEvent() {
    }

    /**
     * 商户订单号（从解析结果中提取，解析失败时可能为空）
     */
    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    /**
     * 回调原始请求体（XML/JSON），解析失败时最重要的排查依据
     */
    public String getRawBody() {
        return this.rawBody;
    }

    /**
     * 微信/第三方支付订单号
     */
    public String getTransactionId() {
        return this.transactionId;
    }

    /**
     * 关联 zp_pay_notify.id（能关联到时填写）
     */
    public Integer getNotifyId() {
        return this.notifyId;
    }

    /**
     * 商会 ID（能关联到时填写）
     */
    public Integer getShId() {
        return this.shId;
    }

    /**
     * 回调解析后的参数 JSON（PayNotifyRequestBo 序列化）
     */
    public String getParsedBody() {
        return this.parsedBody;
    }

    /**
     * 处理结果状态码：
     * <ul>
     *   <li>1  — 成功</li>
     *   <li>0  — 重复回调（幂等放行）</li>
     *   <li>-1 — 请求解析失败（requestBo == null）</li>
     *   <li>-2 — 支付未成功（微信返回非 SUCCESS）</li>
     *   <li>-3 — 核心参数缺失</li>
     *   <li>-4 — 数据库中未找到对应订单</li>
     *   <li>-5 — 业务处理异常</li>
     * </ul>
     */
    public Integer getResultStatus() {
        return this.resultStatus;
    }

    /**
     * 失败原因（成功时为空）
     */
    public String getErrorMsg() {
        return this.errorMsg;
    }

    /**
     * 支付金额（分），从 requestBo 中提取
     */
    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    /**
     * 支付类型：1-微信小程序 2-华夏银行 3-汇付天下 4-富友 5-翼令
     */
    public Integer getPayType() {
        return this.payType;
    }

    /**
     * 处理耗时（毫秒）
     */
    public long getCostMs() {
        return this.costMs;
    }

    /**
     * 商户订单号（从解析结果中提取，解析失败时可能为空）
     */
    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    /**
     * 回调原始请求体（XML/JSON），解析失败时最重要的排查依据
     */
    public void setRawBody(final String rawBody) {
        this.rawBody = rawBody;
    }

    /**
     * 微信/第三方支付订单号
     */
    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    /**
     * 关联 zp_pay_notify.id（能关联到时填写）
     */
    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    /**
     * 商会 ID（能关联到时填写）
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 回调解析后的参数 JSON（PayNotifyRequestBo 序列化）
     */
    public void setParsedBody(final String parsedBody) {
        this.parsedBody = parsedBody;
    }

    /**
     * 处理结果状态码：
     * <ul>
     *   <li>1  — 成功</li>
     *   <li>0  — 重复回调（幂等放行）</li>
     *   <li>-1 — 请求解析失败（requestBo == null）</li>
     *   <li>-2 — 支付未成功（微信返回非 SUCCESS）</li>
     *   <li>-3 — 核心参数缺失</li>
     *   <li>-4 — 数据库中未找到对应订单</li>
     *   <li>-5 — 业务处理异常</li>
     * </ul>
     */
    public void setResultStatus(final Integer resultStatus) {
        this.resultStatus = resultStatus;
    }

    /**
     * 失败原因（成功时为空）
     */
    public void setErrorMsg(final String errorMsg) {
        this.errorMsg = errorMsg;
    }

    /**
     * 支付金额（分），从 requestBo 中提取
     */
    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    /**
     * 支付类型：1-微信小程序 2-华夏银行 3-汇付天下 4-富友 5-翼令
     */
    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    /**
     * 处理耗时（毫秒）
     */
    public void setCostMs(final long costMs) {
        this.costMs = costMs;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PayNotifyEvent)) return false;
        final PayNotifyEvent other = (PayNotifyEvent) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getCostMs() != other.getCostMs()) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$resultStatus = this.getResultStatus();
        final Object other$resultStatus = other.getResultStatus();
        if (this$resultStatus == null ? other$resultStatus != null : !this$resultStatus.equals(other$resultStatus)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$rawBody = this.getRawBody();
        final Object other$rawBody = other.getRawBody();
        if (this$rawBody == null ? other$rawBody != null : !this$rawBody.equals(other$rawBody)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$parsedBody = this.getParsedBody();
        final Object other$parsedBody = other.getParsedBody();
        if (this$parsedBody == null ? other$parsedBody != null : !this$parsedBody.equals(other$parsedBody)) return false;
        final Object this$errorMsg = this.getErrorMsg();
        final Object other$errorMsg = other.getErrorMsg();
        if (this$errorMsg == null ? other$errorMsg != null : !this$errorMsg.equals(other$errorMsg)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PayNotifyEvent;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final long $costMs = this.getCostMs();
        result = result * PRIME + (int) ($costMs >>> 32 ^ $costMs);
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $resultStatus = this.getResultStatus();
        result = result * PRIME + ($resultStatus == null ? 43 : $resultStatus.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $rawBody = this.getRawBody();
        result = result * PRIME + ($rawBody == null ? 43 : $rawBody.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $parsedBody = this.getParsedBody();
        result = result * PRIME + ($parsedBody == null ? 43 : $parsedBody.hashCode());
        final Object $errorMsg = this.getErrorMsg();
        result = result * PRIME + ($errorMsg == null ? 43 : $errorMsg.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PayNotifyEvent(outTradeNo=" + this.getOutTradeNo() + ", rawBody=" + this.getRawBody() + ", transactionId=" + this.getTransactionId() + ", notifyId=" + this.getNotifyId() + ", shId=" + this.getShId() + ", parsedBody=" + this.getParsedBody() + ", resultStatus=" + this.getResultStatus() + ", errorMsg=" + this.getErrorMsg() + ", totalFee=" + this.getTotalFee() + ", payType=" + this.getPayType() + ", costMs=" + this.getCostMs() + ")";
    }
}
