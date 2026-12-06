package com.shy.db.service.impl;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.vo.PractitionerRegistrationVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.bo.PractitionerApplyBo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.dto.PractitionerSearchDto;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.XhyPractitionerRegistration;
import com.shy.db.service.*;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.ActorTypeVo;
import com.shy.db.vo.PractitionerQualificationCertVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description 从业人员门面服务，委托各子领域 Service 实现
 * @createTime 2023年11月30日 12:08:00
 */
@Service
public class PractitionerServiceImpl implements PractitionerService {

    @Autowired
    private PractitionerTypeService practitionerTypeService;
    @Autowired
    private PractitionerListService practitionerListService;
    @Autowired
    private PractitionerImportService practitionerImportService;
    @Autowired
    private PractitionerFormService practitionerFormService;
    @Autowired
    private PractitionerRegistrationService practitionerRegistrationService;
    @Autowired
    private PractitionerDirectoryService practitionerDirectoryService;
    @Autowired
    private PractitionerQueryService practitionerQueryService;

    @Override
    public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType) {
        return practitionerTypeService.getTypeList(shId, subjectType);
    }

    @Override
    public List<ActorTypeResp> getTypeList(Integer shId, Integer subjectType, Integer manageBranchId) {
        return practitionerTypeService.getTypeList(shId, subjectType, manageBranchId);
    }

    @Override
    public Map<String, Object> userList(PractitionerSearchDto practitionerDto) {
        return practitionerListService.userList(practitionerDto);
    }

    @Override
    public void removePractitioner(List<Long> id) {
        practitionerFormService.removePractitioner(id);
    }

    @Override
    public void removePractitioner(List<Long> id, Integer shId) {
        practitionerFormService.removePractitioner(id, shId);
    }

    @Override
    public String exportUserList(PractitionerSearchDto practitionerDto) {
        return practitionerListService.exportUserList(practitionerDto);
    }

    @Override
    public Map<String, Object> companyList(PractitionerSearchDto dto) {
        return practitionerListService.companyList(dto);
    }

    @Override
    public ActorTypeVo getTypeInfo(Long practitionerType) {
        // 类型读取走只读服务：评价侧（PractitionerEvaluationService）也要用，避免其反向依赖本类形成环（#4049）
        return practitionerQueryService.getTypeInfo(practitionerType);
    }

    @Override
    public void batchInsert(List<XhyPractitioner> addList) {
        practitionerFormService.batchInsert(addList);
    }

    @Override
    public void batchUpdate(List<XhyPractitioner> updateList) {
        practitionerFormService.batchUpdate(updateList);
    }

    @Override
    public XhyPractitionerRegistration getExistRegistration(Long practitionerType, Long userId, Long companyId) {
        return practitionerRegistrationService.getExistRegistration(practitionerType, userId, companyId);
    }

    @Override
    public List<FormOption> getRegistrationTypes(Integer shId, Long practitionerType) {
        return practitionerRegistrationService.getRegistrationTypes(shId, practitionerType);
    }


    @Override
    public Boolean showRegistrationNo(Integer shId, Long practitionerType) {
        return practitionerRegistrationService.showRegistrationNo(shId, practitionerType);
    }

    @Override
    public Map<String, Object> getRegistrations(Long companyId, Integer shId, String keyword, Integer page, Integer size) {
        return practitionerRegistrationService.getRegistrations(companyId, shId, keyword, page, size);
    }

    @Override
    public Map<String, Object> getRegistrations(Integer shId, Long practitionerType, Integer registrationType, String keyword, Integer auditStatus, Integer page, Integer size) {
        return practitionerRegistrationService.getRegistrations(shId, practitionerType, registrationType, keyword, auditStatus, page, size);
    }

    @Override
    public String exportRegistrations(Integer shId, Long practitionerType, Integer registrationType, String keyword, Integer auditStatus) {
        return practitionerRegistrationService.exportRegistrations(shId, practitionerType, registrationType, keyword, auditStatus);
    }

    @Override
    public List<PractitionerRegistrationVo> getRegistrationByPractitionerId(Integer shId, Long practitionerId) {
        return practitionerRegistrationService.getRegistrationByPractitionerId(shId, practitionerId);
    }


    @Override
    public void auditRegistration(Long registrationId, Integer auditStatus, String reason) {
        practitionerRegistrationService.auditRegistration(registrationId, auditStatus, reason);
    }

    @Override
    public void auditRegistration(Long registrationId, Integer auditStatus, String reason, Integer shId) {
        practitionerRegistrationService.auditRegistration(registrationId, auditStatus, reason, shId);
    }

    @Override
    public void batchAuditRegistration(List<Long> registrationIds, Integer auditStatus, String reason) {
        practitionerRegistrationService.batchAuditRegistration(registrationIds, auditStatus, reason);
    }

    @Override
    public String exportEvaluationList(Integer shId, Long typeId, Integer auditStatus, String keyword) {
        return practitionerListService.exportEvaluationList(shId, typeId, auditStatus, keyword);
    }

    @Override
    public String getImportTemplate(Integer shId, Long practitionerType, Boolean needRegistration, Boolean isMms) {
        return practitionerImportService.getImportTemplate(shId, practitionerType, needRegistration, isMms);
    }

    @Override
    public Map<String, Object> importPreview(MultipartFile file, Integer shId, Long practitionerType, Boolean needRegistration, Long companyId) throws IOException {
        return practitionerImportService.importPreview(file, shId, practitionerType, needRegistration, companyId);
    }

    @Override
    public Map<String, Object> importPracticingInstitutionData(Integer shId, Long practitionerType, String impKey) {
        return practitionerImportService.importPracticingInstitutionData(shId, practitionerType, impKey);
    }

    @Override
    public List<PractitionerInfo> searchCompanyPractitioner(Integer shId, String companyName) {
        return practitionerFormService.searchCompanyPractitioner(shId, companyName);
    }

    @Override
    public void saveByApply(PractitionerApplyBo applyBo, List<FormFieldBo> answerList) {
        practitionerFormService.saveByApply(applyBo, answerList);
    }

    @Override
    public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId) {
        return practitionerFormService.practitionerDetail(shId, practitionerId);
    }

    @Override
    public CertWithFields permitListWithPractitionerInfo(Integer shId, Integer certId, Long practitionerId) {
        return practitionerFormService.permitListWithPractitionerInfo(shId, certId, practitionerId);
    }

    @Override
    public List<PractitionerQualificationCertVo> listQualificationCerts(Integer shId, Long practitionerId) {
        return practitionerFormService.listQualificationCerts(shId, practitionerId);
    }

    @Override
    public void upsertPractitioner(PractitionerFormDto practitionerFormDto, boolean needAudit) {
        practitionerFormService.upsertPractitioner(practitionerFormDto, needAudit);
    }

    @Override
    public PractitionerFormDto getRegistrationDetail(Long regId) {
        return practitionerRegistrationService.getRegistrationDetail(regId);
    }

    @Override
    public PractitionerFormDto getRegistrationDetailBySubjectIdAndType(Long subjectId, Long practitionerType) {
        return practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(subjectId, practitionerType);
    }

    @Override
    public void saveRegistration(PractitionerFormDto practitionerFormDto, String opUser) {
        practitionerRegistrationService.saveRegistration(practitionerFormDto, opUser);
    }

    @Override
    public void registrationDepart(Long registrationId, Date departTime, Long companyId) {
        practitionerRegistrationService.registrationDepart(registrationId, departTime, companyId);
    }

    @Override
    public void batchCancelRegistration(List<Long> practitionerIds) {
        practitionerRegistrationService.batchCancelRegistration(practitionerIds);
    }

    @Override
    public void batchCancelRegistration(List<Long> practitionerIds, Integer shId) {
        practitionerRegistrationService.batchCancelRegistration(practitionerIds, shId);
    }

    @Override
    public List<SearchFieldVo> getSearchField(Long subjectId) {
        return practitionerDirectoryService.getSearchField(subjectId);
    }

    @Override
    public PractitionerFormDto getPractitionerRegistrationDetail(Integer shId, Long practitionerId) {
        return practitionerFormService.getPractitionerRegistrationDetail(shId, practitionerId);
    }

    @Override
    public PractitionerFormDto getPractitionerCardDetail(Integer shId, Long practitionerId) {
        return practitionerFormService.getPractitionerCardDetail(shId, practitionerId);
    }

    @Override
    public void deleteRegistration(Integer shId, List<Long> registrationId) {
        practitionerRegistrationService.deleteRegistration(shId, registrationId);
    }

    @Override
    public void updateRegistration(PractitionerRegistrationFormDto registration) {
        practitionerRegistrationService.updateRegistration(registration);
    }

    @Override
    public void updateRegistration(PractitionerRegistrationFormDto registration, Integer shId) {
        practitionerRegistrationService.updateRegistration(registration, shId);
    }

    @Override
    public void upsertRegistration(PractitionerRegistrationFormDto registrationFormDto, boolean needAudit, Long userId) {
        practitionerRegistrationService.upsertRegistration(registrationFormDto, needAudit, userId);
    }

    @Override
    public Map<String, Object> getRegistrationsByPractitionerId(Integer shId, Long practitionerId, Integer page, Integer size) {
        return practitionerRegistrationService.getRegistrationsByPractitionerId(shId, practitionerId, page, size);
    }

    @Override
    public void auditPractitioner(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId) {
        practitionerFormService.auditPractitioner(id, auditStatus, reason, currentAdminBranch, shId);
    }

    @Override
    public void auditCompanyRegistration(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId) {
        practitionerRegistrationService.auditCompanyRegistration(id, auditStatus, reason, currentAdminBranch, shId);
    }

    @Override
    public String exportCompanyList(PractitionerSearchDto dto) {
        return practitionerListService.exportCompanyList(dto);
    }


    @Override
    public void updateSingleFieldAns(SingleFieldAnswer singleFieldAnswer) {
        practitionerFormService.updateSingleFieldAns(singleFieldAnswer);
    }

    @Override
    public Map<String, Object> modifyRecords(Integer shId, Long practitionerId, Integer page, Integer size) {
        return practitionerFormService.modifyRecords(shId, practitionerId, page, size);
    }

    @Override
    public Integer countPractitionerRegistration(Integer shId, Integer auditStatus, Integer practitionerType) {
        return practitionerRegistrationService.countPractitionerRegistration(shId, auditStatus, practitionerType);
    }

    @Override
    public List<PractitionerInfo> searchPractitionerByCompany(Integer shId, Double lng, Double lat, Long typeId, String companyName) {
        return practitionerDirectoryService.searchPractitionerByCompany(shId, lng, lat, typeId, companyName);
    }

    @Override
    public String refreshQrCode(Long practitionerId) {
        return practitionerDirectoryService.refreshQrCode(practitionerId);
    }

    @Override
    public String refreshQrCode(Long practitionerId, Integer shId) {
        return practitionerDirectoryService.refreshQrCode(practitionerId, shId);
    }

    @Override
    public Map<String, Object> searchPractitionerByCondition(Integer shId, Long practitionerType, List<SearchFieldVo> conditions, Integer page, Integer size, boolean canAllEmpty) {
        return practitionerDirectoryService.searchPractitionerByCondition(shId, practitionerType, conditions, page, size, canAllEmpty);
    }

    @Override
    public Map<String, Object> searchPractitionerDirectory(Integer shId, Long practitionerType, List<SearchFieldVo> conditions, Integer page, Integer size) {
        return practitionerDirectoryService.searchPractitionerDirectory(shId, practitionerType, conditions, page, size);
    }

    @Override
    public List<SearchFieldVo> getPractitionerDirectorySearchFields(Integer shId, Long practitionerType) {
        return practitionerDirectoryService.getPractitionerDirectorySearchFields(shId, practitionerType);
    }
}
