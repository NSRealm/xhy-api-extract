package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.lang.Pair;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.FormAnswerUtils;
import com.shy.common.util.FormDateUtils;
import com.shy.common.util.MobileCoverUtil;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.dao.XhyPractitionerRegistrationMapper;
import com.shy.db.dao.ZpUserModifyLogMapper;
import com.shy.db.bo.PractitionerApplyBo;
import com.shy.db.dto.CertWithFields;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.spi.form.BizFieldAnswerSpi;
import com.shy.db.vo.ActorTypeResp;
import com.shy.db.vo.PractitionerQualificationCertVo;
import com.shy.db.vo.PractitionerCertDisplayFieldVo;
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

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.UPDATE_PRACTITIONER_FIELD;
import static com.shy.common.enums.StaticFieldPool.*;

@Service
public class PractitionerFormServiceImpl implements PractitionerFormService {

    @Autowired
    private XhyPractitionerMapper practitionerMapper;
    // 主体↔类型归属（归属表在主体域，读写统一走它的 Service，不再直连 Mapper）
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    @Autowired
    private XhyPractitionerRegistrationMapper registrationMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Resource
    private CompanyService companyService;
    @Resource
    private UserService userService;
    @Resource
    private ZpUserModifyLogMapper userModifyLogMapper;
    // 表单只读面（mapper-only）：替代对整张 FormService 的只读依赖（#4049）
    @Autowired
    private FormQueryService formQueryService;
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Autowired
    private PractitionerTypeService practitionerTypeService;
    @Autowired
    private PractitionerEquipmentService practitionerEquipmentService;
    @Autowired
    private CertTemplateService certTemplateService;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private BizFieldAnswerSpi bizFieldAnswerSpi;

    @Override
    public Map<Long, XhyPractitioner> getPractitionerInfoBySubjectIds(List<Long> subjectIds, Long practitionerType) {
        List<XhyPractitioner> practitionerList = getEffectivePractitionerBySubjectIds(subjectIds, practitionerType);
        // 主体 id 归属在关联表 —— 批量取关联行（与从业记录共享 id）后按主体 id 归组，对外口径不变
        Map<Long, XhyActorTypeRef> refMap = practitionerQueryService.getActorTypeRefMap(
                practitionerList.stream().map(XhyPractitioner::getId).collect(Collectors.toList()));
        return practitionerList.stream()
                .filter(e -> refMap.containsKey(e.getId()))
                .collect(Collectors.toMap(e -> refMap.get(e.getId()).getSubjectId(), e -> e, (a, b) -> a));
    }

    /**
     * 批量插入从业记录。
     * <p>
     * ⚠️ 本方法**只写 xhy_practitioner**，不建归属行。从业记录已无 {@code type} / {@code subject_id}
     * 列，所以只走这里会让这批记录**失去类型归属**。新增从业记录请用
     * {@link #upsertPractitioner}（它先 upsert 关联行 `xhy_actor_type_ref` 并复用同一个 id）。
     * 目前调用方只有导入（自己在同一个循环里批量建关联行）与 {@code PractitionerService} 的门面透传（无外部调用）。
     */
    @Override
    public void batchInsert(List<XhyPractitioner> addList) {
        if (addList.isEmpty()) {
            return;
        }
        practitionerMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
    }

