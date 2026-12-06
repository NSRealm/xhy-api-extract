package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.*;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.PractitionerRegistrationExportVo;
import com.shy.common.vo.PractitionerRegistrationVo;
import com.shy.db.bo.XhyNoGenerateBo;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.dao.XhyPractitionerRegistrationMapper;
import com.shy.db.entity.*;
import com.shy.db.notice.VarReplaceBo;
import com.shy.db.service.*;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.*;

@Service
public class PractitionerRegistrationServiceImpl implements PractitionerRegistrationService {

    @Autowired
    private XhyPractitionerRegistrationMapper registrationMapper;
    @Autowired
    private XhyPractitionerMapper practitionerMapper;
    @Autowired
    private FormService formService;
    @Resource
    private CompanyService companyService;
    @Autowired
    private XhyNoService xhyNoService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Resource
    private COSClientUtils cosClientUtils;
    @Autowired
    private PractitionerFormService practitionerFormService;
    // 从业只读查询（mapper-only）：只读调用改走它（#4049 环5）
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Autowired
    private PractitionerTypeService practitionerTypeService;
    // 主体↔类型归属（归属表在主体域，读写统一走它的 Service，不再直连 Mapper）
    @Autowired
    private ActorTypeRefService actorTypeRefService;

    /**
     * 取从业记录对应的归属行（关联行与从业记录共享 id）。
     * 单条场景用；列表/循环场景必须用 {@code practitionerQueryService.getActorTypeRefMap(ids)} 批量取，避免在循环里查库。
     */
    private XhyActorTypeRef refOf(XhyPractitioner practitioner) {
        return practitioner == null ? null : actorTypeRefService.getById(practitioner.getId());
    }

    /** 取从业记录的类型 id（归属在关联表上，为空表示归属行缺失） */
    private Long typeIdOf(XhyPractitioner practitioner) {
        XhyActorTypeRef ref = refOf(practitioner);
        return ref == null ? null : ref.getTypeId();
    }

    @Override
    public XhyPractitionerRegistration getExistRegistration(Long practitionerType, Long userId, Long companyId) {
        XhyPractitioner practitioner = getPractitionerInfoBySubjectIdAndPractitionerType(practitionerType, userId);
        if (practitioner == null) {
            return null;
        }
        return registrationMapper.getExistRegistration(practitioner.getId(), subjectIdOf(practitioner));
    }

    /** 取从业记录的主体 id（同上；为空表示归属行缺失） */
    private Long subjectIdOf(XhyPractitioner practitioner) {
        XhyActorTypeRef ref = refOf(practitioner);
        return ref == null ? null : ref.getSubjectId();
    }

