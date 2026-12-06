package com.shy.wx.controller;

import cn.hutool.core.util.StrUtil;
import com.shy.common.annotation.DesensitizationData;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.entity.ApiResult;
import com.shy.common.enums.Constants;
import com.shy.common.exception.NeedLoginException;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ActivityExpertFormSubmitDto;
import com.shy.db.dto.CompanyPreBatchSubmitDto;
import com.shy.db.dto.CompanyPreUpdateDto;
import com.shy.db.dto.CompanyPreRejectDto;
import com.shy.db.dto.CompanyPreSubmitDto;
import com.shy.db.dto.BatchUserSignFeeDto;
import com.shy.db.dto.MaterialReceiveDto;
import com.shy.db.dto.SignUpCommitDto;
import com.shy.db.dto.SignUserFeeDto;
import com.shy.db.dto.SingleUserSignFeeDto;
import com.shy.db.entity.*;
import com.shy.db.enums.SignUpTypeEnum;
import com.shy.db.spi.order.ShipAddressCmd;
import com.shy.db.service.*;
import com.shy.db.vo.PageRespVo;
import com.shy.db.vo.RegistrationItem;
import com.shy.db.vo.SignUpRequestInfoVo;
import com.shy.db.vo.SingleUserSignFeeVo;
import io.swagger.v3.oas.annotations.Operation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.shy.db.service.MemberUserService;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * @author lxl
 * @Description 小程序报名相关api
 * @createTime 2023年02月22日 10:03:00
 */
@RestController
@RequestMapping("${minaCp.name}/wx/signUp")
public class WxSignUpController {

    private static final String LAST_MINA_VERSION_WITHOUT_PRE_COMPANY_ID = "5.10.2";

    @Autowired
    private SignUpUserService signUpUserService;
    @Autowired
    private SignUpRegistrationService signUpRegistrationService;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private SignUpMaterialService signUpMaterialService;
    @Autowired
    private SignUpInfoService signUpInfoService;
    @Autowired
    private SignUpExpertService signUpExpertService;
    @Autowired
    private CertService certService;
    @Autowired
    private LoginService loginService;
    @Resource
    private SignUpFeeService signUpFeeService;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private SignUpRequestPreService signUpRequestPreService;
    @Autowired
    private TrainingService trainingService;

    /**
     * 根据主题ID和类型获取报名信息。
     *
     * 本方法通过GET请求访问，用于获取特定主题ID和类型的报名信息。
     * @param subjectId 报名活动的主题ID。
     * @param type 报名活动的类型。
     * @return 包含报名信息的对象。
     */
    @GetMapping("signInfo")
    public Object signInfo(@RequestParam Long subjectId, @RequestParam Integer type,
                           String minaVersion) {
        // 根据主题ID和类型查询报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndType(subjectId, type);
        //兼容5.8以前版本
        if (type == SignUpTypeEnum.TRAINING.getType()) {
            ZpTrainingCourse trainingCourse = trainingService.getById(subjectId);
            signUpInfo.setExamId(trainingCourse == null || trainingCourse.getExaminationId() == null
                    || trainingCourse.getExaminationId() == 0 ? null : trainingCourse.getExaminationId());
        }
        // 4052 兼容：老版本小程序不认识“直接单位报名”，关闭审核时仍展示单位报名入口，继续走旧预报名。
        if (StrUtil.isBlank(minaVersion) || StrUtil.compareVersion(minaVersion, "5.9.0") < 0) {
            signUpInfo.setCompanyAuditRequired(null);
        }
        // 返回查询结果，利用ResponseUtil封装成统一的响应格式
        return ResponseUtil.ok(signUpInfo);
    }

    /**
     * 获取会员端报名导入模板；模板字段仍由报名配置动态生成。
     */
    @GetMapping("getImportExcel")
    @Operation(summary = "获取会员端报名导入模板")
    public Object getImportExcel(@RequestParam(name = "xh_id") Integer shId,
                                 @RequestParam Long subjectId,
                                 @RequestParam Integer subjectType,
                                 @RequestUser Long userId) {
        return ResponseUtil.ok(signUpRegistrationService.getSignUpImportExcel(shId, userId, subjectId, subjectType));
    }

    /**
     * 会员端只解析报名导入文件，后续认人和用户写入仍由多人报名提交流程完成。
     */
    @PostMapping("parseSignUpImport")
    @Operation(summary = "解析会员端报名导入文件")
    public Object parseSignUpImport(@RequestParam(name = "xh_id") Integer shId,
                                    @RequestParam Long subjectId,
                                    @RequestParam Integer subjectType,
                                    @RequestPart("file") MultipartFile file,
                                    @RequestUser Long userId) throws IOException {
        return ResponseUtil.ok(signUpRegistrationService.parseSignUpImport(shId, userId, subjectId, subjectType, file));
    }