    @Override
    public void batchUpdate(List<XhyPractitioner> updateList) {
        if (updateList.isEmpty()) {
            return;
        }
        practitionerMapper.batchUpdateSelective(updateList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removePractitioner(List<Long> id) {
        removePractitioner(id, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removePractitioner(List<Long> id, Integer shId) {
        if (shId != null) {
            // 只允许移除当前租户下的从业记录，过滤掉其他租户 id
            id = id.stream()
                    .filter(practitionerId -> practitionerMapper.selectByPrimaryKeyWithTenant(practitionerId, shId) != null)
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(id)) {
                return;
            }
        }
        List<XhyPractitioner> practitionerList = id.stream().map(e -> {
            XhyPractitioner practitioner = new XhyPractitioner();
            practitioner.setId(e);
            practitioner.setDeleted(true);
            practitioner.setUpdateTime(new Date());
            return practitioner;
        }).collect(Collectors.toList());
        practitionerMapper.batchUpdateSelective(practitionerList);

        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and().andIn("practitionerId",id).andEqualTo("deleted", 0);
        XhyPractitionerRegistration registration = new XhyPractitionerRegistration();
        registration.setDeleted(true);
        registration.setUpdateTime(new Date());
        registrationMapper.updateByExampleSelective(registration, example);
        practitionerEquipmentService.removeByPractitionerIds(id);
    }

    @Override
    public List<PractitionerInfo> searchCompanyPractitioner(Integer shId, String companyName) {
        XhyCompany company = companyService.getExistByCompanyName(shId, companyName);
        AssertUtils.error(company == null, "暂无单位信息！");

        //获取已审核的记录
        List<XhyPractitioner> practitioners = getPractitionerInfos(shId, company.getId(), 1);
        AssertUtils.error(CollUtil.isEmpty(practitioners), "暂无执业机构信息！");

        List<ActorTypeResp> typeList = practitionerTypeService.getTypeList(shId, 2);
        Map<Long, ActorTypeResp> typeMap = typeList.stream().collect(Collectors.toMap(ActorTypeResp::getId, e -> e));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);

        // 从业记录不再自带 type —— 批量取关联行后按类型过滤（原实现直接读 e.getTypeId()）
        Map<Long, XhyActorTypeRef> refMap = practitionerQueryService.getActorTypeRefMap(
                practitioners.stream().map(XhyPractitioner::getId).collect(Collectors.toList()));

        return practitioners.stream().filter(e -> refMap.containsKey(e.getId())
                && typeMap.containsKey(refMap.get(e.getId()).getTypeId())).map(e -> {
            ActorTypeResp type = typeMap.get(refMap.get(e.getId()).getTypeId());
            // 复用只读服务的从业详情（原私有 getPractitionerFormAnswers 已下沉，同一口径不再两处维护）
            List<FormFieldBo> formAnswers = practitionerQueryService.practitionerDetail(shId, e.getId(), false).getFormAnswers();
            List<Long> showFieldIds = dynamicFieldShowService.getShowFieldIds(shId, type.getFormId(), 1);
            Map<String, Pair<String, String>> map = formAnswers.stream()
                    .filter(f -> showFieldIds.contains(f.getId()))
                    .collect(Collectors.toMap(FormFieldBo::getFieldName, x -> new Pair<>(x.getParamType(), x.getAnswer())));

            PractitionerInfo practitionerInfo = new PractitionerInfo();
            practitionerInfo.setId(e.getId());
            practitionerInfo.setFieldValueMap(map);
            practitionerInfo.setTypeName(type.getTypeName());

            return practitionerInfo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveByApply(PractitionerApplyBo applyBo, List<FormFieldBo> answerList) {
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(applyBo.getPractitionerType());
        if (typeInfo == null) {
            return;
        }
        List<XhyFormField> fields = formService.getFields(applyBo.getShId(), typeInfo.getFormId(), false);
        Map<String, List<FormAnswerItem>> ansMap = answerList.stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        List<FormFieldBo> fieldBoList = fields.stream().map(e -> {
            FormFieldBo fieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, fieldBo);
            fieldBo.setAnswerItems(ansMap.get(e.getAnswerMapKey()));
            return fieldBo;
        }).collect(Collectors.toList());
        PractitionerFormDto practitionerInfo = new PractitionerFormDto();
        practitionerInfo.setTypeId(applyBo.getPractitionerType());
        practitionerInfo.setFormAnswers(fieldBoList);
        practitionerInfo.setShId(applyBo.getShId());
        practitionerInfo.setSubjectId(applyBo.getSubjectId());
        upsertPractitioner(practitionerInfo, false);
    }

    @Override
    public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId) {
        return practitionerDetail(shId, practitionerId, true);
    }

    @Override
    public PractitionerFormDto practitionerDetail(Integer shId, Long practitionerId, boolean includePendingAnswers) {
        // 实现已下沉到 PractitionerQueryService（mapper-only + FormQueryService 只读面），此处保留对外方法做转发（#4049 环5）
        return practitionerQueryService.practitionerDetail(shId, practitionerId, includePendingAnswers);
    }

    @Override
    public List<PractitionerQualificationCertVo> listQualificationCerts(Integer shId, Long practitionerId) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()), "从业信息不存在");
        AssertUtils.error(!shId.equals(practitioner.getShId()), "无权操作该从业信息");

        // 类型与主体归属改从关联表取（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitionerId);
        Long subjectId = actorTypeRef == null ? null : actorTypeRef.getSubjectId();
        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(actorTypeRef == null ? null : actorTypeRef.getTypeId());
        AssertUtils.error(practitionerType == null, "从业类型不存在");
        if (practitionerType.getCertId() == null || practitionerType.getCertId() <= 0) {
            return Collections.emptyList();
        }

        List<Integer> certIds = Collections.singletonList(practitionerType.getCertId());
        List<ZpMemberCert> memberCerts;
        if (Objects.equals(practitionerType.getSubjectType(), 2)) {
            memberCerts = memberCertService.getMemberCertsByCompanyId(shId, subjectId, certIds);
        } else {
            memberCerts = memberCertService.getMemberCertsByUserId(shId, subjectId, certIds, null, null);
        }
        if (CollUtil.isNotEmpty(memberCerts)) {
            ZpCert cert = certTemplateService.getCertByIds(certIds).get(practitionerType.getCertId());
            if (cert != null) {
                memberCerts.forEach(item -> item.setCertName(cert.getCertName()));
            }
        }

        List<ZpMemberCert> qualificationCerts = memberCerts.stream()
                .filter(cert -> Objects.equals(cert.getAuditStatus(), 1))
                .limit(10)
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(qualificationCerts)) {
            return Collections.emptyList();
        }

        ZpCert certTemplate = certTemplateService.getCertByIds(certIds).get(practitionerType.getCertId());
        Map<Long, XhyFormAnswer> answerMap = Collections.emptyMap();
        if (certTemplate != null) {
            List<Long> mcIds = qualificationCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
            answerMap = formService.getAnsByRecordIds(shId, certTemplate.getFormId(), mcIds).stream()
                    .collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
        }

