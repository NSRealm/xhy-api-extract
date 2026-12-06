package com.shy.db.bo;

/**
 * 公文附件展示项。
 * <p>
 * 附件在库里只存「带文件名的完整 COS 地址、逗号拼接」的一列（不建附件表，无反查/权限/状态需求），
 * 展示名取 URL 末段（前端上传时已按 {@code validateCosFileName} 清洗过），不另存。
 */
public class DocumentAttachmentBo {
    /**
     * 展示用文件名（URL 末段 decode 后的值）
     */
    private String fileName;
    /**
     * 扩展名（小写，不带点），前端按它决定图标
     */
    private String fileType;
    /**
     * 完整可访问地址
     */
    private String url;

    /**
     * 展示用文件名（URL 末段 decode 后的值）
     */
    public String getFileName() {
        return this.fileName;
    }

    /**
     * 扩展名（小写，不带点），前端按它决定图标
     */
    public String getFileType() {
        return this.fileType;
    }

    /**
     * 完整可访问地址
     */
    public String getUrl() {
        return this.url;
    }

    /**
     * 展示用文件名（URL 末段 decode 后的值）
     */
    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    /**
     * 扩展名（小写，不带点），前端按它决定图标
     */
    public void setFileType(final String fileType) {
        this.fileType = fileType;
    }

    /**
     * 完整可访问地址
     */
    public void setUrl(final String url) {
        this.url = url;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof DocumentAttachmentBo)) return false;
        final DocumentAttachmentBo other = (DocumentAttachmentBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        final Object this$fileType = this.getFileType();
        final Object other$fileType = other.getFileType();
        if (this$fileType == null ? other$fileType != null : !this$fileType.equals(other$fileType)) return false;
        final Object this$url = this.getUrl();
        final Object other$url = other.getUrl();
        if (this$url == null ? other$url != null : !this$url.equals(other$url)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof DocumentAttachmentBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        final Object $fileType = this.getFileType();
        result = result * PRIME + ($fileType == null ? 43 : $fileType.hashCode());
        final Object $url = this.getUrl();
        result = result * PRIME + ($url == null ? 43 : $url.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "DocumentAttachmentBo(fileName=" + this.getFileName() + ", fileType=" + this.getFileType() + ", url=" + this.getUrl() + ")";
    }

    public DocumentAttachmentBo() {
    }

    public DocumentAttachmentBo(final String fileName, final String fileType, final String url) {
        this.fileName = fileName;
        this.fileType = fileType;
        this.url = url;
    }
}
