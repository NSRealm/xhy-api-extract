package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.shy.common.annotation.TokenRateLimit;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.AuthContext;
import com.shy.common.bo.FormPageBo;
import com.shy.common.exception.NoAuthorityException;
import com.shy.common.util.TokenUtils;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.Constants;
import com.shy.common.util.*;
import com.shy.db.bo.PcMemberSearchBo;
import com.shy.db.entity.*;
import com.shy.db.enums.RoleLevelEnum;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;
import com.shy.wx.service.WxMyInfoService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("${minaCp.name}/wx/user")
public class WxUserController {

    /**
     * loginInfo 弃用的最低线上版本号：发布版本达到该值后拒绝 openId 明文换 token（509 升级提示）
     */
    private static final String LOGIN_INFO_MIN_VERSION = "5.8";

    private final Logger logger = LoggerFactory.getLogger(WxUserController.class);

    @Resource
    private ChamberService chamberService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MinaReleaseVersionUtil minaReleaseVersionUtil;
    @Autowired
    private UserService userService;
    @Autowired
    private RoleResourceService roleResourceService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private MemberService memberService;
    @Autowired
    private CompanyService companyService;
    @Autowired
    private FormService formService;
    @Resource
    private ChamberBranchService chamberBranchService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private ThirdTicketLoginService thirdTicketLoginService;
    @Autowired
    private WxMyInfoService wxMyInfoService;

    /**
     * 第三方 ticket 跳转自动登录（山东省研究型医院学会）
     */
    @PostMapping("thirdTicketLogin")
    @Operation(summary = "第三方ticket自动登录")
    // 本接口就是登录入口，调用时只有 wxLogin 游客态（userId=0）；无参 @Idempotent 会按登录人拦截并返回 447「请先登录」
    // uniqSufIdx=2 取 openId，按参数粒度互斥，游客可过，同时挡住同一 openId 双击重复提交
    @Idempotent(uniqSufIdx = {2})
    public Object thirdTicketLogin(@RequestParam String ticket, @RequestParam String clientId,
                                   @RequestParam(name = "wx_user_openid") String openId) {
        try {
            XhyUser user = thirdTicketLoginService.loginForWx(ticket, clientId, openId);
            return ResponseUtil.ok(user);
        } catch (ValidateException e) {
            logger.warn("第三方ticket登录失败: {}", e.getMessage());
            return ResponseUtil.fail(567, e.getMessage());
        } catch (Exception e) {
            logger.error("第三方ticket登录异常", e);
            return ResponseUtil.fail(567, "自动登录失败");
        }
    }

    /**
     * 微信授权获取openId
     */
    @GetMapping("/wxLogin")
    @Operation(summary="微信授权获取openId")
    public Object wxLogin(@RequestParam Integer shId, @RequestParam String jsCode, @RequestParam(defaultValue = "false") Boolean needTicket) {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null) {
            return ResponseUtil.fail(456, "未找到主体信息!");
        }
        String result;
        try {
            result = WXUtils.getOpenId(chamber.getAppid(), chamber.getSecret(), jsCode);
        } catch (Exception e) {
            logger.error("微信授权登录请求失败，shId:{}, appId:{}", shId, chamber.getAppid(), e);
            return ResponseUtil.fail(456, "微信登录服务暂时不可用，请稍后重试!");
        }
        logger.info("授权登录result：{}", result);

        JSONObject jsonObject = JSON.parseObject(result);
        //切换unionId
        String openid = jsonObject.getString("openid");
        String unionId = jsonObject.getString("unionid");
        jsonObject.remove("session_key");

        if (StringUtils.isBlank(openid)) {
            return ResponseUtil.fail(456, "获取openId失败!");
        }

        JSONObject login = loginService.login(shId, openid, unionId, needTicket);
        jsonObject.putAll(login);

