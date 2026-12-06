package com.shy.minaAdmin.controller;

import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.enums.Constants;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.TkChamber;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@RestController
@RequestMapping("minaAdmin/home")
@Tag(name= "首页api")
public class MinaHomeController {

    @Autowired
    private UserApplyService userApplyService;
    @Autowired
    private CertService certService;
    @Autowired
    private SupplyDemandService supplyDemandService;
    @Autowired
    private UserBirthDayService userBirthDayService;
    @Autowired
    private MemberServiceService memberServiceService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private PayNotifyService payNotifyService;
    @Resource
    private StatisticsReportService statisticsReportService;
    @Resource
    private ChamberService chamberService;
    @Autowired
    private CommentService commentService;
    @Autowired
    private XhyAuditRecordService auditRecordService;
    @Autowired
    private CdnFlowStatService cdnFlowStatService;
    @Autowired
    private CosInfoService cosInfoService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private ChamberAuditService auditService;
    @Autowired
    private CompanyShowService companyShowService;
    @Resource
    private ProcessService processService;
    @Resource
    private ProductService productService;

    @GetMapping("/remind")
    public Object getList(@RequestParam Integer shId, Integer branchId, @RequestParam(defaultValue = "3") Integer before,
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
        //证书待审核数量
        //未读修改记录数量
        map.put("modifyLogUnReadNum", 0);
        //单位展示审核数量
        map.put("companyShowAuditCount", companyShowService.getAuditCount(shId));
        //对公审核数
        map.put("offlinePayAudit", payNotifyService.getAuditCount(shId));
        //待办数量
        map.put("todoNum", processService.countMyTodo(shId, userId, false, principal.getAdminBranch()));
        //产品待审核数量
        map.put("productAuditCount", productService.countAuditByShId(shId));
        return ResponseUtil.ok(map);
    }

    // 修改生日提醒列表里面的处理状态
    @PostMapping("/process_user_birthday")
    public Object updateUserBirthdayProcessed(@RequestParam Integer shId, @RequestParam Long userId, String note) {
        userBirthDayService.processBirthday(shId, userId, note);
        return ResponseUtil.ok();
    }

    @GetMapping("/birthday_user_list")
    public Object getBirthdayUserList(@RequestParam Integer shId, @RequestParam(required = false) Date month,
                                      @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> list = userBirthDayService.getList(shId, month, page, size);
        return ResponseUtil.ok(list);
    }


}
