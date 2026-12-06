package com.shy.db.bo;

import com.shy.db.dto.SignUserFeeDto;
import java.util.List;

/**
 * @author zhaoli
 */
public class SignUpUserInfoBo {
    private Long signUserId;
    private Long userId;
    private String userName;
    private String mobile;
    private List<SignUserFeeDto> userFeeDtos;

    public SignUpUserInfoBo() {
    }

    public Long getSignUserId() {
        return this.signUserId;
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getUserName() {
        return this.userName;
    }

    public String getMobile() {
        return this.mobile;
    }

    public List<SignUserFeeDto> getUserFeeDtos() {
        return this.userFeeDtos;
    }

    public void setSignUserId(final Long signUserId) {
        this.signUserId = signUserId;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setUserName(final String userName) {
        this.userName = userName;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    public void setUserFeeDtos(final List<SignUserFeeDto> userFeeDtos) {
        this.userFeeDtos = userFeeDtos;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpUserInfoBo)) return false;
        final SignUpUserInfoBo other = (SignUpUserInfoBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signUserId = this.getSignUserId();
        final Object other$signUserId = other.getSignUserId();
        if (this$signUserId == null ? other$signUserId != null : !this$signUserId.equals(other$signUserId)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$userName = this.getUserName();
        final Object other$userName = other.getUserName();
        if (this$userName == null ? other$userName != null : !this$userName.equals(other$userName)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$userFeeDtos = this.getUserFeeDtos();
        final Object other$userFeeDtos = other.getUserFeeDtos();
        if (this$userFeeDtos == null ? other$userFeeDtos != null : !this$userFeeDtos.equals(other$userFeeDtos)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpUserInfoBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signUserId = this.getSignUserId();
        result = result * PRIME + ($signUserId == null ? 43 : $signUserId.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $userName = this.getUserName();
        result = result * PRIME + ($userName == null ? 43 : $userName.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $userFeeDtos = this.getUserFeeDtos();
        result = result * PRIME + ($userFeeDtos == null ? 43 : $userFeeDtos.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpUserInfoBo(signUserId=" + this.getSignUserId() + ", userId=" + this.getUserId() + ", userName=" + this.getUserName() + ", mobile=" + this.getMobile() + ", userFeeDtos=" + this.getUserFeeDtos() + ")";
    }
}
