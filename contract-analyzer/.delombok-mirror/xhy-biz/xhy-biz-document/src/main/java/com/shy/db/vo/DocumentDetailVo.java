package com.shy.db.vo;

import com.shy.common.bo.ProcessUserInfoBo;
import com.shy.db.bo.DocumentAttachmentBo;
import java.util.Date;
import java.util.List;

/**
 * 公文详情（接口 2 出参）。
 * <p>
 * 表单区是固定字段、直接读本 VO，不做 OA 那套动态表单渲染；
 * 流程相关的「能否审批/撤回/重提」一律由父类的 {@code processUserBo} 提供，本类不重算。
 */
public class DocumentDetailVo extends ProcessUserInfoBo {
    private Long id;
    private Integer shId;
    /**
     * 公文模板ID（0 = 草稿从未选过）
     */
    private Long templateId;
    private String docNo;
    private String title;
    /**
     * 正文 COS 地址（编辑器回显与重新保存都用它）
     */
    private String contentUrl;
    private String signOrg;
    private Date signDate;
    private Integer status;
    private Date issueTime;
    private String pdfUrl;
    private String attachmentUrls;
    /**
     * 拟稿人用户ID：前端据此判断「编辑/撤回/重新提交」是否显示（与 processUserBo 取交）
     */
    private Long applyUser;
    private Date createTime;
    private Date updateTime;
    /**
     * 正文 HTML 原文（含 {{变量}}，供 docEdit 回显）
     */
    private String content;
    /**
     * 附件解析结果
     */
    private List<DocumentAttachmentBo> attachments;
    /**
     * 与接口 7 同口径的渲染结果（已清洗、变量已替换）。
     * 模板未选或模板已软删时为 null（不报错），前端显示「未选择模板，无法预览」。
     */
    private String previewHtml;
    /**
     * 盖章件地址（二期）：非空即「盖过章」
     */
    private String sealPdfUrl;
    private String asignContractNo;
    private Date sealTime;
    private String sealFailReason;
    /**
     * 模板指定的印章名称（实时查爱签，查失败留空不报错）
     */
    private String sealName;
    /**
     * 公文模板是否配置了印章（= asign_seal_id 非空）
     */
    private Boolean sealConfigured;
    /**
     * 可发起盖章：status=2 且未盖过章且模板配了章
     */
    private Boolean canSealSubmit;
    /**
     * 可重新盖章：status=2 且已盖过章（或上次失败）且模板配了章
     */
    private Boolean canSealRetry;

    public DocumentDetailVo() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    /**
     * 公文模板ID（0 = 草稿从未选过）
     */
    public Long getTemplateId() {
        return this.templateId;
    }

