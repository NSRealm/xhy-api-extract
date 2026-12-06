package com.shy.wx.controller;

import cn.hutool.core.comparator.VersionComparator;
import cn.hutool.core.date.DateUtil;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.*;
import com.shy.common.auth.AuthContext;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.entity.RegionInfo;
import com.shy.common.enums.ResourceEnum;
import com.shy.common.enums.ResourceOperationEnum;
import com.shy.common.enums.SmsTemplateEnum;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.bo.MemberMapSearchBo;
import com.shy.db.dao.ZpHelpDocMapper;
import com.shy.db.dto.ImproveUserInfoDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.*;
import com.shy.wx.service.WxMyInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("${minaCp.name}/wx/my")
public class WxMyInfoController {

    @Resource
    private WxMyInfoService wxMyInfoService;
    @Resource
    private MemberService memberService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private MemberUserService MemberUserService;

    @Resource
    private UserHonestyWxService userHonestyWxService;
    @Autowired
    private WxUserInfoService wxUserInfoService;
    @Autowired
    private ZpHelpDocMapper helpDocMapper;
    @Autowired
    private UserIndustryService userIndustryService;
    @Autowired
    private TagService tagService;
    @Autowired
    private SmsRecordService smsRecordService;
    @Autowired
    private UserService userService;
    @Autowired
    private UserPointService userPointService;
    @Autowired
    private JobService jobService;
    @Autowired
    private MemberFeeService memberFeeService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Autowired
    private MemberRelationService memberRelationService;
    @Autowired
    private LoginService loginService;
    @Resource
    private RegionService regionService;
    @Resource
    private CompanyService companyService;
    @Resource
    private UserAttendService userAttendService;
    @Resource
    private MembershipPaymentService membershipPaymentService;

    @GetMapping("needPop")
    public Object needPop(@RequestUser Long userId) {
        TkSmsRecord smsRecord = smsRecordService.getPopRecordByUserId(userId, SmsTemplateEnum.MEMBERSHIP_FEE_TO_MEMBER.getType());
        if (smsRecord != null) {
            //小程序弹窗，改变弹出状态·
            smsRecordService.updatePopStatus(userId, SmsTemplateEnum.MEMBERSHIP_FEE_TO_MEMBER.getType());
        }
        return ResponseUtil.ok(smsRecord != null);
    }

    @GetMapping("helpDoc")
    public Object helpDoc() {
        ZpHelpDoc doc = new ZpHelpDoc();
        doc.setType(1);
        ZpHelpDoc helpDoc = helpDocMapper.selectLimitOne(doc, null, null);
        return ResponseUtil.ok(helpDoc);
    }

    @GetMapping("/listForMap")
    @RoleLimit(resourceType = ResourceEnum.CALL_BOOK, operation = ResourceOperationEnum.ACCESS)
    @DesensitizationData
    public Object getUserForMap(@RequestParam Integer shId, Integer branchId, String username, Integer industryId) {
        MemberMapSearchBo searchBo = new MemberMapSearchBo();
        searchBo.setIndustryId(industryId);
        searchBo.setShId(shId);
        searchBo.setBranchId(branchId);
        searchBo.setKeyword(username);
        List<ZpUserListForMap> list = memberService.getUserWithBranchForMap(searchBo);
        return ResponseUtil.ok(list);
    }

    @GetMapping("companyRegions")
    public Object companyRegions(@RequestParam Integer shId, @RequestParam(defaultValue = "true") Boolean needPerson) {
        List<RegionInfo> regions = wxUserInfoService.companyRegions(shId, needPerson);
        return ResponseUtil.ok(regions);
    }

    @GetMapping("userNatives")
    @Operation(summary = "查找用户所有的籍贯信息")
    public Object userNatives(@RequestParam Integer shId) {
        List<RegionInfo> nativeCode = userService.getNativeCode(shId);
        return ResponseUtil.ok(nativeCode);
    }

