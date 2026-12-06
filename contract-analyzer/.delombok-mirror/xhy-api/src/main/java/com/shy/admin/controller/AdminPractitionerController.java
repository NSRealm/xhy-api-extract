package com.shy.admin.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.util.ResponseUtil;
import com.shy.common.util.Valid;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.annotation.RequestShId;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.db.dto.PractitionerEquipmentDto;
import com.shy.db.dto.PractitionerSearchDto;
import com.shy.db.entity.XhyPractitionerApply;
import com.shy.db.entity.XhyPractitionerEvaluationLevel;
import com.shy.db.entity.ZpMemberCert;
import com.shy.db.vo.PractitionerQualificationCertVo;
import com.shy.db.service.CertService;
import com.shy.db.service.PractitionerApplyService;
import com.shy.db.service.PractitionerEquipmentService;
import com.shy.db.service.PractitionerEvaluationService;
import com.shy.db.service.PractitionerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 从业人员api
 * @createTime 2023年11月30日 12:06:00
 */
@RestController
@RequestMapping("admin/practitioner")
@Tag(name= "从业人员api")
public class AdminPractitionerController {

    @Autowired
    private PractitionerService practitionerService;
    @Autowired
    private CertService certService;
    @Autowired
    private PractitionerEvaluationService practitionerEvaluationService;
    @Autowired
    private PractitionerEquipmentService practitionerEquipmentService;
    @Autowired
    private PractitionerApplyService practitionerApplyService;

    @PostMapping("userList")
    @Operation(summary = "从业人员列表")
    public Object practitionerList(@RequestBody @Validated PractitionerSearchDto practitionerDto,
                                   @LoginInfo XhyPrincipal principal,
                                   @RequestShId Integer shId) {
        practitionerDto.setShId(shId);
        practitionerDto.setCurrentAdminBranch(principal != null ? principal.getAdminBranch() : null);
        Map<String, Object> userList = practitionerService.userList(practitionerDto);
        return ResponseUtil.ok(userList);
    }

    @PostMapping("exportUserList")
    @Operation(summary = "导出从业人员列表")
    public Object exportUserList(@RequestBody @Validated PractitionerSearchDto practitionerDto,
                                 @LoginInfo XhyPrincipal principal,
                                 @RequestShId Integer shId) {
        practitionerDto.setShId(shId);
        practitionerDto.setCurrentAdminBranch(principal != null ? principal.getAdminBranch() : null);
        return ResponseUtil.ok(practitionerService.exportUserList(practitionerDto));
    }

    @GetMapping("companyList")
    @Operation(summary = "从业机构列表")
    public Object companyList(PractitionerSearchDto dto, @LoginInfo XhyPrincipal principal, @RequestShId Integer shId) {
        dto.setShId(shId);
        dto.setCurrentAdminBranch(principal != null ? principal.getAdminBranch() : null);
        Map<String, Object> companyList = practitionerService.companyList(dto);
        return ResponseUtil.ok(companyList);
    }

    @GetMapping("exportCompanyList")
    @Operation(summary = "导出从业机构列表")
    public Object exportCompanyList(PractitionerSearchDto dto, @LoginInfo XhyPrincipal principal, @RequestShId Integer shId) {
        dto.setShId(shId);
        dto.setCurrentAdminBranch(principal != null ? principal.getAdminBranch() : null);
        return ResponseUtil.ok(practitionerService.exportCompanyList(dto));
    }

