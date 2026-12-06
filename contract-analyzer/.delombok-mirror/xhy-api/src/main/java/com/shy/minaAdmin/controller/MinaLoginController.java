package com.shy.minaAdmin.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.WXUtils;
import com.shy.login.service.AdminLoginService;
import com.shy.login.service.AdminLoginService.AdminChannel;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@RestController
@RequestMapping("minaAdmin")
@Tag(name= "登录api")
public class MinaLoginController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${mina.admin.appId}")
    private String appId;
    @Value("${mina.admin.appSecret}")
    private String appSecret;
    @Autowired
    private AdminLoginService adminLoginService;

    /**
     * 验证码登录校验手机号
     *
     * @param mobile
     * @param chamberName
     * @return
     */
    @PostMapping("checkMobile")
    public Object checkMobile(@RequestParam String mobile, @RequestParam String chamberName) {
        adminLoginService.checkMobile(mobile, chamberName);
        return ResponseUtil.ok();
    }

    @PostMapping("loginByVerifyCode")
    public Object loginByVerifyCode(@RequestParam String mobile, @RequestParam String verifyCode, @RequestParam String chamberName) {
        return ResponseUtil.ok(adminLoginService.loginByVerifyCode(AdminChannel.MINA_CONSOLE, mobile, verifyCode, chamberName));
    }

    // 商家登录
    @PostMapping("/provider/login")
    public Object providerLogin() {
        return ResponseUtil.unSupport();
    }

    @GetMapping("wx/login")
    public Object wxLogin(@RequestParam String jsCode) {
        String openId = WXUtils.getOpenId(appId, appSecret, jsCode);
        return ResponseUtil.ok(openId);
    }

    @GetMapping("ticket/login")
    public Object ticketLogin(@RequestParam String ticket) {
        return ResponseUtil.ok(adminLoginService.loginByTicket(ticket));
    }

    @PostMapping("switchIdentity")
    public Object switchIdentity(@RequestParam Integer shId, @RequestParam Integer branchId, @RequestUser Long userId) {
        return ResponseUtil.ok(adminLoginService.switchIdentity(AdminChannel.MINA_CONSOLE,
                shId, branchId, userId, null));
    }

}
