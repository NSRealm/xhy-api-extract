package com.shy.qr.controller;

import cn.hutool.core.util.RandomUtil;
import com.shy.common.enums.Constants;
import com.shy.common.sms.MailUtil;
import com.shy.common.util.DescribeCaptchaResult;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.AdminService;
import com.shy.db.service.ChamberService;
import com.shy.db.service.SmsService;
import com.shy.db.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

/**
 * @author jwb
 */
@RestController
public class CommonController {

    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private SmsService smsService;
    @Autowired
    private DescribeCaptchaResult describeCaptchaResult;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private AdminService adminService;
    @Resource
    private MailUtil mailUtil;

    /**
     * 给客户端生成一个唯一标识
     *
     * @return 雪花算法
     */
    @GetMapping("qr/getClientId")
    public Object getBrowserUuid() {
        long seq = SequenceUtils.getLongSequence();
        //转为36进制更短
        return ResponseUtil.ok(Long.toString(seq, 36));
    }

    @PostMapping("qr/verifyCode")
    public Object verifyCode(@RequestParam String mobile, Integer shId, String chamberName,
                             String tcTicket, String tcRandStr, Integer term) {
        //校验滑动验证
        describeCaptchaResult.checkSlid(tcTicket, tcRandStr, term == null ? 1 : term);

        if (StringUtils.isNotBlank(chamberName)) {
            TkChamber chamber = chamberService.getByName(chamberName);
            if (chamber == null) {
                return ResponseUtil.badArgumentValue();
            }
            shId = chamber.getId();
            XhyAdmin admin = adminService.getAdminByMobile(0, mobile, 2);
            if (admin != null) {
                shId = null;
            }
        }

        String code = smsService.sendVerifyCode(mobile, shId, null);
        redisUtil.set(Constants.VERIFY_CODE + mobile, code, 300);

        return ResponseUtil.ok();
    }

    @PostMapping("qr/verifyEmailCode")
    public Object verifyEmailCode(@RequestParam String email, Integer shId, String chamberName,
                             String tcTicket, String tcRandStr, HttpServletRequest request, Integer term) {
        //校验滑动验证
        describeCaptchaResult.checkSlid(tcTicket, tcRandStr, term == null ? 1 : term);
        if (StringUtils.isNotBlank(chamberName)) {
            TkChamber chamber = chamberService.getByName(chamberName);
            if (chamber == null) {
                return ResponseUtil.badArgumentValue();
            }
        }

        String code = RandomUtil.randomNumbers(4);
        mailUtil.sendVerifyCode(email, code);
        redisUtil.set(Constants.REDIS_EMAIL_CODE_PREFIX + email, code, 300);
        return ResponseUtil.ok();
    }

}