    /**
     * 查找会员所有的区域信息
     */
    @GetMapping("memberRegions")
    @Operation(summary = "查找会员所有的区域信息")
    public Object memberRegions(@RequestParam Integer shId, @RequestParam(defaultValue = "false") Boolean needPerson) {
        List<RegionInfo> memberRegions = memberService.getMemberRegions(shId, needPerson);
        return ResponseUtil.ok(memberRegions);
    }

    @GetMapping("companyMap")
    public Object companyMap(@RequestParam Integer shId, String keyword, String regionCode) {
        List<ZpUserListForMap> companyMap = memberService.getCompanyMap(shId, keyword, regionCode);
        return ResponseUtil.ok(companyMap);
    }

    /**
     * 查找附近的企业
     */
    @GetMapping("nearestCompany")
    public Object nearestCompany(@RequestParam Integer shId, @RequestParam Double lng, @RequestParam Double lat, Integer industryId) {
        return ResponseUtil.ok(companyService.nearestCompany(shId, lng, lat, industryId));
    }

    @GetMapping("/branchList")
    public Object getBranchList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer branchType) {
        List<TkChamberBranch> list = chamberBranchService.getChamberBranchesOnline(shId, branchType == 0 ? null : branchType, null);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/offerBranchList")
    @Operation(summary = "可申请任职机构列表")
    public Object getOfferBranchList(@RequestParam Integer shId, @RequestParam Integer memberType) {
        List<TkChamberBranch> list = chamberBranchService.getOfferApplyBranchList(shId, memberType);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/memberApplyBranchList")
    @Operation(summary = "入会申请可选所属列表")
    public Object getMemberApplyBranchList(@RequestParam Integer shId, @RequestParam Integer memberType) {
        List<TkChamberBranch> list = chamberBranchService.getMemberApplyBranchList(shId, memberType);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/listWithOutSettledChamber")
    @Operation(summary = "获取不包含入驻商会的分支机构列表，分页")
    public Object getListWithOutSettledChamber(@RequestParam Integer shId, Integer branchType, Integer tagId, String branchName,
                                               @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = chamberBranchService.getListWithOutSettledChamberOnline(shId, branchType, tagId, branchName, page, size);
        return ResponseUtil.ok(map);
    }

    @GetMapping("companyInfo")
    public Object companyInfo(@RequestParam Long companyId) {
        return ResponseUtil.ok(wxMyInfoService.getCompany(companyId));
    }

    /**
     * 校验用户是否缴纳了某个年度的会费
     *
     * @param shId   商会id
     * @param memberId 会员id
     * @param year   年度
     * @return 用户是否缴纳了该年会费
     */
    @GetMapping("checkPaymentYear")
    @Operation(summary="校验用户是否缴纳了某个年度的会费")
    public Object checkPaymentYear( @RequestParam(name = "xh_id") Integer shId,
                                    @RequestParam(name = "myMemberId",required = false) Long memberId,
                                    @RequestParam String year) {
        if (memberId == null) {
            return ResponseUtil.levelUp();
        }
        return ResponseUtil.ok(membershipPaymentService.checkPaymentYear(shId, memberId, year));
    }

    @GetMapping("/userInfo")
    public Object userInfo(@RequestParam Integer shId, @RequestUser Long userId) {
        Map<String, Object> map = wxMyInfoService.getUserInfo(shId, userId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/getJobMembership")
    public Object getJobMembership(@RequestParam Integer shId, @RequestParam Long memberId) {
        return ResponseUtil.ok(memberService.getJobMembership(memberId, shId));
    }

    @GetMapping("/defaultMemberFeePayYears")
    @Operation(summary = "会费缴纳默认年数及任职机构当前届截止时间（不满足按年可选规则时 payYears 为 1）")
    public Object defaultMemberFeePayYears(@RequestParam(name = "xh_id") Integer shId,
                                           @RequestParam(name = "myMemberId", required = false) Long memberId) {
        if (memberId == null) {
            return ResponseUtil.levelUp();
        }
        return ResponseUtil.ok(memberService.getDefaultMemberFeePayYears(memberId, shId));
    }

    @GetMapping("/getRecordByMemberId")
    @Operation(summary = "根据会员id获取会费缴纳记录")
    public Object getRecordByMemberId(@RequestParam Long memberId, @RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = membershipPaymentService.getRecordByMemberId(shId, memberId, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("improveSelfInfo")
    @ApiDeprecated(version = "3.1.3")
    public Object improveSelfInfo(ImproveUserInfoDto dto) {
        wxMyInfoService.improveUserInfo(dto);
        return ResponseUtil.ok();
    }

    @GetMapping("needImprove")
    public Object needImprove(@RequestParam Integer shId, @RequestUser Long userId) {
        return ResponseUtil.ok(userService.needImprove(shId, userId));
    }

    @GetMapping("memberNeedImprove")
    public Object memberNeedImprove(@RequestParam Integer shId, @RequestParam Long memberId) {
        return ResponseUtil.ok(memberService.needImprove(shId, memberId));
    }

    @PostMapping("updateBasicInfo")
    public Object updateBasicInfo(@RequestBody UserFormDto dto, @RequestParam("xh_id") Integer shId) {
        wxMyInfoService.updateBasicInfo(shId, dto);
        return ResponseUtil.ok();
    }

    @GetMapping("getSelfInfo")
    public Object getSelfInfo(@RequestParam Long myUserId, @RequestUser Long userId) {
        if (!myUserId.equals(userId)) {
            return ResponseUtil.ok();
        }
        return ResponseUtil.ok(MemberUserService.getByIdWithMemberInfo(myUserId));
    }

    @GetMapping("/notify/member_ship")
    public Object getNotifyMemberShipByUserId() {
        return ResponseUtil.levelUp();
    }

    @GetMapping("/industryList")
    public Object industryList() {
        return ResponseUtil.ok();
    }

    @GetMapping("/industryTags")
    public Object getIndustryList(@RequestParam Integer shId, @RequestParam(defaultValue = "false") Boolean used) {
        List<XhyClassification> list = userIndustryService.getListByShIdWithMember(shId, used);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/memberTagTree")
    @Operation(summary = "会员标签分组树（一级分组+二级标签，小程序名录用）")
    public Object memberTagTree(@RequestParam Integer shId) {
        return ResponseUtil.ok(tagService.listMemberTagTreeForWx(shId));
    }

    @GetMapping("/regionList")
    public Object regionList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<RegionInfo> regionList = wxUserInfoService.getRegionList(shId, branchId, false);
        return ResponseUtil.ok(regionList);
    }

    @GetMapping("/provinceList")
    @Operation(summary="获取其他标签的按省分类的省份列表")
    public Object provinceList( @RequestParam Integer shId,
                                @RequestParam(defaultValue = "0") Integer branchId) {
        List<RegionInfo> regionList = wxUserInfoService.getProvinceList(shId, branchId);
        return ResponseUtil.ok(regionList);
    }

    @GetMapping("/nativeList")
    public Object nativeList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<RegionInfo> regionList = wxUserInfoService.getNativeList(shId, branchId, false);
        return ResponseUtil.ok(regionList);
    }

    @GetMapping("/subRegionList")
    public Object subRegionList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
                                @RequestParam Integer regionCode) {
        List<RegionInfo> regionList = wxUserInfoService.getSubRegionList(shId, branchId, regionCode);
        return ResponseUtil.ok(regionList);
    }

    @GetMapping("region/all")
    public Object getAllRegion(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        Map<String, Map<Integer, String>> regionList = wxUserInfoService.getAllRegion();
        return ResponseUtil.ok(regionList);
    }

    /**
     * 获取我的活动列表
     * @param shId
     * @param
     * @return
     */
    @GetMapping("/my_activity_list")
    public Object getActivityList(@RequestParam Integer shId, @RequestParam("wx_user_openid") String openId,
                                  @RequestParam Integer page, @RequestParam Integer limit) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        List<ZpMyActivityList> list = wxMyInfoService.getMyActivityList(shId, login.getUserId(), page, limit);

        return ResponseUtil.ok(list);
    }

    // 头像更改新版
    @PostMapping("/updateAvatar")
    @NeedSecCheck
    public Object updateAvatar(@RequestUser Long userId, @RequestParam @SecCheck(SecCheck.ContentType.IMG) String avatarUrl,
                               @RequestParam(name = "xh_id") Integer shId) {
        userService.updateAvatar(shId, userId, avatarUrl);
        return ResponseUtil.ok();
    }

    /**
     * 修改免冠照
     */
    @PostMapping("/updateIdPhoto")
    @NeedSecCheck
    public Object updateIdPhoto(@RequestUser Long userId, @RequestParam @SecCheck(SecCheck.ContentType.IMG) String idPhoto,
                                @RequestParam(name = "xh_id") Integer shId) {
        userService.updateIdPhoto(shId, userId, idPhoto);
        return ResponseUtil.ok();
    }

    // 设置手机号私密
    @GetMapping("/update_mobile_private")
    public Object updateUserMobilePrivate(@RequestUser Long myUserId, @RequestParam Integer mobilePrivate) {
        // 老小程序包不会传 shId，租户从登录上下文取，避免新增必填参数破坏兼容
        wxMyInfoService.updateUserMobilePrivate(myUserId, mobilePrivate, AuthContext.current().requireShId());
        return ResponseUtil.ok();
    }

    @GetMapping("/userArchivesList")
    public Object getUserArchivesList(@RequestParam Integer shId, @RequestParam("wx_user_openid") String openId,
                                      @RequestParam Integer page, @RequestParam Integer limit) {
        ZpLogin login = loginService.getByOpenId(shId, openId);
        if (login == null || login.getMemberId() == 0) {
            return ResponseUtil.fail(456, "请先登录会员！");
        }
        Map<String, Object> map = wxMyInfoService.getUserArchivesList(shId, login.getMemberId(), page, limit);

        return ResponseUtil.ok(map);
    }

    // 热度排行榜
    @GetMapping("/userDegreeListV2")
    public Object getUserDegreeListV2(@RequestParam Integer shId, @RequestParam Integer type, @RequestParam(name = "myMemberId",required = false) Long memberId
            , String companyName, @RequestUser Long userId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size, Integer year) {
        Map<String, Object> map = userPointService.getWxChamberDegreeList(shId, type, memberId, userId, page, size, companyName, year);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/memberPoints")
    public Object memberPoints(@RequestParam Integer shId, @RequestParam("userId") Long userId, Long memberId) {
        Map<String, Float> map = userPointService.getMemberPointInfo(shId, userId, memberId);
        return ResponseUtil.ok(map);
    }

    // 获取用户的诚信信息
    @GetMapping("/getUserHonestyPointAndTags")
    public Object getUserHonestyPointAndTags(@RequestParam Integer shId, @RequestParam Long userId) {
        Map<String, Object> map = userHonestyWxService.getUserHonestyWxEvaluateList(shId, userId);
        return ResponseUtil.ok(map);
    }


    // 评价用户的诚信
    @PostMapping("/addUserHonestyPoint")
    public Object addUserHonestyPoint(TKHonestyWxEvaluate record) {
        if (record.getShId() == null || null == record.getTargetUid() || record.getReviewUid() == null) {
            return ResponseUtil.badArgument();
        }

        int result = userHonestyWxService.addWxUserHonestyEvaluate(record);
        return ResponseUtil.ok(result);
    }


    @GetMapping("/getWxHonestyTagList")
    public Object getWxHonestyTagList(@RequestParam(defaultValue = "0") Integer shId) {
        List<TKHonestyWxTag> list = userHonestyWxService.getWxHonestyTagList(shId);
        return ResponseUtil.ok(list);
    }

    /**
     * 工商联专用  通讯录接口
     *
     * @return
     */
    @GetMapping("orgJobs")
    public Object orgJobs(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId) {
        List<TkOrganization> orgJobs = wxMyInfoService.getOrgJobs(shId, branchId);
        return ResponseUtil.ok(orgJobs);
    }

    /**
     * 通讯录接口---数据加密
     */
    @GetMapping("coverPhoneList")
    @RoleLimit(resourceType = ResourceEnum.CALL_BOOK, operation = ResourceOperationEnum.ACCESS)
    @DesensitizationData
    @Operation(summary = "通讯录接口 --数据脱敏")
    public Object coverPhoneList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
                                 @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Integer sort,
                                 @RequestParam(defaultValue = "10") Integer size, String username, Integer jobId,
                                 Integer orgId, Integer regionCode, Integer nativeCode, Integer industryTagId,
                                 Integer companyRegion,@RequestParam(defaultValue = "false") Boolean isOffer) {
        List<ZpPhoneList> phoneList = wxMyInfoService.getPhoneList(shId, branchId, page, sort, size, username, jobId, orgId,
                regionCode, nativeCode, industryTagId, companyRegion, isOffer);

        return ResponseUtil.ok(phoneList);
    }

    @GetMapping("phoneListV2")
    @RoleLimit(resourceType = ResourceEnum.CALL_BOOK, operation = ResourceOperationEnum.ACCESS)
    @DesensitizationData
    @Operation(summary = "通讯录接口 --数据脱敏")
    public Object phoneListV2(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId,
                              @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "0") Integer sort,
                              @RequestParam(defaultValue = "10") Integer size, String username, Integer jobId,
                              Integer orgId, Integer regionCode, Integer nativeCode, Integer industryTagId,
                              Integer companyRegion,@RequestParam(defaultValue = "false") Boolean isOffer) {
        List<ZpPhoneList> phoneList = wxMyInfoService.getPhoneList(shId, branchId, page, sort, size, username, jobId, orgId,
                regionCode, nativeCode, industryTagId, companyRegion, isOffer);
        int total = (int) PageInfo.of(phoneList).getTotal();
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", total);
        map.put("list", phoneList);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getMobileWithAuth")
    @Operation(summary = "获取脱敏的手机号")
    public Object getMobileWithAuth(@RequestParam Integer shId, @RequestParam String openId, @RequestParam Long targetId) {
        String mobile = wxMyInfoService.getMobileWithAuth(shId, openId, targetId);
        return ResponseUtil.ok(mobile);
    }

    @GetMapping("cardShareKey")
    @Operation(summary = "获取递名片的秘钥")
    public Object cardShareKey(@RequestParam Integer shId, @RequestParam String openId) {
        String shareKey = wxMyInfoService.getCardShareKey(shId, openId);
        return ResponseUtil.ok(shareKey);
    }

    @GetMapping("memberBranch")
    @Operation(summary = "通讯录分支机构（存在会员数据）")
    public Object memberBranch(@RequestParam Integer shId, @RequestParam(defaultValue = "false") Boolean isOffer) {
        List<TkChamberBranch> branches = chamberBranchService.getBranchWithMemberExist(shId, isOffer);
        return ResponseUtil.ok(branches);
    }

    @GetMapping("jobList")
    @Operation(summary = "通讯录职务（存在会员数据）")
    public Object jobList(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId,@RequestParam(defaultValue = "false") Boolean isOffer) {
        //通讯录可展示职务（含对外显示名称处理），组装下沉到 service
        List<TKJob> jobList = jobService.getAddressBookDisplayJobs(shId, branchId, isOffer);
        return ResponseUtil.ok(jobList);
    }

    @GetMapping("notifyList")
    @Operation(summary = "订单列表", parameters = {
            @Parameter(name = "needInvoice", description = "只筛选有发票的订单")
    })
    public Object notifyList(@RequestUser Long userId, Integer orderType, @RequestParam Integer shId, Integer notifyId,
                             @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(defaultValue = "false") Boolean needInvoice) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        List<PayNotifyItem> notifyList = payNotifyService.getNotifyList(userId, orderType, shId, size, page, login.getMemberId(), notifyId, needInvoice);
        return ResponseUtil.ok(notifyList);
    }

    @PostMapping("uploadPayTicket")
    public Object uploadPayTicket(@RequestParam Integer notifyId, @RequestParam String payTicket) {
        payNotifyService.uploadPayTicket(notifyId, payTicket);
        return ResponseUtil.ok();
    }

    @GetMapping("userRelations")
    public Object userRelations(@RequestParam Long userId, @RequestParam Integer shId) {
        List<UserRelationVO> relations = memberRelationService.getUserRelationsByUserId(userId, shId);
        return ResponseUtil.ok(relations);
    }

    /**
     * 会费缴纳可选择会员职级 -- 可选职务列表
     */
    @GetMapping("levelUpJobs")
    public Object levelUpJobs(@RequestParam Integer shId, @RequestParam(defaultValue = "0") Integer branchId, @RequestUser Long userId, Long memberId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        //代缴
        if(memberId != null && memberId > 0){
            login.setMemberId(memberId);
        }
        List<TKJob> levelUpJobs = jobService.getLevelUpJobs(shId, branchId, login.getMemberId());
        XhyMember member = memberService.getMemberById(login.getMemberId());
        XhyGlobalConfig chamberSetting = chamberConfigService.getGlobalConfig(shId);
        if (member != null && chamberSetting != null
                && Boolean.TRUE.equals(chamberSetting.getMemberFeeChosen())) {
            levelUpJobs.stream()
                    .filter(job -> !Objects.equals(member.getJobId(), job.getId()))
                    .forEach(job -> memberFeeService.attachJobChangeMemberFeePriceOptions(
                            member, job, chamberSetting));
        }

        return ResponseUtil.ok(levelUpJobs);
    }

    @Operation(summary = "我的参与和我的发布 type 1 : 参与 2 发布，status 1 待参与 2 进行中 3 已参与")
    @GetMapping("attends")
    public Object attends(@RequestParam Integer shId, @RequestParam Integer type, @RequestParam Integer status, @RequestUser Long userId,
                          @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(userAttendService.getList(shId, type, status, userId, page, size));
    }

    @Operation(summary = "会员动态年度报告（按年、按类型计数）")
    @GetMapping("attendYearReport")
    public Object attendYearReport(@RequestParam Integer shId, @RequestParam Integer year,
                                   @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                                   @RequestUser Long userId) {
        Long memberId = userAttendService.getSelfMemberId(shId, userId, myMemberId);
        return ResponseUtil.ok(userAttendService.getAttendYearReport(shId, memberId, year));
    }

    @Operation(summary = "会员动态列表，year 为空查全部，有值按自然年", parameters = {
            @Parameter(name = "subjectType", description = "参与对象类型：1现场活动、6在线培训、7在线考试、8问卷调查、9信息收集、10投票评选、11会员投稿、12供求、14项目合作、15数据上报"),
            @Parameter(name = "year", description = "自然年，不传则不限年份"),
            @Parameter(name = "keyword", description = "搜索词。未选类型按参与者姓名；已选类型按事项标题或参与者姓名")
    })
    @GetMapping("userAttendList")
    public Object userAttendList(@RequestParam Integer shId,
                                 @RequestParam(name = "myMemberId", required = false) Long myMemberId,
                                 @RequestUser Long userId,
                                 @RequestParam(required = false) Integer subjectType,
                                 @RequestParam(required = false) Integer year,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        Long memberId = userAttendService.getSelfMemberId(shId, userId, myMemberId);
        List<UserAttendListVo> attendList = userAttendService.getAttendListByYear(shId, memberId, year, subjectType, page, size, keyword);
        return ResponseUtil.ok(PageRespVo.page(attendList));
    }
}
