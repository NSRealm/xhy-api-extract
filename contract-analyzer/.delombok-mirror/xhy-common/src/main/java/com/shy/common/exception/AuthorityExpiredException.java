package com.shy.common.exception;

/**
 * @author lxl
 * @Description 认证过期
 * @createTime 2023年03月28日 14:13:00
 */
public class AuthorityExpiredException extends RuntimeException{

    public AuthorityExpiredException() {
        super("登录过期");
    }

    public AuthorityExpiredException(String message) {
        super(message);
    }
}
