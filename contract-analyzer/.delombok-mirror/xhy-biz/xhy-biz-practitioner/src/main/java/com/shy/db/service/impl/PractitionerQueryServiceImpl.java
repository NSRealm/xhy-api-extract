package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.PractitionerRegistrationFormDto;
import com.shy.common.entity.FormOption;
import com.shy.common.util.AssertUtils;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.dao.XhyPractitionerRegistrationMapper;
import com.shy.db.dao.XhyPractitionerTypeConfigMapper;
import com.shy.db.entity.XhyCompany;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyActorTypeRef;
import com.shy.db.entity.XhyPractitioner;
import com.shy.db.entity.XhyPractitionerRegistration;
import com.shy.db.vo.ActorTypeVo;
import com.shy.db.service.ActorTypeRefService;
import com.shy.db.service.CompanyService;
import com.shy.db.service.FormQueryService;
import com.shy.db.service.PractitionerQueryService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static com.shy.common.enums.StaticFieldPool.REGISTRATION_TYPE;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PractitionerQueryServiceImpl implements PractitionerQueryService {

    @Autowired
    private XhyPractitionerMapper practitionerMapper;
    // 从业类型读查询（原经 PractitionerTypeService 透传，此处直查 mapper）
    // 类型拆表后改查「从业配置表」的组装查询（基础类型左连配置 + 证书名），
    // 因为 registrationActive / 各表单 id / 证书 / 管理机构都在配置表那一侧
    @Autowired
    private XhyPractitionerTypeConfigMapper practitionerTypeConfigMapper;
    // 从业登记只读查询（#4049 环5：原 PractitionerRegistrationService 的只读方法下沉到本服务）
    @Autowired
    private XhyPractitionerRegistrationMapper registrationMapper;
    // 主体↔类型归属（归属表在主体域，读写统一走它的 Service，不再直连 Mapper）
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    // 表单只读面（mapper-only）：替代对整张 FormService 的依赖（#4049）
    @Autowired
    private FormQueryService formQueryService;
    // 单位域（actor 为底层域，按口径直调其 Service，不再经 SPI）
    @Autowired
    private CompanyService companyService;

    @Override
    public List<PractitionerInfo> getPractitionerInfoBySubjectId(Integer shId, Long subjectId, Integer subjectType) {
        return practitionerMapper.getPractitionerInfoBySubjectId(shId, subjectId, subjectType);
    }

    @Override
    public Map<Long, List<PractitionerInfo>> getCompanyPractitionerType(Integer shId, List<Long> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<PractitionerInfo> typeList = practitionerMapper.getCompanyPractitionerType(shId, companyIds);
        return typeList.stream().collect(Collectors.groupingBy(PractitionerInfo::getCompanyId));
    }

    @Override
    public List<Long> getApprovedSubjectIds(Integer shId, Long typeId, Integer subjectType) {
        return practitionerMapper.getApprovedSubjectIds(shId, typeId, subjectType);
    }

    @Override
    public ActorTypeVo getTypeInfo(Long practitionerType) {
        // 按 id 也要走组装查询 —— registrationActive（当前要不要登记）、各表单 id、
        // 证书、管理机构都在从业配置表上，只查基础类型表读不到。
        if (practitionerType == null) {
            return null;
        }
        return practitionerTypeConfigMapper.getTypeInfo(practitionerType);
    }

    @Override
    public XhyPractitionerRegistration getEffectiveRegistration(Long practitionerId) {
        // 与 PractitionerRegistrationServiceImpl#getEffectiveRegistration 逐字一致
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.or().andEqualTo("practitionerId", practitionerId)
                .andEqualTo("status", 1).andEqualTo("auditStatus", 1)
                .andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc");
        return registrationMapper.selectByExampleLimitOne(example);
    }

    @Override
    public List<XhyPractitioner> findPractitionerByIds(List<Long> practitionerIds) {
        // 与 PractitionerFormServiceImpl#findPractitionerByIds 逐字一致（沿用原实现用登记实体构造 example 的写法）
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and().andIn("id", practitionerIds).andEqualTo("deleted", false);
        return practitionerMapper.selectByExample(example);
    }

    @Override
    public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId) {
        return practitionerDetail(shId, practitionerId, true);
    }

    @Override
    public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId, boolean includePendingAnswers) {
        // 与 PractitionerFormServiceImpl#practitionerDetail 逐字一致，仅把 formService 的只读调用换成 FormQueryService
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null, "该从业人员不存在！");
        // 从业记录不再自带 type / subject_id，归属统一从关联表取（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = refOf(practitioner);
        Long typeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
        ActorTypeVo practitionerType = practitionerTypeConfigMapper.getTypeInfo(typeId);
        AssertUtils.error(practitionerType == null, "从业类型不存在！");
        PractitionerFormDto practitionerFormDto = new PractitionerFormDto();
        BeanUtils.copyProperties(practitioner, practitionerFormDto);
        // 实体已删列 → copyProperties 拷不到这两个字段，显式从关联行回填，保证对外字段口径不变
        practitionerFormDto.setTypeId(typeId);
        practitionerFormDto.setSubjectId(actorTypeRef == null ? null : actorTypeRef.getSubjectId());
        XhyGlobalFormConfig formConfig = formQueryService.getGlobalFormConfig(shId);

        List<FormFieldBo> formAnswers = getPractitionerFormAnswers(formConfig, practitionerType, actorTypeRef);
        boolean pendingFormAnswers = false;
        if (includePendingAnswers && Objects.equals(practitionerType.getSubjectType(), 2)
                && Objects.equals(practitioner.getAuditStatus(), 0)) {
            List<FormFieldBo> pendingAnswers = loadPendingPractitionerAnswers(practitioner.getShId(),
                    practitionerType.getFormId(), practitioner.getId());
            if (CollUtil.isNotEmpty(pendingAnswers)) {
                formAnswers = pendingAnswers;
                pendingFormAnswers = true;
            }
        }
        practitionerFormDto.setFormAnswers(formAnswers);
        practitionerFormDto.setPendingFormAnswers(pendingFormAnswers);
        practitionerFormDto.setCertId(practitionerType.getCertId());
        practitionerFormDto.setTypeName(practitionerType.getTypeName());
        return practitionerFormDto;
    }

    /** 引用字段答案 + 表单全部字段答案（原 PractitionerFormServiceImpl 同名私有方法，formService 调用换 FormQueryService） */
    private List<FormFieldBo> getPractitionerFormAnswers(XhyGlobalFormConfig formConfig, ActorTypeVo practitionerType, XhyActorTypeRef actorTypeRef) {
        XhyFormAnswer subjectAnswer = formQueryService.getAnsByRecordIdLimitOne(formConfig.getId(), practitionerType.getSubjectType() == 1 ?
                formConfig.getUserPool() : formConfig.getCompanyPool(), actorTypeRef == null ? null : actorTypeRef.getSubjectId());
        Map<String, List<FormAnswerItem>> answerMap = subjectAnswer.answerKeyItemMap();
        List<XhyFormField> fieldList = formQueryService.getFields(formConfig.getId(), practitionerType.getFormId(), false);
        return fieldList.stream().map(e -> {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, fieldBo);
            fieldBo.setAnswerId(subjectAnswer.getId());
            fieldBo.setAnswerItems(answerMap.get(e.getAnswerMapKey()));
            return fieldBo;
        }).collect(Collectors.toList());
    }

    private List<FormFieldBo> loadPendingPractitionerAnswers(Integer shId, Long formId, Long practitionerId) {
        return loadPendingPractitionerAnswerRecords(shId, formId, practitionerId).stream()
                .flatMap(answer -> answer.getAnswers().stream())
                .collect(Collectors.toList());
    }

    private List<XhyFormAnswer> loadPendingPractitionerAnswerRecords(Integer shId, Long formId, Long practitionerId) {
        if (shId == null || formId == null || practitionerId == null) {
            return Collections.emptyList();
        }
        return formQueryService.getAnsByRecordIdExact(shId, formId, practitionerId);
    }

    @Override
    public PractitionerFormDto getRegistrationDetail(Long regId) {
        // 与 PractitionerRegistrationServiceImpl#getRegistrationDetail 逐字一致：
        // 内部对 practitionerDetail 的调用由跨类回调改为本类自调用，formService 只读调用换 FormQueryService
        XhyPractitionerRegistration registration = registrationMapper.selectByPrimaryKey(regId);
        AssertUtils.error(registration == null, "登记信息不存在！");
        PractitionerFormDto practitionerFormDto = practitionerDetail(registration.getShId(), registration.getPractitionerId());
        ActorTypeVo practitionerType = practitionerTypeConfigMapper.getTypeInfo(practitionerFormDto.getTypeId());
        XhyFormAnswer formAnswer = formQueryService.getAnsByRecordIdLimitOne(registration.getShId(), practitionerType.getRegistrationFormId(), registration.getId());
        PractitionerRegistrationFormDto registrationFormDto = new PractitionerRegistrationFormDto();
        BeanUtils.copyProperties(registration, registrationFormDto);
        fillRegistrationDisplayFields(registrationFormDto, practitionerType);
        registrationFormDto.setFormAnswers(formAnswer == null ? Collections.emptyList() : formAnswer.getAnswers());
        practitionerFormDto.setRegistration(registrationFormDto);
        return practitionerFormDto;
    }

    private void fillRegistrationDisplayFields(PractitionerRegistrationFormDto registrationFormDto, ActorTypeVo practitionerType) {
        XhyCompany company = companyService.findById(registrationFormDto.getCompanyId(), false);
        registrationFormDto.setCompanyName(company == null ? null : company.getCompanyName());
        registrationFormDto.setRegistrationTypeName(getRegistrationTypeName(practitionerType, registrationFormDto.getRegistrationType()));
    }

    private String getRegistrationTypeName(ActorTypeVo practitionerType, Integer registrationType) {
        if (practitionerType == null || registrationType == null) {
            return null;
        }
        XhyFormField field = formQueryService.getFieldByProperty(practitionerType.getShId(), practitionerType.getRegistrationFormId(),
                REGISTRATION_TYPE.getFieldProperty());
        if (field == null || CollUtil.isEmpty(field.getOption())) {
            return null;
        }
        return field.getOption().stream()
                .filter(option -> Objects.equals(option.getId(), registrationType))
                .map(FormOption::getT)
                .findFirst()
                .orElse(null);
    }

    @Override
    public XhyActorTypeRef getActorTypeRef(Long practitionerId) {
        // 关联行与从业记录共享 id，所以直接用从业记录 id 查即可
        return actorTypeRefService.getById(practitionerId);
    }

    /** 取从业记录对应的归属行（关联行与从业记录共享 id）；单条场景用，列表场景走 {@link #getActorTypeRefMap} 批量取 */
    private XhyActorTypeRef refOf(XhyPractitioner practitioner) {
        return practitioner == null ? null : getActorTypeRef(practitioner.getId());
    }

    @Override
    public Map<Long, XhyActorTypeRef> getActorTypeRefMap(Collection<Long> practitionerIds) {
        // 去重、过滤空值、分批都由 ActorTypeRefService 负责（集合可能超过 1000）
        return actorTypeRefService.mapByIds(practitionerIds);
    }
}
