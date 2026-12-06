package com.shy.wx.controller;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestUser;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.practitioner.PractitionerApplyCommitDto;
import com.shy.common.entity.ApiResult;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.PersonVo;
import com.shy.db.dto.PractitionerEquipmentDto;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyPractitionerApply;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.service.FieldSearchService;
import com.shy.db.service.MemberUserService;
import com.shy.db.service.PractitionerApplyService;
import com.shy.common.enums.OpEnum;
import com.shy.db.service.PractitionerEquipmentService;
import com.shy.db.service.PractitionerService;
import com.shy.db.service.PractitionerTypeService;
import com.shy.common.vo.SearchFieldVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 18:04:00
 */
@RestController
@RequestMapping("${minaCp.name}/practitioner")
@Tag(name= "从业人员api-wx")
public class WxPractitionerController {

    private static final String PRACTITIONER_APPLY_UPGRADE_MSG = "从业注册登记已迁移到“我的申请”，请更新后前往“我的申请”提交办理";

    @Autowired
    private PractitionerService practitionerService;
    @Autowired
    private FieldSearchService fieldSearchService;
    @Autowired
    private PractitionerApplyService practitionerApplyService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private PractitionerEquipmentService practitionerEquipmentService;
    // 类型列表直调业务 Service（组装视图与"只登记"过滤都在 PractitionerTypeService，门面不做转发）
    @Autowired
    private PractitionerTypeService practitionerTypeService;

    @GetMapping("typeList")
    @Operation(summary = "从业类型列表")
    public Object typeList(@RequestParam Integer shId,@RequestParam(defaultValue = "1")Integer subjectType){
        // 端侧与 MMS 同口径：只返回"当前要登记"的类型（有未软删配置行）。
        // 这样"不用从业也能建类型"这个新能力不会漏进小程序的类型下拉；前端一行不改、无需发版。
        // （接口的 registrationEnable 取真实值，前端那几处按它过滤的逻辑照旧生效，两层一致；
        //   秘书处 admin/actorType/typeList 仍返回全部类型）
        List<ActorTypeResp> typeList = practitionerTypeService.getClientTypeList(shId, subjectType);
        return ResponseUtil.ok(typeList);
    }

    @GetMapping("registrationTypes")
    @Operation(summary = "登记类别列表")
    public Object registrationTypes(@RequestParam Integer shId, @RequestParam Long practitionerType) {
        List<FormOption> registrationTypes = practitionerService.getRegistrationTypes(shId, practitionerType);
        return ResponseUtil.ok(registrationTypes);
    }

    @GetMapping("getRegistrationNo")
    @Operation(summary = "空接口，兼容3.2.3调用")
    public Object getRegistrationNo() {
        return ResponseUtil.ok();
    }

    @GetMapping("showRegistrationNo")
    @Operation(summary = "是否展示登记编号字段")
    public Object showRegistrationNo(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long practitionerType) {
        Boolean showRegistrationNo = practitionerService.showRegistrationNo(shId, practitionerType);
        return ResponseUtil.ok(showRegistrationNo);
    }

    @GetMapping("registrations")
    @Operation(summary = "从业登记列表，供单位管理员查看")
    public Object getRegistrations(@RequestParam Long companyId, @RequestParam Integer shId, @RequestParam Integer page,
                                   @RequestParam Integer size, @RequestUser Long userId) {
        assertRegistrationListCompanyAdmin(userId, shId, companyId);
        Map<String, Object> registrations = practitionerService.getRegistrations(companyId, shId, null, page, size);
        return ResponseUtil.ok(registrations);
    }

    @GetMapping("registrationDetail")
    @Operation(summary = "从业登记详情，从登记列表进入查看")
    public Object registrationDetail(@RequestParam Long regId){
        PractitionerFormDto registrationDetail = practitionerService.getRegistrationDetail(regId);
        return ResponseUtil.ok(registrationDetail);
    }

