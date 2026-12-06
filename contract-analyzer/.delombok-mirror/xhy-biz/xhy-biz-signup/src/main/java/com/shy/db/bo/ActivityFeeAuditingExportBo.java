package com.shy.db.bo;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.shy.common.enums.SignUpAuditStatusEnum;
import com.shy.common.itfc.DisposeJobName;
import com.shy.db.util.PayResultDescriptions;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

/**
 * @author zhaoli
 */
public class ActivityFeeAuditingExportBo implements DisposeJobName {
    @ExcelProperty("活动名称")
    private String title;
    @ExcelProperty("单位名称")
    private String companyName;
    @ExcelProperty("会员等级")
    private String jobName;
    @ExcelProperty("姓名")
    private String username;
    @ExcelProperty("联系方式")
    private String mobile;
    @ExcelProperty("参会者")
    private String signUpUsername;
    @ExcelProperty("报名方式")
    private String registerType;
    @ExcelProperty("报名数量")
    private Integer registerCount;
    @ExcelProperty("报名时间")
    private String createTime;
    @ExcelProperty("购买票种")
    private String feeName;
    @ExcelProperty("支付金额")
    private BigDecimal totalFee;
    @ExcelProperty("支付结果")
    private String payResult;
    @ExcelProperty("渠道来源")
    private String channelSource;
    @ExcelProperty("审核状态")
    private String auditStatusStr;
    @ExcelProperty("审核时间")
    private Date auditTime;
    @ExcelProperty("审核人")
    private String auditUserName;
    @ExcelProperty("备注")
    private String note;
    @ExcelIgnore
    private Integer payStatus;
    @ExcelIgnore
    private Integer offlinePayed;
    @ExcelIgnore
    private Integer refundStatus;
    @ExcelIgnore
    private Date refundTime;
    @ExcelIgnore
    private Integer cancelStatus;
    @ExcelIgnore
    private Integer auditStatus;
    @ExcelIgnore
    private Boolean payAfterAudit;
    @ExcelIgnore
    private Date expireTime;
    @ExcelIgnore
    private Integer type;
    @ExcelIgnore
    private Long codeId;
    @ExcelIgnore
    private Long shareUser;
    @ExcelIgnore
    private Long memberId;
    @ExcelIgnore
    private Integer pyId;
    @ExcelIgnore
    private boolean signByAdmin;
    /**
     * 是否用分销码报名
     */
    @ExcelIgnore
    private boolean signByDisCode;
    @ExcelIgnore
    private Long requestId;
    @ExcelIgnore
    private Long suId;
    @ExcelIgnore
    private Long userId;
    /**
     * 审核人用户 id，与 xhy_sign_up_request.audit_user_id 一致
     */
    @ExcelIgnore
    private Long auditUserId;
    @ExcelIgnore
    private Long formId;
    @ExcelIgnore
    private Integer payType;
    @ExcelIgnore
    private String memberName;

    public String getAuditStatusStr() {
        //0待审核 1审核通过 -1审核拒绝
        if (this.cancelStatus == -2) {
            SignUpAuditStatusEnum auditStatusEnum = SignUpAuditStatusEnum.getByType(this.auditStatus);
            return auditStatusEnum == null ? "" : auditStatusEnum.getDesc();
        }
        return this.cancelStatus == 0 ? "报名取消待审核" : this.cancelStatus == 1 ? "已取消" : "拒绝取消";
    }

    public boolean isSignByAdmin() {
        return memberId != null && memberId == -1L;
    }

    public String getPayResult() {
        return PayResultDescriptions.describe(payType, refundStatus, payStatus, totalFee, offlinePayed == null ? 1 : offlinePayed);
    }

    /**
     * @return 是否可对公审核
     */
    public boolean getEnableOfflineAudit() {
        return offlinePayed == 0 && cancelStatus == -2;
    }

    /**
     * @return 是否可取消报名审核
     */
    public boolean getEnableCancelAudit() {
        return cancelStatus == 0;
    }

    /**
     * @return 是否可取消报名
     */
    public boolean getEnableCancel() {
        return cancelStatus == -2 && (refundStatus == 0 || (payStatus != null && payStatus == -4));
    }

    /**
     * @return 是否可报名审核
     */
    public boolean getEnableSignAudit() {
        return cancelStatus < 0 && (auditStatus == 0 || auditStatus == 2) && (refundStatus == 0 || refundStatus == 4) && (totalFee.compareTo(BigDecimal.ZERO) == 0 || (payStatus == 1 || payType == 7) || (Arrays.asList(0, -2).contains(payStatus) && payAfterAudit));
    }

    /**
     * @return 是否可现场缴费
     */
    public boolean getEnableOfflineFacePay() {
        return false;
    }

