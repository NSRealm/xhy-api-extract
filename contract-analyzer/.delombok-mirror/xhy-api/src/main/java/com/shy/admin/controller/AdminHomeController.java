package com.shy.admin.controller;


import com.google.common.collect.Lists;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.Constants;
import com.shy.common.util.DateUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.vo.SearchResultVO;
import com.shy.common.vo.StatBoardDataVo;
import com.shy.db.enums.PayTypeEnum;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpStatisticsReportTemporary;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/admin/home")
@Tag(name = "首页统计api")
public class AdminHomeController {

    @Resource
    private UserApplyService userApplyService;
    @Resource
    private UserBirthDayService userBirthDayService;
    @Resource
    private ChamberService chamberService;
    @Resource
    private StatisticsReportService statisticsReportService;
    @Resource
    private SupplyDemandService supplyDemandService;
    @Autowired
    private CertService certService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private CommentService commentService;
    @Autowired
    private MemberServiceService memberServiceService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private ChamberAuditService auditService;
    @Autowired
    private CdnFlowStatService cdnFlowStatService;
    @Autowired
    private CosInfoService cosInfoService;
    @Autowired
    private XhyAuditRecordService auditRecordService;
    @Autowired
    private CompanyShowService companyShowService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Resource
    private UserService userService;
    @Resource
    private LoginService loginService;
    @Resource
    private SignUpUserService signUpUserService;
    @Resource
    private CompanyService companyService;
    @Resource
    private ProcessService processService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private ProductService productService;
    @Resource
    private PractitionerService practitionerService;
    @Autowired
    private SearchService searchService;

    @GetMapping("/remind")
    @Operation(summary = "获取待办事项数量")
    public Object getList(@RequestShId Integer shId, Integer branchId, @RequestParam(defaultValue = "3") Integer before,
                          @RequestParam(defaultValue = "3") Integer after, @LoginInfo XhyPrincipal principal) {
        Long userId = principal.getUserId();
        Integer applyChamberCount = userApplyService.getNotAuditCount(shId, 11, branchId);
        Integer companySettleAudit = userApplyService.getNotAuditCount(shId, 12, branchId);

        TkChamber chamber = chamberService.findById(shId);
        Map<Integer, List<Integer>> reportTimeList = statisticsReportService.getReportYearListForHome(shId);
        Integer supplyDemandCount = supplyDemandService.selectCountForHome(shId, Arrays.asList(0, 1));

        Map<String, Object> map = new HashMap<>();
        map.put("applyChamberCount", applyChamberCount);
        map.put("companySettleAudit", companySettleAudit);
        map.put("smsNumber", chamber == null ? 0 : chamber.getSmsNumber());
        map.put("supplyDemandCount", supplyDemandCount);
        map.put("reportTimeList", reportTimeList);
        map.put("commentAuditCount", commentService.getWaitAuditCountByShId(shId));
        //报名审核
        map.put("codeAuditCount", signUpRequestService.getRequestAuditCountByShId(shId));
        //流量、cos内存使用统计
        map.put("usedFlow", cdnFlowStatService.getShFlowStatisByShId(shId, null));
        map.put("shCosFileSize", cosInfoService.getCosFileSizeByShId(shId));
        if ((Constants.isDep() && shId.equals(261)) || (Constants.isProd() && shId.equals(225))) {
            map.put("cdnFlow", cdnFlowStatService.getUsedCdnFlow());
            map.put("cosFileSize", cosInfoService.getCosFileSize());
        }
        // 生日提醒
        Integer birthdayUserCount = userBirthDayService.getBirthdayUserCount(shId, before, after);
        map.put("birthdayUserCount", birthdayUserCount);
        map.put("certExpiredCount", certService.getExpiredCount(shId, branchId));
        map.put("memberExpiredCount", memberService.getExpiredCount(shId, true, userId, branchId));
        map.put("memberServiceCount", memberServiceService.getUnProcessedCount(shId));
        //入驻商会待审核数量
        map.put("noAuditNum", auditService.getNoAuditNum(shId));
        //新闻待审核数量
//        map.put("articleAuditNum", articleService.getAuditNum(shId));
        // 活动待审核数量
        map.put("activityAuditNum", auditRecordService.getNoAuditNum(shId, 3));
        //项目合作待审核数量
        map.put("projectAuditCount", supplyDemandService.selectCountForHome(shId, Collections.singletonList(2)));
        //未读修改记录数量
        map.put("modifyLogUnReadNum", 0);
        //单位展示审核数量
        map.put("companyShowAuditCount", companyShowService.getAuditCount(shId));
        //对公审核数
        map.put("offlinePayAudit", payNotifyService.getAuditCount(shId));
        //待办数量
        map.put("todoNum", processService.countMyTodo(shId, userId, true, principal.getAdminBranch()));
        //产品待审核数量
        map.put("productAuditCount", productService.countAuditByShId(shId));
        //机构年审待审核数量
        map.put("practitionerRegistrationAuditCount", practitionerService.countPractitionerRegistration(shId, 0, 2));
        return ResponseUtil.ok(map);
    }

