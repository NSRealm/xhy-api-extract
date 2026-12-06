package com.shy.db.entity;

import com.shy.common.bo.ProcessUserInfoBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.db.enums.ApplyStatusEnum;
import javax.persistence.Column;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Table(name = "`xhy_member_apply`")
public class XhyMemberApply extends ProcessUserInfoBo implements Serializable {
    @Id
    @Column(name = "`id`")
    private Long id;
    @Column(name = "`sh_id`")
    @NotNull(message = "shId不能为空！")
    private Integer shId;
    /**
     * 通过后的memberId
     */
    @Column(name = "`member_id`")
    private Long memberId;
    /**
     * 任职申请时的会员id
     */
    @Column(name = "`link_id`")
    private Long linkId;
    /**
     * 申请主体id
     */
    @Column(name = "`subject_id`")
    private Long subjectId;
    /**
     * 申请会员类型 1个人会员 2单位会员
     */
    @Column(name = "`member_type`")
    @NotNull(message = "memberType不能为空！")
    private Integer memberType;
    /**
     * 申请从业类型
     */
    @Column(name = "`practitioner_type`")
    private Long practitionerType;
    /**
     * 申请职务id
     */
    @Column(name = "`apply_job`")
    private Integer applyJob;
    /**
     * 申请类型，11-申请入会 12-企业入驻 13 任职申请
     */
    @Column(name = "`apply_type`")
    @NotNull(message = "applyType不能为空！")
    private Integer applyType;
    /**
     * 审核时间
     */
    @Column(name = "`audit_time`")
    private Date auditTime;
    /**
     * 审核状态：-1 已关闭 0 未审核, 1 已通过, 2 已拒绝 3 已忽略
     */
    @Column(name = "`audit_status`")
    private Integer auditStatus;
    /**
     * 申请状态：0 待支付  10  待审核 20 待表决  99完成
     */
    @Column(name = "`apply_status`")
    private Integer applyStatus;
    /**
     * 申请的分支机构
     */
    @Column(name = "`branch_id`")
    private Integer branchId;
    /**
     * 任职机构
     */
    @Column(name = "`offer_branch`")
    private Integer offerBranch;
    /**
     * 任职职务
     */
    @Column(name = "`offer_job`")
    private Integer offerJob;
    /**
     * 感兴趣的专委会id，逗号连接
     */
    @Column(name = "`committees`")
    private String committees;
    /**
     * 拒绝理由
     */
    @Column(name = "`reason`")
    private String reason;
    /**
     * 支付ID
     */
    @Column(name = "`pay_id`")
    private Integer payId;
    @Column(name = "`create_time`")
    private Date createTime;
    /**
     * 流程实例ID
     */
    @Column(name = "process_id")
    private Long processId;
    /**
     * 操作人，即申请人
     */
    @Column(name = "`op_user`")
    private Long opUser;
    /**
     * 操作单位
     * 记录操作人所在单位
     * 单位会员或者单位账号登录时有值
     */
    @Column(name = "`op_company`")
    private Long opCompany;
    @Column(name = "`share_user`")
    private Long shareUser;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;
    @Transient
    private String opUsername;
    @Transient
    private Integer offerSource;
    @Transient
    private String shareUsername;
    @Transient
    private String mobile;
    @Transient
    private String applySubject;
    @Transient
    private String applyJobName;
    @Transient
    private Long memberCertId;
    @Transient
    private Long practitionerFormId;
    @Transient
    private Long formId;
    @Transient
    private ProcessUserBo processUserBo;
    @Transient
    private String submitName;
    @Transient
    private String companyName;
    @Transient
    private String applyBranchName;
    @Transient
    private Integer payType;
    @Transient
    private BigDecimal payActualFee;
    @Transient
    private String payResult;
    /**
     * 关联支付订单状态（0 待复核 / 1 已到账 / -3 未到账 / -4 驳回重填）。
     * 仅待确认支付阶段由查询接口回填，供小程序识别「对公转账被驳回」并引导重传凭证；
     * 不回写库、不改 apply_status，老版本小程序与 MMS 忽略该字段即可，保持零兼容风险。
     */
    @Transient
    private Integer payStatus;

    public void updateApplyStatus(Integer applyStatus) {
        if (this.applyStatus == null || this.applyStatus < applyStatus) {
            this.setApplyStatus(applyStatus);
        }
    }

