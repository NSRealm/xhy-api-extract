package com.shy.db.vo;

public class CompanyPartyVo {
    private Long companyId;
    private String companyName;
    private String partyName;
    private Long partyUserId;
    private String partyUserName;
    private Integer partyUserNum;

    public CompanyPartyVo() {
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getPartyName() {
        return this.partyName;
    }

    public Long getPartyUserId() {
        return this.partyUserId;
    }

    public String getPartyUserName() {
        return this.partyUserName;
    }

    public Integer getPartyUserNum() {
        return this.partyUserNum;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setPartyName(final String partyName) {
        this.partyName = partyName;
    }

    public void setPartyUserId(final Long partyUserId) {
        this.partyUserId = partyUserId;
    }

    public void setPartyUserName(final String partyUserName) {
        this.partyUserName = partyUserName;
    }

    public void setPartyUserNum(final Integer partyUserNum) {
        this.partyUserNum = partyUserNum;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CompanyPartyVo)) return false;
        final CompanyPartyVo other = (CompanyPartyVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$partyUserId = this.getPartyUserId();
        final Object other$partyUserId = other.getPartyUserId();
        if (this$partyUserId == null ? other$partyUserId != null : !this$partyUserId.equals(other$partyUserId)) return false;
        final Object this$partyUserNum = this.getPartyUserNum();
        final Object other$partyUserNum = other.getPartyUserNum();
        if (this$partyUserNum == null ? other$partyUserNum != null : !this$partyUserNum.equals(other$partyUserNum)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$partyName = this.getPartyName();
        final Object other$partyName = other.getPartyName();
        if (this$partyName == null ? other$partyName != null : !this$partyName.equals(other$partyName)) return false;
        final Object this$partyUserName = this.getPartyUserName();
        final Object other$partyUserName = other.getPartyUserName();
        if (this$partyUserName == null ? other$partyUserName != null : !this$partyUserName.equals(other$partyUserName)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CompanyPartyVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $partyUserId = this.getPartyUserId();
        result = result * PRIME + ($partyUserId == null ? 43 : $partyUserId.hashCode());
        final Object $partyUserNum = this.getPartyUserNum();
        result = result * PRIME + ($partyUserNum == null ? 43 : $partyUserNum.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $partyName = this.getPartyName();
        result = result * PRIME + ($partyName == null ? 43 : $partyName.hashCode());
        final Object $partyUserName = this.getPartyUserName();
        result = result * PRIME + ($partyUserName == null ? 43 : $partyUserName.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CompanyPartyVo(companyId=" + this.getCompanyId() + ", companyName=" + this.getCompanyName() + ", partyName=" + this.getPartyName() + ", partyUserId=" + this.getPartyUserId() + ", partyUserName=" + this.getPartyUserName() + ", partyUserNum=" + this.getPartyUserNum() + ")";
    }
}
