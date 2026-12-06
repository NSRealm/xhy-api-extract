package com.shy.common.auth.entity;

import java.io.Serializable;

/**
 * @author lxl
 * @Description 存储token值以及当前登录主体信息
 * @createTime 2022年12月27日 18:15:00
 */
public class AccessToken implements Serializable {

    private String tokenValue;

    private PrincipalAuthenticationToken authentication;

    public PrincipalAuthenticationToken getAuthentication() {
        return authentication;
    }

    public void setAuthentication(PrincipalAuthenticationToken authentication) {
        this.authentication = authentication;
    }
    public String getTokenValue(){
        return tokenValue;
    }

    public void setTokenValue(String tokenValue) {
        this.tokenValue = tokenValue;
    }

}
