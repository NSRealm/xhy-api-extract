package com.shy.wx.controller;

import com.shy.db.service.MemberCompanyService;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.enums.Constants;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.RegistrationItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${minaCp.name}/wx/activity_user")
@DesensitizationData
@Tag(name = "小程序活动报名api")
public class WxActivityUserController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WxActivityUserController.class);
    @Resource
    private ActivityUserService activityUserService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ActivityAgendaService activityAgendaService;
    @Autowired
    private ActivityService activityService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private MemberCompanyService MemberCompanyService;
    @Resource
    private SignUpFeeService signUpFeeService;

    /**
     * 获取折扣信息
     *
     * @deprecated 无前端消费方（小程序 signFee 页折扣一律取算价接口的 discount/discountSource），
     *             接口保留兼容；memberId 已不再作为折扣依据，内部按 userId 全部有效会籍择优。
     */
    @Deprecated
    @ApiDeprecated(version = "5.10.0")
    @GetMapping("getDiscount")
    public Object getDiscount(@RequestParam(required = false) Long memberId, @RequestParam Integer shId, @RequestUser(false) Long userId) {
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
    @Operation(summary = "获取活动列表人员")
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
    public Object getConditionByUserId(@RequestParam Integer shId, @RequestParam Integer activityId, String minaVersion, @RequestUser(false) Long userId) {
        if (userId == 0) {
            return ResponseUtil.ok();
        }
        XhySignUpUser activityUser = activityUserService.getActivityUserByUserIdWithPayInfo(shId, activityId, userId, minaVersion);
        if (activityUser == null) {
            return ResponseUtil.ok();
        }
        if (activityUser.getRegistrationStatus() == -1 && !Boolean.TRUE.equals(activityUser.getIsCompanyPre())) {
            activityUser.setRegistrationStatus(1);
            activityUser.setAuditStatus(0);
        }
        return ResponseUtil.ok(activityUser);
    }

    /**
     * @return userId
     * @desc 取消报名
     */
    @PostMapping("/cancelRegistration")
    public Object cancel() {
        return ResponseUtil.levelUp();
    }

    /**
     * @return userId
     * @desc 取消报名
     */
    @PostMapping("/cancelRegistration_new")
    public Object cancel(Long id, @RequestParam(name = "notifyId", required = false) Long requestId, @RequestUser Long userId) {
        if (id != null && requestId != null) {
            return ResponseUtil.fail(456, "参数错误！");
        }
        if (id == null && requestId == null) {
            return ResponseUtil.fail(456, "参数错误！");
        }
        if (id != null) {
            //单独取消自己的报名
            signUpUserService.cancelRegistration(id, userId);
        } else {
            //在我的报名里面取消
            signUpUserService.cancelRegistrationAll(requestId, userId);
        }
        return ResponseUtil.ok();
    }

    /**
     * @param requestId
     * @param userId    申请人
     * @return 活动报名取消申请
     */
    @PostMapping("cancelRegistrationAll")
    public Object cancelRegistrationAll(@RequestParam(name = "notifyId") Long requestId, @RequestUser Long userId) {
        signUpUserService.cancelRegistrationAll(requestId, userId);
        return ResponseUtil.ok();
    }

    /**
     * @return userId
     * @desc 签到
     */
    @PostMapping("/sign")
    public Object check(@RequestParam Integer shId, @RequestParam Integer activityId, @RequestUser(false) Long userId, String signPic) {
        if (userId == 0) {
            throw new NeedLoginException();
        }
        activityUserService.sign(shId, activityId, userId, signPic);
        return ResponseUtil.ok();
    }

    /**
     * 现场多人报名：按「本人刚提交的那张报名单」代签一次。
     * <p>
     * 本人报名单（单内只有提交人自己）不代签，本人回详情页走原有签到；
     * 多人报名单按整单处理：单内「已报名(1) 且从没签过」的人都签（含提交人本人）。
     * 活动要求本人现场签到（签名/拍照/定位/入场码）或报名状态不是「已报名」时一律不签，
     * 由前端按返回的 blockReason 给用户一句话。
     */
    @Operation(summary = "现场多人报名：按报名单代签（本人报名单不签）")
    @PostMapping("/signBatch")
    public Object signBatch(@RequestParam Integer shId, @RequestParam Integer activityId, @RequestParam Long requestId, @RequestUser(false) Long userId) {
        if (userId == 0) {
            throw new NeedLoginException();
        }
        return ResponseUtil.ok(activityUserService.updateCheckStatusByRequest(shId, activityId, requestId, userId));
    }

    @GetMapping("checkRecord")
    @Operation(summary = "签到记录", parameters = {@Parameter(name = "signUserId", description = "报名人员的主键id，注意不是userId"), @Parameter(name = "checkType", description = "0：签到+签退+打卡（默认）；1：签到+打卡；2：仅签退；3：仅打卡")})
    public Object checkRecord(@RequestParam Long signUserId, @RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer checkType) {
        List<XhyCheckRecord> checkRecord = signUpUserService.checkRecord(signUserId, shId, checkType);
        return ResponseUtil.ok(checkRecord);
    }

    /**
     * 签到打卡：扫打卡码即完成，免签名、免提交，可重复打卡
     *
     * @return 打卡时间
     */
    @Operation(summary = "签到打卡（扫打卡码，免签名免提交，可重复）")
    @PostMapping("/checkIn")
    public Object checkIn(@RequestParam Integer shId, @RequestParam Integer activityId, @RequestUser(false) Long userId) {
        if (userId == 0) {
            throw new NeedLoginException();
        }
        return ResponseUtil.ok(activityUserService.checkIn(shId, activityId, userId));
    }

    /**
     * 签退
     *
     * @param shId       商会id
     * @param activityId 活动id
     */
    @Operation(summary = "活动签退")
    @PostMapping("/signOut")
    public Object checkOut(@RequestParam Integer shId, @RequestParam Integer activityId, @RequestUser Long userId) {
        activityUserService.signOut(shId, activityId, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("draw")
    public Object draw(@RequestParam Long signUserId, @RequestUser Long requestUser) {
        Integer drawNo = signUpUserService.draw(signUserId, requestUser);
        return ResponseUtil.ok(drawNo);
    }

    @PostMapping("multipartRegistration")
    @ApiDeprecated(version = "3.1.8")
    public Object multipartRegistration() {
        return ResponseUtil.levelUp();
    }

    @PostMapping("/registration")
    @Deprecated
    public Object registration() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/pass")
    public Object getPass(@RequestParam Long id, @RequestParam(required = false) Long suId, @RequestUser(false) Long userId) {
        return ResponseUtil.ok(activityUserService.getPass(id, suId, userId));
    }

    /**
     * 代报名列表
     *
     * @param userId
     * @return
     */
    @GetMapping("agentList")
    public Object agentList(@RequestParam Long userId, @RequestParam Integer activityId, @RequestParam Integer shId) {
        List<XhySignUpUser> agentList = activityUserService.getAgentList(shId, userId, activityId);
        XhySignUpUser activityUser = activityUserService.getActivityUserByUserId(shId, activityId, userId);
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
     * 获取公司列表
     *
     * @param includeNonMember 是否包含非会员单位，默认 false 仅查会员单位
     */
    @GetMapping("getCompanyList")
    public Object getCompanyList(@RequestParam Integer shId, @RequestParam String company, Integer orgId, @RequestParam(required = false, defaultValue = "false") Boolean includeNonMember) {
        List<XhyCompany> companyList = MemberCompanyService.getCompanyMembers(shId, company, orgId, includeNonMember);
        return ResponseUtil.ok(companyList);
    }

    /**
     * 获取单位是否已有代表
     * @return true/false
     */
    @GetMapping("getCompanyDelegated")
    public Object getCompanyDelegated(@RequestParam Integer shId, @RequestParam Long companyId, @RequestParam Long suId) {
        return ResponseUtil.ok(signUpUserService.getCompanyDelegated(shId, suId, companyId));
    }

    @GetMapping("getMemberIdByCompanyName")
    public Object getMemberIdByCompanyName(@RequestParam Integer shId, @RequestParam String companyName) {
        Long memberId = memberService.getMemberIdByCompanyName(shId, companyName);
        return ResponseUtil.ok(memberId);
    }

    /**
     * 当前用户不是会员时，递归查找所属公司是否为会员。
     *
     * @param userId 当前小程序登录人的userId
     * @return 是会员-true 不是会员-false
     */
    @GetMapping("getIsMemberForActivity")
    public Object getIsMemberForSignUp(@RequestParam Long userId) {
        boolean isMember = memberService.getIsMember(userId, false);
        return ResponseUtil.ok(isMember);
    }

    @GetMapping("myRegistration")
    @DesensitizationData
    public Object myRegistration(@RequestUser Long userId, @RequestParam Integer activityId) {
        List<RegistrationItem> myRegistration = signUpUserService.getMyRegistration(userId, activityId.longValue(), 1);
        return ResponseUtil.ok(myRegistration);
    }

    /**
     * 增加意向报名用户
     */
    @PostMapping("addIntendedUser")
    @Operation(summary = "增加意向报名用户")
    public Object addIntendedUser(@RequestParam Integer shId, @RequestParam Integer activityId, @RequestParam Long userId) {
        return ResponseUtil.ok();
    }

    @GetMapping("jumpInfo")
    public Object jumpInfo(@RequestParam Long actUserId) {
        XhySignUpUser activityUser = activityUserService.getById(actUserId);
        if (activityUser == null) {
            return ResponseUtil.fail(456, "未找到报名记录！");
        }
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
    public Object searchSignUpUser(@RequestParam Integer shId, @RequestParam Long subjectId, @RequestParam String username, @RequestParam String mobile) {
        XhySignUpUser xhySignUpUser = signUpUserService.searchByUsernameAndMobile(username, mobile, shId, subjectId);
        return ResponseUtil.ok(xhySignUpUser);
    }
}
