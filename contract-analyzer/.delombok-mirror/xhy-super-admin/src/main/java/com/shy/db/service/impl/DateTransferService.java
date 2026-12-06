package com.shy.db.service.impl;

import cn.hutool.extra.spring.SpringUtil;
import com.shy.common.bo.ExpertCommentProcessLog;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.DeclareClient;
import com.shy.common.dto.HomeModuleConfigJson;
import com.shy.common.dto.MyMenuConfigJson;
import com.shy.common.dto.bizForm.CompanyFormDto;
import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.Constants;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.*;
import com.shy.db.dao.*;
import com.shy.db.entity.*;
import com.shy.db.enums.CertTemplateEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActorTypeResp;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tk.mybatis.mapper.entity.Example;
import com.shy.db.service.MemberUserService;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @Description
 * @createTime 2023年06月12日 10:45:00
 */
@Service
public class DateTransferService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DateTransferService.class);
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private MemberUserService MemberUserService;
    @Autowired
    private XhyUserMapper userMapper;
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Resource
    private XhyGlobalProcessConfigMapper processConfigMapper;
    @Resource
    private ProcessTemplateService processTemplateService;

    @Transactional(rollbackFor = Exception.class)
    public void transDto(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        transUser(shId, 0L, formConfig.getUserPool());
        List<XhyClassification> industryTagList = classificationService.getListByType(shId, ClassificationTypeEnum.INDUSTRY.getType(), null);
        Map<Integer, String> tagMap = industryTagList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
        transCompany(shId, 0L, formConfig.getCompanyPool(), tagMap);
        Map<Integer, String> jobMap = getJobs(shId);
        Map<Integer, String> branchMap = chamberBranchService.getBranchMap(shId, true);
        transMember(shId, 0L, formConfig.getMemberPool(), branchMap, jobMap);
        industryTagList = classificationService.getListByType(shId, ClassificationTypeEnum.EXPERT.getType(), null);
        tagMap = industryTagList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
        transExpert(shId, 0L, formConfig.getExpertForm(), tagMap);
    }

    @Autowired
    private TKJobMapper jobMapper;

    private Map<Integer, String> getJobs(Integer shId) {
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andEqualTo("shId", shId);
        return jobMapper.selectByExample(example).stream().collect(Collectors.toMap(TKJob::getId, TKJob::getJobName));
    }

    @Autowired
    private ZpExpertTagMapper expertTagMapper;

    private void transExpert(Integer shId, long start, Long expertForm, Map<Integer, String> tagMap) {
        List<ZpExpertInfo> expertInfos = getExpert(shId, start);
        if (expertInfos.isEmpty()) {
            return;
        }
        List<Long> expertIds = expertInfos.stream().map(ZpExpertInfo::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpExpertTag.class);
        example.and().andIn("expertId", expertIds);
        List<ZpExpertTag> expertTags = expertTagMapper.selectByExample(example);
        Map<Long, List<Integer>> expertTagMap = expertTags.stream().collect(Collectors.groupingBy(ZpExpertTag::getExpertId, Collectors.mapping(ZpExpertTag::getTagId, Collectors.toList())));
        start = expertInfos.get(expertInfos.size() - 1).getId();
        List<XhyFormAnswer> answerList = expertInfos.stream().map(e -> {
            ExpertFormDto expertFormDto = new ExpertFormDto();
            BeanUtils.copyProperties(e, expertFormDto);
            expertFormDto.setClassificationIdList(expertTagMap.getOrDefault(e.getId(), new ArrayList<>()));
            Map<String, List<FormAnswerItem>> ansMap = expertFormDto.bizFormDtoToFieldAnswer();
            List<FormAnswerItem> answerItems = ansMap.get(StaticFieldPool.PROPERTY_ID_MAP.getOrDefault("classificationIdList", 0L).toString());
            if (answerItems != null) {
                answerItems.forEach(a -> a.setAnswer(tagMap.get(Integer.parseInt(a.getBizValue()))));
            }
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setFormId(expertForm);
            answer.setShId(shId);
            answer.setRecordId(e.getId());
            answer.setAnswer(ansMap);
            return answer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
        transExpert(shId, start, expertForm, tagMap);
    }

    private List<ZpExpertInfo> getExpert(Integer shId, long start) {
        ZPExample example = new ZPExample(ZpExpertInfo.class);
        example.and().andGreaterThan("id", start).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("id limit 1000");
        return expertInfoMapper.selectByExample(example);
    }

    private void transMember(Integer shId, long start, Long memberForm, Map<Integer, String> branchMap, Map<Integer, String> jobMap) {
        List<XhyMember> members = getMember(shId, start);
        if (members.isEmpty()) {
            return;
        }
        start = members.get(members.size() - 1).getId();
        List<XhyFormAnswer> answerList = members.stream().map(e -> {
            MemberFormDto memberFormDto = new MemberFormDto();
            BeanUtils.copyProperties(e, memberFormDto);
            Map<String, List<FormAnswerItem>> ansMap = memberFormDto.bizFormDtoToFieldAnswer();
            List<FormAnswerItem> answerItems = ansMap.get(StaticFieldPool.BRANCH_ID.getId().toString());
            if (answerItems != null) {
                answerItems.forEach(a -> a.setAnswer(branchMap.get(Integer.parseInt(a.getBizValue()))));
            }
            answerItems = ansMap.get(StaticFieldPool.MEMBER_REGION_CODE.getId().toString());
            if (answerItems != null) {
                answerItems.forEach(a -> a.setAnswer(RegionCache.getFullRegionName(a.getBizValue())));
            }
            List<Integer> jobIds = Stream.of(e.getJobId(), e.getJob2(), e.getJob3()).filter(j -> j != null && j > 0).collect(Collectors.toList());
            Long fieldId = StaticFieldPool.JOB_ID.getId();
            List<FormAnswerItem> itemList = jobIds.stream().map(j -> {
                FormAnswerItem item = new FormAnswerItem();
                item.setAnswer(jobMap.getOrDefault(j, ""));
                item.setBizValue(j.toString());
                return item;
            }).collect(Collectors.toList());
            ansMap.put(fieldId.toString(), itemList);
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setFormId(memberForm);
            answer.setShId(shId);
            answer.setRecordId(e.getId());
            answer.setAnswer(ansMap);
            return answer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
        transMember(shId, start, memberForm, branchMap, jobMap);
    }

    private List<XhyMember> getMember(Integer shId, long start) {
        ZPExample example = new ZPExample(XhyMember.class);
        example.and().andGreaterThan("id", start).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("id limit 1000");
        return memberMapper.selectByExample(example);
    }

    @Autowired
    private ZpCompanyContentMapper companyContentMapper;

    private void transCompany(Integer shId, long start, Long companyForm, Map<Integer, String> tagMap) {
        List<XhyCompany> companies = getCompany(shId, start);
        if (companies.isEmpty()) {
            return;
        }
        List<Long> companyIds = companies.stream().map(XhyCompany::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(ZpMemberIndustry.class);
        example.and().andIn("companyId", companyIds);
        List<ZpMemberIndustry> memberIndustries = memberIndustryMapper.selectByExample(example);
        example = new ZPExample(ZpCompanyContent.class);
        example.and().andIn("id", companyIds);
        List<ZpCompanyContent> companyContents = companyContentMapper.selectByExample(example);
        Map<Long, List<Integer>> companyInds = memberIndustries.stream().collect(Collectors.groupingBy(ZpMemberIndustry::getCompanyId, Collectors.mapping(ZpMemberIndustry::getIndustryId, Collectors.toList())));
        Map<Long, ZpCompanyContent> contentMap = companyContents.stream().collect(Collectors.toMap(ZpCompanyContent::getId, e -> e));
        start = companies.get(companies.size() - 1).getId();
        List<XhyFormAnswer> answerList = companies.stream().map(e -> {
            ZpCompanyContent companyContent = contentMap.getOrDefault(e.getId(), new ZpCompanyContent());
            e.setIndustryIds(companyInds.getOrDefault(e.getId(), new ArrayList<>()));
            CompanyFormDto companyFormDto = new CompanyFormDto();
            BeanUtils.copyProperties(e, companyFormDto);
            BeanUtils.copyProperties(companyContent, companyFormDto);
            Map<String, List<FormAnswerItem>> ansMap = companyFormDto.bizFormDtoToFieldAnswer();
            List<FormAnswerItem> answerItems = ansMap.get(StaticFieldPool.INDUSTRY_IDS.getId().toString());
            if (answerItems != null) {
                answerItems.forEach(a -> a.setAnswer(tagMap.get(Integer.parseInt(a.getBizValue()))));
            }
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setFormId(companyForm);
            answer.setShId(shId);
            answer.setRecordId(e.getId());
            answer.setAnswer(ansMap);
            return answer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
        transCompany(shId, start, companyForm, tagMap);
    }

    @Autowired
    private XhyCompanyMapper companyMapper;
    @Autowired
    private ZpMemberIndustryMapper memberIndustryMapper;

    private List<XhyCompany> getCompany(Integer shId, long start) {
        ZPExample example = new ZPExample(XhyCompany.class);
        example.and().andGreaterThan("id", start).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("id limit 1000");
        return companyMapper.selectByExample(example);
    }

    private void transUser(Integer shId, Long start, Long userForm) {
        List<XhyUser> userList = getUser(shId, start);
        if (userList.isEmpty()) {
            return;
        }
        start = userList.get(userList.size() - 1).getId();
        List<XhyFormAnswer> answerList = userList.stream().map(e -> {
            UserFormDto userFormDto = new UserFormDto();
            BeanUtils.copyProperties(e, userFormDto);
            Map<String, List<FormAnswerItem>> ansMap = userFormDto.bizFormDtoToFieldAnswer();
            List<FormAnswerItem> answerItems = ansMap.get(StaticFieldPool.NATIVE_CODE.getId().toString());
            if (answerItems != null) {
                answerItems.forEach(a -> a.setAnswer(RegionCache.getFullRegionName(a.getBizValue())));
            }
            XhyFormAnswer answer = new XhyFormAnswer();
            answer.setFormId(userForm);
            answer.setShId(shId);
            answer.setRecordId(e.getId());
            answer.setAnswer(ansMap);
            return answer;
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
        transUser(shId, start, userForm);
    }

    private List<XhyUser> getUser(Integer shId, Long start) {
        ZPExample example = new ZPExample(XhyUser.class);
        example.and().andGreaterThan("id", start).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        example.setOrderByClause("id limit 1000");
        return userMapper.selectByExample(example);
    }

    @Autowired
    private XhyGlobalFormConfigMapper formConfigMapper;
    @Autowired
    private XhyFormFieldMapper fieldMapper;
    @Autowired
    private PractitionerService practitionersService;
    @Autowired
    private XhyPractitionerMapper practitionerMapper;
    // 主体↔类型归属（归属表在主体域，读写统一走它的 Service）
    @Autowired
    private ActorTypeRefService actorTypeRefService;

    @Transactional(rollbackFor = Exception.class)
    public void transFieldPool(Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        formConfig.setUserPool(formConfig.getUserForm());
        formConfig.setCompanyPool(formConfig.getCompanyForm());
        formConfig.setMemberPool(formConfig.getMemberForm());
        List<XhyFormField> fieldList = formService.getFields(shId, formConfig.getMemberPool(), false);
        formConfig.setMemberForm(SequenceUtils.getLongSequence());
        fieldList.forEach(e -> {
            e.setRefId(e.getId());
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(formConfig.getMemberForm());
        });
        formService.batchInsertField(fieldList);
        fieldList = formService.getFields(shId, formConfig.getUserPool(), false);
        formConfig.setUserForm(SequenceUtils.getLongSequence());
        fieldList.forEach(e -> {
            e.setRefId(e.getId());
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(formConfig.getUserForm());
        });
        formService.batchInsertField(fieldList);
        fieldList = formService.getFields(shId, formConfig.getCompanyPool(), false);
        formConfig.setCompanyForm(SequenceUtils.getLongSequence());
        fieldList.forEach(e -> {
            e.setRefId(e.getId());
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(formConfig.getCompanyForm());
        });
        formService.batchInsertField(fieldList);
        formConfigMapper.updateByPrimaryKeySelective(formConfig);
        // 类型列表改由新表组装（基础类型 + 从业配置 + 证书名），返回类型是 ActorTypeResp
        List<ActorTypeResp> typeList = practitionersService.getTypeList(shId, 1);
        if (!typeList.isEmpty()) {
            List<Long> formIds = typeList.stream().map(ActorTypeResp::getFormId).collect(Collectors.toList());
            fieldList = formService.getFieldsByFormIds(shId, formIds, false);
            List<XhyFormField> updateFields = fieldList.stream().filter(e -> e.getRefId() == -1).map(e -> {
                XhyFormField field = new XhyFormField();
                BeanUtils.copyProperties(e, field);
                field.setFormId(formConfig.getUserPool());
                return field;
            }).collect(Collectors.toList());
            if (!updateFields.isEmpty()) {
                fieldMapper.batchUpdateSelective(updateFields);
            }
            List<XhyFormField> addFields = fieldList.stream().filter(e -> e.getRefId() == -1).peek(e -> {
                e.setRefId(e.getId());
                e.setId(SequenceUtils.getLongSequence());
            }).collect(Collectors.toList());
            formService.batchInsertField(addFields);
        }
        typeList.forEach(e -> {
            Map<Long, Long> psMap = getPractitionerSubjectMap(e.getShId(), e.getId());
            if (!psMap.isEmpty()) {
                List<XhyFormAnswer> userAns = formService.getAnsByRecordIds(e.getShId(), formConfig.getUserPool(), new ArrayList<>(psMap.values()));
                List<XhyFormAnswer> prAns = formService.getAnsByRecordIds(e.getShId(), e.getFormId(), new ArrayList<>(psMap.keySet()));
                Map<Long, XhyFormAnswer> userMap = userAns.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, a -> a));
                prAns.forEach(p -> {
                    if (psMap.containsKey(p.getRecordId()) && userMap.containsKey(psMap.get(p.getRecordId()))) {
                        XhyFormAnswer answer = userMap.get(psMap.get(p.getRecordId()));
                        answer.getAnswer().putAll(p.getAnswer());
                    }
                });
                formService.batchUpdateAnswer(userAns);
            }
        });
        typeList = practitionersService.getTypeList(shId, 2);
        if (!typeList.isEmpty()) {
            List<XhyFormField> updateFields = fieldList.stream().filter(e -> e.getRefId() == -1).map(e -> {
                XhyFormField field = new XhyFormField();
                BeanUtils.copyProperties(e, field);
                field.setFormId(formConfig.getCompanyPool());
                return field;
            }).collect(Collectors.toList());
            if (!updateFields.isEmpty()) {
                fieldMapper.batchUpdateSelective(updateFields);
            }
            List<XhyFormField> addFields = fieldList.stream().filter(e -> e.getRefId() == -1).peek(e -> {
                e.setRefId(e.getId());
                e.setId(SequenceUtils.getLongSequence());
            }).collect(Collectors.toList());
            formService.batchInsertField(addFields);
        }
        typeList.forEach(e -> {
            Map<Long, Long> psMap = getPractitionerSubjectMap(e.getShId(), e.getId());
            if (!psMap.isEmpty()) {
                List<XhyFormAnswer> compAns = formService.getAnsByRecordIds(e.getShId(), formConfig.getCompanyPool(), new ArrayList<>(psMap.values()));
                List<XhyFormAnswer> prAns = formService.getAnsByRecordIds(e.getShId(), e.getFormId(), new ArrayList<>(psMap.keySet()));
                Map<Long, XhyFormAnswer> compMap = compAns.stream().collect(Collectors.toMap(XhyFormAnswer::getRecordId, a -> a));
                prAns.forEach(p -> {
                    XhyFormAnswer answer = compMap.get(psMap.get(p.getRecordId()));
                    answer.getAnswer().putAll(p.getAnswer());
                });
                formService.batchUpdateAnswer(compAns);
            }
        });
    }

    /**
     * 取某协会某类型下「从业记录 id → 主体 id」映射。
     * 主体归属在 {@code xhy_actor_type_ref}（关联行与从业记录共享 id），
     * 关联行可能存在而**没有**对应从业记录（"不用从业也能有类型"），故只保留真有从业记录的行。
     */
    private Map<Long, Long> getPractitionerSubjectMap(Integer shId, Long typeId) {
        List<XhyActorTypeRef> refList = actorTypeRefService.listActiveByType(shId, typeId);
        if (refList.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyPractitioner.class);
        example.and().andIn("id", refList.stream().map(XhyActorTypeRef::getId).collect(Collectors.toList())).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        Set<Long> existIds = practitionerMapper.selectByExample(example).stream().map(XhyPractitioner::getId).collect(Collectors.toSet());
        return refList.stream().filter(e -> existIds.contains(e.getId())).collect(Collectors.toMap(XhyActorTypeRef::getId, XhyActorTypeRef::getSubjectId, (a, b) -> a));
    }

    public void initExpertProcess() {
        List<XhyGlobalProcessConfig> processConfigs = processConfigMapper.selectAll();
        //初始化流程模板
        Map<Integer, Integer> templateMap = new HashMap<>();
        processConfigs.forEach(e -> {
            if (e.getMemberApply() > 0) {
                Integer expertApplyProcess = processTemplateService.initProcessTemplate(e.getId(), "专家审核流程");
                e.setExpertApply(expertApplyProcess);
                processConfigMapper.updateByPrimaryKeySelective(e);
                templateMap.put(e.getId(), expertApplyProcess);
            }
        });
    }

    @Transactional(rollbackFor = Exception.class)
    public void initMemberOfferForm(Integer shId) {
        Long formId = formService.initApplyForm(shId, 4, "任职信息");
        XhyGlobalFormConfig formConfig = new XhyGlobalFormConfig();
        formConfig.setId(shId);
        formConfig.setOfferForm(formId);
        formConfigMapper.updateByPrimaryKeySelective(formConfig);
        initOfferProcess(shId);
    }

    public void initOfferProcess(Integer shId) {
        //初始化流程模板
        Integer expertApplyProcess = processTemplateService.initProcessTemplate(shId, "任职申请流程");
        XhyGlobalProcessConfig processConfig = new XhyGlobalProcessConfig();
        processConfig.setId(shId);
        processConfig.setMemberOfferApply(expertApplyProcess);
        processConfigMapper.updateByPrimaryKeySelective(processConfig);
    }

    @Autowired
    private XhyFormPageMapper pageMapper;

    private void reset(Integer shId, Long formId, List<XhyFormField> memberFields, SubjectEnum subjectEnum, boolean isContact) {
        XhyFormPage formPage = new XhyFormPage();
        formPage.setFlag(subjectEnum.getSubjectType());
        formPage.setFormId(formId);
        formPage.setPageName(subjectEnum.getDesc());
        formPage.setShId(shId);
        formPage.setSortOrder(1);
        formPage.setFixed(true);
        formPage.setRequired(true);
        formPage.setMultiAble(isContact);
        formPage.setId(SequenceUtils.getLongSequence());
        formService.addPage(formPage);
        List<XhyFormField> fieldList = memberFields.stream().map(e -> {
            XhyFormField formField = new XhyFormField();
            BeanUtils.copyProperties(e, formField);
            formField.setFormId(formPage.getFormId());
            formField.setPageId(formPage.getId());
            formField.setId(SequenceUtils.getLongSequence());
            return formField;
        }).collect(Collectors.toList());
        if (!fieldList.isEmpty()) {
            fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fieldList);
        }
    }

    @Autowired
    private XhyDynamicFieldShowMapper dynamicFieldShowMapper;

    public void transDyFieldId(Integer shId) {
        ZPExample example = new ZPExample(XhyDynamicFieldShow.class);
        example.or().andEqualTo("shId", shId);
        List<XhyDynamicFieldShow> dynamicFieldShows = dynamicFieldShowMapper.selectByExample(example);
        if (dynamicFieldShows.isEmpty()) {
            return;
        }
        Map<Long, List<XhyDynamicFieldShow>> showMap = dynamicFieldShows.stream().collect(Collectors.groupingBy(XhyDynamicFieldShow::getFieldId));
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(new ArrayList<>(showMap.keySet()));
        XhyGlobalFormConfig formConfig = formConfigMapper.selectByPrimaryKey(shId);
        List<XhyFormField> fields = formService.getFields(shId, formConfig.getPersonalMemberForm(), false);
        Map<String, XhyFormField> fieldMap1 = fields.stream().collect(Collectors.toMap(XhyFormField::getAnswerMapKey, a -> a, (a, b) -> a));
        List<XhyFormField> fields2 = formService.getFields(shId, formConfig.getCompanyMemberForm(), false);
        Map<String, XhyFormField> fieldMap2 = fields2.stream().collect(Collectors.toMap(XhyFormField::getAnswerMapKey, a -> a, (a, b) -> a));
        for (Map.Entry<Long, List<XhyDynamicFieldShow>> entry : showMap.entrySet()) {
            XhyFormField field = fieldMap.get(entry.getKey());
            List<XhyDynamicFieldShow> showList = entry.getValue();
            if (field == null || showList.isEmpty()) {
                continue;
            }
            Integer type = showList.get(0).getType();
            if (type == 1) {
                XhyFormField field1 = fieldMap1.getOrDefault(field.getAnswerMapKey(), new XhyFormField());
                showList.forEach(e -> e.setFieldId(field1.getId()));
            }
            if (type == 2) {
                XhyFormField field2 = fieldMap2.getOrDefault(field.getAnswerMapKey(), new XhyFormField());
                showList.forEach(e -> e.setFieldId(field2.getId()));
            }
        }
        dynamicFieldShowMapper.batchUpdateSelective(dynamicFieldShows);
    }

    @Autowired
    private XhyGlobalConfigMapper configMapper;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Resource
    private ZpCertPageMapper certPageMapper;
    @Resource
    private ZpCertMapper certMapper;
    @Resource
    private ZpCertPageContentMapper certPageContentMapper;
    @Autowired
    private ZpMemberCertMapper memberCertMapper;
    @Autowired
    private CertService certService;

    @Transactional(rollbackFor = Exception.class)
    public void transDefaultCert(Integer shId, List<ZpCert> certList, Map<Integer, ZpCert> certMap) {
        XhyGlobalConfig config = configMapper.selectByPrimaryKey(shId);
        TkChamber chamber = chamberMapper.selectByPrimaryKey(shId);
        Map<Integer, Map<Integer, ZpCert>> templateMap = certMap.values().stream().collect(Collectors.groupingBy(ZpCert::getType, Collectors.toMap(ZpCert::getTemplateId, e -> e)));
        for (ZpCert item : certList) {
            List<ZpMemberCert> memberCerts = certService.getMemberCertsByCertId(shId, item.getId());
            if (memberCerts.isEmpty()) {
                continue;
            }
            Integer templateId = item.getTemplateId();
            if (templateId == 1) {
                templateId = CertTemplateEnum.getTemplateIdByCertType(item.getType(), config.getMemberCertTemplate());
            }
            ZpCert cert = templateMap.get(item.getType()).get(templateId);
            ZpCert copy = insertCert(cert, chamber, item.getCertName());
            memberCerts.forEach(e -> e.setCertId(copy.getId()));
            memberCertMapper.batchUpdateSelective(memberCerts);
            List<Long> mcIds = memberCerts.stream().map(ZpMemberCert::getId).collect(Collectors.toList());
            List<XhyFormAnswer> formAnswers = formService.getAnsByRecordIds(shId, item.getFormId(), mcIds);
            formAnswers.forEach(e -> {
                Map<String, List<FormAnswerItem>> fieldAnswerMap = e.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems, (a, b) -> a));
                e.setAnswer(fieldAnswerMap);
                e.setFormId(copy.getFormId());
            });
            formService.batchUpdateAnswer(formAnswers);
        }
    }

    private ZpCert insertCert(ZpCert cert, TkChamber chamber, String certName) {
        ZpCert copy = new ZpCert();
        Long formId = formService.createForm(chamber.getId(), 1, certName);
        List<XhyFormField> fields = formService.getFields(cert.getShId(), cert.getFormId(), false);
        fields.forEach(e -> {
            e.setShId(chamber.getId());
            e.setId(SequenceUtils.getLongSequence());
            e.setFormId(formId);
        });
        fieldMapper.batchInsertSelectiveWithoutGeneratedKeys(fields);
        copy.setCertName(certName);
        copy.setType(cert.getType());
        copy.setCreateTime(new Date());
        copy.setUpdateTime(new Date());
        copy.setFormId(formId);
        copy.setShId(chamber.getId());
        certMapper.insertSelective(copy);
        for (ZpCertPage page : cert.getPages()) {
            page.setId(null);
            page.setCertId(copy.getId());
            page.setShId(chamber.getId());
            page.setCreateTime(new Date());
            page.setUpdateTime(new Date());
            certPageMapper.insertSelective(page);
            List<ZpCertPageContent> pageContentList = page.getCertPageContentList().stream().map(e -> {
                ZpCertPageContent content = new ZpCertPageContent();
                BeanUtils.copyProperties(e, content);
                content.setId(null);
                content.setCertId(copy.getId());
                content.setShId(chamber.getId());
                content.setPageId(page.getId());
                content.setCreateTime(new Date());
                content.setUpdateTime(new Date());
                String logPic = "https://static.xiehuiyi.com/xhy_assets/console/img/cert/logo2.png?imageView2/2/w/2000|imageMogr2/auto-orient";
                if (content.getEditorContent().contains(logPic)) {
                    String s = content.getEditorContent().replace(logPic, chamber.getLogo());
                    content.setEditorContent(s);
                }
                return content;
            }).collect(Collectors.toList());
            certPageContentMapper.batchInsertSelective(pageContentList);
        }
        return copy;
    }

    public Map<Integer, ZpCert> getCertMap() {
        boolean prod = SpringUtil.getActiveProfile().equals("prod");
        List<Integer> certIds = Stream.of(1017, 1018, 1019, 1020, 1021).collect(Collectors.toList());
        if (prod) {
            certIds = certIds.stream().map(e -> e + 1999).collect(Collectors.toList());
        }
        Map<Integer, ZpCert> certMap = certService.getCertByIds(certIds);
        setCertPage(certIds, certMap);
        return certMap;
    }

    private void setCertPage(List<Integer> certIds, Map<Integer, ZpCert> certMap) {
        ZPExample example = new ZPExample(ZpCertPage.class);
        example.or().andIn("certId", certIds).andEqualTo("deleted", 0);
        Map<Integer, List<ZpCertPage>> pageMap = certPageMapper.selectByExample(example).stream().collect(Collectors.groupingBy(ZpCertPage::getCertId));
        ZPExample example2 = new ZPExample(ZpCertPageContent.class);
        example2.or().andIn("certId", certIds).andEqualTo("deleted", 0);
        List<ZpCertPageContent> certPageContents = certPageContentMapper.selectByExample(example2);
        Map<Integer, List<ZpCertPageContent>> contentMap = certPageContents.stream().collect(Collectors.groupingBy(ZpCertPageContent::getPageId));
        for (Map.Entry<Integer, List<ZpCertPage>> entry : pageMap.entrySet()) {
            for (ZpCertPage certPage : entry.getValue()) {
                certPage.setCertPageContentList(contentMap.get(certPage.getId()));
            }
        }
        for (Map.Entry<Integer, ZpCert> entry : certMap.entrySet()) {
            List<ZpCertPage> certPages = pageMap.get(entry.getKey());
            entry.getValue().setPages(certPages);
        }
    }

    @Autowired
    private XhyMinaStyleConfigMapper minaStyleConfigMapper;

    public void transMinaConfig(Integer shId) {
        XhyMinaStyleConfig minaStyleConfig = minaStyleConfigMapper.selectByPrimaryKey(shId);
        if (minaStyleConfig == null) {
            return;
        }
        List<Integer> funcIds = Arrays.stream(minaStyleConfig.getHomeModules().split(",")).filter(StringUtils::isNotBlank).map(Integer::valueOf).collect(Collectors.toList());
        HomeModuleConfigJson homeModuleConfigJson = new HomeModuleConfigJson();
        homeModuleConfigJson.setType("function");
        homeModuleConfigJson.setFunctionIds(funcIds);
        minaStyleConfig.setHomeModuleJson(homeModuleConfigJson);
        MyMenuConfigJson myMenuConfigJson = new MyMenuConfigJson();
        myMenuConfigJson.setType("function");
        List<MyMenuConfigJson.MyMenuConfigItem> myMenuConfigItems = JsonUtils.jsonToList(minaStyleConfig.getMyMenuConfig(), MyMenuConfigJson.MyMenuConfigItem.class);
        myMenuConfigJson.setConfigs(myMenuConfigItems);
        minaStyleConfig.setMyMenuConfigJson(myMenuConfigJson);
        minaStyleConfigMapper.updateByPrimaryKeySelective(minaStyleConfig);
    }

    public void initPointApplyProcess() {
        List<XhyGlobalProcessConfig> processConfigs = processConfigMapper.selectAll();
        for (XhyGlobalProcessConfig processConfig : processConfigs) {
            Integer templateId = processTemplateService.initProcessTemplate(processConfig.getId(), "专家积分审核");
            processConfig.setExpertPointApply(templateId);
            templateId = processTemplateService.initProcessTemplate(processConfig.getId(), "会员积分审核");
            processConfig.setMemberPointApply(templateId);
        }
        processConfigMapper.batchUpdateSelective(processConfigs);
    }

    @Autowired
    private JobService jobService;

    @Transactional(rollbackFor = Exception.class)
    public void transOfferJob(Integer shId) {
        ZPExample example = new ZPExample(TKJob.class);
        Example.Criteria criteria = example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0);
        criteria.andEqualTo("type", 2);
        example.setOrderByClause("sort_order");
        List<TKJob> jobList = jobMapper.selectByExample(example);
        if (jobList.isEmpty()) {
            return;
        }
        List<TkChamberBranch> chamberBranches = chamberBranchService.getChamberBranches(shId, null, null);
        Map<Integer, Integer> branchTypeMap = chamberBranches.stream().collect(Collectors.toMap(TkChamberBranch::getId, TkChamberBranch::getBranchType));
        jobList.forEach(e -> e.setBranchType(branchTypeMap.getOrDefault(e.getBranchId(), 1)));
        Map<Integer, List<TKJob>> map = jobList.stream().collect(Collectors.groupingBy(TKJob::getBranchType));
        for (List<TKJob> jobs : map.values()) {
            Map<String, Integer> uniqJobMap = jobs.stream().collect(Collectors.toMap(TKJob::getJobName, TKJob::getId, (a, b) -> a));
            jobs.forEach(e -> {
                e.setRoleId(uniqJobMap.get(e.getJobName()));
                e.setDeleted(e.getRoleId().equals(e.getId()) ? 0 : 1);
            });
        }
        AtomicInteger sort = new AtomicInteger(0);
        jobList.stream().filter(e -> e.getDeleted() == 0).sorted(Comparator.comparing(TKJob::getSortOrder)).forEach(e -> {
            e.setSortOrder(sort.incrementAndGet());
        });
        jobMapper.batchUpdateSelective(jobList);
        Map<String, String> idMap = jobList.stream().filter(e -> e.getDeleted() == 1).collect(Collectors.toMap(e -> e.getId().toString(), e -> e.getRoleId().toString()));
        if (idMap.isEmpty()) {
            return;
        }
        example = new ZPExample(XhyMember.class);
        example.or().andIn("jobId", idMap.keySet()).andEqualTo("deleted", 0);
        List<XhyMember> members = memberMapper.selectByExample(example);
        if (members.isEmpty()) {
            return;
        }
        for (XhyMember member : members) {
            member.setJobId(idMap.containsKey(member.getJobId().toString()) ? Integer.parseInt(idMap.get(member.getJobId().toString())) : null);
        }
        memberMapper.batchUpdateSelective(members);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<Long> memberIds = members.stream().map(XhyMember::getId).collect(Collectors.toList());
        List<XhyFormAnswer> answers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), memberIds);
        if (answers.isEmpty()) {
            return;
        }
        for (XhyFormAnswer answer : answers) {
            answer.getAnswers().stream().filter(e -> Objects.equals(StaticFieldPool.JOB_ID.getFieldProperty(), e.getFieldProperty())).findAny().ifPresent(e -> {
                e.getAnswerItems().forEach(a -> a.setBizValue(idMap.get(a.getBizValue())));
            });
        }
        formService.batchUpdateAnswer(answers);
    }

    @Autowired
    private XhyProcessNodeMapper nodeMapper;
    @Autowired
    private XhyProcessNodeUserMapper nodeUserMapper;
    @Autowired
    private XhyProcessGroupUserMapper groupUserMapper;
    @Autowired
    private XhyProcessGroupMapper groupMapper;
    @Autowired
    private UserService userService;

    @Transactional(rollbackFor = Exception.class)
    public void transExpertGroup() {
        List<String> expertNodeType = Stream.of("expertComment", "expertSign").collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.or().andIn("type", expertNodeType).andEqualTo("deleted", 0);
        List<XhyProcessNode> nodes = nodeMapper.selectByExample(example);
        List<Long> groupIds = nodes.stream().map(XhyProcessNode::getOperateUserId).filter(Objects::nonNull).filter(e -> e > 0).collect(Collectors.toList());
        example = new ZPExample(XhyProcessNodeUser.class);
        example.or().andEqualTo("deleted", 0);
        List<XhyProcessNodeUser> nodeUsers = nodeUserMapper.selectByExample(example);
        List<Long> groupIds2 = nodeUsers.stream().map(XhyProcessNodeUser::getGroupId).filter(Objects::nonNull).filter(e -> e > 0).collect(Collectors.toList());
        groupIds.addAll(groupIds2);
        example = new ZPExample(XhyProcessGroup.class);
        example.or().andEqualTo("deleted", 0).andIn("id", groupIds);
        List<XhyProcessGroup> groups = groupMapper.selectByExample(example);
        Map<Long, Long> map = new HashMap<>();
        groups.forEach(e -> {
            long id = SequenceUtils.getLongSequence();
            map.put(e.getId(), id);
            e.setId(id);
            e.setIsExpert(true);
        });
        groupMapper.batchInsertSelectiveWithoutGeneratedKeys(groups);
        nodes.forEach(e -> e.setOperateUserId(map.get(e.getOperateUserId())));
        nodeUsers.forEach(e -> e.setGroupId(map.get(e.getGroupId())));
        nodeUserMapper.batchUpdateSelective(nodeUsers);
        nodeMapper.batchUpdateSelective(nodes);
        example = new ZPExample(XhyProcessGroupUser.class);
        example.or().andEqualTo("deleted", 0).andIn("groupId", groupIds);
        List<XhyProcessGroupUser> groupUsers = groupUserMapper.selectByExample(example);
        groupUsers.forEach(e -> {
            e.setId(null);
            e.setGroupId(map.get(e.getGroupId()));
        });
        groupUserMapper.batchInsertSelective(groupUsers);
        List<Long> userIds = groupUsers.stream().map(XhyProcessGroupUser::getSubjectId).collect(Collectors.toList());
        example = new ZPExample(ZpExpertInfo.class);
        example.and().andIn("userId", userIds).andEqualTo("deleted", 0);
        Map<Long, Integer> exists = expertInfoMapper.selectByExample(example).stream().collect(Collectors.toMap(ZpExpertInfo::getUserId, ZpExpertInfo::getShId, (a, b) -> a));
        List<Long> addUser = userIds.stream().filter(e -> !exists.containsKey(e)).collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(addUser);
        List<ZpExpertInfo> expert = addUser.stream().map(e -> {
            XhyUser user = userMap.get(e);
            if (user == null) {
                return null;
            }
            ZpExpertInfo expertInfo = new ZpExpertInfo();
            expertInfo.setId(SequenceUtils.getLongSequence());
            expertInfo.setUserId(user.getId());
            expertInfo.setShId(user.getShId());
            expertInfo.setCreateTime(new Date());
            return expertInfo;
        }).filter(Objects::nonNull).collect(Collectors.toList());
        expertInfoMapper.batchInsertSelectiveWithoutGeneratedKeys(expert);
    }

    @Autowired
    private RedisUtil redisUtil;

    public void transFieldCount() {
        ZPExample example = new ZPExample(XhyFormField.class);
        example.or().andEqualTo("deleted", 0).andEqualTo("counterEnable", 1);
        List<XhyFormField> fields = fieldMapper.selectByExample(example);
        fields.forEach(e -> {
            if (e.getOption() != null) {
                e.getOption().forEach(o -> {
                    redisUtil.set(Constants.FIELD_OPTION_COUNT + e.getId() + ":" + o.getId(), o.getC());
                });
            }
        });
    }

    public void resetOfferJob(Integer shId) {
        ZPExample example = new ZPExample(TKJob.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andEqualTo("type", 2);
        List<TKJob> jobList = jobMapper.selectByExample(example);
        if (jobList.isEmpty()) {
            return;
        }
        Map<Integer, List<TKJob>> listMap = jobList.stream().collect(Collectors.groupingBy(TKJob::getBranchType));
        for (List<TKJob> list : listMap.values()) {
            AtomicInteger sort = new AtomicInteger(0);
            list.stream().sorted(Comparator.comparing(TKJob::getRoleCode).thenComparing(TKJob::getSortOrder)).forEach(e -> e.setSortOrder(sort.incrementAndGet()));
        }
        jobMapper.batchUpdateSelective(jobList);
    }

    public void fillExpertNodeForm() {
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andLike("type", "%expert%").andIsNull("formId");
        List<XhyProcessNode> nodes = nodeMapper.selectByExample(example);
        nodes.forEach(e -> {
            Long processForm = formService.createProcessForm(e.getShId(), 3, e.getName());
            e.setFormId(processForm);
        });
        nodeMapper.batchUpdateSelective(nodes);
    }

    @Autowired
    private XhyProcessLogMapper processLogMapper;
    @Autowired
    private XhyProcessNodeMapper processNodeMapper;
    @Autowired
    private DeclareClient declareClient;
    @Autowired
    private XhyProcessMapper processMapper;

    public void fillExpertSignScore() {
        ZPExample example = new ZPExample(XhyProcessNode.class);
        example.and().andEqualTo("type", ProcessNodeTypeEnum.EXPERT_SIGN.getCode());
        List<XhyProcessNode> processNodes = processNodeMapper.selectByExample(example);
        List<Long> nodeIds = processNodes.stream().map(XhyProcessNode::getId).collect(Collectors.toList());
        example = new ZPExample(XhyProcessLog.class);
        example.and().andIn("nodeId", nodeIds).andEqualTo("deleted", 0);
        List<XhyProcessLog> processLogs = processLogMapper.selectByExample(example);
        Map<Integer, List<XhyProcessNode>> nodeMap = new HashMap<>();
        for (XhyProcessLog processLog : processLogs) {
            XhyProcess process = processMapper.selectByPrimaryKey(processLog.getProcessId());
            List<XhyProcessNode> nodeList;
            if (nodeMap.containsKey(process.getProcessTemplateId())) {
                nodeList = nodeMap.get(process.getProcessTemplateId());
            } else {
                nodeList = processTemplateService.findNodesByTemplateId(process.getShId(), process.getProcessTemplateId(), true);
                nodeMap.put(process.getProcessTemplateId(), nodeList);
            }
            int sort = 0;
            int idx = 0;
            for (XhyProcessNode node : nodeList) {
                idx++;
                if (Objects.equals(node.getId(), processLog.getNodeId())) {
                    sort = idx;
                }
            }
            Long preNodeId = null;
            for (int i = sort - 1; i > 0; i--) {
                String type = nodeList.get(i).getType();
                if (Objects.equals(type, ProcessNodeTypeEnum.EXPERT_COMMENT.getCode())) {
                    preNodeId = nodeList.get(i).getId();
                    break;
                }
            }
            if (preNodeId == null) {
                processLog.setFinalScore(processLog.getScore());
                continue;
            }
            List<ExpertCommentProcessLog> expertCommentLogs = processMapper.getProcessLastExpertCommentLogs(processLog.getShId(), processLog.getProcessId(), Collections.singletonList(preNodeId));
            Boolean needTrimMin = declareClient.getNeedTrimMin(process.getSubjectId());
            BigDecimal score = ExpertCommentScoreUtils.computeAvg(expertCommentLogs, needTrimMin);
            processLog.setFinalScore(processLog.getScore() + score.doubleValue());
        }
        processLogMapper.batchUpdateSelective(processLogs);
    }
}
