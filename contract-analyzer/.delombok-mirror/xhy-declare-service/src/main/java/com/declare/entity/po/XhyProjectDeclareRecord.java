package com.declare.entity.po;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.shy.common.enums.DeclareRecordStageStatusEnum;
import com.shy.common.util.Valid;
import lombok.Getter;
import lombok.Setter;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 项目申报记录表
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@TableName("xhy_project_declare_record")
public class XhyProjectDeclareRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    private Long id;
    private Integer shId;
    /**
     * 项目申报id
     */
    private Long declarationId;
    /**
     * 提交人userId
     */
    private Long userId;
    /**
     * 提交人memberId
     */
    private Long memberId;
    /**
     * 提交人companyId
     */
    private Long companyId;
    /**
     * 评审编号
     */
    private String recordNo;
    /**
     * 项目类型
     */
    private String projectType;
    /**
     * 项目类型ID
     */
    @NotNull(message = "项目类型不能为空!")
    private Long projectTypeId;
    /**
     * 全局评审结果
     */
    private Long resultTypeId;
    /**
     * 申请表格
     */
    private String applyDoc;
    /**
     * 评审编号
     */
    private String reviewNo;
    /**
     * 申报主体类型  1 单位 2 个人
     */
    private Integer declarationSubject;
    /**
     * 项目名称
     */
    private String projectName;
    /**
     * 申报主体
     */
    private String declarer;
    /**
     * 申报人联系方式
     */
    private String declarerMobile;
    /**
     * 申报联系人
     */
    private String contactName;
    /**
     * 申报联系方式
     */
    private String contactMobile;
    /**
     * 提交人
     */
    private String submitUsername;
    /**
     * 提交人联系方式
     */
    private String submitMobile;
    /**
     * 申报人职务
     */
    private String jobName;
    /**
     * 申报状态。终态直接存 DB，中间态由流程引擎实时推导（见 {@link DeclareRecordStageStatusEnum}）。
     *
     * <h3>终态（DB 中实际存储的值）</h3>
     * <ul>
     *   <li>{@code  2} 已通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onApproved()} 写入</li>
     *   <li>{@code -3} 评审未通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onRejected()} 写入</li>
     *   <li>{@code -2} 拒绝申报 — 材料审核阶段管理员点"拒绝申报"，{@code processClient.stop()} 后写入</li>
     *   <li>{@code -5} 评审终止 — 秘书处 {@code finish()} 或子申报关联主申报时写入</li>
     *   <li>{@code -4} 用户撤回 — {@code revoke()} → {@code processClient.processRollback()} 后写入</li>
     * </ul>
     * <h3>中间态（不在 DB 存储，运行时从流程信息推导）</h3>
     * <ul>
     *   <li>{@code -99} 草稿 — {@code processId IS NULL}</li>
     *   <li>{@code -1} 驳回重填 — 流程在 START 节点且非撤回状态</li>
     *   <li>{@code  0} 待审核 — 流程 AUDITING 且未通过材料审核</li>
     *   <li>{@code  1} 审核中 — 流程 AUDITING 且已通过材料审核</li>
     * </ul>
     *
     * @see DeclareRecordStageStatusEnum
     */
    private Integer status;
    /**
     * 审核单位
     */
    private Long auditCompany;
    /**
     * 驳回原因
     */
    private String rejectReason;
    /**
     * 材料审核有问题字段标记（JSON 数组）
     */
    private String rejectFieldMarks;
    /**
     * 评审意见
     */
    private String reviewOpinion;
    /**
     * 支付状态： 0 未支付  1已支付
     */
    private Integer payStatus;
    private Integer payId;
    /**
     * 流程实例ID
     */
    private Long processId;
    /**
     * 申报时间
     */
    private Date declareTime;
    private Date createTime;
    private Date updateTime;
    @TableLogic
    private Boolean deleted;
    /**
     * 关联的主申报记录id
     */
    private Long refId;
    /**
     * 已颁发会员证书 id（zp_member_cert.id），0 表示未颁发
     */
    private Long mcId;
    /**
     * 差额选举综合评审执行流程淘汰标识
     */
    private Boolean flowEliminated;

    public XhyProjectDeclareRecord() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 项目申报id
     */
    public Long getDeclarationId() {
        return this.declarationId;
    }

    /**
     * 提交人userId
     */
    public Long getUserId() {
        return this.userId;
    }

    /**
     * 提交人memberId
     */
    public Long getMemberId() {
        return this.memberId;
    }

    /**
     * 提交人companyId
     */
    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 评审编号
     */
    public String getRecordNo() {
        return this.recordNo;
    }

    /**
     * 项目类型
     */
    public String getProjectType() {
        return this.projectType;
    }

    /**
     * 项目类型ID
     */
    public Long getProjectTypeId() {
        return this.projectTypeId;
    }

    /**
     * 全局评审结果
     */
    public Long getResultTypeId() {
        return this.resultTypeId;
    }

    /**
     * 申请表格
     */
    public String getApplyDoc() {
        return this.applyDoc;
    }

    /**
     * 评审编号
     */
    public String getReviewNo() {
        return this.reviewNo;
    }

    /**
     * 申报主体类型  1 单位 2 个人
     */
    public Integer getDeclarationSubject() {
        return this.declarationSubject;
    }

    /**
     * 项目名称
     */
    public String getProjectName() {
        return this.projectName;
    }

    /**
     * 申报主体
     */
    public String getDeclarer() {
        return this.declarer;
    }

    /**
     * 申报人联系方式
     */
    public String getDeclarerMobile() {
        return this.declarerMobile;
    }

    /**
     * 申报联系人
     */
    public String getContactName() {
        return this.contactName;
    }

    /**
     * 申报联系方式
     */
    public String getContactMobile() {
        return this.contactMobile;
    }

    /**
     * 提交人
     */
    public String getSubmitUsername() {
        return this.submitUsername;
    }

    /**
     * 提交人联系方式
     */
    public String getSubmitMobile() {
        return this.submitMobile;
    }

    /**
     * 申报人职务
     */
    public String getJobName() {
        return this.jobName;
    }

    /**
     * 申报状态。终态直接存 DB，中间态由流程引擎实时推导（见 {@link DeclareRecordStageStatusEnum}）。
     *
     * <h3>终态（DB 中实际存储的值）</h3>
     * <ul>
     *   <li>{@code  2} 已通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onApproved()} 写入</li>
     *   <li>{@code -3} 评审未通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onRejected()} 写入</li>
     *   <li>{@code -2} 拒绝申报 — 材料审核阶段管理员点"拒绝申报"，{@code processClient.stop()} 后写入</li>
     *   <li>{@code -5} 评审终止 — 秘书处 {@code finish()} 或子申报关联主申报时写入</li>
     *   <li>{@code -4} 用户撤回 — {@code revoke()} → {@code processClient.processRollback()} 后写入</li>
     * </ul>
     * <h3>中间态（不在 DB 存储，运行时从流程信息推导）</h3>
     * <ul>
     *   <li>{@code -99} 草稿 — {@code processId IS NULL}</li>
     *   <li>{@code -1} 驳回重填 — 流程在 START 节点且非撤回状态</li>
     *   <li>{@code  0} 待审核 — 流程 AUDITING 且未通过材料审核</li>
     *   <li>{@code  1} 审核中 — 流程 AUDITING 且已通过材料审核</li>
     * </ul>
     *
     * @see DeclareRecordStageStatusEnum
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * 审核单位
     */
    public Long getAuditCompany() {
        return this.auditCompany;
    }

    /**
     * 驳回原因
     */
    public String getRejectReason() {
        return this.rejectReason;
    }

    /**
     * 材料审核有问题字段标记（JSON 数组）
     */
    public String getRejectFieldMarks() {
        return this.rejectFieldMarks;
    }

    /**
     * 评审意见
     */
    public String getReviewOpinion() {
        return this.reviewOpinion;
    }

    /**
     * 支付状态： 0 未支付  1已支付
     */
    public Integer getPayStatus() {
        return this.payStatus;
    }

    public Integer getPayId() {
        return this.payId;
    }

    /**
     * 流程实例ID
     */
    public Long getProcessId() {
        return this.processId;
    }

    /**
     * 申报时间
     */
    public Date getDeclareTime() {
        return this.declareTime;
    }

    public Date getCreateTime() {
        return this.createTime;
    }

    public Date getUpdateTime() {
        return this.updateTime;
    }

    public Boolean getDeleted() {
        return this.deleted;
    }

    /**
     * 关联的主申报记录id
     */
    public Long getRefId() {
        return this.refId;
    }

    /**
     * 已颁发会员证书 id（zp_member_cert.id），0 表示未颁发
     */
    public Long getMcId() {
        return this.mcId;
    }

    /**
     * 差额选举综合评审执行流程淘汰标识
     */
    public Boolean getFlowEliminated() {
        return this.flowEliminated;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 项目申报id
     */
    public void setDeclarationId(final Long declarationId) {
        this.declarationId = declarationId;
    }

    /**
     * 提交人userId
     */
    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    /**
     * 提交人memberId
     */
    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    /**
     * 提交人companyId
     */
    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 评审编号
     */
    public void setRecordNo(final String recordNo) {
        this.recordNo = recordNo;
    }

    /**
     * 项目类型
     */
    public void setProjectType(final String projectType) {
        this.projectType = projectType;
    }

    /**
     * 项目类型ID
     */
    public void setProjectTypeId(final Long projectTypeId) {
        this.projectTypeId = projectTypeId;
    }

    /**
     * 全局评审结果
     */
    public void setResultTypeId(final Long resultTypeId) {
        this.resultTypeId = resultTypeId;
    }

    /**
     * 申请表格
     */
    public void setApplyDoc(final String applyDoc) {
        this.applyDoc = applyDoc;
    }

    /**
     * 评审编号
     */
    public void setReviewNo(final String reviewNo) {
        this.reviewNo = reviewNo;
    }

    /**
     * 申报主体类型  1 单位 2 个人
     */
    public void setDeclarationSubject(final Integer declarationSubject) {
        this.declarationSubject = declarationSubject;
    }

    /**
     * 项目名称
     */
    public void setProjectName(final String projectName) {
        this.projectName = projectName;
    }

    /**
     * 申报主体
     */
    public void setDeclarer(final String declarer) {
        this.declarer = declarer;
    }

    /**
     * 申报人联系方式
     */
    public void setDeclarerMobile(final String declarerMobile) {
        this.declarerMobile = declarerMobile;
    }

    /**
     * 申报联系人
     */
    public void setContactName(final String contactName) {
        this.contactName = contactName;
    }

    /**
     * 申报联系方式
     */
    public void setContactMobile(final String contactMobile) {
        this.contactMobile = contactMobile;
    }

    /**
     * 提交人
     */
    public void setSubmitUsername(final String submitUsername) {
        this.submitUsername = submitUsername;
    }

    /**
     * 提交人联系方式
     */
    public void setSubmitMobile(final String submitMobile) {
        this.submitMobile = submitMobile;
    }

    /**
     * 申报人职务
     */
    public void setJobName(final String jobName) {
        this.jobName = jobName;
    }

    /**
     * 申报状态。终态直接存 DB，中间态由流程引擎实时推导（见 {@link DeclareRecordStageStatusEnum}）。
     *
     * <h3>终态（DB 中实际存储的值）</h3>
     * <ul>
     *   <li>{@code  2} 已通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onApproved()} 写入</li>
     *   <li>{@code -3} 评审未通过 — 流程到达 END 节点时 {@code ProjectDeclareProcessCallback#onRejected()} 写入</li>
     *   <li>{@code -2} 拒绝申报 — 材料审核阶段管理员点"拒绝申报"，{@code processClient.stop()} 后写入</li>
     *   <li>{@code -5} 评审终止 — 秘书处 {@code finish()} 或子申报关联主申报时写入</li>
     *   <li>{@code -4} 用户撤回 — {@code revoke()} → {@code processClient.processRollback()} 后写入</li>
     * </ul>
     * <h3>中间态（不在 DB 存储，运行时从流程信息推导）</h3>
     * <ul>
     *   <li>{@code -99} 草稿 — {@code processId IS NULL}</li>
     *   <li>{@code -1} 驳回重填 — 流程在 START 节点且非撤回状态</li>
     *   <li>{@code  0} 待审核 — 流程 AUDITING 且未通过材料审核</li>
     *   <li>{@code  1} 审核中 — 流程 AUDITING 且已通过材料审核</li>
     * </ul>
     *
     * @see DeclareRecordStageStatusEnum
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * 审核单位
     */
    public void setAuditCompany(final Long auditCompany) {
        this.auditCompany = auditCompany;
    }

    /**
     * 驳回原因
     */
    public void setRejectReason(final String rejectReason) {
        this.rejectReason = rejectReason;
    }

    /**
     * 材料审核有问题字段标记（JSON 数组）
     */
    public void setRejectFieldMarks(final String rejectFieldMarks) {
        this.rejectFieldMarks = rejectFieldMarks;
    }

    /**
     * 评审意见
     */
    public void setReviewOpinion(final String reviewOpinion) {
        this.reviewOpinion = reviewOpinion;
    }

    /**
     * 支付状态： 0 未支付  1已支付
     */
    public void setPayStatus(final Integer payStatus) {
        this.payStatus = payStatus;
    }

    public void setPayId(final Integer payId) {
        this.payId = payId;
    }

    /**
     * 流程实例ID
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    /**
     * 申报时间
     */
    public void setDeclareTime(final Date declareTime) {
        this.declareTime = declareTime;
    }

    public void setCreateTime(final Date createTime) {
        this.createTime = createTime;
    }

    public void setUpdateTime(final Date updateTime) {
        this.updateTime = updateTime;
    }

    public void setDeleted(final Boolean deleted) {
        this.deleted = deleted;
    }

    /**
     * 关联的主申报记录id
     */
    public void setRefId(final Long refId) {
        this.refId = refId;
    }

    /**
     * 已颁发会员证书 id（zp_member_cert.id），0 表示未颁发
     */
    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    /**
     * 差额选举综合评审执行流程淘汰标识
     */
    public void setFlowEliminated(final Boolean flowEliminated) {
        this.flowEliminated = flowEliminated;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyProjectDeclareRecord)) return false;
        final XhyProjectDeclareRecord other = (XhyProjectDeclareRecord) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$declarationId = this.getDeclarationId();
        final Object other$declarationId = other.getDeclarationId();
        if (this$declarationId == null ? other$declarationId != null : !this$declarationId.equals(other$declarationId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$projectTypeId = this.getProjectTypeId();
        final Object other$projectTypeId = other.getProjectTypeId();
        if (this$projectTypeId == null ? other$projectTypeId != null : !this$projectTypeId.equals(other$projectTypeId)) return false;
        final Object this$resultTypeId = this.getResultTypeId();
        final Object other$resultTypeId = other.getResultTypeId();
        if (this$resultTypeId == null ? other$resultTypeId != null : !this$resultTypeId.equals(other$resultTypeId)) return false;
        final Object this$declarationSubject = this.getDeclarationSubject();
        final Object other$declarationSubject = other.getDeclarationSubject();
        if (this$declarationSubject == null ? other$declarationSubject != null : !this$declarationSubject.equals(other$declarationSubject)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$auditCompany = this.getAuditCompany();
        final Object other$auditCompany = other.getAuditCompany();
        if (this$auditCompany == null ? other$auditCompany != null : !this$auditCompany.equals(other$auditCompany)) return false;
        final Object this$payStatus = this.getPayStatus();
        final Object other$payStatus = other.getPayStatus();
        if (this$payStatus == null ? other$payStatus != null : !this$payStatus.equals(other$payStatus)) return false;
        final Object this$payId = this.getPayId();
        final Object other$payId = other.getPayId();
        if (this$payId == null ? other$payId != null : !this$payId.equals(other$payId)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$refId = this.getRefId();
        final Object other$refId = other.getRefId();
        if (this$refId == null ? other$refId != null : !this$refId.equals(other$refId)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$flowEliminated = this.getFlowEliminated();
        final Object other$flowEliminated = other.getFlowEliminated();
        if (this$flowEliminated == null ? other$flowEliminated != null : !this$flowEliminated.equals(other$flowEliminated)) return false;
        final Object this$recordNo = this.getRecordNo();
        final Object other$recordNo = other.getRecordNo();
        if (this$recordNo == null ? other$recordNo != null : !this$recordNo.equals(other$recordNo)) return false;
        final Object this$projectType = this.getProjectType();
        final Object other$projectType = other.getProjectType();
        if (this$projectType == null ? other$projectType != null : !this$projectType.equals(other$projectType)) return false;
        final Object this$applyDoc = this.getApplyDoc();
        final Object other$applyDoc = other.getApplyDoc();
        if (this$applyDoc == null ? other$applyDoc != null : !this$applyDoc.equals(other$applyDoc)) return false;
        final Object this$reviewNo = this.getReviewNo();
        final Object other$reviewNo = other.getReviewNo();
        if (this$reviewNo == null ? other$reviewNo != null : !this$reviewNo.equals(other$reviewNo)) return false;
        final Object this$projectName = this.getProjectName();
        final Object other$projectName = other.getProjectName();
        if (this$projectName == null ? other$projectName != null : !this$projectName.equals(other$projectName)) return false;
        final Object this$declarer = this.getDeclarer();
        final Object other$declarer = other.getDeclarer();
        if (this$declarer == null ? other$declarer != null : !this$declarer.equals(other$declarer)) return false;
        final Object this$declarerMobile = this.getDeclarerMobile();
        final Object other$declarerMobile = other.getDeclarerMobile();
        if (this$declarerMobile == null ? other$declarerMobile != null : !this$declarerMobile.equals(other$declarerMobile)) return false;
        final Object this$contactName = this.getContactName();
        final Object other$contactName = other.getContactName();
        if (this$contactName == null ? other$contactName != null : !this$contactName.equals(other$contactName)) return false;
        final Object this$contactMobile = this.getContactMobile();
        final Object other$contactMobile = other.getContactMobile();
        if (this$contactMobile == null ? other$contactMobile != null : !this$contactMobile.equals(other$contactMobile)) return false;
        final Object this$submitUsername = this.getSubmitUsername();
        final Object other$submitUsername = other.getSubmitUsername();
        if (this$submitUsername == null ? other$submitUsername != null : !this$submitUsername.equals(other$submitUsername)) return false;
        final Object this$submitMobile = this.getSubmitMobile();
        final Object other$submitMobile = other.getSubmitMobile();
        if (this$submitMobile == null ? other$submitMobile != null : !this$submitMobile.equals(other$submitMobile)) return false;
        final Object this$jobName = this.getJobName();
        final Object other$jobName = other.getJobName();
        if (this$jobName == null ? other$jobName != null : !this$jobName.equals(other$jobName)) return false;
        final Object this$rejectReason = this.getRejectReason();
        final Object other$rejectReason = other.getRejectReason();
        if (this$rejectReason == null ? other$rejectReason != null : !this$rejectReason.equals(other$rejectReason)) return false;
        final Object this$rejectFieldMarks = this.getRejectFieldMarks();
        final Object other$rejectFieldMarks = other.getRejectFieldMarks();
        if (this$rejectFieldMarks == null ? other$rejectFieldMarks != null : !this$rejectFieldMarks.equals(other$rejectFieldMarks)) return false;
        final Object this$reviewOpinion = this.getReviewOpinion();
        final Object other$reviewOpinion = other.getReviewOpinion();
        if (this$reviewOpinion == null ? other$reviewOpinion != null : !this$reviewOpinion.equals(other$reviewOpinion)) return false;
        final Object this$declareTime = this.getDeclareTime();
        final Object other$declareTime = other.getDeclareTime();
        if (this$declareTime == null ? other$declareTime != null : !this$declareTime.equals(other$declareTime)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyProjectDeclareRecord;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $declarationId = this.getDeclarationId();
        result = result * PRIME + ($declarationId == null ? 43 : $declarationId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $projectTypeId = this.getProjectTypeId();
        result = result * PRIME + ($projectTypeId == null ? 43 : $projectTypeId.hashCode());
        final Object $resultTypeId = this.getResultTypeId();
        result = result * PRIME + ($resultTypeId == null ? 43 : $resultTypeId.hashCode());
        final Object $declarationSubject = this.getDeclarationSubject();
        result = result * PRIME + ($declarationSubject == null ? 43 : $declarationSubject.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $auditCompany = this.getAuditCompany();
        result = result * PRIME + ($auditCompany == null ? 43 : $auditCompany.hashCode());
        final Object $payStatus = this.getPayStatus();
        result = result * PRIME + ($payStatus == null ? 43 : $payStatus.hashCode());
        final Object $payId = this.getPayId();
        result = result * PRIME + ($payId == null ? 43 : $payId.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $refId = this.getRefId();
        result = result * PRIME + ($refId == null ? 43 : $refId.hashCode());
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $flowEliminated = this.getFlowEliminated();
        result = result * PRIME + ($flowEliminated == null ? 43 : $flowEliminated.hashCode());
        final Object $recordNo = this.getRecordNo();
        result = result * PRIME + ($recordNo == null ? 43 : $recordNo.hashCode());
        final Object $projectType = this.getProjectType();
        result = result * PRIME + ($projectType == null ? 43 : $projectType.hashCode());
        final Object $applyDoc = this.getApplyDoc();
        result = result * PRIME + ($applyDoc == null ? 43 : $applyDoc.hashCode());
        final Object $reviewNo = this.getReviewNo();
        result = result * PRIME + ($reviewNo == null ? 43 : $reviewNo.hashCode());
        final Object $projectName = this.getProjectName();
        result = result * PRIME + ($projectName == null ? 43 : $projectName.hashCode());
        final Object $declarer = this.getDeclarer();
        result = result * PRIME + ($declarer == null ? 43 : $declarer.hashCode());
        final Object $declarerMobile = this.getDeclarerMobile();
        result = result * PRIME + ($declarerMobile == null ? 43 : $declarerMobile.hashCode());
        final Object $contactName = this.getContactName();
        result = result * PRIME + ($contactName == null ? 43 : $contactName.hashCode());
        final Object $contactMobile = this.getContactMobile();
        result = result * PRIME + ($contactMobile == null ? 43 : $contactMobile.hashCode());
        final Object $submitUsername = this.getSubmitUsername();
        result = result * PRIME + ($submitUsername == null ? 43 : $submitUsername.hashCode());
        final Object $submitMobile = this.getSubmitMobile();
        result = result * PRIME + ($submitMobile == null ? 43 : $submitMobile.hashCode());
        final Object $jobName = this.getJobName();
        result = result * PRIME + ($jobName == null ? 43 : $jobName.hashCode());
        final Object $rejectReason = this.getRejectReason();
        result = result * PRIME + ($rejectReason == null ? 43 : $rejectReason.hashCode());
        final Object $rejectFieldMarks = this.getRejectFieldMarks();
        result = result * PRIME + ($rejectFieldMarks == null ? 43 : $rejectFieldMarks.hashCode());
        final Object $reviewOpinion = this.getReviewOpinion();
        result = result * PRIME + ($reviewOpinion == null ? 43 : $reviewOpinion.hashCode());
        final Object $declareTime = this.getDeclareTime();
        result = result * PRIME + ($declareTime == null ? 43 : $declareTime.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyProjectDeclareRecord(id=" + this.getId() + ", shId=" + this.getShId() + ", declarationId=" + this.getDeclarationId() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", companyId=" + this.getCompanyId() + ", recordNo=" + this.getRecordNo() + ", projectType=" + this.getProjectType() + ", projectTypeId=" + this.getProjectTypeId() + ", resultTypeId=" + this.getResultTypeId() + ", applyDoc=" + this.getApplyDoc() + ", reviewNo=" + this.getReviewNo() + ", declarationSubject=" + this.getDeclarationSubject() + ", projectName=" + this.getProjectName() + ", declarer=" + this.getDeclarer() + ", declarerMobile=" + this.getDeclarerMobile() + ", contactName=" + this.getContactName() + ", contactMobile=" + this.getContactMobile() + ", submitUsername=" + this.getSubmitUsername() + ", submitMobile=" + this.getSubmitMobile() + ", jobName=" + this.getJobName() + ", status=" + this.getStatus() + ", auditCompany=" + this.getAuditCompany() + ", rejectReason=" + this.getRejectReason() + ", rejectFieldMarks=" + this.getRejectFieldMarks() + ", reviewOpinion=" + this.getReviewOpinion() + ", payStatus=" + this.getPayStatus() + ", payId=" + this.getPayId() + ", processId=" + this.getProcessId() + ", declareTime=" + this.getDeclareTime() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ", refId=" + this.getRefId() + ", mcId=" + this.getMcId() + ", flowEliminated=" + this.getFlowEliminated() + ")";
    }
}
