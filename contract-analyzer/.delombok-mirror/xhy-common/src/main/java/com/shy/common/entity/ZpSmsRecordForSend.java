package com.shy.common.entity;

import org.apache.commons.lang3.StringUtils;
import java.util.Map;

/**
 * @author PC
 */
public class ZpSmsRecordForSend {
    private Long id;
    private Integer shId;
    private Long userId;
    private Long memberId;
    /**
     * 任职记录 id
     */
    private Long offerId;
    private Integer resourceId;
    private String mobile;
    private String content;
    private Integer type;
    /**
     * 所属短信批次id（仅手动群发有值）：发送时由服务端预生成批次 id 写入，
     * 随 BeanUtils.copyProperties 落到 zp_sms_record.batch_id，与批次行在同一短事务落库。
     */
    private Long batchId;
    private String userName;
    private String jobName;
    private String companyName;
    private String reason;
    private String password;
    private String realPay;
    private String needPay;
    private String verifyCode;
    private String chamberName;
    private Integer result;
    private String smsSign;
    private String paymentItem;
    private Integer sendType;
    private Integer activityId;
    /**
     * 表格导入短信：Excel 行键值（表头 -&gt; 单元格），用于将 #{表头} 替换为文件中的内容。
     */
    private Map<String, String> excelFieldMap;

    public int getCostCount() {
        // 超过70个字，没67个算一条
        if (StringUtils.isEmpty(getContent()) || getContent().length() <= 70) {
            return 1;
        } else {
            return (int) Math.ceil(getContent().length() / (double) 67);
        }
    }


    public static class ZpSmsRecordForSendBuilder {
        private Long id;
        private Integer shId;
        private Long userId;
        private Long memberId;
        private Long offerId;
        private Integer resourceId;
        private String mobile;
        private String content;
        private Integer type;
        private Long batchId;
        private String userName;
        private String jobName;
        private String companyName;
        private String reason;
        private String password;
        private String realPay;
        private String needPay;
        private String verifyCode;
        private String chamberName;
        private Integer result;
        private String smsSign;
        private String paymentItem;
        private Integer sendType;
        private Integer activityId;
        private Map<String, String> excelFieldMap;

        ZpSmsRecordForSendBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder shId(final Integer shId) {
            this.shId = shId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder userId(final Long userId) {
            this.userId = userId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder memberId(final Long memberId) {
            this.memberId = memberId;
            return this;
        }

        /**
         * 任职记录 id
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder offerId(final Long offerId) {
            this.offerId = offerId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder resourceId(final Integer resourceId) {
            this.resourceId = resourceId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder mobile(final String mobile) {
            this.mobile = mobile;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder content(final String content) {
            this.content = content;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder type(final Integer type) {
            this.type = type;
            return this;
        }

        /**
         * 所属短信批次id（仅手动群发有值）：发送时由服务端预生成批次 id 写入，
         * 随 BeanUtils.copyProperties 落到 zp_sms_record.batch_id，与批次行在同一短事务落库。
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder batchId(final Long batchId) {
            this.batchId = batchId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder userName(final String userName) {
            this.userName = userName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder jobName(final String jobName) {
            this.jobName = jobName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder companyName(final String companyName) {
            this.companyName = companyName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder password(final String password) {
            this.password = password;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder realPay(final String realPay) {
            this.realPay = realPay;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder needPay(final String needPay) {
            this.needPay = needPay;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder verifyCode(final String verifyCode) {
            this.verifyCode = verifyCode;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder chamberName(final String chamberName) {
            this.chamberName = chamberName;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder result(final Integer result) {
            this.result = result;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder smsSign(final String smsSign) {
            this.smsSign = smsSign;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder paymentItem(final String paymentItem) {
            this.paymentItem = paymentItem;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder sendType(final Integer sendType) {
            this.sendType = sendType;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder activityId(final Integer activityId) {
            this.activityId = activityId;
            return this;
        }

        /**
         * 表格导入短信：Excel 行键值（表头 -&gt; 单元格），用于将 #{表头} 替换为文件中的内容。
         * @return {@code this}.
         */
        public ZpSmsRecordForSend.ZpSmsRecordForSendBuilder excelFieldMap(final Map<String, String> excelFieldMap) {
            this.excelFieldMap = excelFieldMap;
            return this;
        }

        public ZpSmsRecordForSend build() {
            return new ZpSmsRecordForSend(this.id, this.shId, this.userId, this.memberId, this.offerId, this.resourceId, this.mobile, this.content, this.type, this.batchId, this.userName, this.jobName, this.companyName, this.reason, this.password, this.realPay, this.needPay, this.verifyCode, this.chamberName, this.result, this.smsSign, this.paymentItem, this.sendType, this.activityId, this.excelFieldMap);
        }

        @Override
        public String toString() {
            return "ZpSmsRecordForSend.ZpSmsRecordForSendBuilder(id=" + this.id + ", shId=" + this.shId + ", userId=" + this.userId + ", memberId=" + this.memberId + ", offerId=" + this.offerId + ", resourceId=" + this.resourceId + ", mobile=" + this.mobile + ", content=" + this.content + ", type=" + this.type + ", batchId=" + this.batchId + ", userName=" + this.userName + ", jobName=" + this.jobName + ", companyName=" + this.companyName + ", reason=" + this.reason + ", password=" + this.password + ", realPay=" + this.realPay + ", needPay=" + this.needPay + ", verifyCode=" + this.verifyCode + ", chamberName=" + this.chamberName + ", result=" + this.result + ", smsSign=" + this.smsSign + ", paymentItem=" + this.paymentItem + ", sendType=" + this.sendType + ", activityId=" + this.activityId + ", excelFieldMap=" + this.excelFieldMap + ")";
        }
    }

    public static ZpSmsRecordForSend.ZpSmsRecordForSendBuilder builder() {
        return new ZpSmsRecordForSend.ZpSmsRecordForSendBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 任职记录 id
     */
    public Long getOfferId() {
        return this.offerId;
    }

    public Integer getResourceId() {
        return this.resourceId;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getContent() {
        return this.content;
    }

    public Integer getType() {
        return this.type;
    }

    /**
     * 所属短信批次id（仅手动群发有值）：发送时由服务端预生成批次 id 写入，
     * 随 BeanUtils.copyProperties 落到 zp_sms_record.batch_id，与批次行在同一短事务落库。
     */
    public Long getBatchId() {
        return this.batchId;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getReason() {
        return this.reason;
    }

    public String getPassword() {
        return this.password;
    }

    public String getRealPay() {
        return this.realPay;
    }

    public String getNeedPay() {
        return this.needPay;
    }

    public String getVerifyCode() {
        return this.verifyCode;
    }

    public String getChamberName() {
        return this.chamberName;
    }

    public Integer getResult() {
        return this.result;
    }

    public String getSmsSign() {
        return this.smsSign;
    }

    public String getPaymentItem() {
        return this.paymentItem;
    }

    public Integer getSendType() {
        return this.sendType;
    }

    public Integer getActivityId() {
        return this.activityId;
    }

    /**
     * 表格导入短信：Excel 行键值（表头 -&gt; 单元格），用于将 #{表头} 替换为文件中的内容。
     */
    public Map<String, String> getExcelFieldMap() {
        return this.excelFieldMap;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 任职记录 id
     */
    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setResourceId(final Integer resourceId) {
        this.resourceId = resourceId;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    /**
     * 所属短信批次id（仅手动群发有值）：发送时由服务端预生成批次 id 写入，
     * 随 BeanUtils.copyProperties 落到 zp_sms_record.batch_id，与批次行在同一短事务落库。
     */
    public void setBatchId(final Long batchId) {
        this.batchId = batchId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    public void setRealPay(final String realPay) {
        this.realPay = realPay;
    }

    public void setNeedPay(final String needPay) {
        this.needPay = needPay;
    }

    public void setVerifyCode(final String verifyCode) {
        this.verifyCode = verifyCode;
    }

    public void setChamberName(final String chamberName) {
        this.chamberName = chamberName;
    }

    public void setResult(final Integer result) {
        this.result = result;
    }

    public void setSmsSign(final String smsSign) {
        this.smsSign = smsSign;
    }

    public void setPaymentItem(final String paymentItem) {
        this.paymentItem = paymentItem;
    }

    public void setSendType(final Integer sendType) {
        this.sendType = sendType;
    }

    public void setActivityId(final Integer activityId) {
        this.activityId = activityId;
    }

    /**
     * 表格导入短信：Excel 行键值（表头 -&gt; 单元格），用于将 #{表头} 替换为文件中的内容。
     */
    public void setExcelFieldMap(final Map<String, String> excelFieldMap) {
        this.excelFieldMap = excelFieldMap;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ZpSmsRecordForSend)) return false;
        final ZpSmsRecordForSend other = (ZpSmsRecordForSend) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$resourceId = this.getResourceId();
        final Object other$resourceId = other.getResourceId();
        if (this$resourceId == null ? other$resourceId != null : !this$resourceId.equals(other$resourceId)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$batchId = this.getBatchId();
        final Object other$batchId = other.getBatchId();
        if (this$batchId == null ? other$batchId != null : !this$batchId.equals(other$batchId)) return false;
        final Object this$result = this.getResult();
        final Object other$result = other.getResult();
        if (this$result == null ? other$result != null : !this$result.equals(other$result)) return false;
        final Object this$sendType = this.getSendType();
        final Object other$sendType = other.getSendType();
        if (this$sendType == null ? other$sendType != null : !this$sendType.equals(other$sendType)) return false;
        final Object this$activityId = this.getActivityId();
        final Object other$activityId = other.getActivityId();
        if (this$activityId == null ? other$activityId != null : !this$activityId.equals(other$activityId)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        final Object this$realPay = this.getRealPay();
        final Object other$realPay = other.getRealPay();
        if (this$realPay == null ? other$realPay != null : !this$realPay.equals(other$realPay)) return false;
        final Object this$needPay = this.getNeedPay();
        final Object other$needPay = other.getNeedPay();
        if (this$needPay == null ? other$needPay != null : !this$needPay.equals(other$needPay)) return false;
        final Object this$verifyCode = this.getVerifyCode();
        final Object other$verifyCode = other.getVerifyCode();
        if (this$verifyCode == null ? other$verifyCode != null : !this$verifyCode.equals(other$verifyCode)) return false;
        final Object this$chamberName = this.getChamberName();
        final Object other$chamberName = other.getChamberName();
        if (this$chamberName == null ? other$chamberName != null : !this$chamberName.equals(other$chamberName)) return false;
        final Object this$smsSign = this.getSmsSign();
        final Object other$smsSign = other.getSmsSign();
        if (this$smsSign == null ? other$smsSign != null : !this$smsSign.equals(other$smsSign)) return false;
        final Object this$paymentItem = this.getPaymentItem();
        final Object other$paymentItem = other.getPaymentItem();
        if (this$paymentItem == null ? other$paymentItem != null : !this$paymentItem.equals(other$paymentItem)) return false;
        final Object this$excelFieldMap = this.getExcelFieldMap();
        final Object other$excelFieldMap = other.getExcelFieldMap();
        if (this$excelFieldMap == null ? other$excelFieldMap != null : !this$excelFieldMap.equals(other$excelFieldMap)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ZpSmsRecordForSend;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $resourceId = this.getResourceId();
        result = result * PRIME + ($resourceId == null ? 43 : $resourceId.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $batchId = this.getBatchId();
        result = result * PRIME + ($batchId == null ? 43 : $batchId.hashCode());
        final Object $result = this.getResult();
        result = result * PRIME + ($result == null ? 43 : $result.hashCode());
        final Object $sendType = this.getSendType();
        result = result * PRIME + ($sendType == null ? 43 : $sendType.hashCode());
        final Object $activityId = this.getActivityId();
        result = result * PRIME + ($activityId == null ? 43 : $activityId.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        final Object $realPay = this.getRealPay();
        result = result * PRIME + ($realPay == null ? 43 : $realPay.hashCode());
        final Object $needPay = this.getNeedPay();
        result = result * PRIME + ($needPay == null ? 43 : $needPay.hashCode());
        final Object $verifyCode = this.getVerifyCode();
        result = result * PRIME + ($verifyCode == null ? 43 : $verifyCode.hashCode());
        final Object $chamberName = this.getChamberName();
        result = result * PRIME + ($chamberName == null ? 43 : $chamberName.hashCode());
        final Object $smsSign = this.getSmsSign();
        result = result * PRIME + ($smsSign == null ? 43 : $smsSign.hashCode());
        final Object $paymentItem = this.getPaymentItem();
        result = result * PRIME + ($paymentItem == null ? 43 : $paymentItem.hashCode());
        final Object $excelFieldMap = this.getExcelFieldMap();
        result = result * PRIME + ($excelFieldMap == null ? 43 : $excelFieldMap.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ZpSmsRecordForSend(id=" + this.getId() + ", shId=" + this.getShId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", resourceId=" + this.getResourceId() + ", mobile=" + this.getMobile() + ", content=" + this.getContent() + ", type=" + this.getType() + ", batchId=" + this.getBatchId() + ", userName=" + this.getUserName() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", reason=" + this.getReason() + ", password=" + this.getPassword() + ", realPay=" + this.getRealPay() + ", needPay=" + this.getNeedPay() + ", verifyCode=" + this.getVerifyCode() + ", chamberName=" + this.getChamberName() + ", result=" + this.getResult() + ", smsSign=" + this.getSmsSign() + ", paymentItem=" + this.getPaymentItem() + ", sendType=" + this.getSendType() + ", activityId=" + this.getActivityId() + ", excelFieldMap=" + this.getExcelFieldMap() + ")";
    }

    public ZpSmsRecordForSend() {
    }

    public ZpSmsRecordForSend(final Long id, final Integer shId, final Long userId, final Long memberId, final Long offerId, final Integer resourceId, final String mobile, final String content, final Integer type, final Long batchId, final String userName, final String jobName, final String companyName, final String reason, final String password, final String realPay, final String needPay, final String verifyCode, final String chamberName, final Integer result, final String smsSign, final String paymentItem, final Integer sendType, final Integer activityId, final Map<String, String> excelFieldMap) {
        this.id = id;
        this.shId = shId;
        this.userId = userId;
        this.memberId = memberId;
        this.offerId = offerId;
        this.resourceId = resourceId;
        this.mobile = mobile;
        this.content = content;
        this.type = type;
        this.batchId = batchId;
        this.userName = userName;
        this.jobName = jobName;
        this.companyName = companyName;
        this.reason = reason;
        this.password = password;
        this.realPay = realPay;
        this.needPay = needPay;
        this.verifyCode = verifyCode;
        this.chamberName = chamberName;
        this.result = result;
        this.smsSign = smsSign;
        this.paymentItem = paymentItem;
        this.sendType = sendType;
        this.activityId = activityId;
        this.excelFieldMap = excelFieldMap;
    }
}