    /**
     * 活动专家：进入「专家提交表单」页面前拉取表单 formId、答案 recordId（xhy_sign_up_expert.id）等；
     * 需当前用户为本协会专家且已在控制台维护到本次活动专家名单。
     */
    @GetMapping("activityExpertFormContext")
    public Object activityExpertFormContext(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long suId, @RequestUser Long userId) {
        return ResponseUtil.ok(signUpExpertService.getActivityExpertFormContextBySuId(shId, userId, suId));
    }

    /**
     * 活动详情：参会专家头像/姓名预览（无需登录）。
     */
    @GetMapping("activityExpertsPreview")
    @Operation(summary = "活动参会专家预览")
    @DesensitizationData
    public Object activityExpertsPreview(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long suId,
                                         @RequestParam(defaultValue = "1") Integer page, @RequestParam Integer size) {
        return ResponseUtil.ok(signUpExpertService.pageActivityExpertsPreview(shId, suId, page, size));
    }

    /**
     * 活动专家：提交与控制台「专家设置 - 专家提交表单」配置一致的表单，并标记专家记录为已确认
     */
    @PostMapping("submitActivityExpertForm")
    @Operation(summary = "活动专家提交表单")
    @Idempotent
    public Object submitActivityExpertForm(@RequestBody @Validated ActivityExpertFormSubmitDto dto, @RequestParam(name = "xh_id") Integer shId, @RequestUser Long userId) {
        signUpExpertService.submitActivityExpertForm(shId, userId, dto);
        return ResponseUtil.ok();
    }

    /**
     * 根据主题ID和类型查询报名费用信息。
     * 此接口用于获取特定报名主题的费用详情，可选地根据MINA版本过滤掉补考费用。
     *
     * @param subjectId   报名主题ID，用于定位特定的报名主题。
     * @param type        报名类型，用于筛选不同类型的报名费用。
     * @param minaVersion MINA版本号，用于判断是否需要过滤掉补考费用。只有在版本小于3.0.8时才会过滤。
     * @return 返回报名费用列表。如果找不到相应的报名信息，则返回空列表。
     */
    @GetMapping("signFees")
    public Object signFees(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long subjectId, @RequestParam Integer type, @RequestParam(required = false) String minaVersion) {
        // 根据主题ID和类型查询报名信息
        XhySignUpInfo signUpInfo = signUpInfoService.getSignUpInfoBySubjectIdAndShId(shId, subjectId);
        // 如果报名信息不存在，则返回空响应
        if (signUpInfo == null) {
            return ResponseUtil.ok();
        }
        // 根据报名信息ID查询已上线费用（老版小程序依赖此列表选票种，需排除下线票种）
        List<XhySignUpFee> feeList = signUpInfoService.getOnlineFeeList(signUpInfo.getId(), signUpInfo.getShId());
        // 如果MINA版本小于3.0.8，则过滤掉补考费用
        //3.0.8之前的版本需要移除补考费用
        if (StrUtil.compareVersion(minaVersion, "3.0.8") < 0) {
            feeList.removeIf(e -> e.getFeeType() == -1);
        }
        // 返回处理后的费用列表
        return ResponseUtil.ok(feeList);
    }

    /**
     * 通过GET请求获取用户的报名详情。
     *
     * 此方法用于根据提供的参数查询特定用户的报名信息。它接收三个请求参数：
     *
     * 方法调用signupUserService的getSignUpUser方法来获取报名用户详情，
     * 并使用ResponseUtil的ok方法将详情作为响应返回。
     *
     * @param shId shId
     * @param userId 用户ID，表示查询详情的用户。
     * @param suId 报名配置sign_info的id。
     * @param minaVersion 小程序版本；5.7.0 起额外返回待支付(3)，更早版本仍将非成功改写为 -1。
     * @return 包含用户报名详情的对象，使用ResponseUtil进行包装。
     */
    @GetMapping("userDetail")
    public Object userDetail(@RequestParam Integer shId, @RequestUser Long userId, @RequestParam Long suId,
                             @RequestParam(required = false) String minaVersion) {
        XhySignUpUser detail = signUpUserService.getEffectiveUser(shId, suId, userId);
        // 兼容老版本：非报名成功一律改写为 -1；5.7.0 起额外保留待支付(3)
        if (detail != null && detail.getRegistrationStatus() != null) {
            int status = detail.getRegistrationStatus();
            boolean legacyMina = StrUtil.isBlank(minaVersion) || StrUtil.compareVersion(minaVersion, "5.7.0") < 0;
            if (legacyMina) {
                if (status != 1) {
                    detail.setRegistrationStatus(-1);
                }
            } else if (status != 1 && status != 3) {
                detail.setRegistrationStatus(-1);
            }
        }
        return ResponseUtil.ok(detail);
    }

