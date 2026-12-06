package com.shy.db.eleInvoice.dto.pst;

/**
 * @author lxl
 * @Description 登录电子税务局参数
 * @createTime 2025年12月18日 10:33:00
 */
public class LoginTaxBureauParam {
    private Long userId;
    private String password;

    public LoginTaxBureauParam() {
    }

    public Long getUserId() {
        return this.userId;
    }

    public String getPassword() {
        return this.password;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setPassword(final String password) {
        this.password = password;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof LoginTaxBureauParam)) return false;
        final LoginTaxBureauParam other = (LoginTaxBureauParam) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof LoginTaxBureauParam;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "LoginTaxBureauParam(userId=" + this.getUserId() + ", password=" + this.getPassword() + ")";
    }
}
