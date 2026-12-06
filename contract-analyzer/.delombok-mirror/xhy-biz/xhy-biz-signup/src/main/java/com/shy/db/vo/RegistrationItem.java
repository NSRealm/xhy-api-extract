package com.shy.db.vo;

import com.shy.common.annotation.Desensitization;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.db.dto.MultiFeeDto;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.enums.RefundStatusEnum;
import com.shy.db.enums.PayTypeEnum;
import org.apache.commons.lang3.StringUtils;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @date 2022/7/20
 * @desc
 */
public class RegistrationItem {
    public static final String RECORD_TYPE_FORMAL = "formal";
    public static final String RECORD_TYPE_COMPANY_PRE = "companyPre";
    /**
     * 单位报名列表状态前缀
     */
    public static final String COMPANY_PRE_STATUS_PREFIX = "单位报名-";
    /**
     * formal / companyPre
     */
    private String recordType;
    /**
     * 单位预报名 request_pre.id
     */
    private Long preId;
    /**
     * 单位预报名状态 0待审 1拒绝
     */
    private Integer companyPreStatus;
    /**
     * 单位拒绝原因
     */
    private String rejectReason;
    /**
     * 单位预报名展示文案（覆盖 statusShow）
     */
    private String companyPreStatusShow;
    /**
     * sign_up_code表的id
     */
    private Long codeId;
    private Long formId;
    private Long requestId;
    private Long suId;
    private String title;
    private Long userId;
    private String feeName;
    private String feeDesc;
    private BigDecimal totalFee;
    private String payType;
    private Integer buyNum;
    private Integer pyId;
    /**
     * 订单待支付倒计时
     */
    private Integer timer;
    private Integer auditStatus;
    private Integer cancelStatus;
    private Integer refundStatus;
    private String qrCode;
    private String outTradeNo;
    private String attachment;
    private String note;
    private Integer registerCount;
    private Integer availableNum;
    private Date createTime;
    private List<XhySignUpUser> activityUsers;
    private Date registrationBeginsTime;
    private Date registrationEndTime;
    private Date activityStartTime;
    private Date activityEndTime;
    private String jobName;
    private String companyName;
    private String username;
    /**
     * 提交人姓名：代报名场景（报名人记录 registrationId != userId）时=提交人，本人报名为空。
     * 供开放接口/智能体卡片区分"本人报名/他人代报"并展示提交人。
     */
    private String committer;
    @Desensitization(DesensitizationTypeEnum.MOBILE_PHONE)
    private String mobile;
    private Boolean canCancel;
    private Boolean canPay;
    private Boolean canMultiRegister;
    private Boolean signWithCode;
    private Boolean canSelfRegister;
    private String ticketsRemark;
    private Long subjectId;
    private Integer subjectType;
    // 分销单位
    private String disCompanyName;
    // 用户数量 用于分页
    private Integer total;
    /**
     * 报名购买的费用列表
     */
    private List<MultiFeeDto> feeDtoList;
    private Integer invoice;
    private Integer payStatus;
    private String payTicket;
    /**
     * 对公转账驳回原因（来自 zp_pay_notify.tips）
     */
    private String tips;

    public String getStatusShow() {
        if (RECORD_TYPE_COMPANY_PRE.equals(recordType) && StringUtils.isNotBlank(companyPreStatusShow)) {
            return formatCompanyPreStatusShow(companyPreStatusShow);
        }
        String result = "";
        if (refundStatus == null) {
            return result;
        }
        if (payStatus != null && payStatus != 1 && !payType.equals(PayTypeEnum.LIVE_PAY.getDesc())) {
            switch (payStatus) {
            case 0: 
                result = StringUtils.isNotBlank(payTicket) ? "对公待审核" : "待支付";
                break;
            case -1: 
                result = "已退款";
                break;
            case -2: 
                result = "待支付";
                break;
            case -3: 
                result = "对公审核未到账";
                break;
            case -4: 
                result = "对公转账驳回";
                break;
            default: 
                break;
            }
        } else if (refundStatus == 0 || refundStatus == RefundStatusEnum.REFUND_REJECT.getStatus()) {
            if (cancelStatus == null || cancelStatus == -2) {
                switch (getAuditStatus()) {
                case 0: 
                    result = "待审核";
                    break;
                case 1: 
                    result = "已通过";
                    break;
                case -1: 
                    result = "已拒绝";
                    break;
                case -2: 
                    result = "已取消";
                    break;
                default: 
                    break;
                }
            } else {
                switch (cancelStatus) {
                case 0: 
                    result = "取消待审核";
                    break;
                case 1: 
                    result = "已取消";
                    break;
                case -1: 
                    result = "拒绝取消";
                    break;
                default: 
                    break;
                }
            }
            return result;
        } else if (refundStatus == RefundStatusEnum.WAIT_CHECK.getStatus()) {
            return "取消中";
        } else if (refundStatus == RefundStatusEnum.WAIT_REFUND.getStatus()) {
            return "等待退款";
        } else if (refundStatus == RefundStatusEnum.REFUND_SUCCESS.getStatus()) {
            return "已退款";
        }
        return result;
    }

