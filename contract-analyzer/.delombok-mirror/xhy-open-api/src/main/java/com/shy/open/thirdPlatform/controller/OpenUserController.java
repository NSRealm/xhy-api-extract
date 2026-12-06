package com.shy.open.thirdPlatform.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.enums.Constants;
import com.shy.common.enums.DesensitizationTypeEnum;
import com.shy.common.enums.GenderEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.ZpLogin;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.LoginService;
import com.shy.db.service.MemberService;
import com.shy.db.service.OpenAccountService;
import com.shy.db.service.UserService;
import com.shy.open.thirdPlatform.entity.UserBaseInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author lxl
 */
@RestController
@RequestMapping("open/user")
public class OpenUserController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OpenUserController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private OpenAccountService openAccountService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private LoginService loginService;
    @Autowired
    private MemberService memberService;

    @GetMapping("baseInfo")
    @DesensitizationData(skipDesensitizationType = {DesensitizationTypeEnum.MOBILE_PHONE})
    public Object getUserInfoByTicket(@RequestParam String ticket, @RequestParam String appId, @RequestParam String secret) {
        openAccountService.check(appId, secret);
        Object ticketInfo = redisUtil.get(Constants.OPEN_TICKET + ticket);
        AssertUtils.error(ticketInfo == null, "票据已过期");
        Long userId;
        if (ticketInfo instanceof Long) {
            userId = (Long) ticketInfo;
        } else {
            throw new ValidateException("票据信息异常");
        }
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null, "用户不存在");
        ZpLogin login = loginService.getByUserId(userId);
        AssertUtils.error(login == null, "未找到用户登录信息");
        XhyMember member = memberService.getMemberById(login.getMemberId());
        UserBaseInfo baseInfo = new UserBaseInfo();
        BeanUtils.copyProperties(user, baseInfo);
        baseInfo.setGender(GenderEnum.getByGender(baseInfo.getGender()));
        baseInfo.setJobName(member == null ? UserTypeEnum.GUEST_OTHER.getDesc() : member.getJobName());
        redisUtil.del(Constants.OPEN_TICKET + ticket);
        return ResponseUtil.ok(baseInfo);
    }
}
