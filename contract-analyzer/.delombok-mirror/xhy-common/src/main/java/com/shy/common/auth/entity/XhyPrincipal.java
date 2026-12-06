package com.shy.common.auth.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 协会易系统登录主体
 * @createTime 2022年12月28日 17:27:00
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class XhyPrincipal implements UserDetails {
    private Long id;
    private Integer shId;
    private String username;
    private String mobile;
    /**
     * UserDetails 契约要求的方法返回值；登录主体会被序列化进 Redis 的 access:*，
     * 口令不能随会话落地，因此构造主体时置空，序列化时也忽略。
     */
    @JsonIgnore
    private String password;
    private int adminBranch;
    private Integer isAdmin;
    private Long userId;
    private Long memberId;
    private Long offerId;
    private Long companyId;
    private boolean accountNonExpired = true;
    private boolean credentialsNonExpired = true;
    private boolean accountNonLocked = true;
    private boolean enabled = true;
    private boolean isMember;
    /**
     * 1 chamberAdmin  2 user 3 zpLogin 4 provider
     */
    private int principalType;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return new ArrayList<>();
    }

    public Integer getIsAdmin() {
        return isAdmin == null ? 0 : isAdmin;
    }

    public boolean isMember() {
        return memberId != null && memberId > 0;
    }

    public Long getUserId() {
        return userId == null ? 0L : userId;
    }

    public XhyPrincipal() {
    }

    public Long getId() {
        return this.id;
    }

    public Integer getShId() {
        return this.shId;
    }

    public String getUsername() {
        return this.username;
    }

    public String getMobile() {
        return this.mobile;
    }

    /**
     * UserDetails 契约要求的方法返回值；登录主体会被序列化进 Redis 的 access:*，
     * 口令不能随会话落地，因此构造主体时置空，序列化时也忽略。
     */
    public String getPassword() {
        return this.password;
    }

    public int getAdminBranch() {
        return this.adminBranch;
    }

    public Long getMemberId() {
        return this.memberId;
    }

    public Long getOfferId() {
        return this.offerId;
    }

    public Long getCompanyId() {
        return this.companyId;
    }

    public boolean isAccountNonExpired() {
        return this.accountNonExpired;
    }

    public boolean isCredentialsNonExpired() {
        return this.credentialsNonExpired;
    }

    public boolean isAccountNonLocked() {
        return this.accountNonLocked;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    /**
     * 1 chamberAdmin  2 user 3 zpLogin 4 provider
     */
    public int getPrincipalType() {
        return this.principalType;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setShId(final Integer shId) {
        this.shId = shId;
    }

    public void setUsername(final String username) {
        this.username = username;
    }

    public void setMobile(final String mobile) {
        this.mobile = mobile;
    }

    /**
     * UserDetails 契约要求的方法返回值；登录主体会被序列化进 Redis 的 access:*，
     * 口令不能随会话落地，因此构造主体时置空，序列化时也忽略。
     */
    @JsonIgnore
    public void setPassword(final String password) {
        this.password = password;
    }

    public void setAdminBranch(final int adminBranch) {
        this.adminBranch = adminBranch;
    }

    public void setIsAdmin(final Integer isAdmin) {
        this.isAdmin = isAdmin;
    }

    public void setUserId(final Long userId) {
        this.userId = userId;
    }

    public void setMemberId(final Long memberId) {
        this.memberId = memberId;
    }

    public void setOfferId(final Long offerId) {
        this.offerId = offerId;
    }

    public void setCompanyId(final Long companyId) {
        this.companyId = companyId;
    }

    public void setAccountNonExpired(final boolean accountNonExpired) {
        this.accountNonExpired = accountNonExpired;
    }

    public void setCredentialsNonExpired(final boolean credentialsNonExpired) {
        this.credentialsNonExpired = credentialsNonExpired;
    }

    public void setAccountNonLocked(final boolean accountNonLocked) {
        this.accountNonLocked = accountNonLocked;
    }

    public void setEnabled(final boolean enabled) {
        this.enabled = enabled;
    }

    public void setMember(final boolean isMember) {
        this.isMember = isMember;
    }

    /**
     * 1 chamberAdmin  2 user 3 zpLogin 4 provider
     */
    public void setPrincipalType(final int principalType) {
        this.principalType = principalType;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof XhyPrincipal)) return false;
        final XhyPrincipal other = (XhyPrincipal) o;
        if (!other.canEqual((Object) this)) return false;
        if (this.getAdminBranch() != other.getAdminBranch()) return false;
        if (this.isAccountNonExpired() != other.isAccountNonExpired()) return false;
        if (this.isCredentialsNonExpired() != other.isCredentialsNonExpired()) return false;
        if (this.isAccountNonLocked() != other.isAccountNonLocked()) return false;
        if (this.isEnabled() != other.isEnabled()) return false;
        if (this.isMember() != other.isMember()) return false;
        if (this.getPrincipalType() != other.getPrincipalType()) return false;
        final Object this$id = this.getId();
        final Object other$id = other.getId();
        if (this$id == null ? other$id != null : !this$id.equals(other$id)) return false;
        final Object this$shId = this.getShId();
        final Object other$shId = other.getShId();
        if (this$shId == null ? other$shId != null : !this$shId.equals(other$shId)) return false;
        final Object this$isAdmin = this.getIsAdmin();
        final Object other$isAdmin = other.getIsAdmin();
        if (this$isAdmin == null ? other$isAdmin != null : !this$isAdmin.equals(other$isAdmin)) return false;
        final Object this$userId = this.getUserId();
        final Object other$userId = other.getUserId();
        if (this$userId == null ? other$userId != null : !this$userId.equals(other$userId)) return false;
        final Object this$memberId = this.getMemberId();
        final Object other$memberId = other.getMemberId();
        if (this$memberId == null ? other$memberId != null : !this$memberId.equals(other$memberId)) return false;
        final Object this$offerId = this.getOfferId();
        final Object other$offerId = other.getOfferId();
        if (this$offerId == null ? other$offerId != null : !this$offerId.equals(other$offerId)) return false;
        final Object this$companyId = this.getCompanyId();
        final Object other$companyId = other.getCompanyId();
        if (this$companyId == null ? other$companyId != null : !this$companyId.equals(other$companyId)) return false;
        final Object this$username = this.getUsername();
        final Object other$username = other.getUsername();
        if (this$username == null ? other$username != null : !this$username.equals(other$username)) return false;
        final Object this$mobile = this.getMobile();
        final Object other$mobile = other.getMobile();
        if (this$mobile == null ? other$mobile != null : !this$mobile.equals(other$mobile)) return false;
        final Object this$password = this.getPassword();
        final Object other$password = other.getPassword();
        if (this$password == null ? other$password != null : !this$password.equals(other$password)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof XhyPrincipal;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        result = result * PRIME + this.getAdminBranch();
        result = result * PRIME + (this.isAccountNonExpired() ? 79 : 97);
        result = result * PRIME + (this.isCredentialsNonExpired() ? 79 : 97);
        result = result * PRIME + (this.isAccountNonLocked() ? 79 : 97);
        result = result * PRIME + (this.isEnabled() ? 79 : 97);
        result = result * PRIME + (this.isMember() ? 79 : 97);
        result = result * PRIME + this.getPrincipalType();
        final Object $id = this.getId();
        result = result * PRIME + ($id == null ? 43 : $id.hashCode());
        final Object $shId = this.getShId();
        result = result * PRIME + ($shId == null ? 43 : $shId.hashCode());
        final Object $isAdmin = this.getIsAdmin();
        result = result * PRIME + ($isAdmin == null ? 43 : $isAdmin.hashCode());
        final Object $userId = this.getUserId();
        result = result * PRIME + ($userId == null ? 43 : $userId.hashCode());
        final Object $memberId = this.getMemberId();
        result = result * PRIME + ($memberId == null ? 43 : $memberId.hashCode());
        final Object $offerId = this.getOfferId();
        result = result * PRIME + ($offerId == null ? 43 : $offerId.hashCode());
        final Object $companyId = this.getCompanyId();
        result = result * PRIME + ($companyId == null ? 43 : $companyId.hashCode());
        final Object $username = this.getUsername();
        result = result * PRIME + ($username == null ? 43 : $username.hashCode());
        final Object $mobile = this.getMobile();
        result = result * PRIME + ($mobile == null ? 43 : $mobile.hashCode());
        final Object $password = this.getPassword();
        result = result * PRIME + ($password == null ? 43 : $password.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "XhyPrincipal(id=" + this.getId() + ", shId=" + this.getShId() + ", username=" + this.getUsername() + ", mobile=" + this.getMobile() + ", password=" + this.getPassword() + ", adminBranch=" + this.getAdminBranch() + ", isAdmin=" + this.getIsAdmin() + ", userId=" + this.getUserId() + ", memberId=" + this.getMemberId() + ", offerId=" + this.getOfferId() + ", companyId=" + this.getCompanyId() + ", accountNonExpired=" + this.isAccountNonExpired() + ", credentialsNonExpired=" + this.isCredentialsNonExpired() + ", accountNonLocked=" + this.isAccountNonLocked() + ", enabled=" + this.isEnabled() + ", isMember=" + this.isMember() + ", principalType=" + this.getPrincipalType() + ")";
    }
}