    @GetMapping("search")
    @Operation(summary = "全局搜索")
    public Object search(@RequestShId Integer shId, @RequestParam String keyword, Integer searchType) {
        List<SearchResultVO> result = searchService.adminSearch(shId, keyword, searchType);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/process_user_birthday")
    @Operation(summary = "修改生日提醒列表里面的处理状态")
    public Object updateUserBirthdayProcessed(@RequestShId Integer shId, @RequestParam Long userId, String note) {
        userBirthDayService.processBirthday(shId, userId, note);
        return ResponseUtil.ok();
    }

    @GetMapping("/birthday_user_list")
    @Operation(summary = "获取生日提醒列表", parameters = {
            @Parameter(name = "viewType", description = "视图类型：1 会员（默认）；2 任职"),
            @Parameter(name = "jobIds", description = "会员视图=会员等级 jobId；任职视图=任职职务 jobId；逗号分隔，空则不筛")
    })
    public Object getBirthdayUserList(@RequestShId Integer shId, @RequestParam(required = false) Date month,
                                      @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size,
                                      @RequestParam(defaultValue = "1") Integer viewType,
                                      @RequestParam(required = false) String jobIds) {
        Map<String, Object> list = userBirthDayService.getList(shId, month, page, size, viewType, parseJobIds(jobIds));
        return ResponseUtil.ok(list);
    }

    @GetMapping("/getReportListByTime")
    @Operation(summary = "获取统计数据")
    public Object getReportListByTime(@RequestShId Integer shId, Integer year, Integer month,
                                      @RequestParam(defaultValue = "1") Integer type) {
        List<ZpStatisticsReportTemporary> list = statisticsReportService.getStatisticsReportByTime(shId, year, month, type);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/exportReportListByTime")
    @Operation(summary = "导出运营统计数据")
    public Object exportReportListByTime(@RequestShId Integer shId, Integer year, Integer month,
                                         @RequestParam(defaultValue = "1") Integer type) {
        String path = statisticsReportService.exportStatisticsReportByTime(shId, year, month, type);
        return ResponseUtil.ok(path);
    }

    @GetMapping("expireMembers")
    @Operation(summary = "过期会员列表")
    public Object expireMembers(@RequestShId Integer shId, @RequestParam(required = false) Date expireTime,
                                @RequestParam(required = false) Date expireSoonEndTime,
                                @RequestParam(required = false) Date overdueStartTime,
                                @RequestParam(defaultValue = "1") Integer page,
                                Long adminId, @RequestParam(defaultValue = "10") Integer size, String keyword,
                                Boolean expired, @RequestParam(required = false) Integer jobId,
                                HttpServletRequest request) {
        Map<String, Object> map = memberService.getExpiredMembers(shId, expireTime, keyword, page, size, expired, adminId,
                expireSoonEndTime, overdueStartTime, jobId, request);
        return ResponseUtil.ok(map);
    }

    @GetMapping("memberShipStatusList")
    @Operation(summary = "会员缴费情况列表",parameters = {
            @Parameter(name = "year", description = "具体年份，必传"),
            @Parameter(name = "keyword", description = "搜索，支持姓名和单位名称"),
            @Parameter(name = "payed", description = "是否已缴"),
            @Parameter(name = "jobId", description = "会员等级id")
    })
    public Object memberShipList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size, String keyword,
                                 Boolean payed, @RequestParam String year, Integer branchId, Integer jobId) {
        Map<String, Object> list = memberService.memberShipStatusList(shId, payed, year, page, size, keyword, branchId, jobId);
        return ResponseUtil.ok(list);
    }

    @GetMapping("statMemberFee")
    @Operation(summary = "统计会员缴费数额",parameters = {
            @Parameter(name = "year", description = "具体年份"),
            @Parameter(name = "jobId", description = "会员等级id")
    })
    public Object statMemberFee(@RequestShId Integer shId,
                                @RequestParam(required = false) String year,
                                Integer branchId,
                                Integer jobId) {
        Map<String, Object> map = memberService.statMemberFee(shId, year, branchId, jobId);
        return ResponseUtil.ok(map);
    }


    @GetMapping("statTodayData")
    @Operation(summary = "今日统计数据")
    public Object statTodayData(@RequestShId Integer shId) {
        StatBoardDataVo statBoardDataVo = new StatBoardDataVo();
        String statDate = DateUtils.getDate("yyyy-MM-dd");
        Integer memberNum = memberService.statMemberData(shId, statDate, statDate);
        Integer userNum = userService.statUserData(shId, statDate, statDate);
        Integer companyNum = companyService.statCompanyData(shId, statDate, statDate);
        Integer activeNum = loginService.statLoginData(shId, statDate, statDate);
        Integer signUpNum = signUpUserService.statSignUpData(shId, statDate, statDate);
        BigDecimal totalFee = payNotifyService.statFeeData(shId, statDate, statDate, null);
        BigDecimal minaPayFee = payNotifyService.statFeeData(shId, statDate, statDate, PayTypeEnum.MINA_PAY.getPayType());
        // 文章阅读量改查临时报表(type=3) + 当天 Redis，口径为文章阅读次数
        Long articleInteractiveNum = statisticsReportService.getArticleViewTotal(shId, statDate, statDate);
        statBoardDataVo.setMemberNum(memberNum);
        statBoardDataVo.setUserNum(userNum);
        statBoardDataVo.setCompanyNum(companyNum);
        statBoardDataVo.setActiveNum(activeNum);
        statBoardDataVo.setTotalFee(totalFee);
        statBoardDataVo.setMinaPayFee(minaPayFee);
        statBoardDataVo.setSignUpNum(signUpNum);
        statBoardDataVo.setArticleInteractiveNum(articleInteractiveNum);
        return ResponseUtil.ok(statBoardDataVo);
    }

    @GetMapping("statMemberData")
    @Operation(summary = "统计会员数据")
    public Object statMemberData(@RequestShId Integer shId) {
        //统计本月会员数
        Integer monthNum = memberService.statMemberData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
        Integer lastNum = memberService.statMemberData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
        List<String> datas = new ArrayList<>();
        List<Map<String, Object>> list = memberService.statMemberDataList(shId, DateUtils.addDay(new Date(), -29), new Date(), datas);
        Map<String, Object> map = new HashMap<>();
        map.put("monthNum", monthNum);
        map.put("lastNum", lastNum);
        map.put("datas", datas);
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @GetMapping("statUserData")
    @Operation(summary = "统计用户数据")
    public Object statUserData(@RequestShId Integer shId) {
        //统计本月会员数
        Integer monthUserNum = userService.statUserData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
        Integer lastUserNum = userService.statUserData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
        Integer monthCompanyNum = companyService.statCompanyData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
        Integer lastCompanyNum = companyService.statCompanyData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
        List<Map<String, Object>> list = MemberUserService.statUserDataList(shId, DateUtils.addDay(new Date(), -29), new Date());
        Map<String, Object> map = new HashMap<>();
        map.put("monthUserNum", monthUserNum);
        map.put("lastUserNum", lastUserNum);
        map.put("monthCompanyNum", monthCompanyNum);
        map.put("lastCompanyNum", lastCompanyNum);
        map.put("list", list);
        map.put("datas", Lists.newArrayList("统计日期","个人","单位"));
        return ResponseUtil.ok(map);
    }

    @GetMapping("statLoginData")
    @Operation(summary = "统计活跃用户数据")
    public Object statLoginData(@RequestShId Integer shId) {
        Integer monthNum = loginService.statLoginData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
        Integer lastNum = loginService.statLoginData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
        List<Map<String, Object>> list = loginService.statLoginDataList(shId, DateUtils.addDay(new Date(), -29), new Date());
        Map<String, Object> map = new HashMap<>();
        map.put("monthNum", monthNum);
        map.put("lastNum", lastNum);
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @GetMapping("statSignUpData")
    @Operation(summary = "统计报名数据")
    public Object statSignUpData(@RequestShId Integer shId) {
        Integer monthNum = signUpUserService.statSignUpData(shId, DateUtils.getFirstDayMonth(), DateUtils.getDate("yyyy-MM-dd"));
        Integer lastNum = signUpUserService.statSignUpData(shId, DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd"), DateUtils.getDate("yyyy-MM-dd"));
        List<Map<String, Object>> list = signUpUserService.statSignUpDataList(shId, DateUtils.addDay(new Date(), -29), new Date());
        Map<String, Object> map = new HashMap<>();
        map.put("monthNum", monthNum);
        map.put("lastNum", lastNum);
        map.put("datas", Lists.newArrayList("统计日期","报名总数","活动","培训","考试","展会"));
        map.put("list", list);
        return ResponseUtil.ok(map);
    }

    @GetMapping("statFeeData")
    @Operation(summary = "统计收入数据")
    public Object statFeeData(@RequestShId Integer shId) {
        String today = DateUtils.getDate("yyyy-MM-dd");
        String last30Start = DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd");
        Integer minaPayType = PayTypeEnum.MINA_PAY.getPayType();
        BigDecimal monthFee = payNotifyService.statFeeData(shId, DateUtils.getFirstDayMonth(), today, null);
        BigDecimal monthMinaFee = payNotifyService.statFeeData(shId, DateUtils.getFirstDayMonth(), today, minaPayType);
        BigDecimal lastFee = payNotifyService.statFeeData(shId, last30Start, today, null);
        BigDecimal lastMinaFee = payNotifyService.statFeeData(shId, last30Start, today, minaPayType);
        List<Map<String, Object>> list = payNotifyService.statFeeDataList(shId, DateUtils.addDay(new Date(), -29), new Date());
        Map<String, Object> map = new HashMap<>();
        map.put("monthFee", monthFee);
        map.put("monthMinaFee", monthMinaFee);
        map.put("lastFee", lastFee);
        map.put("lastMinaFee", lastMinaFee);
        map.put("list", list);
        map.put("datas", Lists.newArrayList("统计日期", "总费用", "会费缴纳", "活动捐款", "活动报名", "咨询费用", "培训费用", "考试费用", "证书申领", "展会报名"));
        return ResponseUtil.ok(map);
    }

    @GetMapping("statInteractiveData")
    @Operation(summary = "统计阅读数据")
    public Object statInteractiveData(@RequestShId Integer shId) {
        // 文章阅读量改查临时报表(type=3) + 当天 Redis，口径为文章阅读次数
        String today = DateUtils.getDate("yyyy-MM-dd");
        String last30Start = DateUtils.formatDate(DateUtils.addDay(new Date(), -29), "yyyy-MM-dd");
        Long monthNum = statisticsReportService.getArticleViewTotal(shId, DateUtils.getFirstDayMonth(), today);
        Long lastNum = statisticsReportService.getArticleViewTotal(shId, last30Start, today);
        List<Map<String, Object>> list = statisticsReportService.getArticleViewDailyList(shId, last30Start, today);
        Map<String, Object> map = new HashMap<>();
        map.put("monthNum", monthNum);
        map.put("lastNum", lastNum);
        map.put("list", list);
        map.put("datas", Lists.newArrayList("统计日期", "阅读量"));
        return ResponseUtil.ok(map);
    }


    @GetMapping("exportTaskList")
    @Operation(summary = "导出列表")
    public Object memberShipList(@RequestShId Integer shId, @RequestParam Integer page, @RequestParam Integer size, @RequestUser Long userId) {
        Map<String, Object> list = exportTaskService.exportTaskList(shId, page, size, userId);
        return ResponseUtil.ok(list);
    }

    private List<Integer> parseJobIds(String jobIds) {
        if (jobIds == null || jobIds.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<Integer> ids = new ArrayList<>();
        for (String part : jobIds.split(",")) {
            String trimmed = part.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                ids.add(Integer.valueOf(trimmed));
            } catch (NumberFormatException ignored) {
                // 非法片段跳过，避免整页报错
            }
        }
        return ids;
    }


}