        Map<Long, XhyFormAnswer> certAnswerMap = answerMap;
        return qualificationCerts.stream()
                .map(memberCert -> {
                    PractitionerQualificationCertVo vo = toQualificationCertVo(memberCert);
                    vo.setDisplayFields(buildCertDisplayFields(certAnswerMap.get(memberCert.getId())));
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private List<PractitionerCertDisplayFieldVo> buildCertDisplayFields(XhyFormAnswer formAnswer) {
        if (formAnswer == null || CollUtil.isEmpty(formAnswer.getAnswers())) {
            return Collections.emptyList();
        }
        return formAnswer.getAnswers().stream()
                .filter(field -> !"certImg".equals(field.getFieldProperty())
                        && !FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType())
                        && StringUtils.isNotBlank(field.getFieldName()))
                .map(field -> {
                    PractitionerCertDisplayFieldVo vo = new PractitionerCertDisplayFieldVo();
                    vo.setId(field.getId());
                    vo.setFieldName(field.getFieldName());
                    vo.setParamType(field.getParamType());
                    String answer = FormAnswerUtils.getAnswer(field.getAnswerItems());
                    if (StringUtils.isBlank(answer)) {
                        answer = StringUtils.defaultString(field.getAnswer());
                    }
                    // 日期字段的「至今」约定值输出展示文案（该 VO 不带字段配置，前端无法自行映射）
                    vo.setAnswer(FormDateUtils.displayAnswer(answer, field.getParamType(), field.getFormParamLimit()));
                    return vo;
                })
                .collect(Collectors.toList());
    }

    private PractitionerQualificationCertVo toQualificationCertVo(ZpMemberCert memberCert) {
        PractitionerQualificationCertVo vo = new PractitionerQualificationCertVo();
        vo.setMcId(memberCert.getId());
        vo.setCertId(memberCert.getCertId());
        vo.setCertName(memberCert.getCertName());
        vo.setAwardTime(memberCert.getAwardTime());
        vo.setCertImg(extractFirstCertImg(memberCert.getCertImg()));
        return vo;
    }

    private String extractFirstCertImg(String certImg) {
        if (StringUtils.isBlank(certImg)) {
            return "";
        }
        int commaIndex = certImg.indexOf(',');
        return commaIndex > 0 ? certImg.substring(0, commaIndex) : certImg;
    }

    @Override
    public CertWithFields permitListWithPractitionerInfo(Integer shId, Integer certId, Long practitionerId) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null || Boolean.TRUE.equals(practitioner.getDeleted()), "从业机构不存在");
        AssertUtils.error(!shId.equals(practitioner.getShId()), "无权操作该从业机构");

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        // 主体 id 归属在关联表（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitionerId);
        XhyFormAnswer companyAnswer = formService.getAnsByRecordIdLimitOne(formConfig.getId(),
                formConfig.getCompanyPool(), actorTypeRef == null ? null : actorTypeRef.getSubjectId());
        AssertUtils.error(companyAnswer == null, "未找到机构信息");

        List<FormFieldBo> fieldAnswers = companyAnswer.getAnswers().stream()
                .filter(e -> CollUtil.isNotEmpty(e.getAnswerItems()))
                .collect(Collectors.toList());

