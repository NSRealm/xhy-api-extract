package com.shy.db.dto;

import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * 单位管理员分批提交预报名
 */
public class CompanyPreBatchSubmitDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "suId不能为空")
    private Long suId;
    @NotNull(message = "companyId不能为空")
    private Long companyId;
    /**
     * 指定预报名 id；为空则提交当前单位全部待审预报名
     */
    private List<Long> preIds;
    /**
     * 指定本批次中代表单位报名的预报名 id；为空则本批次不指定投票人。
     */
    private Long delegateSignUpPreId;
    private int isLive;

    public List<Long> getPreIds() {
        return preIds == null ? new ArrayList<>(0) : preIds;
    }

    public CompanyPreBatchSubmitDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getSuId() {
        return this.suId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    /**
     * 指定本批次中代表单位报名的预报名 id；为空则本批次不指定投票人。
     */
    public Long getDelegateSignUpPreId() {
        return this.delegateSignUpPreId;
    }

    public int getIsLive() {
        return this.isLive;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setSuId(final Long suId) {
        this.suId = suId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    /**
     * 指定预报名 id；为空则提交当前单位全部待审预报名
     */
    public void setPreIds(final List<Long> preIds) {
        this.preIds = preIds;
    }

    /**
     * 指定本批次中代表单位报名的预报名 id；为空则本批次不指定投票人。
     */
    public void setDelegateSignUpPreId(final Long delegateSignUpPreId) {
        this.delegateSignUpPreId = delegateSignUpPreId;
    }

    public void setIsLive(final int isLive) {
        this.isLive = isLive;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPreBatchSubmitDto)) return false;
        final CompanyPreBatchSubmitDto other = (CompanyPreBatchSubmitDto) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getIsLive() != other.getIsLive()) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$suId = this.getSuId();
        final Object other$suId = other.getSuId();
        if (this$suId == null ? other$suId != null : !this$suId.equals(other$suId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$delegateSignUpPreId = this.getDelegateSignUpPreId();
        final Object other$delegateSignUpPreId = other.getDelegateSignUpPreId();
        if (this$delegateSignUpPreId == null ? other$delegateSignUpPreId != null : !this$delegateSignUpPreId.equals(other$delegateSignUpPreId)) return false;
        final Object this$preIds = this.getPreIds();
        final Object other$preIds = other.getPreIds();
        if (this$preIds == null ? other$preIds != null : !this$preIds.equals(other$preIds)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPreBatchSubmitDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getIsLive();
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $suId = this.getSuId();
        result = result * PRIME + ($suId == null ? 43 : $suId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $delegateSignUpPreId = this.getDelegateSignUpPreId();
        result = result * PRIME + ($delegateSignUpPreId == null ? 43 : $delegateSignUpPreId.hashCode());
        final Object $preIds = this.getPreIds();
        result = result * PRIME + ($preIds == null ? 43 : $preIds.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPreBatchSubmitDto(shId=" + this.getShId() + ", suId=" + this.getSuId() + ", companyId=" + this.getCompanyId() + ", preIds=" + this.getPreIds() + ", delegateSignUpPreId=" + this.getDelegateSignUpPreId() + ", isLive=" + this.getIsLive() + ")";
    }
}
