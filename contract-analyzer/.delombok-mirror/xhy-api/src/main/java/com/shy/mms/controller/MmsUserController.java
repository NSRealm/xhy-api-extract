package com.shy.mms.controller;

import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.RandomUtil;
import com.shy.common.annotation.*;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.auth.AuthContext;
import com.shy.common.bo.FormPageBo;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.TokenUtils;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.service.*;
import com.shy.db.vo.MemberExpireInfo;
import com.shy.wx.service.WxMyInfoService;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.EDIT_PERSON_INFO;

/**
 * @author lxl
 * @Description mms端api
 * @createTime 2023年03月24日 10:40:00
 */
@RestController
@RequestMapping("/mms")
public class MmsUserController {

    @Autowired
    private WxMyInfoService wxMyInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private RegionService regionService;
    @Autowired
    private TokenUtils tokenUtils;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private FormService formService;
    @Autowired
    private UserPointService userPointService;
    @Resource
    private CompanyService companyService;
    @Autowired
    private UserAttendService userAttendService;
    @Autowired
    private RedisUtil redisUtil;

    @PostMapping("/user/bindingMember")
    @Operation(summary = "绑定会员身份")
    @Idempotent
    public Object bindingMember(@RequestParam Integer shId, @RequestParam Long userId,
                                @RequestParam(defaultValue = "0") Long memberId) {
        memberService.updatePrincipal(shId, userId, memberId);
        return ResponseUtil.ok();
    }

    @PostMapping("/user/logout")
    @Operation(summary = "退出登录")
    public Object logout(HttpServletRequest request) {
        tokenUtils.removeToken(request);
        return ResponseUtil.ok();
    }

    // 热度排行榜
    @GetMapping("my/userDegreeListV2")
    public Object getUserDegreeListV2(@RequestParam Integer shId, @RequestParam Integer type, @RequestParam("userId") Long userId,
                                      @RequestParam(defaultValue = "0") Long memberId, String companyName,  Integer year,
                                      @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = userPointService.getWxChamberDegreeList(shId, type, memberId, userId, page, size, companyName, year);
        return ResponseUtil.ok(map);
    }

    @GetMapping("my/memberPoints")
    public Object memberPoints(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam("memberId") Long memberId) {
        return ResponseUtil.ok(userPointService.getMemberPointInfo(shId, userId, memberId));
    }

    @Operation(summary = "我的参与和我的发布 type 1 : 参与 2 发布，status 1 待参与 2 进行中 3 已参与")
    @GetMapping("my/attends")
    public Object attends(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer type, @RequestParam(defaultValue = "3") Integer status,
                          @RequestUser Long userId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(userAttendService.getList(shId, type, status, userId, page, size));
    }