    @PostMapping("saveRegistration")
    @Operation(summary = "提交从业登记", parameters = {
            @Parameter(name = "opUser", description = "值有compAdmin/perSelf，提交人，分为个人提交和单位提交，单位提交登记时无需审核")
    })
    @Idempotent
    public Object saveRegistration(@RequestBody PractitionerFormDto practitionerFormDto, @RequestParam(defaultValue = "compAdmin") String opUser,
                                   @RequestUser(false) Long userId) {
        if (OpEnum.PERSON.getCode().equals(opUser)) {
            return ResponseUtil.fail(509, PRACTITIONER_APPLY_UPGRADE_MSG);
        }
        practitionerService.saveRegistration(practitionerFormDto, opUser);
        return ResponseUtil.ok();
    }

    @PostMapping("registrationDepart")
    @Operation(summary = "注销登记")
    @Idempotent
    public Object registrationDepart(@RequestParam Long registrationId, @RequestParam Date departTime, @RequestParam Long companyId,
                                     @RequestParam(defaultValue = "compAdmin") String opUser,
                                     @RequestUser(false) Long userId) {
        if (OpEnum.PERSON.getCode().equals(opUser)) {
            return ResponseUtil.fail(509, PRACTITIONER_APPLY_UPGRADE_MSG);
        }
        practitionerService.registrationDepart(registrationId, departTime, companyId);
        return ResponseUtil.ok();
    }

    @PostMapping("submitRegisterApply")
    @Operation(summary = "个人提交从业注册登记申请")
    @Idempotent
    public Object submitRegisterApply(@RequestBody PractitionerFormDto practitionerFormDto,
                                      @RequestParam(required = false) Long applyId,
                                      @RequestParam(required = false) Long applyTemplateId,
                                      @RequestUser Long userId,
                                      @LoginInfo XhyPrincipal principal) {
        if ((applyId == null || applyId <= 0) && (applyTemplateId == null || applyTemplateId <= 0)) {
            return ResponseUtil.fail(509, PRACTITIONER_APPLY_UPGRADE_MSG);
        }
        if (applyId != null && applyId > 0) {
            practitionerApplyService.reSubmitRegisterApply(applyId, userId, principal, practitionerFormDto);
        } else {
            practitionerApplyService.submitRegisterApply(userId, applyTemplateId, principal, practitionerFormDto);
        }
        return ResponseUtil.ok();
    }

    @PostMapping("submitDepartApply")
    @Operation(summary = "个人提交离职申请")
    @Idempotent
    public Object submitDepartApply(@RequestBody PractitionerApplyCommitDto dto,
                                    @RequestParam(required = false) Long applyId,
                                    @RequestParam(required = false) Long applyTemplateId,
                                    @RequestUser Long userId,
                                    @LoginInfo XhyPrincipal principal) {
        if ((applyId == null || applyId <= 0) && (applyTemplateId == null || applyTemplateId <= 0)) {
            return ResponseUtil.fail(509, PRACTITIONER_APPLY_UPGRADE_MSG);
        }
        if (applyId != null && applyId > 0) {
            practitionerApplyService.reSubmitDepartApply(applyId, userId, principal, dto);
        } else {
            practitionerApplyService.submitDepartApply(userId, applyTemplateId, principal, dto);
        }
        return ResponseUtil.ok();
    }

    @PostMapping("submitChangeCompanyApply")
    @Operation(summary = "个人提交变更执业机构申请")
    @Idempotent
    public Object submitChangeCompanyApply(@RequestBody PractitionerApplyCommitDto dto,
                                           @RequestParam(required = false) Long applyId,
                                           @RequestParam(required = false) Long applyTemplateId,
                                           @RequestUser Long userId,
                                           @LoginInfo XhyPrincipal principal) {
        if ((applyId == null || applyId <= 0) && (applyTemplateId == null || applyTemplateId <= 0)) {
            return ResponseUtil.fail(509, PRACTITIONER_APPLY_UPGRADE_MSG);
        }
        if (applyId != null && applyId > 0) {
            practitionerApplyService.reSubmitChangeCompanyApply(applyId, userId, principal, dto);
        } else {
            practitionerApplyService.submitChangeCompanyApply(userId, applyTemplateId, principal, dto);
        }
        return ResponseUtil.ok();
    }