    /**
     * 获取用户的报名信息。
     * 该接口用于根据用户ID、主题ID和类型查询用户的报名详情。
     * 使用了DesensitizationData注解，表示返回的数据会进行脱敏处理，以保护用户隐私。
     *
     * @param userId 用户ID，用于查询指定用户的报名信息。
     * @param subjectId 主题ID，用于查询用户报名的具体活动或主题。
     * @param type 报名类型，用于筛选不同类型的报名信息。
     * @return 返回用户的报名信息列表。如果查询成功，返回包含报名信息的列表；否则，返回相应的错误信息。
     */
    @GetMapping("myRegistration")
    @DesensitizationData
    public Object myRegistration(@RequestUser Long userId, @RequestParam Long subjectId,@RequestParam Integer type) {
        // 调用signUpUserService的getMyRegistration方法查询用户的报名信息
        List<RegistrationItem> myRegistration = signUpUserService.getMyRegistration(userId, subjectId, type);
        // 使用ResponseUtil的ok方法封装查询结果并返回
        return ResponseUtil.ok(myRegistration);
    }

    @PostMapping("companyPre/cancel")
    @Operation(summary = "取消单位预报名")
    public Object cancelCompanyPre(@RequestUser Long userId, @RequestParam Long preId) {
        signUpRequestPreService.cancelCompanyPre(preId, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("companyPre/submit")
    @Operation(summary = "提交单位预报名（asAdmin=true 为单位管理员代加）")
    @Idempotent
    public Object submitCompanyPre(@RequestBody @Validated CompanyPreSubmitDto dto,
                                   @RequestParam(name = "wx_user_openid") String openId,
                                   String minaVersion) {
        ZpLogin login = loginService.getByOpenId(dto.getShId(), openId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        return ResponseUtil.ok(signUpRequestPreService.submitCompanyPre(dto, login.getUserId(), login.getMemberId(),
                minaVersion, false));
    }

    @PostMapping("companyPre/update")
    @Operation(summary = "单位管理员修改待报名池预报名")
    public Object updateCompanyPre(@RequestBody @Validated CompanyPreUpdateDto dto,
                                   @RequestParam(name = "wx_user_openid") String openId,
                                   String minaVersion) {
        ZpLogin login = loginService.getByOpenId(dto.getShId(), openId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        signUpRequestPreService.updateCompanyPre(dto, login.getUserId(), login.getMemberId(), minaVersion, false);
        return ResponseUtil.ok();
    }

    @GetMapping("companyPre/pendingPool")
    @Operation(summary = "单位待报名池")
    @DesensitizationData
    public Object companyPrePendingPool(@RequestParam(name = "xh_id") Integer shId,
                                        @RequestParam Long suId,
                                        @RequestParam(required = false) Long companyId,
                                        @RequestUser Long userId) {
        return ResponseUtil.ok(signUpRequestPreService.listPendingPool(shId, suId, companyId, userId));
    }

    @PostMapping("companyPre/reject")
    @Operation(summary = "单位管理员拒绝预报名")
    public Object rejectCompanyPre(@RequestBody @Validated CompanyPreRejectDto dto, @RequestUser Long userId) {
        signUpRequestPreService.rejectCompanyPre(dto, userId);
        return ResponseUtil.ok();
    }

    @PostMapping("companyPre/batchSubmit")
    @Operation(summary = "单位管理员分批提交预报名")
    @Idempotent
    public Object batchSubmitCompanyPre(@RequestBody @Validated CompanyPreBatchSubmitDto dto,
                                        @RequestParam(name = "wx_user_openid") String openId,
                                        String minaVersion) {
        ZpLogin login = loginService.getByOpenId(dto.getShId(), openId);
        if (login == null) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        XhySignUpRequest request = signUpRequestPreService.batchSubmitCompanyPre(dto, login.getUserId(),
                login.getMemberId(), minaVersion, false);
        return ResponseUtil.ok(request);
    }

    @PostMapping("getSingleUserFee")
    @Operation(summary = "获取单个用户当前需要支付的金额以及折扣信息")
    public Object getSingleUserFee(@RequestBody SingleUserSignFeeDto singleUserSignFeeDto,
                                   @RequestParam(name = "wx_user_openid") String openId,
                                   @RequestUser(false) Long userId,
                                   @RequestParam(required = false) String minaVersion) {
        ZpLogin login = loginService.getByOpenId(singleUserSignFeeDto.getShId(), openId);
        // 有认证会话时 OpenID 必须属于该用户；无会话的旧小程序仍沿用原报名入口。
        if (login == null || (userId != null && userId > 0 && !Objects.equals(userId, login.getUserId()))) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        singleUserSignFeeDto.setUserId(login.getUserId());
        singleUserSignFeeDto.setMemberId(login.getMemberId());
        // 旧包须上报 companyPre 才进入估价校验。服务层优先采用明确传入的单位 ID。
        singleUserSignFeeDto.setEstimateLegacyPreCompany(Boolean.TRUE.equals(singleUserSignFeeDto.getCompanyPre())
                && StrUtil.isNotBlank(minaVersion)
                && StrUtil.compareVersion(minaVersion, LAST_MINA_VERSION_WITHOUT_PRE_COMPANY_ID) <= 0);
        SingleUserSignFeeVo singleUserFee = signUpFeeService.getSingleUserFee(singleUserSignFeeDto);
        return ResponseUtil.ok(singleUserFee);
    }

    /**
     * 会员端多人报名批量预览费用，沿用单人算价接口按协会和 openId 解析当前登录会员。
     */
    @PostMapping("getBatchUserFee")
    @Operation(summary = "批量获取多人报名费用")
    public Object getBatchUserFee(@RequestBody @Validated BatchUserSignFeeDto batchUserSignFeeDto,
                                  @RequestParam(name = "wx_user_openid") String openId, @RequestUser(false) Long userId) {
        ZpLogin login = loginService.getByOpenId(batchUserSignFeeDto.getShId(), openId);
        if (login == null || (userId != null && userId > 0 && !Objects.equals(userId, login.getUserId()))) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        return ResponseUtil.ok(signUpFeeService.getBatchUserFee(batchUserSignFeeDto,
                login.getUserId(), login.getMemberId()));
    }

    @PostMapping("signUpCommit")
    @Operation(summary = "提交报名")
    @Idempotent
    public Object signUpCommit(@RequestBody SignUpCommitDto signUpCommit, @RequestParam(name = "wx_user_openid") String openId,
                               @RequestUser(false) Long userId) {
        ZpLogin login = loginService.getByOpenId(signUpCommit.getShId(), openId);
        if (login == null || (userId != null && userId > 0 && !Objects.equals(userId, login.getUserId()))) {
            return ResponseUtil.unauthorized();
        }
        if (login.getUserId() == 0) {
            throw new NeedLoginException();
        }
        XhySignUpRequest request = signUpUserService.signUpCommit(signUpCommit, login.getUserId(), login.getMemberId());
        return ResponseUtil.ok(request);
    }

    @GetMapping("getSignUpFee")
    @Operation(summary = "获取当前requestId对应的报名提交记录应支付的金额")
    public Object getSignUpFee(@RequestParam Long requestId){
        BigDecimal signUpFee = signUpUserService.getSignUpFee(requestId);
        return ResponseUtil.ok(signUpFee);
    }

    @GetMapping("getSignPayTimer")
    @Operation(summary = "获取当前报名支付倒计时")
    public Object getSignPayTimer(@RequestParam Long requestId){
        return ResponseUtil.ok(redisUtil.getExpire(Constants.SIGN_REQUEST + requestId));
    }

    @GetMapping("signUpFeeDetail")
    @Operation(summary = "获取当前requestId对应的报名提交记录应支付的费用列表")
    public Object signUpFeeDetail(@RequestParam Long requestId){
        List<XhySignRequestFee> feeList = signUpUserService.signUpFeeDetail(requestId);
        return ResponseUtil.ok(feeList);
    }

    /**
     * 根据手机号查询用户信息。
     * <p>
     * 本接口提供通过手机号码查询用户信息的功能。需要传入店铺ID和手机号码作为请求参数。
     * 如果手机号码为空或不合法，则返回错误响应，提示用户输入手机号码。
     * 如果手机号码合法，则尝试查询对应手机号码的用户信息，并返回查询结果。
     *
     * @param shId shId
     * @param mobile 用户的手机号码，是查询的关键依据。
     * @return 如果查询成功，则返回包含用户信息的响应；如果手机号码为空，则返回错误响应提示用户输入手机号码。
     */
    @GetMapping("getUserByMobile")
    @ApiDeprecated(version = "4.3")
    public Object getUserInfoByMobile(@RequestParam Integer shId, @RequestParam String mobile) {
        // 检查手机号是否为空，如果为空则返回错误响应
        if (StringUtils.isBlank(mobile)) {
            return ResponseUtil.fail(456, "请输入手机号！");
        }
        // 根据店铺ID和手机号查询用户信息
        XhyUser user = MemberUserService.getOneByMobile(shId, mobile);
        // 返回查询到的用户信息
        return ResponseUtil.ok(user);
    }


    /**
     * 处理用户申请证书的请求。
     *
     * @param shipAddress 用户的收货地址，用于证书的邮寄。
     * @param userId 用户的ID，用于标识申请证书的用户。
     * @return 返回处理结果，如果证书申请需要支付费用，则返回失败信息；否则，提交证书申请并返回成功信息。
     *  */
    @PostMapping("applyCert")
    @Operation(summary = "免费申领证书")
    @Idempotent
    public Object applyCert(@RequestBody ShipAddressCmd shipAddress,@RequestUser Long userId) {
        // 查询用户申请证书所需的费用
        BigDecimal memberCertFee = certService.getMemberCertFee(shipAddress.getMcId());

        // 如果费用不为零，则证书申请需要支付费用，返回失败信息
        if (memberCertFee != null && memberCertFee.compareTo(BigDecimal.ZERO) != 0) {
            return ResponseUtil.fail(456, "证书申领需支付费用！");
        }

        // 提交证书申请
        signUpUserService.applyCert(shipAddress, userId);

        // 证书申请提交成功，返回成功信息
        return ResponseUtil.ok();
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary="修改单个报名表单字段答案")
    @Idempotent
    public Object updateSingleFieldAns(@RequestBody @Validated SingleFieldAnswer fieldAnswer) {
        signUpUserService.updateSingleFieldAns(fieldAnswer, true);
        return ResponseUtil.ok();
    }

    /**
     * 根据订单ID获取报名信息，用于重新报名
     */
    @GetMapping("getSignUpInfoByRequestId")
    @Operation(summary = "根据订单ID获取报名信息，用于重新报名")
    public Object getSignUpInfoByRequestId(@RequestParam Integer shId, @RequestParam Long requestId) {
        SignUpRequestInfoVo requestInfoVo = signUpUserService.getSignUpInfoByRequestId(shId, requestId);
        return ResponseUtil.ok(requestInfoVo);
    }

    @Operation(summary = "验票/环节入场")
    @PostMapping("checkFee")
    public Object checkFee(@RequestParam Long materialId, Long userId) {
        SignUserFeeDto fee = signUpMaterialService.checkFee(materialId, userId);
        return ResponseUtil.ok(fee);
    }

    @Operation(summary = "物料详情")
    @PostMapping("materialDetail")
    public Object materialDetail(@RequestParam Long materialId, Long userId) {
        XhySignUpMaterial material = signUpMaterialService.getMaterialById(materialId, userId);
        return ResponseUtil.ok(material);
    }

    @Operation(summary = "领取物料")
    @PostMapping("receiveMaterial")
    public Object receiveMaterial(Long userId,@RequestParam Long materialId) {
        if (userId == null || userId == 0) {
            return ResponseUtil.fail(-1, "请登录后再领取！");
        }
        signUpMaterialService.receiveMaterial(userId, materialId, 1);
        return ResponseUtil.ok();
    }

    @Operation(summary = "根据报名id和用户id获取物料领取列表")
    @GetMapping("/materialReceives")
    public ApiResult<PageRespVo<MaterialReceiveDto>> materialReceives(@RequestParam Long suId,
                                                                      @RequestUser Long userId,
                                                                      @RequestParam(defaultValue = "1") Integer page,
                                                                      @RequestParam(defaultValue = "10") Integer size) {
        PageRespVo<MaterialReceiveDto> listPageRespVo = signUpMaterialService.materialReceivesById(suId, userId, page, size);
        return ApiResult.ok(listPageRespVo);
    }

    /**
     * 获取是否必选附加费用配置
     */
    @GetMapping("/getAddFeeRequiredConfig")
    public Object getAddFeeRequiredConfig(@RequestParam Long suId) {
        Boolean isRequired = signUpInfoService.getAddFeeRequiredConfig(suId);
        return ResponseUtil.ok(isRequired);
    }

}
