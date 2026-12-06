package com.shy.db.dto;

import com.shy.common.dto.TenantShIdBody;
import java.util.List;

public class UpdateOfferApplyBranchConfigDto implements TenantShIdBody {
    /**
     * 登录租户，由请求体切面按令牌覆盖
     */
    private Integer shId;
    private String mode;
    private Boolean chamberPersonalChecked;
    private Boolean chamberCompanyChecked;
    private List<Integer> personalBranchIds;
    private List<Integer> companyBranchIds;

    public UpdateOfferApplyBranchConfigDto() {
    }

    /**
     * 登录租户，由请求体切面按令牌覆盖
     */
    public Integer getShId() {
        return this.shId;
    }

    public String getMode() {
        return this.mode;
    }

    public Boolean getChamberPersonalChecked() {
        return this.chamberPersonalChecked;
    }

    public Boolean getChamberCompanyChecked() {
        return this.chamberCompanyChecked;
    }

    public List<Integer> getPersonalBranchIds() {
        return this.personalBranchIds;
    }

    public List<Integer> getCompanyBranchIds() {
        return this.companyBranchIds;
    }

    /**
     * 登录租户，由请求体切面按令牌覆盖
     */
    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMode(final String mode) {
        this.mode = mode;
    }

    public void setChamberPersonalChecked(final Boolean chamberPersonalChecked) {
        this.chamberPersonalChecked = chamberPersonalChecked;
    }

    public void setChamberCompanyChecked(final Boolean chamberCompanyChecked) {
        this.chamberCompanyChecked = chamberCompanyChecked;
    }

    public void setPersonalBranchIds(final List<Integer> personalBranchIds) {
        this.personalBranchIds = personalBranchIds;
    }

    public void setCompanyBranchIds(final List<Integer> companyBranchIds) {
        this.companyBranchIds = companyBranchIds;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UpdateOfferApplyBranchConfigDto)) return false;
        final UpdateOfferApplyBranchConfigDto other = (UpdateOfferApplyBranchConfigDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$chamberPersonalChecked = this.getChamberPersonalChecked();
        final Object other$chamberPersonalChecked = other.getChamberPersonalChecked();
        if (this$chamberPersonalChecked == null ? other$chamberPersonalChecked != null : !this$chamberPersonalChecked.equals(other$chamberPersonalChecked)) return false;
        final Object this$chamberCompanyChecked = this.getChamberCompanyChecked();
        final Object other$chamberCompanyChecked = other.getChamberCompanyChecked();
        if (this$chamberCompanyChecked == null ? other$chamberCompanyChecked != null : !this$chamberCompanyChecked.equals(other$chamberCompanyChecked)) return false;
        final Object this$mode = this.getMode();
        final Object other$mode = other.getMode();
        if (this$mode == null ? other$mode != null : !this$mode.equals(other$mode)) return false;
        final Object this$personalBranchIds = this.getPersonalBranchIds();
        final Object other$personalBranchIds = other.getPersonalBranchIds();
        if (this$personalBranchIds == null ? other$personalBranchIds != null : !this$personalBranchIds.equals(other$personalBranchIds)) return false;
        final Object this$companyBranchIds = this.getCompanyBranchIds();
        final Object other$companyBranchIds = other.getCompanyBranchIds();
        if (this$companyBranchIds == null ? other$companyBranchIds != null : !this$companyBranchIds.equals(other$companyBranchIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UpdateOfferApplyBranchConfigDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $chamberPersonalChecked = this.getChamberPersonalChecked();
        result = result * PRIME + ($chamberPersonalChecked == null ? 43 : $chamberPersonalChecked.hashCode());
        final Object $chamberCompanyChecked = this.getChamberCompanyChecked();
        result = result * PRIME + ($chamberCompanyChecked == null ? 43 : $chamberCompanyChecked.hashCode());
        final Object $mode = this.getMode();
        result = result * PRIME + ($mode == null ? 43 : $mode.hashCode());
        final Object $personalBranchIds = this.getPersonalBranchIds();
        result = result * PRIME + ($personalBranchIds == null ? 43 : $personalBranchIds.hashCode());
        final Object $companyBranchIds = this.getCompanyBranchIds();
        result = result * PRIME + ($companyBranchIds == null ? 43 : $companyBranchIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UpdateOfferApplyBranchConfigDto(shId=" + this.getShId() + ", mode=" + this.getMode() + ", chamberPersonalChecked=" + this.getChamberPersonalChecked() + ", chamberCompanyChecked=" + this.getChamberCompanyChecked() + ", personalBranchIds=" + this.getPersonalBranchIds() + ", companyBranchIds=" + this.getCompanyBranchIds() + ")";
    }
}
