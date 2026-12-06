package com.shy.db.service;

import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.vo.PractitionerRegistrationVo;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.XhyPractitionerRegistration;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface PractitionerRegistrationService {

    XhyPractitionerRegistration getExistRegistration(Long practitionerType, Long userId, Long companyId);

    List<FormOption> getRegistrationTypes(Integer shId, Long practitionerType);

    String incRegistrationNo(Integer shId, Long practitionerType);

    Boolean showRegistrationNo(Integer shId, Long practitionerType);

    Map<String, Object> getRegistrations(Long companyId, Integer shId, String keyword, Integer page, Integer size);

    Map<String, Object> getRegistrations(Integer shId, Long practitionerType, Integer registrationType,
                                         String keyword, Integer auditStatus, Integer page, Integer size);

    String exportRegistrations(Integer shId, Long practitionerType, Integer registrationType, String keyword, Integer auditStatus);

    List<PractitionerRegistrationVo> getRegistrationByPractitionerId(Integer shId, Long practitionerId);

    List<XhyPractitionerRegistration> findByRegistrationNo(Integer shId, String registrationNo);

    void auditRegistration(Long registrationId, Integer auditStatus, String reason);

    /**
     * 按租户审核登记记录，校验登记所属从业人员。
     */
    void auditRegistration(Long registrationId, Integer auditStatus, String reason, Integer shId);

    List<XhyPractitionerRegistration> findRegistrationByIds(List<Long> registrationIds);

    void batchAuditRegistration(List<Long> registrationIds, Integer auditStatus, String reason);

    void batchCancelRegistration(List<Long> practitionerIds);

    /**
     * 按租户批量注销登记，过滤其他租户从业人员。
     */
    void batchCancelRegistration(List<Long> practitionerIds, Integer shId);

    PractitionerFormDto getRegistrationDetail(Long regId);

    PractitionerFormDto getRegistrationDetailBySubjectIdAndType(Long subjectId, Long practitionerType);

    void saveRegistration(PractitionerFormDto practitionerFormDto, String opUser);

    void registrationDepart(Long registrationId, Date departTime, Long companyId);

    List<XhyPractitionerRegistration> getRegistrationByIds(List<Long> regIds);

    void deleteRegistration(Integer shId, List<Long> registrationId);

    void updateRegistration(PractitionerRegistrationFormDto registration);

    /**
     * 按租户修改登记记录，校验登记所属从业人员。
     */
    void updateRegistration(PractitionerRegistrationFormDto registration, Integer shId);

    void upsertRegistration(PractitionerRegistrationFormDto registrationFormDto, boolean needAudit, Long userId);

    Map<String, Object> getRegistrationsByPractitionerId(Integer shId, Long practitionerId, Integer page, Integer size);

    void auditCompanyRegistration(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId);

    Integer countPractitionerRegistration(Integer shId, Integer auditStatus, Integer practitionerType);

    XhyPractitionerRegistration getEffectiveRegistration(Long practitionerId);

    XhyPractitionerRegistration saveApprovedRegistration(PractitionerFormDto practitionerFormDto);

    XhyPractitionerRegistration updateApprovedRegistration(PractitionerFormDto practitionerFormDto, Long registrationId);
}    
