package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.date.DateUtil;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.dto.bizForm.PendingPractitionerApplyBo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.dto.practitioner.PractitionerApplyCommitDto;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.process.enums.ProcessStatusEnum;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.XhyPractitionerApplyMapper;
import com.shy.db.dao.XhyProcessCcMapper;
import com.shy.db.dao.XhyApplyTemplateMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyApplyTemplate;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessCc;
import com.shy.db.entity.XhyPractitionerApply;
import com.shy.db.entity.XhyPractitionerRegistration;
import com.shy.db.entity.XhyProcessNode;
import com.shy.db.entity.XhyUser;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.PractitionerApplyService;
import com.shy.db.service.PractitionerFormService;
import com.shy.db.service.PractitionerRegistrationService;
import com.shy.db.service.PractitionerTypeService;
import com.shy.db.service.ApplyTemplateService;
import com.shy.db.service.FormService;
import com.shy.db.service.ProcessService;
import com.shy.db.service.ProcessTemplateService;
import com.shy.db.service.UserService;
import com.shy.db.service.UserWriteService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.REGISTRATION_TIME;

@Service
public class PractitionerApplyServiceImpl implements PractitionerApplyService {

    private static final int APPLY_TYPE_REGISTER = 1;
    private static final int APPLY_TYPE_DEPART = 2;
    private static final int APPLY_TYPE_CHANGE_COMPANY = 3;

