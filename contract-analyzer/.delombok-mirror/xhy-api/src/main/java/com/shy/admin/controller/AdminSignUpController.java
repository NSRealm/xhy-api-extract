package com.shy.admin.controller;

import com.shy.common.annotation.AdminOperateLog;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.OperateLogParam;
import com.shy.common.annotation.RequestUser;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.AdminOperateEnum;
import com.shy.common.annotation.Idempotent;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.db.bo.ActivityTagSort;
import com.shy.db.bo.SignUpRequestInfoBo;
import com.shy.db.bo.SignUpSearchBo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.GivenTicketDto;
import com.shy.db.dto.SignUpExpertSaveDto;
import com.shy.db.dto.SignUpModifyFeeDto;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.service.support.SignUpTenantGuard;
import com.shy.common.event.SignUpCompanyCodeEvent;
import cn.hutool.extra.spring.SpringUtil;
import com.shy.db.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author lxl
 * @Description 报名相关api
 * @createTime 2023年02月21日 09:52:00
 */
@RestController
@RequestMapping("admin/signUp")
@Tag(name= "报名相关api")
public class AdminSignUpController {

    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpRequestService signUpRequestService;
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private SignUpRegistrationService signUpRegistrationService;
    @Autowired
    private SignUpMaterialService signUpMaterialService;
    @Autowired
    private SignUpTenantGuard signUpTenantGuard;
    @Autowired
    private ActivityUserService activityUserService;
    @Autowired
    private TrainingService trainingService;
    @Autowired
    private ExaminationService examinationService;
    @Autowired
    private SignUpCardShowService signUpCardShowService;
    @Autowired
    private ActivityService activityService;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Autowired
    private SignUpExpertService signUpExpertService;

    @GetMapping("certFields")
    @Operation(summary = "获取证书字段，包含报名信息结果集映射")
    public Object permitListWithSignInfo(@RequestShId Integer shId, @RequestParam Integer certId, @RequestParam Long signUserId) {
        signUpTenantGuard.requireSignUser(signUserId, shId);
        CertWithFields permitList = signUpUserService.permitListWithSignInfo(certId, signUserId, shId);
        return ResponseUtil.ok(permitList);
    }

    @GetMapping("feeList")
    @Operation(summary = "报名费用列表",parameters = {
            @Parameter(name = "suId", description = "signUpInfo的主键id")
    })
    public Object feeList(@RequestParam Long suId, @RequestShId Integer shId) {
        List<XhySignUpFee> feeList = signUpFeeService.getFeeList(suId, shId);
        return ResponseUtil.ok(feeList);
    }

    @PostMapping("updateFeeSort")
    @Operation(summary = "修改费用排序",parameters = {
    })
    public Object updateFeeSort(@RequestShId Integer shId, @RequestParam Long feeId, @RequestParam Integer sortOrder) {
        signUpFeeService.updateFeeSort(shId, feeId, sortOrder);
        return ResponseUtil.ok();
    }

    @PostMapping("createFee")
    @Operation(summary = "创建报名费用")
    @Idempotent
    public Object createFee(@RequestShId Integer shId, @Validated(Valid.Create.class) XhySignUpFee fee) {
        fee.setShId(shId);
        signUpFeeService.createFee(fee);
        return ResponseUtil.ok();
    }

    @GetMapping("checkRecord")
    @Operation(summary = "签到记录",parameters = {
            @Parameter(name = "signUserId", description = "报名人员的主键id，注意不是userId"),
            @Parameter(name = "checkType", description = "0：签到+签退+打卡；1：签到+打卡（默认，参会者列表历史记录弹窗）；2：仅签退；3：仅打卡")
    })
    public Object checkRecord(@RequestParam Long signUserId, @RequestShId Integer shId,@RequestParam(defaultValue = "1") Integer checkType) {
        List<XhyCheckRecord> checkRecord = signUpUserService.checkRecord(signUserId, shId, checkType);
        return ResponseUtil.ok(checkRecord);
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary="修改单个报名表单字段答案")
    @Idempotent
    public Object updateSingleFieldAns(@RequestShId Integer shId, @RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        signUpTenantGuard.requireSignUser(fieldAnswer.getRecordId(), shId);
        signUpUserService.updateSingleFieldAns(fieldAnswer, false);
        return ResponseUtil.ok();
    }

