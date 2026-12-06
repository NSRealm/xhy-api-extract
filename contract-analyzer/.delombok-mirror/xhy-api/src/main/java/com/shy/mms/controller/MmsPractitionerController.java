package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.OpEnum;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.PractitionerEquipmentDto;
import com.shy.db.entity.XhyPractitionerApply;
import com.shy.db.entity.XhyPractitionerRegistration;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.service.PractitionerApplyService;
import com.shy.db.service.CertService;
import com.shy.db.service.PractitionerEquipmentService;
import com.shy.db.service.PractitionerService;
import com.shy.db.service.PractitionerTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;


/**
 * @author lxl
 * @Description
 * @createTime 2023年11月30日 18:04:00
 */
@RestController
@RequestMapping("mms/practitioner")
@Tag(name= "从业人员api-mms")
public class MmsPractitionerController {

    @Autowired
    private PractitionerService practitionerService;
    @Autowired
    private CertService certService;
    @Autowired
    private PractitionerApplyService practitionerApplyService;
    @Autowired
    private PractitionerEquipmentService practitionerEquipmentService;
    // 类型列表直调业务 Service（组装视图与"只登记"过滤都在 PractitionerTypeService，门面不做转发）
    @Autowired
    private PractitionerTypeService practitionerTypeService;

