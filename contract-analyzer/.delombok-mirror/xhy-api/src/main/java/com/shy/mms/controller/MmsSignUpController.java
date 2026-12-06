package com.shy.mms.controller;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.Constants;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dao.XhySignUpRequestPreMapper;
import com.shy.db.dto.BatchUserSignFeeDto;
import com.shy.db.dto.CompanyPreBatchSubmitDto;
import com.shy.db.dto.CompanyPreRejectDto;
import com.shy.db.dto.CompanyPreSubmitDto;
import com.shy.db.dto.CompanyPreUpdateDto;
import com.shy.db.dto.SignUpCommitDto;
import com.shy.db.dto.SingleUserSignFeeDto;
import com.shy.db.entity.*;
import com.shy.db.enums.RequestPreStatusEnum;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.service.*;
import com.shy.db.service.support.MmsExamRegistrationGuard;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.RegistrationItem;
import com.shy.db.vo.MmsSignUpUserLookupVo;
import com.shy.db.vo.SignUpRequestInfoVo;
import com.shy.db.vo.SingleUserSignFeeVo;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @Description 小程序报名相关api
 * @createTime 2023年02月22日 10:03:00
 */
@RestController
@RequestMapping("/mms/signUp")
public class MmsSignUpController {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MmsSignUpController.class);
    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private UserService userService;
    @Autowired
    private CertService certService;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Resource
    private SignUpRequestService signUpRequestService;
    @Resource
    private SignUpRequestPreService signUpRequestPreService;
    @Resource
    private SignUpRegistrationService signUpRegistrationService;
    @Resource
    private XhySignUpRequestPreMapper signUpRequestPreMapper;
    @Resource
    private RedisUtil redisUtil;
    @Resource
    private ActivityService activityService;
    @Autowired
    private TrainingService trainingService;
    @Autowired
    private ExaminationService examinationService;

    @GetMapping("signInfo")
    public Object signInfo(@RequestParam Long subjectId, @RequestParam Integer type, @LoginInfo XhyPrincipal principal) {
        XhySignUpInfo signUpInfo = requireSignUpInfoForSubject(subjectId, type, principal);
        if (signUpInfo != null && Objects.equals(type, SignUpTypeEnum.TRAINING.getType())) {
            ZpTrainingCourse trainingCourse = trainingService.getById(subjectId);
            signUpInfo.setExamId(trainingCourse == null || trainingCourse.getExaminationId() == null || trainingCourse.getExaminationId() == 0 ? null : trainingCourse.getExaminationId());
        }
        return ResponseUtil.ok(signUpInfo);
    }

    @GetMapping("signFees")
    public Object signFees(@RequestParam Long subjectId, @RequestParam Integer type, @LoginInfo XhyPrincipal principal) {
        XhySignUpInfo signUpInfo = requireSignUpInfoForSubject(subjectId, type, principal);
        if (signUpInfo == null) {
            return ResponseUtil.ok();
        }
        // MMS端选票只返回上线票种；空列表（含全部下线）与历史一致，按免费流程走
        List<XhySignUpFee> feeList = signUpInfoService.getOnlineFeeList(signUpInfo.getId(), signUpInfo.getShId());
        if (Objects.equals(type, SignUpTypeEnum.EXAM.getType())) {
            // 补考票种只走小程序补考链路，MMS 常规考试报名不展示，避免被当作首报票种选择。
            feeList.removeIf(fee -> Objects.equals(fee.getFeeType(), -1));
        }
        return ResponseUtil.ok(feeList);
    }

    @PostMapping("getSingleUserFee")
    @Operation(summary = "获取单个用户当前需要支付的金额以及折扣信息")
    public Object getSingleUserFee(@RequestBody SingleUserSignFeeDto singleUserSignFeeDto, @LoginInfo XhyPrincipal principal) {
        // 协会、用户和会员身份均以登录会话为准，请求体中的身份字段不能参与会员价判断。
        applyPrincipalToSignUpFee(singleUserSignFeeDto, principal);
        SingleUserSignFeeVo singleUserFee = signUpFeeService.getSingleUserFee(singleUserSignFeeDto);
        return ResponseUtil.ok(singleUserFee);
    }

    @PostMapping("getBatchUserFee")
    @Operation(summary = "批量获取多人报名费用")
    public Object getBatchUserFee(@Validated @RequestBody BatchUserSignFeeDto batchUserSignFeeDto, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireSignUpInfo(batchUserSignFeeDto.getSuId(), shId);
        batchUserSignFeeDto.setShId(shId);
        return ResponseUtil.ok(signUpFeeService.getBatchUserFee(batchUserSignFeeDto, userId, principal.getMemberId()));
    }

    @PostMapping("signUpCommit")
    @Idempotent
    public Object signUpCommit(@RequestBody SignUpCommitDto signUpCommit, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        XhySignUpInfo signUpInfo = requireSignUpInfo(signUpCommit.getSuId(), shId);
        assertActivityRegistrationOpen(signUpInfo);
        assertExaminationRegistrationOpen(signUpInfo);
        List<XhySignUpFee> onlineFees = signUpInfoService.getOnlineFeeList(signUpCommit.getSuId(), shId);
        // 「首报免费、仅补考收费」的考试可按免费流程报名；只有显式选择补考票种才继续拒绝。
        boolean unsupportedResit = Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType()) ? MmsExamRegistrationGuard.selectsResitFee(signUpCommit.getMultiFees(), signUpCommit.getSignUpUsers(), onlineFees) : CollUtil.isNotEmpty(onlineFees) && onlineFees.stream().allMatch(fee -> Objects.equals(fee.getFeeType(), -1));
        AssertUtils.error(unsupportedResit, "MMS 暂不支持补考报名，请使用小程序报名");
        signUpCommit.setShId(shId);
        // MMS 显式传参不可缺省 selfRegister，避免跳过报名模式开关校验。
        if (signUpCommit.getSelfRegister() == null) {
            int defaultSelfRegister = (signUpCommit.getCodeNum() > 0) ? 1 : (signUpCommit.getSignUpUsers() != null && signUpCommit.getSignUpUsers().size() > 1 ? 0 : 1);
            signUpCommit.setSelfRegister(defaultSelfRegister);
        }
        signUpCommit.setMmsSelfService(true);
        XhySignUpRequest request = signUpUserService.signUpCommit(signUpCommit, userId, principal.getMemberId());
        return ResponseUtil.ok(request);
    }

    @GetMapping("userDetail")
    public Object userDetail(@RequestParam Long suId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireSignUpInfo(suId, shId);
        XhySignUpUser effectiveUser = signUpUserService.getEffectiveUser(shId, suId, userId);
        return ResponseUtil.ok(effectiveUser);
    }

    @GetMapping("myRegistration")
    @DesensitizationData
    public Object myRegistration(@RequestParam Long subjectId, @RequestParam Integer type, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, type);
        AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(), shId), "未找到当前协会的报名配置！");
        List<RegistrationItem> myRegistration = signUpUserService.getMyRegistration(userId, subjectId, type);
        return ResponseUtil.ok(myRegistration);
    }

    @GetMapping("getSignUpFee")
    @Operation(summary = "获取当前报名请求应支付的金额")
    public Object getSignUpFee(@RequestParam Long requestId, @LoginInfo XhyPrincipal principal) {
        requireOwnedRequest(requestId, principal);
        return ResponseUtil.ok(signUpUserService.getSignUpFee(requestId));
    }

    @GetMapping("getSignPayTimer")
    @Operation(summary = "获取当前报名支付倒计时")
    public Object getSignPayTimer(@RequestParam Long requestId, @LoginInfo XhyPrincipal principal) {
        requireOwnedRequest(requestId, principal);
        return ResponseUtil.ok(redisUtil.getExpire(Constants.SIGN_REQUEST + requestId));
    }

    @GetMapping("signUpFeeDetail")
    @Operation(summary = "获取当前报名请求应支付的费用明细")
    public Object signUpFeeDetail(@RequestParam Long requestId, @LoginInfo XhyPrincipal principal) {
        requireOwnedRequest(requestId, principal);
        return ResponseUtil.ok(signUpUserService.signUpFeeDetail(requestId));
    }

    @GetMapping("getSignUpInfoByRequestId")
    @Operation(summary = "根据报名请求ID获取报名详情")
    public Object getSignUpInfoByRequestId(@RequestParam Long requestId, @LoginInfo XhyPrincipal principal) {
        XhySignUpRequest request = requireRequestParticipant(requestId, principal);
        SignUpRequestInfoVo requestInfoVo = signUpUserService.getSignUpInfoByRequestId(request.getShId(), requestId);
        return ResponseUtil.ok(requestInfoVo);
    }

    /**
     * 修改报名详情中的单个字段；仅允许报名发起人修改本单人员，或报名人修改本人记录。
     */
    @PostMapping("updateSingleFieldAns")
    @Idempotent
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        AssertUtils.error(fieldAnswer.getRecordId() == null, "报名人员ID不能为空！");
        XhySignUpUser signUpUser = signUpUserService.getById(fieldAnswer.getRecordId());
        AssertUtils.error(signUpUser == null || Objects.equals(signUpUser.getDeleted(), 1) || !Objects.equals(signUpUser.getShId(), shId), "未找到当前协会的报名信息！");
        XhySignUpInfo signUpInfo = requireSignUpInfo(signUpUser.getSuId(), shId);
        if (signUpUser.getRequestId() != null) {
            XhySignUpRequest request = signUpRequestService.getRequestById(signUpUser.getRequestId());
            AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(), shId), "未找到当前协会的报名记录！");
            boolean requestOwner = Objects.equals(request.getUserId(), userId);
            boolean recordUser = Objects.equals(signUpUser.getUserId(), userId);
            AssertUtils.error(!requestOwner && !recordUser, "无权修改该报名信息！");
        } else {
            // 未转正式的单位预报名尚无 requestId：仅允许预报名本人在待单位审核阶段修改允许编辑的字段。
            ZPExample preExample = new ZPExample(XhySignUpRequestPre.class);
            preExample.or().andEqualTo("shId", shId).andEqualTo("signUserId", signUpUser.getId()).andEqualTo("deleted", false);
            XhySignUpRequestPre pre = signUpRequestPreMapper.selectByExampleLimitOne(preExample);
            AssertUtils.error(pre == null || !Objects.equals(pre.getUserId(), userId), "未找到当前用户的报名记录！");
            AssertUtils.error(!Objects.equals(pre.getStatus(), RequestPreStatusEnum.PENDING.getStatus()), "当前预报名状态不可编辑！");
        }
        AssertUtils.error(Objects.equals(signUpUser.getRegistrationStatus(), 0), "报名已取消，无法编辑！");
        Date now = new Date();
        AssertUtils.error(signUpInfo.getStartTime() != null && now.before(signUpInfo.getStartTime()), "报名尚未开始，无法编辑！");
        AssertUtils.error(signUpInfo.getEndTime() != null && now.after(signUpInfo.getEndTime()), "报名已截止，无法编辑！");
        signUpUserService.updateSingleFieldAns(fieldAnswer, true);
        return ResponseUtil.ok();
    }

    @GetMapping("getUserByMobile")
    public Object getUserInfoByMobile(@RequestParam String mobile, @RequestParam(required = false) Integer certId, @LoginInfo XhyPrincipal principal) {
        if (StringUtils.isBlank(mobile)) {
            return ResponseUtil.fail(456, "请输入手机号！");
        }
        requirePrincipalUserId(principal);
        Integer shId = requirePrincipalShId(principal);
        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        if (user == null) {
            return ResponseUtil.ok();
        }
        MmsSignUpUserLookupVo lookupVo = new MmsSignUpUserLookupVo();
        lookupVo.setUsername(user.getUsername());
        lookupVo.setCompanyName(user.getCompanyName());
        lookupVo.setCompanyJob(user.getCompanyJob());
        lookupVo.setGender(user.getGender());
        if (certId != null && certId > 0) {
            // certId 是全局主键，先按当前协会校验模板未删除再按被代报名人 userId 核验有效证书。
            ZpCert cert = certService.getCertById(certId, null, false, false, shId);
            if (cert != null && !Boolean.TRUE.equals(cert.getDeleted())) {
                try {
                    List<ZpMemberCert> memberCerts = certService.getEffectiveMemberCert(certId, user.getId());
                    lookupVo.setHasEffectiveCert(CollUtil.isNotEmpty(memberCerts));
                } catch (Exception e) {
                    log.warn("按手机号预检报名人证书异常，保持 null 按兼容口径放行：shId={}, userId={}, certId={}", shId, user.getId(), certId, e);
                }
            }
        }
        return ResponseUtil.ok(lookupVo);
    }

    @PostMapping("companyPre/submit")
    @Operation(summary = "提交单位预报名（asAdmin=true 为单位管理员代加）")
    @Idempotent
    public Object submitCompanyPre(@RequestBody @Validated CompanyPreSubmitDto dto, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        assertActivityRegistrationOpen(requireSignUpInfo(dto.getSuId(), shId));
        dto.setShId(shId);
        if (!Boolean.TRUE.equals(dto.getAsAdmin())) {
            // 员工本人预报名时，操作人和报名人必须是当前登录主体，忽略客户端传入的 userId/memberId。
            AssertUtils.error(dto.getSignUpUser() == null, "报名人员信息不完整！");
            dto.getSignUpUser().setUserId(userId);
            dto.getSignUpUser().setMemberId(principal.getMemberId());
        }
        return ResponseUtil.ok(signUpRequestPreService.submitCompanyPre(dto, userId, principal.getMemberId(), null, true));
    }

    @PostMapping("companyPre/update")
    @Operation(summary = "单位管理员修改待报名池预报名")
    public Object updateCompanyPre(@RequestBody @Validated CompanyPreUpdateDto dto, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireCompanyPre(dto.getPreId(), shId);
        dto.setShId(shId);
        signUpRequestPreService.updateCompanyPre(dto, userId, principal.getMemberId(), null, true);
        return ResponseUtil.ok();
    }

    @PostMapping("companyPre/cancel")
    @Operation(summary = "取消单位预报名")
    public Object cancelCompanyPre(@RequestParam Long preId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireCompanyPre(preId, shId);
        signUpRequestPreService.cancelCompanyPre(preId, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("companyPre/pendingPool")
    @Operation(summary = "单位待报名池")
    @DesensitizationData
    public Object companyPrePendingPool(@RequestParam Long suId, @RequestParam Long companyId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireSignUpInfo(suId, shId);
        return ResponseUtil.ok(signUpRequestPreService.listPendingPool(shId, suId, companyId, userId));
    }

    @GetMapping("companyPre/detail")
    @Operation(summary = "员工查看本人单位预报名详情")
    public Object companyPreDetail(@RequestParam Long preId, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        return ResponseUtil.ok(signUpRequestPreService.getCompanyPreDetail(shId, preId, userId));
    }

    @PostMapping("companyPre/reject")
    @Operation(summary = "单位管理员拒绝预报名")
    public Object rejectCompanyPre(@RequestBody @Validated CompanyPreRejectDto dto, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireCompanyPre(dto.getPreId(), shId);
        signUpRequestPreService.rejectCompanyPre(dto, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("companyPre/batchSubmit")
    @Operation(summary = "单位管理员分批提交预报名")
    @Idempotent
    public Object batchSubmitCompanyPre(@RequestBody @Validated CompanyPreBatchSubmitDto dto, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        assertActivityRegistrationOpen(requireSignUpInfo(dto.getSuId(), shId));
        dto.setShId(shId);
        XhySignUpRequest request = signUpRequestPreService.batchSubmitCompanyPre(dto, userId, principal.getMemberId(), null, true);
        return ResponseUtil.ok(request);
    }

    /**
     * 获取会员端报名导入模板；模板字段仍由报名配置动态生成。
     */
    @GetMapping("getImportExcel")
    @Operation(summary = "获取会员端报名导入模板")
    public Object getImportExcel(@RequestParam Long subjectId, @RequestParam Integer subjectType, @LoginInfo XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        return ResponseUtil.ok(signUpRegistrationService.getSignUpImportExcel(shId, userId, subjectId, subjectType));
    }

    /**
     * 会员端只解析报名导入文件，后续认人和用户写入仍由多人报名提交流程完成。
     */
    @PostMapping("parseSignUpImport")
    @Operation(summary = "解析会员端报名导入文件")
    public Object parseSignUpImport(@RequestParam Long subjectId, @RequestParam Integer subjectType, @RequestPart("file") MultipartFile file, @LoginInfo XhyPrincipal principal) throws IOException {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        return ResponseUtil.ok(signUpRegistrationService.parseSignUpImport(shId, userId, subjectId, subjectType, file));
    }

    @PostMapping("applyCert")
    @Idempotent
    @Operation(summary = "免费申领证书")
    public Object applyCert(@RequestBody ShipAddressCmd shipAddress, @RequestUser Long userId) {
        AssertUtils.error(shipAddress == null || shipAddress.getMcId() == null, "证书参数错误！");
        BigDecimal memberCertFee = certService.getMemberCertFee(shipAddress.getMcId());
        if (memberCertFee != null && memberCertFee.compareTo(BigDecimal.ZERO) != 0) {
            return ResponseUtil.fail(456, "证书申领需支付费用！");
        }
        signUpUserService.applyCert(shipAddress, userId);
        return ResponseUtil.ok();
    }

    /**
     * 获取是否必选附加费用配置
     */
    @GetMapping("/getAddFeeRequiredConfig")
    public Object getAddFeeRequiredConfig(@RequestParam Long suId, @LoginInfo XhyPrincipal principal) {
        requireSignUpInfo(suId, requirePrincipalShId(principal));
        Boolean isRequired = signUpInfoService.getAddFeeRequiredConfig(suId);
        return ResponseUtil.ok(isRequired);
    }

    private void applyPrincipalToSignUpFee(SingleUserSignFeeDto dto, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        requireSignUpInfo(dto.getSuId(), shId);
        dto.setShId(shId);
        dto.setUserId(userId);
        dto.setMemberId(principal.getMemberId());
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

    private XhySignUpInfo requireSignUpInfo(Long suId, Integer shId) {
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoById(suId);
        AssertUtils.error(signUpInfo == null || Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(), shId), "未找到当前协会的报名配置！");
        return signUpInfo;
    }

    private void assertActivityRegistrationOpen(XhySignUpInfo signUpInfo) {
        if (!Objects.equals(signUpInfo.getType(), SignUpTypeEnum.ACTIVITY.getType())) {
            return;
        }
        // 即使活动无需报名或已下线，报名配置仍可能存在，写入前按当前活动主档判断。
        Long activityId = signUpInfo.getSubjectId();
        AssertUtils.error(activityId == null, "活动不存在！");
        XhyActivity activity = activityService.getByIdAndShId(Math.toIntExact(activityId), signUpInfo.getShId());
        AssertUtils.error(activity == null || Objects.equals(activity.getDeleted(), 1) || Objects.equals(activity.getPublishStatus(), 0), "活动已下线，暂不可报名！");
        AssertUtils.error(Objects.equals(activity.getNeedRegistration(), 0), "该活动无需报名！");
    }

    private void assertExaminationRegistrationOpen(XhySignUpInfo signUpInfo) {
        if (!Objects.equals(signUpInfo.getType(), SignUpTypeEnum.EXAM.getType())) {
            return;
        }
        // 目录入口公开考试 id，写入前按考试主档复核归属与在线状态，不能只信报名配置。
        examinationService.getMmsExaminationForRegistration(signUpInfo.getSubjectId(), signUpInfo.getShId());
    }

    private XhySignUpInfo requireSignUpInfoForSubject(Long subjectId, Integer type, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, type);
        if (signUpInfo == null) {
            return null;
        }
        AssertUtils.error(Boolean.TRUE.equals(signUpInfo.getDeleted()) || !Objects.equals(signUpInfo.getShId(), shId), "未找到当前协会的报名配置！");
        return signUpInfo;
    }

    private XhySignUpRequest requireOwnedRequest(Long requestId, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
        AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(), shId) || !Objects.equals(request.getUserId(), userId), "未找到当前用户的报名记录！");
        return request;
    }

    /**
     * 报名详情允许申请发起人或该 request 下的任一报名人查看；协会边界仍以 Principal 为准。
     */
    private XhySignUpRequest requireRequestParticipant(Long requestId, XhyPrincipal principal) {
        Integer shId = requirePrincipalShId(principal);
        Long userId = requirePrincipalUserId(principal);
        XhySignUpRequest request = signUpRequestService.getRequestById(requestId);
        AssertUtils.error(request == null || Boolean.TRUE.equals(request.getDeleted()) || !Objects.equals(request.getShId(), shId), "未找到当前协会的报名记录！");
        if (Objects.equals(request.getUserId(), userId)) {
            return request;
        }
        boolean participant = signUpUserService.getListByRequestId(requestId).stream().anyMatch(user -> !Objects.equals(user.getDeleted(), 1) && Objects.equals(user.getUserId(), userId));
        AssertUtils.error(!participant, "未找到当前用户的报名记录！");
        return request;
    }

    private XhySignUpRequestPre requireCompanyPre(Long preId, Integer shId) {
        AssertUtils.error(preId == null, "预报名记录不存在！");
        XhySignUpRequestPre pre = signUpRequestPreMapper.selectByPrimaryKey(preId);
        AssertUtils.error(pre == null || Boolean.TRUE.equals(pre.getDeleted()) || !Objects.equals(pre.getShId(), shId), "预报名记录不存在！");
        requireSignUpInfo(pre.getSuId(), shId);
        return pre;
    }
}
