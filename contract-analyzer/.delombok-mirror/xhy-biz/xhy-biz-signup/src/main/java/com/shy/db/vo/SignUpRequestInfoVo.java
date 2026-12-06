package com.shy.db.vo;

import com.shy.db.entity.XhySignUpUser;
import java.util.List;

public class SignUpRequestInfoVo {
    private List<XhySignUpUser> signUpUserList;

    public SignUpRequestInfoVo() {
    }

    public List<XhySignUpUser> getSignUpUserList() {
        return this.signUpUserList;
    }

    public void setSignUpUserList(final List<XhySignUpUser> signUpUserList) {
        this.signUpUserList = signUpUserList;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof SignUpRequestInfoVo)) return false;
        final SignUpRequestInfoVo other = (SignUpRequestInfoVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$signUpUserList = this.getSignUpUserList();
        final Object other$signUpUserList = other.getSignUpUserList();
        if (this$signUpUserList == null ? other$signUpUserList != null : !this$signUpUserList.equals(other$signUpUserList)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof SignUpRequestInfoVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $signUpUserList = this.getSignUpUserList();
        result = result * PRIME + ($signUpUserList == null ? 43 : $signUpUserList.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "SignUpRequestInfoVo(signUpUserList=" + this.getSignUpUserList() + ")";
    }
}
