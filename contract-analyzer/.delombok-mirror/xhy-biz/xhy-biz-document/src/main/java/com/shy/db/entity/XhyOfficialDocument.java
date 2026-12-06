package com.shy.db.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.io.Serializable;
import java.util.Date;

/**
 * 公文-发文主表。
 * <p>
 * 流程状态（当前环节/处理人/可否审批/退回原因）**不落本表**：一律由 {@code ProcessUserBo} 在查询时现算，
 * 与 OA 申请、项目申报记录同一范式（引擎的 START/END 节点不发进入事件，冗余列必然不同步）。
 */
@Table(name = "`xhy_official_document`")
public class XhyOfficialDocument implements Serializable {
    /**
     * 状态-草稿：仅拟稿人可见，可编辑/删除/提交
     */
    public static final int STATUS_DRAFT = 0;
    /**
     * 状态-签发中：已起流程，流程还活着（含被驳回回开始节点）
     */
    public static final int STATUS_ISSUING = 1;
    /**
     * 状态-已签发：流程通过（含管理员强制结束并通过）；是否盖过章另看 seal_pdf_url
     */
    public static final int STATUS_ISSUED = 2;
    /**
     * 状态-已拒绝：流程拒绝，终态，不可编辑/不可重提/不可删除
     */
    public static final int STATUS_REJECTED = 3;
    /**
     * 状态-盖章中（二期）：占位成功、爱签结果未回
     */
    public static final int STATUS_SEALING = 4;
    /**
     * 状态-盖章失败（二期）：可「重新盖章」
     */
    public static final int STATUS_SEAL_FAILED = 5;
    @Id
    @Column(name = "`id`")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "`sh_id`")
    private Integer shId;
    /**
     * 公文模板ID：草稿期可为 0（保存时选填），提交时由 submit 的 templateId 落定。
     */
    @Column(name = "`template_id`")
    private Long templateId;
    /**
     * 发文字号（完整串，草稿可编辑、提交后锁定）；删除草稿时改写为 {@code 原号#del{id}} 墓碑值。
     */
    @Column(name = "`doc_no`")
    private String docNo;
    @Column(name = "`title`")
    private String title;
    /**
     * 正文 COS 地址（.txt，HTML 原文含 {{变量}}）；读取走 ArticleContentUtil.getContent()。
     */
    @Column(name = "`content_url`")
    private String contentUrl;
    @Column(name = "`sign_org`")
    private String signOrg;
    /**
     * 成文日期：拟稿填，为空则签发时回填
     */
    @Column(name = "`sign_date`")
    private Date signDate;
    /**
     * 0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败（业务生命周期，与流程节点解耦）。
     */
    @Column(name = "`status`")
    private Integer status;
    /**
     * xhy_process.id；0 = 无流程（未提交或已撤回）
     */
    @Column(name = "`process_id`")
    private Long processId;
    @Column(name = "`issue_time`")
    private Date issueTime;
    /**
     * 定稿 PDF 的 COS 地址（后端出件时上传返回）
     */
    @Column(name = "`pdf_url`")
    private String pdfUrl;
    /**
     * 附件：带文件名的完整 COS 地址，逗号拼接（≤20 个）
     */
    @Column(name = "`attachment_urls`")
    private String attachmentUrls;
    /**
     * 盖章件 COS 地址：**非空即「盖过章」**，用来区分「已签发但模板没配章」。
     */
    @Column(name = "`seal_pdf_url`")
    private String sealPdfUrl;
    /**
     * 爱签合同号（回调按它定位；重盖覆盖）
     */
    @Column(name = "`asign_contract_no`")
    private String asignContractNo;
    /**
     * 盖章完成时间（成功才写；失败不动，保留上次成功时间）
     */
    @Column(name = "`seal_time`")
    private Date sealTime;
    /**
     * 最近一次盖章失败原因（中文结论 + 原始 code）
     */
    @Column(name = "`seal_fail_reason`")
    private String sealFailReason;
    /**
     * 拟稿人用户ID：取登录上下文，禁止入参
     */
    @Column(name = "`apply_user`")
    private Long applyUser;
    @Column(name = "`create_time`")
    private Date createTime;
    @Column(name = "`update_time`")
    private Date updateTime;
    @Column(name = "`deleted`")
    private Boolean deleted;
    private static final long serialVersionUID = 1L;

    public XhyOfficialDocument() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 公文模板ID：草稿期可为 0（保存时选填），提交时由 submit 的 templateId 落定。
     */
    public Long getTemplateId() {
        return this.templateId;
    }

    /**
     * 发文字号（完整串，草稿可编辑、提交后锁定）；删除草稿时改写为 {@code 原号#del{id}} 墓碑值。
     */
    public String getDocNo() {
        return this.docNo;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 正文 COS 地址（.txt，HTML 原文含 {{变量}}）；读取走 ArticleContentUtil.getContent()。
     */
    public String getContentUrl() {
        return this.contentUrl;
    }

    public String getSignOrg() {
        return this.signOrg;
    }

    /**
     * 成文日期：拟稿填，为空则签发时回填
     */
    public Date getSignDate() {
        return this.signDate;
    }

    /**
     * 0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败（业务生命周期，与流程节点解耦）。
     */
    public Integer getStatus() {
        return this.status;
    }

    /**
     * xhy_process.id；0 = 无流程（未提交或已撤回）
     */
    public Long getProcessId() {
        return this.processId;
    }

    public Date getIssueTime() {
        return this.issueTime;
    }

    /**
     * 定稿 PDF 的 COS 地址（后端出件时上传返回）
     */
    public String getPdfUrl() {
        return this.pdfUrl;
    }

    /**
     * 附件：带文件名的完整 COS 地址，逗号拼接（≤20 个）
     */
    public String getAttachmentUrls() {
        return this.attachmentUrls;
    }

    /**
     * 盖章件 COS 地址：**非空即「盖过章」**，用来区分「已签发但模板没配章」。
     */
    public String getSealPdfUrl() {
        return this.sealPdfUrl;
    }

    /**
     * 爱签合同号（回调按它定位；重盖覆盖）
     */
    public String getAsignContractNo() {
        return this.asignContractNo;
    }

    /**
     * 盖章完成时间（成功才写；失败不动，保留上次成功时间）
     */
    public Date getSealTime() {
        return this.sealTime;
    }

    /**
     * 最近一次盖章失败原因（中文结论 + 原始 code）
     */
    public String getSealFailReason() {
        return this.sealFailReason;
    }

    /**
     * 拟稿人用户ID：取登录上下文，禁止入参
     */
    public Long getApplyUser() {
        return this.applyUser;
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

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 公文模板ID：草稿期可为 0（保存时选填），提交时由 submit 的 templateId 落定。
     */
    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 发文字号（完整串，草稿可编辑、提交后锁定）；删除草稿时改写为 {@code 原号#del{id}} 墓碑值。
     */
    public void setDocNo(final String docNo) {
        this.docNo = docNo;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 正文 COS 地址（.txt，HTML 原文含 {{变量}}）；读取走 ArticleContentUtil.getContent()。
     */
    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setSignOrg(final String signOrg) {
        this.signOrg = signOrg;
    }

    /**
     * 成文日期：拟稿填，为空则签发时回填
     */
    public void setSignDate(final Date signDate) {
        this.signDate = signDate;
    }

    /**
     * 0草稿 1签发中 2已签发 3已拒绝 4盖章中 5盖章失败（业务生命周期，与流程节点解耦）。
     */
    public void setStatus(final Integer status) {
        this.status = status;
    }

    /**
     * xhy_process.id；0 = 无流程（未提交或已撤回）
     */
    public void setProcessId(final Long processId) {
        this.processId = processId;
    }

    public void setIssueTime(final Date issueTime) {
        this.issueTime = issueTime;
    }

    /**
     * 定稿 PDF 的 COS 地址（后端出件时上传返回）
     */
    public void setPdfUrl(final String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    /**
     * 附件：带文件名的完整 COS 地址，逗号拼接（≤20 个）
     */
    public void setAttachmentUrls(final String attachmentUrls) {
        this.attachmentUrls = attachmentUrls;
    }

    /**
     * 盖章件 COS 地址：**非空即「盖过章」**，用来区分「已签发但模板没配章」。
     */
    public void setSealPdfUrl(final String sealPdfUrl) {
        this.sealPdfUrl = sealPdfUrl;
    }

    /**
     * 爱签合同号（回调按它定位；重盖覆盖）
     */
    public void setAsignContractNo(final String asignContractNo) {
        this.asignContractNo = asignContractNo;
    }

    /**
     * 盖章完成时间（成功才写；失败不动，保留上次成功时间）
     */
    public void setSealTime(final Date sealTime) {
        this.sealTime = sealTime;
    }

    /**
     * 最近一次盖章失败原因（中文结论 + 原始 code）
     */
    public void setSealFailReason(final String sealFailReason) {
        this.sealFailReason = sealFailReason;
    }

    /**
     * 拟稿人用户ID：取登录上下文，禁止入参
     */
    public void setApplyUser(final Long applyUser) {
        this.applyUser = applyUser;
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

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyOfficialDocument)) return false;
        final XhyOfficialDocument other = (XhyOfficialDocument) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$status = this.getStatus();
        final Object other$status = other.getStatus();
        if (this$status == null ? other$status != null : !this$status.equals(other$status)) return false;
        final Object this$processId = this.getProcessId();
        final Object other$processId = other.getProcessId();
        if (this$processId == null ? other$processId != null : !this$processId.equals(other$processId)) return false;
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$deleted = this.getDeleted();
        final Object other$deleted = other.getDeleted();
        if (this$deleted == null ? other$deleted != null : !this$deleted.equals(other$deleted)) return false;
        final Object this$docNo = this.getDocNo();
        final Object other$docNo = other.getDocNo();
        if (this$docNo == null ? other$docNo != null : !this$docNo.equals(other$docNo)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$contentUrl = this.getContentUrl();
        final Object other$contentUrl = other.getContentUrl();
        if (this$contentUrl == null ? other$contentUrl != null : !this$contentUrl.equals(other$contentUrl)) return false;
        final Object this$signOrg = this.getSignOrg();
        final Object other$signOrg = other.getSignOrg();
        if (this$signOrg == null ? other$signOrg != null : !this$signOrg.equals(other$signOrg)) return false;
        final Object this$signDate = this.getSignDate();
        final Object other$signDate = other.getSignDate();
        if (this$signDate == null ? other$signDate != null : !this$signDate.equals(other$signDate)) return false;
        final Object this$issueTime = this.getIssueTime();
        final Object other$issueTime = other.getIssueTime();
        if (this$issueTime == null ? other$issueTime != null : !this$issueTime.equals(other$issueTime)) return false;
        final Object this$pdfUrl = this.getPdfUrl();
        final Object other$pdfUrl = other.getPdfUrl();
        if (this$pdfUrl == null ? other$pdfUrl != null : !this$pdfUrl.equals(other$pdfUrl)) return false;
        final Object this$attachmentUrls = this.getAttachmentUrls();
        final Object other$attachmentUrls = other.getAttachmentUrls();
        if (this$attachmentUrls == null ? other$attachmentUrls != null : !this$attachmentUrls.equals(other$attachmentUrls)) return false;
        final Object this$sealPdfUrl = this.getSealPdfUrl();
        final Object other$sealPdfUrl = other.getSealPdfUrl();
        if (this$sealPdfUrl == null ? other$sealPdfUrl != null : !this$sealPdfUrl.equals(other$sealPdfUrl)) return false;
        final Object this$asignContractNo = this.getAsignContractNo();
        final Object other$asignContractNo = other.getAsignContractNo();
        if (this$asignContractNo == null ? other$asignContractNo != null : !this$asignContractNo.equals(other$asignContractNo)) return false;
        final Object this$sealTime = this.getSealTime();
        final Object other$sealTime = other.getSealTime();
        if (this$sealTime == null ? other$sealTime != null : !this$sealTime.equals(other$sealTime)) return false;
        final Object this$sealFailReason = this.getSealFailReason();
        final Object other$sealFailReason = other.getSealFailReason();
        if (this$sealFailReason == null ? other$sealFailReason != null : !this$sealFailReason.equals(other$sealFailReason)) return false;
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyOfficialDocument;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $status = this.getStatus();
        result = result * PRIME + ($status == null ? 43 : $status.hashCode());
        final Object $processId = this.getProcessId();
        result = result * PRIME + ($processId == null ? 43 : $processId.hashCode());
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $deleted = this.getDeleted();
        result = result * PRIME + ($deleted == null ? 43 : $deleted.hashCode());
        final Object $docNo = this.getDocNo();
        result = result * PRIME + ($docNo == null ? 43 : $docNo.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $signOrg = this.getSignOrg();
        result = result * PRIME + ($signOrg == null ? 43 : $signOrg.hashCode());
        final Object $signDate = this.getSignDate();
        result = result * PRIME + ($signDate == null ? 43 : $signDate.hashCode());
        final Object $issueTime = this.getIssueTime();
        result = result * PRIME + ($issueTime == null ? 43 : $issueTime.hashCode());
        final Object $pdfUrl = this.getPdfUrl();
        result = result * PRIME + ($pdfUrl == null ? 43 : $pdfUrl.hashCode());
        final Object $attachmentUrls = this.getAttachmentUrls();
        result = result * PRIME + ($attachmentUrls == null ? 43 : $attachmentUrls.hashCode());
        final Object $sealPdfUrl = this.getSealPdfUrl();
        result = result * PRIME + ($sealPdfUrl == null ? 43 : $sealPdfUrl.hashCode());
        final Object $asignContractNo = this.getAsignContractNo();
        result = result * PRIME + ($asignContractNo == null ? 43 : $asignContractNo.hashCode());
        final Object $sealTime = this.getSealTime();
        result = result * PRIME + ($sealTime == null ? 43 : $sealTime.hashCode());
        final Object $sealFailReason = this.getSealFailReason();
        result = result * PRIME + ($sealFailReason == null ? 43 : $sealFailReason.hashCode());
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyOfficialDocument(id=" + this.getId() + ", shId=" + this.getShId() + ", templateId=" + this.getTemplateId() + ", docNo=" + this.getDocNo() + ", title=" + this.getTitle() + ", contentUrl=" + this.getContentUrl() + ", signOrg=" + this.getSignOrg() + ", signDate=" + this.getSignDate() + ", status=" + this.getStatus() + ", processId=" + this.getProcessId() + ", issueTime=" + this.getIssueTime() + ", pdfUrl=" + this.getPdfUrl() + ", attachmentUrls=" + this.getAttachmentUrls() + ", sealPdfUrl=" + this.getSealPdfUrl() + ", asignContractNo=" + this.getAsignContractNo() + ", sealTime=" + this.getSealTime() + ", sealFailReason=" + this.getSealFailReason() + ", applyUser=" + this.getApplyUser() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", deleted=" + this.getDeleted() + ")";
    }
}
