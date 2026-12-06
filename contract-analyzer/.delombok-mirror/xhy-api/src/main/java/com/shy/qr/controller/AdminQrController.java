package com.shy.qr.controller;

import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.UserService;
import com.shy.qr.dto.QrCreateRequest;
import com.shy.qr.service.QrLoginService;
import com.shy.qr.util.AntiUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

/**
 * 旧 console 扫码登录入口：只做参数绑定，票生命周期统一在 QrLoginService。
 */
@RestController
public class AdminQrController {

    @Resource
    private RedisUtil redisUtil;
    @Resource
    private UserService userService;
    @Resource
    private QrLoginService qrLoginService;

    /**
     * 生成二维码（旧 console）。
     */
    @GetMapping("qr/qrCode")
    public Object qrCode(@RequestParam(name = "anti") String anti,
                         @RequestParam(defaultValue = "1") Integer actionId) {
        Map<String, Object> ticket = qrLoginService.create(QrCreateRequest.legacyConsole(actionId, anti));
        Map<String, Object> res = new HashMap<>(2);
        res.put("ticket", ticket.get("ticket"));
        res.put("qrUrl", ticket.get("qrUrl"));
        return ResponseUtil.ok(res);
    }

    /**
     * 轮询用户扫码状态（旧 console）：无 pollSecret，保留旧消费语义。
     */
    @PostMapping("qr/qrStatus/{ticket}")
    public Object qrStatus(@PathVariable String ticket, @RequestParam String anti) {
        return ResponseUtil.ok(qrLoginService.statusLegacy(ticket, anti));
    }

    /**
     * 验证码登录校验手机号。
     */
    @PostMapping("qr/checkMobile")
    public Object checkMobile(@RequestParam String anti, @RequestParam String mobile, @RequestParam Integer shId) {
        AntiUtil.checkAnti(anti, redisUtil);
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(shId, mobile);
        if (user == null) {
            return ResponseUtil.fail(456, "手机号不存在！");
        }
        return ResponseUtil.ok();
    }
}
