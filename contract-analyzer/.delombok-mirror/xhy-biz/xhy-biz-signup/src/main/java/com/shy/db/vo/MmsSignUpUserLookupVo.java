package com.shy.db.vo;

/**
 * MMS 多人报名按手机号预填人员时返回的最小资料集。手机号和身份证不在此契约中下发。
 */
public class MmsSignUpUserLookupVo {
    private String username;
    private String companyName;
    private String companyJob;
    private String gender;
    /**
     * 当请求携带 certId 时回填：该人员是否持有该证书的有效记录；未传 certId 或查询异常时为 null。
     */
    private Boolean hasEffectiveCert;

    public MmsSignUpUserLookupVo() {
    }

    public String getUsername() {
        return this.username;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getCompanyJob() {
        return this.companyJob;
    }

    public String getGender() {
        return this.gender;
    }

    /**
     * 当请求携带 certId 时回填：该人员是否持有该证书的有效记录；未传 certId 或查询异常时为 null。
     */
    public Boolean getHasEffectiveCert() {
        return this.hasEffectiveCert;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setCompanyJob(final String companyJob) {
        this.companyJob = companyJob;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    /**
     * 当请求携带 certId 时回填：该人员是否持有该证书的有效记录；未传 certId 或查询异常时为 null。
     */
    public void setHasEffectiveCert(final Boolean hasEffectiveCert) {
        this.hasEffectiveCert = hasEffectiveCert;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MmsSignUpUserLookupVo)) return false;
        final MmsSignUpUserLookupVo other = (MmsSignUpUserLookupVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasEffectiveCert = this.getHasEffectiveCert();
        final Object other$hasEffectiveCert = other.getHasEffectiveCert();
        if (this$hasEffectiveCert == null ? other$hasEffectiveCert != null : !this$hasEffectiveCert.equals(other$hasEffectiveCert)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$companyJob = this.getCompanyJob();
        final Object other$companyJob = other.getCompanyJob();
        if (this$companyJob == null ? other$companyJob != null : !this$companyJob.equals(other$companyJob)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MmsSignUpUserLookupVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasEffectiveCert = this.getHasEffectiveCert();
        result = result * PRIME + ($hasEffectiveCert == null ? 43 : $hasEffectiveCert.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $companyJob = this.getCompanyJob();
        result = result * PRIME + ($companyJob == null ? 43 : $companyJob.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MmsSignUpUserLookupVo(username=" + this.getUsername() + ", companyName=" + this.getCompanyName() + ", companyJob=" + this.getCompanyJob() + ", gender=" + this.getGender() + ", hasEffectiveCert=" + this.getHasEffectiveCert() + ")";
    }
}