    public String getDocNo() {
        return this.docNo;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 正文 COS 地址（编辑器回显与重新保存都用它）
     */
    public String getContentUrl() {
        return this.contentUrl;
    }

    public String getSignOrg() {
        return this.signOrg;
    }

    public Date getSignDate() {
        return this.signDate;
    }

    public Integer getStatus() {
        return this.status;
    }

    public Date getIssueTime() {
        return this.issueTime;
    }

    public String getPdfUrl() {
        return this.pdfUrl;
    }

    public String getAttachmentUrls() {
        return this.attachmentUrls;
    }

    /**
     * 拟稿人用户ID：前端据此判断「编辑/撤回/重新提交」是否显示（与 processUserBo 取交）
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

    /**
     * 正文 HTML 原文（含 {{变量}}，供 docEdit 回显）
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 附件解析结果
     */
    public List<DocumentAttachmentBo> getAttachments() {
        return this.attachments;
    }

    /**
     * 与接口 7 同口径的渲染结果（已清洗、变量已替换）。
     * 模板未选或模板已软删时为 null（不报错），前端显示「未选择模板，无法预览」。
     */
    public String getPreviewHtml() {
        return this.previewHtml;
    }

    /**
     * 盖章件地址（二期）：非空即「盖过章」
     */
    public String getSealPdfUrl() {
        return this.sealPdfUrl;
    }

    public String getAsignContractNo() {
        return this.asignContractNo;
    }

    public Date getSealTime() {
        return this.sealTime;
    }

    public String getSealFailReason() {
        return this.sealFailReason;
    }

    /**
     * 模板指定的印章名称（实时查爱签，查失败留空不报错）
     */
    public String getSealName() {
        return this.sealName;
    }

    /**
     * 公文模板是否配置了印章（= asign_seal_id 非空）
     */
    public Boolean getSealConfigured() {
        return this.sealConfigured;
    }

    /**
     * 可发起盖章：status=2 且未盖过章且模板配了章
     */
    public Boolean getCanSealSubmit() {
        return this.canSealSubmit;
    }

    /**
     * 可重新盖章：status=2 且已盖过章（或上次失败）且模板配了章
     */
    public Boolean getCanSealRetry() {
        return this.canSealRetry;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    /**
     * 公文模板ID（0 = 草稿从未选过）
     */
    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    public void setDocNo(final String docNo) {
        this.docNo = docNo;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 正文 COS 地址（编辑器回显与重新保存都用它）
     */
    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setSignOrg(final String signOrg) {
        this.signOrg = signOrg;
    }

    public void setSignDate(final Date signDate) {
        this.signDate = signDate;
    }

    public void setStatus(final Integer status) {
        this.status = status;
    }

    public void setIssueTime(final Date issueTime) {
        this.issueTime = issueTime;
    }

    public void setPdfUrl(final String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public void setAttachmentUrls(final String attachmentUrls) {
        this.attachmentUrls = attachmentUrls;
    }

    /**
     * 拟稿人用户ID：前端据此判断「编辑/撤回/重新提交」是否显示（与 processUserBo 取交）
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

    /**
     * 正文 HTML 原文（含 {{变量}}，供 docEdit 回显）
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 附件解析结果
     */
    public void setAttachments(final List<DocumentAttachmentBo> attachments) {
        this.attachments = attachments;
    }

    /**
     * 与接口 7 同口径的渲染结果（已清洗、变量已替换）。
     * 模板未选或模板已软删时为 null（不报错），前端显示「未选择模板，无法预览」。
     */
    public void setPreviewHtml(final String previewHtml) {
        this.previewHtml = previewHtml;
    }

    /**
     * 盖章件地址（二期）：非空即「盖过章」
     */
    public void setSealPdfUrl(final String sealPdfUrl) {
        this.sealPdfUrl = sealPdfUrl;
    }

    public void setAsignContractNo(final String asignContractNo) {
        this.asignContractNo = asignContractNo;
    }

    public void setSealTime(final Date sealTime) {
        this.sealTime = sealTime;
    }

    public void setSealFailReason(final String sealFailReason) {
        this.sealFailReason = sealFailReason;
    }

    /**
     * 模板指定的印章名称（实时查爱签，查失败留空不报错）
     */
    public void setSealName(final String sealName) {
        this.sealName = sealName;
    }

    /**
     * 公文模板是否配置了印章（= asign_seal_id 非空）
     */
    public void setSealConfigured(final Boolean sealConfigured) {
        this.sealConfigured = sealConfigured;
    }

    /**
     * 可发起盖章：status=2 且未盖过章且模板配了章
     */
    public void setCanSealSubmit(final Boolean canSealSubmit) {
        this.canSealSubmit = canSealSubmit;
    }

    /**
     * 可重新盖章：status=2 且已盖过章（或上次失败）且模板配了章
     */
    public void setCanSealRetry(final Boolean canSealRetry) {
        this.canSealRetry = canSealRetry;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentDetailVo)) return false;
        final DocumentDetailVo other = (DocumentDetailVo) o;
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
        final Object this$applyUser = this.getApplyUser();
        final Object other$applyUser = other.getApplyUser();
        if (this$applyUser == null ? other$applyUser != null : !this$applyUser.equals(other$applyUser)) return false;
        final Object this$sealConfigured = this.getSealConfigured();
        final Object other$sealConfigured = other.getSealConfigured();
        if (this$sealConfigured == null ? other$sealConfigured != null : !this$sealConfigured.equals(other$sealConfigured)) return false;
        final Object this$canSealSubmit = this.getCanSealSubmit();
        final Object other$canSealSubmit = other.getCanSealSubmit();
        if (this$canSealSubmit == null ? other$canSealSubmit != null : !this$canSealSubmit.equals(other$canSealSubmit)) return false;
        final Object this$canSealRetry = this.getCanSealRetry();
        final Object other$canSealRetry = other.getCanSealRetry();
        if (this$canSealRetry == null ? other$canSealRetry != null : !this$canSealRetry.equals(other$canSealRetry)) return false;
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
        final Object this$createTime = this.getCreateTime();
        final Object other$createTime = other.getCreateTime();
        if (this$createTime == null ? other$createTime != null : !this$createTime.equals(other$createTime)) return false;
        final Object this$updateTime = this.getUpdateTime();
        final Object other$updateTime = other.getUpdateTime();
        if (this$updateTime == null ? other$updateTime != null : !this$updateTime.equals(other$updateTime)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        final Object this$attachments = this.getAttachments();
        final Object other$attachments = other.getAttachments();
        if (this$attachments == null ? other$attachments != null : !this$attachments.equals(other$attachments)) return false;
        final Object this$previewHtml = this.getPreviewHtml();
        final Object other$previewHtml = other.getPreviewHtml();
        if (this$previewHtml == null ? other$previewHtml != null : !this$previewHtml.equals(other$previewHtml)) return false;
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
        final Object this$sealName = this.getSealName();
        final Object other$sealName = other.getSealName();
        if (this$sealName == null ? other$sealName != null : !this$sealName.equals(other$sealName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentDetailVo;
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
        final Object $applyUser = this.getApplyUser();
        result = result * PRIME + ($applyUser == null ? 43 : $applyUser.hashCode());
        final Object $sealConfigured = this.getSealConfigured();
        result = result * PRIME + ($sealConfigured == null ? 43 : $sealConfigured.hashCode());
        final Object $canSealSubmit = this.getCanSealSubmit();
        result = result * PRIME + ($canSealSubmit == null ? 43 : $canSealSubmit.hashCode());
        final Object $canSealRetry = this.getCanSealRetry();
        result = result * PRIME + ($canSealRetry == null ? 43 : $canSealRetry.hashCode());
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
        final Object $createTime = this.getCreateTime();
        result = result * PRIME + ($createTime == null ? 43 : $createTime.hashCode());
        final Object $updateTime = this.getUpdateTime();
        result = result * PRIME + ($updateTime == null ? 43 : $updateTime.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        final Object $attachments = this.getAttachments();
        result = result * PRIME + ($attachments == null ? 43 : $attachments.hashCode());
        final Object $previewHtml = this.getPreviewHtml();
        result = result * PRIME + ($previewHtml == null ? 43 : $previewHtml.hashCode());
        final Object $sealPdfUrl = this.getSealPdfUrl();
        result = result * PRIME + ($sealPdfUrl == null ? 43 : $sealPdfUrl.hashCode());
        final Object $asignContractNo = this.getAsignContractNo();
        result = result * PRIME + ($asignContractNo == null ? 43 : $asignContractNo.hashCode());
        final Object $sealTime = this.getSealTime();
        result = result * PRIME + ($sealTime == null ? 43 : $sealTime.hashCode());
        final Object $sealFailReason = this.getSealFailReason();
        result = result * PRIME + ($sealFailReason == null ? 43 : $sealFailReason.hashCode());
        final Object $sealName = this.getSealName();
        result = result * PRIME + ($sealName == null ? 43 : $sealName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentDetailVo(id=" + this.getId() + ", shId=" + this.getShId() + ", templateId=" + this.getTemplateId() + ", docNo=" + this.getDocNo() + ", title=" + this.getTitle() + ", contentUrl=" + this.getContentUrl() + ", signOrg=" + this.getSignOrg() + ", signDate=" + this.getSignDate() + ", status=" + this.getStatus() + ", issueTime=" + this.getIssueTime() + ", pdfUrl=" + this.getPdfUrl() + ", attachmentUrls=" + this.getAttachmentUrls() + ", applyUser=" + this.getApplyUser() + ", createTime=" + this.getCreateTime() + ", updateTime=" + this.getUpdateTime() + ", content=" + this.getContent() + ", attachments=" + this.getAttachments() + ", previewHtml=" + this.getPreviewHtml() + ", sealPdfUrl=" + this.getSealPdfUrl() + ", asignContractNo=" + this.getAsignContractNo() + ", sealTime=" + this.getSealTime() + ", sealFailReason=" + this.getSealFailReason() + ", sealName=" + this.getSealName() + ", sealConfigured=" + this.getSealConfigured() + ", canSealSubmit=" + this.getCanSealSubmit() + ", canSealRetry=" + this.getCanSealRetry() + ")";
    }
}
