package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import javax.validation.constraints.Size;
import java.util.Date;

/**
 * 新建/编辑发文保存入参（接口 4）。
 * <p>
 * 正文与附件都不在后端上传，只传 COS 地址：正文为单个 .txt 地址，附件为地址数组（落库时逗号拼接）。
 */
public class DocumentSaveDto {
    /**
     * 0 或空 = 新建
     */
    private Long id;
    @Size(max = 200, message = "公文标题不能超过200字")
    private String title;
    /**
     * 正文 COS 地址（必填：连草稿也要求有正文）
     */
    private String contentUrl;
    @Size(max = 100, message = "落款机关不能超过100字")
    private String signOrg;
    /**
     * 成文日期，接口按 yyyy-MM-dd 收发；为空则签发时回填
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date signDate;
    /**
     * 发文字号（必填，≤130；禁含 #del）
     */
    private String docNo;
    /**
     * 公文模板ID：草稿选填；传了必须属本协会且未删除
     */
    private Long templateId;
    /**
     * 附件 COS 地址：**逗号拼接的整串**（与主表 attachment_urls 同形状，前端 join(',') 后传）。
     * 逐个校验归属目录，≤20 个、总长 ≤8000。
     */
    private String attachmentUrls;

    public DocumentSaveDto() {
    }

    /**
     * 0 或空 = 新建
     */
    public Long getId() {
        return this.id;
    }

    public String getTitle() {
        return this.title;
    }

    /**
     * 正文 COS 地址（必填：连草稿也要求有正文）
     */
    public String getContentUrl() {
        return this.contentUrl;
    }

    public String getSignOrg() {
        return this.signOrg;
    }

    /**
     * 成文日期，接口按 yyyy-MM-dd 收发；为空则签发时回填
     */
    public Date getSignDate() {
        return this.signDate;
    }

    /**
     * 发文字号（必填，≤130；禁含 #del）
     */
    public String getDocNo() {
        return this.docNo;
    }

    /**
     * 公文模板ID：草稿选填；传了必须属本协会且未删除
     */
    public Long getTemplateId() {
        return this.templateId;
    }

    /**
     * 附件 COS 地址：**逗号拼接的整串**（与主表 attachment_urls 同形状，前端 join(',') 后传）。
     * 逐个校验归属目录，≤20 个、总长 ≤8000。
     */
    public String getAttachmentUrls() {
        return this.attachmentUrls;
    }

    /**
     * 0 或空 = 新建
     */
    public void setId(final Long id) {
        this.id = id;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    /**
     * 正文 COS 地址（必填：连草稿也要求有正文）
     */
    public void setContentUrl(final String contentUrl) {
        this.contentUrl = contentUrl;
    }

    public void setSignOrg(final String signOrg) {
        this.signOrg = signOrg;
    }

    /**
     * 成文日期，接口按 yyyy-MM-dd 收发；为空则签发时回填
     */
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setSignDate(final Date signDate) {
        this.signDate = signDate;
    }

    /**
     * 发文字号（必填，≤130；禁含 #del）
     */
    public void setDocNo(final String docNo) {
        this.docNo = docNo;
    }

    /**
     * 公文模板ID：草稿选填；传了必须属本协会且未删除
     */
    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    /**
     * 附件 COS 地址：**逗号拼接的整串**（与主表 attachment_urls 同形状，前端 join(',') 后传）。
     * 逐个校验归属目录，≤20 个、总长 ≤8000。
     */
    public void setAttachmentUrls(final String attachmentUrls) {
        this.attachmentUrls = attachmentUrls;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentSaveDto)) return false;
        final DocumentSaveDto other = (DocumentSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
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
        final Object this$docNo = this.getDocNo();
        final Object other$docNo = other.getDocNo();
        if (this$docNo == null ? other$docNo != null : !this$docNo.equals(other$docNo)) return false;
        final Object this$attachmentUrls = this.getAttachmentUrls();
        final Object other$attachmentUrls = other.getAttachmentUrls();
        if (this$attachmentUrls == null ? other$attachmentUrls != null : !this$attachmentUrls.equals(other$attachmentUrls)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $contentUrl = this.getContentUrl();
        result = result * PRIME + ($contentUrl == null ? 43 : $contentUrl.hashCode());
        final Object $signOrg = this.getSignOrg();
        result = result * PRIME + ($signOrg == null ? 43 : $signOrg.hashCode());
        final Object $signDate = this.getSignDate();
        result = result * PRIME + ($signDate == null ? 43 : $signDate.hashCode());
        final Object $docNo = this.getDocNo();
        result = result * PRIME + ($docNo == null ? 43 : $docNo.hashCode());
        final Object $attachmentUrls = this.getAttachmentUrls();
        result = result * PRIME + ($attachmentUrls == null ? 43 : $attachmentUrls.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentSaveDto(id=" + this.getId() + ", title=" + this.getTitle() + ", contentUrl=" + this.getContentUrl() + ", signOrg=" + this.getSignOrg() + ", signDate=" + this.getSignDate() + ", docNo=" + this.getDocNo() + ", templateId=" + this.getTemplateId() + ", attachmentUrls=" + this.getAttachmentUrls() + ")";
    }
}
