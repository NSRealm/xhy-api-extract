package com.shy.db.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 支付回调日志表 — 每次微信/第三方支付回调无论成败均记录一条。
 *
 * @author lxl
 * @since 2026-07-31
 */
@Table(name = "`xhy_pay_notify_log`")
public class XhyPayNotifyLog implements Serializable {

    /** 主键（Snowflake） */
    @Id
    @Column(name = "`id`")
    private Long id;

    /** 商会 ID（能从订单关联到时填写） */
    @Column(name = "`sh_id`")
    private Integer shId;

    /** 商户订单号 */
    @Column(name = "`out_trade_no`")
    private String outTradeNo;

    /** 微信/第三方支付订单号 */
    @Column(name = "`transaction_id`")
    private String transactionId;

    /** 关联 zp_pay_notify.id */
    @Column(name = "`notify_id`")
    private Integer notifyId;

    /** 回调解析后的参数 JSON */
    @Column(name = "`notify_parsed`")
    private String notifyParsed;

    /** 回调原始请求体（XML/JSON），解析失败时最重要的排查依据 */
    @Column(name = "`notify_raw`")
    private String notifyRaw;

    /**
     * 处理结果状态码：
     * <ul>
     *   <li>1  — 成功</li>
     *   <li>0  — 重复回调（幂等放行/Redis 锁未拿到）</li>
     *   <li>-1 — 请求解析失败</li>
     *   <li>-2 — 支付未成功</li>
     *   <li>-3 — 核心参数缺失</li>
     *   <li>-4 — 数据库中未找到对应订单</li>
     *   <li>-5 — 业务处理异常</li>
     * </ul>
     */
    @Column(name = "`result_status`")
    private Integer resultStatus;

    /** 失败原因（成功时为空串） */
    @Column(name = "`error_msg`")
    private String errorMsg;

    /** 支付金额（元） */
    @Column(name = "`total_fee`")
    private BigDecimal totalFee;

    /** 支付类型：1-微信小程序 2-华夏银行 3-汇付天下 4-富友 5-翼令 */
    @Column(name = "`pay_type`")
    private Integer payType;

    /** 处理耗时（毫秒） */
    @Column(name = "`cost_ms`")
    private Integer costMs;

    @Column(name = "`create_time`")
    private Date createTime;

    // ========== Getters & Setters ==========

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getShId() {
        return shId;
    }

    public void setShId(Integer shId) {
        this.shId = shId;
    }

    public String getOutTradeNo() {
        return outTradeNo;
    }

    public void setOutTradeNo(String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getNotifyId() {
        return notifyId;
    }

    public void setNotifyId(Integer notifyId) {
        this.notifyId = notifyId;
    }

    public String getNotifyParsed() {
        return notifyParsed;
    }

    public void setNotifyParsed(String notifyParsed) {
        this.notifyParsed = notifyParsed;
    }

    public String getNotifyRaw() {
        return notifyRaw;
    }

    public void setNotifyRaw(String notifyRaw) {
        this.notifyRaw = notifyRaw;
    }

    public Integer getResultStatus() {
        return resultStatus;
    }

    public void setResultStatus(Integer resultStatus) {
        this.resultStatus = resultStatus;
    }

    public String getErrorMsg() {
        return errorMsg;
    }

    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }

    public void setTotalFee(BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public Integer getPayType() {
        return payType;
    }

    public void setPayType(Integer payType) {
        this.payType = payType;
    }

    public Integer getCostMs() {
        return costMs;
    }

    public void setCostMs(Integer costMs) {
        this.costMs = costMs;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}
