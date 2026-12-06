package com.shy.wx.controller;

import com.shy.common.annotation.RequestUser;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.entity.XhyUser;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberService;
import com.shy.db.service.UserApplyService;
import com.shy.db.service.UserService;
import com.shy.db.service.MemberUserService;
import com.shy.login.service.SmsCodeScene;
import com.shy.login.service.LoginGuardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author lxl
 */
@RestController
@RequestMapping("${minaCp.name}/wx/user_apply")
@Tag(name = "入会申请api")
public class WxUserApplyController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxUserApplyController.class);
    @Resource
    private UserApplyService userApplyService;
    @Resource
    private UserService userService;
    @Resource
    private JobService jobService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private LoginGuardService loginGuardService;

    @PostMapping("/apply")
    @Deprecated
    public Object apply() {
        return ResponseUtil.unSupport();
    }

    /**
     * 判断当前用户是否有等待审核的申请
     *
     * @param shId
     * @param userId
     * @return
     */
    @GetMapping("/isWaitCheck")
    @Operation(summary = "判断当前用户是否有等待审核的申请")
    public Object isWaitCheck(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam(defaultValue = "11") Integer applyType) {
        XhyMemberApply unfinishedRecord = userApplyService.getUnfinishedRecord(shId, userId, applyType);
        return ResponseUtil.ok(unfinishedRecord != null);
    }

    /**
     * 获取未结束的申请记录
     * @param shId
     * @param userId
     * @return
     */
    @GetMapping("/getUnfinishedRecord")
    @Operation(summary = "获取未结束的申请记录")
    public Object getUnfinishedRecord(@RequestParam Integer shId, @RequestUser(false) Long userId, @RequestParam(defaultValue = "11") Integer applyType) {
        XhyMemberApply unfinishedRecord = userApplyService.getUnfinishedRecord(shId, userId, applyType);
        return ResponseUtil.ok(unfinishedRecord);
    }

    @GetMapping("/getApplyJobInfo")
    @Operation(summary = "获取申请的职务信息")
    public Object getApplyJobInfo(@RequestParam Integer shId, @RequestParam Long applyId) {
        TKJob applyJobInfo = userApplyService.getApplyJobInfo(shId, applyId);
        return ResponseUtil.ok(applyJobInfo);
    }

    /**
     * 手机验证码登录
     *
     * @param verificationCode 短信验证码
     * @return
     */
    @PostMapping("/claim")
    @Operation(summary = "验证码登录")
    public Object claim(@RequestParam Integer shId, @RequestParam String mobile, @RequestParam(name = "wx_user_openid") String wxOpenid, String verificationCode) {
        loginGuardService.verifySms(SmsCodeScene.MEMBER_CLAIM, mobile, verificationCode);
        // 判断是否已经认领
        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        //手机号不存在，创建一个访客用户，用于临时登录
        if (user == null) {
            user = userService.createUserByAuthMobile(shId, mobile);
        }
        MemberUserService.disposeJobNameForWxUserInfo(user);
        // 开始认领操作
        Map<String, Object> data = MemberUserService.userClaim(shId, wxOpenid, user);
        loginGuardService.clearSms(SmsCodeScene.MEMBER_CLAIM, mobile);
        data.put("id", user.getId());
        data.put("user", user);
        return ResponseUtil.ok(data);
    }

    /**
     * 根据当前登录人信息获取申请的职务列表，用户非会员缴费页面
     *
     * @param shId
     * @return
     */
    @GetMapping("/getJobs")
    @ApiDeprecated(version = "3.1.5")
    public Object jobs(@RequestParam Integer shId, @RequestUser Long myUserId) {
        if (myUserId == 0) {
            return ResponseUtil.levelUp();
        }
        Integer branchId;
        Integer showType;
        Map<String, Object> result = new HashMap<>();
        XhyMemberApply memberApply = userApplyService.getUnfinishedRecord(shId, myUserId, 11);
        if (memberApply != null) {
            branchId = memberApply.getBranchId();
            showType = memberApply.getMemberType();
            List<TKJob> jobs = jobService.getApplyJobs(shId, branchId, showType, 1);
            result.put("jobs", jobs);
            //获取当前申请的jobId
            // 2.8.0 修复
            if (memberApply.getApplyJob() != null) {
                for (TKJob item : jobs) {
                    if (Objects.equals(item.getId(), memberApply.getApplyJob())) {
                        result.put("job", item);
                        break;
                    }
                }
            }
        }
        return ResponseUtil.ok(result);
    }

    @GetMapping("/apply_circle_job")
    @Deprecated
    public Object selectApplyCircleJob() {
        return ResponseUtil.unSupport();
    }

    @GetMapping("/apply_chamber_job")
    public Object selectApplyChamberJob(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId, @RequestParam(defaultValue = "1") Integer showType, @RequestParam(defaultValue = "1") Integer type) {
        List<TKJob> list = jobService.getApplyJobs(shId, branchId, showType, type);
        return ResponseUtil.ok(list);
    }

    /**
     * 企业入驻可选职务：仅单位 + 共用等级，且已开放申请
     *
     * @return list
     */
    @GetMapping("/settleJobs")
    public Object getSettleJobs(@RequestParam Integer shId, Integer branchId) {
        List<TKJob> list = jobService.getSettleJobs(shId, branchId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("getApplyList")
    @Operation(summary = "申请记录")
    public Object getApplyList(@RequestParam Integer shId, @RequestUser Long myUserId, @RequestParam(defaultValue = "11") Integer applyType, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        return ResponseUtil.ok(userApplyService.getApplyList(shId, myUserId, page, limit, applyType));
    }

    @GetMapping("/revokeApply")
    @Operation(summary = "用户撤回申请")
    public Object revokeApply(@RequestParam Long applyId, @RequestUser Long userId) {
        userApplyService.revokeApply(applyId, userId);
        return ResponseUtil.ok();
    }
}