    @Resource
    private XhyPractitionerApplyMapper practitionerApplyMapper;
    @Resource
    private XhyApplyTemplateMapper applyTemplateMapper;
    @Resource
    private XhyProcessCcMapper processCcMapper;
    @Resource
    private ApplyTemplateService applyTemplateService;
    @Resource
    private PractitionerTypeService practitionerTypeService;
    @Resource
    private PractitionerFormService practitionerFormService;
    @Resource
    private PractitionerRegistrationService practitionerRegistrationService;
    @Resource
    private FormService formService;
    @Resource
    private ProcessTemplateService processTemplateService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private ProcessService processService;
    @Resource
    private CompanyService companyService;
    @Resource
    private UserService userService;
    @Resource
    private UserWriteService userWriteService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitRegisterApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerFormDto practitionerFormDto) {
        AssertUtils.error(userId == null || userId <= 0, "申请人不能为空！");
        AssertUtils.error(practitionerFormDto == null, "从业信息不能为空！");
        ActorTypeVo typeInfo = getTypeInfo(practitionerFormDto.getTypeId());
        XhyApplyTemplate applyTemplate = validateApplyTemplate(typeInfo.getShId(), applyTemplateId, principal, ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY);

        PractitionerRegistrationFormDto registration = practitionerFormDto.getRegistration();
        // 从业类型必须开启登记：未开启登记的类型不作为从业类型，不允许再产生从业记录
        AssertUtils.error(!isRegistrationEnabled(typeInfo), "该从业类型未开启登记，暂不能办理从业登记！");
        AssertUtils.error(registration == null, "登记信息不能为空！");
        AssertUtils.error(practitionerFormDto.getCompanyId() == null, "执业机构不能为空！");
        practitionerFormDto.setSubjectId(userId);

        if (isRegistrationEnabled(typeInfo)) {
            PractitionerFormDto current = practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(userId, typeInfo.getId());
            if (current != null && current.getRegistration() != null && Boolean.TRUE.equals(current.getRegistration().getStatus())
                    && Objects.equals(current.getRegistration().getAuditStatus(), 1)) {
                throw new ValidateException("提交失败，已存在有效登记记录！");
            }
        }
        validateNoPendingApply(typeInfo.getShId(), userId, APPLY_TYPE_REGISTER);

        Integer processTemplateId = resolveApplyTemplateProcessTemplateId(applyTemplate);
        XhyPractitionerApply apply = buildApply(typeInfo, userId, practitionerFormDto, APPLY_TYPE_REGISTER, processTemplateId);
        saveApply(apply);
        saveApplyAnswers(apply, typeInfo, practitionerFormDto);
        if (processTemplateId == null || processTemplateId == 0) {
            finishApply(apply.getId(), 1, "免审直接生效");
            return;
        }
        startProcess(apply, ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY, apply.getTargetCompanyId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitDepartApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerApplyCommitDto dto) {
        submitExistingRegistrationApply(userId, applyTemplateId, principal, dto, APPLY_TYPE_DEPART);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitChangeCompanyApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerApplyCommitDto dto) {
        submitExistingRegistrationApply(userId, applyTemplateId, principal, dto, APPLY_TYPE_CHANGE_COMPANY);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reSubmitRegisterApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerFormDto practitionerFormDto) {
        AssertUtils.error(applyId == null || applyId <= 0, "申请记录不能为空！");
        AssertUtils.error(userId == null || userId <= 0, "申请人不能为空！");
        AssertUtils.error(practitionerFormDto == null, "从业信息不能为空！");

        XhyPractitionerApply apply = getPendingApplyForResubmit(applyId, userId, APPLY_TYPE_REGISTER);
        ActorTypeVo typeInfo = getTypeInfo(practitionerFormDto.getTypeId());
        AssertUtils.error(!Objects.equals(apply.getPractitionerTypeId(), typeInfo.getId()), "从业类型已变更，请返回后重新发起！");
        validateResubmitTemplate(typeInfo.getShId(), apply.getProcessTemplateId(), principal, ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY);

        PractitionerRegistrationFormDto registration = practitionerFormDto.getRegistration();
        // 从业类型必须开启登记：未开启登记的类型不作为从业类型，待重新提交的申请也不再推进
        AssertUtils.error(!isRegistrationEnabled(typeInfo), "该从业类型未开启登记，暂不能办理从业登记！");
        AssertUtils.error(registration == null, "登记信息不能为空！");
        AssertUtils.error(practitionerFormDto.getCompanyId() == null, "执业机构不能为空！");
        practitionerFormDto.setSubjectId(userId);

        if (isRegistrationEnabled(typeInfo)) {
            PractitionerFormDto current = practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(userId, typeInfo.getId());
            boolean sameRegistration = current != null
                    && current.getRegistration() != null
                    && apply.getOldRegistrationId() != null
                    && Objects.equals(current.getRegistration().getId(), apply.getOldRegistrationId());
            if (current != null && current.getRegistration() != null && Boolean.TRUE.equals(current.getRegistration().getStatus())
                    && Objects.equals(current.getRegistration().getAuditStatus(), 1) && !sameRegistration) {
                throw new ValidateException("提交失败，已存在有效登记记录！");
            }
        }

        apply.setTargetCompanyId(practitionerFormDto.getCompanyId());
        saveApplyAnswers(apply, typeInfo, practitionerFormDto);
        updateApplyForResubmit(apply);
        restartApplyProcess(apply, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reSubmitDepartApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerApplyCommitDto dto) {
        reSubmitExistingRegistrationApply(applyId, userId, principal, dto, APPLY_TYPE_DEPART);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reSubmitChangeCompanyApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerApplyCommitDto dto) {
        reSubmitExistingRegistrationApply(applyId, userId, principal, dto, APPLY_TYPE_CHANGE_COMPANY);
    }

    private void submitExistingRegistrationApply(Long userId, Long applyTemplateId, XhyPrincipal principal, PractitionerApplyCommitDto dto, int applyType) {
        AssertUtils.error(userId == null || userId <= 0, "申请人不能为空！");
        AssertUtils.error(dto == null || dto.getPractitionerForm() == null, "从业信息不能为空！");
        PractitionerFormDto practitionerFormDto = dto.getPractitionerForm();
        ActorTypeVo typeInfo = getTypeInfo(practitionerFormDto.getTypeId());
        assertRegistrationEnabled(typeInfo);
        ProcessTypeEnum processTypeEnum = applyType == APPLY_TYPE_DEPART
                ? ProcessTypeEnum.PRACTITIONER_DEPART_APPLY
                : ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY;
        XhyApplyTemplate applyTemplate = validateApplyTemplate(typeInfo.getShId(), applyTemplateId, principal, processTypeEnum);

        PractitionerFormDto current = practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(userId, typeInfo.getId());
        AssertUtils.error(current == null || current.getRegistration() == null, "未找到有效登记信息！");
        PractitionerRegistrationFormDto currentRegistration = current.getRegistration();
        AssertUtils.error(!Boolean.TRUE.equals(currentRegistration.getStatus()) || !Objects.equals(currentRegistration.getAuditStatus(), 1),
                "仅有效登记可发起该申请！");
        AssertUtils.error(dto.getRegistrationId() != null && !Objects.equals(dto.getRegistrationId(), currentRegistration.getId()),
                "当前登记信息已发生变化，请刷新后重试！");
        validateNoPendingApply(typeInfo.getShId(), userId, applyType);
        validateNoPendingApplyByRegistration(typeInfo.getShId(), currentRegistration.getId());

        practitionerFormDto.setSubjectId(userId);
        practitionerFormDto.setId(current.getId());

        if (applyType == APPLY_TYPE_CHANGE_COMPANY) {
            Long targetCompanyId = practitionerFormDto.getCompanyId();
            AssertUtils.error(targetCompanyId == null, "目标执业机构不能为空！");
            AssertUtils.error(Objects.equals(targetCompanyId, currentRegistration.getCompanyId()), "目标执业机构不能与当前执业机构相同！");
            AssertUtils.error(practitionerFormDto.getRegistration() == null, "登记信息不能为空！");
            practitionerFormDto.getRegistration().setStatus(true);
        } else {
            AssertUtils.error(dto.getDepartTime() == null, "离职时间不能为空！");
            AssertUtils.error(currentRegistration.getRegistrationTime() != null
                            && DateUtil.beginOfDay(dto.getDepartTime()).before(DateUtil.beginOfDay(currentRegistration.getRegistrationTime())),
                    "离职时间不能早于登记时间！");
        }

        Integer processTemplateId = resolveApplyTemplateProcessTemplateId(applyTemplate);
        XhyPractitionerApply apply = buildApply(typeInfo, userId, practitionerFormDto, applyType, processTemplateId);
        apply.setPractitionerId(current.getId());
        apply.setOldRegistrationId(currentRegistration.getId());
        apply.setOldCompanyId(currentRegistration.getCompanyId());
        apply.setDepartTime(dto.getDepartTime());
        if (applyType == APPLY_TYPE_CHANGE_COMPANY) {
            apply.setTargetCompanyId(practitionerFormDto.getCompanyId());
        } else {
            apply.setTargetCompanyId(null);
        }
        saveApply(apply);
        saveApplyAnswers(apply, typeInfo, practitionerFormDto);
        if (processTemplateId == null || processTemplateId == 0) {
            finishApply(apply.getId(), 1, "免审直接生效");
            return;
        }
        startProcess(apply, applyType == APPLY_TYPE_DEPART
                ? ProcessTypeEnum.PRACTITIONER_DEPART_APPLY
                : ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY, apply.getTargetCompanyId());
    }

    private void reSubmitExistingRegistrationApply(Long applyId, Long userId, XhyPrincipal principal, PractitionerApplyCommitDto dto, int applyType) {
        AssertUtils.error(applyId == null || applyId <= 0, "申请记录不能为空！");
        AssertUtils.error(userId == null || userId <= 0, "申请人不能为空！");
        AssertUtils.error(dto == null || dto.getPractitionerForm() == null, "从业信息不能为空！");

        XhyPractitionerApply apply = getPendingApplyForResubmit(applyId, userId, applyType);
        PractitionerFormDto practitionerFormDto = dto.getPractitionerForm();
        ActorTypeVo typeInfo = getTypeInfo(practitionerFormDto.getTypeId());
        AssertUtils.error(!Objects.equals(apply.getPractitionerTypeId(), typeInfo.getId()), "从业类型已变更，请返回后重新发起！");
        ProcessTypeEnum processTypeEnum = applyType == APPLY_TYPE_DEPART
                ? ProcessTypeEnum.PRACTITIONER_DEPART_APPLY
                : ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY;
        validateResubmitTemplate(typeInfo.getShId(), apply.getProcessTemplateId(), principal, processTypeEnum);

        PractitionerFormDto current = practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(userId, typeInfo.getId());
        AssertUtils.error(current == null || current.getRegistration() == null, "未找到有效登记信息！");
        PractitionerRegistrationFormDto currentRegistration = current.getRegistration();
        AssertUtils.error(!Boolean.TRUE.equals(currentRegistration.getStatus()) || !Objects.equals(currentRegistration.getAuditStatus(), 1),
                "仅有效登记可发起该申请！");
        AssertUtils.error(apply.getOldRegistrationId() == null || !Objects.equals(apply.getOldRegistrationId(), currentRegistration.getId()),
                "当前登记信息已发生变化，请刷新后重新发起！");
        AssertUtils.error(dto.getRegistrationId() != null && !Objects.equals(dto.getRegistrationId(), currentRegistration.getId()),
                "当前登记信息已发生变化，请刷新后重试！");

        practitionerFormDto.setSubjectId(userId);
        practitionerFormDto.setId(current.getId());

        if (applyType == APPLY_TYPE_CHANGE_COMPANY) {
            Long targetCompanyId = practitionerFormDto.getCompanyId();
            AssertUtils.error(targetCompanyId == null, "目标执业机构不能为空！");
            AssertUtils.error(Objects.equals(targetCompanyId, currentRegistration.getCompanyId()), "目标执业机构不能与当前执业机构相同！");
            AssertUtils.error(practitionerFormDto.getRegistration() == null, "登记信息不能为空！");
            practitionerFormDto.getRegistration().setStatus(true);
            apply.setTargetCompanyId(targetCompanyId);
            apply.setDepartTime(null);
        } else {
            AssertUtils.error(dto.getDepartTime() == null, "离职时间不能为空！");
            AssertUtils.error(currentRegistration.getRegistrationTime() != null
                            && DateUtil.beginOfDay(dto.getDepartTime()).before(DateUtil.beginOfDay(currentRegistration.getRegistrationTime())),
                    "离职时间不能早于登记时间！");
            apply.setTargetCompanyId(null);
            apply.setDepartTime(dto.getDepartTime());
        }

        saveApplyAnswers(apply, typeInfo, practitionerFormDto);
        updateApplyForResubmit(apply);
        restartApplyProcess(apply, userId);
    }

    @Override
    public PractitionerFormDto getRegisterPageDetail(Integer shId, Long userId, Long practitionerTypeId) {
        AssertUtils.error(practitionerTypeId == null, "从业类型不能为空！");
        PractitionerFormDto detail = practitionerRegistrationService
                .getRegistrationDetailBySubjectIdAndType(userId, practitionerTypeId);
        // 首次办理还没有从业/登记记录：原本返回 null，这里给一个空壳承载类型与"处理中申请"状态，
        // 端侧进页面就能判断能不能提交（否则新用户永远拿不到状态）
        if (detail == null) {
            detail = new PractitionerFormDto();
            detail.setShId(shId);
            detail.setSubjectId(userId);
            detail.setTypeId(practitionerTypeId);
        }
        Integer tenantId = shId != null ? shId : detail.getShId();
        if (tenantId == null) {
            // 拿不到租户就不查申请状态，页面按"可提交"处理，提交时后端仍会兜底拦截
            return detail;
        }
        XhyPractitionerApply pending = practitionerApplyMapper.getPendingApply(tenantId, userId, practitionerTypeId);
        if (pending != null) {
            detail.setPendingApply(buildPendingApplyBo(pending));
        }
        return detail;
    }

    /**
     * 组装「处理中申请」概要，供端侧把状态显示到按钮上。
     */
    private PendingPractitionerApplyBo buildPendingApplyBo(XhyPractitionerApply apply) {
        PendingPractitionerApplyBo bo = new PendingPractitionerApplyBo();
        bo.setApplyId(apply.getId());
        bo.setApplyType(apply.getApplyType());
        bo.setApplyStatus(apply.getApplyStatus());
        bo.setPractitionerTypeId(apply.getPractitionerTypeId());
        bo.setCreateTime(apply.getCreateTime());
        return bo;
    }

    @Override
    public PractitionerFormDto getCurrentEffectiveRegistrationForApply(Integer shId, Long userId, Long practitionerTypeId) {
        AssertUtils.error(practitionerTypeId == null, "从业类型不能为空！");
        ActorTypeVo typeInfo = getTypeInfo(practitionerTypeId);
        if (!isRegistrationEnabled(typeInfo)) {
            return null;
        }
        PractitionerFormDto detail = practitionerRegistrationService.getRegistrationDetailBySubjectIdAndType(userId, practitionerTypeId);
        if (detail == null) {
            return null;
        }
        if (detail.getRegistration() == null || !Boolean.TRUE.equals(detail.getRegistration().getStatus())
                || !Objects.equals(detail.getRegistration().getAuditStatus(), 1)) {
            return null;
        }
        // 离职/变更办理页同样要提前显示「申请审核中」：带上该类型下处理中的申请
        Integer tenantId = shId != null ? shId : detail.getShId();
        if (tenantId != null) {
            XhyPractitionerApply pending = practitionerApplyMapper.getPendingApply(tenantId, userId, practitionerTypeId);
            if (pending != null) {
                detail.setPendingApply(buildPendingApplyBo(pending));
            }
        }
        return detail;
    }

    @Override
    public XhyPractitionerApply getPractitionerApplyDetail(Long applyId, Long userId) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "申请记录不存在！");
        AssertUtils.error(userId != null && userId > 0 && !Objects.equals(apply.getUserId(), userId), "无权限查看该申请！");
        fillApplyAnswerLists(apply);
        fillDisplayFields(Collections.singletonList(apply));
        return apply;
    }

    @Override
    public XhyPractitionerApply getPractitionerApplyDetailForWxAudit(Long applyId, Long userId) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "申请记录不存在！");
        assertWxAuditDetailPermission(apply, userId);
        fillApplyAnswerLists(apply);
        fillDisplayFields(Collections.singletonList(apply));
        return apply;
    }

    @Override
    public XhyPractitionerApply getPractitionerApplyDetailForAudit(Long applyId) {
        return getPractitionerApplyDetailForAudit(applyId, null);
    }

    @Override
    public XhyPractitionerApply getPractitionerApplyDetailForAudit(Long applyId, Integer shId) {
        XhyPractitionerApply apply = shId == null
                ? practitionerApplyMapper.selectByPrimaryKey(applyId)
                : practitionerApplyMapper.selectByPrimaryKeyWithTenant(applyId, shId);
        AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "申请记录不存在！");
        fillApplyAnswerLists(apply);
        fillDisplayFields(Collections.singletonList(apply));
        return apply;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void finishApply(Long applyId, Integer applyStatus, String reason) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "申请记录不存在！");
        AssertUtils.error(apply.getApplyStatus() != null && apply.getApplyStatus() != 0, "申请已处理，请勿重复操作！");
        if (Objects.equals(applyStatus, 1)) {
            doApprove(apply);
        }
        XhyPractitionerApply update = new XhyPractitionerApply();
        update.setId(applyId);
        update.setApplyStatus(applyStatus);
        update.setReason(reason);
        update.setUpdateTime(new Date());
        practitionerApplyMapper.updateByPrimaryKeySelective(update);
    }

    @Override
    public Map<Long, String> getApplySubject(Integer shId, List<Long> applyIds) {
        if (CollUtil.isEmpty(applyIds)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyPractitionerApply.class);
        example.and().andIn("id", applyIds).andEqualTo("deleted", false);
        List<XhyPractitionerApply> applies = practitionerApplyMapper.selectByExample(example);
        fillDisplayFields(applies);
        return applies.stream().collect(Collectors.toMap(XhyPractitionerApply::getId, this::buildApplySubject, (a, b) -> a));
    }

    @Override
    public List<Long> searchApplySubject(Integer shId, String applySubject) {
        if (shId == null || StringUtils.isBlank(applySubject)) {
            return Collections.emptyList();
        }
        // 关键词下推、返回 process_id：原来是整租户全表加载 + Java contains，且把业务记录 id 当成 processId 返回
        return practitionerApplyMapper.searchProcessIdsByApplySubject(shId, applySubject.trim());
    }

    @Override
    public Long resolveCurrentAuditCompany(Long applyId) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        if (apply == null) {
            return null;
        }
        return apply.getOldCompanyId();
    }

    @Override
    public Long resolveTargetAuditCompany(Long applyId) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        if (apply == null) {
            return null;
        }
        return apply.getTargetCompanyId();
    }

    @Override
    public Integer resolveBranchId(Long applyId) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        if (apply == null) {
            return 0;
        }
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(apply.getPractitionerTypeId());
        Integer branchId = typeInfo == null ? null : typeInfo.getManageBranchId();
        return branchId == null ? 0 : branchId;
    }

    private void doApprove(XhyPractitionerApply apply) {
        if (Objects.equals(apply.getApplyType(), APPLY_TYPE_REGISTER)) {
            approveRegister(apply);
            return;
        }
        if (Objects.equals(apply.getApplyType(), APPLY_TYPE_DEPART)) {
            approveDepart(apply);
            return;
        }
        if (Objects.equals(apply.getApplyType(), APPLY_TYPE_CHANGE_COMPANY)) {
            approveChangeCompany(apply);
        }
    }

    private void approveRegister(XhyPractitionerApply apply) {
        PractitionerFormDto dto = buildFormDto(apply);
        if (apply.getTargetCompanyId() == null) {
            dto.setCompanyId(null);
            dto.setRegistration(null);
        }
        practitionerFormService.upsertPractitioner(dto, false);
        apply.setPractitionerId(dto.getId());
        if (apply.getTargetCompanyId() != null) {
            practitionerRegistrationService.saveApprovedRegistration(dto);
            syncUserCompanyName(apply);
        }
        updateApplyAfterApprove(apply, null, null);
    }

    private void approveDepart(XhyPractitionerApply apply) {
        ActorTypeVo typeInfo = getTypeInfo(apply.getPractitionerTypeId());
        assertRegistrationEnabled(typeInfo);
        AssertUtils.error(apply.getOldRegistrationId() == null, "原登记信息不存在！");
        practitionerRegistrationService.registrationDepart(apply.getOldRegistrationId(), apply.getDepartTime(), apply.getOldCompanyId());
        updateApplyAfterApprove(apply, null, apply.getDepartTime());
    }

    private void approveChangeCompany(XhyPractitionerApply apply) {
        ActorTypeVo typeInfo = getTypeInfo(apply.getPractitionerTypeId());
        assertRegistrationEnabled(typeInfo);
        AssertUtils.error(apply.getOldRegistrationId() == null, "原登记信息不存在！");
        PractitionerFormDto dto = buildFormDto(apply);
        dto.setId(apply.getPractitionerId());
        dto.setCompanyId(apply.getTargetCompanyId());
        practitionerFormService.upsertPractitioner(dto, false);
        practitionerRegistrationService.updateApprovedRegistration(dto, apply.getOldRegistrationId());
        syncUserCompanyName(apply);
        updateApplyAfterChangeCompanyApprove(apply);
    }

    private void syncUserCompanyName(XhyPractitionerApply apply) {
        if (apply.getTargetCompanyId() == null || apply.getUserId() == null) {
            return;
        }
        XhyCompany company = companyService.findById(apply.getTargetCompanyId(), false);
        if (company == null || StringUtils.isBlank(company.getCompanyName())) {
            return;
        }
        XhyUser user = new XhyUser();
        user.setId(apply.getUserId());
        user.setCompanyName(company.getCompanyName());
        userWriteService.updateById(user);
    }

    private void updateApplyAfterApprove(XhyPractitionerApply apply, Long targetCompanyId, Date departTime) {
        XhyPractitionerApply update = new XhyPractitionerApply();
        update.setId(apply.getId());
        update.setPractitionerId(apply.getPractitionerId());
        update.setTargetCompanyId(targetCompanyId == null ? apply.getTargetCompanyId() : targetCompanyId);
        update.setDepartTime(departTime == null ? apply.getDepartTime() : departTime);
        practitionerApplyMapper.updateByPrimaryKeySelective(update);
    }

    private void updateApplyAfterChangeCompanyApprove(XhyPractitionerApply apply) {
        XhyPractitionerApply update = new XhyPractitionerApply();
        update.setId(apply.getId());
        update.setPractitionerId(apply.getPractitionerId());
        update.setTargetCompanyId(apply.getTargetCompanyId());
        update.setUpdateTime(new Date());
        practitionerApplyMapper.updateByPrimaryKeySelective(update);
    }

    private PractitionerFormDto buildFormDto(XhyPractitionerApply apply) {
        fillApplyAnswerLists(apply);
        PractitionerFormDto dto = new PractitionerFormDto();
        dto.setShId(apply.getShId());
        dto.setSubjectId(apply.getUserId());
        dto.setId(apply.getPractitionerId());
        dto.setTypeId(apply.getPractitionerTypeId());
        dto.setCompanyId(apply.getTargetCompanyId());
        dto.setFormAnswers(apply.getPractitionerFormAnswerList());
        PractitionerRegistrationFormDto registration = new PractitionerRegistrationFormDto();
        registration.setCompanyId(apply.getTargetCompanyId());
        registration.setStatus(true);
        registration.setAuditStatus(1);
        registration.setRegistrationTime(resolveRegistrationTime(apply.getRegistrationFormAnswerList()));
        registration.setDepartTime(apply.getDepartTime());
        registration.setFormAnswers(apply.getRegistrationFormAnswerList());
        // 登记编号、执业岗位等展示字段由表单答案回填；审批通过写登记时必须补这一步，
        // 否则 xhy_form_answer 有值、登记表对应列为空，列表只显示登记日期/执业机构
        registration.fillPropertyValues();
        dto.setRegistration(registration);
        return dto;
    }

    private Date resolveRegistrationTime(List<FormFieldBo> registrationAnswers) {
        if (CollUtil.isEmpty(registrationAnswers)) {
            return new Date();
        }
        return registrationAnswers.stream()
                .filter(item -> REGISTRATION_TIME.getFieldProperty().equals(item.getFieldProperty()))
                .map(FormFieldBo::getAnswerItems)
                .filter(CollUtil::isNotEmpty)
                .map(items -> items.get(0))
                .filter(Objects::nonNull)
                .map(FormAnswerItem::getAnswer)
                .filter(StringUtils::isNotBlank)
                .findFirst()
                .map(answer -> (Date) DateUtil.parse(answer))
                .orElseGet(Date::new);
    }

    private void startProcess(XhyPractitionerApply apply, ProcessTypeEnum processTypeEnum, Long auditCompany) {
        XhyProcess process = processApplicationService.start(StartProcessRequest.builder()
                .shId(apply.getShId()).subjectId(apply.getId())
                .processType(processTypeEnum.getType())
                .processTemplateId(apply.getProcessTemplateId())
                .applyUserId(apply.getUserId()).auditCompany(auditCompany).build());
        XhyPractitionerApply update = new XhyPractitionerApply();
        update.setId(apply.getId());
        update.setProcessId(process.getId());
        practitionerApplyMapper.updateByPrimaryKeySelective(update);
    }

    private void saveApply(XhyPractitionerApply apply) {
        apply.setId(SequenceUtils.getLongSequence());
        apply.setCreateTime(new Date());
        apply.setUpdateTime(new Date());
        apply.setDeleted(false);
        apply.setApplyStatus(0);
        practitionerApplyMapper.insertSelective(apply);
    }

    private void updateApplyForResubmit(XhyPractitionerApply apply) {
        XhyPractitionerApply update = new XhyPractitionerApply();
        update.setId(apply.getId());
        update.setTargetCompanyId(apply.getTargetCompanyId());
        update.setDepartTime(apply.getDepartTime());
        update.setReason("");
        update.setUpdateTime(new Date());
        practitionerApplyMapper.updateByPrimaryKeySelective(update);
    }

    private void restartApplyProcess(XhyPractitionerApply apply, Long userId) {
        AssertUtils.error(apply.getProcessId() == null, "申请尚未发起流程，无法重新提交！");
        XhyProcess process = processService.findProcessById(apply.getProcessId());
        AssertUtils.error(process == null, "流程不存在！");
        XhyProcessNode currentNode = processTemplateService.getNodeById(process.getNodeId());
        AssertUtils.error(currentNode == null, "流程节点信息缺失！");
        AssertUtils.error(!ProcessNodeTypeEnum.START.getCode().equals(currentNode.getType()),
                "当前流程不在开始节点，暂不能重新提交！");
        processApplicationService.audit(new ProcessAuditDto(apply.getProcessId(), userId, 1, "修改内容，重新提交"));
    }

    private XhyPractitionerApply buildApply(ActorTypeVo typeInfo, Long userId, PractitionerFormDto practitionerFormDto,
                                            Integer applyType, Integer processTemplateId) {
        XhyPractitionerApply apply = new XhyPractitionerApply();
        apply.setShId(typeInfo.getShId());
        apply.setUserId(userId);
        apply.setPractitionerTypeId(typeInfo.getId());
        apply.setPractitionerId(practitionerFormDto.getId());
        apply.setApplyType(applyType);
        apply.setProcessTemplateId(processTemplateId == null ? 0 : processTemplateId);
        apply.setTargetCompanyId(practitionerFormDto.getCompanyId());
        return apply;
    }

    private XhyPractitionerApply getPendingApplyForResubmit(Long applyId, Long userId, Integer expectedApplyType) {
        XhyPractitionerApply apply = practitionerApplyMapper.selectByPrimaryKey(applyId);
        AssertUtils.error(apply == null || Boolean.TRUE.equals(apply.getDeleted()), "申请记录不存在！");
        AssertUtils.error(!Objects.equals(apply.getUserId(), userId), "无权限操作该申请！");
        AssertUtils.error(!Objects.equals(apply.getApplyType(), expectedApplyType), "申请类型不匹配！");
        AssertUtils.error(apply.getApplyStatus() == null || apply.getApplyStatus() != 0, "当前申请不是处理中状态，无法重新提交！");
        return apply;
    }

    private void saveApplyAnswers(XhyPractitionerApply apply, ActorTypeVo typeInfo, PractitionerFormDto practitionerFormDto) {
        saveApplyAnswer(typeInfo.getShId(), typeInfo.getFormId(), apply.getId(), practitionerFormDto.getFormAnswers());
        PractitionerRegistrationFormDto registration = practitionerFormDto.getRegistration();
        if (registration != null) {
            saveApplyAnswer(typeInfo.getShId(), typeInfo.getRegistrationFormId(), apply.getId(), registration.getFormAnswers());
        }
    }

    private void saveApplyAnswer(Integer shId, Long formId, Long recordId, List<FormFieldBo> answers) {
        if (shId == null || formId == null || recordId == null || CollUtil.isEmpty(answers)) {
            return;
        }
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(shId);
        formAnswer.setFormId(formId);
        formAnswer.setRecordId(recordId);
        formAnswer.setAnswers(answers);
        formService.saveAnswers(formAnswer, false);
    }

    private void fillApplyAnswerLists(XhyPractitionerApply apply) {
        if (apply == null || apply.getPractitionerTypeId() == null) {
            return;
        }
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(apply.getPractitionerTypeId());
        if (typeInfo == null) {
            return;
        }
        apply.setPractitionerFormAnswerList(loadApplyAnswerList(apply.getShId(), typeInfo.getFormId(), apply.getId()));
        apply.setRegistrationFormAnswerList(loadApplyAnswerList(apply.getShId(), typeInfo.getRegistrationFormId(), apply.getId()));
    }

    private List<FormFieldBo> loadApplyAnswerList(Integer shId, Long formId, Long recordId) {
        if (shId == null || formId == null || recordId == null) {
            return Collections.emptyList();
        }
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, formId, recordId, false);
        return pages.stream()
                .flatMap(page -> page.getPageFieldAnswers().stream())
                .flatMap(pageField -> pageField.getFields().stream())
                .collect(Collectors.toList());
    }

    private void validateNoPendingApplyByRegistration(Integer shId, Long registrationId) {
        if (registrationId == null) {
            return;
        }
        List<XhyPractitionerApply> applyList = practitionerApplyMapper.listByOldRegistrationId(shId, registrationId);
        boolean hasPending = applyList.stream().anyMatch(item -> item.getApplyStatus() != null && item.getApplyStatus() == 0);
        AssertUtils.error(hasPending, "当前登记已有处理中申请，请勿重复提交！");
    }

    private void validateNoPendingApply(Integer shId, Long userId, Integer applyType) {
        List<XhyPractitionerApply> applyList = practitionerApplyMapper.listByUserId(shId, userId, applyType);
        boolean hasPending = applyList.stream().anyMatch(item -> item.getApplyStatus() != null && item.getApplyStatus() == 0);
        AssertUtils.error(hasPending, "当前已有处理中申请，请勿重复提交！");
    }

    @Override
    public Integer getProcessTemplateIdByApplyType(Integer shId, Integer applyType, boolean memberApply) {
        Integer processType;
        if (Objects.equals(applyType, APPLY_TYPE_REGISTER)) {
            processType = ProcessTypeEnum.PRACTITIONER_REGISTER_APPLY.getType();
        } else if (Objects.equals(applyType, APPLY_TYPE_DEPART)) {
            processType = ProcessTypeEnum.PRACTITIONER_DEPART_APPLY.getType();
        } else {
            processType = ProcessTypeEnum.PRACTITIONER_CHANGE_COMPANY_APPLY.getType();
        }
        ZPExample example = new ZPExample(XhyApplyTemplate.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("processType", processType)
                .andEqualTo("applyRole", memberApply ? 1 : 0)
                .andEqualTo("online", true)
                .andEqualTo("deleted", false);
        XhyApplyTemplate template = applyTemplateMapper.selectByExampleLimitOne(example);
        Integer processTemplateId = resolveApplyTemplateProcessTemplateId(template);
        AssertUtils.error(template == null || processTemplateId == null || processTemplateId <= 0,
                "请在申请中心为该从业流程配置关联流程！");
        return processTemplateId;
    }

    private XhyApplyTemplate validateApplyTemplate(Integer shId, Long applyTemplateId, XhyPrincipal principal, ProcessTypeEnum processTypeEnum) {
        AssertUtils.error(principal == null, "未找到登录信息，请重新进入后再试！");
        XhyApplyTemplate template = applyTemplateService.getEnabledTemplate(shId, applyTemplateId, principal);
        AssertUtils.error(!Objects.equals(template.getProcessType(), processTypeEnum.getType()), "申请模板类型不匹配！");
        Integer processTemplateId = resolveApplyTemplateProcessTemplateId(template);
        AssertUtils.error(processTemplateId == null || processTemplateId <= 0, "申请模板未配置关联流程！");
        return template;
    }

    private Integer resolveApplyTemplateProcessTemplateId(XhyApplyTemplate template) {
        if (template == null) {
            return null;
        }
        if (template.getProcessTemplateId() != null && template.getProcessTemplateId() > 0) {
            return template.getProcessTemplateId();
        }
        Long bizRefId = template.getBizRefId();
        if (bizRefId == null || bizRefId <= 0) {
            return null;
        }
        return bizRefId.intValue();
    }

    private void validateResubmitTemplate(Integer shId, Integer currentProcessTemplateId,
                                          XhyPrincipal principal, ProcessTypeEnum processTypeEnum) {
        AssertUtils.error(principal == null, "未找到登录信息，请重新进入后再试！");
        XhyApplyTemplate template = applyTemplateService.applyEnableTemplates(shId, principal).stream()
                .filter(item -> Objects.equals(item.getProcessType(), processTypeEnum.getType()))
                .filter(item -> Objects.equals(resolveApplyTemplateProcessTemplateId(item), currentProcessTemplateId))
                .findFirst()
                .orElse(null);
        AssertUtils.error(template == null, "未找到匹配的申请模板，请返回后重新进入！");
    }

    private ActorTypeVo getTypeInfo(Long practitionerTypeId) {
        AssertUtils.error(practitionerTypeId == null, "从业类型不能为空！");
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerTypeId);
        AssertUtils.error(typeInfo == null, "从业类型不存在！");
        return typeInfo;
    }

    private void assertRegistrationEnabled(ActorTypeVo typeInfo) {
        AssertUtils.error(!isRegistrationEnabled(typeInfo), "该从业类型未开启登记！");
    }

    private boolean isRegistrationEnabled(ActorTypeVo typeInfo) {
        // 拆表后没有 registration_enable 列了 ——「要不要登记」的唯一判据是
        // **配置行存在且未软删**（组装查询算出的 registrationActive）。
        // 不能用 registrationFormId 是否存在来判断：关掉登记的类型仍然有配置行、
        // 也仍然带着登记表单 id（软删行的列值都留着，用于展示与恢复）。
        return typeInfo != null && Boolean.TRUE.equals(typeInfo.getRegistrationActive());
    }

    private void assertWxAuditDetailPermission(XhyPractitionerApply apply, Long userId) {
        AssertUtils.error(userId == null || userId <= 0, "无权限查看该申请！");
        if (Objects.equals(apply.getUserId(), userId)) {
            return;
        }
        Long processId = apply.getProcessId();
        Integer shId = apply.getShId();
        AssertUtils.error(processId == null || shId == null, "无权限查看该申请！");

        ProcessUserBo processUserBo = processService.getCurOperateUserInfo(shId, processId);
        if (processUserBo != null && Boolean.TRUE.equals(processUserBo.getCanAudit())
                && CollUtil.isNotEmpty(processUserBo.getUserIds()) && processUserBo.getUserIds().contains(userId)) {
            return;
        }
        if (CollUtil.isNotEmpty(processService.findByProcessId(shId, processId, userId))) {
            return;
        }

        ZPExample ccExample = new ZPExample(XhyProcessCc.class);
        ccExample.and()
                .andEqualTo("shId", shId)
                .andEqualTo("processId", processId)
                .andEqualTo("sendUser", userId)
                .andEqualTo("deleted", false);
        XhyProcessCc processCc = processCcMapper.selectByExampleLimitOne(ccExample);
        AssertUtils.error(processCc == null, "无权限查看该申请！");
    }

    private void fillDisplayFields(List<XhyPractitionerApply> applies) {
        if (CollUtil.isEmpty(applies)) {
            return;
        }
        Map<Long, ActorTypeVo> typeMap = applies.stream()
                .map(XhyPractitionerApply::getPractitionerTypeId)
                .distinct()
                .map(practitionerTypeService::getTypeInfo)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(ActorTypeVo::getId, v -> v, (a, b) -> a));
        Map<Long, XhyCompany> companyMap = applies.stream()
                .flatMap(item -> java.util.stream.Stream.of(item.getOldCompanyId(), item.getTargetCompanyId()))
                .filter(Objects::nonNull)
                .distinct()
                .map(id -> companyService.findById(id, false))
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(XhyCompany::getId, v -> v, (a, b) -> a));
        Map<Long, XhyUser> userMap = applies.stream()
                .map(XhyPractitionerApply::getUserId)
                .filter(Objects::nonNull)
                .distinct()
                .map(userService::getById)
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(XhyUser::getId, v -> v, (a, b) -> a));
        for (XhyPractitionerApply apply : applies) {
            ActorTypeVo typeInfo = typeMap.get(apply.getPractitionerTypeId());
            apply.setPractitionerTypeName(typeInfo == null ? "" : typeInfo.getTypeName());
            apply.setOldCompanyName(companyMap.getOrDefault(apply.getOldCompanyId(), new XhyCompany()).getCompanyName());
            apply.setTargetCompanyName(companyMap.getOrDefault(apply.getTargetCompanyId(), new XhyCompany()).getCompanyName());
            if (Objects.equals(apply.getApplyType(), APPLY_TYPE_DEPART)) {
                apply.setTargetCompanyName("");
            }
            XhyUser user = userMap.get(apply.getUserId());
            apply.setUsername(user == null ? "" : user.getUsername());
            if (apply.getProcessId() != null) {
                XhyProcess process = processService.findProcessById(apply.getProcessId());
                if (process != null) {
                    apply.setProcessStatus(process.getProcessStatus());
                    if (process.getNodeId() != null) {
                        com.shy.db.entity.XhyProcessNode node = processTemplateService.getNodeById(process.getNodeId());
                        if (node != null) {
                            apply.setCurrentNodeName(node.getName());
                            apply.setCurrentNodeType(node.getType());
                        }
                    }
                }
            } else if (apply.getApplyStatus() != null) {
                apply.setProcessStatus(Objects.equals(apply.getApplyStatus(), 1)
                        ? ProcessStatusEnum.APPROVE.getType()
                        : Objects.equals(apply.getApplyStatus(), -1)
                        ? ProcessStatusEnum.REJECT.getType()
                        : apply.getApplyStatus());
            }
        }
    }

    private String buildApplySubject(XhyPractitionerApply apply) {
        String username = StringUtils.defaultIfBlank(apply.getUsername(), "从业人员");
        String typeName = StringUtils.defaultIfBlank(apply.getPractitionerTypeName(), "从业类型");
        String action;
        if (Objects.equals(apply.getApplyType(), APPLY_TYPE_REGISTER)) {
            action = "注册登记";
        } else if (Objects.equals(apply.getApplyType(), APPLY_TYPE_DEPART)) {
            action = "离职";
        } else {
            action = "变更执业机构";
        }
        String companyName = StringUtils.defaultIfBlank(apply.getTargetCompanyName(), apply.getOldCompanyName());
        return companyName == null || companyName.isEmpty()
                ? String.format("%s-%s-%s", username, typeName, action)
                : String.format("%s-%s-%s-%s", username, typeName, action, companyName);
    }
}
