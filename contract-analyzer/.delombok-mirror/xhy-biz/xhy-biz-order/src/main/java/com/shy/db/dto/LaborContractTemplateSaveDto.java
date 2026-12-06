package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class LaborContractTemplateSaveDto {
    @NotNull(message = "shId can\'t be null!")
    private Integer shId;
    @Size(max = 1024, message = "合同背景图地址不能超过1024个字符")
    private String backgroundUrl;
    private String content;
    @NotNull(message = "请选择是否启用劳务合同模板")
    private Boolean enabled;

    public LaborContractTemplateSaveDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getBackgroundUrl() {
        return this.backgroundUrl;
    }

    public String getContent() {
        return this.content;
    }

    public Boolean getEnabled() {
        return this.enabled;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setBackgroundUrl(final String backgroundUrl) {
        this.backgroundUrl = backgroundUrl;
    }

    public void setContent(final String content) {
        this.content = content;
    }

    public void setEnabled(final Boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof LaborContractTemplateSaveDto)) return false;
        final LaborContractTemplateSaveDto other = (LaborContractTemplateSaveDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$enabled = this.getEnabled();
        final Object other$enabled = other.getEnabled();
        if (this$enabled == null ? other$enabled != null : !this$enabled.equals(other$enabled)) return false;
        final Object this$backgroundUrl = this.getBackgroundUrl();
        final Object other$backgroundUrl = other.getBackgroundUrl();
        if (this$backgroundUrl == null ? other$backgroundUrl != null : !this$backgroundUrl.equals(other$backgroundUrl)) return false;
        final Object this$content = this.getContent();
        final Object other$content = other.getContent();
        if (this$content == null ? other$content != null : !this$content.equals(other$content)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof LaborContractTemplateSaveDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $enabled = this.getEnabled();
        result = result * PRIME + ($enabled == null ? 43 : $enabled.hashCode());
        final Object $backgroundUrl = this.getBackgroundUrl();
        result = result * PRIME + ($backgroundUrl == null ? 43 : $backgroundUrl.hashCode());
        final Object $content = this.getContent();
        result = result * PRIME + ($content == null ? 43 : $content.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "LaborContractTemplateSaveDto(shId=" + this.getShId() + ", backgroundUrl=" + this.getBackgroundUrl() + ", content=" + this.getContent() + ", enabled=" + this.getEnabled() + ")";
    }
}
