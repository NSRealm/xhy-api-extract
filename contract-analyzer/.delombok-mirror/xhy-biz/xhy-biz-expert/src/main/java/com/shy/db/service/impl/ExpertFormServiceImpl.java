package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.bo.*;
import com.shy.common.dto.ExpertFormInfo;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.ExpertFormDto;
import com.shy.common.dto.bizForm.UserFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.OpEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.process.enums.ProcessTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.JsonUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpExpertApplyMapper;
import com.shy.db.dao.ZpExpertInfoMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.service.support.ExpertApplyTypeSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.spi.form.FormFieldAuditResult;
import com.shy.db.spi.form.FormFieldAuditSpi;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.util.stream.Collectors;
import static com.shy.common.enums.StaticFieldPool.COMPANY_NAME;
import static com.shy.common.enums.StaticFieldPool.MOBILE;

@Service
public class ExpertFormServiceImpl implements ExpertFormService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertFormServiceImpl.class);
    @Autowired
    private ZpExpertInfoMapper expertInfoMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private UserService userService;
    @Autowired
    private ProcessConfigReadService processConfigReadService;
    @Autowired
    private FormFieldAuditSpi formFieldAuditSpi;
    @Autowired
    private ExpertCoreService expertCoreService;
    @Autowired
    private ExpertTagService expertTagService;
    @Autowired
    private ZpExpertApplyMapper expertApplyMapper;
    @Autowired
    private ActorTypeService actorTypeService;
    @Autowired
    private ActorTypeRefService actorTypeRefService;
    @Autowired
    private ExpertApplyTypeService expertApplyTypeService;
    @Autowired
    private ExpertApplyTypeSupport expertApplyTypeSupport;
    /**
     * 主体类型：1 人员 2 单位（对应 {@code xhy_actor_type.subject_type}）
     */
    private static final Integer SUBJECT_TYPE_PERSON = 1;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertFormInfo expertDetail(Integer shId, Long expertId) {
        ZpExpertInfo expertInfo = expertInfoMapper.selectByPrimaryKeyWithTenant(expertId, shId);
        AssertUtils.error(expertInfo == null, "未找到专家信息！");
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        BizFormRecordIdComposite recordIdComposite = BizFormRecordIdComposite.builder().shId(shId).expertId(expertId).userId(expertInfo.getUserId()).recordId(expertId).formId(formConfig.getExpertForm()).build();
        List<FormPageBo> pageBoList = formService.getBizFormAnswers(recordIdComposite);
        if (repairSubFormAnswersFromApplyIfNeeded(shId, expertId, formConfig.getExpertForm())) {
            pageBoList = formService.getBizFormAnswers(recordIdComposite);
        }
        ExpertFormInfo result = new ExpertFormInfo();
        result.setExpertId(expertId);
        result.setUserId(expertInfo.getUserId());
        fillExpertTypePages(shId, formConfig.getExpertForm(), expertId, expertInfo.getUserId(), pageBoList, result);
        return result;
    }

    /**
     * 按该专家所属的**专家类型**拼页签：每个类型一套（个人信息页换成该类型的资料字段），
     * 第一套放 {@code formPages} 保持老端（会员管理系统等）的渲染结构不变，
     * 全部分组放 {@code expertTypePages} 供需要分 tab 的一端使用；没有专家类型归属时原样返回。
     */
    private void fillExpertTypePages(Integer shId, Long expertFormId, Long expertId, Long userId, List<FormPageBo> pageBoList, ExpertFormInfo result) {
        List<XhyExpertApplyType> expertTypes = listExpertApplyTypes(shId, userId);
        if (expertTypes.isEmpty()) {
            result.setFormPages(pageBoList);
            return;
        }
        List<ExpertFormInfo.ExpertTypePages> groups = new ArrayList<>(expertTypes.size());
        for (XhyExpertApplyType expertType : expertTypes) {
            // 类型名称用配置表里的（协会可在申请配置里改名，专家库 tab 也是这个名字）
            ExpertFormInfo.ExpertTypePages group = new ExpertFormInfo.ExpertTypePages();
            group.setActorTypeId(expertType.getActorTypeId());
            group.setTypeName(expertType.getTypeName());
            // 资料表单从关联的人员类型推；人员类型已被删除时取不到，这一套退回专家表单原样（不替换）
            XhyActorType actorType = actorTypeService.getById(expertType.getActorTypeId());
            // 每个类型各拷贝一份页结构再换字段：替换会就地改页上的字段，共用一份会让几套内容互相覆盖
            group.setFormPages(expertApplyTypeSupport.replacePersonPage(shId, expertFormId, expertId, userId, actorType == null ? null : actorType.getFormId(), copyPages(pageBoList)));
            groups.add(group);
        }
        result.setFormPages(groups.get(0).getFormPages());
        result.setExpertTypePages(groups);
    }

    @Override
    public List<FormPageBo> getExpertFormPages(Integer shId, Long actorTypeId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        AssertUtils.error(formConfig == null || formConfig.getExpertForm() == null, "未配置专家表单！");
        Long expertFormId = formConfig.getExpertForm();
        // 取页签的口径与秘书处新增专家页原来用的 /form/pageWithAnswer 完全一致，只多一步按类型替换个人信息页：
        // 默认类型不替换，避免"不额外增加类型的协会"看到的字段与改动前有任何差别
        List<FormPageBo> pages = formService.getPagesWithAnswer(shId, expertFormId, null, false);
        // 新增专家页还没有记录、也没有答案，替换只为出该类型的字段
        return expertApplyTypeSupport.replacePersonPage(shId, expertFormId, null, null, expertApplyTypeService.getTypeFormId(shId, actorTypeId), pages);
    }

    /**
     * 取「个人信息」页上属于该专家类型专属的字段（默认专家类型没有这类字段，返回空）。
     * <p>
     * 类型专属 = 不来自属人/属专家资料池（{@code ref_id} 为空）的字段，它们的答案不落任何资料池，
     * 必须跟着专家答案一起存，专家详情与扫描件导出才读得到。
     */
    private List<FormFieldBo> listTypeOnlyFields(Long actorTypeId, FormPageBo userPage) {
        if (actorTypeId == null || ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
            return new ArrayList<>(0);
        }
        return expertApplyTypeSupport.listTypeOnlyFields(userPage);
    }

    /**
     * 查该专家**配成专家类型**的那些类型（启用中的，按专家类型的排序 —— 与专家库 tab 的顺序一致）。
     * <p>
     * 不能直接用 {@code xhy_actor_type_ref} 里的全部类型：那张表里还有从业登记、会员等其它入口建的归属，
     * 它们不是专家类型，当成专家详情的 tab 会把这个人所有的从业类型都列出来。
     */
    private List<XhyExpertApplyType> listExpertApplyTypes(Integer shId, Long userId) {
        if (userId == null) {
            return new ArrayList<>(0);
        }
        List<Long> typeIds = actorTypeRefService.listTypeIdsBySubject(shId, SUBJECT_TYPE_PERSON, userId);
        if (CollUtil.isEmpty(typeIds)) {
            return new ArrayList<>(0);
        }
        // 详情/类型页签按 ref 出全部类型；停用的类型只要有归属仍要显示，不能只取启用中的
        return expertApplyTypeService.getList(shId, null).stream().filter(e -> e.getActorTypeId() != null && typeIds.contains(e.getActorTypeId())).collect(Collectors.toList());
    }

    /**
     * 页签浅拷贝：{@code FormPageBo} 与 {@code PageFieldBo} 都要新对象（替换字段时会就地改），
     * 页里的字段对象沿用原引用即可（替换是把整份字段列表换掉，不改原字段本身）。
     */
    private List<FormPageBo> copyPages(List<FormPageBo> pages) {
        if (CollUtil.isEmpty(pages)) {
            return new ArrayList<>(0);
        }
        List<FormPageBo> copies = new ArrayList<>(pages.size());
        for (FormPageBo page : pages) {
            FormPageBo pageCopy = new FormPageBo();
            BeanUtils.copyProperties(page, pageCopy);
            List<PageFieldBo> fieldAnswers = page.getPageFieldAnswers();
            if (CollUtil.isNotEmpty(fieldAnswers)) {
                List<PageFieldBo> answerCopies = new ArrayList<>(fieldAnswers.size());
                for (PageFieldBo fieldAnswer : fieldAnswers) {
                    PageFieldBo answerCopy = new PageFieldBo();
                    BeanUtils.copyProperties(fieldAnswer, answerCopy);
                    answerCopy.setFields(fieldAnswer.getFields() == null ? new ArrayList<>(0) : new ArrayList<>(fieldAnswer.getFields()));
                    answerCopies.add(answerCopy);
                }
                pageCopy.setPageFieldAnswers(answerCopies);
            }
            copies.add(pageCopy);
        }
        return copies;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveExpertInfo(ExpertFormInfo expertFormInfo) {
        List<FormPageBo> formPages = expertFormInfo.getFormPages();
        FormPageBo userPage = formPages.stream().filter(e -> e.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType())).findAny().orElse(null);
        AssertUtils.error(userPage == null, "未找到个人信息页！");
        AssertUtils.error(CollUtil.isEmpty(userPage.getPageFieldAnswers()), "未找到个人信息字段！");
        FormPageBo expertPage = formPages.stream().filter(e -> e.getFlag().equals(SubjectEnum.EXPERT_FIELD_FORM.getSubjectType())).findAny().orElse(null);
        AssertUtils.error(expertPage == null, "未找到专业信息页！");
        AssertUtils.error(CollUtil.isEmpty(expertPage.getPageFieldAnswers()), "未找到专业信息字段！");
        PageFieldBo userAns = userPage.getPageFieldAnswers().get(0);
        // 非默认专家类型的「个人信息」页上除了属人资料池的字段，还有该类型专属的字段（ref_id 为空）：
        // 它们不随 updatePersonInfo 写回用户资料，只能跟着专家答案一起存，否则详情与扫描件里这些资料读不到。
        // 这里必须在下面改写字段 id 之前取（改写后字段自己的 id 丢了，答案会存到错误的 key 上）
        List<FormFieldBo> typeOnlyFields = listTypeOnlyFields(expertFormInfo.getActorTypeId(), userPage);
        // 保存专家时按字段的 idx 分答案行（saveAnswers 里 groupingBy(字段的 idx)），
        // 类型专属字段也要给上 idx，否则保存时因 idx 为空直接报错
        int personIdx = userAns.getIdx() == null ? 1 : userAns.getIdx();
        typeOnlyFields.forEach(e -> e.setIdx(personIdx));
        userAns.getFields().forEach(e -> e.setId(e.getRefId()));
        UserFormDto userFormDto = new UserFormDto();
        userFormDto.setShId(expertFormInfo.getShId());
        userFormDto.setFormAnswers(userAns.getFields());
        userFormDto.fillPropertyValues();
        // 添加专家时这个人可能已经是别的类型的专家：先认出来复用原专家记录，走"补一个类型"而不是报"专家已存在"
        adoptExistExpertWhenAddType(expertFormInfo, userFormDto);
        userService.updatePersonInfo(userFormDto, OpEnum.SYSTEM_ADMIN.getCode(), false, true);
        expertFormInfo.setUserId(userFormDto.getUserId());
        checkExpertExist(userFormDto.getUserId(), expertFormInfo.getExpertId());
        ExpertFormDto expertFormDto = new ExpertFormDto();
        expertFormDto.setFormAnswers(expertPage.getPageFieldAnswers().get(0).getFields());
        expertFormDto.fillPropertyValues();
        if (expertFormInfo.getExpertId() == null) {
            ZpExpertInfo expertInfo = new ZpExpertInfo();
            BeanUtils.copyProperties(expertFormDto, expertInfo);
            expertInfo.setShId(expertFormInfo.getShId());
            expertInfo.setId(SequenceUtils.getLongSequence());
            expertInfo.setUserId(userFormDto.getUserId());
            expertInfo.setSortOrder(expertCoreService.getMaxSort(expertFormInfo.getShId()));
            expertInfoMapper.insertSelective(expertInfo);
            expertFormInfo.setExpertId(expertInfo.getId());
        } else {
            ZpExpertInfo expertInfo = new ZpExpertInfo();
            BeanUtils.copyProperties(expertFormDto, expertInfo);
            expertInfo.setId(expertFormInfo.getExpertId());
            expertInfo.setUserId(userFormDto.getUserId());
            expertInfoMapper.updateByPrimaryKeySelective(expertInfo);
        }
        expertTagService.processExpertTagItems(expertFormInfo.getExpertId(), expertFormInfo.getShId(), expertFormDto.getClassificationIdList());
        formPages.removeIf(e -> e.getFlag().equals(SubjectEnum.PERSON_FIELD_FORM.getSubjectType()));
        for (FormPageBo formPage : formPages) {
            int idx = 1;
            for (PageFieldBo fields : formPage.getPageFieldAnswers()) {
                for (FormFieldBo field : fields.getFields()) {
                    field.setIdx(fields.getIdx() == null ? idx : fields.getIdx());
                }
                idx++;
            }
        }
        List<FormFieldBo> fieldBoList = formPages.stream().flatMap(e -> e.getPageFieldAnswers().stream()).flatMap(e -> e.getFields().stream()).collect(Collectors.toList());
        // 类型专属的个人资料补进来：它们按字段在库里的页归属落行，专家详情再按原始答案行取回来
        fieldBoList.addAll(typeOnlyFields);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(expertFormInfo.getShId());
        XhyFormAnswer formAnswer = new XhyFormAnswer();
        formAnswer.setFormId(formConfig.getExpertForm());
        formAnswer.setRecordId(expertFormInfo.getExpertId());
        formAnswer.setShId(expertFormInfo.getShId());
        formAnswer.setAnswers(fieldBoList);
        formService.saveAnswers(formAnswer, false);
        // 专家的类型以主体↔类型归属为准：保存后按所选的专家类型建一条归属（默认专家类型不建）。
        // 审核入库与秘书处手工添加走同一条路，归属只在这里建一次。
        Long actorTypeId = expertFormInfo.getActorTypeId();
        if (actorTypeId != null && !ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
            actorTypeRefService.upsert(expertFormInfo.getShId(), SUBJECT_TYPE_PERSON, expertFormInfo.getUserId(), actorTypeId);
        }
    }

    @Override
    public void batchInsert(List<ExpertFormDto> addExpertInfos, Integer shId) {
        if (addExpertInfos.isEmpty()) {
            return;
        }
        Integer maxSort = expertCoreService.getMaxSort(shId);
        List<ZpExpertInfo> addList = new ArrayList<>();
        for (ExpertFormDto expertFormDto : addExpertInfos) {
            ZpExpertInfo expertInfo = new ZpExpertInfo();
            BeanUtils.copyProperties(expertFormDto, expertInfo);
            expertInfo.setSortOrder(maxSort);
            expertInfo.setId(expertFormDto.getExpertId());
            expertInfo.setShId(shId);
            expertInfo.setCreateTime(new Date());
            addList.add(expertInfo);
            maxSort++;
        }
        expertInfoMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
        dealFormAnswer(addExpertInfos, shId);
    }

    @Override
    public void batchUpdate(List<ExpertFormDto> updateExpertInfos, Integer shId) {
        if (updateExpertInfos.isEmpty()) {
            return;
        }
        List<ZpExpertInfo> updateList = new ArrayList<>();
        for (ExpertFormDto expertFormDto : updateExpertInfos) {
            ZpExpertInfo expertInfo = new ZpExpertInfo();
            BeanUtils.copyProperties(expertFormDto, expertInfo);
            expertInfo.setId(expertFormDto.getExpertId());
            expertInfo.setUpdateTime(new Date());
            updateList.add(expertInfo);
        }
        expertInfoMapper.batchUpdateSelective(updateList);
        dealFormAnswer(updateExpertInfos, shId);
    }

    @Override
    public Map<Long, Map<Long, List<List<FormFieldBo>>>> getExpertFields(Integer shId, Long expertId) {
        ExpertFormInfo expertFormInfo = expertDetail(shId, expertId);
        Map<Integer, List<List<FormFieldBo>>> expertFields = expertFormInfo.getFormPages().stream().collect(Collectors.toMap(FormPageBo::getFlag, e -> e.getPageFieldAnswers().stream().map(PageFieldBo::getFields).collect(Collectors.toList())));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Map<Long, Map<Long, List<List<FormFieldBo>>>> result = new HashMap<>();
        Map<Long, List<List<FormFieldBo>>> expert = new HashMap<>();
        Map<Long, List<List<FormFieldBo>>> user = new HashMap<>();
        expert.put(0L, expertFields.get(28));
        user.put(0L, expertFields.get(26));
        result.put(formConfig.getExpertForm(), expert);
        result.put(formConfig.getUserForm(), user);
        return result;
    }

    @Override
    public Map<Long, List<List<FormFieldBo>>> getExpertFieldMap(Integer shId, Long userId) {
        ZpExpertInfo expertInfo = expertCoreService.getByUserId(userId);
        if (expertInfo == null) {
            return null;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formConfig.getExpertForm(), expertInfo.getId());
        Map<Long, List<List<FormFieldBo>>> expert = new HashMap<>();
        expert.put(0L, Collections.singletonList(formAnswer.getAnswers()));
        return expert;
    }

    @Override
    public Map<Long, List<FormAnswerItem>> bringFieldAnswers(Integer shId, Long formId, Long userId) {
        ZpExpertInfo expert = expertCoreService.getByUserId(userId);
        if (expert == null) {
            return null;
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, true);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer userAns = formService.getAnsByRecordIdLimitOne(formConfig.getId(), formConfig.getUserPool(), userId);
        if (userAns == null || CollUtil.isEmpty(userAns.getAnswers())) {
            log.error("====未找到用户表单答案，userId：{}", userId);
            return null;
        }
        Map<String, List<FormAnswerItem>> userAnsMap = userAns.getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        Map<Long, List<FormAnswerItem>> result = fields.stream().filter(e -> userAnsMap.containsKey(e.getAnswerMapKey())).collect(Collectors.toMap(XhyFormField::getId, e -> userAnsMap.get(e.getAnswerMapKey())));
        List<XhyFormPage> pageList = formService.getPageList(shId, formConfig.getExpertForm());
        XhyFormPage expertPage = pageList.stream().filter(e -> Objects.equals(SubjectEnum.EXPERT_FIELD_FORM.getSubjectType(), e.getFlag())).findAny().orElse(null);
        if (expertPage == null) {
            return result;
        }
        Map<Long, List<XhyFormAnswer>> map = formService.getAnsByRecordId(shId, formConfig.getExpertForm(), expert.getId());
        List<XhyFormAnswer> pageAns = map.get(expertPage.getId());
        if (CollUtil.isEmpty(pageAns)) {
            return result;
        }
        Map<String, List<FormAnswerItem>> expertAnsMap = pageAns.get(0).getAnswers().stream().collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        Map<Long, List<FormAnswerItem>> expertAns = fields.stream().filter(e -> expertAnsMap.containsKey(e.getAnswerMapKey())).collect(Collectors.toMap(XhyFormField::getId, e -> expertAnsMap.get(e.getAnswerMapKey())));
        result.putAll(expertAns);
        return result;
    }

    @Override
    public void updateExpertInfoByForm(ZpExpertInfo expert, List<FormFieldBo> answers) {
        Map<String, List<FormAnswerItem>> ansMap = answers.stream().filter(e -> CollUtil.isNotEmpty(e.getAnswerItems())).collect(Collectors.toMap(FormFieldBo::getAnswerMapKey, FormFieldBo::getAnswerItems));
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(expert.getShId());
        List<XhyFormField> fields = formService.getFields(expert.getShId(), formConfig.getExpertForm(), false);
        fields.removeIf(e -> !ansMap.containsKey(e.getAnswerMapKey()));
        if (fields.isEmpty()) {
            return;
        }
        List<FormFieldBo> fieldBoList = fields.stream().map(XhyFormField::trans2Bo).peek(e -> e.setAnswerItems(ansMap.get(e.getAnswerMapKey()))).collect(Collectors.toList());
        Map<Long, List<FormFieldBo>> pageFieldMap = fieldBoList.stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
        List<XhyFormPage> pageList = formService.getPageList(expert.getShId(), formConfig.getExpertForm());
        Map<Long, Integer> pageFlagMap = pageList.stream().filter(e -> e.getFlag() > 0).collect(Collectors.toMap(XhyFormPage::getId, XhyFormPage::getFlag));
        for (Map.Entry<Long, List<FormFieldBo>> entry : pageFieldMap.entrySet()) {
            Integer flag = pageFlagMap.get(entry.getKey());
            if (flag == null) {
                continue;
            }
            if (Objects.equals(flag, SubjectEnum.PERSON_FIELD_FORM.getSubjectType())) {
                UserFormDto userFormDto = new UserFormDto();
                userFormDto.setFormAnswers(entry.getValue());
                userFormDto.setShId(expert.getShId());
                userFormDto.setUserId(expert.getUserId());
                userFormDto.fillPropertyValues();
                entry.getValue().forEach(e -> e.setId(e.getRefId()));
                userService.updatePersonInfo(userFormDto, OpEnum.PERSON.getCode(), true, false);
            }
            if (Objects.equals(flag, SubjectEnum.EXPERT_FIELD_FORM.getSubjectType())) {
                ExpertFormDto expertFormInfo = new ExpertFormDto();
                expertFormInfo.setFormAnswers(entry.getValue());
                expertFormInfo.setExpertId(expert.getId());
                expertFormInfo.setUserId(expert.getUserId());
                expertFormInfo.fillPropertyValues();
                BeanUtils.copyProperties(expertFormInfo, expert);
                expertInfoMapper.updateByPrimaryKeySelective(expert);
                XhyFormAnswer formAnswer = new XhyFormAnswer();
                formAnswer.setShId(expert.getShId());
                formAnswer.setRecordId(expert.getId());
                formAnswer.setFormId(formConfig.getExpertForm());
                formAnswer.setPageId(entry.getKey());
                formAnswer.setAnswers(entry.getValue());
                formService.saveAnswers(formAnswer, false);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer updateSingleFieldAns(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Long userId) {
        XhyFormField field = formService.getFieldById(fieldAnswer.getFieldId());
        AssertUtils.error(field == null, "字段不存在");
        XhyGlobalProcessConfig processConfig = processConfigReadService.getProcessConfig(field.getShId());
        Integer processTemplateId = processConfig.getExpertModify();
        if (isUserEdit && field.getModifyAudit() && fieldAnswer.getProcessType() != null && processTemplateId != null && processTemplateId > 0 && fieldAnswer.getProcessType().equals(ProcessTypeEnum.EXPERT_MODIFY.getType())) {
            formFieldAuditSpi.addFieldAuditRecord(field.getShId(), field.getFormId(), fieldAnswer, processTemplateId, userId);
            return 0;
        } else {
            expertTagService.syncTagsFromFieldAnswer(fieldAnswer, field);
            if (COMPANY_NAME.getFieldProperty().equals(field.getFieldProperty())) {
                String companyName = fieldAnswer.getAnswers().isEmpty() ? "" : fieldAnswer.getAnswers().get(0).getAnswer();
                userService.bindingCompany(field.getShId(), fieldAnswer.getRecordId(), companyName, !isUserEdit);
            }
            if (field.getFieldProperty().equals(MOBILE.getFieldProperty())) {
                String mobile = fieldAnswer.getAnswers().get(0).getAnswer();
                AssertUtils.error(!PhoneUtil.isPhone(mobile), "手机号码格式错误，仅支持大陆及港澳台！");
                userService.checkMobileWithId(field.getShId(), mobile, fieldAnswer.getRecordId());
            }
            formService.updateSingleFieldAns(fieldAnswer, isUserEdit, false);
            return 1;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditField(Long id, Integer auditStatus, String auditRemark) {
        FormFieldAuditResult fieldAudit = formFieldAuditSpi.audit(id, auditStatus, auditRemark);
        if (!fieldAudit.isApproved()) {
            return;
        }
        Long recordId = fieldAudit.getRecordId();
        XhyFormField field = formService.getFieldById(fieldAudit.getFieldId());
        AssertUtils.error(field == null, "字段不存在");
        SingleFieldAnswer fieldAnswer = new SingleFieldAnswer();
        fieldAnswer.setRecordId(recordId);
        fieldAnswer.setAnswerId(fieldAudit.getAnswerId());
        fieldAnswer.setFieldId(fieldAudit.getFieldId());
        fieldAnswer.setAnswers(JsonUtils.jsonToList(fieldAudit.getNewAnswerJson(), FormAnswerItem.class));
        expertTagService.syncTagsFromFieldAnswer(fieldAnswer, field);
        formService.updateSingleFieldAns(fieldAnswer, false, false);
    }

    private void dealFormAnswer(List<ExpertFormDto> addExpertInfos, Integer shId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> answerList = addExpertInfos.stream().flatMap(e -> {
            Map<Long, List<FormFieldBo>> pageFieldMap = e.getFormAnswers().stream().collect(Collectors.groupingBy(FormFieldBo::getPageId));
            return pageFieldMap.entrySet().stream().flatMap(p -> {
                Map<Integer, List<FormFieldBo>> idxMap = p.getValue().stream().collect(Collectors.groupingBy(FormFieldBo::getIdx));
                return idxMap.entrySet().stream().map(idx -> {
                    XhyFormAnswer formAnswer = new XhyFormAnswer();
                    formAnswer.setShId(shId);
                    formAnswer.setPageId(p.getKey());
                    formAnswer.setIdx(idx.getKey());
                    formAnswer.setRecordId(e.getExpertId());
                    formAnswer.setFormId(formConfig.getExpertForm());
                    formAnswer.setAnswers(idx.getValue());
                    formAnswer.setAnswer(formAnswer.assembleAnswerMap());
                    return formAnswer;
                });
            });
        }).collect(Collectors.toList());
        formService.batchUpsertAnswer(answerList, true);
    }

    /**
     * 历史审核通过时未复制子表单答案的专家，从关联申请记录补全
     */
    private boolean repairSubFormAnswersFromApplyIfNeeded(Integer shId, Long expertId, Long expertFormId) {
        ZPExample example = new ZPExample(ZpExpertApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("expertId", expertId).andEqualTo("applyStatus", 1).andEqualTo("deleted", false);
        ZpExpertApply apply = expertApplyMapper.selectByExampleLimitOne(example);
        if (apply == null) {
            return false;
        }
        List<XhyFormField> fields = formService.getFields(shId, expertFormId, false);
        List<Long> refFormIds = fields.stream().filter(f -> FormFieldTypeEnum.SUB_FORM.getCode().equalsIgnoreCase(f.getParamType())).map(XhyFormField::getRefForm).filter(refForm -> refForm != null && refForm > 0).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(refFormIds)) {
            return false;
        }
        Long applyId = apply.getId().longValue();
        boolean repaired = false;
        for (Long refFormId : refFormIds) {
            Map<Long, List<XhyFormAnswer>> expertAns = formService.getAnsByRecordId(shId, refFormId, expertId);
            boolean hasAnswers = expertAns.values().stream().anyMatch(CollUtil::isNotEmpty);
            if (!hasAnswers) {
                formService.copyFormAnswer(shId, refFormId, applyId, expertId);
                repaired = true;
            }
        }
        return repaired;
    }

    /**
     * 添加专家时，这个人可能已经是专家：专家记录一人一条，而**类型归属可以有多条**（`xhy_actor_type_ref`）。
     * <p>
     * 指定了**非默认**专家类型时，这里认作"给这个人补一个类型"——复用原有专家记录继续保存，
     * 类型归属由本方法的调用方在保存末尾统一 upsert；默认专家类型不做兜底，重复添加仍按"专家已存在"拦下。
     * <p>
     * 补类型只把这一类型的资料加上去，不是把这个人原有资料清空：所以属人资料只用本次**填了值**的字段，
     * 免得秘书处只填几个字段就把该用户已有的姓名/手机号等写成空。
     */
    private void adoptExistExpertWhenAddType(ExpertFormInfo expertFormInfo, UserFormDto userFormDto) {
        if (expertFormInfo.getExpertId() != null) {
            return;
        }
        Long actorTypeId = expertFormInfo.getActorTypeId();
        if (actorTypeId == null || ExpertApplyTypeService.DEFAULT_ACTOR_TYPE_ID.equals(actorTypeId)) {
            return;
        }
        // 添加专家页只提交资料、不提交用户 id，按手机号/身份证认人
        Long userId = findExistUserId(userFormDto);
        if (userId == null) {
            return;
        }
        ZpExpertInfo existExpert = expertCoreService.getByUserId(userId);
        if (existExpert == null) {
            return;
        }
        expertFormInfo.setExpertId(existExpert.getId());
        expertFormInfo.setUserId(userId);
        if (CollUtil.isNotEmpty(userFormDto.getFormAnswers())) {
            userFormDto.setFormAnswers(userFormDto.getFormAnswers().stream().filter(e -> CollUtil.isNotEmpty(e.getAnswerItems())).collect(Collectors.toList()));
        }
    }

    /**
     * 按手机号 / 身份证找已存在的用户（添加专家场景没有用户 id）。
     */
    private Long findExistUserId(UserFormDto userFormDto) {
        if (StrUtil.isNotBlank(userFormDto.getMobile())) {
            XhyUser byMobile = userService.getExistMobile(userFormDto.getShId(), userFormDto.getMobile(), null);
            if (byMobile != null) {
                return byMobile.getId();
            }
        }
        if (StrUtil.isNotBlank(userFormDto.getIdCard())) {
            XhyUser byIdCard = userService.getByIdCards(userFormDto.getShId(), Collections.singletonList(userFormDto.getIdCard())).get(userFormDto.getIdCard());
            if (byIdCard != null) {
                return byIdCard.getId();
            }
        }
        return null;
    }

    private void checkExpertExist(Long userId, Long excludeExpertId) {
        if (userId == null) {
            return;
        }
        ZpExpertInfo expertInfo = expertCoreService.getByUserId(userId);
        if (expertInfo != null && (excludeExpertId == null || !excludeExpertId.equals(expertInfo.getId()))) {
            log.error("专家已存在,userId:{}", userId);
            throw new ValidateException("专家已存在!");
        }
    }
}
