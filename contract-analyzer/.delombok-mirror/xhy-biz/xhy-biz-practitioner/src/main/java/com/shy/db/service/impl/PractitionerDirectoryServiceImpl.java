package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import cn.hutool.core.util.NumberUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.dto.PractitionerInfo;
import com.shy.common.dto.bizForm.PractitionerFormDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.WxQrCodeUtil;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.dao.XhyPractitionerMapper;
import com.shy.db.entity.*;
import com.shy.db.service.*;
import com.shy.db.vo.ActorTypeVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.DEPART_TIME;

@Service
public class PractitionerDirectoryServiceImpl implements PractitionerDirectoryService {

    @Autowired
    private XhyPractitionerMapper practitionerMapper;
    @Autowired
    private FormService formService;
    @Autowired
    private FieldSearchService fieldSearchService;
    @Autowired
    private DynamicFieldShowService dynamicFieldShowService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private WxQrCodeUtil wxQrCodeUtil;
    @Autowired
    private PractitionerTypeService practitionerTypeService;
    @Autowired
    private PractitionerFormService practitionerFormService;
    @Autowired
    private PractitionerRegistrationService practitionerRegistrationService;
    // 主体↔类型归属的只读入口
    @Autowired
    private PractitionerQueryService practitionerQueryService;
    @Value("${company.nearest.kilometers}")
    private Integer nearestKilometers;

    /**
     * 取从业记录对应的类型 id（归属在关联表上，与从业记录共享 id）。
     * 单条场景用；列表/循环场景用 {@code practitionerQueryService.getActorTypeRefMap(ids)} 批量取，避免 N+1。
     */
    private Long typeIdOf(XhyPractitioner practitioner) {
        XhyActorTypeRef ref = practitionerQueryService.getActorTypeRef(practitioner.getId());
        return ref == null ? null : ref.getTypeId();
    }

    /** 取从业记录对应的主体 id（同上） */
    private Long subjectIdOf(XhyPractitioner practitioner) {
        XhyActorTypeRef ref = practitionerQueryService.getActorTypeRef(practitioner.getId());
        return ref == null ? null : ref.getSubjectId();
    }

    @Override
    public List<SearchFieldVo> getSearchField(Long subjectId) {
        ActorTypeVo type = practitionerTypeService.getTypeInfo(subjectId);
        AssertUtils.error(type == null, "未找到对应的从业类型！");

        List<XhyFormField> fieldList = formService.getFields(type.getShId(), type.getFormId(), false);
        List<XhyFormField> regFields = formService.getFields(type.getShId(), type.getRegistrationFormId(), false);
        fieldList.addAll(regFields);
        return fieldList.stream().filter(e -> FormFieldTypeEnum.canSearch(e.getParamType()))
                .filter(e -> !DEPART_TIME.getFieldProperty().equals(e.getFieldProperty()))
                .map(e -> {
                    SearchFieldVo fieldVo = new SearchFieldVo();
                    fieldVo.fromField(e.trans2Bo());
                    return fieldVo;
                }).collect(Collectors.toList());
    }

    @Override
    public List<PractitionerInfo> searchPractitionerByCompany(Integer shId, Double lng, Double lat, Long typeId, String companyName){
        Double startLng = null, endLng = null, startLat = null, endLat = null;
        Double diff = nearestKilometers / 110.0;
        if(lng != null){
            startLng = lng - diff;
            endLng = lng + diff;
        }
        if(lat != null){
            startLat = lat - diff;
            endLat = lat + diff;
        }
        List<PractitionerInfo> practitionerInfos = practitionerMapper.searchPractitionerByCompany(shId, startLng, endLng, startLat, endLat, typeId, companyName);

        if(lng != null && lat != null){
            for (PractitionerInfo info : practitionerInfos) {
                info.setDistance(NumberUtil.round(Math.max(Math.abs(lng - Double.parseDouble(info.getLng())), Math.abs(lat - Double.parseDouble(info.getLat()))) * 110, 2));
            }
        }
        return practitionerInfos;
    }

    @Override
    public String refreshQrCode(Long practitionerId) {
        return refreshQrCode(practitionerId, null);
    }