    @GetMapping("signUpModifyLogs")
    @Operation(summary = "报名修改日志列表")
    public Object signUpModifyLogs(@RequestShId Integer shId, @RequestParam Long suId, String username, @RequestParam Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(signUpUserService.getModifyLogs(shId, suId, username, page, size));
    }

    @PostMapping("updateFee")
    @Operation(summary = "编辑报名费用")
    public Object updateFee(@RequestShId Integer shId, @Validated(Valid.Update.class) XhySignUpFee fee) {
        fee.setShId(shId);
        signUpInfoService.updateFee(fee);
        return ResponseUtil.ok();
    }

    @PostMapping("updateFeeOnline")
    @Operation(summary = "修改报名票种上下线状态")
    public Object updateFeeOnline(@RequestShId Integer shId,
                                  @RequestParam Long feeId,
                                  @RequestParam Boolean online) {
        signUpFeeService.updateFeeOnline(shId, feeId, online);
        return ResponseUtil.ok();
    }

    @GetMapping("lastSignInfos")
    @Operation(summary = "最近的十条报名事项",parameters = {
            @Parameter(name = "shId", description = "shId"),
            @Parameter(name = "type", description = "报名事项类型 1活动 2培训 3考试")
    })
    public Object lastSignInfos(@RequestShId Integer shId, Integer type, String title) {
        List<XhySignUpInfo> signUpInfoList = signUpInfoService.lastSignInfos(shId, type, title);
        return ResponseUtil.ok(signUpInfoList);
    }

    @PostMapping("generateDisCode")
    @Operation(summary = "生成分销码")
    public Object generateDisCode( @RequestShId Integer shId,
                                   @RequestParam Long suId,
                                   @RequestParam String disCompanyName) {
        signUpRequestService.generateDisCode(shId, suId, disCompanyName);
        return ResponseUtil.ok();
    }

