package com.shy.qr.controller;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.NumberUtil;
import com.shy.common.dto.CompanyRegisterDto;
import com.shy.common.enums.Constants;
import com.shy.common.login.EmailCodeGuard;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.*;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.*;
import com.shy.login.service.MemberLoginResponseService;
import com.shy.login.service.LoginGuardService;
import com.shy.login.service.SmsCodeScene;
import com.shy.qr.dto.QrCreateRequest;
import com.shy.qr.service.QrLoginService;
import io.swagger.v3.oas.annotations.Operation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2021/10/12
 */
@RestController
@RequestMapping("qr")
public class MmsQrController {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private LoginGuardService loginGuardService;
    @Autowired
    private MemberLoginResponseService memberLoginResponseService;
    @Autowired
    private EmailCodeGuard emailCodeGuard;
    @Resource
    private QrLoginService qrLoginService;

    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private DescribeCaptchaResult describeCaptchaResult;
    @Resource
    private MemberService memberService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private ThirdTicketLoginService thirdTicketLoginService;

    /**
     * 第三方 ticket 跳转自动登录（山东省研究型医院学会）
     */
    @PostMapping("/thirdTicketLogin")
    @Operation(summary = "第三方ticket自动登录")
    @DataSource(DataSourceType.WRITE)
    public Object thirdTicketLogin(@RequestParam String ticket, @RequestParam String clientId) {
        try {
            Map<String, Object> res = thirdTicketLoginService.loginForMms(ticket, clientId);
            return ResponseUtil.ok(res);
        } catch (ValidateException e) {
            logger.warn("第三方ticket登录失败: {}", e.getMessage());
            return ResponseUtil.fail(567, e.getMessage());
        } catch (Exception e) {
            logger.error("第三方ticket登录异常", e);
            return ResponseUtil.fail(567, "自动登录失败");
        }
    }

    /**
     * 生成小程序码
     *
     * @param anti     安全检验参数
     * @param shId 协会id
     * @return
     */
    @GetMapping("/minaCode")
    public Object qrCode(@RequestParam(name = "anti") String anti, @RequestParam Integer shId) {
        logger.info("anti:{}", anti);
        Map<String, Object> ticket = qrLoginService.create(QrCreateRequest.legacyMms(shId, anti));
        Map<String, Object> res = new HashMap<>(3);
        res.put("ticket", ticket.get("ticket"));
        res.put("qrUrl", ticket.get("qrUrl"));
        res.put("isMinaCode", ticket.get("isMinaCode"));
        return ResponseUtil.ok(res);
    }


    @PostMapping("/loginByCode")
    @Operation(summary = "mms验证码登录")
    @DataSource(DataSourceType.WRITE)
    public Object loginByCode(@RequestParam Integer shId, @RequestParam String verifyCode, @RequestParam String mobile,
                              String tcTicket, String tcRandStr, HttpServletRequest request) {
//        describeCaptchaResult.checkSlid(tcTicket, tcRandStr, request, 3);
        loginGuardService.verifySms(SmsCodeScene.MMS_LOGIN, mobile, verifyCode);
        // 保持原行为：验证通过后、查/建用户前消费验证码
        loginGuardService.clearSms(SmsCodeScene.MMS_LOGIN, mobile);

        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        if (user == null) {
            // 不存在就用这个手机号创建一个用户登录mms
            user = userService.createUserByAuthMobile(shId, mobile);
            memberUserService.setMemberInfos(user);
        }

        Map<String, Object> res = new HashMap<>();
        TkChamber chamber = chamberService.findById(shId);
        memberLoginResponseService.putUserLogin(res, user, chamber);

        return ResponseUtil.ok(res);
    }

    @PostMapping("companyRegister")
    @Operation(summary = "mms单位注册")
    public Object companyRegister(@RequestBody @Validated CompanyRegisterDto companyRegisterDto){
        MemberUserService.companyRegister(companyRegisterDto);
        return ResponseUtil.ok();
    }


    @PostMapping("/loginByEmail")
    @Operation(summary = "mmsEmail验证码登录")
    @DataSource(DataSourceType.WRITE)
    public Object loginByEmail(@RequestParam Integer shId, @RequestParam String verifyCode, @RequestParam String email,
                              HttpServletRequest request) {
//        describeCaptchaResult.checkSlid(tcTicket, tcRandStr, request, 3);
        emailCodeGuard.verify(email, verifyCode, true);

        XhyUser user = MemberUserService.getOneByEmail(shId, email);
        if (user == null) {
            return ResponseUtil.fail(456, "未找到用户信息！");
        }

        memberUserService.setMemberInfos(user);

        Map<String, Object> res = new HashMap<>();
        TkChamber chamber = chamberService.findById(shId);
        memberLoginResponseService.putUserLogin(res, user, chamber);

        emailCodeGuard.clear(email, true);

        return ResponseUtil.ok(res);
    }

    @PostMapping("loginByPassword")
    @Operation(summary = "mms密码登录")
    @DataSource(DataSourceType.WRITE)
    public Object loginByPassword(@RequestParam Integer shId, @RequestParam String password, @RequestParam String account,
                              String tcTicket, String tcRandStr) {
        //非生产直接放行
        if (Constants.isProd()) {
            describeCaptchaResult.checkSlid(tcTicket, tcRandStr, 1);
        }

        Map<String, Object> res;
        if(NumberUtil.isNumber(account)){
            //如果账号是全数字，则默认为手机号登录，否则认为是公司名称
            res = loginByMobileAndPassword(shId, password, account);
        }else{
            res = loginByCompanyAndPassword(shId, password, account);
        }

        return ResponseUtil.ok(res);
    }

    @DataSource(DataSourceType.WRITE)
    public Map<String, Object> loginByCompanyAndPassword(Integer shId, String password, String companyName) {
        loginGuardService.checkCompanyPassword(companyName);

        XhyCompany company = companyService.getExistByCompanyName(shId, companyName);
        if (company == null) {
            throw new ValidateException("单位名称不存在！");
        }
        boolean equals = password.equals(AESUtil.aesDecrypt(company.getPassword()));

        if (!equals) {
            loginGuardService.failCompanyPassword(companyName);
            throw new ValidateException("密码错误！");
        }
        loginGuardService.clearCompanyPassword(companyName);

        Map<String, Object> res = new HashMap<>();
        TkChamber chamber = chamberService.findById(shId);
        //获取负责人信息
        XhyUser user = userService.getById(company.getAdminId());
        memberLoginResponseService.putCompanyLogin(res, company, chamber, user,
                memberService.getByCompanyId(company.getId()));

        return res;
    }

    @DataSource(DataSourceType.WRITE)
    public Map<String, Object> loginByMobileAndPassword(Integer shId, String password, String mobile) {
        loginGuardService.checkMmsMobilePassword(mobile);

        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        if (user == null) {
            loginGuardService.failMmsMobilePassword(mobile);
            throw new ValidateException("账号或者密码错误！");
        }
        if(!userService.encrypt(password).equals(user.getPassword())){
            loginGuardService.failMmsMobilePassword(mobile);
            throw new ValidateException("账号或者密码错误！");
        }
        loginGuardService.clearMmsMobilePassword(mobile);

        Map<String, Object> res = new HashMap<>();
        TkChamber chamber = chamberService.findById(shId);
        memberLoginResponseService.putUserLogin(res, user, chamber);

        return res;
    }
}
