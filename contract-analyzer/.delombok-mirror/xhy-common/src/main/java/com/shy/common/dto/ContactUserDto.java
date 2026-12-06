package com.shy.common.dto;

import com.shy.common.dto.bizForm.UserFormDto;
import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @Description 联系人用户
 * @createTime 2024年06月25日 16:41:00
 */
public class ContactUserDto {
    @NotNull(message = "用户信息不能为空")
    private UserFormDto user;
    @NotNull(message = "memberId不能为空")
    private Long memberId;
    @NotNull(message = "shId不能为空")
    private Integer shId;

    public ContactUserDto() {
    }

    public UserFormDto getUser() {
        return this.user;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Integer getShId() {
        return this.shId;
    }

    public void setUser(final UserFormDto user) {
        this.user = user;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof ContactUserDto)) return false;
        final ContactUserDto other = (ContactUserDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$user = this.getUser();
        final Object other$user = other.getUser();
        if (this$user == null ? other$user != null : !this$user.equals(other$user)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof ContactUserDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $user = this.getUser();
        result = result * PRIME + ($user == null ? 43 : $user.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "ContactUserDto(user=" + this.getUser() + ", memberId=" + this.getMemberId() + ", shId=" + this.getShId() + ")";
    }
}