    @GetMapping("signInfo")
    @Operation(summary = "报名配置详情",parameters = {
            @Parameter(name = "shId", description = "shId"),
            @Parameter(name = "type", description = "报名事项类型 1活动 2培训 3考试"),
            @Parameter(name = "subjectId", description = "培训/考试id")
    })
    public Object signInfo(@RequestShId Integer shId, @RequestParam Long subjectId, Integer type) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, type);
        // 报名配置按事项 id 查询，必须再核对租户，避免读到其他协会的配置
        if (signUpInfo != null && !shId.equals(signUpInfo.getShId())) {
            signUpInfo = null;
        }
        return ResponseUtil.ok(signUpInfo);
    }

    @PostMapping("updateSignInfo")
    @Operation(summary = "修改报名配置")
    public Object updateSignInfo(@RequestBody XhySignUpInfo signUpInfo, @RequestShId Integer shId,
                                 @LoginInfo XhyPrincipal principal) {
        // 协会只取登录主体；主键、类型和事项归属由服务层按库中记录校验。
        signUpInfo.setShId(shId);
        signUpInfoService.updateById(signUpInfo, principal.getShId());
        return ResponseUtil.ok();
    }

    /**
     * 报名审核列表
     */
    @GetMapping("requestList")
    @Operation(summary = "报名审核列表",parameters = {
            @Parameter(name = "suId", description = "搜索报名事项后选择的id"),
            @Parameter(name = "keyword", description = "搜索单位名称或姓名的关键字"),
            @Parameter(name = "type", description = "事项类型 1活动 2培训 3考试"),
            @Parameter(name = "keyType", description = "搜索类型 1被报名对象 2提交人"),
            @Parameter(name = "auditStatus", description = "审核状态 0 待审核 1 已通过 2 忽略 -1 已驳回 -2 已取消 -3 等待支付"),
            @Parameter(name = "feeId", description = "票种id")
    })
    public Object requestList(Long suId, @RequestParam(defaultValue = "1") Integer keyType, String keyword,
                              @RequestShId Integer shId, Integer auditStatus, Integer type, Long feeId,
                              @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> map = signUpRequestService.requestList(suId, keyword, shId, page, size, auditStatus, type, keyType, feeId);
        return ResponseUtil.ok(map);
    }

    @GetMapping("requestInfo")
    @Operation(summary = "报名信息")
    public Object requestInfo(@RequestShId Integer shId, @RequestParam Long requestId) {
        SignUpRequestInfoBo requestInfoBo = signUpRequestService.getRequestInfo(shId, requestId);
        return ResponseUtil.ok(requestInfoBo);
    }

    @GetMapping("requestOrder")
    @Operation(summary = "报名订单信息")
    public Object requestOrder(@RequestShId Integer shId, @RequestParam Long requestId) {
        SignUpRequestOrderVo orderInfo = signUpRequestService.getRequestOrderInfo(shId, requestId);
        return ResponseUtil.ok(orderInfo);
    }

    @GetMapping("requestUserDetail")
    @Operation(summary = "报名用户详情")
    public Object requestUserDetail(@RequestParam Long requestId, @RequestShId Integer shId) {
        return ResponseUtil.ok(signUpUserService.getOrderDetail(requestId, shId));
    }

    /**
     * 导出待审核的活动记录
     */
    @GetMapping("exportRequestList")
    @Operation(summary = "导出报名审核列表",parameters = {
            @Parameter(name = "suId", description = "搜索报名事项后选择的id"),
            @Parameter(name = "keyword", description = "搜索单位名称或姓名的关键字"),
            @Parameter(name = "type", description = "事项类型 1活动 2培训 3考试"),
            @Parameter(name = "auditStatus", description = "审核状态"),
            @Parameter(name = "feeId", description = "票种id")
    })
    @AdminOperateLog(AdminOperateEnum.EXPORT_ACTIVITY_AUDIT)
    public Object exportRequestList(@OperateLogParam Long suId, String keyword, Integer keyType, @RequestShId Integer shId, Integer auditStatus, Integer type, Long feeId) {
        String url = signUpRequestService.exportActivityFeeAuditing(suId, keyword, shId, auditStatus, type, keyType, feeId);
        return ResponseUtil.ok(url);
    }

    @GetMapping("/exportSignUpUser")
    @Operation(summary = "导出报名人员列表")
    public Object exportActivityUserList(@RequestShId Integer shId, Long suId) {
        if (suId == null) {
            return ResponseUtil.fail(456, "请先选择需要导出的报名事项！");
        }
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        if (signUpInfo == null) {
            return ResponseUtil.fail(456, "未找到导出事项的报名配置！");
        }
        String path;
        if (signUpInfo.getType() == 1) {
            SignUpSearchBo searchBo = new SignUpSearchBo();
            searchBo.setShId(shId);
            searchBo.setActivityId(signUpInfo.getSubjectId().intValue());
            searchBo.setRegistrationStatus(1);
            searchBo.setNeedAttachments(false);
            searchBo.setSuId(signUpInfo.getId());
            path = activityUserService.activityUserListForExport(searchBo, null, true);
        } else if (signUpInfo.getType() == 2) {
            path = trainingService.exportUsers(signUpInfo.getSubjectId());
        } else {
            path = examinationService.exportUsers(signUpInfo.getSubjectId());
        }
        return ResponseUtil.ok(path);
    }

    /**
     * 报名请求审核
     */
    @PostMapping("auditRequest")
    @Operation(summary = "报名请求审核",parameters = {
            @Parameter(name = "requestId", description = "报名请求的id"),
            @Parameter(name = "auditStatus", description = "审核状态")
    })
    public Object auditRequest(@RequestShId Integer shId, @RequestParam Long requestId, @RequestParam(defaultValue = "1") Integer auditStatus, String note,
                               @RequestUser Long optUserId) {
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpUserService.auditRequest(requestId, auditStatus, note, optUserId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateNote")
    @Operation(summary = "修改审核备注")
    public Object updateNote(@RequestShId Integer shId, @RequestParam Long requestId,@RequestParam String note){
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpRequestService.updateNote(requestId, note);
        return ResponseUtil.ok();
    }

    @PostMapping("updateShareUser")
    @Operation(summary = "修改渠道来源")
    public Object updateShareUser(@RequestShId Integer shId, @RequestParam Long requestId,@RequestParam Long shareUserId){
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpRequestService.updateShareUser(requestId, shareUserId);
        return ResponseUtil.ok();
    }

    /**
     * 取消报名
     */
    @PostMapping("cancelRequest")
    @AdminOperateLog(AdminOperateEnum.CANCEL_SIGN_UP)
    @Operation(summary = "取消报名",parameters = {
            @Parameter(name = "requestId", description = "报名请求的id")
    })
    public Object cancelRequest(@RequestShId Integer shId, @OperateLogParam @RequestParam Long requestId) {
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpUserService.cancelRegistrationAll(requestId, -1L);
        return ResponseUtil.ok();
    }

    /**
     * 拒绝取消报名
     */
    @PostMapping("cancelRefuse")
    @Operation(summary = "拒绝取消报名",parameters = {
            @Parameter(name = "requestId", description = "报名请求的id")
    })
    public Object cancelRefuse(@RequestShId Integer shId, @RequestParam Long requestId,@RequestParam String note) {
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpRequestService.cancelRefuse(requestId, note);
        return ResponseUtil.ok();
    }

    @PostMapping("batchAuditRequest")
    @Operation(summary="批量审核报名列表")
    public Object batchAuditRequest( @RequestShId Integer shId,
                                     @RequestParam List<Long> requestIds,
                                     @RequestParam Integer auditStatus,
                                     @RequestParam(required = false) String note,
                                     @RequestUser Long optUserId){
        // 批量审核/取消报名属"报名主流程"，实现已上提到 SignUpRegistrationService（#4049）
        signUpRegistrationService.batchAuditRequest(shId, requestIds, auditStatus, note, optUserId);
        return ResponseUtil.ok();
    }


    @GetMapping("signUpDetail")
    @Operation(summary = "报名请求详情")
    public Object signUpDetail(@RequestShId Integer shId, @RequestParam Long requestId,
                               @RequestParam(defaultValue = "1") Integer pageNum,
                               @RequestParam(defaultValue = "10") Integer pageSize) {
        signUpTenantGuard.requireRequest(requestId, shId);
        RegistrationItem registrationItem = signUpUserService.getRegistrationItem(requestId, pageNum, pageSize);
        return ResponseUtil.ok(registrationItem);
    }

    @GetMapping("signUpUserList")
    @Operation(summary = "报名用户详情")
    public Object signUpUserList(@RequestShId Integer shId, @RequestParam Long requestId) {
        signUpTenantGuard.requireRequest(requestId, shId);
        return ResponseUtil.ok(signUpUserService.getSignUpUserList(requestId));
    }

    @GetMapping("getSignUpDetailByDisCodeId")
    @Operation(summary = "根据分销码获取报名请求详情")
    public Object getSignUpDetailByDisCodeId(@RequestShId Integer shId, @RequestParam Long codeId,
                                             @RequestParam(defaultValue = "1") Integer pageNum,
                                             @RequestParam(defaultValue = "10") Integer pageSize) {
        RegistrationItem registrationItem = signUpUserService.getSignUpDetailByDisCodeId(codeId, pageNum, pageSize);
        // 分销码未直接带租户，按查出的报名请求再校验，避免返回其他协会详情
        if (registrationItem != null) {
            signUpTenantGuard.requireRequest(registrationItem.getRequestId(), shId);
        }
        return ResponseUtil.ok(registrationItem);
    }

    @PostMapping("deleteSignRequest")
    @Operation(summary = "删除报名请求")
    public Object deleteSignRequest(@RequestShId Integer shId, @RequestParam Long requestId) {
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpUserService.deleteSignRequest(requestId);
        return ResponseUtil.ok();
    }

    @GetMapping("getGroupByIdCard")
    @Operation(summary = "根据身份证获取赛事组别")
    public Object getGroupByIdCard(@RequestShId Integer shId, @RequestParam String idCard, @RequestParam Long suId) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        List<Long> group = activityService.getGroupByIdCard(idCard, suId);
        return ResponseUtil.ok(group);
    }

    @PostMapping("toPassCardShow")
    @Operation(summary = "添加/隐藏报名字段到通行证")
    public Object addToPassCardShow(@RequestShId Integer shId, @RequestParam Long suId,
                                    @RequestParam Long questionId,
                                    @RequestParam(defaultValue = "true") Boolean show,
                                    @RequestParam(defaultValue = "false") Boolean star) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        signUpCardShowService.addToPassCardShow(suId, questionId, show, star);
        return ResponseUtil.ok();
    }

    @PostMapping("updatePassCardStar")
    @Operation(summary = "更新报名字段的星星状态")
    public Object updatePassCardStar(@RequestShId Integer shId, @RequestParam Long suId,
                                     @RequestParam Long questionId) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        signUpCardShowService.updatePassCardStar(suId, questionId);
        return ResponseUtil.ok();
    }

    @GetMapping("passCardShowIds")
    @Operation(summary = "获取通行证展示的报名字段id")
    public Object passCardShowIds(@RequestShId Integer shId, @RequestParam Long suId) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        List<Long> passCardShowIds = signUpCardShowService.getPassCardShowIds(suId);
        return ResponseUtil.ok(passCardShowIds);
    }

    @GetMapping("passCardShowIdsStar")
    @Operation(summary = "获取通行证展示的报名字段id(星星)")
    public Object passCardShowIdsStar(@RequestShId Integer shId, @RequestParam Long suId) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        List<Long> passCardShowIdsStar = signUpCardShowService.getPassCardShowIdsStar(suId);
        return ResponseUtil.ok(passCardShowIdsStar);
    }

    @PostMapping("givenTicket")
    @Operation(summary = "赠送企业码")
    public Object givenTicket(@RequestBody GivenTicketDto dto, @RequestShId Integer shId) {
        dto.setShId(shId);
        signUpTenantGuard.requireSignUpInfo(dto.getSuId(), shId);
        List<Long> codeIds = signUpUserService.givenTicket(dto.getSuId(), dto.getFees(), dto.getUserIds(), dto.getCodeNum(), dto.getRemark());
        //异步生成企业码
        SpringUtil.publishEvent(new SignUpCompanyCodeEvent(dto.getShId(), dto.getSuId(), codeIds, false));
        return ResponseUtil.ok();
    }

    @PostMapping("batchGivenTicket")
    @Operation(summary = "批量赠送企业码")
    public Object batchGivenTicket(@RequestBody GivenTicketDto dto, @RequestShId Integer shId) {
        dto.setShId(shId);
        signUpTenantGuard.requireSignUpInfo(dto.getSuId(), shId);
        List<Long> codeIds = signUpUserService.batchGivenTicket(dto.getSuId(), dto.getFees(), dto.getTicketGivenBos(), dto.getRemark());
        //异步生成企业码
        SpringUtil.publishEvent(new SignUpCompanyCodeEvent(dto.getShId(), dto.getSuId(), codeIds, false));
        return ResponseUtil.ok();
    }

    @GetMapping("givenList")
    @Operation(summary = "企业码列表",parameters = {
            @Parameter(name = "suId", description = "报名id"),
            @Parameter(name = "keyword", description = "搜索关键字"),
            @Parameter(name = "buyType", description = "类型 1赠送 2购买 3渠道")
    })
    public Object givenList(@RequestShId Integer shId, Long suId, @RequestParam Integer page, String keyword,
                            @RequestParam Integer size, Integer buyType, Integer type) {
        Map<String, Object> map = signUpUserService.getGivenList(shId, suId, page, size, buyType, keyword, type);
        return ResponseUtil.ok(map);
    }

    /**
     * 删除报名二维码
     *
     * @param shId   商会id
     * @param codeId 报名码id
     */
    @PostMapping("deleteCode")
    @Operation(summary="删除分销码")
    public Object deleteDisCode( @RequestShId Integer shId,
                                 @RequestParam Long codeId) {
        signUpRequestService.deleteCode(shId, codeId);
        return ResponseUtil.ok();
    }

    @GetMapping("getSignUsersByCompanyName")
    @Operation(summary = "查询报名事项中同单位人员")
    public Object getSignUsersByCompanyName(@RequestShId Integer shId, @RequestParam Long suId, @RequestParam String companyName, @RequestParam Integer page,
                                            @RequestParam Integer size) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        if (StringUtils.isBlank(companyName)) {
            return ResponseUtil.fail(456, "单位名称不能为空！");
        }
        Map<String, Object> map = signUpUserService.getSignUsersByCompanyName(suId, companyName, page, size);
        return ResponseUtil.ok(map);
    }

    @PostMapping("deleteUser")
    @Operation(summary = "删除报名人员")
    public Object deleteUser(@RequestShId Integer shId, @RequestParam Long signUserId, @RequestUser Long loginUserId) {
        signUpTenantGuard.requireSignUser(signUserId, shId);
        signUpUserService.deleteUser(signUserId, loginUserId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchDeleteUser")
    @Operation(summary = "批量删除报名人员")
    public Object batchDeleteUser(@RequestShId Integer shId, @RequestParam List<Long> signUserIds, @RequestUser Long loginUserId) {
        signUserIds.forEach(id -> signUpTenantGuard.requireSignUser(id, shId));
        signUpUserService.deleteByIds(signUserIds, loginUserId);
        return ResponseUtil.ok();
    }

    @PostMapping("updateExpireTime")
    @Operation(summary = "修改报名人员到期时间")
    public Object updateExpireTime(@RequestShId Integer shId, @RequestParam Long signUserId, @RequestParam Date expireTime) {
        signUpTenantGuard.requireSignUser(signUserId, shId);
        signUpUserService.updateExpireTime(signUserId, expireTime);
        return ResponseUtil.ok();
    }

    @GetMapping("existTags")
    @Operation(summary = "获取当前报名已有的活动身份")
    public Object existTags(@RequestShId Integer shId, @RequestParam Long suId) {
        List<ActivityTagSort> existTags = signUpUserService.getExistTags(shId, suId);
        return ResponseUtil.ok(existTags);
    }

    @PostMapping("sortByTag")
    @Operation(summary = "根据活动身份整理排序号")
    public Object sortByTag(@RequestShId Integer shId, @RequestParam Long suId, @RequestParam Long tagId, @RequestParam Integer minSort) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        signUpUserService.sortByTag(suId, tagId, minSort);
        return ResponseUtil.ok();
    }

    @PostMapping("updateSort")
    @Operation(summary = "修改报名人员排序号")
    public Object updateSort(@RequestShId Integer shId, @RequestParam Long signUserId, @RequestParam Integer sortOrder) {
        signUpTenantGuard.requireSignUser(signUserId, shId);
        signUpUserService.updateSort(signUserId, sortOrder);
        return ResponseUtil.ok();
    }

    @GetMapping("getImportExcel")
    @Operation(summary = "动态获取导入模板")
    public Object getImportExcel(@RequestShId Integer shId, @RequestParam Long suId) {
        String importExcel = signUpUserService.getSignUpImportExcel(shId, suId);
        return ResponseUtil.ok(importExcel);
    }

    @Operation(summary = "批量代报名")
    @PostMapping("batchSignUpByAdmin")
    @Idempotent
    public Object batchSignUpByAdmin(@RequestBody SignUpByAdminVo signUpByAdminVo, @RequestShId Integer shId) {
        signUpByAdminVo.setShId(shId);
        signUpTenantGuard.requireSignUpInfo(signUpByAdminVo.getSuId(), shId);
        signUpUserService.batchSignUpByAdmin(signUpByAdminVo);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量代报名导入人员信息")
    @PostMapping("importSignUpInfo")
    @Idempotent(ttlSeconds = 600)
    public Object importSignUpInfo(@RequestShId Integer shId, @RequestParam Long subjectId,
                                   @RequestParam Integer subjectType, @RequestPart("file") MultipartFile file) throws IOException {
        List<SignUpUserImportVo> list = signUpUserService.importSignUpInfo(shId, subjectId, subjectType, file);
        return ResponseUtil.ok(list);
    }

    @Operation(summary = "下载报名信息导入模板（匹配键列 + 该活动对 C 端隐藏的字段列）")
    @GetMapping("getFieldInfoImportExcel")
    public Object getFieldInfoImportExcel(@RequestShId Integer shId, @RequestParam Long suId) {
        return ResponseUtil.ok(signUpRegistrationService.getFieldInfoImportExcel(shId, suId));
    }

    @Operation(summary = "报名信息导入预检（只校验不落库，返回逐行匹配与值变化）")
    @PostMapping("precheckFieldInfoImport")
    public Object precheckFieldInfoImport(@RequestShId Integer shId, @RequestParam Long suId,
                                          @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseUtil.ok(signUpRegistrationService.precheckFieldInfoImport(shId, suId, file));
    }

    @Operation(summary = "导入报名信息（回填/覆盖该活动对 C 端隐藏的字段，可选通知）")
    @PostMapping("importFieldInfo")
    @Idempotent(ttlSeconds = 600)
    @AdminOperateLog(AdminOperateEnum.IMPORT_SIGN_FIELD_INFO)
    public Object importFieldInfo(@OperateLogParam @RequestShId Integer shId, @OperateLogParam @RequestParam Long suId,
                                  @RequestParam(defaultValue = "false") Boolean overwrite,
                                  @RequestParam(defaultValue = "false") Boolean notify,
                                  @RequestPart("file") MultipartFile file) throws IOException {
        return ResponseUtil.ok(signUpRegistrationService.importFieldInfo(shId, suId, file, overwrite, notify));
    }

    @Operation(summary = "批量导入管理员备注信息")
    @PostMapping("importAdminRemark")
    public Object importAdminRemark(@RequestShId Integer shId, @RequestParam Long suId,@RequestPart("file") MultipartFile file) throws IOException {
        signUpUserService.importAdminRemark(shId, suId, file);
        return ResponseUtil.ok();
    }

    @Operation(summary = "修改企业码名额")
    @PostMapping("updateBuyNum")
    public Object updateBuyNum(@RequestShId Integer shId, @RequestParam Long requestId,@RequestParam Integer buyNum) {
         signUpUserService.updateBuyNum(shId, requestId, buyNum);
        return ResponseUtil.ok();
    }

    @Operation(summary = "获取报名物料列表")
    @GetMapping("materials")
    public Object materials(@RequestShId Integer shId, @RequestParam Long suId) {
        List<XhySignUpMaterial> materials = signUpMaterialService.getMaterials(shId, suId);
        return ResponseUtil.ok(materials);
    }

    @Operation(summary = "获取验票票种列表")
    @GetMapping("getCheckFees")
    public Object getCheckFees(@RequestShId Integer shId, @RequestParam Long suId) {
        List<XhySignUpFee> checkFees = signUpMaterialService.getCheckFees(shId, suId);
        return ResponseUtil.ok(checkFees);
    }

    @Operation(summary = "获取环节码可选环节列表")
    @GetMapping("getCheckAgendas")
    public Object getCheckAgendas(@RequestShId Integer shId, @RequestParam Long suId) {
        return ResponseUtil.ok(signUpMaterialService.getCheckAgendas(shId, suId));
    }

    @Operation(summary = "添加报名物料")
    @PostMapping("addMaterials")
    public Object addMaterials(@RequestBody @Validated(Valid.Create.class) XhySignUpMaterial material, @RequestShId Integer shId) {
        material.setShId(shId);
        signUpMaterialService.addMaterials(material);
        return ResponseUtil.ok();
    }

    @Operation(summary = "编辑报名物料")
    @PostMapping("updateMaterials")
    public Object updateMaterials(@RequestBody @Validated(Valid.Update.class) XhySignUpMaterial material, @RequestShId Integer shId) {
        material.setShId(shId);
        signUpMaterialService.updateMaterials(material);
        return ResponseUtil.ok();
    }

    @Operation(summary = "删除报名物料")
    @PostMapping("deleteMaterials")
    public Object deleteMaterials(@RequestShId Integer shId, @RequestParam Long materialId) {
        signUpTenantGuard.requireMaterial(materialId, shId);
        signUpMaterialService.deleteMaterials(materialId, shId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "物料领取列表/验票记录列表")
    @GetMapping("materialReceives")
    public Object materialReceives(@RequestShId Integer shId, @RequestParam Long materialId, String username, Boolean result, @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size) {
        signUpTenantGuard.requireMaterial(materialId, shId);
        Map<String, Object> materialReceives = signUpMaterialService.materialReceives(materialId, username, result, page, size);
        return ResponseUtil.ok(materialReceives);
    }

    @Operation(summary = "更换报名人员")
    @PostMapping("changeSignUser")
    public Object changeSignUser(@RequestBody XhySignUpUser signUpUser, @RequestShId Integer shId) {
        signUpUser.setShId(shId);
        signUpUserService.changeSignUser(signUpUser);
        return ResponseUtil.ok();
    }

    @PostMapping("getUserFee")
    @Operation(summary = "获取代报名用户当前需要支付的金额以及折扣信息")
    public Object getUserFee(@RequestBody SignUpByAdminVo signUpByAdminVo, @RequestShId Integer shId){
        signUpByAdminVo.setShId(shId);
        signUpTenantGuard.requireSignUpInfo(signUpByAdminVo.getSuId(), shId);
        List<SingleUserSignFeeVo> result = signUpFeeService.getUserFee(signUpByAdminVo);
        return ResponseUtil.ok(result);
    }

    @PostMapping("payByAdmin")
    @AdminOperateLog(AdminOperateEnum.PAY_BY_ADMIN)
    @Operation(summary = "秘书处代缴费")
    public Object payByAdmin(@RequestShId Integer shId, @RequestUser Long userId, @OperateLogParam @RequestParam Long requestId, String payTicket,boolean needCheck){
        signUpTenantGuard.requireRequest(requestId, shId);
        signUpRequestService.payByAdmin(requestId, payTicket, userId, needCheck);
        return ResponseUtil.ok();
    }

    @PostMapping("modifyTotalFee")
    @AdminOperateLog(AdminOperateEnum.MODIFY_ORDER_FEE)
    @Operation(summary = "秘书处修改订单金额")
    public Object modifyTotalFee(@RequestShId Integer shId, @RequestUser Long userId, @OperateLogParam @Validated SignUpModifyFeeDto modifyFeeDto){
        signUpTenantGuard.requireRequest(modifyFeeDto.getRequestId(), shId);
        signUpRequestService.modifyTotalFee(modifyFeeDto.getRequestId(), modifyFeeDto.getTotalFee(), userId);
        return ResponseUtil.ok();
    }

    /**
     * 修改是否必选附加费用配置
     */
    @GetMapping("/updateAddFeeRequiredConfig")
    public Object updateAddFeeRequiredConfig(@RequestShId Integer shId, @RequestParam Long suId, @RequestParam Boolean isRequired) {
        signUpTenantGuard.requireSignUpInfo(suId, shId);
        return ResponseUtil.ok(signUpInfoService.updateAddFeeRequiredConfig(suId, isRequired));
    }

    @GetMapping("signUpExpertList")
    @Operation(summary = "活动关联专家列表（分页）")
    public Object signUpExpertList(@RequestShId Integer shId, @RequestParam Long suId,
                                   @RequestParam(defaultValue = "1") Integer page,
                                   @RequestParam(defaultValue = "10") Integer size,
                                   String keyword) {
        return ResponseUtil.ok(signUpExpertService.pageSignUpExpertsBySuId(shId, suId, page, size, keyword));
    }

    @GetMapping("exportSignUpExperts")
    @Operation(summary = "导出活动专家表单信息")
    public Object exportSignUpExperts(@RequestShId Integer shId, @RequestParam Long suId,
                                      @RequestParam(defaultValue = "1") Integer page,
                                      @RequestParam(defaultValue = "10") Integer size,
                                      String keyword) {
        return ResponseUtil.ok(signUpExpertService.exportSignUpExperts(shId, suId, page, size, keyword));
    }

    @GetMapping("signUpInfoBySuId")
    @Operation(summary = "按报名事项 id 获取报名配置")
    public Object signUpInfoBySuId(@RequestShId Integer shId, @RequestParam Long suId) {
        XhySignUpInfo info = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(info == null, "报名配置不存在");
        AssertUtils.error(!Objects.equals(info.getShId(), shId), "无权限");
        return ResponseUtil.ok(info);
    }

    @PostMapping("signUpExpertAdd")
    @Operation(summary = "添加活动专家")
    public Object signUpExpertAdd(@RequestShId Integer shId, @RequestParam Long suId,
                                  @Validated SignUpExpertSaveDto dto) {
        signUpExpertService.add(shId, suId, dto);
        return ResponseUtil.ok();
    }

    @PostMapping("signUpExpertUpdate")
    @Operation(summary = "编辑活动专家任务信息")
    public Object signUpExpertUpdate(@RequestShId Integer shId, @RequestParam Long suId, @RequestParam Long id,
                                     @Validated SignUpExpertSaveDto dto) {
        signUpExpertService.update(shId, suId, id, dto);
        return ResponseUtil.ok();
    }

    @PostMapping("signUpExpertFlowConfigUpdate")
    @Operation(summary = "修改活动专家后续流程开关")
    public Object signUpExpertFlowConfigUpdate(@RequestShId Integer shId, @RequestParam Long suId,
                                               @RequestParam Boolean expertContractEnabled,
                                               @RequestParam Boolean expertInvoiceEnabled) {
        signUpExpertService.updateFlowConfig(shId, suId, expertContractEnabled, expertInvoiceEnabled);
        return ResponseUtil.ok();
    }

    @PostMapping("signUpExpertRemove")
    @Operation(summary = "移除活动专家")
    public Object signUpExpertRemove(@RequestShId Integer shId, @RequestParam Long suId, @RequestParam Long id) {
        signUpExpertService.remove(shId, suId, id);
        return ResponseUtil.ok();
    }

    @PostMapping("refreshExpertCommitCode")
    @Operation(summary = "刷新专家提交码")
    public Object refreshExpertCommitCode(@RequestShId Integer shId, @RequestParam Long suId) {
        String code = signUpExpertService.refreshExpertCommitCode(shId, suId);
        return ResponseUtil.ok(code);
    }

}
