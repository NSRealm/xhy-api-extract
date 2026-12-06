package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.auth.entity.AccessToken;
import com.shy.common.auth.entity.PrincipalType;
import com.shy.common.util.AESUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpOpenAccount;
import com.shy.db.service.ChamberService;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.OpenAccountService;
import com.shy.db.service.ThirdTicketLoginService;
import com.shy.db.service.UserService;
import com.shy.db.util.TokenGenerator;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ThirdTicketLoginServiceImpl implements ThirdTicketLoginService {

    private static final Logger logger = LoggerFactory.getLogger(ThirdTicketLoginServiceImpl.class);

    /** 第三方 ticket 自动登录允许的协会 shId，多个逗号分隔，Nacos: open.third.ticketLogin.shIds */
    @Value("${open.third.ticketLogin.shIds:}")
    private String thirdTicketLoginShIds;

    @Value("${open.third.url.sdsyjxyyxh:}")
    private String sdsyjxyyxhBaseInfoUrl;

    @Autowired
    private OpenAccountService openAccountService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private TokenGenerator tokenGenerator;

    @Override
    public XhyUser loginForWx(String ticket, String clientId, String openId) {
        validateOpenId(openId);
        ThirdTicketContext context = prepareThirdTicketLogin(clientId);
        String mobile = resolveMobileByTicket(ticket, context);
        return doWxLogin(context.getShId(), openId, mobile);
    }

    @Override
    public Map<String, Object> loginForMms(String ticket, String clientId) {
        ThirdTicketContext context = prepareThirdTicketLogin(clientId);
        String mobile = resolveMobileByTicket(ticket, context);
        return doMmsLogin(context.getShId(), mobile);
    }

    /**
     * 根据 clientId 查开放账号，取 Nacos 白名单内且账号已授权的 shId
     */
    private ThirdTicketContext prepareThirdTicketLogin(String clientId) {
        if (StringUtils.isBlank(clientId)) {
            throw new ValidateException("clientId不能为空");
        }
        ZpOpenAccount openAccount = openAccountService.getByAppId(clientId);
        List<Integer> shIds = openAccount.getShIds();
        if (CollUtil.isEmpty(shIds)) {
            throw new ValidateException("无访问权限-413");
        }
        Integer shId = resolveSupportedShId(shIds);
        return new ThirdTicketContext(shId, openAccount);
    }

    /**
     * 从开放账号 shIds 中解析出在 Nacos 白名单内的协会 id
     */
    private Integer resolveSupportedShId(List<Integer> shIds) {
        List<Integer> allowedShIds = getThirdTicketLoginShIdList();
        if (CollUtil.isEmpty(allowedShIds)) {
            throw new ValidateException("第三方登录配置缺失");
        }
        for (Integer shId : shIds) {
            if (shId != null && allowedShIds.contains(shId)) {
                return shId;
            }
        }
        throw new ValidateException("不支持该渠道的自动登录");
    }

    private List<Integer> getThirdTicketLoginShIdList() {
        if (StringUtils.isBlank(thirdTicketLoginShIds)) {
            return Collections.emptyList();
        }
        List<Integer> shIdList = new ArrayList<>();
        for (String part : thirdTicketLoginShIds.split(",")) {
            String trimmed = part.trim();
            if (StringUtils.isBlank(trimmed)) {
                continue;
            }
            try {
                shIdList.add(Integer.parseInt(trimmed));
            } catch (NumberFormatException e) {
                logger.warn("open.third.ticketLogin.shIds 配置项无效: {}", trimmed);
            }
        }
        return shIdList;
    }

    private void validateShIdForThirdTicket(Integer shId) {
        if (shId == null || !getThirdTicketLoginShIdList().contains(shId)) {
            throw new ValidateException("不支持该渠道的自动登录");
        }
    }

    private void validateOpenId(String openId) {
        if (StringUtils.isBlank(openId)) {
            throw new ValidateException("openId不能为空");
        }
    }

    private String getThirdUserInfoUrl(Integer shId) {
        validateShIdForThirdTicket(shId);
        if (StringUtils.isBlank(sdsyjxyyxhBaseInfoUrl)) {
            throw new ValidateException("第三方登录配置缺失");
        }
        return sdsyjxyyxhBaseInfoUrl;
    }

    /**
     * 根据 ticket 调用第三方接口换取手机号
     */
    private String resolveMobileByTicket(String ticket, ThirdTicketContext context) {
        if (StringUtils.isBlank(ticket)) {
            throw new ValidateException("ticket不能为空");
        }
        Integer shId = context.getShId();
        ZpOpenAccount openAccount = context.getOpenAccount();
        String baseInfoUrl = getThirdUserInfoUrl(shId);

        String url = baseInfoUrl
                + "?ticket=" + ticket
                + "&clientId=" + openAccount.getAppId()
                + "&secret=" + openAccount.getAppSecret();
        String body;
        try {
            body = HttpUtil.createGet(url).timeout(10000).execute().body();
        } catch (Exception e) {
            logger.error("调用第三方用户信息接口失败, shId={}, clientId={}", shId, openAccount.getAppId(), e);
            throw new ValidateException("获取第三方用户信息失败");
        }

        JSONObject jsonObject = JSON.parseObject(body);
        if (jsonObject == null) {
            throw new ValidateException("获取第三方用户信息失败");
        }
        Integer errno = jsonObject.getInteger("errno");
        if (errno == null || errno != 0) {
            logger.warn("第三方用户信息接口返回失败, shId={}, clientId={}, errmsg={}",
                    shId, openAccount.getAppId(), jsonObject.getString("errmsg"));
            throw new ValidateException(StringUtils.defaultIfBlank(jsonObject.getString("errmsg"), "获取第三方用户信息失败"));
        }
        JSONObject data = jsonObject.getJSONObject("data");
        String mobile = data == null ? null : data.getString("mobile");
        if (StringUtils.isBlank(mobile)) {
            throw new ValidateException("未获取到用户手机号");
        }
        if (mobile.startsWith("+")) {
            mobile = mobile.substring(1);
        }
        logger.info("第三方ticket登录解析手机号成功, shId={}, clientId={}, mobile={}",
                shId, openAccount.getAppId(), StrUtil.hide(mobile, 3, 7));
        return mobile;
    }

    private XhyUser doWxLogin(Integer shId, String openId, String mobile) {
        XhyUser user = memberUserService.getOneByMobile(shId, mobile);
        if (user == null) {
            user = userService.createUserByAuthMobile(shId, mobile);
        }
        memberUserService.disposeJobNameForWxUserInfo(user);
        memberUserService.userClaim(shId, openId, user);
        loginService.updateMobileByOpenId(mobile, openId);
        return user;
    }

    private Map<String, Object> doMmsLogin(Integer shId, String mobile) {
        XhyUser user = memberUserService.getOneByMobile(shId, mobile);
        if (user == null) {
            user = userService.createUserByAuthMobile(shId, mobile);
            memberUserService.setMemberInfos(user);
        }
        memberUserService.disposeJobNameForWxUserInfo(user);

        Map<String, Object> res = new HashMap<>(4);
        TkChamber chamber = chamberService.findById(shId);
        AccessToken accessToken = tokenGenerator.getToken(user.getId(), PrincipalType.USER);
        res.put("token", accessToken.getTokenValue());
        res.put("chamber", chamber);
        res.put("users", user);
        res.put("z-token", AESUtil.aesEncrypt(chamber.getId().toString()));
        return res;
    }

    private static class ThirdTicketContext {
        private final Integer shId;
        private final ZpOpenAccount openAccount;

        ThirdTicketContext(Integer shId, ZpOpenAccount openAccount) {
            this.shId = shId;
            this.openAccount = openAccount;
        }

        Integer getShId() {
            return shId;
        }

        ZpOpenAccount getOpenAccount() {
            return openAccount;
        }
    }
}
