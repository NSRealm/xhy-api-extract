package com.shy.common.auth.filter;

import org.springframework.security.authentication.AbstractAuthenticationToken;

import java.util.Collections;

/**
 * @author lxl
 * @date 2022/4/22
 * @desc
 */
public class BearAuthentication extends AbstractAuthenticationToken {

    private final String token;

    public BearAuthentication(String token) {
        super(Collections.emptyList());
        this.token = token;
    }

    public String getToken() {
        return this.token;
    }

    @Override
    public Object getCredentials() {
        return this.getToken();
    }

    @Override
    public Object getPrincipal() {
        return this.getToken();
    }
}
