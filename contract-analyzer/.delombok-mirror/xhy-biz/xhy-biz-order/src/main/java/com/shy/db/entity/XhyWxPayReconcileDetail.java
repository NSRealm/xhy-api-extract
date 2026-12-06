package com.shy.db.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_wx_pay_reconcile_detail`")
public class XhyWxPayReconcileDetail implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`reconcile_id`")
    private Long reconcileId;
    @Column(name = "`sh_id`")
    private Integer shId;
    @Column(name = "`bill_date`")
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date billDate;
    /**
     * 1 微信账单导入，2 仅平台补充。
     */
    @Column(name = "`source_type`")
    private Integer sourceType;
    @Column(name = "`source_key`")
    private String sourceKey;
    @Column(name = "`wx_trade_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date wxTradeTime;
    @Column(name = "`wx_transaction_id`")
    private String wxTransactionId;
    @Column(name = "`wx_out_trade_no`")
    private String wxOutTradeNo;
    @Column(name = "`wx_refund_no`")
    private String wxRefundNo;
    @Column(name = "`wx_out_refund_no`")
    private String wxOutRefundNo;
    @Column(name = "`wx_trade_state`")
    private String wxTradeState;
    @Column(name = "`wx_refund_state`")
    private String wxRefundState;
    @Column(name = "`wx_amount`")
    private BigDecimal wxAmount;
    @Column(name = "`wx_flow_type`")
    private String wxFlowType;
    @Column(name = "`wx_raw_json`")
    private String wxRawJson;
    @Column(name = "`platform_pay_log_id`")
    private Long platformPayLogId;
    @Column(name = "`notify_id`")
    private Integer notifyId;
    @Column(name = "`platform_out_trade_no`")
    private String platformOutTradeNo;
    @Column(name = "`platform_transaction_id`")
    private String platformTransactionId;
    @Column(name = "`platform_amount`")
    private BigDecimal platformAmount;
    @Column(name = "`platform_flow_type`")
    private String platformFlowType;
    @Column(name = "`platform_trade_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date platformTradeTime;
    @Column(name = "`order_type`")
    private Integer orderType;
    @Column(name = "`match_result`")
    private String matchResult;
    @Column(name = "`diff_reason`")
    private String diffReason;
    @Column(name = "`remark`")
    private String remark;
    @Column(name = "`deleted`")
    private Boolean deleted;
    @Column(name = "`create_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    @Column(name = "`update_time`")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    public XhyWxPayReconcileDetail() {
    }

    public Long getId() {
        return this.id;
    }

    public Long getReconcileId() {
        return this.reconcileId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Date getBillDate() {
        return this.billDate;
    }

    /**
     * 1 微信账单导入，2 仅平台补充。
     */
    public Integer getSourceType() {
        return this.sourceType;
    }

    public String getSourceKey() {
        return this.sourceKey;
    }

    public Date getWxTradeTime() {
        return this.wxTradeTime;
    }

    public String getWxTransactionId() {
        return this.wxTransactionId;
    }

    public String getWxOutTradeNo() {
        return this.wxOutTradeNo;
    }

    public String getWxRefundNo() {
        return this.wxRefundNo;
    }

    public String getWxOutRefundNo() {
        return this.wxOutRefundNo;
    }

    public String getWxTradeState() {
        return this.wxTradeState;
    }

    public String getWxRefundState() {
        return this.wxRefundState;
    }

    public BigDecimal getWxAmount() {
        return this.wxAmount;
    }

    public String getWxFlowType() {
        return this.wxFlowType;
    }

    public String getWxRawJson() {
        return this.wxRawJson;
    }

    public Long getPlatformPayLogId() {
        return this.platformPayLogId;
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public String getPlatformOutTradeNo() {
        return this.platformOutTradeNo;
    }

    public String getPlatformTransactionId() {
        return this.platformTransactionId;
    }

    public BigDecimal getPlatformAmount() {
        return this.platformAmount;
    }

    public String getPlatformFlowType() {
        return this.platformFlowType;
    }

    public Date getPlatformTradeTime() {
        return this.platformTradeTime;
    }

    public Integer getOrderType() {
        return this.orderType;
    }

    public String getMatchResult() {
        return this.matchResult;
    }

    public String getDiffReason() {
        return this.diffReason;
    }

    public String getRemark() {
        return this.remark;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setReconcileId(final Long reconcileId) {
        this.reconcileId = reconcileId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setBillDate(final Date billDate) {
        this.billDate = billDate;
    }

    /**
     * 1 微信账单导入，2 仅平台补充。
     */
    public void setSourceType(final Integer sourceType) {
        this.sourceType = sourceType;
    }

    public void setSourceKey(final String sourceKey) {
        this.sourceKey = sourceKey;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setWxTradeTime(final Date wxTradeTime) {
        this.wxTradeTime = wxTradeTime;
    }

    public void setWxTransactionId(final String wxTransactionId) {
        this.wxTransactionId = wxTransactionId;
    }

    public void setWxOutTradeNo(final String wxOutTradeNo) {
        this.wxOutTradeNo = wxOutTradeNo;
    }

    public void setWxRefundNo(final String wxRefundNo) {
        this.wxRefundNo = wxRefundNo;
    }

    public void setWxOutRefundNo(final String wxOutRefundNo) {
        this.wxOutRefundNo = wxOutRefundNo;
    }

    public void setWxTradeState(final String wxTradeState) {
        this.wxTradeState = wxTradeState;
    }

    public void setWxRefundState(final String wxRefundState) {
        this.wxRefundState = wxRefundState;
    }

    public void setWxAmount(final BigDecimal wxAmount) {
        this.wxAmount = wxAmount;
    }

    public void setWxFlowType(final String wxFlowType) {
        this.wxFlowType = wxFlowType;
    }

    public void setWxRawJson(final String wxRawJson) {
        this.wxRawJson = wxRawJson;
    }

    public void setPlatformPayLogId(final Long platformPayLogId) {
        this.platformPayLogId = platformPayLogId;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setPlatformOutTradeNo(final String platformOutTradeNo) {
        this.platformOutTradeNo = platformOutTradeNo;
    }

    public void setPlatformTransactionId(final String platformTransactionId) {
        this.platformTransactionId = platformTransactionId;
    }

    public void setPlatformAmount(final BigDecimal platformAmount) {
        this.platformAmount = platformAmount;
    }

    public void setPlatformFlowType(final String platformFlowType) {
        this.platformFlowType = platformFlowType;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setPlatformTradeTime(final Date platformTradeTime) {
        this.platformTradeTime = platformTradeTime;
    }

    public void setOrderType(final Integer orderType) {
        this.orderType = orderType;
    }

    public void setMatchResult(final String matchResult) {
        this.matchResult = matchResult;
    }

    public void setDiffReason(final String diffReason) {
        this.diffReason = diffReason;
    }

    public void setRemark(final String remark) {
        this.remark = remark;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyWxPayReconcileDetail)) return false;
        final XhyWxPayReconcileDetail other = (XhyWxPayReconcileDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$reconcileId = this.getReconcileId();
        final Object other$reconcileId = other.getReconcileId();
        if (this$reconcileId == null ? other$reconcileId != null : !this$reconcileId.equals(other$reconcileId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$sourceType = this.getSourceType();
        final Object other$sourceType = other.getSourceType();
        if (this$sourceType == null ? other$sourceType != null : !this$sourceType.equals(other$sourceType)) return false;
        final Object this$platformPayLogId = this.getPlatformPayLogId();
        final Object other$platformPayLogId = other.getPlatformPayLogId();
        if (this$platformPayLogId == null ? other$platformPayLogId != null : !this$platformPayLogId.equals(other$platformPayLogId)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$orderType = this.getOrderType();
        final Object other$orderType = other.getOrderType();
        if (this$orderType == null ? other$orderType != null : !this$orderType.equals(other$orderType)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$billDate = this.getBillDate();
        final Object other$billDate = other.getBillDate();
        if (this$billDate == null ? other$billDate != null : !this$billDate.equals(other$billDate)) return false;
        final Object this$sourceKey = this.getSourceKey();
        final Object other$sourceKey = other.getSourceKey();
        if (this$sourceKey == null ? other$sourceKey != null : !this$sourceKey.equals(other$sourceKey)) return false;
        final Object this$wxTradeTime = this.getWxTradeTime();
        final Object other$wxTradeTime = other.getWxTradeTime();
        if (this$wxTradeTime == null ? other$wxTradeTime != null : !this$wxTradeTime.equals(other$wxTradeTime)) return false;
        final Object this$wxTransactionId = this.getWxTransactionId();
        final Object other$wxTransactionId = other.getWxTransactionId();
        if (this$wxTransactionId == null ? other$wxTransactionId != null : !this$wxTransactionId.equals(other$wxTransactionId)) return false;
        final Object this$wxOutTradeNo = this.getWxOutTradeNo();
        final Object other$wxOutTradeNo = other.getWxOutTradeNo();
        if (this$wxOutTradeNo == null ? other$wxOutTradeNo != null : !this$wxOutTradeNo.equals(other$wxOutTradeNo)) return false;
        final Object this$wxRefundNo = this.getWxRefundNo();
        final Object other$wxRefundNo = other.getWxRefundNo();
        if (this$wxRefundNo == null ? other$wxRefundNo != null : !this$wxRefundNo.equals(other$wxRefundNo)) return false;
        final Object this$wxOutRefundNo = this.getWxOutRefundNo();
        final Object other$wxOutRefundNo = other.getWxOutRefundNo();
        if (this$wxOutRefundNo == null ? other$wxOutRefundNo != null : !this$wxOutRefundNo.equals(other$wxOutRefundNo)) return false;
        final Object this$wxTradeState = this.getWxTradeState();
        final Object other$wxTradeState = other.getWxTradeState();
        if (this$wxTradeState == null ? other$wxTradeState != null : !this$wxTradeState.equals(other$wxTradeState)) return false;
        final Object this$wxRefundState = this.getWxRefundState();
        final Object other$wxRefundState = other.getWxRefundState();
        if (this$wxRefundState == null ? other$wxRefundState != null : !this$wxRefundState.equals(other$wxRefundState)) return false;
        final Object this$wxAmount = this.getWxAmount();
        final Object other$wxAmount = other.getWxAmount();
        if (this$wxAmount == null ? other$wxAmount != null : !this$wxAmount.equals(other$wxAmount)) return false;
        final Object this$wxFlowType = this.getWxFlowType();
        final Object other$wxFlowType = other.getWxFlowType();
        if (this$wxFlowType == null ? other$wxFlowType != null : !this$wxFlowType.equals(other$wxFlowType)) return false;
        final Object this$wxRawJson = this.getWxRawJson();
        final Object other$wxRawJson = other.getWxRawJson();
        if (this$wxRawJson == null ? other$wxRawJson != null : !this$wxRawJson.equals(other$wxRawJson)) return false;
        final Object this$platformOutTradeNo = this.getPlatformOutTradeNo();
        final Object other$platformOutTradeNo = other.getPlatformOutTradeNo();
        if (this$platformOutTradeNo == null ? other$platformOutTradeNo != null : !this$platformOutTradeNo.equals(other$platformOutTradeNo)) return false;
        final Object this$platformTransactionId = this.getPlatformTransactionId();
        final Object other$platformTransactionId = other.getPlatformTransactionId();
        if (this$platformTransactionId == null ? other$platformTransactionId != null : !this$platformTransactionId.equals(other$platformTransactionId)) return false;
        final Object this$platformAmount = this.getPlatformAmount();
        final Object other$platformAmount = other.getPlatformAmount();
        if (this$platformAmount == null ? other$platformAmount != null : !this$platformAmount.equals(other$platformAmount)) return false;
        final Object this$platformFlowType = this.getPlatformFlowType();
        final Object other$platformFlowType = other.getPlatformFlowType();
        if (this$platformFlowType == null ? other$platformFlowType != null : !this$platformFlowType.equals(other$platformFlowType)) return false;
        final Object this$platformTradeTime = this.getPlatformTradeTime();
        final Object other$platformTradeTime = other.getPlatformTradeTime();
        if (this$platformTradeTime == null ? other$platformTradeTime != null : !this$platformTradeTime.equals(other$platformTradeTime)) return false;
        final Object this$matchResult = this.getMatchResult();
        final Object other$matchResult = other.getMatchResult();
        if (this$matchResult == null ? other$matchResult != null : !this$matchResult.equals(other$matchResult)) return false;
        final Object this$diffReason = this.getDiffReason();
        final Object other$diffReason = other.getDiffReason();
        if (this$diffReason == null ? other$diffReason != null : !this$diffReason.equals(other$diffReason)) return false;
        final Object this$remark = this.getRemark();
        final Object other$remark = other.getRemark();
        if (this$remark == null ? other$remark != null : !this$remark.equals(other$remark)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyWxPayReconcileDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $reconcileId = this.getReconcileId();
        result = result * PRIME + ($reconcileId == null ? 43 : $reconcileId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $sourceType = this.getSourceType();
        result = result * PRIME + ($sourceType == null ? 43 : $sourceType.hashCode());
        final Object $platformPayLogId = this.getPlatformPayLogId();
        result = result * PRIME + ($platformPayLogId == null ? 43 : $platformPayLogId.hashCode());
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $orderType = this.getOrderType();
        result = result * PRIME + ($orderType == null ? 43 : $orderType.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $billDate = this.getBillDate();
        result = result * PRIME + ($billDate == null ? 43 : $billDate.hashCode());
        final Object $sourceKey = this.getSourceKey();
        result = result * PRIME + ($sourceKey == null ? 43 : $sourceKey.hashCode());
        final Object $wxTradeTime = this.getWxTradeTime();
        result = result * PRIME + ($wxTradeTime == null ? 43 : $wxTradeTime.hashCode());
        final Object $wxTransactionId = this.getWxTransactionId();
        result = result * PRIME + ($wxTransactionId == null ? 43 : $wxTransactionId.hashCode());
        final Object $wxOutTradeNo = this.getWxOutTradeNo();
        result = result * PRIME + ($wxOutTradeNo == null ? 43 : $wxOutTradeNo.hashCode());
        final Object $wxRefundNo = this.getWxRefundNo();
        result = result * PRIME + ($wxRefundNo == null ? 43 : $wxRefundNo.hashCode());
        final Object $wxOutRefundNo = this.getWxOutRefundNo();
        result = result * PRIME + ($wxOutRefundNo == null ? 43 : $wxOutRefundNo.hashCode());
        final Object $wxTradeState = this.getWxTradeState();
        result = result * PRIME + ($wxTradeState == null ? 43 : $wxTradeState.hashCode());
        final Object $wxRefundState = this.getWxRefundState();
        result = result * PRIME + ($wxRefundState == null ? 43 : $wxRefundState.hashCode());
        final Object $wxAmount = this.getWxAmount();
        result = result * PRIME + ($wxAmount == null ? 43 : $wxAmount.hashCode());
        final Object $wxFlowType = this.getWxFlowType();
        result = result * PRIME + ($wxFlowType == null ? 43 : $wxFlowType.hashCode());
        final Object $wxRawJson = this.getWxRawJson();
        result = result * PRIME + ($wxRawJson == null ? 43 : $wxRawJson.hashCode());
        final Object $platformOutTradeNo = this.getPlatformOutTradeNo();
        result = result * PRIME + ($platformOutTradeNo == null ? 43 : $platformOutTradeNo.hashCode());
        final Object $platformTransactionId = this.getPlatformTransactionId();
        result = result * PRIME + ($platformTransactionId == null ? 43 : $platformTransactionId.hashCode());
        final Object $platformAmount = this.getPlatformAmount();
        result = result * PRIME + ($platformAmount == null ? 43 : $platformAmount.hashCode());
        final Object $platformFlowType = this.getPlatformFlowType();
        result = result * PRIME + ($platformFlowType == null ? 43 : $platformFlowType.hashCode());
        final Object $platformTradeTime = this.getPlatformTradeTime();
        result = result * PRIME + ($platformTradeTime == null ? 43 : $platformTradeTime.hashCode());
        final Object $matchResult = this.getMatchResult();
        result = result * PRIME + ($matchResult == null ? 43 : $matchResult.hashCode());
        final Object $diffReason = this.getDiffReason();
        result = result * PRIME + ($diffReason == null ? 43 : $diffReason.hashCode());
        final Object $remark = this.getRemark();
        result = result * PRIME + ($remark == null ? 43 : $remark.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyWxPayReconcileDetail(id=" + this.getId() + ", reconcileId=" + this.getReconcileId() + ", shId=" + this.getShId() + ", billDate=" + this.getBillDate() + ", sourceType=" + this.getSourceType() + ", sourceKey=" + this.getSourceKey() + ", wxTradeTime=" + this.getWxTradeTime() + ", wxTransactionId=" + this.getWxTransactionId() + ", wxOutTradeNo=" + this.getWxOutTradeNo() + ", wxRefundNo=" + this.getWxRefundNo() + ", wxOutRefundNo=" + this.getWxOutRefundNo() + ", wxTradeState=" + this.getWxTradeState() + ", wxRefundState=" + this.getWxRefundState() + ", wxAmount=" + this.getWxAmount() + ", wxFlowType=" + this.getWxFlowType() + ", wxRawJson=" + this.getWxRawJson() + ", platformPayLogId=" + this.getPlatformPayLogId() + ", notifyId=" + this.getNotifyId() + ", platformOutTradeNo=" + this.getPlatformOutTradeNo() + ", platformTransactionId=" + this.getPlatformTransactionId() + ", platformAmount=" + this.getPlatformAmount() + ", platformFlowType=" + this.getPlatformFlowType() + ", platformTradeTime=" + this.getPlatformTradeTime() + ", orderType=" + this.getOrderType() + ", matchResult=" + this.getMatchResult() + ", diffReason=" + this.getDiffReason() + ", remark=" + this.getRemark() + ", deleted=" + this.getDeleted() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ")";
    }
}
