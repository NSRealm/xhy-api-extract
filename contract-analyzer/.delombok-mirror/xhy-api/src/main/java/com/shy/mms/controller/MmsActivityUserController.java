package com.shy.mms.controller;

import com.shy.db.service.MemberCompanyService;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.Constants;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkActivityAgenda;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhySignUpRequest;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.ZpActivityJump;
import com.shy.db.service.*;
import com.shy.db.vo.RegistrationItem;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/mms/activity_user")
@DesensitizationData
public class MmsActivityUserController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MmsActivityUserController.class);
    @Resource
    private ActivityUserService activityUserService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ActivityAgendaService activityAgendaService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private IntendedUserService intendedUserService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private SignUpFeeService signUpFeeService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberCompanyService MemberCompanyService;

    /**
     * 获取折扣信息
     *
     * @deprecated 无前端消费方（MMS 端仅有 api/activity.js 定义，从未调用），接口保留兼容；
     *             memberId 已不再作为折扣依据，内部按 userId 全部有效会籍择优。
     */
    @Deprecated
    @ApiDeprecated(version = "5.10.0")
    @GetMapping("getDiscount")
    public Object getDiscount(@RequestParam(required = false) Long memberId, @RequestParam Integer shId, @RequestParam(required = false) Long userId) {
        return ResponseUtil.ok(signUpFeeService.getDiscountByMemberIdOrUserId(shId, memberId, userId));
    }

    /**
     * 活动、培训、考试报名题目列表
     *
     * @param activityId  活动/培训/考试id
     * @param subjectType 1 活动 3培训考试
     */
    @GetMapping("configsWithAgenda")
    public Object registerConfigWithAgenda(@RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer subjectType) {
        Map<String, Object> res = new HashMap<>(2);
        //活动报名题目需附带可选的活动环节
        if (subjectType == 1) {
            List<TkActivityAgenda> needChosenAgenda = activityAgendaService.getNeedChosenAgenda(activityId);
            res.put("agenda", needChosenAgenda);
        }
        return ResponseUtil.ok(res);
    }

    @GetMapping("/list_v2")
    @DesensitizationData
    public Object getActivityUserList(@RequestParam Integer shId, @RequestParam Long activityId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> map = signUpUserService.getList4Mina(shId, activityId, page, limit);
        return ResponseUtil.ok(map);
    }

    /**
     * @return userId
     * @desc 查看个人报名情况
     */
    @GetMapping("/condition")
    public Object getConditionByUserId(@RequestParam(required = false) Integer shId, @RequestParam Integer activityId, @RequestParam(required = false) Long userId, @LoginInfo XhyPrincipal principal) {
        XhySignUpUser activityUser = activityUserService.getActivityUserByUserId(requirePrincipalShId(principal), activityId, requirePrincipalUserId(principal));
        //兼容老版本 -3 微信支付取消状态
        if (activityUser != null && activityUser.getRegistrationStatus() == -3) {
            activityUser.setRegistrationStatus(0);
        }
        if (activityUser != null && (activityUser.getRegistrationStatus() == -1)) {
            activityUser.setRegistrationStatus(1);
            activityUser.setAuditStatus(0);
        }
        return ResponseUtil.ok(activityUser);
    }

    /**
     * @return userId
     * @desc 取消报名
     */
    @PostMapping("/cancelRegistration_new")
    public Object cancel(Long id, @RequestParam(name = "notifyId", required = false) Long requestId, @LoginInfo XhyPrincipal principal) {
        Long userId = requirePrincipalUserId(principal);
        if ((id == null) == (requestId == null)) {
            return ResponseUtil.fail(456, "参数错误！");
        }
        if (id != null) {
            //单独取消自己的报名
            requireOwnedSignUpUser(id, principal);
            signUpUserService.cancelRegistration(id, userId);
        } else {
            //在我的报名里面取消
            requireOwnedRequest(requestId, principal);
            signUpUserService.cancelRegistrationAll(requestId, userId);
        }
        return ResponseUtil.ok();
    }

    /**
     * @param requestId
     * @param principal 当前登录主体，申请人与协会均以会话为准
     * @return 活动报名取消申请
     */
    @PostMapping("cancelRegistrationAll")
    public Object cancelRegistrationAll(@RequestParam(name = "notifyId") Long requestId, @LoginInfo XhyPrincipal principal) {
        Long userId = requirePrincipalUserId(principal);
        requireOwnedRequest(requestId, principal);
        signUpUserService.cancelRegistrationAll(requestId, userId);
        return ResponseUtil.ok();
    }

    /**
     * 签到。
     *
     * @param activityId 活动id
     * @param signPic    签名图片
     * @param principal  当前登录主体，协会与用户以会话为准
     */
    @PostMapping("/sign")
    public Object check(@RequestParam Integer activityId, String signPic, @LoginInfo XhyPrincipal principal) {
        activityUserService.sign(requirePrincipalShId(principal), activityId, requirePrincipalUserId(principal), signPic);
        return ResponseUtil.ok();
    }

    /**
     * 签退。
     *
     * @param activityId 活动id
     * @param principal  当前登录主体，协会与用户以会话为准
     */
    @Operation(summary = "活动签退")
    @PostMapping("/signOut")
    public Object checkOut(@RequestParam Integer activityId, @LoginInfo XhyPrincipal principal) {
        activityUserService.signOut(requirePrincipalShId(principal), activityId, requirePrincipalUserId(principal));
        return ResponseUtil.ok();
    }

    @PostMapping("draw")
    public Object draw(@RequestParam Long signUserId, @RequestUser Long requestUser) {
        Integer drawNo = signUpUserService.draw(signUserId, requestUser);
        return ResponseUtil.ok(drawNo);
    }

    @GetMapping("/pass")
    public Object getPass(@RequestParam Long id, @LoginInfo XhyPrincipal principal) {
        Long userId = requirePrincipalUserId(principal);
        XhySignUpUser activityUser = requireOwnedSignUpUser(id, principal);
        AssertUtils.error(!Objects.equals(activityUser.getUserId(), userId), "无权查看该通行证！");
        return ResponseUtil.ok(activityUserService.getPass(id, activityUser.getSuId(), userId));
    }

    /**
     * 代报名列表
     *
     * @param userId
     * @return
     */
    @GetMapping("agentList")
    public Object agentList(@RequestParam(required = false) Long userId, @RequestParam Integer activityId, @RequestParam(required = false) Integer shId, @LoginInfo XhyPrincipal principal) {
        Integer principalShId = requirePrincipalShId(principal);
        Long principalUserId = requirePrincipalUserId(principal);
        List<XhySignUpUser> agentList = activityUserService.getAgentList(principalShId, principalUserId, activityId);
        XhySignUpUser activityUser = activityUserService.getActivityUserByUserId(principalShId, activityId, principalUserId);
        if (activityUser != null) {
            agentList.add(activityUser);
        }
        return ResponseUtil.ok(agentList);
    }

    @GetMapping("activityRegisters")
    @ApiDeprecated(version = "2.6.8")
    public Object activityRegisters(@RequestParam(name = "notifyId") Long requestId, @RequestParam Integer page, @RequestParam Integer size) {
        List<XhySignUpUser> userList = activityUserService.getListByActivityIdAndRegisterId(requestId, page, size);
        return ResponseUtil.ok(userList);
    }

    @GetMapping("canUse")
    public Object canUse(@RequestParam String outTradeNo) {
        if (redisUtil.get(Constants.ACTIVITY_CODE_NUM + outTradeNo) == null) {
            return ResponseUtil.fail(456, "入场码可报名数量已使用完！");
        }
        return ResponseUtil.ok();
    }

    /**
     * 获取公司列表，协会范围以登录主体为准。
     *
     * @param includeNonMember 是否包含非会员单位，默认 false 仅查会员单位
     */
    @GetMapping("getCompanyList")
    public Object getCompanyList(@RequestParam String company, Integer orgId, @RequestParam(required = false, defaultValue = "false") Boolean includeNonMember, @LoginInfo XhyPrincipal principal) {
        List<XhyCompany> companyList = MemberCompanyService.getCompanyMembers(requirePrincipalShId(principal), company, orgId, includeNonMember);
        return ResponseUtil.ok(companyList);
    }

    @GetMapping("getMemberIdByCompanyName")
    public Object getMemberIdByCompanyName(@RequestParam Integer shId, @RequestParam String companyName) {
        Long memberId = memberService.getMemberIdByCompanyName(shId, companyName);
        return ResponseUtil.ok(memberId);
    }

    /**
     * 当前用户不是会员时，递归查找所属公司是否为会员，用于活动报名准入判断。
     *
     * @param userId 当前登录人的userId
     * @return 是会员-true 不是会员-false
     */
    @GetMapping("getIsMemberForActivity")
    public Object getIsMemberForSignUp(@RequestParam Long userId) {
        // 活动报名准入与微信端/共享报名校验统一使用 judgePrice=false，会员价仍由算费接口独立判断
        boolean isMember = memberService.getIsMember(userId, false);
        return ResponseUtil.ok(isMember);
    }

    @GetMapping("myRegistration")
    @DesensitizationData
    public Object myRegistration(@RequestParam(required = false) Long userId, @RequestParam Integer activityId, @LoginInfo XhyPrincipal principal) {
        requirePrincipalShId(principal);
        List<RegistrationItem> myRegistration = signUpUserService.getMyRegistration(requirePrincipalUserId(principal), activityId.longValue(), 1);
        return ResponseUtil.ok(myRegistration);
    }

    /**
     * 增加意向报名用户
     */
    @PostMapping("addIntendedUser")
    @Operation(summary = "增加意向报名用户")
    public Object addIntendedUser(@RequestParam Integer shId, @RequestParam Integer activityId, @RequestParam Long userId) {
        try {
            intendedUserService.saveIntendedUser(shId, activityId, userId);
        } catch (Exception e) {
            log.error(e.getMessage());
        }
        return ResponseUtil.ok();
    }

    @GetMapping("jumpInfo")
    public Object jumpInfo(@RequestParam Long actUserId, @LoginInfo XhyPrincipal principal) {
        XhySignUpUser activityUser = requireOwnedSignUpUser(actUserId, principal);
        ZpActivityJump jumpInfo = activityService.getJumpInfo(activityUser);
        return ResponseUtil.ok(jumpInfo);
    }

    @GetMapping("getThirdAuthToken")
    public Object getThirdAuthToken(HttpServletRequest request) {
        String token = activityService.getThirdAuthToken(request);
        return ResponseUtil.ok(token);
    }

    @GetMapping("searchSignUpUser")
    @Operation(summary = "查询报名人员")
    public Object searchSignUpUser(@RequestParam Long subjectId, @RequestParam String username, @RequestParam String mobile, @LoginInfo XhyPrincipal principal) {
        // 自助查询只返回本人报名或本人代报名的记录，避免用姓名+手机号枚举同协会其他报名人
        XhySignUpUser xhySignUpUser = signUpUserService.searchOwnedByUsernameAndMobile(username, mobile, requirePrincipalShId(principal), subjectId, requirePrincipalUserId(principal));
        return ResponseUtil.ok(xhySignUpUser);
    }

    private XhySignUpRequest requireOwnedRequest(Long requestId, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
        AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(), shId) || !Objects.equals(request.getUserId(), userId), "未找到当前用户的报名记录！");
        return request;
    }

    private XhySignUpUser requireOwnedSignUpUser(Long id, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        XhySignUpUser signUpUser = signUpUserService.getById(id);
        boolean self = signUpUser != null && Objects.equals(signUpUser.getUserId(), userId);
        // registrationId 为代报名人；-1 表示历史本人报名，不能据此放行，仍以 userId 判断本人身份
        boolean agent = signUpUser != null && Objects.equals(signUpUser.getRegistrationId(), userId);
        AssertUtils.error(signUpUser == null || Objects.equals(signUpUser.getDeleted(), 1) || !Objects.equals(signUpUser.getShId(), shId) || (!self && !agent), "未找到您的活动报名信息!");
        return signUpUser;
    }

    private Integer requirePrincipalShId(XhyPrincipal principal) {
        AssertUtils.error(principal == null || principal.getShId() == null, "未找到当前登录协会！");
        return principal.getShId();
    }

    private Long requirePrincipalUserId(XhyPrincipal principal) {
        if (principal == null || principal.getUserId() == null || principal.getUserId() <= 0) {
            throw new NeedLoginException();
        }
        return principal.getUserId();
    }
}
