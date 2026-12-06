package com.shy.admin.controller;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.service.MemberCompanyService;

import com.github.pagehelper.PageHelper;
import com.shy.common.annotation.*;
import com.shy.admin.aop.AdminPerm;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.MemberFullInfoDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.AdminTypeEnum;
import com.shy.common.exception.AuthorityExpiredException;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.GaoDeLocationUtil;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.TencentGeoUtil;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.bo.MemberProfileExportBo;
import com.shy.db.bo.MemberProfileExportSearchBo;
import com.shy.db.bo.MemberSearchBo;
import com.shy.db.bo.UserAttendExportSearchBo;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.CHANGE_DELEGATE;

/**
 * @author XQKJ_006
 */
@RestController
@RequestMapping("/admin/user")
@Tag(name=  "会员管理")
public class AdminMemberController {

    @Resource
    private MemberService memberService;
    @Resource
    private MemberQueryService memberQueryService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private WxUserInfoService wxUserInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberCompanyService MemberCompanyService;
    @Autowired
    private CompanyBusinessQueryService companyBusinessQueryService;
    @Autowired
    private MemberCommitteeQueryService memberCommitteeQueryService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private UserAttendService userAttendService;
    @Autowired
    private FormService formService;
    @Autowired
    private MemberDepartRefundService memberDepartRefundService;
    @Resource
    private MemberProfileExportService memberProfileExportService;

    @GetMapping("getPoliticGroup")
    @Operation(summary = "获取政治面貌")
    public Object getPoliticGroup(@RequestShId Integer shId) {
        String politicalLandscape = userService.getPoliticalLandscape(shId);
        return ResponseUtil.ok(politicalLandscape);
    }

    @GetMapping("companyBusiness")
    @Operation(summary = "获取单位的工商信息")
    @Idempotent(uniqSufIdx = {0})
    public Object companyBusiness(@RequestParam String companyName) {
        List<XhyCompanyBusiness> companyBusiness = companyBusinessQueryService.getCompanyBusiness(companyName);
        return ResponseUtil.ok(companyBusiness);
    }

    @PostMapping("/memberList")
    @Operation(summary = "会员列表 ---")
    @DesensitizationData()
    public Object memberList(@RequestBody @Validated MemberSearchBo memberSearchBo, @LoginInfo XhyPrincipal principal) {
        Map<String, Object> map = memberService.searchMembers(memberSearchBo, principal.getUserId(), principal.getAdminBranch(), principal.getIsAdmin());
        return ResponseUtil.ok(map);
    }

    /**
     * 会员列表左侧等级栏的数据：各等级人数。
     *
     * <p>入参与列表一致，但忽略 {@code jobId}（保证切换等级时各等级人数不跳变）与分页参数；
     * 只返回有会员的等级，0 人等级由前端补 0。</p>
     */
    @PostMapping("/memberJobCount")
    @Operation(summary = "会员等级人数统计")
    public Object memberJobCount(@RequestBody @Validated MemberSearchBo memberSearchBo, @LoginInfo XhyPrincipal principal) {
        List<MemberJobCountVo> list = memberService.countMembersByJob(memberSearchBo, principal.getUserId(),
                principal.getAdminBranch(), principal.getIsAdmin());
        return ResponseUtil.ok(list);
    }

