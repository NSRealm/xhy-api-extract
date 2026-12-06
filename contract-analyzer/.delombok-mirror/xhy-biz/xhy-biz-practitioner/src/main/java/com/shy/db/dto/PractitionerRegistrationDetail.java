package com.shy.db.dto;

import com.shy.common.dto.PractitionerInfo;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 14:41:00
 */
public class PractitionerRegistrationDetail {
    private UserDto user;
    private PractitionerInfo practitionerInfo;

    public PractitionerRegistrationDetail() {
    }

    public UserDto getUser() {
        return this.user;
    }

    public PractitionerInfo getPractitionerInfo() {
        return this.practitionerInfo;
    }

    public void setUser(final UserDto user) {
        this.user = user;
    }

    public void setPractitionerInfo(final PractitionerInfo practitionerInfo) {
        this.practitionerInfo = practitionerInfo;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof PractitionerRegistrationDetail)) return false;
        final PractitionerRegistrationDetail other = (PractitionerRegistrationDetail) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$practitionerInfo = this.getPractitionerInfo();
        final Object other$practitionerInfo = other.getPractitionerInfo();
        if (this$practitionerInfo == null ? other$practitionerInfo != null : !this$practitionerInfo.equals(other$practitionerInfo)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof PractitionerRegistrationDetail;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $practitionerInfo = this.getPractitionerInfo();
        result = result * PRIME + ($practitionerInfo == null ? 43 : $practitionerInfo.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "PractitionerRegistrationDetail(user=" + this.getUser() + ", practitionerInfo=" + this.getPractitionerInfo() + ")";
    }
}
