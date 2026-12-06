package com.shy.db.pay.bo;

import com.github.binarywang.wxpay.bean.notify.WxPayNotifyResponse;
import com.shy.db.pay.util.HuaXiaPayUtil;
import java.math.BigDecimal;

/**
 * @author lxl
 * @Description 支付回调请求解析业务类
 * @createTime 2023年12月06日 10:26:00
 */
public class PayNotifyRequestBo {
    private String outTradeNo;
    private String outRefundNo;
    private String transactionId;
    private Integer notifyId;
    private BigDecimal trueTotalFee;
    private String resultCode;
    private String subOpenId;
    private Integer type;

    public String getFailMsg() {
        switch (this.type) {
        case 1: 
            return WxPayNotifyResponse.fail("fail");
        case 2: 
            return "fail";
        default: 
            return HuaXiaPayUtil.fail().toJson();
        }
    }

    public Object getSuccessMsg() {
        switch (this.type) {
        case 1: 
            return WxPayNotifyResponse.success("success");
        case 2: 
            return "success";
        default: 
            return HuaXiaPayUtil.success();
        }
    }

    public Boolean getPaySuccess() {
        switch (this.type) {
        case 1: 
        case 2: 
            return "SUCCESS".equals(resultCode);
        case 3: 
            return "100".equals(resultCode);
        default: 
            return false;
        }
    }

    public Boolean getRefundSuccess() {
        switch (this.type) {
        case 1: 
        case 2: 
            return "SUCCESS".equals(resultCode);
        default: 
            return false;
        }
    }

    PayNotifyRequestBo(final String outTradeNo, final String outRefundNo, final String transactionId, final Integer notifyId, final BigDecimal trueTotalFee, final String resultCode, final String subOpenId, final Integer type) {
        this.outTradeNo = outTradeNo;
        this.outRefundNo = outRefundNo;
        this.transactionId = transactionId;
        this.notifyId = notifyId;
        this.trueTotalFee = trueTotalFee;
        this.resultCode = resultCode;
        this.subOpenId = subOpenId;
        this.type = type;
    }


    public static class PayNotifyRequestBoBuilder {
        private String outTradeNo;
        private String outRefundNo;
        private String transactionId;
        private Integer notifyId;
        private BigDecimal trueTotalFee;
        private String resultCode;
        private String subOpenId;
        private Integer type;

        PayNotifyRequestBoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder outTradeNo(final String outTradeNo) {
            this.outTradeNo = outTradeNo;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder outRefundNo(final String outRefundNo) {
            this.outRefundNo = outRefundNo;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder transactionId(final String transactionId) {
            this.transactionId = transactionId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder notifyId(final Integer notifyId) {
            this.notifyId = notifyId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder trueTotalFee(final BigDecimal trueTotalFee) {
            this.trueTotalFee = trueTotalFee;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder resultCode(final String resultCode) {
            this.resultCode = resultCode;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder subOpenId(final String subOpenId) {
            this.subOpenId = subOpenId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PayNotifyRequestBo.PayNotifyRequestBoBuilder type(final Integer type) {
            this.type = type;
            return this;
        }

        public PayNotifyRequestBo build() {
            return new PayNotifyRequestBo(this.outTradeNo, this.outRefundNo, this.transactionId, this.notifyId, this.trueTotalFee, this.resultCode, this.subOpenId, this.type);
        }

        @Override
        public String toString() {
            return "PayNotifyRequestBo.PayNotifyRequestBoBuilder(outTradeNo=" + this.outTradeNo + ", outRefundNo=" + this.outRefundNo + ", transactionId=" + this.transactionId + ", notifyId=" + this.notifyId + ", trueTotalFee=" + this.trueTotalFee + ", resultCode=" + this.resultCode + ", subOpenId=" + this.subOpenId + ", type=" + this.type + ")";
        }
    }

    public static PayNotifyRequestBo.PayNotifyRequestBoBuilder builder() {
        return new PayNotifyRequestBo.PayNotifyRequestBoBuilder();
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public String getOutRefundNo() {
        return this.outRefundNo;
    }

    public String getTransactionId() {
        return this.transactionId;
    }

    public Integer getNotifyId() {
        return this.notifyId;
    }

    public BigDecimal getTrueTotalFee() {
        return this.trueTotalFee;
    }

    public String getResultCode() {
        return this.resultCode;
    }

    public String getSubOpenId() {
        return this.subOpenId;
    }

    public Integer getType() {
        return this.type;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setOutRefundNo(final String outRefundNo) {
        this.outRefundNo = outRefundNo;
    }

    public void setTransactionId(final String transactionId) {
        this.transactionId = transactionId;
    }

    public void setNotifyId(final Integer notifyId) {
        this.notifyId = notifyId;
    }

    public void setTrueTotalFee(final BigDecimal trueTotalFee) {
        this.trueTotalFee = trueTotalFee;
    }

    public void setResultCode(final String resultCode) {
        this.resultCode = resultCode;
    }

    public void setSubOpenId(final String subOpenId) {
        this.subOpenId = subOpenId;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PayNotifyRequestBo)) return false;
        final PayNotifyRequestBo other = (PayNotifyRequestBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$notifyId = this.getNotifyId();
        final Object other$notifyId = other.getNotifyId();
        if (this$notifyId == null ? other$notifyId != null : !this$notifyId.equals(other$notifyId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$outRefundNo = this.getOutRefundNo();
        final Object other$outRefundNo = other.getOutRefundNo();
        if (this$outRefundNo == null ? other$outRefundNo != null : !this$outRefundNo.equals(other$outRefundNo)) return false;
        final Object this$transactionId = this.getTransactionId();
        final Object other$transactionId = other.getTransactionId();
        if (this$transactionId == null ? other$transactionId != null : !this$transactionId.equals(other$transactionId)) return false;
        final Object this$trueTotalFee = this.getTrueTotalFee();
        final Object other$trueTotalFee = other.getTrueTotalFee();
        if (this$trueTotalFee == null ? other$trueTotalFee != null : !this$trueTotalFee.equals(other$trueTotalFee)) return false;
        final Object this$resultCode = this.getResultCode();
        final Object other$resultCode = other.getResultCode();
        if (this$resultCode == null ? other$resultCode != null : !this$resultCode.equals(other$resultCode)) return false;
        final Object this$subOpenId = this.getSubOpenId();
        final Object other$subOpenId = other.getSubOpenId();
        if (this$subOpenId == null ? other$subOpenId != null : !this$subOpenId.equals(other$subOpenId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PayNotifyRequestBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $notifyId = this.getNotifyId();
        result = result * PRIME + ($notifyId == null ? 43 : $notifyId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $outRefundNo = this.getOutRefundNo();
        result = result * PRIME + ($outRefundNo == null ? 43 : $outRefundNo.hashCode());
        final Object $transactionId = this.getTransactionId();
        result = result * PRIME + ($transactionId == null ? 43 : $transactionId.hashCode());
        final Object $trueTotalFee = this.getTrueTotalFee();
        result = result * PRIME + ($trueTotalFee == null ? 43 : $trueTotalFee.hashCode());
        final Object $resultCode = this.getResultCode();
        result = result * PRIME + ($resultCode == null ? 43 : $resultCode.hashCode());
        final Object $subOpenId = this.getSubOpenId();
        result = result * PRIME + ($subOpenId == null ? 43 : $subOpenId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PayNotifyRequestBo(outTradeNo=" + this.getOutTradeNo() + ", outRefundNo=" + this.getOutRefundNo() + ", transactionId=" + this.getTransactionId() + ", notifyId=" + this.getNotifyId() + ", trueTotalFee=" + this.getTrueTotalFee() + ", resultCode=" + this.getResultCode() + ", subOpenId=" + this.getSubOpenId() + ", type=" + this.getType() + ")";
    }
}
