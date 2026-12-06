package com.shy.login.service;

import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.util.AESUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.MemberUserService;
import com.shy.db.util.TokenGenerator;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 会员/单位登录响应组装：统一 token、协会、用户、z-token 的写法，避免 MMS 各登录入口各拼一份。
 */
@Service
public class MemberLoginResponseService {

    @Resource
    private TokenGenerator tokenGenerator;
    @Resource
    private MemberUserService memberUserService;

    /**
     * 会员登录：USER token + 协会 + 用户 + z-token。
     */
    public void putUserLogin(Map<String, Object> result, XhyUser user, TkChamber chamber) {
        memberUserService.disposeJobNameForWxUserInfo(user);
        AccessToken token = tokenGenerator.getToken(user.getId(), PrincipalType.USER);
        result.put("token", token.getTokenValue());
        result.put("chamber", chamber);
        result.put("users", user);
        result.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
    }

    /**
     * 单位登录：COMPANY token + 协会 + 负责人/单位/成员 + z-token。
     */
    public void putCompanyLogin(Map<String, Object> result, XhyCompany company, TkChamber chamber,
                                XhyUser user, XhyMember member) {
        AccessToken token = tokenGenerator.getToken(company.getId(), PrincipalType.COMPANY,
                user != null ? user.getId() : null);
        result.put("token", token.getTokenValue());
        result.put("chamber", chamber);
        result.put("users", user);
        result.put("company", company);
        result.put("member", member);
        result.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
    }
}
