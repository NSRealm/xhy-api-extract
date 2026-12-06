package com.shy.db.service;

import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.db.bo.PractitionerApplyBo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.vo.PractitionerQualificationCertVo;
import com.shy.db.vo.ActorTypeVo;

import java.util.List;
import java.util.Map;

public interface PractitionerFormService {

    Map<Long, XhyPractitioner> getPractitionerInfoBySubjectIds(List<Long> subjectIds, Long practitionerType);

    void batchInsert(List<XhyPractitioner> addList);

    void batchUpdate(List<XhyPractitioner> updateList);

    void removePractitioner(List<Long> id);

    /**
     * 按租户移除从业人员，避免批量 id 跨租户删除。
     */
    void removePractitioner(List<Long> id, Integer shId);

    void saveByApply(PractitionerApplyBo applyBo, List<FormFieldBo> answerList);

    PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId);

    PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId, boolean includePendingAnswers);

    CertWithFields permitListWithPractitionerInfo(Integer shId, Integer certId, Long practitionerId);

    List<PractitionerQualificationCertVo> listQualificationCerts(Integer shId, Long practitionerId);

    void upsertPractitioner(PractitionerFormDto practitionerFormDto, boolean needAudit);

    List<XhyPractitioner> getPractitionerFormInfos(ActorTypeVo type, List<Long> practitionerIds);

    List<XhyPractitioner> getApprovedPractitionerFormInfos(ActorTypeVo type, List<Long> practitionerIds);

    List<PractitionerFormDto> buildPractitionerFormData(List<XhyPractitioner> practitionerList, ActorTypeVo type);

    List<PractitionerFormDto> buildPractitionerFormData(List<XhyPractitioner> practitionerList, ActorTypeVo type, Integer location);

    PractitionerFormDto getPractitionerCardDetail(Integer shId, Long practitionerId);

    PractitionerFormDto getPractitionerRegistrationDetail(Integer shId, Long practitionerId);

    List<XhyPractitioner> getPractitionerInfoByIds(List<Long> practitionerIds);

    List<XhyPractitioner> findPractitionerByIds(List<Long> practitionerIds);

    void auditPractitioner(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId);

    void updateSingleFieldAns(SingleFieldAnswer singleFieldAnswer);

    Map<String, Object> modifyRecords(Integer shId, Long practitionerId, Integer page, Integer size);

    List<PractitionerInfo> searchCompanyPractitioner(Integer shId, String companyName);
}
