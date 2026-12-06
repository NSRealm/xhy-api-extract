package com.shy.db.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.Date;

/**
 * 预览入参（接口 7）。
 * <p>
 * 两种用法：① 只传 {@code id} —— 用文档上已落定的 template_id 渲染；
 * ② 传表单字段 —— 未保存也能预览，无需先上传 COS，此时 {@code templateId} 必填。
 * 同传 id 与 content 时 content 优先。
 */
public class DocumentPreviewDto {
    private Long id;
    private String docNo;
    private String title;
    private String signOrg;
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    private Date signDate;
    /**
     * 未保存的正文 HTML（含 {{变量}}）
     */
    private String content;
    /**
     * 公文模板ID：传表单字段时必填（多模板无从回退）
     */
    private Long templateId;

    public DocumentPreviewDto() {
    }

    public Long getId() {
        return this.id;
    }

    public String getDocNo() {
        return this.docNo;
    }

    public String getTitle() {
        return this.title;
    }

    public String getSignOrg() {
        return this.signOrg;
    }

    public Date getSignDate() {
        return this.signDate;
    }

    /**
     * 未保存的正文 HTML（含 {{变量}}）
     */
    public String getContent() {
        return this.content;
    }

    /**
     * 公文模板ID：传表单字段时必填（多模板无从回退）
     */
    public Long getTemplateId() {
        return this.templateId;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setDocNo(final String docNo) {
        this.docNo = docNo;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    public void setSignOrg(final String signOrg) {
        this.signOrg = signOrg;
    }

    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    public void setSignDate(final Date signDate) {
        this.signDate = signDate;
    }

    /**
     * 未保存的正文 HTML（含 {{变量}}）
     */
    public void setContent(final String content) {
        this.content = content;
    }

    /**
     * 公文模板ID：传表单字段时必填（多模板无从回退）
     */
    public void setTemplateId(final Long templateId) {
        this.templateId = templateId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentPreviewDto)) return false;
        final DocumentPreviewDto other = (DocumentPreviewDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$templateId = this.getTemplateId();
        final Object other$templateId = other.getTemplateId();
        if (this$templateId == null ? other$templateId != null : !this$templateId.equals(other$templateId)) return false;
        final Object this$docNo = this.getDocNo();
        final Object other$docNo = other.getDocNo();
        if (this$docNo == null ? other$docNo != null : !this$docNo.equals(other$docNo)) return false;
        final Object this$title = this.getTitle();
        final Object other$title = other.getTitle();
        if (this$title == null ? other$title != null : !this$title.equals(other$title)) return false;
        final Object this$signOrg = this.getSignOrg();
        final Object other$signOrg = other.getSignOrg();
        if (this$signOrg == null ? other$signOrg != null : !this$signOrg.equals(other$signOrg)) return false;
        final Object this$signDate = this.getSignDate();
        final Object other$signDate = other.getSignDate();
        if (this$signDate == null ? other$signDate != null : !this$signDate.equals(other$signDate)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentPreviewDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $templateId = this.getTemplateId();
        result = result * PRIME + ($templateId == null ? 43 : $templateId.hashCode());
        final Object $docNo = this.getDocNo();
        result = result * PRIME + ($docNo == null ? 43 : $docNo.hashCode());
        final Object $title = this.getTitle();
        result = result * PRIME + ($title == null ? 43 : $title.hashCode());
        final Object $signOrg = this.getSignOrg();
        result = result * PRIME + ($signOrg == null ? 43 : $signOrg.hashCode());
        final Object $signDate = this.getSignDate();
        result = result * PRIME + ($signDate == null ? 43 : $signDate.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentPreviewDto(id=" + this.getId() + ", docNo=" + this.getDocNo() + ", title=" + this.getTitle() + ", signOrg=" + this.getSignOrg() + ", signDate=" + this.getSignDate() + ", content=" + this.getContent() + ", templateId=" + this.getTemplateId() + ")";
    }
}
