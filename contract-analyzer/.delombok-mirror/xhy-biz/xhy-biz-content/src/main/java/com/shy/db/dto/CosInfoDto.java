package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import java.util.Date;

public class CosInfoDto {
    private Integer shId;
    private Date lastModified;
    private Long storageSize;
    @NotBlank(message = "url不能为空")
    private String url;
    private String fileName;
    private Byte modType;
    private Long refId;

    public CosInfoDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Date getLastModified() {
        return this.lastModified;
    }

    public Long getStorageSize() {
        return this.storageSize;
    }

    public String getUrl() {
        return this.url;
    }

    public String getFileName() {
        return this.fileName;
    }

    public Byte getModType() {
        return this.modType;
    }

    public Long getRefId() {
        return this.refId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setLastModified(final Date lastModified) {
        this.lastModified = lastModified;
    }

    public void setStorageSize(final Long storageSize) {
        this.storageSize = storageSize;
    }

    public void setUrl(final String url) {
        this.url = url;
    }

    public void setFileName(final String fileName) {
        this.fileName = fileName;
    }

    public void setModType(final Byte modType) {
        this.modType = modType;
    }

    public void setRefId(final Long refId) {
        this.refId = refId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CosInfoDto)) return false;
        final CosInfoDto other = (CosInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$storageSize = this.getStorageSize();
        final Object other$storageSize = other.getStorageSize();
        if (this$storageSize == null ? other$storageSize != null : !this$storageSize.equals(other$storageSize)) return false;
        final Object this$modType = this.getModType();
        final Object other$modType = other.getModType();
        if (this$modType == null ? other$modType != null : !this$modType.equals(other$modType)) return false;
        final Object this$refId = this.getRefId();
        final Object other$refId = other.getRefId();
        if (this$refId == null ? other$refId != null : !this$refId.equals(other$refId)) return false;
        final Object this$lastModified = this.getLastModified();
        final Object other$lastModified = other.getLastModified();
        if (this$lastModified == null ? other$lastModified != null : !this$lastModified.equals(other$lastModified)) return false;
        final Object this$url = this.getUrl();
        final Object other$url = other.getUrl();
        if (this$url == null ? other$url != null : !this$url.equals(other$url)) return false;
        final Object this$fileName = this.getFileName();
        final Object other$fileName = other.getFileName();
        if (this$fileName == null ? other$fileName != null : !this$fileName.equals(other$fileName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CosInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $storageSize = this.getStorageSize();
        result = result * PRIME + ($storageSize == null ? 43 : $storageSize.hashCode());
        final Object $modType = this.getModType();
        result = result * PRIME + ($modType == null ? 43 : $modType.hashCode());
        final Object $refId = this.getRefId();
        result = result * PRIME + ($refId == null ? 43 : $refId.hashCode());
        final Object $lastModified = this.getLastModified();
        result = result * PRIME + ($lastModified == null ? 43 : $lastModified.hashCode());
        final Object $url = this.getUrl();
        result = result * PRIME + ($url == null ? 43 : $url.hashCode());
        final Object $fileName = this.getFileName();
        result = result * PRIME + ($fileName == null ? 43 : $fileName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CosInfoDto(shId=" + this.getShId() + ", lastModified=" + this.getLastModified() + ", storageSize=" + this.getStorageSize() + ", url=" + this.getUrl() + ", fileName=" + this.getFileName() + ", modType=" + this.getModType() + ", refId=" + this.getRefId() + ")";
    }
}