    //流程状态转换
    public Integer getApplyStatus() {
        if (processUserBo != null) {
            if (ProcessNodeTypeEnum.MEMBER_PAY.getCode().equals(processUserBo.getNodeType()) && ApplyStatusEnum.WAIT_CONFIRM_PAY.getStatus() != this.applyStatus) {
                return ApplyStatusEnum.WAIT_PAY.getStatus();
            } else if (ProcessNodeTypeEnum.UPLOAD_APPLY_SCAN_RESOURCE.getCode().equals(processUserBo.getNodeType())) {
                return ApplyStatusEnum.WAIT_UPLOAD.getStatus();
            } else if (ProcessNodeTypeEnum.MATERIAL_ADD.getCode().equals(processUserBo.getNodeType()) || ProcessNodeTypeEnum.START.getCode().equals(processUserBo.getNodeType())) {
                return ApplyStatusEnum.WAIT_RESUBMIT.getStatus();
            } else if (ProcessNodeTypeEnum.OPERATION.getCode().equals(processUserBo.getNodeType()) || ProcessNodeTypeEnum.OFFER_AUDIT.getCode().equals(processUserBo.getNodeType()) || ProcessNodeTypeEnum.BRANCH_AUDIT.getCode().equals(processUserBo.getNodeType())) {
                return ApplyStatusEnum.WAIT_CHECK.getStatus();
            }
        }
        return this.applyStatus;
    }

    public XhyMemberApply() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 通过后的memberId
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 任职申请时的会员id
     */
    public Long getLinkId() {
        return this.linkId;
    }

    /**
     * 申请主体id
     */
    public Long getSubjectId() {
        return this.subjectId;
    }

    /**
     * 申请会员类型 1个人会员 2单位会员
     */
    public Integer getMemberType() {
        return this.memberType;
    }

    /**
     * 申请从业类型
     */
    public Long getPractitionerType() {
        return this.practitionerType;
    }

    /**
     * 申请职务id
     */
    public Integer getApplyJob() {
        return this.applyJob;
    }

    /**
     * 申请类型，11-申请入会 12-企业入驻 13 任职申请
     */
    public Integer getApplyType() {
        return this.applyType;
    }

    /**
     * 审核时间
     */
    public Date getAuditTime() {
        return this.auditTime;
    }

    /**
     * 审核状态：-1 已关闭 0 未审核, 1 已通过, 2 已拒绝 3 已忽略
     */
    public Integer getAuditStatus() {
        return this.auditStatus;
    }

    /**
     * 申请的分支机构
     */
    public Integer getBranchId() {
        return this.branchId;
    }

    /**
     * 任职机构
     */
    public Integer getOfferBranch() {
        return this.offerBranch;
    }

    /**
     * 任职职务
     */
    public Integer getOfferJob() {
        return this.offerJob;
    }

    /**
     * 感兴趣的专委会id，逗号连接
     */
    public String getCommittees() {
        return this.committees;
    }

    /**
     * 拒绝理由
     */
    public String getReason() {
        return this.reason;
    }

