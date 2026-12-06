package com.shy.db.dto;

/**
 * @author lxl
 * @Description 用户报名的会员相关信息
 * @createTime 2023年02月23日 14:13:00
 */
public class SignUpMemberInfo {
    private Integer roleCode;
    private Long memberId;

    SignUpMemberInfo(final Integer roleCode, final Long memberId) {
        this.roleCode = roleCode;
        this.memberId = memberId;
    }


    public static class SignUpMemberInfoBuilder {
        private Integer roleCode;
        private Long memberId;

        SignUpMemberInfoBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public SignUpMemberInfo.SignUpMemberInfoBuilder roleCode(final Integer roleCode) {
            this.roleCode = roleCode;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public SignUpMemberInfo.SignUpMemberInfoBuilder memberId(final Long memberId) {
            this.memberId = memberId;
            return this;
        }

        public SignUpMemberInfo build() {
            return new SignUpMemberInfo(this.roleCode, this.memberId);
        }

        @Override
        public String toString() {
            return "SignUpMemberInfo.SignUpMemberInfoBuilder(roleCode=" + this.roleCode + ", memberId=" + this.memberId + ")";
        }
    }

    public static SignUpMemberInfo.SignUpMemberInfoBuilder builder() {
        return new SignUpMemberInfo.SignUpMemberInfoBuilder();
    }

    public Integer getRoleCode() {
        return this.roleCode;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public void setRoleCode(final Integer roleCode) {
        this.roleCode = roleCode;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpMemberInfo)) return false;
        final SignUpMemberInfo other = (SignUpMemberInfo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$roleCode = this.getRoleCode();
        final Object other$roleCode = other.getRoleCode();
        if (this$roleCode == null ? other$roleCode != null : !this$roleCode.equals(other$roleCode)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpMemberInfo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $roleCode = this.getRoleCode();
        result = result * PRIME + ($roleCode == null ? 43 : $roleCode.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpMemberInfo(roleCode=" + this.getRoleCode() + ", memberId=" + this.getMemberId() + ")";
    }
}
