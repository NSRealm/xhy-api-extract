package com.shy.open.thirdPlatform.dto;

/**
 * @author lxl
 * @Description 报名人员基本信息
 * @createTime 2023年01月10日 17:21:00
 */
public class BaseInfo {
    private Long userId;
    private String username;
    private String unit;
    private String avatar;
    private String idCard;
    private String region;
    private String undertaker;
    private String gender;
    private String organizersIntroduction;
    private Integer certId;

    public BaseInfo() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getUnit() {
        return this.unit;
    }

    public String getAvatar() {
        return this.avatar;
    }

    public String getIdCard() {
        return this.idCard;
    }

    public String getRegion() {
        return this.region;
    }

    public String getUndertaker() {
        return this.undertaker;
    }

    public String getGender() {
        return this.gender;
    }

    public String getOrganizersIntroduction() {
        return this.organizersIntroduction;
    }

    public Integer getCertId() {
        return this.certId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setUnit(final String unit) {
        this.unit = unit;
    }

    public void setAvatar(final String avatar) {
        this.avatar = avatar;
    }

    public void setIdCard(final String idCard) {
        this.idCard = idCard;
    }

    public void setRegion(final String region) {
        this.region = region;
    }

    public void setUndertaker(final String undertaker) {
        this.undertaker = undertaker;
    }

    public void setGender(final String gender) {
        this.gender = gender;
    }

    public void setOrganizersIntroduction(final String organizersIntroduction) {
        this.organizersIntroduction = organizersIntroduction;
    }

    public void setCertId(final Integer certId) {
        this.certId = certId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof BaseInfo)) return false;
        final BaseInfo other = (BaseInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$certId = this.getCertId();
        final Object other$certId = other.getCertId();
        if (this$certId == null ? other$certId != null : !this$certId.equals(other$certId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$unit = this.getUnit();
        final Object other$unit = other.getUnit();
        if (this$unit == null ? other$unit != null : !this$unit.equals(other$unit)) return false;
        final Object this$avatar = this.getAvatar();
        final Object other$avatar = other.getAvatar();
        if (this$avatar == null ? other$avatar != null : !this$avatar.equals(other$avatar)) return false;
        final Object this$idCard = this.getIdCard();
        final Object other$idCard = other.getIdCard();
        if (this$idCard == null ? other$idCard != null : !this$idCard.equals(other$idCard)) return false;
        final Object this$region = this.getRegion();
        final Object other$region = other.getRegion();
        if (this$region == null ? other$region != null : !this$region.equals(other$region)) return false;
        final Object this$undertaker = this.getUndertaker();
        final Object other$undertaker = other.getUndertaker();
        if (this$undertaker == null ? other$undertaker != null : !this$undertaker.equals(other$undertaker)) return false;
        final Object this$gender = this.getGender();
        final Object other$gender = other.getGender();
        if (this$gender == null ? other$gender != null : !this$gender.equals(other$gender)) return false;
        final Object this$organizersIntroduction = this.getOrganizersIntroduction();
        final Object other$organizersIntroduction = other.getOrganizersIntroduction();
        if (this$organizersIntroduction == null ? other$organizersIntroduction != null : !this$organizersIntroduction.equals(other$organizersIntroduction)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof BaseInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $certId = this.getCertId();
        result = result * PRIME + ($certId == null ? 43 : $certId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $unit = this.getUnit();
        result = result * PRIME + ($unit == null ? 43 : $unit.hashCode());
        final Object $avatar = this.getAvatar();
        result = result * PRIME + ($avatar == null ? 43 : $avatar.hashCode());
        final Object $idCard = this.getIdCard();
        result = result * PRIME + ($idCard == null ? 43 : $idCard.hashCode());
        final Object $region = this.getRegion();
        result = result * PRIME + ($region == null ? 43 : $region.hashCode());
        final Object $undertaker = this.getUndertaker();
        result = result * PRIME + ($undertaker == null ? 43 : $undertaker.hashCode());
        final Object $gender = this.getGender();
        result = result * PRIME + ($gender == null ? 43 : $gender.hashCode());
        final Object $organizersIntroduction = this.getOrganizersIntroduction();
        result = result * PRIME + ($organizersIntroduction == null ? 43 : $organizersIntroduction.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "BaseInfo(userId=" + this.getUserId() + ", username=" + this.getUsername() + ", unit=" + this.getUnit() + ", avatar=" + this.getAvatar() + ", idCard=" + this.getIdCard() + ", region=" + this.getRegion() + ", undertaker=" + this.getUndertaker() + ", gender=" + this.getGender() + ", organizersIntroduction=" + this.getOrganizersIntroduction() + ", certId=" + this.getCertId() + ")";
    }
}