    /**
     * 单位报名状态展示：统一加「单位报名-」前缀。
     */
    public static String formatCompanyPreStatusShow(String status) {
        if (StringUtils.isBlank(status)) {
            return status;
        }
        if (status.startsWith(COMPANY_PRE_STATUS_PREFIX)) {
            return status;
        }
        return COMPANY_PRE_STATUS_PREFIX + status;
    }

    /**
     * @return 用于判断小程序我的报名页面是否显示取消报名按钮
     */
    public Boolean getShowCancelBtn() {
        if (RECORD_TYPE_COMPANY_PRE.equals(recordType)) {
            return Objects.equals(companyPreStatus, 0);
        }
        //待支付、对公驳回允许取消，便于用户重新选择支付方式或放弃报名
        if (payStatus != null && (payStatus == -2 || payStatus == -4)) {
            return true;
        }
        if (canCancel == null || canCancel) {
            //只有报名期间能退款
            if (refundStatus != null && auditStatus != null && cancelStatus != null) {
                if (registrationBeginsTime != null && registrationEndTime != null) {
                    if (new Date().after(registrationBeginsTime) && new Date().before(registrationEndTime)) {
                        return refundStatus == 0 && (auditStatus == 1 || auditStatus == 0) && cancelStatus == -2 && getCheckedUser() == null;
                    }
                } else {
                    return refundStatus == 0 && (auditStatus == 1 || auditStatus == 0) && cancelStatus == -2 && getCheckedUser() == null;
                }
            }
        }
        return false;
    }

    /**
     * @return 报名人员中是否有已签到/已考级人员
     */
    public XhySignUpUser getCheckedUser() {
        return this.activityUsers == null ? null : this.activityUsers.stream().filter(e -> e.getCheckStatus() != null && e.getCheckStatus() == 1).findAny().orElse(null);
    }

    public Integer getAuditStatus() {
        return cancelStatus != null && cancelStatus == 1 ? -2 : auditStatus == null ? 99 : auditStatus;
    }

    /**
     * 实际为报名requestId；单位预报名无 request 时返回 preId
     */
    public Long getNotifyId() {
        if (RECORD_TYPE_COMPANY_PRE.equals(recordType)) {
            return preId;
        }
        return requestId;
    }

    public RegistrationItem() {
    }

    /**
     * formal / companyPre
     */
    public String getRecordType() {
        return this.recordType;
    }

    /**
     * 单位预报名 request_pre.id
     */
    public Long getPreId() {
        return this.preId;
    }

    /**
     * 单位预报名状态 0待审 1拒绝
     */
    public Integer getCompanyPreStatus() {
        return this.companyPreStatus;
    }

    /**
     * 单位拒绝原因
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    /**
     * 单位预报名展示文案（覆盖 statusShow）
     */
    public String getCompanyPreStatusShow() {
        return this.companyPreStatusShow;
    }