    @Override
    public List<FormOption> getRegistrationTypes(Integer shId, Long practitionerType) {
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerType);
        AssertUtils.error(typeInfo == null, "未找到该类型！");
        XhyFormField field = formService.getFieldByProperty(shId, typeInfo.getRegistrationFormId(), REGISTRATION_TYPE.getFieldProperty());
        return field.getOption();
    }

    @Override
    public String incRegistrationNo(Integer shId, Long practitionerType) {
        List<XhyNoRule> noRuleList = xhyNoService.getNoRuleList(shId, NoTypeEnum.PRACTITIONER_REGISTRATION.getType(), practitionerType);
        if (noRuleList.isEmpty()) {
            return null;
        }
        List<XhyNoRule> change = noRuleList.stream().filter(e -> XhyNoEnum.incrTypes.contains(e.getType())).collect(Collectors.toList());
        if (CommonUtil.collectionIsNull(change)) {
            throw new ValidateException("请先设置可递增的编号规则！");
        }
        XhyNoGenerateBo xhyNoGenerateBo = new XhyNoGenerateBo();
        xhyNoGenerateBo.setShId(shId);
        xhyNoGenerateBo.setAllFragments(noRuleList);
        xhyNoGenerateBo.setUpdateIncr(true);
        xhyNoGenerateBo.setThrowException(true);
        return xhyNoService.genNo(xhyNoGenerateBo);
    }

    @Override
    public Boolean showRegistrationNo(Integer shId, Long practitionerType) {
        List<XhyNoRule> noRuleList = xhyNoService.getNoRuleList(shId, NoTypeEnum.PRACTITIONER_REGISTRATION.getType(), practitionerType);
        if (noRuleList.isEmpty()) {
            return true;
        }
        List<XhyNoRule> change = noRuleList.stream().filter(e -> XhyNoEnum.incrTypes.contains(e.getType())).collect(Collectors.toList());
        return change.isEmpty();
    }

    @Override
    public Map<String, Object> getRegistrations(Long companyId, Integer shId, String keyword, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<PractitionerRegistrationVo> list = registrationMapper.getRegistrationsByCompanyId(shId, companyId, keyword);
        Map<Long, List<PractitionerRegistrationVo>> listMap = list.stream().collect(Collectors.groupingBy(PractitionerRegistrationVo::getPractitionerType));
        listMap.forEach(this::setRegistrationTypeName);

        Map<String, Object> map = new HashMap<>(2);
        map.put("list", list);
        map.put("total", ((int) PageInfo.of(list).getTotal()));
        return map;
    }

    @Override
    public Map<String, Object> getRegistrations(Integer shId, Long practitionerType, Integer registrationType,
                                                String keyword, Integer auditStatus, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<PractitionerRegistrationVo> registrations = getRegistrations(shId, practitionerType, registrationType, keyword, auditStatus);
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", registrations);
        map.put("total", ((int) PageInfo.of(registrations).getTotal()));
        return map;
    }

    private List<PractitionerRegistrationVo> getRegistrations(Integer shId, Long practitionerType, Integer registrationType,
                                                String keyword, Integer auditStatus) {
        List<PractitionerRegistrationVo> registrations = registrationMapper.getRegistrations(shId, practitionerType, registrationType, keyword, auditStatus);
        if (practitionerType == null) {
            Map<Long, List<PractitionerRegistrationVo>> map = registrations.stream().collect(Collectors.groupingBy(PractitionerRegistrationVo::getPractitionerType));
            map.forEach(this::setRegistrationTypeName);
        } else {
            setRegistrationTypeName(practitionerType, registrations);
        }
        return registrations;
    }

    @Override
    public String exportRegistrations(Integer shId, Long practitionerType, Integer registrationType, String keyword, Integer auditStatus){
        List<PractitionerRegistrationVo> registrations = getRegistrations(shId, practitionerType, registrationType, keyword, auditStatus);
        if(CollUtil.isEmpty(registrations)){
            throw new ValidateException("暂无数据导出！");
        }
        List<PractitionerRegistrationExportVo> exportVos = registrations.stream().map(PractitionerRegistrationExportVo::new).collect(Collectors.toList());
        byte[] bytes = ExcelUtils.writeExcel(exportVos, "执业登记记录列表", null, PractitionerRegistrationExportVo.class);
        return cosClientUtils.uploadFile(bytes, shId, "执业登记记录列表", CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private void setRegistrationTypeName(Long practitionerType, List<PractitionerRegistrationVo> registrations) {
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerType);
        AssertUtils.error(typeInfo == null, "未找到该类型！");
        XhyFormField field = formService.getFieldByProperty(typeInfo.getShId(), typeInfo.getRegistrationFormId(), REGISTRATION_TYPE.getFieldProperty());
        if (field == null || field.getOption() == null) {
            return;
        }
        Map<Integer, String> map = field.getOption().stream().collect(Collectors.toMap(FormOption::getId, FormOption::getT));
        registrations.forEach(e -> {
            e.setRegistrationTypeName(map.get(e.getRegistrationType()));
            e.setPractitionerTypeName(typeInfo.getTypeName());
        });
    }

    @Override
    public List<PractitionerRegistrationVo> getRegistrationByPractitionerId(Integer shId, Long practitionerId) {
        List<PractitionerRegistrationVo> registrationVoList = registrationMapper.getRegistrationByPractitionerId(shId, practitionerId, 1);
        if (registrationVoList.isEmpty()) {
            return registrationVoList;
        }
        return registrationVoList;
    }

    @Override
    public List<XhyPractitionerRegistration> findByRegistrationNo(Integer shId, String registrationNo) {
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and().andEqualTo("shId", shId).andEqualTo("registrationNo", registrationNo).andEqualTo("deleted", false);
        return registrationMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRegistration(Long registrationId, Integer auditStatus, String reason) {
        auditRegistration(registrationId, auditStatus, reason, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRegistration(Long registrationId, Integer auditStatus, String reason, Integer shId) {
        if (Math.abs(auditStatus) != 1) {
            throw new ValidateException("审核状态不合法！");
        }
        XhyPractitionerRegistration registration = shId == null
                ? registrationMapper.selectByPrimaryKey(registrationId)
                : registrationMapper.selectByPrimaryKeyWithTenant(registrationId, shId);
        if (registration == null) {
            throw new ValidateException("未找到登记记录！");
        }
        if (registration.getAuditStatus() != 0) {
            throw new ValidateException("该记录已有审核结果！");
        }
        XhyPractitioner practitioner = shId == null
                ? practitionerMapper.selectByPrimaryKey(registration.getPractitionerId())
                : practitionerMapper.selectByPrimaryKeyWithTenant(registration.getPractitionerId(), shId);
        if (practitioner == null) {
            throw new ValidateException("未找到从业信息！");
        }

        // 类型归属改从关联表取，一次取出供本方法内多处复用（编号规则按类型取也是这个 id）
        XhyActorTypeRef actorTypeRef = refOf(practitioner);
        Long practitionerTypeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
        if (auditStatus == 1) {
            XhyPractitionerRegistration effectiveRegistration = getEffectiveRegistration(registration.getPractitionerId());
            if (effectiveRegistration != null) {
                XhyCompany company = companyService.findById(effectiveRegistration.getCompanyId(), false);
                throw new ValidateException("审核失败，人员已登记于单位：{}", company.getCompanyName());
            }
            if (StringUtils.isBlank(registration.getRegistrationNo())) {
                registration.setRegistrationNo(incRegistrationNo(registration.getShId(), practitionerTypeId));
                ActorTypeVo practitionerType = shId == null
                        ? practitionerTypeService.getTypeInfo(practitionerTypeId)
                        : practitionerTypeService.getTypeInfo(practitionerTypeId, shId);
                formService.upsertStaticFieldAnswer(registration.getShId(), practitionerType.getRegistrationFormId(),
                        registrationId, REGISTRATION_NO, Collections.singletonList(new FormAnswerItem(registration.getRegistrationNo())));
            }
        }
        registration.setAuditStatus(auditStatus);
        registration.setUpdateTime(new Date());
        registrationMapper.updateByPrimaryKeySelective(registration);

        sendMsgAfterRefuse(auditStatus, reason, practitioner, actorTypeRef);
    }

    private void sendMsgAfterRefuse(Integer auditStatus, String reason, XhyPractitioner practitioner, XhyActorTypeRef actorTypeRef) {
        // 归属行缺失时取不到"哪个类型/哪个主体"，与原实现（这两列 NOT NULL）相比只会发生在脏数据上，直接不发
        if (auditStatus != -1 || actorTypeRef == null) {
            return;
        }
        VarReplaceBo varReplaceBo = VarReplaceBo.builder()
                .reason(reason).build();
        subscribeTemplateService.push(practitioner.getShId(), actorTypeRef.getSubjectId(),
                actorTypeRef.getTypeId(), SystemMessageTypeEnum.PRACTITIONER_AUDIT_REJECT, varReplaceBo, null);
    }

    @Override
    public XhyPractitionerRegistration getEffectiveRegistration(Long practitionerId) {
        // 实现已下沉到 PractitionerQueryService（mapper-only），此处保留对外方法做转发（#4049 环5）
        return practitionerQueryService.getEffectiveRegistration(practitionerId);
    }

    @Override
    public List<XhyPractitionerRegistration> findRegistrationByIds(List<Long> registrationIds) {
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and().andIn("id", registrationIds).andEqualTo("deleted", false);
        return registrationMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAuditRegistration(List<Long> registrationIds, Integer auditStatus, String reason) {
        if (Math.abs(auditStatus) != 1) {
            throw new ValidateException("审核状态不合法！");
        }
        List<XhyPractitionerRegistration> registrations = findRegistrationByIds(registrationIds);
        if (CommonUtil.collectionIsNull(registrations) || registrationIds.size() != registrations.size()) {
            throw new ValidateException("部分记录未找到登记记录！");
        }
        List<XhyPractitionerRegistration> waitAudit = registrations.stream().filter(e -> e.getAuditStatus() == 0).collect(Collectors.toList());
        if (registrations.size() != waitAudit.size()) {
            throw new ValidateException("部分记录已有审核结果！");
        }
        waitAudit.forEach(e -> {
            e.setAuditStatus(auditStatus);
            e.setUpdateTime(new Date());
        });

        List<Long> practitionerIds = waitAudit.stream().map(XhyPractitionerRegistration::getPractitionerId).collect(Collectors.toList());
        List<XhyPractitioner> practitioners = practitionerQueryService.findPractitionerByIds(practitionerIds);
        if (CommonUtil.collectionIsNull(practitioners)) {
            throw new ValidateException("未找到从业信息！");
        }
        // 类型归属改从关联表**批量**取（关联行与从业记录共享 id），避免在循环里逐条查库
        Map<Long, XhyActorTypeRef> refMap = practitionerQueryService.getActorTypeRefMap(practitionerIds);
        Map<Long, Long> prTypeMap = practitioners.stream()
                .filter(e -> refMap.containsKey(e.getId()))
                .collect(Collectors.toMap(XhyPractitioner::getId, e -> refMap.get(e.getId()).getTypeId()));
        if (auditStatus == 1) {
            registrations.forEach(e -> {
                if (StringUtils.isBlank(e.getRegistrationNo())) {
                    e.setRegistrationNo(incRegistrationNo(e.getShId(), prTypeMap.get(e.getPractitionerId())));
                }
            });
        }

        if (!waitAudit.isEmpty()) {
            registrationMapper.batchUpdateSelective(waitAudit);
        }

        practitioners.forEach(e -> {
            sendMsgAfterRefuse(auditStatus, reason, e, refMap.get(e.getId()));
        });
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCancelRegistration(List<Long> practitionerIds) {
        batchCancelRegistration(practitionerIds, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchCancelRegistration(List<Long> practitionerIds, Integer shId) {
        if (shId != null) {
            // 只保留当前租户下的从业人员，避免批量 id 跨租户注销
            practitionerIds = practitionerIds.stream()
                    .filter(id -> practitionerMapper.selectByPrimaryKeyWithTenant(id, shId) != null)
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(practitionerIds)) return;
        }
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and().andIn("practitionerId", practitionerIds)
                .andEqualTo("status", 1)
                .andEqualTo("deleted", 0);
        List<XhyPractitionerRegistration> registrations = registrationMapper.selectByExample(example);
        if (CollUtil.isEmpty(registrations)) return;

        Date now = new Date();
        for (XhyPractitionerRegistration reg : registrations) {
            reg.setStatus(false);
            reg.setDepartTime(now);
            reg.setUpdateTime(now);
            registrationMapper.updateByPrimaryKeySelective(reg);
        }
    }

    private XhyPractitionerRegistration getLastRegistration(Long practitionerId) {
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.or().andEqualTo("practitionerId", practitionerId).andEqualTo("deleted", 0);
        example.setOrderByClause("registration_time desc,id desc");
        return registrationMapper.selectByExampleLimitOne(example);
    }

    /**
     * 按「主体 + 类型」反查从业记录。
     * 归属的唯一真相是关联表 —— 先按 (subject_id, type_id) 找未软删的关联行，
     * 关联行 id 即从业记录 id，再取从业记录（关联行可能没有对应的从业记录：本任务之后
     * 「不用从业也能有类型」，此时按原语义返回 null）。
     */
    private XhyPractitioner getPractitionerInfoBySubjectIdAndPractitionerType(Long practitionerType, Long subjectId) {
        if (practitionerType == null || subjectId == null) {
            return null;
        }
        XhyActorTypeRef ref = actorTypeRefService.findActiveBySubjectAndType(subjectId, practitionerType);
        if (ref == null) {
            return null;
        }
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(ref.getId());
        // 与原 ZPExample（带 deleted = 0）口径一致：软删的从业记录视为不存在
        return practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()) ? null : practitioner;
    }

    @Override
    public PractitionerFormDto getRegistrationDetail(Long regId) {
        // 实现已下沉到 PractitionerQueryService（mapper-only + FormQueryService），此处保留对外方法做转发（#4049 环5）
        return practitionerQueryService.getRegistrationDetail(regId);
    }

    @Override
    public PractitionerFormDto getRegistrationDetailBySubjectIdAndType(Long subjectId, Long practitionerType) {
        XhyPractitioner practitioner = getPractitionerInfoBySubjectIdAndPractitionerType(practitionerType, subjectId);
        if (practitioner == null) {
            return null;
        }
        // 复用只读服务的登记详情组装（主体详情 + 登记表单答案 + 单位/登记类型展示字段已下沉到
        // PractitionerQueryService，同一口径不再两处维护）；无登记记录时与原实现一致，只返回主体详情
        XhyPractitionerRegistration lastRegistration = getLastRegistration(practitioner.getId());
        if (lastRegistration == null) {
            return practitionerQueryService.practitionerDetail(practitioner.getShId(), practitioner.getId());
        }
        return practitionerQueryService.getRegistrationDetail(lastRegistration.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRegistration(PractitionerFormDto practitionerFormDto, String opUser) {
        AssertUtils.error(practitionerFormDto.getTypeId() == null, "从业类型不能为空！");
        // 类型信息改走组装查询（登记表单、当前要不要登记都在从业配置表上），
        // 「要不要登记」判 registrationActive（配置行存在且未软删），旧 registration_enable 已不存在
        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(practitionerFormDto.getTypeId());
        AssertUtils.error(practitionerType == null, "从业类型不存在！");
        boolean registrationRequired = Boolean.TRUE.equals(practitionerType.getRegistrationActive());
        // 未开启登记的类型不算从业类型：既不能新增从业人员，也不能再维护其登记
        AssertUtils.error(!registrationRequired, "该从业类型未开启登记，暂不能办理从业登记！");
        AssertUtils.error(practitionerFormDto.getRegistration() == null, "登记信息不能为空！");
        AssertUtils.error(practitionerFormDto.getCompanyId() == null, "登记单位不能为空！");
        AssertUtils.error(!OpEnum.checkCode(opUser), "操作人不合法！");
        practitionerFormService.upsertPractitioner(practitionerFormDto, false);

        PractitionerRegistrationFormDto registration = practitionerFormDto.getRegistration();
        XhyPractitionerRegistration existRegistration = getExistRegistrationByPractitionerId(practitionerFormDto.getId());
        if (opUser.equals(OpEnum.PERSON.getCode()) && existRegistration != null) {
            AssertUtils.error(existRegistration.getAuditStatus() != 1, "提交失败，登记信息审核中，请耐心等待！");
        }
        if (registration.getStatus() && existRegistration != null) {
            AssertUtils.error(!existRegistration.getCompanyId().equals(practitionerFormDto.getCompanyId()), "提交失败，存在其他单位未注销的登记记录！");
        }
        if (opUser.equals(OpEnum.COMPANY_ADMIN.getCode()) && registration.getStatus() && StringUtils.isBlank(registration.getRegistrationNo())) {
            String registrationNo = incRegistrationNo(practitionerFormDto.getShId(), practitionerType.getId());
            registration.setRegistrationNo(registrationNo);
            XhyFormField field = formService.getFieldByProperty(practitionerType.getShId(), practitionerType.getRegistrationFormId(), REGISTRATION_NO.getFieldProperty());
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(field, fieldBo);
            fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(registrationNo)));
            registration.getFormAnswers().add(fieldBo);
        }
        XhyPractitionerRegistration registrationDb = new XhyPractitionerRegistration();
        BeanUtils.copyProperties(registration, registrationDb);
        registrationDb.setPractitionerId(practitionerFormDto.getId());
        registrationDb.setCompanyId(practitionerFormDto.getCompanyId());
        registrationDb.setAuditStatus(opUser.equals(OpEnum.PERSON.getCode()) ? 0 : 1);
        registrationDb.setUpdateTime(new Date());
        if (existRegistration != null && existRegistration.getStatus()) {
            registrationDb.setId(existRegistration.getId());
            registrationMapper.updateByPrimaryKeySelective(registrationDb);
        } else {
            registrationDb.setId(SequenceUtils.getLongSequence());
            registrationDb.setCreateTime(new Date());
            registrationDb.setShId(practitionerFormDto.getShId());
            registrationMapper.insertSelective(registrationDb);
        }
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(practitionerFormDto.getShId());
        answer.setRecordId(registrationDb.getId());
        answer.setAnswers(registration.getFormAnswers());
        answer.setFormId(practitionerType.getRegistrationFormId());
        formService.saveAnswers(answer, false);
    }

    private XhyPractitionerRegistration getExistRegistrationByPractitionerId(Long practitionerId) {
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.or().andEqualTo("practitionerId", practitionerId)
                .andEqualTo("status", 1).andNotEqualTo("auditStatus", -1)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("registration_time desc");
        return registrationMapper.selectByExampleLimitOne(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void registrationDepart(Long registrationId, Date departTime, Long companyId) {
        XhyPractitionerRegistration registrationDb = registrationMapper.selectByPrimaryKey(registrationId);
        AssertUtils.error(registrationDb == null, "登记信息不存在！");
        // 注销日期必填；缺失时给出业务提示，避免 beginOfDay(null) 抛 NPE
        AssertUtils.error(departTime == null, "注销时间不能为空！");
        AssertUtils.error(registrationDb.getRegistrationTime() != null
                && DateUtil.beginOfDay(departTime).before(DateUtil.beginOfDay(registrationDb.getRegistrationTime())), "注销时间不能早于登记时间！");
        AssertUtils.error(!registrationDb.getCompanyId().equals(companyId), "注销单位与登记单位不一致！");
        registrationDb.setDepartTime(departTime);
        registrationDb.setStatus(false);
        registrationDb.setUpdateTime(new Date());
        registrationMapper.updateByPrimaryKeySelective(registrationDb);
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(registrationDb.getPractitionerId());
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(typeIdOf(practitioner));
        formService.upsertStaticFieldAnswer(registrationDb.getShId(), typeInfo.getRegistrationFormId(), registrationId,
                DEPART_TIME, Collections.singletonList(new FormAnswerItem(DateUtil.format(departTime, "yyyy-MM-dd"))));
    }

    @Override
    public List<XhyPractitionerRegistration> getRegistrationByIds(List<Long> regIds) {
        if (CollUtil.isEmpty(regIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and().andIn("id", regIds).andEqualTo("deleted", 0)
                .andEqualTo("status", true)
                .andEqualTo("auditStatus", 1);
        return registrationMapper.selectByExample(example);
    }

    @Override
    public void deleteRegistration(Integer shId, List<Long> registrationId) {
        List<XhyPractitionerRegistration> registrationList = registrationId.stream().map(e -> {
            XhyPractitionerRegistration registration = new XhyPractitionerRegistration();
            registration.setId(e);
            registration.setDeleted(true);
            registration.setUpdateTime(new Date());
            return registration;
        }).collect(Collectors.toList());
        registrationMapper.batchUpdateSelective(registrationList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRegistration(PractitionerRegistrationFormDto registrationForm) {
        updateRegistration(registrationForm, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRegistration(PractitionerRegistrationFormDto registrationForm, Integer shId) {
        XhyPractitionerRegistration registration = shId == null
                ? registrationMapper.selectByPrimaryKey(registrationForm.getId())
                : registrationMapper.selectByPrimaryKeyWithTenant(registrationForm.getId(), shId);
        AssertUtils.error(registration == null, "登记信息不存在！");
        XhyPractitioner practitioner = shId == null
                ? practitionerMapper.selectByPrimaryKey(registration.getPractitionerId())
                : practitionerMapper.selectByPrimaryKeyWithTenant(registration.getPractitionerId(), shId);
        AssertUtils.error(practitioner == null, "未找到该从业人员！");
        ActorTypeVo typeInfo = shId == null
                ? practitionerTypeService.getTypeInfo(typeIdOf(practitioner))
                : practitionerTypeService.getTypeInfo(typeIdOf(practitioner), shId);

        checkRegistrationNo(registration.getId(), registrationForm.getRegistrationNo());
        BeanUtils.copyProperties(registrationForm, registration);
        registration.setUpdateTime(new Date());
        registrationMapper.updateByPrimaryKeySelective(registration);

        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setFormId(typeInfo.getRegistrationFormId());
        answer.setRecordId(registration.getId());
        answer.setAnswers(registrationForm.getFormAnswers());
        answer.setShId(practitioner.getShId());
        formService.saveAnswers(answer, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertRegistration(PractitionerRegistrationFormDto registrationFormDto, boolean needAudit, Long userId) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(registrationFormDto.getPractitionerId());
        AssertUtils.error(practitioner == null, "未找到该从业机构！");
        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(typeIdOf(practitioner));
        XhyPractitionerRegistration existRegistration = getExistRegistrationByPractitionerId(practitioner.getId());
        if (existRegistration != null && DateUtil.year(existRegistration.getRegistrationTime()) == DateUtil.year(registrationFormDto.getRegistrationTime())) {
            AssertUtils.error(existRegistration.getAuditStatus() == 1, "提交失败，年审已通过！");
            registrationFormDto.setId(existRegistration.getId());
        }
        XhyPractitionerRegistration registrationDb = new XhyPractitionerRegistration();
        BeanUtils.copyProperties(registrationFormDto, registrationDb);
        registrationDb.setAuditStatus(needAudit ? 0 : 1);
        registrationDb.setUpdateTime(new Date());
        registrationDb.setSubmitter(userId);
        if (registrationFormDto.getId() != null) {
            registrationMapper.updateByPrimaryKeySelective(registrationDb);
        } else {
            registrationDb.setId(SequenceUtils.getLongSequence());
            registrationDb.setCreateTime(new Date());
            registrationDb.setShId(practitioner.getShId());
            registrationMapper.insertSelective(registrationDb);
        }
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(practitioner.getShId());
        answer.setRecordId(registrationDb.getId());
        answer.setAnswers(registrationFormDto.getFormAnswers());
        answer.setFormId(practitionerType.getRegistrationFormId());
        formService.saveAnswers(answer, false);
    }

    @Override
    public Map<String, Object> getRegistrationsByPractitionerId(Integer shId, Long practitionerId, Integer page, Integer size) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null, "未找到从业信息！");
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(typeIdOf(practitioner));
        AssertUtils.error(typeInfo == null, "未找到从业类型！");
        PageHelper.startPage(page, size);
        List<PractitionerRegistrationVo> registrations;
        if (typeInfo.getSubjectType() == 1) {
            registrations = registrationMapper.getRegistrationByPractitionerId(shId, practitionerId,null);
        } else {
            registrations = registrationMapper.getCompanyRegistrationsByPractitionerId(shId, practitionerId);
        }
        Map<String, Object> map = new HashMap<>(2);
        map.put("list", registrations);
        map.put("typeName", typeInfo.getTypeName());
        map.put("registrationFormId", typeInfo.getRegistrationFormId());
        map.put("total", ((int) PageInfo.of(registrations).getTotal()));
        return map;
    }

    @Override
    public void auditCompanyRegistration(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId) {
        AssertUtils.error(auditStatus == null || Math.abs(auditStatus) != 1, "审核状态不合法！");
        XhyPractitionerRegistration registration = shId == null
                ? registrationMapper.selectByPrimaryKey(id)
                : registrationMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(registration == null, "未找到对应记录！");
        XhyPractitioner practitioner = shId == null
                ? practitionerMapper.selectByPrimaryKey(registration.getPractitionerId())
                : practitionerMapper.selectByPrimaryKeyWithTenant(registration.getPractitionerId(), shId);
        AssertUtils.error(practitioner == null, "未找到该从业机构！");
        checkManageBranchPermission(typeIdOf(practitioner), currentAdminBranch, shId);
        registration.setAuditStatus(auditStatus);
        registration.setAuditTime(new Date());
        registration.setReason(reason);
        registrationMapper.updateByPrimaryKeySelective(registration);
    }

    private void checkManageBranchPermission(Long typeId, Integer currentAdminBranch, Integer shId) {
        if (currentAdminBranch == null || currentAdminBranch <= 0) {
            return;
        }
        ActorTypeVo typeInfo = shId == null
                ? practitionerTypeService.getTypeInfo(typeId)
                : practitionerTypeService.getTypeInfo(typeId, shId);
        AssertUtils.error(typeInfo == null, "从业类型不存在！");
        AssertUtils.error(!Objects.equals(typeInfo.getManageBranchId(), currentAdminBranch), "无权审核该从业机构！");
    }

    @Override
    public Integer countPractitionerRegistration(Integer shId, Integer auditStatus, Integer practitionerType){
        return registrationMapper.countPractitionerRegistration(shId, auditStatus, practitionerType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyPractitionerRegistration saveApprovedRegistration(PractitionerFormDto practitionerFormDto) {
        AssertUtils.error(practitionerFormDto.getTypeId() == null, "从业类型不能为空！");
        AssertUtils.error(practitionerFormDto.getRegistration() == null, "登记信息不能为空！");
        AssertUtils.error(practitionerFormDto.getCompanyId() == null, "执业机构不能为空！");
        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(practitionerFormDto.getTypeId());
        AssertUtils.error(practitionerType == null, "从业类型不存在！");

        PractitionerRegistrationFormDto registration = practitionerFormDto.getRegistration();
        XhyPractitionerRegistration registrationDb = new XhyPractitionerRegistration();
        BeanUtils.copyProperties(registration, registrationDb);
        registrationDb.setPractitionerId(practitionerFormDto.getId());
        registrationDb.setCompanyId(practitionerFormDto.getCompanyId());
        registrationDb.setAuditStatus(1);
        registrationDb.setStatus(true);
        registrationDb.setUpdateTime(new Date());
        if (StringUtils.isBlank(registrationDb.getRegistrationNo())) {
            String registrationNo = incRegistrationNo(practitionerFormDto.getShId(), practitionerType.getId());
            registrationDb.setRegistrationNo(registrationNo);
            if (StringUtils.isNotBlank(registrationNo)) {
                FormFieldBo registrationNoField = registration.getFormAnswers().stream()
                        .filter(item -> REGISTRATION_NO.getFieldProperty().equals(item.getFieldProperty()))
                        .findFirst()
                        .orElse(null);
                if (registrationNoField != null) {
                    registrationNoField.setAnswerItems(Collections.singletonList(new FormAnswerItem(registrationNo)));
                } else {
                    XhyFormField field = formService.getFieldByProperty(practitionerType.getShId(), practitionerType.getRegistrationFormId(), REGISTRATION_NO.getFieldProperty());
                    if (field != null) {
                        FormFieldBo fieldBo = new FormFieldBo();
                        BeanUtils.copyProperties(field, fieldBo);
                        fieldBo.setAnswerItems(Collections.singletonList(new FormAnswerItem(registrationNo)));
                        registration.getFormAnswers().add(fieldBo);
                    }
                }
            }
        }
        XhyPractitionerRegistration existRegistration = getExistRegistrationByPractitionerId(practitionerFormDto.getId());
        if (existRegistration != null && Boolean.TRUE.equals(existRegistration.getStatus())) {
            registrationDb.setId(existRegistration.getId());
            registrationMapper.updateByPrimaryKeySelective(registrationDb);
        } else {
            registrationDb.setId(SequenceUtils.getLongSequence());
            registrationDb.setCreateTime(new Date());
            registrationDb.setShId(practitionerFormDto.getShId());
            registrationMapper.insertSelective(registrationDb);
        }

        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(practitionerFormDto.getShId());
        answer.setRecordId(registrationDb.getId());
        answer.setAnswers(registration.getFormAnswers());
        answer.setFormId(practitionerType.getRegistrationFormId());
        formService.saveAnswers(answer, false);
        return registrationDb;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public XhyPractitionerRegistration updateApprovedRegistration(PractitionerFormDto practitionerFormDto, Long registrationId) {
        AssertUtils.error(registrationId == null, "原登记信息不存在！");
        AssertUtils.error(practitionerFormDto.getTypeId() == null, "从业类型不能为空！");
        AssertUtils.error(practitionerFormDto.getRegistration() == null, "登记信息不能为空！");
        AssertUtils.error(practitionerFormDto.getCompanyId() == null, "执业机构不能为空！");

        XhyPractitionerRegistration registrationDb = registrationMapper.selectByPrimaryKey(registrationId);
        AssertUtils.error(registrationDb == null || Boolean.TRUE.equals(registrationDb.getDeleted()), "登记信息不存在！");

        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(practitionerFormDto.getTypeId());
        AssertUtils.error(practitionerType == null, "从业类型不存在！");

        PractitionerRegistrationFormDto registration = practitionerFormDto.getRegistration();
        String originRegistrationNo = registrationDb.getRegistrationNo();
        Date originRegistrationTime = registrationDb.getRegistrationTime();
        BeanUtils.copyProperties(registration, registrationDb);
        registrationDb.setId(registrationId);
        registrationDb.setPractitionerId(practitionerFormDto.getId());
        registrationDb.setCompanyId(practitionerFormDto.getCompanyId());
        registrationDb.setAuditStatus(1);
        registrationDb.setStatus(true);
        registrationDb.setDepartTime(null);
        registrationDb.setRegistrationNo(originRegistrationNo);
        registrationDb.setRegistrationTime(originRegistrationTime);
        registrationDb.setUpdateTime(new Date());
        registrationMapper.updateByPrimaryKeySelective(registrationDb);

        List<FormFieldBo> answerList = registration.getFormAnswers();
        if (answerList != null) {
            answerList.stream()
                    .filter(item -> REGISTRATION_NO.getFieldProperty().equals(item.getFieldProperty()))
                    .findFirst()
                    .ifPresent(field -> field.setAnswerItems(Collections.singletonList(new FormAnswerItem(originRegistrationNo))));
            answerList.removeIf(item -> DEPART_TIME.getFieldProperty().equals(item.getFieldProperty()));
        }

        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(practitionerFormDto.getShId());
        answer.setRecordId(registrationDb.getId());
        answer.setAnswers(answerList);
        answer.setFormId(practitionerType.getRegistrationFormId());
        formService.saveAnswers(answer, false);
        return registrationDb;
    }

    private void checkRegistrationNo(Long id, String registrationNo) {
        if (StringUtils.isBlank(registrationNo)) {
            return;
        }
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        Example.Criteria criteria = example.or().andEqualTo("registrationNo", registrationNo).andEqualTo("deleted", 0);
        if (id != null) {
            criteria.andNotEqualTo("id", id);
        }
        XhyPractitionerRegistration registration = registrationMapper.selectByExampleLimitOne(example);
        AssertUtils.error(registration != null, "登记编号已存在！");
    }
}
