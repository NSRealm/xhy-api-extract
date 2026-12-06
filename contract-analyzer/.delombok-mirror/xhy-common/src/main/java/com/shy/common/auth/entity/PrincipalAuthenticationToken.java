package com.shy.common.auth.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;

/**
 * @author lxl
 * @Description 当前登录主体认证信息
 * @createTime 2022年12月28日 14:30:00
 */
public class PrincipalAuthenticationToken implements Authentication {

    private XhyPrincipal principal;
    private String tokenValue;
    private boolean authenticated;

    public PrincipalAuthenticationToken() {
    }

    public PrincipalAuthenticationToken(XhyPrincipal principal, String tokenValue) {
        this();
        this.principal = principal;
        this.tokenValue = tokenValue;
        authenticated = true;
    }

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return new ArrayList<>();
    }

    @Override
    @JsonIgnore
    public Object getCredentials() {
        return tokenValue;
    }

    @Override
    @JsonIgnore
    public Object getDetails() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    @Override
    public boolean isAuthenticated() {
        return this.authenticated;
    }

    @Override
    public void setAuthenticated(boolean isAuthenticated) throws IllegalArgumentException {
        this.authenticated = isAuthenticated;
    }

    @Override
    @JsonIgnore
    public String getName() {
        return ((XhyPrincipal) this.getPrincipal()).getUsername();
    }

    public void setPrincipal(XhyPrincipal principal) {
        this.principal = principal;
    }

    public String getTokenValue() {
        return tokenValue;
    }

    public void setTokenValue(String tokenValue) {
        this.tokenValue = tokenValue;
    }
}
