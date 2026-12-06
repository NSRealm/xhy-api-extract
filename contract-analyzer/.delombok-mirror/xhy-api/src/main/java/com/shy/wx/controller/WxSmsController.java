package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.TokenRateLimit;
import com.shy.common.enums.Constants;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.sms.MailUtil;
import com.shy.common.util.*;
import com.shy.db.dto.LoginByEmailDto;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyShortLink;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author Eric
 * 短信服务类
 */
@RestController
@RequestMapping("${minaCp.name}/wx")
public class WxSmsController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxSmsController.class);
    @Resource
    private SmsService smsService;
    @Resource
    private RedisUtil redisUtil;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserService userService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private ApplicationContext applicationContext;
    @Autowired
    private MailUtil mailUtil;
    @Autowired
    private DescribeCaptchaResult describeCaptchaResult;
    @Autowired
    private ShortLinkService shortLinkService;

    // 发送短信验证码（图形验证 + 手机号锁定之外，叠加按 token 频控防批量轰炸）
    @TokenRateLimit(limit = 5, window = 60, key = "smsSend")
    @GetMapping("/sms/send")
    public Object sendSms(@RequestParam Integer shId, @RequestUser(false) Long userId, @RequestParam String mobile, @RequestParam String t, String ticket, HttpServletRequest request) {
        describeCaptchaResult.checkSlid(ticket, "", 3);
        if (mobile.startsWith("+")) {
            mobile = mobile.substring(1);
        }
        if (redisUtil.hasKey(Constants.MINA_MOBILE_LOCKED + mobile)) {
            log.error("短信验证码错误次数过多，手机号:{}已被锁定", mobile);
            return ResponseUtil.fail(438, "验证码错误次数过多，手机号已被锁定，请稍后再试！");
        }
        String code = smsService.sendVerifyCode(mobile, shId, userId);
        redisUtil.set(Constants.REDIS_SMS_CODE_PREFIX + mobile, code, 300);
        return ResponseUtil.ok();
    }

    /**
     * 给电话绑定的邮箱地址发送验证码
     *
     * @param mobile 区号-手机号
     * @param shId   商会id
     * @return 验证码
     */
    @Operation(summary = "给电话绑定的邮箱地址发送验证码")
    @GetMapping("/mail/send")
    @ApiDeprecated(version = "2.8.6")
    public Object sendMail(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam String mobile) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/sms/checkCode")
    public Object checkCode(Integer shId, String openid, String mobile, String verifyCode) {
        if (shId == null || openid == null || mobile == null || verifyCode == null) {
            return ResponseUtil.badArgument();
        }
        Object code = redisUtil.get(Constants.REDIS_SMS_CODE_PREFIX + mobile);
        if (code == null || !code.toString().equals(verifyCode)) {
            return ResponseUtil.fail(-1, "验证码错误！");
        }
        return ResponseUtil.ok();
    }

    /**
     * 给电话绑定的邮箱地址发送验证码
     *
     * @param email  邮箱地址
     * @param shId   商会id
     */
    @Operation(summary = "给邮箱地址发送验证码")
    @TokenRateLimit(limit = 5, window = 60, key = "mailSend")
    @GetMapping("/mail/sendByEmail")
    public Object sendMailByEmail(@RequestParam Integer shId, @RequestUser(false) Long userId, @RequestParam String email) {
        // 只给「已绑定在该租户用户上」的邮箱发信：接口允许免登录调用，
        // 不限制邮箱归属就会被当成任意地址的发信器（验证码轰炸）
        if (userService.findByEmail(shId, email).isEmpty()) {
            // 与正常发信返回一致，避免调用方通过响应差异探测邮箱是否已注册
            return ResponseUtil.ok();
        }
        String code = mailUtil.sendVerifyCode(email);
        redisUtil.set(Constants.REDIS_EMAIL_CODE_PREFIX + email, code, 300);
        return ResponseUtil.ok();
    }

    /**
     * 根据邮箱验证码登陆
     *
     * @param loginByEmailDto 邮箱验证登录实体
     * @return 登录结果
     */
    @PostMapping("/mail/loginByEmailCode")
    @ApiDeprecated(version = "3.0.8")
    @Operation(summary = "根据邮箱验证码登陆")
    public Object loginByEmailCode(@Validated @RequestBody LoginByEmailDto loginByEmailDto) {
        return ResponseUtil.levelUp();
    }

    /**
     * 邮箱绑定用户信息
     *
     * @param loginByEmailDto 邮箱验证登录实体
     * @return 登录结果
     */
    @PostMapping("/mail/submitUserInfo")
    @Operation(summary = "邮箱绑定用户信息")
    public Object submitUserInfo(@Validated @RequestBody LoginByEmailDto loginByEmailDto) {
        Map<String, Object> map = memberUserService.submitUserInfo(loginByEmailDto);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getShortLink")
    @Operation(summary = "获取小程序页面短链接")
    public Object getShortLink(@RequestParam Integer shId, @RequestParam String pagePath, @RequestParam String query) {
        String shortLink = shortLinkService.genShortLink(shId, pagePath, query);
        return ResponseUtil.ok(shortLink);
    }

    @PostMapping("getMinaSchema")
    @Operation(summary = "短链换取小程序scheme码")
    public Object getMinaSchema(@RequestParam String id) {
        XhyShortLink link = shortLinkService.getById(id);
        AssertUtils.error(link == null, "未找到短链信息！");
        String profile = applicationContext.getEnvironment().getActiveProfiles()[0];
        if ("prod".equals(profile)) {
            String clientIp = IpUtil.getClientIp();
            String key = Constants.SMS_LINK_SCHEMA_LIMIT + clientIp;
            Object lc = redisUtil.get(key);
            if (lc != null && Integer.parseInt(lc.toString()) > 100) {
                return ResponseUtil.fail(456, "请求过于频繁！");
            } else {
                if (lc == null) {
                    redisUtil.set(key, 1, 60);
                } else {
                    redisUtil.incr(key, 1);
                    redisUtil.expire(key, redisUtil.getExpire(key));
                }
            }
        }
        TkChamber chamber = chamberService.findById(link.getShId());
        if (chamber == null) {
            return ResponseUtil.fail(456, "请求数据不存在！");
        }
        String scheme = wxQrCodeUtil.genScheme(chamber.getAppid(), chamber.getSecret(), link.getPagePath(), link.getQuery());
        Map<String, Object> map = new HashMap<>(2);
        map.put("scheme", scheme);
        map.put("chamberName", chamber.getName());
        return ResponseUtil.ok(map);
    }
}