    public String getRegisterType() {
        // 是分销码报名直接返回
        if (isSignByDisCode()) {
            return "渠道码";
        }
        return codeId == 0 ? isSignByAdmin() ? "后台代报名" : "直接报名" : "企业码";
    }

    public ActivityFeeAuditingExportBo() {
    }

    public String getTitle() {
        return this.title;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getJobName() {
        return this.jobName;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getSignUpUsername() {
        return this.signUpUsername;
    }

    public Integer getRegisterCount() {
        return this.registerCount;
    }

    public String getCreateTime() {
        return this.createTime;
    }

    public String getFeeName() {
        return this.feeName;
    }

    public BigDecimal getTotalFee() {
        return this.totalFee;
    }

    public String getChannelSource() {
        return this.channelSource;
    }

    public Date getAuditTime() {
        return this.auditTime;
    }

    public String getAuditUserName() {
        return this.auditUserName;
    }

    public String getNote() {
        return this.note;
    }

    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getOfflinePayed() {
        return this.offlinePayed;
    }

    public Integer getRefundStatus() {
        return this.refundStatus;
    }

    public Date getRefundTime() {
        return this.refundTime;
    }

    public Integer getCancelStatus() {
        return this.cancelStatus;
    }

    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    public Boolean getPayAfterAudit() {
        return this.payAfterAudit;
    }

    public Date getExpireTime() {
        return this.expireTime;
    }

    public Integer getType() {
        return this.type;
    }

    public Long getCodeId() {
        return this.codeId;
    }

    public Long getShareUser() {
        return this.shareUser;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getPyId() {
        return this.pyId;
    }

    /**
     * 是否用分销码报名
     */
    public boolean isSignByDisCode() {
        return this.signByDisCode;
    }

    public Long getRequestId() {
        return this.requestId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getUserId() {
        return this.userId;
    }

    /**
     * 审核人用户 id，与 xhy_sign_up_request.audit_user_id 一致
     */
    public Long getAuditUserId() {
        return this.auditUserId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public String getMemberName() {
        return this.memberName;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setSignUpUsername(final String signUpUsername) {
        this.signUpUsername = signUpUsername;
    }

    public void setRegisterType(final String registerType) {
        this.registerType = registerType;
    }

    public void setRegisterCount(final Integer registerCount) {
        this.registerCount = registerCount;
    }

    public void setCreateTime(final String createTime) {
        this.createTime = createTime;
    }

    public void setFeeName(final String feeName) {
        this.feeName = feeName;
    }

    public void setTotalFee(final BigDecimal totalFee) {
        this.totalFee = totalFee;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    public void setChannelSource(final String channelSource) {
        this.channelSource = channelSource;
    }

    public void setAuditStatusStr(final String auditStatusStr) {
        this.auditStatusStr = auditStatusStr;
    }

    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    public void setAuditUserName(final String auditUserName) {
        this.auditUserName = auditUserName;
    }

    public void setNote(final String note) {
        this.note = note;
    }

    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setOfflinePayed(final Integer offlinePayed) {
        this.offlinePayed = offlinePayed;
    }

    public void setRefundStatus(final Integer refundStatus) {
        this.refundStatus = refundStatus;
    }

    public void setRefundTime(final Date refundTime) {
        this.refundTime = refundTime;
    }

    public void setCancelStatus(final Integer cancelStatus) {
        this.cancelStatus = cancelStatus;
    }

    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public void setPayAfterAudit(final Boolean payAfterAudit) {
        this.payAfterAudit = payAfterAudit;
    }

    public void setExpireTime(final Date expireTime) {
        this.expireTime = expireTime;
    }

    public void setType(final Integer type) {
        this.type = type;
    }

    public void setCodeId(final Long codeId) {
        this.codeId = codeId;
    }

    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setPyId(final Integer pyId) {
        this.pyId = pyId;
    }

    public void setSignByAdmin(final boolean signByAdmin) {
        this.signByAdmin = signByAdmin;
    }

    /**
     * 是否用分销码报名
     */
    public void setSignByDisCode(final boolean signByDisCode) {
        this.signByDisCode = signByDisCode;
    }

    public void setRequestId(final Long requestId) {
        this.requestId = requestId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 审核人用户 id，与 xhy_sign_up_request.audit_user_id 一致
     */
    public void setAuditUserId(final Long auditUserId) {
        this.auditUserId = auditUserId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setMemberName(final String memberName) {
        this.memberName = memberName;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityFeeAuditingExportBo)) return false;
        final ActivityFeeAuditingExportBo other = (ActivityFeeAuditingExportBo) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.isSignByAdmin() != other.isSignByAdmin()) return false;
        if (this.isSignByDisCode() != other.isSignByDisCode()) return false;
        final Object this$registerCount = this.getRegisterCount();
        final Object other$registerCount = other.getRegisterCount();
        if (this$registerCount == null ? other$registerCount != null : !this$registerCount.equals(other$registerCount)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$offlinePayed = this.getOfflinePayed();
        final Object other$offlinePayed = other.getOfflinePayed();
        if (this$offlinePayed == null ? other$offlinePayed != null : !this$offlinePayed.equals(other$offlinePayed)) return false;
        final Object this$refundStatus = this.getRefundStatus();
        final Object other$refundStatus = other.getRefundStatus();
        if (this$refundStatus == null ? other$refundStatus != null : !this$refundStatus.equals(other$refundStatus)) return false;
        final Object this$cancelStatus = this.getCancelStatus();
        final Object other$cancelStatus = other.getCancelStatus();
        if (this$cancelStatus == null ? other$cancelStatus != null : !this$cancelStatus.equals(other$cancelStatus)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$payAfterAudit = this.getPayAfterAudit();
        final Object other$payAfterAudit = other.getPayAfterAudit();
        if (this$payAfterAudit == null ? other$payAfterAudit != null : !this$payAfterAudit.equals(other$payAfterAudit)) return false;
        final Object this$type = this.getType();
        final Object other$type = other.getType();
        if (this$type == null ? other$type != null : !this$type.equals(other$type)) return false;
        final Object this$codeId = this.getCodeId();
        final Object other$codeId = other.getCodeId();
        if (this$codeId == null ? other$codeId != null : !this$codeId.equals(other$codeId)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$pyId = this.getPyId();
        final Object other$pyId = other.getPyId();
        if (this$pyId == null ? other$pyId != null : !this$pyId.equals(other$pyId)) return false;
        final Object this$requestId = this.getRequestId();
        final Object other$requestId = other.getRequestId();
        if (this$requestId == null ? other$requestId != null : !this$requestId.equals(other$requestId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$auditUserId = this.getAuditUserId();
        final Object other$auditUserId = other.getAuditUserId();
        if (this$auditUserId == null ? other$auditUserId != null : !this$auditUserId.equals(other$auditUserId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$signUpUsername = this.getSignUpUsername();
        final Object other$signUpUsername = other.getSignUpUsername();
        if (this$signUpUsername == null ? other$signUpUsername != null : !this$signUpUsername.equals(other$signUpUsername)) return false;
        final Object this$registerType = this.getRegisterType();
        final Object other$registerType = other.getRegisterType();
        if (this$registerType == null ? other$registerType != null : !this$registerType.equals(other$registerType)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$feeName = this.getFeeName();
        final Object other$feeName = other.getFeeName();
        if (this$feeName == null ? other$feeName != null : !this$feeName.equals(other$feeName)) return false;
        final Object this$totalFee = this.getTotalFee();
        final Object other$totalFee = other.getTotalFee();
        if (this$totalFee == null ? other$totalFee != null : !this$totalFee.equals(other$totalFee)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        final Object this$channelSource = this.getChannelSource();
        final Object other$channelSource = other.getChannelSource();
        if (this$channelSource == null ? other$channelSource != null : !this$channelSource.equals(other$channelSource)) return false;
        final Object this$auditStatusStr = this.getAuditStatusStr();
        final Object other$auditStatusStr = other.getAuditStatusStr();
        if (this$auditStatusStr == null ? other$auditStatusStr != null : !this$auditStatusStr.equals(other$auditStatusStr)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$auditUserName = this.getAuditUserName();
        final Object other$auditUserName = other.getAuditUserName();
        if (this$auditUserName == null ? other$auditUserName != null : !this$auditUserName.equals(other$auditUserName)) return false;
        final Object this$note = this.getNote();
        final Object other$note = other.getNote();
        if (this$note == null ? other$note != null : !this$note.equals(other$note)) return false;
        final Object this$refundTime = this.getRefundTime();
        final Object other$refundTime = other.getRefundTime();
        if (this$refundTime == null ? other$refundTime != null : !this$refundTime.equals(other$refundTime)) return false;
        final Object this$expireTime = this.getExpireTime();
        final Object other$expireTime = other.getExpireTime();
        if (this$expireTime == null ? other$expireTime != null : !this$expireTime.equals(other$expireTime)) return false;
        final Object this$memberName = this.getMemberName();
        final Object other$memberName = other.getMemberName();
        if (this$memberName == null ? other$memberName != null : !this$memberName.equals(other$memberName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityFeeAuditingExportBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + (this.isSignByAdmin() ? 79 : 97);
        result = result * PRIME + (this.isSignByDisCode() ? 79 : 97);
        final Object $registerCount = this.getRegisterCount();
        result = result * PRIME + ($registerCount == null ? 43 : $registerCount.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $offlinePayed = this.getOfflinePayed();
        result = result * PRIME + ($offlinePayed == null ? 43 : $offlinePayed.hashCode());
        final Object $refundStatus = this.getRefundStatus();
        result = result * PRIME + ($refundStatus == null ? 43 : $refundStatus.hashCode());
        final Object $cancelStatus = this.getCancelStatus();
        result = result * PRIME + ($cancelStatus == null ? 43 : $cancelStatus.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $payAfterAudit = this.getPayAfterAudit();
        result = result * PRIME + ($payAfterAudit == null ? 43 : $payAfterAudit.hashCode());
        final Object $type = this.getType();
        result = result * PRIME + ($type == null ? 43 : $type.hashCode());
        final Object $codeId = this.getCodeId();
        result = result * PRIME + ($codeId == null ? 43 : $codeId.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $pyId = this.getPyId();
        result = result * PRIME + ($pyId == null ? 43 : $pyId.hashCode());
        final Object $requestId = this.getRequestId();
        result = result * PRIME + ($requestId == null ? 43 : $requestId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $auditUserId = this.getAuditUserId();
        result = result * PRIME + ($auditUserId == null ? 43 : $auditUserId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $signUpUsername = this.getSignUpUsername();
        result = result * PRIME + ($signUpUsername == null ? 43 : $signUpUsername.hashCode());
        final Object $registerType = this.getRegisterType();
        result = result * PRIME + ($registerType == null ? 43 : $registerType.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $feeName = this.getFeeName();
        result = result * PRIME + ($feeName == null ? 43 : $feeName.hashCode());
        final Object $totalFee = this.getTotalFee();
        result = result * PRIME + ($totalFee == null ? 43 : $totalFee.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        final Object $channelSource = this.getChannelSource();
        result = result * PRIME + ($channelSource == null ? 43 : $channelSource.hashCode());
        final Object $auditStatusStr = this.getAuditStatusStr();
        result = result * PRIME + ($auditStatusStr == null ? 43 : $auditStatusStr.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $auditUserName = this.getAuditUserName();
        result = result * PRIME + ($auditUserName == null ? 43 : $auditUserName.hashCode());
        final Object $note = this.getNote();
        result = result * PRIME + ($note == null ? 43 : $note.hashCode());
        final Object $refundTime = this.getRefundTime();
        result = result * PRIME + ($refundTime == null ? 43 : $refundTime.hashCode());
        final Object $expireTime = this.getExpireTime();
        result = result * PRIME + ($expireTime == null ? 43 : $expireTime.hashCode());
        final Object $memberName = this.getMemberName();
        result = result * PRIME + ($memberName == null ? 43 : $memberName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityFeeAuditingExportBo(title=" + this.getTitle() + ", companyName=" + this.getCompanyName() + ", jobName=" + this.getJobName() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", signUpUsername=" + this.getSignUpUsername() + ", registerType=" + this.getRegisterType() + ", registerCount=" + this.getRegisterCount() + ", createTime=" + this.getCreateTime() + ", feeName=" + this.getFeeName() + ", totalFee=" + this.getTotalFee() + ", payResult=" + this.getPayResult() + ", channelSource=" + this.getChannelSource() + ", auditStatusStr=" + this.getAuditStatusStr() + ", auditTime=" + this.getAuditTime() + ", auditUserName=" + this.getAuditUserName() + ", note=" + this.getNote() + ", payStatus=" + this.getPayStatus() + ", offlinePayed=" + this.getOfflinePayed() + ", refundStatus=" + this.getRefundStatus() + ", refundTime=" + this.getRefundTime() + ", cancelStatus=" + this.getCancelStatus() + ", auditStatus=" + this.getAuditStatus() + ", payAfterAudit=" + this.getPayAfterAudit() + ", expireTime=" + this.getExpireTime() + ", type=" + this.getType() + ", codeId=" + this.getCodeId() + ", shareUser=" + this.getShareUser() + ", memberId=" + this.getMemberId() + ", pyId=" + this.getPyId() + ", signByAdmin=" + this.isSignByAdmin() + ", signByDisCode=" + this.isSignByDisCode() + ", requestId=" + this.getRequestId() + ", suId=" + this.getSuId() + ", userId=" + this.getUserId() + ", auditUserId=" + this.getAuditUserId() + ", formId=" + this.getFormId() + ", payType=" + this.getPayType() + ", memberName=" + this.getMemberName() + ")";
    }
}
