package com.shy.common.dto.export;

import javax.validation.constraints.NotNull;

public class UserExportDto extends ExportDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private String keyword;
    private String fieldValue = "";
    private Boolean hasLogin;

    public UserExportDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getKeyword() {
        return this.keyword;
    }

    public String getFieldValue() {
        return this.fieldValue;
    }

    public Boolean getHasLogin() {
        return this.hasLogin;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setKeyword(final String keyword) {
        this.keyword = keyword;
    }

    public void setFieldValue(final String fieldValue) {
        this.fieldValue = fieldValue;
    }

    public void setHasLogin(final Boolean hasLogin) {
        this.hasLogin = hasLogin;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserExportDto)) return false;
        final UserExportDto other = (UserExportDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$hasLogin = this.getHasLogin();
        final Object other$hasLogin = other.getHasLogin();
        if (this$hasLogin == null ? other$hasLogin != null : !this$hasLogin.equals(other$hasLogin)) return false;
        final Object this$keyword = this.getKeyword();
        final Object other$keyword = other.getKeyword();
        if (this$keyword == null ? other$keyword != null : !this$keyword.equals(other$keyword)) return false;
        final Object this$fieldValue = this.getFieldValue();
        final Object other$fieldValue = other.getFieldValue();
        if (this$fieldValue == null ? other$fieldValue != null : !this$fieldValue.equals(other$fieldValue)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserExportDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $hasLogin = this.getHasLogin();
        result = result * PRIME + ($hasLogin == null ? 43 : $hasLogin.hashCode());
        final Object $keyword = this.getKeyword();
        result = result * PRIME + ($keyword == null ? 43 : $keyword.hashCode());
        final Object $fieldValue = this.getFieldValue();
        result = result * PRIME + ($fieldValue == null ? 43 : $fieldValue.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserExportDto(shId=" + this.getShId() + ", keyword=" + this.getKeyword() + ", fieldValue=" + this.getFieldValue() + ", hasLogin=" + this.getHasLogin() + ")";
    }
}