        CertWithFields dto = certTemplateService.getPermitList(certId, false);
        Map<String, List<FormAnswerItem>> answerMap = fieldAnswers.stream()
                .collect(Collectors.toMap(FormFieldBo::uniqueKey, FormFieldBo::getAnswerItems, (a, b) -> a));
        dto.getFields().forEach(field -> {
            List<FormAnswerItem> answerItems = answerMap.get(field.uniqueKey());
            field.setAnswerItems(answerItems);
            field.setDefaultValue(FormAnswerUtils.getAnswer(answerItems));
        });
        return dto;
    }

    private void checkUniqFlag(PractitionerFormDto practitionerFormDto, ActorTypeVo typeInfo, boolean needAudit) {
        //过滤出引用自主体的字段
        List<FormFieldBo> subjectFormAnswers = practitionerFormDto.getFormAnswers().stream()
                .filter(e -> e.getRefId() > 0).peek(e -> e.setId(e.getRefId())).collect(Collectors.toList());
        if (typeInfo.getSubjectType() == 1) {
            UserFormDto userFormDto = new UserFormDto();
            userFormDto.setFormAnswers(subjectFormAnswers);
            userFormDto.fillPropertyValues();
            userFormDto.setCompanyId(practitionerFormDto.getCompanyId());
            userFormDto.setShId(practitionerFormDto.getShId());
            AssertUtils.error(StringUtils.isBlank(userFormDto.getIdCard()) && StringUtils.isBlank(userFormDto.getMobile()), "身份证/手机号码不能为空！");
            userService.updatePersonInfo(userFormDto, needAudit ? OpEnum.COMPANY_ADMIN.getCode() : OpEnum.SYSTEM_ADMIN.getCode(), true, true);
            AssertUtils.error(practitionerFormDto.getSubjectId() != null && !userFormDto.getUserId().equals(practitionerFormDto.getSubjectId()),
                    "提交失败，身份信息与系统已有数据不一致！");
            practitionerFormDto.setSubjectId(userFormDto.getUserId());
        } else {
            CompanyFormDto companyFormDto = new CompanyFormDto();
            companyFormDto.setFormAnswers(subjectFormAnswers);
            companyFormDto.fillPropertyValues();
            companyFormDto.setShId(practitionerFormDto.getShId());
            AssertUtils.error(StringUtils.isBlank(companyFormDto.getCompanyName()), "单位名称不能为空！");
            companyService.upsertCompanyInfo(companyFormDto, OpEnum.PERSON.getCode());
            syncClearedCompanySourceFields(companyFormDto.getCompanyId(), subjectFormAnswers);

            AssertUtils.error(practitionerFormDto.getSubjectId() != null && !companyFormDto.getCompanyId().equals(practitionerFormDto.getSubjectId()),
                    "提交失败，身份信息与系统已有数据不一致！");
            practitionerFormDto.setSubjectId(companyFormDto.getCompanyId());
        }
    }

    private void syncClearedCompanySourceFields(Long companyId, List<FormFieldBo> subjectFormAnswers) {
        subjectFormAnswers.stream()
                .filter(answer -> CollUtil.isEmpty(answer.getAnswerItems()))
                .forEach(answer -> {
                    // 空答案表示用户主动清空，不能让单位主表的 selective update 保留旧值。
                    SingleFieldAnswer fieldAnswer = new SingleFieldAnswer();
                    fieldAnswer.setFieldId(answer.getId());
                    fieldAnswer.setRecordId(companyId);
                    fieldAnswer.setAnswers(Collections.emptyList());
                    bizFieldAnswerSpi.updateBizFieldAnswer(fieldAnswer, false);
                });
    }


    /**
     * 建/恢复「主体 ↔ 类型」归属行，返回它的 id（= 从业记录的 id）。
     * <p>
     * 具体规则（去重口径、软删行的恢复、id 与从业记录共享）都在主体域的
     * {@link com.shy.db.service.ActorTypeRefService#upsert} 里，这里只是转调 ——
     * 归属表只允许有一个写入口，避免各处再实现一遍去重。
     */
    private Long upsertActorTypeRef(Integer shId, Integer subjectType, Long subjectId, Long typeId) {
        return actorTypeRefService.upsert(shId, subjectType, subjectId, typeId);
    }

    private void preparePendingCompanyAudit(PractitionerFormDto practitionerFormDto) {
        Long companyId = practitionerFormDto.getSubjectId() != null
                ? practitionerFormDto.getSubjectId() : practitionerFormDto.getCompanyId();
        AssertUtils.error(companyId == null, "单位信息不存在！");
        XhyCompany company = companyService.findById(companyId, false);
        AssertUtils.error(company == null || !Objects.equals(company.getShId(), practitionerFormDto.getShId()), "单位信息不存在！");
        AssertUtils.error(CollUtil.isEmpty(practitionerFormDto.getFormAnswers()), "表单答案不能为空！");
        String companyName = practitionerFormDto.getFormAnswers().stream()
                .filter(answer -> COMPANY_NAME.getFieldProperty().equals(answer.getFieldProperty()))
                .map(FormFieldBo::getAnswerItems)
                .filter(CollUtil::isNotEmpty)
                .map(FormAnswerUtils::getAnswer)
                .findFirst()
                .orElse(null);
        AssertUtils.error(StringUtils.isBlank(companyName), "单位名称不能为空！");
        practitionerFormDto.setSubjectId(companyId);
    }

    private void savePendingPractitionerAnswers(PractitionerFormDto practitionerFormDto, ActorTypeVo typeInfo) {
        Set<Long> subFormIds = collectSubFormIds(practitionerFormDto.getShId(), practitionerFormDto.getFormAnswers().stream()
                .filter(this::isSubForm)
                .map(this::getSubmittedSubFormId)
                .collect(Collectors.toList()));
        deleteFormAnswers(practitionerFormDto.getShId(), practitionerFormDto.getId(), subFormIds);

        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setShId(practitionerFormDto.getShId());
        formAnswer.setFormId(typeInfo.getFormId());
        formAnswer.setRecordId(practitionerFormDto.getId());
        formAnswer.setAnswers(practitionerFormDto.getFormAnswers());
        formService.saveAnswers(formAnswer, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsertPractitioner(PractitionerFormDto practitionerFormDto, boolean needAudit) {
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(practitionerFormDto.getTypeId());
        AssertUtils.error(typeInfo == null, "该从业类型不存在！");
        boolean pendingCompanyAudit = needAudit && Objects.equals(typeInfo.getSubjectType(), 2);
        if (pendingCompanyAudit) {
            preparePendingCompanyAudit(practitionerFormDto);
        } else {
            //检验从业主体的唯一性
            checkUniqFlag(practitionerFormDto, typeInfo, needAudit);
        }
        // 1) 先 upsert 归属行（主体↔类型），拿到（或复用）**同一个 id** —— 之后从业记录与它共享 id。
        //    归属行的存在与审核状态无关（撤审/离库/退会都不软删）；只有"这个主体不再属于这个类型"才软删。
        Integer subjectType = Objects.equals(typeInfo.getSubjectType(), 2) ? 2 : 1;
        Long practitionerId = upsertActorTypeRef(practitionerFormDto.getShId(), subjectType,
                practitionerFormDto.getSubjectId(), typeInfo.getId());

        // 2) 再按该 id upsert 从业记录（原来是"按 subject_id + type 反查从业记录"，现在归属表就是唯一真相）
        XhyPractitioner exist = practitionerMapper.selectByPrimaryKey(practitionerId);
        practitionerFormDto.setId(practitionerId);

        if (exist == null) {
            exist = new XhyPractitioner();
            BeanUtils.copyProperties(practitionerFormDto, exist);
            exist.setMcId(null);
            exist.setAuditStatus(needAudit ? 0 : 1);
            practitionerMapper.insertSelective(exist);
        }else {
            BeanUtils.copyProperties(practitionerFormDto, exist);
            exist.setMcId(null);
            // 重新登记会复用同一归属 id；无论旧记录是否被移除，都确保它回到未删除状态
            exist.setDeleted(false);
            practitionerMapper.updateByPrimaryKeySelective(exist);
            if (needAudit) {
                practitionerMapper.resetAuditStatus(exist.getId());
            }
        }
        if (pendingCompanyAudit) {
            savePendingPractitionerAnswers(practitionerFormDto, typeInfo);
        }
        // 从业机构注册：equipmentList 非 null 时同事务全量替换设备
        if (Objects.equals(typeInfo.getSubjectType(), 2) && practitionerFormDto.getEquipmentList() != null) {
            practitionerEquipmentService.replaceAll(practitionerFormDto.getShId(), practitionerFormDto.getId(),
                    practitionerFormDto.getEquipmentList());
        }
    }

    @Override
    public List<XhyPractitioner> getPractitionerFormInfos(ActorTypeVo type, List<Long> practitionerIds) {
        return practitionerMapper.selectPractitionerWithRegistration(type.getId(), practitionerIds, null);
    }

    @Override
    public List<XhyPractitioner> getApprovedPractitionerFormInfos(ActorTypeVo type, List<Long> practitionerIds) {
        return practitionerMapper.selectPractitionerWithRegistration(type.getId(), practitionerIds, 1);
    }

    @Override
    public List<PractitionerFormDto> buildPractitionerFormData(List<XhyPractitioner> practitionerList, ActorTypeVo type) {
        return buildPractitionerFormData(practitionerList, type, 1);
    }

    @Override
    public List<PractitionerFormDto> buildPractitionerFormData(List<XhyPractitioner> practitionerList, ActorTypeVo type, Integer location) {
        int loc = location == null ? 1 : location;
        Integer shId = type.getShId();
        Long mainFormId = type.getFormId();
        Long registrationFormId = type.getRegistrationFormId();
        boolean mergeRegistration = loc == 4 && registrationFormId != null && registrationFormId > 0;

        List<FormFieldBo> mainShowFields = dynamicFieldShowService.getShowFields(shId, mainFormId, loc);
        List<FormFieldBo> regShowFields = mergeRegistration
                ? dynamicFieldShowService.getShowFields(shId, registrationFormId, loc)
                : Collections.emptyList();
        List<FormFieldBo> showFields = new ArrayList<>(mainShowFields.size() + regShowFields.size());
        showFields.addAll(mainShowFields);
        showFields.addAll(regShowFields);

        if (CollUtil.isEmpty(practitionerList)) {
            return Collections.emptyList();
        }
        // 主体 id 归属在关联表 —— 批量取关联行（与从业记录共享 id），下面主体表单答案与 DTO 回填都用它
        Map<Long, XhyActorTypeRef> actorTypeRefMap = practitionerQueryService.getActorTypeRefMap(
                practitionerList.stream().map(XhyPractitioner::getId).collect(Collectors.toList()));
        List<Long> subjectIds = practitionerList.stream()
                .map(e -> actorTypeRefMap.get(e.getId()))
                .filter(Objects::nonNull)
                .map(XhyActorTypeRef::getSubjectId)
                .collect(Collectors.toList());
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long subjectFormId = type.getSubjectType() == 2 ? formConfig.getCompanyPool() : formConfig.getUserPool();
        List<XhyFormAnswer> subjectAnswers = formService.getAnsByRecordIds(shId, subjectFormId, subjectIds);
        Map<Long, Map<String, List<FormAnswerItem>>> subjectAnsMap = subjectAnswers.stream().collect(Collectors
                .toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap));

        Map<Long, XhyPractitionerRegistration> effectiveRegMap = Collections.emptyMap();
        Map<Long, Map<String, List<FormAnswerItem>>> regAnsMap = Collections.emptyMap();
        if (mergeRegistration && !regShowFields.isEmpty()) {
            List<Long> practitionerIds = practitionerList.stream()
                    .map(XhyPractitioner::getId).collect(Collectors.toList());
            effectiveRegMap = getEffectiveApprovedRegistrationMap(shId, practitionerIds);
            if (!effectiveRegMap.isEmpty()) {
                List<Long> regIds = effectiveRegMap.values().stream()
                        .map(XhyPractitionerRegistration::getId).collect(Collectors.toList());
                List<XhyFormAnswer> regAnswers = formService.getAnsByRecordIds(shId, registrationFormId, regIds);
                regAnsMap = regAnswers.stream().collect(Collectors
                        .toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap));
            }
        }

        Map<Long, String> coverPropertyMap = showFields.stream()
                .filter(e -> Boolean.TRUE.equals(e.getNeedCover()))
                .collect(Collectors.toMap(FormFieldBo::getId,
                        e -> StringUtils.trimToEmpty(e.getFieldProperty()),
                        (a, b) -> a));

        final Map<Long, XhyPractitionerRegistration> finalRegMap = effectiveRegMap;
        final Map<Long, Map<String, List<FormAnswerItem>>> finalRegAnsMap = regAnsMap;
        final Long finalRegFormId = registrationFormId;
        final boolean finalMergeReg = mergeRegistration;

        return practitionerList.stream().map(e -> {
            PractitionerFormDto dto = new PractitionerFormDto();
            BeanUtils.copyProperties(e, dto);
            // 实体已删列 → copyProperties 拷不到类型/主体（下游 saveApprovedRegistration 依赖 typeId），显式回填
            XhyActorTypeRef actorTypeRef = actorTypeRefMap.get(e.getId());
            Long subjectId = actorTypeRef == null ? null : actorTypeRef.getSubjectId();
            if (actorTypeRef != null) {
                dto.setTypeId(actorTypeRef.getTypeId());
            }
            dto.setSubjectId(subjectId);
            Map<String, List<FormAnswerItem>> subjectMap = subjectAnsMap.getOrDefault(subjectId, new HashMap<>());
            Map<String, List<FormAnswerItem>> rMap = new HashMap<>();
            if (finalMergeReg) {
                XhyPractitionerRegistration effective = finalRegMap.get(e.getId());
                if (effective != null) {
                    rMap = finalRegAnsMap.getOrDefault(effective.getId(), new HashMap<>());
                }
            }
            final Map<String, List<FormAnswerItem>> regAnswerKeyMap = rMap;
            List<FormFieldBo> fieldBoList = showFields.stream().map(x -> {
                FormFieldBo f = new FormFieldBo();
                BeanUtils.copyProperties(x, f);
                Map<String, List<FormAnswerItem>> targetMap = (finalMergeReg && finalRegFormId != null
                        && Objects.equals(x.getFormId(), finalRegFormId)) ? regAnswerKeyMap : subjectMap;
                f.setAnswerItems(targetMap.get(f.getAnswerMapKey()));
                return f;
            }).collect(Collectors.toList());
            coverAnswersByConfig(fieldBoList, coverPropertyMap);
            dto.setFormAnswers(fieldBoList);
            return dto;
        }).collect(Collectors.toList());
    }

    private Map<Long, XhyPractitionerRegistration> getEffectiveApprovedRegistrationMap(Integer shId, List<Long> practitionerIds) {
        if (CollUtil.isEmpty(practitionerIds)) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyPractitionerRegistration.class);
        example.and()
                .andEqualTo("shId", shId)
                .andEqualTo("status", 1)
                .andEqualTo("auditStatus", 1)
                .andEqualTo("deleted", 0)
                .andIn("practitionerId", practitionerIds);
        example.setOrderByClause("create_time desc");
        List<XhyPractitionerRegistration> list = registrationMapper.selectByExample(example);
        if (CollUtil.isEmpty(list)) {
            return Collections.emptyMap();
        }
        Map<Long, XhyPractitionerRegistration> map = new HashMap<>(list.size());
        for (XhyPractitionerRegistration r : list) {
            map.putIfAbsent(r.getPractitionerId(), r);
        }
        return map;
    }

    private Map<Long, String> buildCoverPropertyMap(Integer shId, Long formId, Integer location) {
        if (formId == null || location == null) {
            return Collections.emptyMap();
        }
        List<FormFieldBo> showFields = dynamicFieldShowService.getShowFields(shId, formId, location);
        if (CollUtil.isEmpty(showFields)) {
            return Collections.emptyMap();
        }
        return showFields.stream()
                .filter(e -> Boolean.TRUE.equals(e.getNeedCover()))
                .collect(Collectors.toMap(FormFieldBo::getId,
                        e -> StringUtils.trimToEmpty(e.getFieldProperty()),
                        (a, b) -> a));
    }

    private void coverAnswersByConfig(List<FormFieldBo> formAnswers, Map<Long, String> coverPropertyMap) {
        if (CollUtil.isEmpty(formAnswers) || coverPropertyMap == null || coverPropertyMap.isEmpty()) {
            return;
        }
        formAnswers.forEach(f -> {
            if (!coverPropertyMap.containsKey(f.getId())) {
                return;
            }
            List<FormAnswerItem> items = f.getAnswerItems();
            if (CollUtil.isEmpty(items)) {
                return;
            }
            String property = coverPropertyMap.get(f.getId());
            if (StringUtils.isBlank(property)) {
                property = f.getFieldProperty();
            }
            String finalProperty = property;
            items.forEach(item -> {
                if (item == null || StringUtils.isBlank(item.getAnswer())) {
                    return;
                }
                item.setAnswer(MobileCoverUtil.coverByProperty(finalProperty, item.getAnswer()));
            });
        });
    }

    @Override
    public PractitionerFormDto getPractitionerCardDetail(Integer shId, Long practitionerId) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null, "未找到该从业信息！");
        // 类型/主体归属改从关联表取（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitionerId);
        Long subjectId = actorTypeRef == null ? null : actorTypeRef.getSubjectId();
        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(actorTypeRef == null ? null : actorTypeRef.getTypeId());
        AssertUtils.error(typeInfo == null, "未找到从业类型！");
        AssertUtils.error(!Objects.equals(practitioner.getAuditStatus(), 1), "未找到该从业信息！");

        XhyPractitionerRegistration registration = practitionerQueryService.getEffectiveRegistration(practitionerId);
        PractitionerFormDto detail;
        if (registration != null) {
            detail = practitionerQueryService.getRegistrationDetail(registration.getId());
        } else {
            detail = practitionerDetail(shId, practitionerId);
        }

        XhyUser user = userService.getById(subjectId);
        detail.setUsername(user == null ? "" : user.getUsername());
        detail.setTypeName(typeInfo.getTypeName());
        detail.setEvaluationFormId(typeInfo.getEvaluationFormId());

        List<Long> showFieldIds = dynamicFieldShowService.getShowFieldIds(shId, typeInfo.getFormId(), 3);
        if (detail.getFormAnswers() != null) {
            detail.getFormAnswers().removeIf(e -> !showFieldIds.contains(e.getId()));
            coverAnswersByConfig(detail.getFormAnswers(), buildCoverPropertyMap(shId, typeInfo.getFormId(), 3));
        }
        if (detail.getRegistration() != null && detail.getRegistration().getFormAnswers() != null) {
            List<Long> regShowFields = dynamicFieldShowService.getShowFieldIds(shId, typeInfo.getRegistrationFormId(), 3);
            detail.getRegistration().getFormAnswers().removeIf(e -> !regShowFields.contains(e.getId()));
            coverAnswersByConfig(detail.getRegistration().getFormAnswers(),
                    buildCoverPropertyMap(shId, typeInfo.getRegistrationFormId(), 3));
        }
        return detail;
    }

    @Override
    public PractitionerFormDto getPractitionerRegistrationDetail(Integer shId, Long practitionerId) {
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(practitionerId);
        AssertUtils.error(practitioner == null, "未找到该从业人员！");
        // 类型/主体归属改从关联表取（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitionerId);

        XhyPractitionerRegistration registration = practitionerQueryService.getEffectiveRegistration(practitionerId);
        AssertUtils.error(registration == null, "未找到有效的登记记录！");

        PractitionerFormDto registrationDetail = practitionerQueryService.getRegistrationDetail(registration.getId());

        XhyUser user = userService.getById(actorTypeRef == null ? null : actorTypeRef.getSubjectId());

        ActorTypeVo typeInfo = practitionerTypeService.getTypeInfo(actorTypeRef == null ? null : actorTypeRef.getTypeId());
        registrationDetail.setUsername(user == null ? "" : user.getUsername());
        registrationDetail.setTypeName(typeInfo.getTypeName());
        registrationDetail.setEvaluationFormId(typeInfo.getEvaluationFormId());

        List<Long> showFieldIds = dynamicFieldShowService.getShowFieldIds(shId, typeInfo.getFormId(), 1);
        registrationDetail.getFormAnswers().removeIf(e -> !showFieldIds.contains(e.getId()));
        List<Long> regShowFields = dynamicFieldShowService.getShowFieldIds(shId, typeInfo.getRegistrationFormId(), 1);
        registrationDetail.getRegistration().getFormAnswers().removeIf(e -> !regShowFields.contains(e.getId()));

        return registrationDetail;
    }

    @Override
    public List<XhyPractitioner> getPractitionerInfoByIds(List<Long> practitionerIds) {
        if (CollUtil.isEmpty(practitionerIds)) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyPractitioner.class);
        example.and().andIn("id", practitionerIds).andEqualTo("deleted", 0);
        return practitionerMapper.selectByExample(example);
    }

    @Override
    public List<XhyPractitioner> findPractitionerByIds(List<Long> practitionerIds) {
        // 实现已下沉到 PractitionerQueryService（mapper-only），此处保留对外方法做转发（#4049 环5）
        return practitionerQueryService.findPractitionerByIds(practitionerIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditPractitioner(Long id, Integer auditStatus, String reason, Integer currentAdminBranch, Integer shId) {
        AssertUtils.error(auditStatus == null || Math.abs(auditStatus) != 1, "审核状态不合法！");
        XhyPractitioner practitioner = shId == null
                ? practitionerMapper.selectByPrimaryKey(id)
                : practitionerMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(practitioner == null, "未找到该从业人员！");
        // 类型归属改从关联表取（关联行与从业记录共享 id）
        XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(id);
        Long typeId = actorTypeRef == null ? null : actorTypeRef.getTypeId();
        ActorTypeVo typeInfo = shId == null
                ? practitionerTypeService.getTypeInfo(typeId)
                : practitionerTypeService.getTypeInfo(typeId, shId);
        AssertUtils.error(typeInfo == null, "从业类型不存在！");
        checkManageBranchPermission(typeInfo, currentAdminBranch);
        if (Objects.equals(typeInfo.getSubjectType(), 2)) {
            Set<Long> pendingSubFormIds = collectSubFormIds(practitioner.getShId(),
                    formService.getFields(practitioner.getShId(), typeInfo.getFormId(), false).stream()
                            .filter(field -> FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType()))
                            .map(XhyFormField::getRefForm)
                            .collect(Collectors.toList()));
            if (auditStatus == 1) {
                applyPendingCompanyAnswers(practitioner, typeInfo, actorTypeRef);
            }
            deleteFormAnswers(practitioner.getShId(), practitioner.getId(), pendingSubFormIds);
            formService.deleteAnswer(practitioner.getId(), typeInfo.getFormId());
        }
        practitioner.setAuditStatus(auditStatus);
        practitioner.setAuditTime(new Date());
        practitioner.setReason(reason);
        practitionerMapper.updateByPrimaryKeySelective(practitioner);
    }

    private void applyPendingCompanyAnswers(XhyPractitioner practitioner, ActorTypeVo typeInfo, XhyActorTypeRef actorTypeRef) {
        List<XhyFormAnswer> pendingAnswerRecords = formQueryService.getAnsByRecordIdExact(practitioner.getShId(),
                typeInfo.getFormId(), practitioner.getId());
        List<FormFieldBo> pendingAnswers = pendingAnswerRecords.stream()
                .flatMap(answer -> answer.getAnswers().stream())
                .collect(Collectors.toList());
        if (CollUtil.isEmpty(pendingAnswers)) {
            return;
        }
        Set<Long> submittedSubFormIds = collectSubmittedSubFormIds(practitioner.getShId(), pendingAnswerRecords);
        // 类型/主体归属从调用方已取出的关联行拿（不再读实体、也不再查一次库）
        Long subjectId = actorTypeRef == null ? null : actorTypeRef.getSubjectId();
        PractitionerFormDto pendingDto = new PractitionerFormDto();
        pendingDto.setShId(practitioner.getShId());
        pendingDto.setSubjectId(subjectId);
        if (actorTypeRef != null) {
            pendingDto.setTypeId(actorTypeRef.getTypeId());
        }
        pendingDto.setFormAnswers(pendingAnswers);
        checkUniqFlag(pendingDto, typeInfo, false);
        replacePendingSubFormAnswers(practitioner, subjectId, submittedSubFormIds);
    }

    private Set<Long> collectSubmittedSubFormIds(Integer shId, List<XhyFormAnswer> pendingAnswerRecords) {
        List<Long> rootSubFormIds = pendingAnswerRecords.stream()
                .flatMap(answer -> answer.getAnswers().stream()
                        .filter(this::isReferencedSubForm)
                        .filter(field -> answer.getAnswer() != null
                                && answer.getAnswer().containsKey(field.getAnswerMapKey())))
                .map(this::getReferencedSubFormId)
                .collect(Collectors.toList());
        return collectSubFormIds(shId, rootSubFormIds);
    }

    private Long getReferencedSubFormId(FormFieldBo field) {
        XhyFormField referencedField = formService.getFieldById(field.getRefId());
        boolean invalidReference = referencedField == null || Boolean.TRUE.equals(referencedField.getDeleted())
                || !FormFieldTypeEnum.SUB_FORM.getCode().equals(referencedField.getParamType())
                || referencedField.getRefForm() == null || referencedField.getRefForm() <= 0
                || !Objects.equals(field.getRefForm(), referencedField.getRefForm());
        AssertUtils.error(invalidReference, "子表单引用配置不一致，请联系管理员！");
        return referencedField.getRefForm();
    }

    private Long getSubmittedSubFormId(FormFieldBo field) {
        XhyFormField configuredField = formService.getFieldById(field.getId());
        boolean invalidConfig = configuredField == null || Boolean.TRUE.equals(configuredField.getDeleted())
                || !FormFieldTypeEnum.SUB_FORM.getCode().equals(configuredField.getParamType())
                || configuredField.getRefForm() == null || configuredField.getRefForm() <= 0;
        AssertUtils.error(invalidConfig, "子表单配置不存在，请联系管理员！");
        return configuredField.getRefForm();
    }

    private Set<Long> collectSubFormIds(Integer shId, Collection<Long> rootFormIds) {
        Set<Long> formIds = new LinkedHashSet<>();
        Deque<Long> pendingFormIds = rootFormIds.stream()
                .filter(Objects::nonNull)
                .filter(formId -> formId > 0)
                .collect(Collectors.toCollection(ArrayDeque::new));
        while (!pendingFormIds.isEmpty()) {
            Long formId = pendingFormIds.removeFirst();
            if (!formIds.add(formId)) {
                continue;
            }
            formService.getFields(shId, formId, false).stream()
                    .filter(field -> FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType()))
                    .map(XhyFormField::getRefForm)
                    .filter(Objects::nonNull)
                    .filter(refFormId -> refFormId > 0)
                    .forEach(pendingFormIds::addLast);
        }
        return formIds;
    }

    private void deleteFormAnswers(Integer shId, Long recordId, Collection<Long> formIds) {
        if (recordId == null || CollUtil.isEmpty(formIds)) {
            return;
        }
        List<Long> recordIds = Collections.singletonList(recordId);
        formIds.forEach(formId -> formService.deleteAnswerByRecordIds(shId, formId, recordIds));
    }

    private void replacePendingSubFormAnswers(XhyPractitioner practitioner, Long subjectId, Set<Long> formIds) {
        if (CollUtil.isEmpty(formIds)) {
            return;
        }
        // 子表单答案挂主体（人/单位）记录上，主体 id 由调用方从关联行传入
        deleteFormAnswers(practitioner.getShId(), subjectId, formIds);
        for (Long formId : formIds) {
            List<FormFieldBo> answers = formService.getAnsByRecordIdExact(practitioner.getShId(), formId,
                            practitioner.getId()).stream()
                    .flatMap(answer -> answer.getAnswers().stream())
                    .collect(Collectors.toList());
            if (CollUtil.isEmpty(answers)) {
                continue;
            }
            XhyFormAnswer targetAnswer = new XhyFormAnswer();
            targetAnswer.setShId(practitioner.getShId());
            targetAnswer.setFormId(formId);
            targetAnswer.setRecordId(subjectId);
            targetAnswer.setAnswers(answers);
            formService.saveAnswers(targetAnswer, false);
        }
    }

    private boolean isSubForm(FormFieldBo field) {
        return field != null && FormFieldTypeEnum.SUB_FORM.getCode().equals(field.getParamType());
    }

    private boolean isReferencedSubForm(FormFieldBo field) {
        return isSubForm(field) && field.getRefForm() != null && field.getRefForm() > 0
                && field.getRefId() != null && field.getRefId() > 0;
    }

    private void checkManageBranchPermission(ActorTypeVo typeInfo, Integer currentAdminBranch) {
        if (currentAdminBranch == null || currentAdminBranch <= 0) {
            return;
        }
        AssertUtils.error(!Objects.equals(typeInfo.getManageBranchId(), currentAdminBranch), "无权审核该从业机构！");
    }

    @Override
    @OpLogAnnotation(UPDATE_PRACTITIONER_FIELD)
    @Transactional(rollbackFor = Exception.class)
    public void updateSingleFieldAns(SingleFieldAnswer singleFieldAnswer) {
        XhyPractitionerRegistration registration = registrationMapper.selectByPrimaryKey(singleFieldAnswer.getRecordId());
        AssertUtils.error(registration == null, "未找到登记记录！");
        XhyPractitioner practitioner = practitionerMapper.selectByPrimaryKey(registration.getPractitionerId());
        AssertUtils.error(practitioner == null, "未找到从业信息！");
        XhyFormField formField = formService.getFieldById(singleFieldAnswer.getFieldId());
        AssertUtils.error(formField == null, "未找到字段信息！");
        if (formField.getRefId() > 0) {
            // 主体 id 归属在关联表（关联行与从业记录共享 id）
            XhyActorTypeRef actorTypeRef = actorTypeRefService.getById(practitioner.getId());
            singleFieldAnswer.setRecordId(actorTypeRef == null ? null : actorTypeRef.getSubjectId());
            if (formField.getFieldProperty().equals(MOBILE.getFieldProperty())) {
                userService.checkMobileWithId(formField.getShId(),singleFieldAnswer.getAnswers().get(0).getAnswer(), singleFieldAnswer.getRecordId());
            }
            if (formField.getFieldProperty().equals(COMPANY_NAME.getFieldProperty())) {
                userService.bindingCompany(formField.getShId(), singleFieldAnswer.getRecordId(), singleFieldAnswer.getAnswers().get(0).getAnswer(), false);
            }
        }
        formService.updateSingleFieldAns(singleFieldAnswer, true, false);
    }

    @Override
    public Map<String, Object> modifyRecords(Integer shId, Long practitionerId, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<ZpUserModifyLog> modifyRecords = userModifyLogMapper.getPractitionerModifyRecords(shId, practitionerId);
        Map<String,Object> map = new HashMap<>(2);
        map.put("list", modifyRecords);
        map.put("total", ((int) PageInfo.of(modifyRecords).getTotal()));
        return map;
    }

    private List<XhyPractitioner> getEffectivePractitionerBySubjectIds(List<Long> subjectIds, Long practitionerType) {
        if (subjectIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        // 归属唯一真相是关联表 —— 先按「主体 + 类型」查未软删的关联行，再按关联行 id 取从业记录
        List<Long> refIds = actorTypeRefService.listActiveByTypeAndSubjects(subjectIds, practitionerType).stream()
                .map(XhyActorTypeRef::getId).collect(Collectors.toList());
        if (refIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyPractitioner.class);
        example.or().andIn("id", refIds).andEqualTo("deleted", 0);
        return practitionerMapper.selectByExample(example);
    }

    private List<XhyPractitioner> getPractitionerInfos(Integer shId, Long subjectId, Integer auditStatus) {
        // 原来直接按 xhy_practitioner.subject_id 过滤，现在主体 id 在关联表上，改两步查
        List<Long> refIds = actorTypeRefService.listActiveBySubject(shId, subjectId).stream()
                .map(XhyActorTypeRef::getId).collect(Collectors.toList());
        if (refIds.isEmpty()) {
            return new ArrayList<>(0);
        }
        ZPExample example = new ZPExample(XhyPractitioner.class);
        Example.Criteria criteria = example.or().andIn("id", refIds)
                .andEqualTo("shId", shId)
                .andEqualTo("deleted", 0);
        if(auditStatus != null){
            criteria.andEqualTo("auditStatus", auditStatus);
        }
        return practitionerMapper.selectByExample(example);
    }
}