    /**
     * 支付ID
     */
    public Integer getPayId() {
        return this.payId;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    /**
     * 流程实例ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 操作人，即申请人
     */
    public Long getOpUser() {
        return this.opUser;
    }

    /**
     * 操作单位
     * 记录操作人所在单位
     * 单位会员或者单位账号登录时有值
     */
    public Long getOpCompany() {
        return this.opCompany;
    }

    public Long getShareUser() {
        return this.shareUser;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    public String getOpUsername() {
        return this.opUsername;
    }

    public Integer getOfferSource() {
        return this.offerSource;
    }

    public String getShareUsername() {
        return this.shareUsername;
    }

    public String getMobile() {
        return this.mobile;
    }

    public String getApplySubject() {
        return this.applySubject;
    }

    public String getApplyJobName() {
        return this.applyJobName;
    }

    public Long getMemberCertId() {
        return this.memberCertId;
    }

    public Long getPractitionerFormId() {
        return this.practitionerFormId;
    }

    public Long getFormId() {
        return this.formId;
    }

    public ProcessUserBo getProcessUserBo() {
        return this.processUserBo;
    }

    public String getSubmitName() {
        return this.submitName;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getApplyBranchName() {
        return this.applyBranchName;
    }

    public Integer getPayType() {
        return this.payType;
    }

    public BigDecimal getPayActualFee() {
        return this.payActualFee;
    }

    public String getPayResult() {
        return this.payResult;
    }

    /**
     * 关联支付订单状态（0 待复核 / 1 已到账 / -3 未到账 / -4 驳回重填）。
     * 仅待确认支付阶段由查询接口回填，供小程序识别「对公转账被驳回」并引导重传凭证；
     * 不回写库、不改 apply_status，老版本小程序与 MMS 忽略该字段即可，保持零兼容风险。
     */
    public Integer getPayStatus() {
        return this.payStatus;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 通过后的memberId
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 任职申请时的会员id
     */
    public void setLinkId(final Long linkId) {
        this.linkId = linkId;
    }

    /**
     * 申请主体id
     */
    public void setSubjectId(final Long subjectId) {
        this.subjectId = subjectId;
    }

    /**
     * 申请会员类型 1个人会员 2单位会员
     */
    public void setMemberType(final Integer memberType) {
        this.memberType = memberType;
    }

    /**
     * 申请从业类型
     */
    public void setPractitionerType(final Long practitionerType) {
        this.practitionerType = practitionerType;
    }

    /**
     * 申请职务id
     */
    public void setApplyJob(final Integer applyJob) {
        this.applyJob = applyJob;
    }

    /**
     * 申请类型，11-申请入会 12-企业入驻 13 任职申请
     */
    public void setApplyType(final Integer applyType) {
        this.applyType = applyType;
    }

    /**
     * 审核时间
     */
    public void setAuditTime(final Date auditTime) {
        this.auditTime = auditTime;
    }

    /**
     * 审核状态：-1 已关闭 0 未审核, 1 已通过, 2 已拒绝 3 已忽略
     */
    public void setAuditStatus(final Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    /**
     * 申请状态：0 待支付  10  待审核 20 待表决  99完成
     */
    public void setApplyStatus(final Integer applyStatus) {
        this.applyStatus = applyStatus;
    }

    /**
     * 申请的分支机构
     */
    public void setBranchId(final Integer branchId) {
        this.branchId = branchId;
    }

    /**
     * 任职机构
     */
    public void setOfferBranch(final Integer offerBranch) {
        this.offerBranch = offerBranch;
    }

    /**
     * 任职职务
     */
    public void setOfferJob(final Integer offerJob) {
        this.offerJob = offerJob;
    }

    /**
     * 感兴趣的专委会id，逗号连接
     */
    public void setCommittees(final String committees) {
        this.committees = committees;
    }

    /**
     * 拒绝理由
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    /**
     * 支付ID
     */
    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    /**
     * 流程实例ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 操作人，即申请人
     */
    public void setOpUser(final Long opUser) {
        this.opUser = opUser;
    }

    /**
     * 操作单位
     * 记录操作人所在单位
     * 单位会员或者单位账号登录时有值
     */
    public void setOpCompany(final Long opCompany) {
        this.opCompany = opCompany;
    }

    public void setShareUser(final Long shareUser) {
        this.shareUser = shareUser;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    public void setOpUsername(final String opUsername) {
        this.opUsername = opUsername;
    }

    public void setOfferSource(final Integer offerSource) {
        this.offerSource = offerSource;
    }

    public void setShareUsername(final String shareUsername) {
        this.shareUsername = shareUsername;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setApplySubject(final String applySubject) {
        this.applySubject = applySubject;
    }

    public void setApplyJobName(final String applyJobName) {
        this.applyJobName = applyJobName;
    }

    public void setMemberCertId(final Long memberCertId) {
        this.memberCertId = memberCertId;
    }

    public void setPractitionerFormId(final Long practitionerFormId) {
        this.practitionerFormId = practitionerFormId;
    }

    public void setFormId(final Long formId) {
        this.formId = formId;
    }

    public void setProcessUserBo(final ProcessUserBo processUserBo) {
        this.processUserBo = processUserBo;
    }

    public void setSubmitName(final String submitName) {
        this.submitName = submitName;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setApplyBranchName(final String applyBranchName) {
        this.applyBranchName = applyBranchName;
    }

    public void setPayType(final Integer payType) {
        this.payType = payType;
    }

    public void setPayActualFee(final BigDecimal payActualFee) {
        this.payActualFee = payActualFee;
    }

    public void setPayResult(final String payResult) {
        this.payResult = payResult;
    }

    /**
     * 关联支付订单状态（0 待复核 / 1 已到账 / -3 未到账 / -4 驳回重填）。
     * 仅待确认支付阶段由查询接口回填，供小程序识别「对公转账被驳回」并引导重传凭证；
     * 不回写库、不改 apply_status，老版本小程序与 MMS 忽略该字段即可，保持零兼容风险。
     */
    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyMemberApply)) return false;
        final XhyMemberApply other = (XhyMemberApply) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$linkId = this.getLinkId();
        final Object other$linkId = other.getLinkId();
        if (this$linkId == null ? other$linkId != null : !this$linkId.equals(other$linkId)) return false;
        final Object this$subjectId = this.getSubjectId();
        final Object other$subjectId = other.getSubjectId();
        if (this$subjectId == null ? other$subjectId != null : !this$subjectId.equals(other$subjectId)) return false;
        final Object this$memberType = this.getMemberType();
        final Object other$memberType = other.getMemberType();
        if (this$memberType == null ? other$memberType != null : !this$memberType.equals(other$memberType)) return false;
        final Object this$practitionerType = this.getPractitionerType();
        final Object other$practitionerType = other.getPractitionerType();
        if (this$practitionerType == null ? other$practitionerType != null : !this$practitionerType.equals(other$practitionerType)) return false;
        final Object this$applyJob = this.getApplyJob();
        final Object other$applyJob = other.getApplyJob();
        if (this$applyJob == null ? other$applyJob != null : !this$applyJob.equals(other$applyJob)) return false;
        final Object this$applyType = this.getApplyType();
        final Object other$applyType = other.getApplyType();
        if (this$applyType == null ? other$applyType != null : !this$applyType.equals(other$applyType)) return false;
        final Object this$auditStatus = this.getAuditStatus();
        final Object other$auditStatus = other.getAuditStatus();
        if (this$auditStatus == null ? other$auditStatus != null : !this$auditStatus.equals(other$auditStatus)) return false;
        final Object this$applyStatus = this.getApplyStatus();
        final Object other$applyStatus = other.getApplyStatus();
        if (this$applyStatus == null ? other$applyStatus != null : !this$applyStatus.equals(other$applyStatus)) return false;
        final Object this$branchId = this.getBranchId();
        final Object other$branchId = other.getBranchId();
        if (this$branchId == null ? other$branchId != null : !this$branchId.equals(other$branchId)) return false;
        final Object this$offerBranch = this.getOfferBranch();
        final Object other$offerBranch = other.getOfferBranch();
        if (this$offerBranch == null ? other$offerBranch != null : !this$offerBranch.equals(other$offerBranch)) return false;
        final Object this$offerJob = this.getOfferJob();
        final Object other$offerJob = other.getOfferJob();
        if (this$offerJob == null ? other$offerJob != null : !this$offerJob.equals(other$offerJob)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$opUser = this.getOpUser();
        final Object other$opUser = other.getOpUser();
        if (this$opUser == null ? other$opUser != null : !this$opUser.equals(other$opUser)) return false;
        final Object this$opCompany = this.getOpCompany();
        final Object other$opCompany = other.getOpCompany();
        if (this$opCompany == null ? other$opCompany != null : !this$opCompany.equals(other$opCompany)) return false;
        final Object this$shareUser = this.getShareUser();
        final Object other$shareUser = other.getShareUser();
        if (this$shareUser == null ? other$shareUser != null : !this$shareUser.equals(other$shareUser)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$offerSource = this.getOfferSource();
        final Object other$offerSource = other.getOfferSource();
        if (this$offerSource == null ? other$offerSource != null : !this$offerSource.equals(other$offerSource)) return false;
        final Object this$memberCertId = this.getMemberCertId();
        final Object other$memberCertId = other.getMemberCertId();
        if (this$memberCertId == null ? other$memberCertId != null : !this$memberCertId.equals(other$memberCertId)) return false;
        final Object this$practitionerFormId = this.getPractitionerFormId();
        final Object other$practitionerFormId = other.getPractitionerFormId();
        if (this$practitionerFormId == null ? other$practitionerFormId != null : !this$practitionerFormId.equals(other$practitionerFormId)) return false;
        final Object this$formId = this.getFormId();
        final Object other$formId = other.getFormId();
        if (this$formId == null ? other$formId != null : !this$formId.equals(other$formId)) return false;
        final Object this$payType = this.getPayType();
        final Object other$payType = other.getPayType();
        if (this$payType == null ? other$payType != null : !this$payType.equals(other$payType)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$auditTime = this.getAuditTime();
        final Object other$auditTime = other.getAuditTime();
        if (this$auditTime == null ? other$auditTime != null : !this$auditTime.equals(other$auditTime)) return false;
        final Object this$committees = this.getCommittees();
        final Object other$committees = other.getCommittees();
        if (this$committees == null ? other$committees != null : !this$committees.equals(other$committees)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$opUsername = this.getOpUsername();
        final Object other$opUsername = other.getOpUsername();
        if (this$opUsername == null ? other$opUsername != null : !this$opUsername.equals(other$opUsername)) return false;
        final Object this$shareUsername = this.getShareUsername();
        final Object other$shareUsername = other.getShareUsername();
        if (this$shareUsername == null ? other$shareUsername != null : !this$shareUsername.equals(other$shareUsername)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$applySubject = this.getApplySubject();
        final Object other$applySubject = other.getApplySubject();
        if (this$applySubject == null ? other$applySubject != null : !this$applySubject.equals(other$applySubject)) return false;
        final Object this$applyJobName = this.getApplyJobName();
        final Object other$applyJobName = other.getApplyJobName();
        if (this$applyJobName == null ? other$applyJobName != null : !this$applyJobName.equals(other$applyJobName)) return false;
        final Object this$processUserBo = this.getProcessUserBo();
        final Object other$processUserBo = other.getProcessUserBo();
        if (this$processUserBo == null ? other$processUserBo != null : !this$processUserBo.equals(other$processUserBo)) return false;
        final Object this$submitName = this.getSubmitName();
        final Object other$submitName = other.getSubmitName();
        if (this$submitName == null ? other$submitName != null : !this$submitName.equals(other$submitName)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$applyBranchName = this.getApplyBranchName();
        final Object other$applyBranchName = other.getApplyBranchName();
        if (this$applyBranchName == null ? other$applyBranchName != null : !this$applyBranchName.equals(other$applyBranchName)) return false;
        final Object this$payActualFee = this.getPayActualFee();
        final Object other$payActualFee = other.getPayActualFee();
        if (this$payActualFee == null ? other$payActualFee != null : !this$payActualFee.equals(other$payActualFee)) return false;
        final Object this$payResult = this.getPayResult();
        final Object other$payResult = other.getPayResult();
        if (this$payResult == null ? other$payResult != null : !this$payResult.equals(other$payResult)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyMemberApply;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $linkId = this.getLinkId();
        result = result * PRIME + ($linkId == null ? 43 : $linkId.hashCode());
        final Object $subjectId = this.getSubjectId();
        result = result * PRIME + ($subjectId == null ? 43 : $subjectId.hashCode());
        final Object $memberType = this.getMemberType();
        result = result * PRIME + ($memberType == null ? 43 : $memberType.hashCode());
        final Object $practitionerType = this.getPractitionerType();
        result = result * PRIME + ($practitionerType == null ? 43 : $practitionerType.hashCode());
        final Object $applyJob = this.getApplyJob();
        result = result * PRIME + ($applyJob == null ? 43 : $applyJob.hashCode());
        final Object $applyType = this.getApplyType();
        result = result * PRIME + ($applyType == null ? 43 : $applyType.hashCode());
        final Object $auditStatus = this.getAuditStatus();
        result = result * PRIME + ($auditStatus == null ? 43 : $auditStatus.hashCode());
        final Object $applyStatus = this.getApplyStatus();
        result = result * PRIME + ($applyStatus == null ? 43 : $applyStatus.hashCode());
        final Object $branchId = this.getBranchId();
        result = result * PRIME + ($branchId == null ? 43 : $branchId.hashCode());
        final Object $offerBranch = this.getOfferBranch();
        result = result * PRIME + ($offerBranch == null ? 43 : $offerBranch.hashCode());
        final Object $offerJob = this.getOfferJob();
        result = result * PRIME + ($offerJob == null ? 43 : $offerJob.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $opUser = this.getOpUser();
        result = result * PRIME + ($opUser == null ? 43 : $opUser.hashCode());
        final Object $opCompany = this.getOpCompany();
        result = result * PRIME + ($opCompany == null ? 43 : $opCompany.hashCode());
        final Object $shareUser = this.getShareUser();
        result = result * PRIME + ($shareUser == null ? 43 : $shareUser.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $offerSource = this.getOfferSource();
        result = result * PRIME + ($offerSource == null ? 43 : $offerSource.hashCode());
        final Object $memberCertId = this.getMemberCertId();
        result = result * PRIME + ($memberCertId == null ? 43 : $memberCertId.hashCode());
        final Object $practitionerFormId = this.getPractitionerFormId();
        result = result * PRIME + ($practitionerFormId == null ? 43 : $practitionerFormId.hashCode());
        final Object $formId = this.getFormId();
        result = result * PRIME + ($formId == null ? 43 : $formId.hashCode());
        final Object $payType = this.getPayType();
        result = result * PRIME + ($payType == null ? 43 : $payType.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $auditTime = this.getAuditTime();
        result = result * PRIME + ($auditTime == null ? 43 : $auditTime.hashCode());
        final Object $committees = this.getCommittees();
        result = result * PRIME + ($committees == null ? 43 : $committees.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $opUsername = this.getOpUsername();
        result = result * PRIME + ($opUsername == null ? 43 : $opUsername.hashCode());
        final Object $shareUsername = this.getShareUsername();
        result = result * PRIME + ($shareUsername == null ? 43 : $shareUsername.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $applySubject = this.getApplySubject();
        result = result * PRIME + ($applySubject == null ? 43 : $applySubject.hashCode());
        final Object $applyJobName = this.getApplyJobName();
        result = result * PRIME + ($applyJobName == null ? 43 : $applyJobName.hashCode());
        final Object $processUserBo = this.getProcessUserBo();
        result = result * PRIME + ($processUserBo == null ? 43 : $processUserBo.hashCode());
        final Object $submitName = this.getSubmitName();
        result = result * PRIME + ($submitName == null ? 43 : $submitName.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $applyBranchName = this.getApplyBranchName();
        result = result * PRIME + ($applyBranchName == null ? 43 : $applyBranchName.hashCode());
        final Object $payActualFee = this.getPayActualFee();
        result = result * PRIME + ($payActualFee == null ? 43 : $payActualFee.hashCode());
        final Object $payResult = this.getPayResult();
        result = result * PRIME + ($payResult == null ? 43 : $payResult.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyMemberApply(id=" + this.getId() + ", shId=" + this.getShId() + ", memberId=" + this.getMemberId() + ", linkId=" + this.getLinkId() + ", subjectId=" + this.getSubjectId() + ", memberType=" + this.getMemberType() + ", practitionerType=" + this.getPractitionerType() + ", applyJob=" + this.getApplyJob() + ", applyType=" + this.getApplyType() + ", auditTime=" + this.getAuditTime() + ", auditStatus=" + this.getAuditStatus() + ", applyStatus=" + this.getApplyStatus() + ", branchId=" + this.getBranchId() + ", offerBranch=" + this.getOfferBranch() + ", offerJob=" + this.getOfferJob() + ", committees=" + this.getCommittees() + ", reason=" + this.getReason() + ", payId=" + this.getPayId() + ", createTime=" + this.getCreateTime() + ", processId=" + this.getProcessId() + ", opUser=" + this.getOpUser() + ", opCompany=" + this.getOpCompany() + ", shareUser=" + this.getShareUser() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", opUsername=" + this.getOpUsername() + ", offerSource=" + this.getOfferSource() + ", shareUsername=" + this.getShareUsername() + ", mobile=" + this.getMobile() + ", applySubject=" + this.getApplySubject() + ", applyJobName=" + this.getApplyJobName() + ", memberCertId=" + this.getMemberCertId() + ", practitionerFormId=" + this.getPractitionerFormId() + ", formId=" + this.getFormId() + ", processUserBo=" + this.getProcessUserBo() + ", submitName=" + this.getSubmitName() + ", companyName=" + this.getCompanyName() + ", applyBranchName=" + this.getApplyBranchName() + ", payType=" + this.getPayType() + ", payActualFee=" + this.getPayActualFee() + ", payResult=" + this.getPayResult() + ", payStatus=" + this.getPayStatus() + ")";
    }
}
