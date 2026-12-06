package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.shy.common.annotation.OpLogAnnotation;
import com.shy.common.bo.BizFormRecordIdComposite;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.bo.FormPageBo;
import com.shy.common.bo.PageFieldBo;
import com.shy.common.dto.MemberFormInfo;
import com.shy.common.dto.FieldStatDto;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.dto.bizForm.MemberFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.vo.FieldStatVo;
import com.shy.common.vo.MemberListItem;
import com.shy.db.entity.XhyFormPage;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyFormAnswer;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.XhyGlobalFormConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyUser;
import com.shy.db.enums.MemberTypeEnum;
import com.shy.db.enums.UserTypeEnum;
import com.shy.db.service.UserQueryService;
import com.shy.db.service.*;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.shy.common.annotation.OpLogAnnotation.OpLogTypeEnum.UPDATE_MEMBER_FIELD;
import static com.shy.common.enums.StaticFieldPool.ID_CARD;
import static com.shy.common.enums.StaticFieldPool.MOBILE;

@Service
public class MemberFormServiceImpl implements MemberFormService {

    @Autowired
    private FormService formService;
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private UserQueryService userQueryService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private MemberFormFieldSideEffectHandler memberFormFieldSideEffectHandler;

    @Override
    public Map<Long, Map<Long, List<List<FormFieldBo>>>> memberAllFields(Integer shId, Long memberId, boolean onlyShow) {
        Map<Long, Map<Long, List<List<FormFieldBo>>>> result = new HashMap<>();
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long userId = null;
        Long companyId = null;
        Integer memberType = null;
        if (memberId != null) {
            XhyMember member = memberQueryService.getMemberById(memberId);
            companyId = member.getCompanyId() == 0 ? null : member.getCompanyId();
            XhyUser user = userQueryService.getById(member.getUserId());
            userId = user == null ? null : user.getId();
            memberType = member.getMemberType();
        }
        Map<Long, List<List<FormFieldBo>>> memberFields =
                formService.getFieldsWithAnswer(shId, formConfig.getMemberPool(), memberId, onlyShow);
        result.put(formConfig.getMemberForm(), memberFields);

        if (memberType == null || memberType.equals(MemberTypeEnum.COMPANY.getMemberType())) {
            Map<Long, List<List<FormFieldBo>>> companyFields =
                    formService.getFieldsWithAnswer(shId, formConfig.getCompanyPool(), companyId, onlyShow);
            result.put(formConfig.getCompanyForm(), companyFields);
            result.put(formConfig.getContactForm(),
                    getContactFields(shId, formConfig.getContactForm(), formConfig.getUserForm(), memberId, onlyShow));
            List<FormPageBo> delegatePages = getDelegateFields(shId, userId, onlyShow, formConfig);
            Map<Long, List<List<FormFieldBo>>> delegateFields = delegatePages.stream()
                    .collect(Collectors.toMap(FormPageBo::getId, e -> e.getPageFieldAnswers()
                            .stream().map(PageFieldBo::getFields).collect(Collectors.toList())));
            result.put(formConfig.getDelegateForm(), delegateFields);
        }
        Map<Long, List<List<FormFieldBo>>> userFields =
                formService.getFieldsWithAnswer(shId, formConfig.getUserForm(), userId, onlyShow);
        result.put(formConfig.getUserForm(), userFields);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateWithFields(Integer shId, MemberFormDto memberForm) {
        XhyMember member = new XhyMember();
        BeanUtils.copyProperties(memberForm, member);
        member.setId(memberForm.getMemberId());
        member.setUpdateTime(new Date());
        memberMapper.updateByPrimaryKeySelective(member);

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer ans = new XhyFormAnswer();
        ans.setRecordId(member.getId());
        ans.setShId(shId);
        ans.setAnswer(memberForm.assembleAnswerMap());
        ans.setFormId(formConfig.getMemberPool());
        formService.saveUserFieldAnswer(ans);
    }

    @Override
    public void saveFromAnswer(Integer shId, MemberFormDto memberFormDto) {
        if (memberFormDto == null || memberFormDto.getFormAnswers() == null) {
            return;
        }
        memberFormDto.getFormAnswers().forEach(FormFieldBo::resetId);
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer answer = new XhyFormAnswer();
        answer.setShId(shId);
        answer.setRecordId(memberFormDto.getMemberId());
        answer.setAnswers(memberFormDto.getFormAnswers());
        answer.setFormId(formConfig.getMemberPool());
        formService.saveAnswers(answer, false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OpLogAnnotation(UPDATE_MEMBER_FIELD)
    public void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit) {
        updateBizFieldAnswer(fieldAnswer, isUserEdit, null);
    }

    @Override
    public void updateBizFieldAnswer(SingleFieldAnswer fieldAnswer, boolean isUserEdit, Integer shId) {
        XhyFormField formField = shId == null ? formService.getRootField(fieldAnswer.getFieldId()) : formService.getRootField(fieldAnswer.getFieldId(), shId);
        AssertUtils.error(formField == null, "字段不存在");
        memberFormFieldSideEffectHandler.onBeforeUpdateSingleField(fieldAnswer, formField, isUserEdit);
        formService.updateSingleFieldAns(fieldAnswer, isUserEdit, false, shId);
    }

    @Override
    public void fillMemberListFieldAnswers(Integer shId, List<? extends MemberListItem> list, Integer memberType, Boolean needCoverMobile) {
        if (CollUtil.isEmpty(list)) {
            return;
        }
        fillContactIds(list);

        List<Long> memberIds = list.stream().map(MemberListItem::getMemberId).collect(Collectors.toList());
        List<Long> companyIds = list.stream().map(MemberListItem::getCompanyId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Long> userIds = list.stream().map(MemberListItem::getUserId).filter(Objects::nonNull).collect(Collectors.toList());
        List<Long> contactIds = list.stream().flatMap(e -> e.getContactIds().stream()).collect(Collectors.toList());
        userIds.addAll(contactIds);

        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<XhyFormAnswer> memberAnswers = formService.getAnsByRecordIds(shId, formConfig.getMemberPool(), memberIds);
        Map<Long, Map<String, List<FormAnswerItem>>> memberAnsMap = memberAnswers.stream().filter(e -> e.getRecordId() != null)
                .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));

        Map<Long, Map<String, List<FormAnswerItem>>> userAnsMap;
        Map<Long, Map<String, List<FormAnswerItem>>> companyAnsMap;
        if (memberType != null && Arrays.asList(1, 4).contains(memberType)) {
            companyAnsMap = new HashMap<>();
            List<XhyFormAnswer> userAnswers = formService.getAnsByRecordIds(shId, formConfig.getUserPool(), userIds);
            userAnsMap = userAnswers.stream().filter(e -> e.getRecordId() != null)
                    .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));
        } else if (memberType != null && memberType == 2) {
            List<XhyFormAnswer> companyAnswers = formService.getAnsByRecordIds(shId, formConfig.getCompanyPool(), companyIds);
            List<XhyFormAnswer> userAnswers = formService.getAnsByRecordIds(shId, formConfig.getUserPool(), userIds);
            companyAnsMap = companyAnswers.stream().filter(e -> e.getRecordId() != null)
                    .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));
            userAnsMap = userAnswers.stream().filter(e -> e.getRecordId() != null)
                    .collect(Collectors.toMap(XhyFormAnswer::getRecordId, XhyFormAnswer::answerKeyItemMap, (a, b) -> a));
        } else {
            companyAnsMap = new HashMap<>();
            userAnsMap = new HashMap<>();
        }

        List<PageFieldBo> memberPageFields = formService.getMemberPageFields(shId, memberType);
        boolean coverMobile = chamberConfigService.checkListCoverMobile(shId, needCoverMobile);

        list.forEach(e -> {
            Map<String, List<FormAnswerItem>> ansMap = memberAnsMap.getOrDefault(e.getMemberId(), new HashMap<>(0));
            Map<String, List<FormAnswerItem>> userAns = userAnsMap.getOrDefault(e.getUserId(), new HashMap<>(0));
            ansMap.putAll(userAns);
            Map<String, List<FormAnswerItem>> companyAns = companyAnsMap.getOrDefault(e.getCompanyId(), new HashMap<>(0));
            ansMap.putAll(companyAns);
            List<FormFieldBo> formAnswers = new ArrayList<>();
            for (PageFieldBo pageFieldBo : memberPageFields) {
                if (pageFieldBo.getFlag() != SubjectEnum.CONTACT_FIELD_FORM.getSubjectType()) {
                    List<FormFieldBo> fieldBos = pageFieldBo.getFields().stream().map(f -> {
                        FormFieldBo formFieldBo = new FormFieldBo();
                        BeanUtils.copyProperties(f, formFieldBo);
                        formFieldBo.setAnswerItems(ansMap.get(f.getAnswerMapKey()));
                        if (coverMobile && MOBILE.getFieldProperty().equals(f.getFieldProperty())) {
                            formFieldBo.getAnswerItems().forEach(a -> a.setAnswer(DesensitizedUtil.mobilePhone(a.getAnswer())));
                        }
                        if (coverMobile && ID_CARD.getFieldProperty().equals(f.getFieldProperty())) {
                            formFieldBo.getAnswerItems().forEach(a -> a.setAnswer(DesensitizedUtil.idCardNum(a.getAnswer(), 3, 4)));
                        }
                        setListItemRecordId(formFieldBo, pageFieldBo.getFlag(), e);
                        return formFieldBo;
                    }).collect(Collectors.toList());
                    formAnswers.addAll(fieldBos);
                } else {
                    List<FormFieldBo> contactAnswers = mergeContactAnswers(e, userAnsMap, pageFieldBo.getFields());
                    formAnswers.addAll(contactAnswers);
                    contactAnswers.forEach(f -> {
                        if (coverMobile && MOBILE.getFieldProperty().equals(f.getFieldProperty())) {
                            f.getAnswerItems().forEach(a -> a.setAnswer(DesensitizedUtil.mobilePhone(a.getAnswer())));
                        }
                        if (coverMobile && ID_CARD.getFieldProperty().equals(f.getFieldProperty())) {
                            f.getAnswerItems().forEach(a -> a.setAnswer(DesensitizedUtil.idCardNum(a.getAnswer(), 3, 4)));
                        }
                    });
                }
            }
            e.setFormAnswers(formAnswers);
            e.setFieldAnswers(formAnswers.stream().filter(f -> CollUtil.isNotEmpty(f.answerItemWithRecordId()))
                    .collect(Collectors.toMap(FormFieldBo::getId, FormFieldBo::answerItemWithRecordId, (a, b) -> a)));
        });
    }

    @Override
    public List<FormPageBo> delegateFields(Integer shId, Long memberId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyMember member = memberQueryService.getMemberById(memberId);
        BizFormRecordIdComposite idComposite = BizFormRecordIdComposite.builder()
                .recordId(memberId)
                .formId(formConfig.getCompanyMemberForm())
                .userId(member.getUserId())
                .onlyShow(true)
                .pageFlag(SubjectEnum.DELEGATE_FIELD_FORM)
                .shId(shId).build();
        return formService.getBizFormAnswers(idComposite);
    }

    @Override
    public List<FormPageBo> contactFields(Integer shId, Long memberId) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        List<Long> contactUserIds = memberUserService.getByMemberIdAndUserType(memberId, UserTypeEnum.CONTACT_PERSON.getUserType())
                .stream().map(XhyUser::getId).collect(Collectors.toList());
        BizFormRecordIdComposite idComposite = BizFormRecordIdComposite.builder()
                .recordId(memberId)
                .formId(formConfig.getCompanyMemberForm())
                .contactIds(contactUserIds)
                .onlyShow(true)
                .pageFlag(SubjectEnum.CONTACT_FIELD_FORM)
                .shId(shId).build();
        return formService.getBizFormAnswers(idComposite);
    }

    @Override
    public List<FormFieldBo> getStatFields(Integer shId, Integer memberType) {
        List<PageFieldBo> memberFields = formService.getMemberPageFields(shId, memberType);
        return memberFields.stream().flatMap(e -> e.getFields().stream())
                .filter(e -> FormFieldTypeEnum.hasOption(e.getParamType()))
                .filter(e -> !StaticFieldPool.statDisableField().contains(e.getFieldProperty()))
                .collect(Collectors.toList());
    }

    @Override
    public List<FieldStatVo> fieldStat(Integer shId, Integer memberType, Long fieldId, Integer branchId) {
        XhyFormField formField = formService.getFieldById(fieldId);
        AssertUtils.error(formField == null, "未找到该字段信息！");

        Integer subjectType;
        if (formField.getPageId() > 0) {
            XhyFormPage page = formService.getPageById(formField.getPageId());
            subjectType = page.getFlag();
            formField = formService.getRootField(fieldId);
        } else {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
            subjectType = formConfig.poolType(formField.getFormId(), false).getSubjectType();
        }
        branchId = chamberConfigService.getBranchIdNeed2Null(shId, branchId);

        // 先按业务键只收目标会员/公司/用户主键，避免直接驱动 xhy_form_answer 扫全量（questionStat 同款收窄）
        List<Long> recordIds = memberMapper.collectMemberStatRecordIds(shId, memberType, branchId, subjectType);
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptyList();
        }
        // 交给 form 域通用 fieldStat 统一计数：record_id IN + form_id + page_id 收窄，answerMapKey 权威解析并倒序
        FieldStatDto statDto = new FieldStatDto();
        statDto.setShId(shId);
        statDto.setFieldId(formField.getId());
        statDto.setFormId(formField.getFormId());
        statDto.setRecordIds(recordIds);
        return formService.fieldStat(statDto);
    }

    @Override
    public List<FormPageBo> getMemberPagesWithAnswer(Integer shId, Long memberId, Integer memberType) {
        return formService.getMemberPagesWithAnswer(shId, memberId, memberType, true);
    }

    @Override
    public void attachMemberBizFormPages(Integer shId, Long memberId, XhyMember member, XhyUser user, MemberFormInfo memberFormInfo) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long memberForm = formConfig.memberForm(member.getMemberType());
        BizFormRecordIdComposite composite = BizFormRecordIdComposite.builder()
                .shId(shId)
                .userId(user.getId())
                .companyId(member.getCompanyId())
                .memberId(memberId)
                .recordId(memberId)
                .formId(memberForm)
                .build();

        if (member.getMemberType() == 2) {
            List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(memberId, 3);
            List<Long> contactIds = userList.stream().map(XhyUser::getId).collect(Collectors.toList());
            composite.setContactIds(contactIds);
            Map<Long, Integer> contactTagMap = userList.stream().filter(e -> e.getContactTagId() != null)
                    .collect(Collectors.toMap(XhyUser::getId, XhyUser::getContactTagId));
            memberFormInfo.setContactTagMap(contactTagMap);
        }

        memberFormInfo.setFormPages(formService.getBizFormAnswers(composite));
    }

    private void fillContactIds(List<? extends MemberListItem> list) {
        List<Long> memberIds = list.stream().map(MemberListItem::getMemberId).collect(Collectors.toList());
        List<XhyUser> contactList = memberUserService.getByMemberIds(memberIds, 3);
        Map<Long, List<Long>> memberContactMap = contactList.stream().collect(Collectors.groupingBy(XhyUser::getMemberId,
                Collectors.mapping(XhyUser::getId, Collectors.toList())));
        list.forEach(e -> e.setContactIds(memberContactMap.getOrDefault(e.getMemberId(), new ArrayList<>(0))));
    }

    private void setListItemRecordId(FormFieldBo formFieldBo, Integer flag, MemberListItem memberListItem) {
        if (flag == null || flag == SubjectEnum.MEMBER_FIELD_FORM.getSubjectType()) {
            formFieldBo.setRecordId(memberListItem.getMemberId());
        } else if (flag == SubjectEnum.COMPANY_FIELD_FORM.getSubjectType()) {
            formFieldBo.setRecordId(memberListItem.getCompanyId());
        } else {
            formFieldBo.setRecordId(memberListItem.getUserId());
        }
    }

    private List<FormFieldBo> mergeContactAnswers(MemberListItem memberInfo,
                                                  Map<Long, Map<String, List<FormAnswerItem>>> userAnsMap,
                                                  List<FormFieldBo> contactFields) {
        if (CollUtil.isEmpty(contactFields)) {
            return Collections.emptyList();
        }
        Map<String, List<FormAnswerItem>> answerMap = new HashMap<>();
        memberInfo.getContactIds().forEach(e -> {
            Map<String, List<FormAnswerItem>> userAns = userAnsMap.getOrDefault(e, new HashMap<>(0));
            contactFields.forEach(field -> {
                String answerMapKey = field.getAnswerMapKey();
                List<FormAnswerItem> answerItemList = userAns.getOrDefault(answerMapKey, new ArrayList<>(0))
                        .stream().map(FormAnswerItem::clone).collect(Collectors.toList());
                if (answerItemList.isEmpty()) {
                    answerItemList.add(new FormAnswerItem("-"));
                }
                if (answerMap.containsKey(answerMapKey)) {
                    answerMap.get(answerMapKey).addAll(answerItemList);
                } else {
                    answerMap.put(answerMapKey, answerItemList);
                }
            });
        });
        return contactFields.stream().map(e -> {
            FormFieldBo bo = new FormFieldBo();
            BeanUtils.copyProperties(e, bo);
            bo.setAnswerItems(answerMap.get(bo.getAnswerMapKey()));
            return bo;
        }).collect(Collectors.toList());
    }

    private List<FormPageBo> getDelegateFields(Integer shId, Long userId, boolean onlyShow, XhyGlobalFormConfig formConfig) {
        List<XhyFormField> delegateFields = formService.getFields(shId, formConfig.getDelegateForm(), onlyShow);
        List<FormPageBo> result = new java.util.ArrayList<>();
        FormPageBo pageBo = new FormPageBo();
        List<FormFieldBo> fieldBos = delegateFields.stream().map(e -> {
            FormFieldBo formFieldBo = new FormFieldBo();
            BeanUtils.copyProperties(e, formFieldBo);
            return formFieldBo;
        }).collect(Collectors.toList());
        pageBo.setId(0L);
        PageFieldBo pageFieldBo = new PageFieldBo();
        pageFieldBo.setFields(fieldBos);
        pageFieldBo.setIdx(1);
        pageFieldBo.setRecordId(userId);
        pageFieldBo.setFormId(formConfig.getDelegateForm());
        pageBo.setPageFieldAnswers(Collections.singletonList(pageFieldBo));
        result.add(pageBo);
        if (userId == null) {
            return result;
        }
        XhyFormAnswer answers = formService.getAnsByRecordIdLimitOne(shId, formConfig.getUserPool(), userId);
        Map<String, List<FormAnswerItem>> answer = answers.getAnswer();
        fieldBos.forEach(e -> e.setAnswerItems(e.getAnswerItemsByPriority(answer)));
        return result;
    }

    private Map<Long, List<List<FormFieldBo>>> getContactFields(Integer shId, Long contactForm, Long userForm,
                                                                 Long memberId, boolean onlyShow) {
        List<XhyFormField> contactFields = formService.getFields(shId, contactForm, onlyShow);
        Map<Long, List<List<FormFieldBo>>> result = new HashMap<>();
        if (memberId == null) {
            return result;
        }
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(memberId, 3);
        if (userList.isEmpty()) {
            return result;
        }
        List<Long> userIds = userList.stream().map(XhyUser::getId).collect(Collectors.toList());
        List<XhyFormAnswer> ansList = formService.getAnsByRecordIds(shId, userForm, userIds);
        Map<Long, XhyFormAnswer> answerMap = ansList.stream()
                .collect(Collectors.toMap(XhyFormAnswer::getRecordId, e -> e, (a, b) -> a));
        List<List<FormFieldBo>> list = userIds.stream().filter(answerMap::containsKey).map(e -> {
            XhyFormAnswer answers = answerMap.get(e);
            Map<String, List<FormAnswerItem>> answer = answers.getAnswer();
            return contactFields.stream().map(f -> {
                FormFieldBo formFieldBo = new FormFieldBo();
                BeanUtils.copyProperties(f, formFieldBo);
                formFieldBo.setAnswerItems(answer.get(f.getAnswerMapKey()));
                return formFieldBo;
            }).collect(Collectors.toList());
        }).collect(Collectors.toList());
        result.put(0L, list);
        return result;
    }
}