    @GetMapping("getCurrentEffectiveRegistrationForApply")
    @Operation(summary = "获取个人当前有效登记，用于离职/变更执业机构申请")
    public Object getCurrentEffectiveRegistrationForApply(@RequestParam Integer shId, @RequestParam Long practitionerType,
                                                          @RequestUser Long userId) {
        return ResponseUtil.ok(practitionerApplyService.getCurrentEffectiveRegistrationForApply(shId, userId, practitionerType));
    }

    @GetMapping("getPractitionerApplyDetail")
    @Operation(summary = "个人从业申请详情")
    public Object getPractitionerApplyDetail(@RequestParam Long applyId, @RequestUser Long userId) {
        XhyPractitionerApply detail = practitionerApplyService.getPractitionerApplyDetail(applyId, userId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("applyDetail")
    @Operation(summary = "小程序从业流程申请详情")
    public Object applyDetail(@RequestParam Long applyId, @RequestUser Long userId) {
        XhyPractitionerApply detail = practitionerApplyService.getPractitionerApplyDetailForWxAudit(applyId, userId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("auditRegistration")
    @Operation(summary = "审核登记记录",parameters = {
            @Parameter(name = "auditStatus", description = "1 审核通过 -1 审核拒绝")
    })
    @Idempotent
    public Object auditRegistration(@RequestParam Long registrationId, Integer auditStatus,String reason) {
        practitionerService.auditRegistration(registrationId, auditStatus, reason);
        return ResponseUtil.ok();
    }

    @GetMapping("conditions")
    @Operation(summary = "获取已配置的搜索条件")
    public Object conditions(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long practitionerType) {
        List<FieldSearchConditionBo> conditions = fieldSearchService.getConditions(shId, practitionerType, SubjectEnum.PRACTITIONER_USER.getSubjectType());
        return ResponseUtil.ok(conditions);
    }

    @GetMapping("directorySearchFields")
    @Operation(summary = "从业名录-对外搜索字段配置（来自\"名片名录设置-名录设置\"location=4）",
            parameters = {@Parameter(name = "subjectType", description = "兼容保留参数，不影响字段来源")})
    public Object directorySearchFields(@RequestParam(name = "xh_id") Integer shId,
                                        @RequestParam Long practitionerType) {
        List<SearchFieldVo> fields = practitionerService.getPractitionerDirectorySearchFields(shId, practitionerType);
        return ResponseUtil.ok(fields);
    }

    @PostMapping("directoryList")
    @Operation(summary = "从业名录-列表查询（location=4 输出 formAnswers，支持空条件）")
    public Object directoryList(@RequestBody(required = false) List<SearchFieldVo> conditions,
                                @RequestParam Long practitionerType,
                                @RequestParam(defaultValue = "1") Integer page,
                                @RequestParam(defaultValue = "10") Integer size,
                                @RequestParam(name = "xh_id") Integer shId) {
        return ResponseUtil.ok(practitionerService.searchPractitionerDirectory(shId, practitionerType, conditions, page, size));
    }

    @GetMapping("directoryDetail")
    @Operation(summary = "从业名录-名片详情（字段按\"名片名录设置-名片详情\"location=3 过滤）")
    public Object directoryDetail(@RequestParam(name = "xh_id") Integer shId, @RequestParam Long practitionerId) {
        PractitionerFormDto detail = practitionerService.getPractitionerCardDetail(shId, practitionerId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("searchByCondition")
    @Operation(summary = "从业人员动态条件查询")
    @Idempotent
    public Object searchByCondition(@RequestBody List<SearchFieldVo> conditions, @RequestParam Long practitionerType, @RequestParam Integer page,
                                    @RequestParam Integer size, @RequestParam(name = "xh_id") Integer shId){
        return ResponseUtil.ok(practitionerService.searchPractitionerByCondition(shId, practitionerType, conditions, page, size, false));
    }

    @GetMapping("searchResultDetail")
    @Operation(summary = "某条搜索结果详情")
    public Object searchResultDetail(@RequestParam Long practitionerId, @RequestParam(name = "xh_id") Integer shId){
        return ResponseUtil.ok(practitionerService.getPractitionerRegistrationDetail(shId, practitionerId));
    }

    @GetMapping("getRegistrationByPractitionerId")
    @Operation(summary = "查询从业人员的登记记录")
    public Object getRegistrationByPractitionerId(@RequestParam Integer shId, @RequestParam Long practitionerId){
        return ResponseUtil.ok(practitionerService.getRegistrationByPractitionerId(shId, practitionerId));
    }


    @GetMapping("getRegistrationByUserId")
    @Operation(summary = "从业登记详情（含处理中申请状态），个人注册登记时调用")
    public Object getRegistrationByUserId(@RequestUser Long userId, @RequestParam Long practitionerType,
                                          @RequestParam(required = false) Integer shId) {
        // 顺带下发"该类型下处理中的申请"，端侧进页面即可把按钮显示为「申请审核中」
        PractitionerFormDto registrationDetail =
                practitionerApplyService.getRegisterPageDetail(shId, userId, practitionerType);
        return ResponseUtil.ok(registrationDetail);
    }

    @GetMapping("searchCompanyPractitioner")
    @Operation(summary = "从业机构查询")
    public Object searchCompanyPractitioner(@RequestParam String companyName,@RequestParam Integer shId){
        List<PractitionerInfo> practitionerInfos = practitionerService.searchCompanyPractitioner(shId, companyName);
        return ResponseUtil.ok(practitionerInfos);
    }

    @GetMapping("nearestCompanyPractitioner")
    @Operation(summary = "查找附近的从业机构")
    public ApiResult<List<PractitionerInfo>> nearestCompanyPractitioner(@RequestParam Integer shId, @RequestParam Double lng, @RequestParam Double lat, Long typeId) {
        return ApiResult.ok(practitionerService.searchPractitionerByCompany(shId, lng, lat, typeId, null));
    }

    @GetMapping("companyPractitionerListForMap")
    @Operation(summary = "获取从业机构列表 (地图用)")
    public ApiResult<List<PractitionerInfo>> companyPractitionerListForMap(@RequestParam Integer shId, Long typeId, String companyName) {
        return ApiResult.ok(practitionerService.searchPractitionerByCompany(shId, null, null, typeId, companyName));
    }

    private void assertRegistrationListCompanyAdmin(Long userId, Integer shId, Long companyId) {
        XhyCompany adminCompany = memberUserService.checkIsCompanyAdmin(userId, shId, companyId);
        if (adminCompany == null || !Objects.equals(adminCompany.getShId(), shId)
                || !Objects.equals(adminCompany.getId(), companyId)) {
            throw new ValidateException("无权限操作该单位");
        }
    }

    private void assertCompanyAdmin(Long userId, Integer shId, Long companyId) {
        XhyCompany adminCompany = memberUserService.checkIsCompanyAdmin(userId);
        if (adminCompany == null || !Objects.equals(adminCompany.getShId(), shId)
                || !Objects.equals(adminCompany.getId(), companyId)) {
            throw new ValidateException("无权限操作该单位");
        }
    }

    @GetMapping("getRegistrationByCompanyId")
    @Operation(summary = "从业机构注册详情")
    public Object getRegistrationByCompanyId(@RequestParam Long companyId, @RequestParam Long practitionerType,
                                             @RequestParam Integer shId, @RequestUser Long userId) {
        assertCompanyAdmin(userId, shId, companyId);
        PractitionerFormDto practitionerInfo = practitionerService.getRegistrationDetailBySubjectIdAndType(companyId, practitionerType);
        return ResponseUtil.ok(practitionerInfo);
    }

    @PostMapping("upsertPractitioner")
    @Operation(summary = "添加/编辑从业机构信息（需审核）")
    @Idempotent
    public Object upsertPractitioner(@RequestBody PractitionerFormDto practitionerFormDto, @RequestUser Long userId) {
        Long companyId = practitionerFormDto.getCompanyId() != null
                ? practitionerFormDto.getCompanyId() : practitionerFormDto.getSubjectId();
        assertCompanyAdmin(userId, practitionerFormDto.getShId(), companyId);
        practitionerService.upsertPractitioner(practitionerFormDto, true);
        return ResponseUtil.ok();
    }

    @GetMapping("equipment/list")
    @Operation(summary = "从业机构仪器设备列表")
    public Object equipmentList(@RequestParam Integer shId, @RequestParam Long practitionerId,
                                @RequestParam Long companyId, @RequestUser Long userId) {
        assertCompanyAdmin(userId, shId, companyId);
        return ResponseUtil.ok(practitionerEquipmentService.list(shId, practitionerId));
    }

    @PostMapping("equipment/upsert")
    @Operation(summary = "新增/编辑从业机构仪器设备")
    public Object upsertEquipment(@RequestBody @Validated PractitionerEquipmentDto dto,
                                  @RequestParam Long companyId, @RequestUser Long userId) {
        assertCompanyAdmin(userId, dto.getShId(), companyId);
        practitionerEquipmentService.upsert(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("equipment/remove")
    @Operation(summary = "删除从业机构仪器设备")
    public Object removeEquipment(@RequestParam Integer shId, @RequestParam List<Long> ids,
                                  @RequestParam Long companyId, @RequestUser Long userId) {
        assertCompanyAdmin(userId, shId, companyId);
        practitionerEquipmentService.remove(shId, ids);
        return ResponseUtil.ok();
    }

    /**
     *  -------------弃用接口----------------------------------
     */

    @GetMapping("searchPractitioner")
    @Operation(summary = "从业人员查询")
    public Object searchPractitioner(@RequestParam Integer shId, String userName, String registrationNo, String companyName, String idCard){
        return ResponseUtil.levelUp();
    }

    @GetMapping("fieldList")
    @Operation(summary = "从业字段列表")
    @ApiDeprecated(version = "3.1.1")
    public Object fieldList(@RequestParam Integer shId, @RequestParam Long typeId, @RequestParam(defaultValue = "7") Integer fieldType) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getPersonDetail")
    @Operation(summary = "获取个人详情-包含从业信息和专家信息")
    @ApiDeprecated(version = "3.1.1")
    public Object getPersonDetail(@RequestParam Long userId) {
        return ResponseUtil.levelUp();
    }

    @PostMapping("updatePersonInfo")
    @Operation(summary = "添加或修改个人信息-包含从业信息和专家信息")
    @ApiDeprecated(version = "3.1.1")
    public Object updatePersonInfo(@RequestBody PersonVo user, @RequestParam(defaultValue = "compAdmin") String op) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("userPractitioners")
    @Operation(summary = "获取用户的从业信息")
    public Object userPractitioners(@RequestParam Integer shId,@RequestParam Long userId){
        return ResponseUtil.ok();
    }

    @GetMapping("companyPractitioners")
    @Operation(summary = "获取单位的从业信息")
    public Object companyPractitioners(@RequestParam Integer shId,@RequestParam Long companyId){
        return ResponseUtil.ok();
    }

    @PostMapping("updateCompanyInfo")
    @Operation(summary = "添加或修改从业机构信息")
    public Object updateCompanyInfo(@RequestBody List<PractitionerInfo> practitionerInfos, @RequestParam Long companyId, @RequestParam Integer shId) {
        return ResponseUtil.levelUp();
    }

    @GetMapping("getCompanyDetail")
    @Operation(summary = "获取单位从业机构信息")
    public Object getCompanyDetail(@RequestParam Long companyId, @RequestParam Integer shId) {
        return ResponseUtil.ok();
    }

    @GetMapping("getUserInfoByIdCard")
    @Operation(summary = "根据身份证获取用户详情")
    @ApiDeprecated(version = "3.1.1")
    public Object getUserInfoByIdCard(@RequestParam Long practitionerType,@RequestParam Integer shId,@RequestParam String idCard){
        return ResponseUtil.levelUp();
    }

    @GetMapping("getExistRegistration")
    @Operation(summary = "获取用户未注销的登记信息")
    @ApiDeprecated(version = "3.0.3")
    public Object getExistRegistration(@RequestParam Long practitionerType,@RequestParam Long userId,@RequestParam Long companyId){
        return ResponseUtil.levelUp();
    }


}