    @GetMapping("my/userInfo")
    public Object userInfo(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam(defaultValue = "0") Long memberId,
                           @RequestParam(defaultValue = "0") Long offerId) {
        Map<String, Object> map = wxMyInfoService.getUserInfo(shId, userId, memberId, offerId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getJobMembership")
    public Object getJobMembership(@RequestParam Integer shId, @RequestParam Long memberId) {
        return ResponseUtil.ok(memberService.getJobMembership(memberId, shId));
    }

    @GetMapping("/defaultMemberFeePayYears")
    @Operation(summary = "会费缴纳默认年数及任职机构当前届截止时间")
    public Object defaultMemberFeePayYears(@RequestParam Integer shId, @RequestParam Long memberId) {
        return ResponseUtil.ok(memberService.getDefaultMemberFeePayYears(memberId, shId));
    }

    @GetMapping("/getJobMemberships")
    @Operation(summary="mms单位管理员帮单位员工代缴使用")
    public Object getJobMemberships(@RequestParam List<Long> memberIds) {
        return ResponseUtil.ok(memberService.getTotalFeeByMemberIds(memberIds));
    }

    @PostMapping("updateBizFieldAnswer")
    @Operation(summary="编辑会员业务字段答案")
    public Object updateBizFieldAnswer(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        memberService.updateBizFieldAnswer(fieldAnswer, true);
        return ResponseUtil.ok();
    }

    @GetMapping("contacts")
    @Operation(summary="联络人列表")
    public Object contacts(@RequestParam Integer shId, @RequestParam Long memberId) {
        List<UserFormDto> contacts = memberService.getContacts(shId, memberId);
        return ResponseUtil.ok(contacts);
    }

    @PostMapping("addContact")
    @Operation(summary="添加联络人")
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

    @GetMapping("user/userFields")
    @Operation(summary="获取用户字段")
    public Object userFields(Long userId,@RequestParam Integer shId){
        List<FormPageBo> formPageBos = formService.getUserPagesWithAnswer(shId, userId, false);
        return ResponseUtil.ok(formPageBos);
    }

    @GetMapping("user/companyFields")
    @Operation(summary="获取单位字段")
    public Object companyFields(@RequestParam Long companyId,@RequestParam Integer shId){
        List<FormPageBo> formPageBos = formService.getCompanyPagesWithAnswer(shId, companyId, false);
        return ResponseUtil.ok(formPageBos);
    }

    @GetMapping("user/delegateFields")
    @Operation(summary="获取代表人字段")
    public Object delegateFields(@RequestParam Integer shId, @RequestParam Long memberId) {
        List<FormPageBo> fields = memberService.delegateFields(shId, memberId);
        return ResponseUtil.ok(fields);
    }

    @GetMapping("user/memberFields")
    @Operation(summary="获取会员字段")
    public Object memberFields(@RequestParam Integer shId, @RequestParam Long memberId) {
        List<FormPageBo> formPageBos = memberService.getMemberPagesWithAnswer(shId, memberId);
        return ResponseUtil.ok(formPageBos);
    }

    @GetMapping("my/industryTags")
    public Object getIndustryList(@RequestParam Integer shId, @RequestParam(defaultValue = "false") Boolean used) {
        List<XhyClassification> list = userIndustryService.getListByShIdWithMember(shId, used);
        return ResponseUtil.ok(list);
    }

    @GetMapping("user/userList")
    public Object userList(@RequestParam Long memberId, Integer userType) {
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(memberId, userType);
        return ResponseUtil.ok(userList);
    }

    @GetMapping("my/companyInfo")
    public Object companyInfo(@RequestParam Long companyId) {
        return ResponseUtil.ok(wxMyInfoService.getCompany(companyId));
    }

    @GetMapping("region/regionList")
    public Object list() {
        List<RegionInfo> list = regionService.getList();
        return ResponseUtil.ok(list);
    }

    @GetMapping("region/getChildren")
    public Object list(@RequestParam Integer parentId) {
        List<RegionInfo> list = regionService.getChildren(parentId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("industry/list")
    public Object getList(@RequestParam Integer shId, @RequestParam Integer page, @RequestParam Integer limit) {
        Map<String, Object> map = classificationService.getListWithTotal(shId, ClassificationTypeEnum.INDUSTRY.getType(), page, limit);

        return ResponseUtil.ok(map);
    }

    @GetMapping("user/needImprove")
    public Object needImprove(@RequestParam Integer shId, @RequestUser Long userId) {
        return ResponseUtil.ok(userService.needImprove(shId, userId));
    }

    @PostMapping("user/updateBasicInfo")
    public Object updateBasicInfo(@RequestBody UserFormDto dto, @RequestParam Integer shId) {
        wxMyInfoService.updateBasicInfo(shId, dto);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePassword")
    @Operation(summary="修改密码")
    public Object updatePassword( @RequestParam String password, HttpServletRequest request) {
        XhyPrincipal principal = tokenUtils.getPrincipal(request);
        userService.updatePassword(principal, password);
        return ResponseUtil.ok();
    }

    /**
     * 单位员工列表
     */
    @GetMapping("user/staffList")
    @Operation(summary = "单位员工列表")
    public Object staffList(@RequestParam Long companyId, @RequestParam Integer shId,
                            String keyword, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> staffList = memberService.staffListWithApplyInfo(shId, companyId, keyword, page, size);
        return ResponseUtil.ok(staffList);
    }

    /**
     * 个人会员列表
     */
    @GetMapping("user/personalMembers")
    @Operation(summary = "某个单位的个人会员列表")
    public Object personalMembers(@RequestParam Long companyId, @RequestParam Integer shId,
                            String keyword, @LoginInfo XhyPrincipal principal,
                            @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        memberUserService.checkCompanyEmployeeOperateAuth(principal, null, true);
        Map<String, Object> personalMembers = memberService.personalMembers(shId, companyId, keyword, page, size);
        return ResponseUtil.ok(personalMembers);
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
    public Object deleteCompanyEmployee(@RequestParam Long userId, @LoginInfo XhyPrincipal principal) {
        memberUserService.checkCompanyEmployeeOperateAuth(principal, userId, false);
        userService.deleteCompanyEmployee(AuthContext.current().requireShId(), userId);
        return ResponseUtil.ok();
    }

    @PostMapping("addCompanyEmployee")
    @Operation(summary = "添加单位员工")
    @OpLogAnnotation(EDIT_PERSON_INFO)
    public Object addCompanyEmployee(@RequestBody UserFormDto user, @LoginInfo XhyPrincipal principal) {
        XhyCompany company = memberUserService.checkCompanyEmployeeOperateAuth(principal, user.getUserId(), true);
        user.setShId(company.getShId());
        user.setCompanyId(company.getId());
        user.setCompanyName(company.getCompanyName());
        userService.updatePersonInfo(user, OpEnum.COMPANY_ADMIN.getCode(), true, true);
        return ResponseUtil.ok();
    }

    @GetMapping("user/searchMember")
    @DesensitizationData
    public Object searchMember(@RequestParam Integer shId,@RequestParam String keyword){
        if (StringUtils.isBlank(keyword)) {
            return ResponseUtil.fail(456, "请输入需要查询的会员信息！");
        }
        List<MemberExpireInfo> list = memberService.getMembersByCompanyNameOrUsername(shId, keyword);
        return ResponseUtil.ok(list);
    }

    /**
     * 根据手机号或者单位名称查看会员信息
     */
    @GetMapping("user/showMemberInfo")
    @Operation(summary = "根据手机号或者单位名称查看会员信息  type : 1 手机号  2 单位名称")
    @DesensitizationData
    public Object showMemberInfo(@RequestParam Integer shId, @RequestParam String keyword, @RequestParam Integer type,
                                 @RequestParam(required = false) Integer branchId) {
        return ResponseUtil.ok(memberService.showMemberInfo(shId, keyword, type, branchId));
    }

    @GetMapping("getCompanyList")
    @Operation(summary = "根据单位名称查找单位")
    public Object getCompanyList(@RequestParam Integer shId, @RequestParam String companyName){
        return ResponseUtil.ok(companyService.getByCompanyName(shId, companyName));
    }

    /**
     * 获取公司列表 有限制数量
     */
    @GetMapping("getCompanyListWithLimit")
    public Object getCompanyListWithLimit(@RequestParam Integer shId, String companyName) {
        return ResponseUtil.ok(companyService.getByCompanyNameAndLimit(shId, companyName, 10));
    }

    private XhyCompany checkCompanyAdmin(Long requestUserId, Integer shId, Long companyId) {
        XhyCompany company = resolveManagedCompany(requestUserId, shId, companyId);
        if (company == null) {
            throw new ValidateException("无权限操作该单位");
        }
        return company;
    }

    /**
     * 解析当前用户可管理的单位（与 MMS userInfo 认定逻辑对齐）：
     * 1. checkIsCompanyAdmin（user.company_id + admin_id / 单位会员用户关联）
     * 2. xhy_company.admin_id
     * 3. 本单位会员身份（memberType=2 且 company_id 一致）
     */
    private XhyCompany resolveManagedCompany(Long requestUserId, Integer shId, Long companyId) {
        XhyCompany byLegacyCheck = memberUserService.checkIsCompanyAdmin(requestUserId);
        if (companyMatches(byLegacyCheck, shId, companyId)) {
            return byLegacyCheck;
        }
        XhyCompany byAdminId = companyService.getAdminExist(shId, requestUserId);
        if (companyMatches(byAdminId, shId, companyId)) {
            return byAdminId;
        }
        boolean hasUnitMember = memberUserService.getMemberInfoByUserId(requestUserId, MemberTypeEnum.COMPANY.getMemberType())
                .stream()
                .anyMatch(m -> shId.equals(m.getShId()) && companyId.equals(m.getCompanyId()));
        if (hasUnitMember) {
            XhyCompany company = companyService.findById(companyId, false);
            if (company != null && Objects.equals(company.getShId(), shId)) {
                return company;
            }
        }
        return null;
    }

    private static boolean companyMatches(XhyCompany company, Integer shId, Long companyId) {
        return company != null && company.getId().equals(companyId) && company.getShId().equals(shId);
    }

    @GetMapping("/user/baseTicket")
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

}
