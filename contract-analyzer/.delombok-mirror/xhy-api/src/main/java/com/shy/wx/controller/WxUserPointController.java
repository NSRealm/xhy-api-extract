package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.*;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;
import com.shy.db.scoreRuleStrategy.PointTypeEnum;
import com.shy.db.service.*;
import com.shy.common.annotation.RoleLimit;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("${minaCp.name}/wx/point")
public class WxUserPointController {

    @Resource
    private UserPointService userPointService;
    @Autowired
    private LoginService loginService;
    @Resource
    private UserService userService;
    @Resource
    private MemberService memberService;
    @Resource
    private CompanyService companyService;

    @GetMapping({"/activeList", "userScoreList"})
    //@RoleLimit(resourceType = ResourceEnum.MEMBER, operation = ResourceOperationEnum.READ)
    public Object getPointActiveList(@RequestParam Integer shId, @RequestParam("wx_user_openid") String openId,
                                     @RequestParam Integer page, @RequestParam Integer limit, Integer year) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getUserId() == 0) {
            return ResponseUtil.fail(456, "请先登录！");
        }
        // 用户端不展示已过期积分
        Map<String, Object> map = userPointService.getPointListByUId(shId, login.getUserId(), page, limit, year,
                PointTypeEnum.USER_POINT.getType(), null, true);
        return ResponseUtil.ok(map);
    }


    @GetMapping("/integralDetail")
    public Object integralDetail(@RequestParam Integer shId, Long memberId, Long userId, Integer year, Integer type,
                                 @RequestParam Integer page, @RequestParam Integer limit) {
        XhyUser user = userService.getById(userId);

        Map<String, Object> result;
        Long uId = type == PointTypeEnum.MEMBER_POINT.getType() ? memberId : userId;
        // 用户端不展示已过期积分
        result = userPointService.getPointListByUId(shId, uId, page, limit, year, type, null, true);
        if (result != null) {
            result.put("companyName", user.getCompanyName());
            result.put("username", user.getUsername());
            result.put("showAvatar", user.getOwnAvatar());

            if (memberId != null) {
                XhyMember member = memberService.getMemberById(memberId);
                result.put("memberType", member.getMemberType());
                result.put("jobName", member.getJobName());

                if (member.getMemberType() == MemberTypeEnum.COMPANY.getMemberType() && member.getCompanyId() != null) {
                    XhyCompany company = companyService.findById(member.getCompanyId(), false);
                    result.put("companyName", company.getCompanyName());
                    result.put("logoPic", company.getLogoPic());
                }
            }
        }
        return ResponseUtil.ok(result);
    }

    @GetMapping({"/contributionList", "memberScoreList"})
    @RoleLimit(resourceType = ResourceEnum.MEMBER, operation = ResourceOperationEnum.READ)
    public Object getPointContributionList(@RequestParam Integer shId, @RequestParam("wx_user_openid") String openId,
                                           @RequestParam Integer page, @RequestParam Integer limit, Integer year) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getUserId() == 0) {
            return ResponseUtil.fail(456, "请先登录！");
        }
        Long memberId = login.getMemberId();
        if (memberId == 0) {
            XhyUser user = userService.getById(login.getUserId());
            memberId = memberService.getByCompanyId(user.getCompanyId()).getId();
        }

        // 用户端不展示已过期积分
        Map<String, Object> map = userPointService.getPointListByUId(shId, memberId, page, limit, year,
                PointTypeEnum.MEMBER_POINT.getType(), null, true);
        return ResponseUtil.ok(map);
    }

    @GetMapping("pointRules")
    @Operation(summary = "积分规则列表")
    public Object pointRules(@RequestParam Integer shId,@RequestParam Integer pointType){
        return ResponseUtil.ok(userPointService.getRuleList(shId, pointType, null));
    }

    @PostMapping("commitPointApply")
    @Operation(summary = "提交积分申请")
    @Idempotent
    public Object commitPointApply(@RequestBody @Validated XhyPointApply pointApply) {
        userPointService.commitPointApply(pointApply);
        return ResponseUtil.ok();
    }

    @GetMapping("applyRecords")
    @Operation(summary = "积分申请记录")
    public Object applyRecords(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Integer pointType,
                               @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(userPointService.getApplyRecords(shId, pointType, userId, page, size));
    }
}
