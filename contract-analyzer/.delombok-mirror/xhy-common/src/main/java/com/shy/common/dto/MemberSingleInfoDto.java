package com.shy.common.dto;

import com.shy.common.dto.bizForm.MemberFormDto;
import javax.validation.constraints.NotNull;

/**
 * @author lxl
 * @Description 会员信息
 * @createTime 2024年06月21日 14:40:00
 */
public class MemberSingleInfoDto {
    @NotNull(message = "shId不能为空")
    private Integer shId;
    @NotNull(message = "会员信息不能为空")
    private MemberFormDto member;

    public MemberSingleInfoDto() {
    }

    public Integer getShId() {
        return this.shId;
    }

    public MemberFormDto getMember() {
        return this.member;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setMember(final MemberFormDto member) {
        this.member = member;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof MemberSingleInfoDto)) return false;
        final MemberSingleInfoDto other = (MemberSingleInfoDto) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$member = this.getMember();
        final Object other$member = other.getMember();
        if (this$member == null ? other$member != null : !this$member.equals(other$member)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof MemberSingleInfoDto;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $member = this.getMember();
        result = result * PRIME + ($member == null ? 43 : $member.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "MemberSingleInfoDto(shId=" + this.getShId() + ", member=" + this.getMember() + ")";
    }
}