    @GetMapping("typeList")
    @Operation(summary = "从业类型列表, type 1人员 2单位")
    public Object typeList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer subjectType) {
        // 与小程序同口径：只返回"当前要登记"的类型（有未软删配置行），
        // 避免"不用从业也能建类型"这个新能力漏进 MMS 的类型下拉。
        // （接口的 registrationEnable 取真实值，MMS 前端那 3 处按它过滤的逻辑照旧生效，两层一致。）
        List<ActorTypeResp> typeList = practitionerTypeService.getClientTypeList(shId, subjectType);
        return ResponseUtil.ok(typeList);
    }

    @GetMapping("getMcByUserIdAndCertId")
    @Operation(summary = "获取用户证书")
    public Object getMcByUserIdAndCertId(@RequestParam Long userId,@RequestParam Integer certId){
        List<ZpMemberCert> memberCertList = certService.getMcByUserIdAndCertId(userId, certId);
        return ResponseUtil.ok(memberCertList);
    }

    @GetMapping("getExistRegistration")
    @Operation(summary = "获取用户未注销的登记信息")
    public Object getExistRegistration(@RequestParam Long practitionerType,@RequestParam Long userId,@RequestParam Long companyId){
        XhyPractitionerRegistration existRegistration = practitionerService.getExistRegistration(practitionerType, userId, companyId);
        return ResponseUtil.ok(existRegistration);
    }

    @GetMapping("registrationTypes")
    @Operation(summary = "登记类别列表")
    public Object registrationTypes(@RequestParam Integer shId,@RequestParam Long practitionerType){
        List<FormOption> registrationTypes = practitionerService.getRegistrationTypes(shId, practitionerType);
        return ResponseUtil.ok(registrationTypes);
    }

    @GetMapping("showRegistrationNo")
    @Operation(summary = "是否展示登记编号字段")
    public Object showRegistrationNo(@RequestParam Integer shId, @RequestParam Long practitionerType) {
        Boolean showRegistrationNo = practitionerService.showRegistrationNo(shId, practitionerType);
        return ResponseUtil.ok(showRegistrationNo);
    }

    @GetMapping("registrations")
    @Operation(summary = "从业登记列表")
    public Object getRegistrations(@RequestParam Long companyId, String keyword, @RequestParam Integer shId,
                                   @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> registrations = practitionerService.getRegistrations(companyId, shId, keyword, page, size);
        return ResponseUtil.ok(registrations);
    }

    @PostMapping("updateSingleFieldAns")
    @Operation(summary = "编辑单个字段答案")
    public Object updateSingleFieldAns(@RequestBody SingleFieldAnswer singleFieldAnswer){
        practitionerService.updateSingleFieldAns(singleFieldAnswer);
        return ResponseUtil.ok();
    }


    @PostMapping("saveRegistration")
    @Operation(summary = "保存从业登记")
    @Idempotent
    public Object saveRegistration(@RequestBody PractitionerFormDto practitionerFormDto){
        practitionerService.saveRegistration(practitionerFormDto, OpEnum.COMPANY_ADMIN.getCode());
        return ResponseUtil.ok();
    }

    @PostMapping("registrationDepart")
    @Operation(summary = "注销登记")
    public Object registrationDepart(@RequestParam Long registrationId, @RequestParam Date departTime, @RequestParam Long companyId) {
        practitionerService.registrationDepart(registrationId, departTime, companyId);
        return ResponseUtil.ok();
    }

    @GetMapping("registrationDetail")
    @Operation(summary = "从业登记详情")
    public Object registrationDetail(@RequestParam Long registrationId){
        PractitionerFormDto registrationDetail = practitionerService.getRegistrationDetail(registrationId);
        return ResponseUtil.ok(registrationDetail);
    }

    @GetMapping("applyDetail")
    @Operation(summary = "从业流程申请详情")
    public Object applyDetail(@RequestParam Long applyId) {
        XhyPractitionerApply detail = practitionerApplyService.getPractitionerApplyDetailForAudit(applyId);
        return ResponseUtil.ok(detail);
    }

    @PostMapping("auditRegistration")
    @Operation(summary = "审核登记记录",parameters = {
            @Parameter(name = "auditStatus", description = "1 审核通过 -1 审核拒绝")
    })
    public Object auditRegistration(@RequestParam Long registrationId, Integer auditStatus,String reason) {
        practitionerService.auditRegistration(registrationId, auditStatus, reason);
        return ResponseUtil.ok();
    }

    @PostMapping("batchAuditRegistration")
    @Operation(summary = "批量审核登记记录",parameters = {
            @Parameter(name = "auditStatus", description = "1 审核通过 -1 审核拒绝")
    })
    public Object batchAuditRegistration(@RequestParam(name = "registrationIds") List<Long> registrationIds,
                                         Integer auditStatus, String reason) {
        practitionerService.batchAuditRegistration(registrationIds, auditStatus, reason);
        return ResponseUtil.ok();
    }

    @GetMapping("getPracticingRegistrationExcel")
    @Operation(summary="获取执业登记导入模板")
    public Object getPracticingRegistrationExcel( @RequestParam Integer shId,
                                                  @RequestParam Long practitionerType) {
        String fileUrl = practitionerService.getImportTemplate(shId, practitionerType, true, true);
        return ResponseUtil.ok(fileUrl);
    }

    @PostMapping("importPracticingRegistrationPreview")
    @Operation(summary="导入执业登记预检")
    public Object importPracticingRegistrationPreview(@RequestPart MultipartFile file, @RequestParam Integer shId,
                                                       @RequestParam Long practitionerType, @RequestParam Long companyId) throws IOException {
        Map<String, Object> map = practitionerService.importPreview(file, shId, practitionerType, true, companyId);
        return ResponseUtil.ok(map);
    }

    @PostMapping("importPracticingRegistrationData")
    @Operation(summary="导入执业登记")
    @Idempotent(ttlSeconds = 600)
    public Object importPracticingRegistrationData( @RequestParam Integer shId,
                                                    @RequestParam Long practitionerType,
                                                    @RequestParam String impKey) {
        Map<String, Object> map = practitionerService.importPracticingInstitutionData(shId, practitionerType, impKey);
        return ResponseUtil.ok(map);
    }

    @GetMapping("getRegistrationByCompanyId")
    @Operation(summary = "执业机构详情，单位注册时调用")
    public Object getRegistrationByCompanyId(@RequestParam Long companyId,@RequestParam Long practitionerType){
        PractitionerFormDto practitionerInfo = practitionerService.getRegistrationDetailBySubjectIdAndType(companyId, practitionerType);
        return ResponseUtil.ok(practitionerInfo);
    }

    @GetMapping("getRegistrationsByPractitionerId")
    @Operation(summary = "获取执业机构的年审记录")
    public Object getRegistrationsByPractitionerId(@RequestParam Integer shId, @RequestParam Long practitionerId,
                                                   @RequestParam(defaultValue = "1") Integer page,@RequestParam(defaultValue = "10") Integer size){
        Map<String, Object> registrations = practitionerService.getRegistrationsByPractitionerId(shId, practitionerId, page, size);
        return ResponseUtil.ok(registrations);
    }

    @PostMapping("upsertPractitioner")
    @Operation(summary = "添加/编辑执业机构信息")
    @Idempotent
    public Object updatePractitioner(@RequestBody PractitionerFormDto practitionerFormDto) {
        practitionerService.upsertPractitioner(practitionerFormDto, true);
        return ResponseUtil.ok();
    }

    @PostMapping("upsertRegistration")
    @Operation(summary = "添加/编辑年审信息")
    @Idempotent
    public Object upsertRegistration(@RequestBody @Validated PractitionerRegistrationFormDto registrationFormDto, @RequestUser Long userId) {
        practitionerService.upsertRegistration(registrationFormDto, true, userId);
        return ResponseUtil.ok();
    }

    @GetMapping("equipment/list")
    @Operation(summary = "从业机构仪器设备列表")
    public Object equipmentList(@RequestParam Integer shId, @RequestParam Long practitionerId) {
        return ResponseUtil.ok(practitionerEquipmentService.list(shId, practitionerId));
    }

    @PostMapping("equipment/upsert")
    @Operation(summary = "新增/编辑从业机构仪器设备")
    public Object upsertEquipment(@RequestBody @Validated PractitionerEquipmentDto dto) {
        practitionerEquipmentService.upsert(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("equipment/remove")
    @Operation(summary = "删除从业机构仪器设备")
    public Object removeEquipment(@RequestParam Integer shId, @RequestParam List<Long> ids) {
        practitionerEquipmentService.remove(shId, ids);
        return ResponseUtil.ok();
    }

}