    @Override
    public String refreshQrCode(Long practitionerId, Integer shId) {
        XhyPractitioner practitioner = shId == null
                ? practitionerMapper.selectByPrimaryKey(practitionerId)
                : practitionerMapper.selectByPrimaryKeyWithTenant(practitionerId, shId);
        AssertUtils.error(practitioner == null, "未找到从业信息！");
        ActorTypeVo practitionerType = practitionerTypeService.getTypeInfo(typeIdOf(practitioner));
        String path = "package-home/pages/practitionerCard/practitionerCard";
        TkChamber chamber = chamberService.findById(practitioner.getShId());
        String url = wxQrCodeUtil.getWxaCodeUnLimit(chamber.getAppid(), chamber.getSecret(), path, chamber.getId(),
                practitionerId.toString() + "_" + practitionerType.getSubjectType(), false);
        practitioner.setQrCode(url);
        practitionerMapper.updateByPrimaryKeySelective(practitioner);
        return url;
    }

    @Override
    public Map<String, Object> searchPractitionerByCondition(Integer shId, Long practitionerType, List<SearchFieldVo> conditions, Integer page, Integer size, boolean canAllEmpty) {
        ActorTypeVo type = practitionerTypeService.getTypeInfo(practitionerType);
        if (type == null) {
            throw new ValidateException("未找到从业类型！");
        }
        int conditionSubjectType = type.formSubject().getSubjectType();
        fieldSearchService.checkKeyWord(shId, conditions, practitionerType, conditionSubjectType, canAllEmpty);

        List<Long> practitionerIds = null;
        if (CollUtil.isNotEmpty(conditions)) {
            practitionerIds = searchPractitionerIdsByConditions(shId, conditions, type);
            if (CollUtil.isEmpty(practitionerIds)) {
                return null;
            }
        }

        PageHelper.startPage(page, size);
        List<XhyPractitioner> practitionerList = practitionerFormService.getPractitionerFormInfos(type, practitionerIds);
        Integer total = ((int) PageInfo.of(practitionerList).getTotal());
        List<PractitionerFormDto> resultList = practitionerFormService.buildPractitionerFormData(practitionerList, type, 1);

        Map<String, Object> map = new HashMap<>();
        map.put("total", total);
        map.put("list", resultList);
        return map;
    }

    @Override
    public Map<String, Object> searchPractitionerDirectory(Integer shId, Long practitionerType, List<SearchFieldVo> conditions, Integer page, Integer size) {
        ActorTypeVo type = practitionerTypeService.getTypeInfo(practitionerType);
        if (type == null) {
            throw new ValidateException("未找到从业类型！");
        }
        fillDirectoryConditions(shId, type, conditions);

        List<Long> practitionerIds = null;
        if (CollUtil.isNotEmpty(conditions)) {
            practitionerIds = searchPractitionerIdsByConditions(shId, conditions, type);
            if (CollUtil.isEmpty(practitionerIds)) {
                return null;
            }
        }

        PageHelper.startPage(page, size);
        List<XhyPractitioner> practitionerList = practitionerFormService.getApprovedPractitionerFormInfos(type, practitionerIds);
        Integer total = ((int) PageInfo.of(practitionerList).getTotal());
        List<PractitionerFormDto> resultList = practitionerFormService.buildPractitionerFormData(practitionerList, type, 4);

        Map<String, Object> map = new HashMap<>();
        map.put("total", total);
        map.put("list", resultList);
        return map;
    }

    @Override
    public List<SearchFieldVo> getPractitionerDirectorySearchFields(Integer shId, Long practitionerType) {
        ActorTypeVo type = practitionerTypeService.getTypeInfo(practitionerType);
        if (type == null) {
            throw new ValidateException("未找到从业类型！");
        }
        List<SearchFieldVo> mainFields = dynamicFieldShowService.getShowFields2Search(shId, type.getFormId(), 4);
        List<SearchFieldVo> regFields = type.getRegistrationFormId() == null
                ? Collections.emptyList()
                : dynamicFieldShowService.getShowFields2Search(shId, type.getRegistrationFormId(), 4);
        List<SearchFieldVo> merged = new ArrayList<>(mainFields.size() + regFields.size());
        merged.addAll(mainFields);
        merged.addAll(regFields);
        return merged;
    }