    /**
     * sign_up_code表的id
     */
    public Long getCodeId() {
        return this.codeId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public String getTitle() {
        return this.title;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public String getFeeDesc() {
        return this.feeDesc;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public String getPayType() {
        return this.payType;
    }

    public Integer getBuyNum() {
        return this.buyNum;
    }

    public Integer getPyId() {
        return this.pyId;
    }

    /**
     * 订单待支付倒计时
     */
    public Integer getTimer() {
        return this.timer;
    }

    public Integer getCancelStatus() {
        return this.cancelStatus;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public String getQrCode() {
        return this.qrCode;
    }

    public String getOutTradeNo() {
        return this.outTradeNo;
    }

    public String getAttachment() {
        return this.attachment;
    }

    public String getNote() {
        return this.note;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public Integer getAvailableNum() {
        return this.availableNum;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public List<XhySignUpUser> getActivityUsers() {
        return this.activityUsers;
    }

    public Date getRegistrationBeginsTime() {
        return this.registrationBeginsTime;
    }

    public Date getRegistrationEndTime() {
        return this.registrationEndTime;
    }

    public Date getActivityStartTime() {
        return this.activityStartTime;
    }

    public Date getActivityEndTime() {
        return this.activityEndTime;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getUsername() {
        return this.username;
    }

    /**
     * 提交人姓名：代报名场景（报名人记录 registrationId != userId）时=提交人，本人报名为空。
     * 供开放接口/智能体卡片区分"本人报名/他人代报"并展示提交人。
     */
    public String getCommitter() {
        return this.committer;
    }

    public String getMobile() {
        return this.mobile;
    }

    public Boolean getCanCancel() {
        return this.canCancel;
    }

    public Boolean getCanPay() {
        return this.canPay;
    }

    public Boolean getCanMultiRegister() {
        return this.canMultiRegister;
    }

    public Boolean getSignWithCode() {
        return this.signWithCode;
    }

    public Boolean getCanSelfRegister() {
        return this.canSelfRegister;
    }

    public String getTicketsRemark() {
        return this.ticketsRemark;
    }

    public Long getSubjectId() {
        return this.subjectId;
    }

    public Integer getSubjectType() {
        return this.subjectType;
    }

    public String getDisCompanyName() {
        return this.disCompanyName;
    }

    public Integer getTotal() {
        return this.total;
    }

    /**
     * 报名购买的费用列表
     */
    public List<MultiFeeDto> getFeeDtoList() {
        return this.feeDtoList;
    }

    public Integer getInvoice() {
        return this.invoice;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public String getPayTicket() {
        return this.payTicket;
    }

    /**
     * 对公转账驳回原因（来自 zp_pay_notify.tips）
     */
    public String getTips() {
        return this.tips;
    }

    /**
     * formal / companyPre
     */
    public void setRecordType(final String recordType) {
        this.recordType = recordType;
    }

    /**
     * 单位预报名 request_pre.id
     */
    public void setPreId(final Long preId) {
        this.preId = preId;
    }

    /**
     * 单位预报名状态 0待审 1拒绝
     */
    public void setCompanyPreStatus(final Integer companyPreStatus) {
        this.companyPreStatus = companyPreStatus;
    }

    /**
     * 单位拒绝原因
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    /**
     * 单位预报名展示文案（覆盖 statusShow）
     */
    public void setCompanyPreStatusShow(final String companyPreStatusShow) {
        this.companyPreStatusShow = companyPreStatusShow;
    }

    /**
     * sign_up_code表的id
     */
    public void setCodeId(final Long codeId) {
        this.codeId = codeId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setFeeDesc(final String feeDesc) {
        this.feeDesc = feeDesc;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setPayType(final String payType) {
        this.payType = payType;
    }

    public void setBuyNum(final Integer buyNum) {
        this.buyNum = buyNum;
    }

    public void setPyId(final Integer pyId) {
        this.pyId = pyId;
    }

    /**
     * 订单待支付倒计时
     */
    public void setTimer(final Integer timer) {
        this.timer = timer;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setCancelStatus(final Integer cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setQrCode(final String qrCode) {
        this.qrCode = qrCode;
    }

    public void setOutTradeNo(final String outTradeNo) {
        this.outTradeNo = outTradeNo;
    }

    public void setAttachment(final String attachment) {
        this.attachment = attachment;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setAvailableNum(final Integer availableNum) {
        this.availableNum = availableNum;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setActivityUsers(final List<XhySignUpUser> activityUsers) {
        this.activityUsers = activityUsers;
    }

    public void setRegistrationBeginsTime(final Date registrationBeginsTime) {
        this.registrationBeginsTime = registrationBeginsTime;
    }

    public void setRegistrationEndTime(final Date registrationEndTime) {
        this.registrationEndTime = registrationEndTime;
    }

    public void setActivityStartTime(final Date activityStartTime) {
        this.activityStartTime = activityStartTime;
    }

    public void setActivityEndTime(final Date activityEndTime) {
        this.activityEndTime = activityEndTime;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    /**
     * 提交人姓名：代报名场景（报名人记录 registrationId != userId）时=提交人，本人报名为空。
     * 供开放接口/智能体卡片区分"本人报名/他人代报"并展示提交人。
     */
    public void setCommitter(final String committer) {
        this.committer = committer;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setCanCancel(final Boolean canCancel) {
        this.canCancel = canCancel;
    }

    public void setCanPay(final Boolean canPay) {
        this.canPay = canPay;
    }

    public void setCanMultiRegister(final Boolean canMultiRegister) {
        this.canMultiRegister = canMultiRegister;
    }

    public void setSignWithCode(final Boolean signWithCode) {
        this.signWithCode = signWithCode;
    }

    public void setCanSelfRegister(final Boolean canSelfRegister) {
        this.canSelfRegister = canSelfRegister;
    }

    public void setTicketsRemark(final String ticketsRemark) {
        this.ticketsRemark = ticketsRemark;
    }

    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    public void setSubjectType(final Integer subjectType) {
        this.subjectType = subjectType;
    }

    public void setDisCompanyName(final String disCompanyName) {
        this.disCompanyName = disCompanyName;
    }

    public void setTotal(final Integer total) {
        this.total = total;
    }

    /**
     * 报名购买的费用列表
     */
    public void setFeeDtoList(final List<MultiFeeDto> feeDtoList) {
        this.feeDtoList = feeDtoList;
    }

    public void setInvoice(final Integer invoice) {
        this.invoice = invoice;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setPayTicket(final String payTicket) {
        this.payTicket = payTicket;
    }

    /**
     * 对公转账驳回原因（来自 zp_pay_notify.tips）
     */
    public void setTips(final String tips) {
        this.tips = tips;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof RegistrationItem)) return false;
        final RegistrationItem other = (RegistrationItem) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$preId = this.getPreId();
        final Object other$preId = other.getPreId();
        if (this$preId == null ? other$preId != null : !this$preId.equals(other$preId)) return false;
        final Object this$companyPreStatus = this.getCompanyPreStatus();
        final Object other$companyPreStatus = other.getCompanyPreStatus();
        if (this$companyPreStatus == null ? other$companyPreStatus != null : !this$companyPreStatus.equals(other$companyPreStatus)) return false;
        final Object this$codeId = this.getCodeId();
        final Object other$codeId = other.getCodeId();
        if (this$codeId == null ? other$codeId != null : !this$codeId.equals(other$codeId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$buyNum = this.getBuyNum();
        final Object other$buyNum = other.getBuyNum();
        if (this$buyNum == null ? other$buyNum != null : !this$buyNum.equals(other$buyNum)) return false;
        final Object this$pyId = this.getPyId();
        final Object other$pyId = other.getPyId();
        if (this$pyId == null ? other$pyId != null : !this$pyId.equals(other$pyId)) return false;
        final Object this$timer = this.getTimer();
        final Object other$timer = other.getTimer();
        if (this$timer == null ? other$timer != null : !this$timer.equals(other$timer)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$cancelStatus = this.getCancelStatus();
        final Object other$cancelStatus = other.getCancelStatus();
        if (this$cancelStatus == null ? other$cancelStatus != null : !this$cancelStatus.equals(other$cancelStatus)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$availableNum = this.getAvailableNum();
        final Object other$availableNum = other.getAvailableNum();
        if (this$availableNum == null ? other$availableNum != null : !this$availableNum.equals(other$availableNum)) return false;
        final Object this$canCancel = this.getCanCancel();
        final Object other$canCancel = other.getCanCancel();
        if (this$canCancel == null ? other$canCancel != null : !this$canCancel.equals(other$canCancel)) return false;
        final Object this$canPay = this.getCanPay();
        final Object other$canPay = other.getCanPay();
        if (this$canPay == null ? other$canPay != null : !this$canPay.equals(other$canPay)) return false;
        final Object this$canMultiRegister = this.getCanMultiRegister();
        final Object other$canMultiRegister = other.getCanMultiRegister();
        if (this$canMultiRegister == null ? other$canMultiRegister != null : !this$canMultiRegister.equals(other$canMultiRegister)) return false;
        final Object this$signWithCode = this.getSignWithCode();
        final Object other$signWithCode = other.getSignWithCode();
        if (this$signWithCode == null ? other$signWithCode != null : !this$signWithCode.equals(other$signWithCode)) return false;
        final Object this$canSelfRegister = this.getCanSelfRegister();
        final Object other$canSelfRegister = other.getCanSelfRegister();
        if (this$canSelfRegister == null ? other$canSelfRegister != null : !this$canSelfRegister.equals(other$canSelfRegister)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$subjectType = this.getSubjectType();
        final Object other$subjectType = other.getSubjectType();
        if (this$subjectType == null ? other$subjectType != null : !this$subjectType.equals(other$subjectType)) return false;
        final Object this$total = this.getTotal();
        final Object other$total = other.getTotal();
        if (this$total == null ? other$total != null : !this$total.equals(other$total)) return false;
        final Object this$invoice = this.getInvoice();
        final Object other$invoice = other.getInvoice();
        if (this$invoice == null ? other$invoice != null : !this$invoice.equals(other$invoice)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$recordType = this.getRecordType();
        final Object other$recordType = other.getRecordType();
        if (this$recordType == null ? other$recordType != null : !this$recordType.equals(other$recordType)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$companyPreStatusShow = this.getCompanyPreStatusShow();
        final Object other$companyPreStatusShow = other.getCompanyPreStatusShow();
        if (this$companyPreStatusShow == null ? other$companyPreStatusShow != null : !this$companyPreStatusShow.equals(other$companyPreStatusShow)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$feeDesc = this.getFeeDesc();
        final Object other$feeDesc = other.getFeeDesc();
        if (this$feeDesc == null ? other$feeDesc != null : !this$feeDesc.equals(other$feeDesc)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$qrCode = this.getQrCode();
        final Object other$qrCode = other.getQrCode();
        if (this$qrCode == null ? other$qrCode != null : !this$qrCode.equals(other$qrCode)) return false;
        final Object this$outTradeNo = this.getOutTradeNo();
        final Object other$outTradeNo = other.getOutTradeNo();
        if (this$outTradeNo == null ? other$outTradeNo != null : !this$outTradeNo.equals(other$outTradeNo)) return false;
        final Object this$attachment = this.getAttachment();
        final Object other$attachment = other.getAttachment();
        if (this$attachment == null ? other$attachment != null : !this$attachment.equals(other$attachment)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$activityUsers = this.getActivityUsers();
        final Object other$activityUsers = other.getActivityUsers();
        if (this$activityUsers == null ? other$activityUsers != null : !this$activityUsers.equals(other$activityUsers)) return false;
        final Object this$registrationBeginsTime = this.getRegistrationBeginsTime();
        final Object other$registrationBeginsTime = other.getRegistrationBeginsTime();
        if (this$registrationBeginsTime == null ? other$registrationBeginsTime != null : !this$registrationBeginsTime.equals(other$registrationBeginsTime)) return false;
        final Object this$registrationEndTime = this.getRegistrationEndTime();
        final Object other$registrationEndTime = other.getRegistrationEndTime();
        if (this$registrationEndTime == null ? other$registrationEndTime != null : !this$registrationEndTime.equals(other$registrationEndTime)) return false;
        final Object this$activityStartTime = this.getActivityStartTime();
        final Object other$activityStartTime = other.getActivityStartTime();
        if (this$activityStartTime == null ? other$activityStartTime != null : !this$activityStartTime.equals(other$activityStartTime)) return false;
        final Object this$activityEndTime = this.getActivityEndTime();
        final Object other$activityEndTime = other.getActivityEndTime();
        if (this$activityEndTime == null ? other$activityEndTime != null : !this$activityEndTime.equals(other$activityEndTime)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$committer = this.getCommitter();
        final Object other$committer = other.getCommitter();
        if (this$committer == null ? other$committer != null : !this$committer.equals(other$committer)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$ticketsRemark = this.getTicketsRemark();
        final Object other$ticketsRemark = other.getTicketsRemark();
        if (this$ticketsRemark == null ? other$ticketsRemark != null : !this$ticketsRemark.equals(other$ticketsRemark)) return false;
        final Object this$disCompanyName = this.getDisCompanyName();
        final Object other$disCompanyName = other.getDisCompanyName();
        if (this$disCompanyName == null ? other$disCompanyName != null : !this$disCompanyName.equals(other$disCompanyName)) return false;
        final Object this$feeDtoList = this.getFeeDtoList();
        final Object other$feeDtoList = other.getFeeDtoList();
        if (this$feeDtoList == null ? other$feeDtoList != null : !this$feeDtoList.equals(other$feeDtoList)) return false;
        final Object this$payTicket = this.getPayTicket();
        final Object other$payTicket = other.getPayTicket();
        if (this$payTicket == null ? other$payTicket != null : !this$payTicket.equals(other$payTicket)) return false;
        final Object this$tips = this.getTips();
        final Object other$tips = other.getTips();
        if (this$tips == null ? other$tips != null : !this$tips.equals(other$tips)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof RegistrationItem;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $preId = this.getPreId();
        result = result * PRIME + ($preId == null ? 43 : $preId.hashCode());
        final Object $companyPreStatus = this.getCompanyPreStatus();
        result = result * PRIME + ($companyPreStatus == null ? 43 : $companyPreStatus.hashCode());
        final Object $codeId = this.getCodeId();
        result = result * PRIME + ($codeId == null ? 43 : $codeId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $buyNum = this.getBuyNum();
        result = result * PRIME + ($buyNum == null ? 43 : $buyNum.hashCode());
        final Object $pyId = this.getPyId();
        result = result * PRIME + ($pyId == null ? 43 : $pyId.hashCode());
        final Object $timer = this.getTimer();
        result = result * PRIME + ($timer == null ? 43 : $timer.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $cancelStatus = this.getCancelStatus();
        result = result * PRIME + ($cancelStatus == null ? 43 : $cancelStatus.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $availableNum = this.getAvailableNum();
        result = result * PRIME + ($availableNum == null ? 43 : $availableNum.hashCode());
        final Object $canCancel = this.getCanCancel();
        result = result * PRIME + ($canCancel == null ? 43 : $canCancel.hashCode());
        final Object $canPay = this.getCanPay();
        result = result * PRIME + ($canPay == null ? 43 : $canPay.hashCode());
        final Object $canMultiRegister = this.getCanMultiRegister();
        result = result * PRIME + ($canMultiRegister == null ? 43 : $canMultiRegister.hashCode());
        final Object $signWithCode = this.getSignWithCode();
        result = result * PRIME + ($signWithCode == null ? 43 : $signWithCode.hashCode());
        final Object $canSelfRegister = this.getCanSelfRegister();
        result = result * PRIME + ($canSelfRegister == null ? 43 : $canSelfRegister.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $subjectType = this.getSubjectType();
        result = result * PRIME + ($subjectType == null ? 43 : $subjectType.hashCode());
        final Object $total = this.getTotal();
        result = result * PRIME + ($total == null ? 43 : $total.hashCode());
        final Object $invoice = this.getInvoice();
        result = result * PRIME + ($invoice == null ? 43 : $invoice.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $recordType = this.getRecordType();
        result = result * PRIME + ($recordType == null ? 43 : $recordType.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $companyPreStatusShow = this.getCompanyPreStatusShow();
        result = result * PRIME + ($companyPreStatusShow == null ? 43 : $companyPreStatusShow.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $feeDesc = this.getFeeDesc();
        result = result * PRIME + ($feeDesc == null ? 43 : $feeDesc.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $qrCode = this.getQrCode();
        result = result * PRIME + ($qrCode == null ? 43 : $qrCode.hashCode());
        final Object $outTradeNo = this.getOutTradeNo();
        result = result * PRIME + ($outTradeNo == null ? 43 : $outTradeNo.hashCode());
        final Object $attachment = this.getAttachment();
        result = result * PRIME + ($attachment == null ? 43 : $attachment.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $activityUsers = this.getActivityUsers();
        result = result * PRIME + ($activityUsers == null ? 43 : $activityUsers.hashCode());
        final Object $registrationBeginsTime = this.getRegistrationBeginsTime();
        result = result * PRIME + ($registrationBeginsTime == null ? 43 : $registrationBeginsTime.hashCode());
        final Object $registrationEndTime = this.getRegistrationEndTime();
        result = result * PRIME + ($registrationEndTime == null ? 43 : $registrationEndTime.hashCode());
        final Object $activityStartTime = this.getActivityStartTime();
        result = result * PRIME + ($activityStartTime == null ? 43 : $activityStartTime.hashCode());
        final Object $activityEndTime = this.getActivityEndTime();
        result = result * PRIME + ($activityEndTime == null ? 43 : $activityEndTime.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $committer = this.getCommitter();
        result = result * PRIME + ($committer == null ? 43 : $committer.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $ticketsRemark = this.getTicketsRemark();
        result = result * PRIME + ($ticketsRemark == null ? 43 : $ticketsRemark.hashCode());
        final Object $disCompanyName = this.getDisCompanyName();
        result = result * PRIME + ($disCompanyName == null ? 43 : $disCompanyName.hashCode());
        final Object $feeDtoList = this.getFeeDtoList();
        result = result * PRIME + ($feeDtoList == null ? 43 : $feeDtoList.hashCode());
        final Object $payTicket = this.getPayTicket();
        result = result * PRIME + ($payTicket == null ? 43 : $payTicket.hashCode());
        final Object $tips = this.getTips();
        result = result * PRIME + ($tips == null ? 43 : $tips.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "RegistrationItem(recordType=" + this.getRecordType() + ", preId=" + this.getPreId() + ", companyPreStatus=" + this.getCompanyPreStatus() + ", rejectReason=" + this.getRejectReason() + ", companyPreStatusShow=" + this.getCompanyPreStatusShow() + ", codeId=" + this.getCodeId() + ", formId=" + this.getFormId() + ", requestId=" + this.getRequestId() + ", suId=" + this.getSuId() + ", title=" + this.getTitle() + ", userId=" + this.getUserId() + ", feeName=" + this.getFeeName() + ", feeDesc=" + this.getFeeDesc() + ", totalFee=" + this.getTotalFee() + ", payType=" + this.getPayType() + ", buyNum=" + this.getBuyNum() + ", pyId=" + this.getPyId() + ", timer=" + this.getTimer() + ", auditStatus=" + this.getAuditStatus() + ", cancelStatus=" + this.getCancelStatus() + ", refundStatus=" + this.getRefundStatus() + ", qrCode=" + this.getQrCode() + ", outTradeNo=" + this.getOutTradeNo() + ", attachment=" + this.getAttachment() + ", note=" + this.getNote() + ", registerCount=" + this.getRegisterCount() + ", availableNum=" + this.getAvailableNum() + ", createTime=" + this.getCreateTime() + ", activityUsers=" + this.getActivityUsers() + ", registrationBeginsTime=" + this.getRegistrationBeginsTime() + ", registrationEndTime=" + this.getRegistrationEndTime() + ", activityStartTime=" + this.getActivityStartTime() + ", activityEndTime=" + this.getActivityEndTime() + ", jobName=" + this.getJobName() + ", companyName=" + this.getCompanyName() + ", username=" + this.getUsername() + ", committer=" + this.getCommitter() + ", mobile=" + this.getMobile() + ", canCancel=" + this.getCanCancel() + ", canPay=" + this.getCanPay() + ", canMultiRegister=" + this.getCanMultiRegister() + ", signWithCode=" + this.getSignWithCode() + ", canSelfRegister=" + this.getCanSelfRegister() + ", ticketsRemark=" + this.getTicketsRemark() + ", subjectId=" + this.getSubjectId() + ", subjectType=" + this.getSubjectType() + ", disCompanyName=" + this.getDisCompanyName() + ", total=" + this.getTotal() + ", feeDtoList=" + this.getFeeDtoList() + ", invoice=" + this.getInvoice() + ", payStatus=" + this.getPayStatus() + ", payTicket=" + this.getPayTicket() + ", tips=" + this.getTips() + ")";
    }
}
