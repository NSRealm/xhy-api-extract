package com.shy.db.service;

import com.shy.db.entity.XhyUser;

import java.util.Map;

/**
 * 第三方 ticket 跳转自动登录
 */
public interface ThirdTicketLoginService {

    /**
     * 小程序端：ticket 换手机号并完成 openId 绑定登录
     */
    XhyUser loginForWx(String ticket, String clientId, String openId);

    /**
     * MMS 端：ticket 换手机号并返回 token 登录信息
     */
    Map<String, Object> loginForMms(String ticket, String clientId);
}