    @PostMapping("auditPractitioner")
    @Operation(summary = "从业审核")
    public Object auditPractitioner(@RequestParam Long id, @RequestParam Integer auditStatus, String reason,
                                    @LoginInfo XhyPrincipal principal, @RequestShId Integer shId) {
        practitionerService.auditPractitioner(id, auditStatus, reason,
                principal != null ? principal.getAdminBranch() : null, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("refreshQrCode")
    @Operation(summary = "刷新从业小程序码，如果没有则生成")
    public Object refreshQrCode(@RequestParam Long practitionerId, @RequestShId Integer shId){
        return ResponseUtil.ok(practitionerService.refreshQrCode(practitionerId, shId));
    }

    @GetMapping("practitionerDetail")
    @Operation(summary = "从业详情")
    public Object practitionerDetail(@RequestShId Integer shId, @RequestParam Long practitionerId) {
        PractitionerFormDto practitionerFormDto=  practitionerService.practitionerDetail(shId, practitionerId);
        return ResponseUtil.ok(practitionerFormDto);
    }

    @GetMapping("applyDetail")
    @Operation(summary = "从业流程申请详情")
    public Object applyDetail(@RequestParam Long applyId, @RequestShId Integer shId) {
        XhyPractitionerApply detail = practitionerApplyService.getPractitionerApplyDetailForAudit(applyId, shId);
        return ResponseUtil.ok(detail);
    }

    @GetMapping("modifyRecords")
    @Operation(summary = "从业修改记录")
    public Object modifyRecords(@RequestShId Integer shId, @RequestParam Long practitionerId, @RequestParam Integer page, @RequestParam Integer size) {
        Map<String, Object> modifyLogs = practitionerService.modifyRecords(shId, practitionerId, page, size);
        return ResponseUtil.ok(modifyLogs);
    }

    @PostMapping("upsertPractitioner")
    @Operation(summary = "添加/编辑从业信息")
    public Object updatePractitioner(@RequestBody PractitionerFormDto practitionerFormDto,
                                     @RequestShId Integer shId) {
        practitionerFormDto.setShId(shId);
        practitionerService.upsertPractitioner(practitionerFormDto, false);
        return ResponseUtil.ok();
    }

    @GetMapping("exportEvaluationList")
    @Operation(summary = "从业人员评价导出")
    public Object exportEvaluationList(@RequestShId Integer shId, Long typeId, Integer auditStatus, String keyword) {
        return ResponseUtil.ok(practitionerService.exportEvaluationList(shId, typeId, auditStatus, keyword));
    }

    @PostMapping("removePractitioner")
    @Operation(summary = "移除从业人员")
    public Object removePractitioner(@RequestParam List<Long> id, @RequestShId Integer shId){
        practitionerService.removePractitioner(id, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("batchCancelRegistration")
    @Operation(summary = "批量注销登记")
    public Object batchCancelRegistration(@RequestParam List<Long> practitionerIds, @RequestShId Integer shId){
        practitionerService.batchCancelRegistration(practitionerIds, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getMcByUserIdAndCertId")
    @Operation(summary = "获取用户证书")
    public Object getMcByUserIdAndCertId(@RequestParam Long userId,@RequestParam Integer certId,@RequestShId Integer shId){
        List<ZpMemberCert> memberCertList = certService.getMcByUserIdAndCertId(userId, certId, shId);
        return ResponseUtil.ok(memberCertList);
    }

    @GetMapping("qualificationCerts")
    @Operation(summary = "获取从业主体自动关联的资格证书")
    public Object qualificationCerts(@RequestShId Integer shId, @RequestParam Long practitionerId) {
        List<PractitionerQualificationCertVo> certList = practitionerService.listQualificationCerts(shId, practitionerId);
        return ResponseUtil.ok(certList);
    }

    @GetMapping("certFields")
    @Operation(summary = "获取从业机构证书字段")
    public Object certFields(@RequestShId Integer shId, @RequestParam Integer certId, @RequestParam Long practitionerId) {
        return ResponseUtil.ok(practitionerService.permitListWithPractitionerInfo(shId, certId, practitionerId));
    }

    @GetMapping("registrationTypes")
    @Operation(summary = "执业岗位列表")
    public Object registrationTypes(@RequestShId Integer shId,@RequestParam Long practitionerType){
        List<FormOption> registrationTypes = practitionerService.getRegistrationTypes(shId, practitionerType);
        return ResponseUtil.ok(registrationTypes);
    }

    @GetMapping("registrations")
    @Operation(summary = "登记变更记录")
    public Object registrations(@RequestShId Integer shId, Long practitionerType, Integer registrationType,
                                String keyword, Integer auditStatus,
                                @RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> registrations = practitionerService.getRegistrations(shId, practitionerType, registrationType, keyword, auditStatus, page, size);
        return ResponseUtil.ok(registrations);
    }

    @GetMapping("exportRegistrations")
    @Operation(summary = "导出登记记录")
    public Object exportRegistrations(@RequestShId Integer shId, Long practitionerType, Integer registrationType,
                                String keyword, @RequestParam(defaultValue = "1") Integer auditStatus) {
        return ResponseUtil.ok(practitionerService.exportRegistrations(shId, practitionerType, registrationType, keyword, auditStatus));
    }

    @GetMapping("getRegistrationsByPractitionerId")
    @Operation(summary = "获取执业机构的年审记录/从业人员登记记录")
    public Object getRegistrationsByPractitionerId(@RequestShId Integer shId, @RequestParam Long practitionerId,
                                                   @RequestParam(defaultValue = "1") Integer page,@RequestParam(defaultValue = "10") Integer size){
        Map<String, Object> registrations = practitionerService.getRegistrationsByPractitionerId(shId, practitionerId, page, size);
        return ResponseUtil.ok(registrations);
    }

    @PostMapping("auditCompanyRegistration")
    @Operation(summary = "审核执业机构年审")
    public Object auditCompanyRegistration(@RequestParam Long id, @RequestParam Integer auditStatus, String reason,
                                           @LoginInfo XhyPrincipal principal, @RequestShId Integer shId) {
        practitionerService.auditCompanyRegistration(id, auditStatus, reason,
                principal != null ? principal.getAdminBranch() : null, shId);
        return ResponseUtil.ok();
    }


    @PostMapping("updateRegistration")
    @Operation(summary = "修改登记记录")
    public Object updateRegistration(@RequestBody PractitionerRegistrationFormDto registration, @RequestShId Integer shId){
        practitionerService.updateRegistration(registration, shId);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteRegistration")
    @Operation(summary = "删除登记记录")
    public Object deleteRegistration(@RequestShId Integer shId, @RequestParam List<Long> registrationId){
        practitionerService.deleteRegistration(shId, registrationId);
        return ResponseUtil.ok();
    }

    @GetMapping("levelList")
    @Operation(summary = "从业评价等级列表")
    public Object typeList(@RequestShId Integer shId) {
        List<XhyPractitionerEvaluationLevel> typeList = practitionerEvaluationService.getLevelList(shId);
        return ResponseUtil.ok(typeList);
    }

    @PostMapping("saveLevel")
    @Operation(summary = "保存从业评价等级")
    public Object createLevel(@RequestBody @Validated(Valid.Create.class) XhyPractitionerEvaluationLevel evaluationLevel,
                              @RequestShId Integer shId){
        evaluationLevel.setShId(shId);
        practitionerEvaluationService.saveEvaluationLevel(evaluationLevel);
        return ResponseUtil.ok();
    }

    @PostMapping("deleteLevel")
    @Operation(summary = "删除从业评价等级")
    public Object deleteLevel(@RequestParam Long id, @RequestShId Integer shId){
        practitionerEvaluationService.deleteLevel(id, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("getImportTemplate")
    @Operation(summary="获取从业导入模板")
    public Object getImportTemplate( @RequestShId Integer shId, @RequestParam Long practitionerType,@RequestParam Boolean needRegistration) {
        String fileUrl = practitionerService.getImportTemplate(shId, practitionerType, needRegistration, false);
        return ResponseUtil.ok(fileUrl);
    }

    @PostMapping("importPreview")
    @Operation(summary = "导入从业预检")
    public Object importPreview(@RequestPart MultipartFile file, @RequestShId Integer shId, @RequestParam Boolean needRegistration,
                                @RequestParam Long practitionerType) throws IOException {
        Map<String, Object> map = practitionerService.importPreview(file, shId, practitionerType, needRegistration, null);
        return ResponseUtil.ok(map);
    }

    @PostMapping("import")
    @Operation(summary="导入从业")
    public Object importPracticingInstitutionData( @RequestShId Integer shId, @RequestParam Long practitionerType,
                                                   @RequestParam String impKey) {
        Map<String, Object> map = practitionerService.importPracticingInstitutionData(shId, practitionerType, impKey);
        return ResponseUtil.ok(map);
    }

    @PostMapping("auditRegistration")
    @Operation(summary = "审核登记记录",parameters = {
            @Parameter(name = "auditStatus", description = "1 审核通过 -1 审核拒绝")
    })
    @Idempotent
    public Object auditRegistration(@RequestParam Long registrationId, Integer auditStatus, String reason, @RequestShId Integer shId) {
        practitionerService.auditRegistration(registrationId, auditStatus, reason, shId);
        return ResponseUtil.ok();
    }

    @GetMapping("equipment/list")
    @Operation(summary = "从业机构仪器设备列表")
    public Object equipmentList(@RequestShId Integer shId, @RequestParam Long practitionerId) {
        return ResponseUtil.ok(practitionerEquipmentService.list(shId, practitionerId));
    }

    @PostMapping("equipment/upsert")
    @Operation(summary = "新增/编辑从业机构仪器设备")
    public Object upsertEquipment(@RequestBody @Validated PractitionerEquipmentDto dto,
                                  @RequestShId Integer shId) {
        dto.setShId(shId);
        practitionerEquipmentService.upsert(dto);
        return ResponseUtil.ok();
    }

    @PostMapping("equipment/remove")
    @Operation(summary = "删除从业机构仪器设备")
    public Object removeEquipment(@RequestShId Integer shId, @RequestParam List<Long> ids) {
        practitionerEquipmentService.remove(shId, ids);
        return ResponseUtil.ok();
    }

}
