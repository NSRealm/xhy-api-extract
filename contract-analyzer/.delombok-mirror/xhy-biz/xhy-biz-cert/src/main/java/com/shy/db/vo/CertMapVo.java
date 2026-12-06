package com.shy.db.vo;

/**
 * @author lxl
 * @Description 证书地图vo
 * @createTime 2023年05月18日 11:28:00
 */
public class CertMapVo {
    private Long mcId;
    private String companyName;
    private String workPlace;
    private String longitude;
    private String latitude;
    private String username;

    public CertMapVo() {
    }

    public Long getMcId() {
        return this.mcId;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public String getWorkPlace() {
        return this.workPlace;
    }

    public String getLongitude() {
        return this.longitude;
    }

    public String getLatitude() {
        return this.latitude;
    }

    public String getUsername() {
        return this.username;
    }

    public void setMcId(final Long mcId) {
        this.mcId = mcId;
    }

    public void setCompanyName(final String companyName) {
        this.companyName = companyName;
    }

    public void setWorkPlace(final String workPlace) {
        this.workPlace = workPlace;
    }

    public void setLongitude(final String longitude) {
        this.longitude = longitude;
    }

    public void setLatitude(final String latitude) {
        this.latitude = latitude;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof CertMapVo)) return false;
        final CertMapVo other = (CertMapVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$mcId = this.getMcId();
        final Object other$mcId = other.getMcId();
        if (this$mcId == null ? other$mcId != null : !this$mcId.equals(other$mcId)) return false;
        final Object this$companyName = this.getCompanyName();
        final Object other$companyName = other.getCompanyName();
        if (this$companyName == null ? other$companyName != null : !this$companyName.equals(other$companyName)) return false;
        final Object this$workPlace = this.getWorkPlace();
        final Object other$workPlace = other.getWorkPlace();
        if (this$workPlace == null ? other$workPlace != null : !this$workPlace.equals(other$workPlace)) return false;
        final Object this$longitude = this.getLongitude();
        final Object other$longitude = other.getLongitude();
        if (this$longitude == null ? other$longitude != null : !this$longitude.equals(other$longitude)) return false;
        final Object this$latitude = this.getLatitude();
        final Object other$latitude = other.getLatitude();
        if (this$latitude == null ? other$latitude != null : !this$latitude.equals(other$latitude)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof CertMapVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $mcId = this.getMcId();
        result = result * PRIME + ($mcId == null ? 43 : $mcId.hashCode());
        final Object $companyName = this.getCompanyName();
        result = result * PRIME + ($companyName == null ? 43 : $companyName.hashCode());
        final Object $workPlace = this.getWorkPlace();
        result = result * PRIME + ($workPlace == null ? 43 : $workPlace.hashCode());
        final Object $longitude = this.getLongitude();
        result = result * PRIME + ($longitude == null ? 43 : $longitude.hashCode());
        final Object $latitude = this.getLatitude();
        result = result * PRIME + ($latitude == null ? 43 : $latitude.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "CertMapVo(mcId=" + this.getMcId() + ", companyName=" + this.getCompanyName() + ", workPlace=" + this.getWorkPlace() + ", longitude=" + this.getLongitude() + ", latitude=" + this.getLatitude() + ", username=" + this.getUsername() + ")";
    }
}