        return ResponseUtil.ok(jsonObject.toJSONString());
    }

    @GetMapping("/loginInfo")
    @Operation(summary="获取登录信息，静默登录")
    public Object loginInfo(@RequestParam Integer shId, @RequestParam String openId, @RequestParam(defaultValue = "false") Boolean needTicket) {
        // 新版本起弃用 openId 明文换 token 的旁路（渗透测试 P0：openId 泄露即可冒用账号）：
        // 新版客户端统一走 wxLogin(code) 链路，本接口仅保留给未升级的老客户端过渡；
        // 发布版本达到阈值后对所有请求（含老客户端）拒绝，返回 509 升级提示，
        // 微信侧回退版本时 Redis 快照随回退动作恢复，本接口随之恢复放行。
        // 版本判断读 Redis 快照（与签名验签口径一致），缺失回源 DB 自愈
        String releaseVersion = readReleaseVersion(shId);
        if (StringUtils.isNotBlank(releaseVersion) && StrUtil.compareVersion(releaseVersion, LOGIN_INFO_MIN_VERSION) >= 0) {
            return ResponseUtil.fail(509, "请升级最新版本小程序！");
        }
        JSONObject login = loginService.login(shId, openId, null, needTicket);
        return ResponseUtil.ok(login.toJSONString());
    }

    /**
     * 读租户线上发布版本：Redis 快照优先（发布/回退/启动刷新任务维护），
     * 缺失时回源 DB 并写回快照（签名验签拦截器只读快照，此处提供自愈能力）
     */
    private String readReleaseVersion(Integer shId) {
        String cached = minaReleaseVersionUtil.getReleaseVersion(shId);
        if (cached != null) {
            return cached;
        }
        ZpChamberVersion version = chamberService.getVersion(shId);
        if (version != null && StringUtils.isNotBlank(version.getReleaseVersion())) {
            // 回源结果写回快照，供只读快照的验签/登录链路复用，避免每轮都回表
            minaReleaseVersionUtil.saveReleaseVersion(shId, version.getReleaseVersion());
            return version.getReleaseVersion();
        }
        return null;
    }

    /**
     * 获取管理小程序跳转 ticket：
     * token 一律只由 wxLogin(code 链路) 签发，本接口不生成/换发 token，
     * 仅凭 @RequestUser 解析的有效登录态生成 ticket 三件套（非管理员返回空对象）
     */
    @GetMapping("/adminTicket")
    @Operation(summary="获取管理小程序跳转ticket")
    public Object adminTicket(@RequestParam Integer shId, @RequestUser Long userId) {
        // @RequestUser(true) 已保证有效登录态：无 token/未登录时抛 401，无需手动校验
        return ResponseUtil.ok(loginService.getAdminTicket(shId, userId));
    }

    @GetMapping("/branchList")
    @Operation(summary="分支机构列表")
    public Object getBranchList(@RequestParam Integer shId, Integer tagId, String branchName,
                                @RequestParam(required = false) List<Integer> branchType ) {
        Map<String, Object> map = chamberBranchService.getBranchList(shId, branchType, tagId, branchName);
        return ResponseUtil.ok(map);
    }

    /**
     * 手机号授权
     *
     * @param openId      微信openId
     * @param version     接口版本号 3-不支持多身份选择登录 4-支持选择身份登录 5-新版code换取用户手机号
     * @param code        新版code换取用户手机号
     * @return
     */
    @PostMapping("authMobile")
    @Operation(summary="手机号授权登录")
    // 本接口就是登录入口，调用时只有 wxLogin 游客态（userId=0）；无参 @Idempotent 会按登录人拦截并返回 447「请先登录」
    // uniqSufIdx=1 取 openId，按参数粒度互斥，游客可过，同时挡住同一 openId 双击重复提交
    @Idempotent(uniqSufIdx = {1})
    public Object authMobile(@RequestParam Integer shId, @RequestParam(name = "wx_user_openid") String openId, String code,
                             @RequestParam(defaultValue = "1") Integer version) {
        if (version < 4) {
            return ResponseUtil.levelUp();
        }
        TkChamber chamber = chamberService.findById(shId);
        String phoneNumber;
        try {
            phoneNumber = WXUtils.getPhoneNumber(code, chamber.getAppid(), chamber.getSecret(), wxQrCodeUtil);
        } catch (Exception e) {
            return ResponseUtil.fail(567, "获取手机号失败！");
        }

        if (StringUtils.isBlank(phoneNumber)) {
            return ResponseUtil.fail(567, "获取手机号失败！");
        }
        logger.info("======小程序授权解密出的手机号：{}", phoneNumber);
        if (phoneNumber.startsWith("+")) {
            phoneNumber = phoneNumber.substring(1);
        }

        XhyUser user = memberUserService.getOneByMobile(shId, phoneNumber);
        //如果手机号没有找到用户信息，生成一条用户信息（访客身份）
        if (user == null) {
            user = userService.createUserByAuthMobile(shId, phoneNumber);
        }
        memberUserService.disposeJobNameForWxUserInfo(user);
        // userClaim 内部经 LoginWriteService.bindingMember 已同步 token 身份（memberWriteService.updatePrincipal）
        memberUserService.userClaim(shId, openId, user);
        loginService.updateMobileByOpenId(phoneNumber, openId);

        return ResponseUtil.ok(user);
    }

    /**
     * 获取授权手机号
     * 由于authMobile会登录，所以将其查询手机号部分代码拆出来使用
     * @param code        新版code换取用户手机号
     * @return 手机号
     * @see com.shy.wx.controller.WxUserController authMobile()方法
     */
    @GetMapping("getMobileByCode")
    @Operation(summary="获取授权手机号")
    public Object getMobile(@RequestParam Integer shId, @RequestParam String code){
        TkChamber chamber = chamberService.findById(shId);
        String phoneNumber = WXUtils.getPhoneNumber(code, chamber.getAppid(), chamber.getSecret(), wxQrCodeUtil);
        return ResponseUtil.ok(phoneNumber);
    }

    @PostMapping("bindingMember")
    @Operation(summary = "绑定会员身份")
    @Idempotent
    public Object bindingMember(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long userId, @RequestParam("wx_user_openid") String openId,
                                @RequestParam(defaultValue = "0") Long memberId, @RequestParam(defaultValue = "0") Long offerId,
                                @RequestUser Long myUserId) {
        // 身份归属（userId 必须等于登录主体）与用户存在/已删除的判断都在 LoginServiceImpl.bindingMember 内：
        // Controller 只做参数校验 + 调 Service + 包响应（AGENTS 硬规则 6）
        loginService.bindingMember(shId, openId, memberId, userId, offerId, myUserId);
        // LoginServiceImpl.bindingMember 内部已同步 token 身份（memberWriteService.updatePrincipal），无需重复
        return ResponseUtil.ok();
    }

    @PostMapping("logout")
    @Operation(summary = "退出登录")
    public Object logout(@RequestParam Long userId) {
        // 退出登录：login 记录保留但身份解绑（userId 置 0，记录里不再关联用户，
        // 下次 wxLogin 为游客态需重新绑定；查 login 表的接口在退出期间不受影响；
        // 复用记录/保留或删除的取舍：注销账号才删除记录，见 cancelAccount）
        loginService.clearUserIdByUserId(userId);
        //清空令牌存储的信息
        tokenUtils.updatePrincipal(0L, 0L, 0L);

        return ResponseUtil.ok();
    }

    @PostMapping("cancelAccount")
    @Operation(summary = "纯用户注销账号")
    @Idempotent
    public Object cancelAccount(@RequestParam Integer shId, @RequestParam Long userId,
                                @RequestUser Long myUserId, HttpServletRequest request) {
        if (!Objects.equals(userId, myUserId)) {
            throw new ValidateException("只能注销当前登录账号！");
        }
        wxMyInfoService.cancelAccount(shId, myUserId);
        tokenUtils.updatePrincipal(0L, 0L, 0L);
        return ResponseUtil.ok();
    }

    @PostMapping("updateBizFieldAnswer")
    @Operation(summary="编辑会员业务字段答案")
    @Idempotent
    public Object updateBizFieldAnswer(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        memberService.updateBizFieldAnswer(fieldAnswer, true);
        return ResponseUtil.ok();
    }

    @PostMapping("changeMobile")
    @Operation(summary = "更换当前用户手机号")
    @Idempotent
    public Object changeMobile(@RequestParam Integer shId, @RequestParam String mobile,
                               @RequestParam String verificationCode, @RequestUser Long currentUserId) {
        wxMyInfoService.updateMobile(shId, currentUserId, mobile, verificationCode);
        return ResponseUtil.ok();
    }

    @GetMapping("checkChangeMobile")
    @Operation(summary = "校验更换手机号是否可用")
    public Object checkChangeMobile(@RequestParam Integer shId, @RequestParam String mobile,
                                    @RequestUser Long currentUserId) {
        wxMyInfoService.checkChangeMobile(shId, currentUserId, mobile);
        return ResponseUtil.ok();
    }

    @PostMapping("addContact")
    @Operation(summary="添加联络人")
    @Idempotent
    public Object addContact(@RequestBody UserFormDto contact) {
        Long userId = memberService.addContact(contact, true);
        return ResponseUtil.ok(userId);
    }

    @PostMapping("deleteContact")
    @Operation(summary="删除联络人")
    public Object deleteContact(@RequestParam Long userId,@RequestParam Long memberId) {
        // 租户从登录令牌取，避免客户端传参越权
        memberService.deleteContact(AuthContext.current().requireShId(), memberId, userId, true);
        return ResponseUtil.ok();
    }

    @GetMapping("userList")
    @Operation(summary="单位会员人员列表（含已认证单位员工）")
    public Object userList(@RequestParam Long memberId, Integer userType, @RequestParam(name = "wx_user_openid") String openId,
                           @RequestParam(name = "xh_id") Integer shId) {
        if (memberId == 0) {
            return ResponseUtil.ok();
        }
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getMemberId() == 0) {
            return ResponseUtil.ok();
        }
        if (!memberId.equals(login.getMemberId())) {
            throw new ValidateException("无权限访问！");
        }

        List<XhyUser> userList = memberUserService.getByMemberIdWithCompanyEmployee(shId, memberId, userType);
        userList.forEach(e -> e.setMemberInfos(null));

        return ResponseUtil.ok(userList);
    }

    @GetMapping("unLoginRoleResource")
    public Object unLoginRoleResource(@RequestParam Integer shId) {
        List<ZpRoleResource> resourceList = roleResourceService.getByShId(shId);
        List<ZpRoleResource> result = resourceList.stream().filter(e -> e.getRoleCode()
                .equals(RoleLevelEnum.VISITOR.getRoleCode())).collect(Collectors.toList());
        return ResponseUtil.ok(result);
    }

    @GetMapping("userForm")
    @Operation(summary="用户详情")
    public Object userFields(@RequestUser Long userId,@RequestParam Integer shId){
        List<FormPageBo> formPageBos = formService.getUserPagesWithAnswer(shId, userId, true);
        return ResponseUtil.ok(formPageBos);
    }

    @GetMapping("companyForm")
    @Operation(summary="单位详情")
    public Object companyFields(@RequestParam Long companyId,@RequestParam Integer shId){
        List<FormPageBo> formPageBos = formService.getCompanyPagesWithAnswer(shId, companyId, true);
        return ResponseUtil.ok(formPageBos);
    }

    @GetMapping("memberInfo")
    @Operation(summary="获取会员字段")
    public Object memberFields(@RequestParam Integer shId, @RequestParam Long memberId, @RequestUser Long userId) {
        checkAuth(memberId, userId);
        List<FormPageBo> formPageBos = memberService.getMemberPagesWithAnswer(shId, memberId);
        return ResponseUtil.ok(formPageBos);
    }

    @GetMapping("delegateFields")
    @Operation(summary = "获取代表人字段")
    public Object delegateFields(@RequestParam Integer shId, @RequestParam Long memberId, @RequestUser Long userId) {
        checkAuth(memberId, userId);
        List<FormPageBo> fields = memberService.delegateFields(shId, memberId);
        return ResponseUtil.ok(fields);
    }

    private void checkAuth(Long memberId, Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null || !login.getMemberId().equals(memberId)) {
            throw new NoAuthorityException();
        }
    }

    @GetMapping("contacts")
    @Operation(summary="联络人列表")
    public Object contacts(@RequestParam Integer shId, @RequestParam Long memberId, @RequestUser Long userId) {
        checkAuth(memberId, userId);

        List<UserFormDto> contacts = memberService.getContacts(shId, memberId);
        return ResponseUtil.ok(contacts);
    }

    /**
     * 单位员工列表
     */
    @GetMapping("staffList/{companyId}")
    @Operation(summary = "单位员工列表")
    public Object staffList(@PathVariable Long companyId, @RequestParam Integer shId, String keyword, @RequestUser Long userId,
                            @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            throw new NoAuthorityException();
        }
        XhyMember member = memberService.getMemberById(login.getMemberId());
        if (member == null || !member.getCompanyId().equals(companyId)) {
            XhyCompany company = companyService.findById(companyId, false);
            if (company == null || !Objects.equals(company.getAdminId(),userId)) {
                throw new NoAuthorityException();
            }
        }

        Map<String, Object> staffList = memberService.staffListWithApplyInfo(shId, companyId, keyword, page, size);
        return ResponseUtil.ok(staffList);
    }

    /**
     * 认证单位的单位员工
     *
     * @param userId 用户id
     */
    @PostMapping("authCompanyEmployee")
    @Operation(summary = "认证单位的单位员工")
    public Object authCompanyEmployee(@RequestParam Long userId) {
        userService.authCompanyEmployee(AuthContext.current().requireShId(), userId);
        return ResponseUtil.ok();
    }

    /**
     * 删除单位的单位员工
     *
     * @param userId 用户id
     */
    @PostMapping("deleteCompanyEmployee")
    @Operation(summary = "删除单位的单位员工")
    public Object deleteCompanyEmployee(@RequestParam Long userId) {
        userService.deleteCompanyEmployee(AuthContext.current().requireShId(), userId);
        return ResponseUtil.ok();
    }

    /**
     * 根据手机号和商会id查询邮箱地址
     *
     * @param shId   商会id
     * @param mobile 区号-手机号
     * @return 邮箱地址
     */
    @Operation(summary = "根据手机号和商会id查询邮箱地址,用于获取邮箱验证码登录")
    // 按 token 频控：防持真实 token 批量枚举注册用户（V-05 整改，签名门之后的第二道防线）
    @TokenRateLimit(limit = 5, window = 60, key = "getEmail")
    @GetMapping("/getEmail")
    public Object getEmail(@RequestParam  Integer shId, @RequestParam  String mobile) {
        XhyUser user = userService.getOneByMobileWithoutMemberInfo(shId, mobile);
        // 统一失败文案：「未注册」与「未绑定邮箱」分开提示，等于给手机号→账号状态提供枚举信号
        if (user == null || StringUtils.isBlank(user.getEmail())) {
            return ResponseUtil.fail(456, "该手机号暂不支持邮箱登录！");
        }

        return ResponseUtil.ok(user.getEmail());
    }

    /**
     * 根据邮箱验证码登陆
     *
     * @return 登录结果
     */
    @PostMapping("/loginByEmail")
    @Operation(summary="根据邮箱验证码登陆")
    public Object loginByEmailCode(@RequestParam Integer shId, @RequestParam String mobile, @RequestParam String email,
                                   @RequestParam String code, @RequestParam String openId) {
        // loginByEmail 内部经 userClaim → LoginWriteService.bindingMember 已同步 token 身份，无需重复
        Map<String, Object> map = memberUserService.loginByEmail(shId, mobile, email, code, openId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("baseTicket")
    @Operation(summary = "获取ticket供第三方平台获取用户信息")
    public Object baseTicket(@RequestUser(false) Long userId) {
        if (userId == null) {
            return ResponseUtil.ok("");
        }
        boolean isSuc = false;
        int index = 0;
        String ticket = null;
        while (!isSuc && index < Constants.BASE_TICKET_RETRY_COUNT) {
            ticket = "XHY_" + RandomUtil.randomString(12).toUpperCase();
            isSuc = redisUtil.setIfAbsent(Constants.OPEN_TICKET + ticket, userId, 60 * 3);
            index++;
        }
        return ResponseUtil.ok(ticket);
    }

    @GetMapping("getGeoInfo")
    @Operation(summary = "根据地址获取经纬度")
    public Object getGeoInfo(@RequestParam Integer shId, @RequestParam String address) {
        return ResponseUtil.ok(TencentGeoUtil.getGeoCodeByAddress(address));
    }

    @GetMapping("showFields")
    @Operation(summary="获取名录表头")
    public Object showFields(@RequestParam Integer shId, @RequestParam(defaultValue="1") Integer memberType) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFieldsByType(shId, memberType, 2));
    }

    @GetMapping("searchFields")
    @Operation(summary="获取名录搜索条件")
    public Object searchFields(@RequestParam Integer shId, @RequestParam(defaultValue="1") Integer memberType) {
        return ResponseUtil.ok(dynamicFieldShowService.getShowFields2SearchByType(shId, memberType, 2));
    }

    @PostMapping("getMemberList")
    @Operation(summary="获取会员列表")
    public Object getMemberList(@RequestParam Integer shId, @RequestBody PcMemberSearchBo memberSearchBo) {
        return ResponseUtil.ok(memberService.getMemberListForPc(shId, memberSearchBo));
    }

}
