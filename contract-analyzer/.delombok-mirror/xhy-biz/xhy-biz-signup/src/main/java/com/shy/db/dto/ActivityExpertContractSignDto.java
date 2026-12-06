package com.shy.db.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

public class ActivityExpertContractSignDto {
    @NotNull(message = "活动专家记录不能为空")
    private Long id;
    @NotBlank(message = "请提交专家签名")
    @Size(max = 1024, message = "专家签名地址不能超过1024个字符")
    private String signatureUrl;

    public ActivityExpertContractSignDto() {
    }

    public Long getId() {
        return this.id;
    }

    public String getSignatureUrl() {
        return this.signatureUrl;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSignatureUrl(final String signatureUrl) {
        this.signatureUrl = signatureUrl;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ActivityExpertContractSignDto)) return false;
        final ActivityExpertContractSignDto other = (ActivityExpertContractSignDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$signatureUrl = this.getSignatureUrl();
        final Object other$signatureUrl = other.getSignatureUrl();
        if (this$signatureUrl == null ? other$signatureUrl != null : !this$signatureUrl.equals(other$signatureUrl)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ActivityExpertContractSignDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $signatureUrl = this.getSignatureUrl();
        result = result * PRIME + ($signatureUrl == null ? 43 : $signatureUrl.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ActivityExpertContractSignDto(id=" + this.getId() + ", signatureUrl=" + this.getSignatureUrl() + ")";
    }
}
