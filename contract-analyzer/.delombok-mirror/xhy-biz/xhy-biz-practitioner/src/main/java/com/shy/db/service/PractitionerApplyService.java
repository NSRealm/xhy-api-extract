package com.shy.db.service;

import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.practitioner.PractitionerApplyCommitDto;
import com.shy.db.entity.XhyPractitionerApply;

import java.util.List;
import java.util.Map;

public interface PractitionerApplyService {

    void submitRegisterApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerFormDto practitionerFormDto);

    void submitDepartApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerApplyCommitDto dto);

    void submitChangeCompanyApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerApplyCommitDto dto);

    void reSubmitRegisterApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerFormDto practitionerFormDto);

    void reSubmitDepartApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerApplyCommitDto dto);

    void reSubmitChangeCompanyApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerApplyCommitDto dto);

    PractitionerFormDto getCurrentEffectiveRegistrationForApply(Integer shId, Long userId, Long practitionerTypeId);

    /**
     * 个人办理页的从业详情：在登记的从业/登记信息之上，带上「该类型下处理中的申请」。
     * <p>
     * 首次申请时还没有从业记录，原详情接口会返回 null；这里用一个空壳承载类型与处理中状态，
     * 让端侧进页面就能把「申请审核中」显示到按钮上，不必等提交才被后端拦下来。
     *
     * @param shId               租户；为空时尝试从从业记录上取
     * @param userId             申请人
     * @param practitionerTypeId 从业类型
     * @return 从业详情（不为 null）
     */
    PractitionerFormDto getRegisterPageDetail(Integer shId, Long userId, Long practitionerTypeId);

    XhyPractitionerApply getPractitionerApplyDetail(Long applyId, Long userId);

    XhyPractitionerApply getPractitionerApplyDetailForWxAudit(Long applyId, Long userId);

    XhyPractitionerApply getPractitionerApplyDetailForAudit(Long applyId);

    /**
     * 按租户查看从业申请详情。
     */
    XhyPractitionerApply getPractitionerApplyDetailForAudit(Long applyId, Integer shId);

    void finishApply(Long applyId, Integer applyStatus, String reason);

    Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds);

    List<Long> searchApplySubject(Integer shId, String applySubject);

    Long resolveCurrentAuditCompany(Long applyId);

    Long resolveTargetAuditCompany(Long applyId);

    Integer resolveBranchId(Long applyId);

    Integer getProcessTemplateIdByApplyType(Integer shId, Integer applyType, boolean memberApply);
}