    private void fillDirectoryConditions(Integer shId, ActorTypeVo type, List<SearchFieldVo> conditions) {
        if (CollUtil.isEmpty(conditions)) {
            return;
        }
        List<FormFieldBo> mainFields = dynamicFieldShowService.getShowFields(shId, type.getFormId(), 4);
        List<FormFieldBo> regFields = type.getRegistrationFormId() == null
                ? Collections.emptyList()
                : dynamicFieldShowService.getShowFields(shId, type.getRegistrationFormId(), 4);
        Map<Long, FormFieldBo> fieldMap = new HashMap<>();
        java.util.function.Consumer<FormFieldBo> indexField = f -> {
            fieldMap.put(f.getId(), f);
            if (f.getRefId() != null && f.getRefId() > 0) {
                fieldMap.put(f.getRefId(), f);
            }
        };
        mainFields.forEach(indexField);
        regFields.forEach(indexField);

        conditions.forEach(e -> {
            FormFieldBo field = fieldMap.get(e.getFieldId());
            if (field == null) {
                throw new ValidateException("不存在的搜索条件！");
            }
            e.setFormId(field.getFormId());
            e.setParamType(field.getParamType());
            e.setCanVague(FormFieldTypeEnum.canVague(field.getParamType()));
            e.setSelect(FormFieldTypeEnum.hasOption(field.getParamType()));
        });
        conditions.removeIf(e -> !e.hasSearchValue());
    }

    private List<Long> searchPractitionerIdsByConditions(Integer shId, List<SearchFieldVo> conditions, ActorTypeVo type){
        List<Long> fieldIds = conditions.stream().map(SearchFieldVo::getFieldId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
        List<SearchFieldVo> userCondition = conditions.stream().filter(e -> {
            return !isRegistrationCondition(e, type, fieldMap);
        }).collect(Collectors.toList());

        List<SearchFieldVo> regCondition = conditions.stream().filter(e -> {
            return isRegistrationCondition(e, type, fieldMap);
        }).collect(Collectors.toList());

        List<Long> practitionerIds = null;

        if (!regCondition.isEmpty()) {
            List<XhyFormAnswer> answerList = formService.getByConditions(shId, type.getRegistrationFormId(), regCondition);
            if (answerList.isEmpty()) {
                return null;
            }

            List<Long> regIds = answerList.stream().map(XhyFormAnswer::getRecordId).collect(Collectors.toList());
            List<XhyPractitionerRegistration> registration = practitionerRegistrationService.getRegistrationByIds(regIds);

            practitionerIds = registration.stream().map(XhyPractitionerRegistration::getPractitionerId).distinct().collect(Collectors.toList());
        }
        List<Long> subjectIds = null;
        if (practitionerIds != null) {
            if (practitionerIds.isEmpty()) {
                return null;
            }
            List<XhyPractitioner> practitionerList = practitionerFormService.getPractitionerInfoByIds(practitionerIds);
            // 主体 id 现在在归属表上，批量反查一次（不能逐条查：这里是个列表）
            Map<Long, XhyActorTypeRef> refMap = practitionerQueryService.getActorTypeRefMap(
                    practitionerList.stream().map(XhyPractitioner::getId).collect(Collectors.toList()));
            subjectIds = practitionerList.stream()
                    .map(e -> refMap.get(e.getId()))
                    .filter(Objects::nonNull)
                    .map(XhyActorTypeRef::getSubjectId)
                    .collect(Collectors.toList());
            if (subjectIds.isEmpty()) {
                return null;
            }
        }
        if (!userCondition.isEmpty()) {
            XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
            Long subjectFormId = type.getSubjectType() == 2 ? formConfig.getCompanyPool() : formConfig.getUserPool();
            List<XhyFormAnswer> answerList = formService.getByConditionsWithRecordIds(shId, subjectFormId, userCondition, subjectIds);
            if (answerList.isEmpty()) {
                return null;
            }

            subjectIds = answerList.stream().map(XhyFormAnswer::getRecordId).collect(Collectors.toList());
            Map<Long, XhyPractitioner> practitionerMap = practitionerFormService.getPractitionerInfoBySubjectIds(subjectIds, type.getId());
            practitionerIds = practitionerMap.values().stream().map(XhyPractitioner::getId).collect(Collectors.toList());
        }
        return practitionerIds;
    }

    private boolean isRegistrationCondition(SearchFieldVo condition, ActorTypeVo type, Map<Long, XhyFormField> fieldMap) {
        Long formId = condition.getFormId();
        if (formId == null) {
            XhyFormField formField = fieldMap.get(condition.getFieldId());
            formId = formField == null ? null : formField.getFormId();
        }
        return Objects.equals(formId, type.getRegistrationFormId());
    }
}