    @GetMapping("/offerList")
    @Operation(summary = "单位会员下的任职人员列表")
    @DesensitizationData()
    public Object memberList(@RequestShId Integer shId, @RequestParam Long memberId,@RequestParam Integer page,@RequestParam Integer size) {
        Map<String, Object> map = memberService.getOfferListByLinkId(memberId, page, size, shId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/memberCardInfo")
    @Operation(summary="会员卡片信息")
    public Object getMemberCardInfo( @RequestShId Integer shId,
                                     @RequestParam Long memberId) {
        MemberCardInfoVo memberCardInfo = memberService.getMemberCardInfo(shId, memberId);
        return ResponseUtil.ok(memberCardInfo);
    }

    @GetMapping("/memberProcessList")
    @Operation(summary = "会员申请流程列表")
    public ApiResult<PageRespVo<MemberProcessListVo>> memberProcessList(@RequestShId Integer shId,
                                                                        @RequestParam Long memberId,
                                                                        @RequestParam(defaultValue = "1") Integer page,
                                                                        @RequestParam(defaultValue = "10") Integer size) {
        // 租户由 @RequestShId 从登录态解析，shId 已是当前租户，不再与手工 principal 比较
        return ApiResult.ok(memberQueryService.getMemberProcessList(shId, memberId, page, size));
    }

    @Operation(summary = "获取最新动态")
    @GetMapping("getLatestUpdate")
    public Object attends(@RequestShId Integer shId, Long userId, Long memberId,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(userAttendService.getAttendList(shId, memberId, userId, page, size, null, null, null));
    }

    @Operation(summary = "会员动态列表，按 memberId 查询；year 为空查全部，有值按自然年", parameters = {
            @Parameter(name = "subjectType", description = "参与对象类型：1现场活动、6在线培训、7在线考试、8问卷调查、9信息收集、10投票评选、11会员投稿、12供求、14项目合作、15数据上报"),
            @Parameter(name = "year", description = "自然年，不传则不限年份"),
            @Parameter(name = "keyword", description = "搜索词。未选类型按参与者姓名；已选类型按事项标题或参与者姓名")
    })
    @GetMapping("/userAttendList")
    public ApiResult<PageRespVo<UserAttendListVo>> attends(@RequestShId Integer shId,
                                          @RequestParam Long memberId,
                                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                          @RequestParam(required = false) Integer subjectType, @RequestParam(required = false) Integer year,
                                          @RequestParam(required = false) String keyword) {
        List<UserAttendListVo> attendList = userAttendService.getAttendListByYear(shId, memberId, year, subjectType, page, size, keyword);
        return ApiResult.ok(PageRespVo.page(attendList));
    }

    @Operation(summary = "会员动态年度报告（按年、按类型计数）")
    @GetMapping("/attendYearReport")
    public ApiResult<UserAttendYearReportVo> attendYearReport(@RequestShId Integer shId,
                                                              @RequestParam Long memberId,
                                                              @RequestParam Integer year) {
        return ApiResult.ok(userAttendService.getAttendYearReport(shId, memberId, year));
    }

    @Operation(summary = "删除会员动态（仅超管）。单位会员传入 memberId 时删除该单位同一主体下全部参与者动态")
    @PostMapping("/deleteUserAttend")
    public Object deleteUserAttend(@RequestShId Integer shId, @RequestParam Long id,
                                   @RequestParam(required = false) Long memberId, @LoginInfo XhyPrincipal principal) {
        if (!AdminTypeEnum.isSuper(principal.getIsAdmin())) {
            return ResponseUtil.fail(-1, "无权操作");
        }
        userAttendService.deleteByAdmin(shId, id, memberId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "导出最新动态")
    @GetMapping("exportAttends")
    public Object exportAttends(@RequestShId Integer shId, @RequestParam(name = "memberIds")List<Long> memberIds, Date startTime, Date endTime) {
        return ResponseUtil.ok(userAttendService.export(shId, memberIds, startTime, endTime));
    }

    @PostMapping("exportAttendsBySearch")
    @Operation(summary = "按会员列表筛选条件导出会员动态（跨页，异步任务）")
    public Object exportAttendsBySearch(@RequestBody @Validated UserAttendExportSearchBo params,
                                        @LoginInfo XhyPrincipal principal, HttpServletRequest request) {
        params.setCurrentAdminBranch(principal.getAdminBranch());
        params.setCurrentAdminLevel(principal.getIsAdmin());
        userAttendService.validateAttendExportTime(params.getAttendStartTime(), params.getAttendEndTime());
        if (StringUtils.isBlank(params.getExportTitle())) {
            params.setExportTitle("会员动态");
        }
        exportTaskService.addTask(params.getShId(), JsonUtils.objectToJson(params), params.getExportTitle(),
                TaskTypeEnum.MEMBER_ATTEND_EXPORT, request);
        return ResponseUtil.ok();
    }

    @GetMapping("/userCard")
    @Operation(summary="用户卡片信息")
    public Object getUserCardInfo( @RequestShId Integer shId,
                                   @RequestParam Long userId) {
        UserCardInfoVo userCardInfoVo = MemberUserService.getUserCardInfo(shId, userId);
        return ResponseUtil.ok(userCardInfoVo);
    }

    @GetMapping("/getMemberUsers")
    @Operation(summary="获取会员的代表人和联系人")
    public Object getMemberUsers( @RequestShId Integer shId,
                                  @RequestParam Long memberId) {
        return ResponseUtil.ok(memberUserService.getByMemberIdAndUserType(memberId, null, shId));
    }

    @GetMapping("getUserLatestUpdate")
    @Operation(summary="获取用户最新动态")
    public Object getUserLatestUpdate( @RequestShId Integer shId,
                                       @RequestParam Long userId,
                                       @RequestParam(defaultValue = "1") Integer pageNum,
                                       @RequestParam(defaultValue = "3") Integer pageSize) {
        //查询当前用户活动报名信息
        PageHelper.startPage(pageNum, pageSize);
        List<MemberLatestUpdateVo> list = signUpUserService.getUserLatestUpdate(shId, userId);
        return ResponseUtil.ok(list);
    }

    @Operation(summary = "根据companyId分页查询单位员工")
    @GetMapping("/staffList/{id}")
    public Object staffList( @PathVariable(value = "id") Long companyId, String keyword,
                             @RequestShId Integer shId,
                             @RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10") Integer pageSize) {
        return ResponseUtil.ok(memberService.staffList(shId, companyId, keyword, pageNum, pageSize));
    }

    /**
     * 新增type 为 0 的情况 为解决证书所属输入框选择问题
     *
     * @param shId       商会id
     * @param type       1 2 3 0
     * @param searchText 关键字
     */
    @Operation(summary="根据userName或者companyName或者手机号查询人员")
    @GetMapping("/findMemberUsers")
    public Object findMemberUsers( @RequestShId Integer shId,
                                   @RequestParam Integer type,
                                   @RequestParam String searchText,
                                   @RequestParam(defaultValue = "true", required = false)Boolean withJobName,
                                   @RequestParam(defaultValue = "20", required = false)Integer limit) {
        if (type != 2) {
            List<XhyUser> users = MemberUserService.searchUserWithJobName(shId, type, searchText, limit);
            return ResponseUtil.ok(users);
        } else {
            List<XhyCompany> companyList = MemberCompanyService.getCompanyMembers(shId, searchText, null);
            return ResponseUtil.ok(companyList);
        }
    }

    @GetMapping("memberFields")
    @Operation(summary="获取会员字段")
    public Object memberFields(@RequestShId Integer shId,@RequestParam Integer memberType) {
        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, memberType);
        return ResponseUtil.ok(memberPageFields);
    }

    @GetMapping("memberDetail")
    @Operation(summary="获取会员详情")
    public Object memberDetail(@RequestShId Integer shId, @RequestParam Long memberId) {
        MemberFormInfo memberInfo = memberService.memberFormInfo(shId, memberId);
        return ResponseUtil.ok(memberInfo);
    }

    @PostMapping("createMember")
    @AdminPerm("memberList.edit")
    @Operation(summary="新增会员")
    @AdminOperateLog(AdminOperateEnum.ADD_MEMBER)
    @Idempotent
    public Object createMember(@OperateLogParam @RequestBody MemberFullInfoDto memberFullInfoDto, @RequestUser Long userId) {
        memberFullInfoDto.setAdminId(userId);
        return ResponseUtil.ok(memberService.createMember(memberFullInfoDto));
    }

    @PostMapping("addContact")
    @Operation(summary="添加联络人")
    @Idempotent
    public Object addContact(@RequestBody UserFormDto contact) {
        Long userId = memberService.addContact(contact, false);
        return ResponseUtil.ok(userId);
    }

    @PostMapping("updateContactTag")
    @Operation(summary="修改联络人标签")
    public Object updateContactTag(@RequestShId Integer shId, @RequestParam Long userId,@RequestParam Long memberId,@RequestParam Integer tagId) {
        memberUserService.updateContactTag(shId, memberId, userId, tagId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteContact")
    @Operation(summary="删除联络人")
    public Object deleteContact(@RequestShId Integer shId, @RequestParam Long userId,@RequestParam Long memberId) {
        memberService.deleteContact(shId, memberId, userId,false);
        return ResponseUtil.ok();
    }

    @PostMapping("updateBizFieldAnswer")
    @Operation(summary="编辑会员业务字段答案")
    @Idempotent
    public Object updateBizFieldAnswer(@RequestShId Integer shId, @RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        memberService.updateBizFieldAnswer(fieldAnswer, false, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateShowType")
    @AdminPerm("memberList.edit")
    @Operation(summary = "修改会员展示类型")
    public Object updateShowType(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Integer showType) {
        memberService.updateShowType(shId, memberId, showType);
        return ResponseUtil.ok();
    }

    @PostMapping("updateDelegateBirthdayLunar")
    @AdminPerm({"memberList.edit", "memberOfferList.edit"})
    @Operation(summary = "修改会员代表人生日类型 0 阳历 1 阴历")
    public Object updateDelegateBirthdayLunar(@RequestShId Integer shId, @RequestParam Long userId, @RequestParam Integer isLunarCalendar) {
        userService.updateDelegateBirthdayLunar(shId, userId, isLunarCalendar);
        return ResponseUtil.ok();
    }


    @PostMapping("changeDelegate")
    @Operation(summary="更换代表人")
    @Idempotent
    @OpLogAnnotation(CHANGE_DELEGATE)
    public Object changeDelegate(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam String mobile) {
        memberService.changeDelegate(shId, memberId, mobile);
        return ResponseUtil.ok();
    }

    @PostMapping("batchGenerateMemberRegion")
    @Operation(summary="批量生成会员区域")
    public Object batchGenerateMemberRegion(@RequestShId Integer shId) {
        memberService.batchGenerateMemberRegion(shId);
        return ResponseUtil.ok();
    }

    @GetMapping("/regionList")
    @Operation(summary = "可筛选的区域列表")
    public Object regionList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<RegionInfo> regionList = wxUserInfoService.getRegionList(shId, branchId, false);
        return ResponseUtil.ok(regionList);
    }

    @GetMapping("/nativeList")
    @Operation(summary = "可筛选的籍贯列表")
    public Object nativeList(@RequestShId Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<RegionInfo> regionList = wxUserInfoService.getNativeList(shId, branchId, false);
        return ResponseUtil.ok(regionList);
    }


    @PostMapping("/deleteMember")
    @AdminOperateLog(AdminOperateEnum.DELETE_MEMBER)
    @Operation(summary="删除会员")
    public Object deleteMember( @RequestShId Integer shId, @OperateLogParam @RequestParam Long memberId) {
        memberService.deleteMember(shId, memberId);
        return ResponseUtil.ok();
    }

    @PostMapping("/updateCustomFee")
    @Operation(summary = "修改自定义会费")
    public Object updateCustomFee(@RequestShId Integer shId,
                                  @RequestParam(required = false) BigDecimal customFee,
                                  @RequestParam(required = false) String customFeePriceConfig,
                                  @RequestParam Long memberId) {
        memberService.updateCustomFee(shId, memberId, customFee, customFeePriceConfig);
        return ResponseUtil.ok();
    }

    @PostMapping("/batchTransferMember")
    @Operation(summary="批量转会/批量修改任职")
    @Idempotent
    public Object batchTransferMember(@RequestShId Integer shId,
                                       @RequestParam Integer branchId,
                                       @RequestParam(required = false) List<Long> memberIds,
                                       @RequestParam List<Integer> jobIds,
                                       @RequestParam Integer transferType,
                                       @RequestParam(required = false) List<Long> offerIds) {
        Map<String, Object> map = memberService.batchTransferMember(shId, branchId, memberIds, jobIds, transferType, offerIds);
        return ResponseUtil.ok(map);
    }

    /**
     * 修改排序号
     */
    @PostMapping("/move")
    @Operation(summary = "修改会员排序号")
    public Object move(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Integer sortOrder) {
        memberService.updateSort(shId, memberId, sortOrder);
        return ResponseUtil.ok();
    }

    @PostMapping("/depart")
    @AdminOperateLog(AdminOperateEnum.DEPART_MEMBER)
    @Operation(summary = "会员退会")
    public Object userDepart(@RequestShId Integer shId, @OperateLogParam TkUserDepart departUser) {
        // 退会目标租户由登录态决定，避免请求体传其他协会 shId
        departUser.setShId(shId);
        if (null == departUser.getMemberId()) {
            return ResponseUtil.badArgument();
        }
        memberService.userDepartAndBranch(departUser);
        return ResponseUtil.ok();
    }

    @GetMapping("/departRefund/orderList")
    @Operation(summary = "会员退会退费可选订单")
    public Object departRefundOrderList(@RequestShId Integer shId, @RequestParam Integer departId) {
        return ResponseUtil.ok(memberDepartRefundService.getOrderList(shId, departId));
    }

    @PostMapping("/departRefund")
    @AdminOperateLog(AdminOperateEnum.DEPART_MEMBER)
    @Operation(summary = "会员退会退费")
    @Idempotent
    public Object departRefund(@RequestShId Integer shId, @RequestParam Integer departId, @RequestParam Integer payId) {
        if (shId == null || departId == null || payId == null) {
            return ResponseUtil.badArgument();
        }
        memberDepartRefundService.departRefund(shId, departId, payId);
        return ResponseUtil.ok("已发起退费，请稍后查看退款状态！");
    }

    @PostMapping("/batchDepart")
    @AdminOperateLog(AdminOperateEnum.BATCH_DEPART_MEMBER)
    @Operation(summary = "会员批量退会")
    public Object batchDepart(@RequestShId Integer shId, @OperateLogParam @RequestBody List<TkUserDepart> departUserList,
                              @RequestUser Long userId) {
        for (TkUserDepart departUser : departUserList) {
            // 批量退会每一行都落在当前租户，忽略请求体 shId
            departUser.setShId(shId);
            if (null == departUser.getMemberId()) {
                return ResponseUtil.badArgument();
            }
        }
        if(CollectionUtils.isEmpty(departUserList)){
            return ResponseUtil.ok();
        }
        memberService.batchDepart(departUserList);
        return ResponseUtil.ok();
    }

    @PostMapping("/recoverMember")
    @AdminOperateLog(AdminOperateEnum.PROMOTE_MEMBER)
    @Operation(summary = "恢复退会会员")
    public Object recoverMember(@OperateLogParam @RequestParam Integer departId, @RequestShId Integer shId) {
        String recoverDisabledReason = memberDepartRefundService.getRecoverDisabledReason(shId, departId);
        if (StringUtils.isNotBlank(recoverDisabledReason)) {
            return ResponseUtil.fail(-1, recoverDisabledReason);
        }
        memberService.recoverMember(departId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/list_for_map")
    @Operation(summary = "会员地图")
    public Object getUserForMap(@Validated @RequestBody MemberMapSearchBo searchBo) {
        List<ZpUserListForMap> list = memberService.getUserWithBranchForMap(searchBo);
        return ResponseUtil.ok(list);
    }

    @PostMapping("/update_mobile_private")
    @Operation(summary = "手机号隐藏")
    public Object updateUserMobilePrivate(@RequestShId Integer shId,
                                          @RequestParam Long userId,
                                          @RequestParam Integer mobilePrivate) {
        userService.updateMobilePrivate(shId, userId, mobilePrivate);
        return ResponseUtil.ok();
    }

    @PostMapping("updateExpireTime")
    @Operation(summary = "批量修改有效期")
    @Idempotent
    public Object updateExpireTime(@RequestShId Integer shId, @RequestParam List<Long> memberIds, Date expireTime) {
        memberService.updateExpireTime(shId, memberIds, expireTime);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePayedTo")
    @Operation(summary = "更新会员缴费截止日期")
    @Idempotent
    public Object updatePayedTo(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Date payedTo) {
        memberService.updatePayedTo(shId, memberId, payedTo);
        return ResponseUtil.ok();
    }

    @PostMapping("updateNote")
    @Operation(summary="修改备注")
    @Idempotent
    public Object updateNote(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam String note) {
        memberService.updateNote(shId, memberId, note);
        return ResponseUtil.ok();
    }


    @PostMapping("batchUpdatePayedTo")
    @Operation(summary="批量更新会员缴费截止日期")
    @Idempotent
    public Object batchUpdatePayedTo(@RequestShId Integer shId,  @RequestParam List<Long> memberIds,
                                     @RequestParam Date payedTo) {
        memberService.batchUpdatePayedTo(shId, memberIds, payedTo);
        return ResponseUtil.ok();
    }

    @PostMapping("/getUserListForExport")
    @AdminOperateLog(AdminOperateEnum.EXPORT_USER_LIST)
    @Operation(summary="导出会员列表")
    public Object exportMemberInfo(@OperateLogParam @RequestBody @Validated MemberSearchBo params,
                                   @LoginInfo XhyPrincipal principal, HttpServletRequest request) {
        params.setCurrentAdminBranch(principal.getAdminBranch());
        params.setCurrentAdminLevel(principal.getIsAdmin());
        exportTaskService.addTask(params.getShId(), JsonUtils.objectToJson(params), params.getExportTitle(), TaskTypeEnum.MEMBER_EXPORT, request);
        return ResponseUtil.ok();
    }

    @GetMapping("/getUserArchivesList")
    @Operation(summary="获取会员档案")
    public Object getUserArchivesList(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Integer page, @RequestParam Integer limit) {
        Map<String, Object> map = memberService.getUserArchivesList(shId, memberId, page, limit);
        return ResponseUtil.ok(map);
    }

    @PostMapping("/addUserArchives")
    @Operation(summary="添加会员档案")
    public Object addUserArchives(@RequestShId Integer shId, TkUserArchives record) {
        // 租户由登录态覆盖，避免请求体传其他协会 shId
        record.setShId(shId);
        if (record.getMemberId() == null) {
            return ResponseUtil.badArgument();
        }

        int result = memberService.addUserArchives(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateUserArchives")
    @Operation(summary="修改会员档案")
    public Object updateUserArchives(@RequestShId Integer shId, TkUserArchives record) {
        // 租户由登录态覆盖，service 按 id + shId 更新
        record.setShId(shId);
        if (record.getId() == null) {
            return ResponseUtil.badArgument();
        }

        int result = memberService.updateUserArchives(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/deleteUserArchives")
    @Operation(summary="删除会员档案")
    public Object deleteUserArchives(@RequestShId Integer shId, @RequestParam Long id) {
        int result = memberService.deleteUserArchives(shId, id);
        return ResponseUtil.ok(result);
    }

    @GetMapping("/getUserListByKeyword")
    @Operation(summary = "根据姓名、手机号或身份证搜索用户信息，最多20条")
    public Object getUserListByKeyword(@RequestShId Integer shId, String keyword) {
        if (StringUtils.isEmpty(keyword)) {
            return ResponseUtil.ok();
        }
        List<XhyUser> list = MemberUserService.getListByKeyword(shId, keyword);
        return ResponseUtil.ok(list);
    }

    @PostMapping("sortByName")
    @Operation(summary = "根据会员姓名调整排序号")
    public Object sortByName(@RequestShId Integer shId, @RequestParam Integer jobId,
                             @RequestParam(defaultValue = "0") Integer branchId) {
        memberService.sortByName(shId, jobId, branchId);
        return ResponseUtil.ok();
    }

    @PostMapping("reSort")
    @Operation(summary = "根据现有排序号，重排同一职务下的会员序号")
    public Object reSort(@RequestShId Integer shId, @RequestParam Integer jobId,
                         @RequestParam(defaultValue = "0") Integer branchId) {
        memberService.reSort(shId, jobId, branchId);
        return ResponseUtil.ok();
    }

    @GetMapping("loginLogs")
    @Operation(summary = "小程序登录日志")
    public Object loginLogs(@RequestShId Integer shId, @RequestParam(defaultValue = "1") Integer page, Boolean authMobile,
                            @RequestParam(defaultValue = "10") Integer size, Integer type) {
        return ResponseUtil.ok(loginService.getLoginLogs(shId, page, size, type, authMobile));
    }


    @GetMapping("exportMemberInfo")
    @Operation(summary = "会员信息导出word")
    public Object exportMemberInfo(@RequestShId Integer shId, @RequestParam Long memberId) {
        String url = memberService.exportMemberInfo(shId, memberId);
        return ResponseUtil.ok(url);
    }

    @PostMapping("exportMemberProfile")
    @Operation(summary = "会员信息表导出（会员视图单份，异步任务出 PDF）")
    @AdminPerm("memberList.export")
    public Object exportMemberProfile(@RequestBody @Validated MemberProfileExportBo params, HttpServletRequest request) {
        memberProfileExportService.submitSingle(params, request);
        return ResponseUtil.ok();
    }

    @PostMapping("exportMemberProfileBySearch")
    @Operation(summary = "会员信息表导出（会员列表按当前筛选条件导出全部，异步任务，一人一份 PDF 打包 zip）")
    @AdminPerm("memberList.export")
    public Object exportMemberProfileBySearch(@RequestBody @Validated MemberProfileExportSearchBo params,
                                              @LoginInfo XhyPrincipal principal) {
        memberProfileExportService.submitBySearch(params, principal);
        return ResponseUtil.ok();
    }

    /**
     * 认证单位的单位员工
     *
     * @param userId 用户id
     */
    @PostMapping("authCompanyEmployee")
    @Operation(summary = "认证单位的单位员工")
    public Object authCompanyEmployee(@RequestShId Integer shId, @RequestParam Long userId) {
        userService.authCompanyEmployee(shId, userId);
        return ResponseUtil.ok();
    }

    /**
     * 批量认证单位的单位员工
     *
     * @param userIds 用户id列表
     */
    @PostMapping("batchAuthCompanyEmployee")
    @Operation(summary = "批量认证单位的单位员工")
    public Object batchAuthCompanyEmployee(@RequestShId Integer shId, @RequestBody Map<String, Object> body) {
        Object rawUserIds = body.get("userIds");
        if (!(rawUserIds instanceof List) || CollectionUtils.isEmpty((List<?>) rawUserIds)) {
            return ResponseUtil.fail(-1, "userIds 不能为空");
        }
        List<Long> userIds = ((List<?>) rawUserIds).stream()
                .map(item -> item instanceof Long ? (Long) item : Long.valueOf(item.toString()))
                .collect(java.util.stream.Collectors.toList());
        userService.batchAuthCompanyEmployee(shId, userIds);
        return ResponseUtil.ok();
    }

    /**
     * 删除单位的单位员工
     *
     * @param userId 用户id
     */
    @PostMapping("deleteCompanyEmployee")
    @Operation(summary = "删除单位的单位员工")
    public Object deleteCompanyEmployee(@RequestShId Integer shId, @RequestParam Long userId) {
        userService.deleteCompanyEmployee(shId, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("getMemberUserByIds")
    @Operation(summary = "根据id批量获取用户信息")
    public Object getMemberUserByIds(@RequestShId Integer shId, @RequestParam List<Long> userIds) {
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds, shId);
        return ResponseUtil.ok(userMap.values());
    }

    @PostMapping("allocateAdmin")
    @Operation(summary = "给会员分配管理员")
    public Object allocateAdmin(@RequestShId Integer shId, @RequestParam List<Long> memberIds, @RequestParam Long adminId) {
        memberService.allocateAdmin(shId, memberIds, adminId);
        return ResponseUtil.ok();
    }

    @GetMapping("committeeMembers")
    @Operation(summary = "获取关注专委会的会员列表")
    // 行结构复用 MemberListItem（其 mobile 带 @Desensitization），必须与会员列表一样打开脱敏上下文，
    // 否则兜底取到的 row.mobile 会以明文返回（列表脱敏口径被绕过）
    @DesensitizationData()
    public Object committeeMembers(@RequestShId Integer shId, @RequestParam Integer branchId,
                                   @RequestParam Integer memberType,
                                   @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = memberCommitteeQueryService.getCommitteeMembers(shId, branchId, memberType, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("committeeMemberDetail")
    @Operation(summary = "获取关注专委会的会员详情")
    public Object committeeMemberDetail(@RequestShId Integer shId, @RequestParam Long memberId, @RequestParam Long userId) {
        CommitteeMemberDetailVo detailVo = memberService.getCommitteeMemberDetail(memberId, userId, shId);
        return ResponseUtil.ok(detailVo);
    }

    /**
     * 专委会关注/取关记录（bug 8166）。
     *
     * <p>分会身份只能看本机构：branchId 取登录身份、忽略前端传参；总会可按专委会、动作筛选。
     * shId 以登录身份为准，前端传参只作兜底。</p>
     */
    @GetMapping("committeeFollowLogs")
    @Operation(summary = "获取专委会关注/取关记录")
    public Object committeeFollowLogs(@RequestShId Integer shId,
                                      @RequestParam(required = false) Integer branchId,
                                      @RequestParam(required = false) Integer opType,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "20") Integer size,
                                      @LoginInfo XhyPrincipal principal) {
        // 注意：不能写成 `int ? int : Integer` 的三目 —— 两边会被提升成 int，
        // branchId 为空（总会看全部）时在拆箱处 NPE。
        Integer filterBranchId = branchId;
        if (principal.getAdminBranch() > 0) {
            filterBranchId = principal.getAdminBranch();
        }
        Integer loginShId = principal.getShId() != null ? principal.getShId() : shId;
        Map<String, Object> map = memberCommitteeQueryService.getCommitteeFollowLogs(loginShId, filterBranchId, opType, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getExistCompanyMember")
    @Operation(summary = "跟进单位名称查询单位会员的单位信息")
    public Object getExistCompanyMember(@RequestShId Integer shId, @RequestParam String companyName) {
        XhyCompany company = MemberCompanyService.getExistCompanyMemberByCompanyName(shId, companyName);
        return ResponseUtil.ok(company);
    }

    /**
     * 获取单位会员列表
     */
    @GetMapping("getCompanyMembers")
    @Operation(summary = "根据单位名称模糊查询，获取单位会员列表")
    public Object getCompanyList(@RequestShId Integer shId, @RequestParam String company, Integer orgId) {
        List<XhyCompany> companyList = MemberCompanyService.getCompanyMembers(shId, company, orgId);
        return ResponseUtil.ok(companyList);
    }

    @GetMapping("getUserMobile")
    @Operation(summary = "根据userId获取用户手机号")
    public Object getUserMobile(@RequestShId Integer shId, @RequestParam Long userId) {
        XhyUser user = userService.getByIdAndShId(userId, shId);
        return ResponseUtil.ok(user == null ? null : user.getMobile());
    }

    @GetMapping("exportMemberFeeExpireRecord")
    @Operation(summary="导出会费逾期记录")
    public Object exportMemberFeeExpireRecord( @RequestShId Integer shId,
                                               @RequestParam(required = false) Date expireTime,
                                               @RequestParam(required = false) Long adminId,
                                               @RequestParam(required = false) String keyword,
                                               @RequestParam(required = false) Boolean expired,
                                               @RequestParam(required = false) Integer jobId,
                                               HttpServletRequest request,
                                               @RequestParam(required = false) List<Long> memberIds) {
        String url = memberService.exportMemberFeeExpireRecord(shId, expireTime, adminId, keyword, expired, request,
                memberIds, jobId);
        return ResponseUtil.ok(url);
    }

    /**
     * 根据手机号或者单位名称查看会员信息
     */
    @GetMapping("showMemberInfo")
    @Operation(summary = "根据手机号或者单位名称查看会员信息  type : 1 手机号  2 单位名称")
    @DesensitizationData
    public Object showMemberInfo(@RequestShId Integer shId, @RequestParam String keyword, @RequestParam Integer type,
                                 @RequestParam(required = false) Integer branchId) {
        return ResponseUtil.ok(memberService.showMemberInfo(shId, keyword, type, branchId));
    }

    @GetMapping("getGeoInfo")
    @Operation(summary = "根据地址获取经纬度")
    public Object getGeoInfo(@RequestShId Integer shId, @RequestParam String address) {
        return ResponseUtil.ok(TencentGeoUtil.getGeoCodeByAddress(address));
    }

    @GetMapping("getGeoInfoByLocation")
    @Operation(summary = "根据经纬度获取地址")
    public Object getGeoInfoByLocation(@RequestParam String location) {
        return ResponseUtil.ok(GaoDeLocationUtil.getAddressInfoByLocation(location));
    }
}
