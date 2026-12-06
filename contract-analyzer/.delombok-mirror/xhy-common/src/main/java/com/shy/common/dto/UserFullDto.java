package com.shy.common.dto;

import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lxl
 * @Description 个人详情 包含个人信息 专家信息 从业信息
 * @createTime 2024年06月21日 14:42:00
 */
public class UserFullDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "user不能为空")
    private UserFormDto user;
    @NotNull(message = "expert不能为空")
    private ExpertFormDto expert;
    private Long companyId;

    public UserFullDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public ExpertFormDto getExpert() {
        return this.expert;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setExpert(final ExpertFormDto expert) {
        this.expert = expert;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserFullDto)) return false;
        final UserFullDto other = (UserFullDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        final Object this$expert = this.getExpert();
        final Object other$expert = other.getExpert();
        if (this$expert == null ? other$expert != null : !this$expert.equals(other$expert)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserFullDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        final Object $expert = this.getExpert();
        result = result * PRIME + ($expert == null ? 43 : $expert.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserFullDto(shId=" + this.getShId() + ", user=" + this.getUser() + ", expert=" + this.getExpert() + ", companyId=" + this.getCompanyId() + ")";
    }
}
