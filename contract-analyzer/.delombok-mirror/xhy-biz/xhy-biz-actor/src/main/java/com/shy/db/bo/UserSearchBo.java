package com.shy.db.bo;

import com.shy.common.dto.BaseSearchBo;
import com.shy.common.dto.TenantShIdBody;

/**
 * @author lxl
 * @Description 会员搜索bo
 * @createTime 2024年03月18日 11:13:00
 */
public class UserSearchBo extends BaseSearchBo implements TenantShIdBody {
    //身份
    private String identity;
    //是否登录
    private Boolean hasLogin;

    public UserSearchBo() {
    }

    public String getIdentity() {
        return this.identity;
    }

    public Boolean getHasLogin() {
        return this.hasLogin;
    }

    public void setIdentity(final String identity) {
        this.identity = identity;
    }

    public void setHasLogin(final Boolean hasLogin) {
        this.hasLogin = hasLogin;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof UserSearchBo)) return false;
        final UserSearchBo other = (UserSearchBo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$hasLogin = this.getHasLogin();
        final Object other$hasLogin = other.getHasLogin();
        if (this$hasLogin == null ? other$hasLogin != null : !this$hasLogin.equals(other$hasLogin)) return false;
        final Object this$identity = this.getIdentity();
        final Object other$identity = other.getIdentity();
        if (this$identity == null ? other$identity != null : !this$identity.equals(other$identity)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof UserSearchBo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $hasLogin = this.getHasLogin();
        result = result * PRIME + ($hasLogin == null ? 43 : $hasLogin.hashCode());
        final Object $identity = this.getIdentity();
        result = result * PRIME + ($identity == null ? 43 : $identity.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "UserSearchBo(identity=" + this.getIdentity() + ", hasLogin=" + this.getHasLogin() + ")";
    }
}
