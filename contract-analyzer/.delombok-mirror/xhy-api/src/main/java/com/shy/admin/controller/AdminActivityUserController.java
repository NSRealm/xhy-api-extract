package com.shy.admin.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.export.ActivityCompanyStatExportDto;
import com.shy.common.dto.export.ActivityMemberExportDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.export.TaskTypeEnum;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dto.ActivityPrintDto;
import com.shy.db.dto.SignUpSearchDto;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhySignUpUser;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.service.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 */
@RestController
@RequestMapping("/admin/activity_user")
public class AdminActivityUserController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(AdminActivityUserController.class);
    @Resource
    private ActivityUserService activityUserService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private ActivityFeeStatService activityFeeStatService;
    @Autowired
    private IntendedUserService intendedUserService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Resource
    private ExportTaskService exportTaskService;
    @Resource
    private ActivityTagService activityTagService;

    // 活动报名列表不用连表
    @PostMapping("/list")
    @Operation(summary = "获取活动报名列表")
    @DesensitizationData
    public Object getListV2(@Validated @RequestBody SignUpSearchDto searchDto) {
        SignUpSearchBo searchBo = new SignUpSearchBo();
        BeanUtils.copyProperties(searchDto, searchBo);
        Map<String, Object> map = activityUserService.getList(searchBo);
        return ResponseUtil.ok(map);
    }

    @GetMapping("companyMembers")
    @Operation(summary = "单位会员报名统计")
    public Object companyMembers(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer registrationStatus, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) Integer jobId) {
        Map<String, Object> map = activityUserService.companyMembers(shId, activityId, page, limit, jobId, registrationStatus);
        return ResponseUtil.ok(map);
    }

    @GetMapping("companySignStat")
    @Operation(summary = "参会者列表单位视图：按报名单位统计")
    public Object companySignStat(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) String keyword, @RequestParam(required = false) Integer jobId) {
        Map<String, Object> map = activityUserService.companySignStat(shId, activityId, page, limit, keyword, jobId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("exportCompanySignStat")
    @Operation(summary = "参会者列表单位视图导出（与列表同筛选）")
    public Object exportCompanySignStat(@RequestShId Integer shId, ActivityCompanyStatExportDto exportDto, HttpServletRequest request) {
        exportDto.setShId(shId);
        exportTaskService.addTask(exportDto.getShId(), JsonUtils.objectToJson(exportDto), exportDto.getExportTitle(), TaskTypeEnum.ACTIVITY_COMPANY_STAT_EXPORT, request);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCompanyDelegateSignUp")
    @Operation(summary = "设置/取消单位参会代表（投票人）")
    public Object updateCompanyDelegateSignUp(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Boolean delegate, @RequestUser Long userId) {
        // 操作人姓名写报名修改日志，取登录态，不信客户端传值
        XhyUser operator = MemberUserService.getByIds(Collections.singletonList(userId)).get(userId);
        String opName = operator == null ? "" : operator.getUsername();
        String replacedName = activityUserService.updateCompanyDelegateSignUp(shId, id, delegate, opName);
        Map<String, Object> result = new HashMap<>(2);
        result.put("replacedName", replacedName);
        return ResponseUtil.ok(result);
    }

    @GetMapping("companyMemberNotifyList")
    @Operation(summary = "单位会员报名通知列表")
    public Object companyMemberNotifyList(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam(defaultValue = "1") Integer registrationStatus, @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestParam(required = false) Integer jobId) {
        Map<String, Object> map = activityUserService.companyMemberNotifyList(shId, activityId, page, limit, jobId, registrationStatus);
        return ResponseUtil.ok(map);
    }

    @PostMapping("addToAgenda")
    public Object addToAgenda(@RequestParam Long actUserId, @RequestParam Integer activityId, @RequestShId Integer shId, @RequestParam(defaultValue = "") List<Long> agendaId) {
        activityUserService.addToAgenda(actUserId, activityId, shId, agendaId);
        return ResponseUtil.ok();
    }

    @GetMapping("increase")
    public Object increase(@RequestShId Integer shId, @RequestParam Integer activityId, @RequestParam Date lastTime) {
        int increase = activityUserService.getIncrease(shId, activityId, lastTime);
        return ResponseUtil.ok(increase);
    }

    /**
     * @return
     * @desc 查看总人数
     */
    @GetMapping("/number")
    public Object getNumber(@RequestShId Integer shId, @RequestParam Integer activityId) {
        Map<String, Integer> map = activityUserService.getNum(shId, activityId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("/check_list")
    public Object getCheckUserList(@RequestShId Integer shId, @RequestParam Integer activityId) {
        return ResponseUtil.ok(activityUserService.getCheckUserList(shId, activityId, null));
    }

    @PostMapping("/update")
    public Object update(@Validated(Valid.Update.class) @RequestBody XhySignUpUser record) {
        Integer result = activityUserService.update(record);
        return ResponseUtil.ok(result);
    }

    @PostMapping("/updateUserTag")
    public Object updateUserTag(@Validated(Valid.Update.class) @RequestBody XhySignUpUser record) {
        activityTagService.updateUserTag(record);
        return ResponseUtil.ok();
    }

    @PostMapping("updateReminder")
    public Object updateReminder(@RequestShId Integer shId, @RequestParam List<Long> id, @RequestParam String reminder) {
        signUpUserService.updateReminder(id, reminder, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCheckStatus")
    @Operation(summary = "修改签到状态")
    public Object updateCheckStatus(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Integer checkStatus, @RequestUser Long userId) {
        activityUserService.updateCheckStatus(id, checkStatus, userId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateCheckTime")
    @Operation(summary = "修改签到时间")
    public Object updateCheckTime(@RequestShId Integer shId, @RequestParam Long id, @RequestParam Date checkTime, @RequestUser Long userId) {
        activityUserService.updateCheckTime(id, checkTime, userId, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("markNameCardPrinted")
    @Operation(summary = "标记胸卡已打印")
    public Object markNameCardPrinted(@RequestShId Integer shId, @RequestParam Long id) {
        Date printTime = activityUserService.markNameCardPrinted(shId, id);
        return ResponseUtil.ok(printTime);
    }

    @PostMapping("updateNote")
    public Object updateNote(@RequestShId Integer shId, @RequestParam Long id, @RequestParam String note) {
        activityUserService.updateNote(id, note, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量备注")
    @PostMapping("batchUpdateNote")
    public Object batchUpdateNote(@RequestShId Integer shId, @RequestParam List<Long> ids, @RequestParam String note) {
        if (CollUtil.isEmpty(ids)) {
            throw new ValidateException("请先选择报名人员");
        }
        activityUserService.batchUpdateNote(ids, note, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("/delete")
    public Object delete(@RequestShId Integer shId, @RequestParam Long id, @RequestUser Long loginUserId) {
        Integer result = activityUserService.deleteLogic(shId, id, loginUserId);
        return ResponseUtil.ok(result);
    }

    // 活动报告
    @GetMapping("/report")
    public Object getActivityReport(@RequestShId Integer shId, @RequestParam Integer activityId) {
        Map<String, Object> map = activityUserService.getActivityReport(shId, activityId);
        return ResponseUtil.ok(map);
    }

    /**
     * 根据活动id 和商会id 查询报名缴费记录
     *
     * @param shId       和商会id
     * @param activityId 根据活动id
     * @return 活动报名缴费记录
     */
    @Operation(summary = "根据活动id 和商会id 查询报名缴费记录")
    @GetMapping("/statActivityFeeCount")
    public Object getStatActivityFeeCount(@RequestShId Integer shId, @RequestParam Long activityId) {
        return ResponseUtil.ok(activityFeeStatService.statActivityFeeCount(shId, activityId));
    }

    // 活动报名且通过审核人员导出
    @PostMapping("/exportActivityUserList")
    @AdminOperateLog(AdminOperateEnum.EXPORT_ACTIVITY_USER)
    public Object exportActivityUserList(@OperateLogParam @RequestBody SignUpSearchDto signUpSearchDto, HttpServletRequest request) {
        exportTaskService.addTask(signUpSearchDto.getShId(), JsonUtils.objectToJson(signUpSearchDto), signUpSearchDto.getExportTitle(), TaskTypeEnum.ACTIVITY_USER_EXPORT, request);
        return ResponseUtil.ok();
    }

    @PostMapping("scanCode")
    public Object scanCode(@RequestShId Integer shId, @RequestParam String scanCode, @RequestParam Integer activityId, @RequestUser Long userId, @LoginInfo XhyPrincipal principal) {
        Integer adminBranch = principal == null ? 0 : principal.getAdminBranch();
        XhySignUpUser activityUser = activityUserService.scanCode(scanCode, activityId, userId, adminBranch, shId);
        return ResponseUtil.ok(activityUser);
    }

    @PostMapping("confirmLivePay")
    public Object confirmLivePay(@RequestShId Integer shId, @RequestParam Long signUpUserId, @RequestUser Long userId, String payTicket, BigDecimal changeFee, @LoginInfo XhyPrincipal principal) {
        Integer adminBranch = principal == null ? 0 : principal.getAdminBranch();
        activityUserService.confirmLivePay(signUpUserId, userId, payTicket, changeFee, adminBranch, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateTicketsRemark")
    public Object updateTicketsRemark(@RequestShId Integer shId, @RequestParam Long requestId, @RequestParam String remark) {
        activityUserService.updateTicketsRemark(requestId, remark, shId);
        return ResponseUtil.ok();
    }

    /**
     * 根据手机号和单位名称判断当前用户是否属于会员用户
     */
    @GetMapping("/isMember")
    public Object isMember(@RequestShId Integer shId, @RequestParam String mobile, @RequestParam(required = false) String companyName) {
        boolean isMember = MemberUserService.getIsMemberByMobileOrCompanyName(shId, mobile, companyName);
        return ResponseUtil.ok(isMember);
    }

    /**
     * 查询意向报名用户
     */
    @GetMapping("listIntendedUser")
    @Operation(summary = "查询意向报名用户")
    public Object listIntendedUser(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer limit, @RequestShId Integer shId, @RequestParam Integer activityId) {
        return ResponseUtil.ok(intendedUserService.pageSearch(shId, activityId, page, limit));
    }

    @Operation(summary = "批量签到")
    @PostMapping("batchUpdateCheckStatus")
    public Object batchUpdateCheckStatus(@RequestShId Integer shId, @RequestParam List<Long> ids, @RequestUser Long userId, @RequestParam(required = false) String note) {
        if (CollUtil.isEmpty(ids)) {
            throw new ValidateException("请先选择报名人员");
        }
        activityUserService.updateCheckStatus(ids, 1, userId, note, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量删除")
    @PostMapping("batchDelete")
    @Idempotent
    public Object batchDelete(@RequestShId Integer shId, @RequestParam List<Long> ids, @RequestUser Long optUserId) {
        if (CollUtil.isEmpty(ids)) {
            throw new ValidateException("请先选择报名人员");
        }
        activityUserService.batchDelete(shId, ids, optUserId);
        return ResponseUtil.ok();
    }

    /**
     * 批量发证
     *
     * @param shId       商会id
     * @param activityId 活动id
     * @return 发证结果
     */
    @PostMapping("batchCreateCert")
    @Operation(summary = "批量发证")
    @Idempotent
    public Object batchCreateCert(@RequestShId Integer shId, @RequestParam Integer activityId) {
        Map<String, Object> map = signUpUserService.batchCreateCert(shId, activityId.longValue(), null, SignUpTypeEnum.ACTIVITY.getType(), null);
        return ResponseUtil.ok(map);
    }

    /**
     * 导出确认前 返回的导出数量
     */
    @GetMapping("/getUnSignUpMemberNum")
    @Operation(summary = "导出确认前 返回的导出数量")
    public Object getUnSignUpMemberNum(@RequestShId Integer shId, @RequestParam Integer activityId) {
        return ResponseUtil.unSupport();
    }

    /**
     * 导出会员报名信息
     */
    @GetMapping("/exportSignUpMember")
    @Operation(summary = "导出会员报名信息")
    public Object exportUnSignUpMember(@RequestShId Integer shId, ActivityMemberExportDto activityMemberExportDto, HttpServletRequest request) {
        activityMemberExportDto.setShId(shId);
        exportTaskService.addTask(activityMemberExportDto.getShId(), JsonUtils.objectToJson(activityMemberExportDto), activityMemberExportDto.getExportTitle(), TaskTypeEnum.ACTIVITY_MEMBER_EXPORT, request);
        return ResponseUtil.ok();
    }

    @GetMapping("getActivityPrintInfo")
    @Operation(summary = "获取打印流程单所需的数据", parameters = {@Parameter(name = "signUpUserIds", description = "需要打印的报名人员信息"), @Parameter(name = "needMobile", description = "是否需要手机号"), @Parameter(name = "fieldIds", description = "需要携带的报名表单字段")})
    public Object getActivityPrintInfo(@RequestShId Integer shId, @RequestParam List<Long> signUpUserIds, @RequestParam(defaultValue = "true") Boolean needMobile, @RequestParam(required = false) List<Long> fieldIds) {
        ActivityPrintDto printInfo = signUpUserService.getActivityPrintInfo(signUpUserIds, needMobile, fieldIds, shId);
        return ResponseUtil.ok(printInfo);
    }

    @GetMapping("/getPrintFields")
    @Operation(summary = "获取报名表单可打印字段")
    public ApiResult<List<XhyFormField>> getPrintFields(@RequestShId Integer shId, @RequestParam Long suId) {
        return ApiResult.ok(signUpUserService.getPrintFields(suId, shId));
    }

    @GetMapping("/pass")
    @Operation(summary = "获取通行证")
    public Object getPass(@RequestShId Integer shId, @RequestParam Long id) {
        return ResponseUtil.ok(activityUserService.getPass(id, shId));
    }
}
