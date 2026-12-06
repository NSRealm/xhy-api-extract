package com.shy.common.dto;

import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 个人信息 带从业信息
 * @createTime 2024年06月21日 14:42:00
 */
public class UserPractitionerDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    private Long companyMemberId;
    private Long companyId;
    @NotNull(message = "user不能为空")
    private UserFormDto user;
    private List<PractitionerInfo> practitionerInfos;

    public UserPractitionerDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public Long getCompanyMemberId() {
        return this.companyMemberId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public List<PractitionerInfo> getPractitionerInfos() {
        return this.practitionerInfos;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setCompanyMemberId(final Long companyMemberId) {
        this.companyMemberId = companyMemberId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setPractitionerInfos(final List<PractitionerInfo> practitionerInfos) {
        this.practitionerInfos = practitionerInfos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserPractitionerDto)) return false;
        final UserPractitionerDto other = (UserPractitionerDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyMemberId = this.getCompanyMemberId();
        final Object other$companyMemberId = other.getCompanyMemberId();
        if (this$companyMemberId == null ? other$companyMemberId != null : !this$companyMemberId.equals(other$companyMemberId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$practitionerInfos = this.getPractitionerInfos();
        final Object other$practitionerInfos = other.getPractitionerInfos();
        if (this$practitionerInfos == null ? other$practitionerInfos != null : !this$practitionerInfos.equals(other$practitionerInfos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserPractitionerDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyMemberId = this.getCompanyMemberId();
        result = result * PRIME + ($companyMemberId == null ? 43 : $companyMemberId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $practitionerInfos = this.getPractitionerInfos();
        result = result * PRIME + ($practitionerInfos == null ? 43 : $practitionerInfos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserPractitionerDto(shId=" + this.getShId() + ", companyMemberId=" + this.getCompanyMemberId() + ", companyId=" + this.getCompanyId() + ", user=" + this.getUser() + ", practitionerInfos=" + this.getPractitionerInfos() + ")";
    }
}
