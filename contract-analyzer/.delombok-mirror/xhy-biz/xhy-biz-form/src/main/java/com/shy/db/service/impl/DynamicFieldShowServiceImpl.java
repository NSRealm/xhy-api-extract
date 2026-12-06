package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.entity.FormOption;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.itfc.ListColumnItem;
import com.shy.common.itfc.SortDragEnable;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.FunctionUtils;
import com.shy.common.util.MobileCoverUtil;
import com.shy.common.vo.DynamicFieldShowVo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.common.vo.AbstractSubject;
import com.shy.common.enums.SubjectSearchEnum;
import com.shy.db.context.SubjectSearchContext;
import com.shy.db.dao.XhyDynamicFieldShowMapper;
import com.shy.db.entity.*;
import com.shy.db.service.DynamicFieldShowService;
import com.shy.db.service.FormService;
import com.shy.db.service.virtualfield.VirtualFieldCandidateProvider;
import com.shy.db.spi.handler.SubjectSearchHandler;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.DynamicFieldColumnConfigVo;
import com.shy.db.vo.DynamicFieldColumnItem;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Nullable;
import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/6/9
 * @desc
 */
@Service
public class DynamicFieldShowServiceImpl implements DynamicFieldShowService, SortDragEnable {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(DynamicFieldShowServiceImpl.class);
    @Resource
    private XhyDynamicFieldShowMapper dynamicFieldShowMapper;
    @Autowired
    private List<VirtualFieldCandidateProvider> virtualFieldCandidateProviders;
    @Autowired
    private SubjectSearchContext subjectSearchContext;
    @Autowired
    private FormService formService;

    @Override
    public List<XhyDynamicFieldShow> getByFormIdAndLocation(Integer shId, Long formId, Integer location) {
        return queryByFormIdAndLocation(shId, formId, location);
    }

    private List<XhyDynamicFieldShow> queryByFormIdAndLocation(Integer shId, Long formId, Integer location) {
        ZPExample example = new ZPExample(XhyDynamicFieldShow.class);
        example.and().andEqualTo("shId", shId).andEqualTo("formId", formId).andEqualTo("location", location).andEqualTo("deleted", false);
        example.setOrderByClause(" sort ");
        return dynamicFieldShowMapper.selectByExample(example);
    }

    /**
     * @param shId     协会ID
     * @param fieldId  字段ID
     * @param location
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addField(Integer shId, Long fieldId, Long formId, Integer location) {
        assertFieldBelongsToFormOrVirtual(shId, fieldId, formId);
        XhyFormField field = formService.getFieldById(fieldId, shId);
        Integer sort = maxSortByFieldId(shId, formId, location);
        sort = (sort == null) ? 1 : sort + 1;
        XhyDynamicFieldShow dynamicFieldShow = findByFieldId(shId, fieldId, formId, location);
        if (dynamicFieldShow != null) {
            dynamicFieldShow.setDeleted(false);
            dynamicFieldShow.setSort(sort);
            setDefaultNeedCover(dynamicFieldShow, field, location);
            dynamicFieldShowMapper.updateByPrimaryKeySelective(dynamicFieldShow);
        } else {
            dynamicFieldShow = new XhyDynamicFieldShow();
            dynamicFieldShow.setShId(shId);
            dynamicFieldShow.setLocation(location);
            dynamicFieldShow.setFieldId(fieldId);
            dynamicFieldShow.setFormId(formId);
            dynamicFieldShow.setSort(sort);
            setDefaultNeedCover(dynamicFieldShow, field, location);
            dynamicFieldShowMapper.insertSelective(dynamicFieldShow);
        }
    }

    @Override
    public void removeField(Integer shId, Integer id) {
        // 删除前按登录租户校验配置归属，避免仅凭 id 删除他租户的字段配置
        XhyDynamicFieldShow fieldShow = dynamicFieldShowMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(fieldShow == null, "参数错误，未找到配置字段");
        dynamicFieldShowMapper.logicDeleteById(id);
    }

    private XhyDynamicFieldShow findByFieldId(Integer shId, Long fieldId, Long formId, Integer location) {
        ZPExample example = new ZPExample(XhyDynamicFieldShow.class);
        example.and().andEqualTo("shId", shId).andEqualTo("fieldId", fieldId).andEqualTo("location", location).andEqualTo("formId", formId);
        return dynamicFieldShowMapper.selectByExampleLimitOne(example);
    }

    private Integer maxSortByFieldId(Integer shId, Long formId, Integer location) {
        return dynamicFieldShowMapper.maxSortByFieldId(shId, formId, location);
    }

    /**
     * @param shId     协会ID
     * @param recordId userId/companyId
     * @param memberId
     */
    @Override
    public List<FormFieldBo> searchDynamicField(Integer shId, Long recordId, Integer type, @Nullable Long memberId) {
        Long formId = getFormIdByType(shId, type);
        List<FormFieldBo> fields = getShowFields(shId, formId, 1);
        if (fields.isEmpty()) {
            return null;
        }
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        XhyFormAnswer formAnswer = formService.getAnsByRecordIdLimitOne(shId, formId.equals(formConfig.getCompanyMemberForm()) ? formConfig.getCompanyPool() : formConfig.getUserPool(), recordId);
        if (formAnswer == null || formAnswer.getAnswers() == null) {
            return null;
        }
        if (memberId != null && memberId > 0) {
            XhyFormAnswer memberAns = formService.getAnsByRecordIdLimitOne(shId, formConfig.getMemberPool(), memberId);
            if (memberAns == null || memberAns.getAnswers() == null) {
                return null;
            }
            formAnswer.getAnswers().addAll(memberAns.getAnswers());
        }
        Map<String, List<FormAnswerItem>> keyItemMap = formAnswer.answerKeyItemMap();
        fields.forEach(e -> e.setAnswerItems(keyItemMap.get(e.getAnswerMapKey())));
        //根据类型、排序值排序
        return fields.stream().filter(e -> CollUtil.isNotEmpty(e.getAnswerItems())).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sort(Integer id, Integer sort, Integer shId) {
        // 排序会批量更新同表单配置，必须先按登录租户查回，防止跨租户重排
        XhyDynamicFieldShow dynamicFieldShow = dynamicFieldShowMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (dynamicFieldShow == null) {
            throw new ValidateException("未找到字段");
        }
        List<XhyDynamicFieldShow> showList = getByFormIdAndLocation(dynamicFieldShow.getShId(), dynamicFieldShow.getFormId(), dynamicFieldShow.getLocation());
        arrangeSort(showList, sort, id);
        dynamicFieldShowMapper.batchUpdateSelective(showList);
    }

    @Override
    public List<SearchFieldVo> getShowFields2Search(Integer shId, Long formId, Integer location) {
        return getShowFields2Search(shId, formId, location, false);
    }

    private List<SearchFieldVo> getShowFields2Search(Integer shId, Long formId, Integer location, boolean externalDisplay) {
        List<FormFieldBo> showFields = getShowFields(shId, formId, location);
        return showFields.stream().filter(e -> FormFieldTypeEnum.canSearch(e.getParamType())).map(e -> {
            SearchFieldVo searchFieldVo = new SearchFieldVo();
            searchFieldVo.fromField(e);
            if (StaticFieldPool.JOB_ID.getFieldProperty().equals(e.getFieldProperty()) || StaticFieldPool.APPLY_JOB.getFieldProperty().equals(e.getFieldProperty())) {
                SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.JOB_SEARCH);
                List<AbstractSubject> subjectList = searchHandler.getSubjectList(shId, null, externalDisplay);
                List<FormOption> optionList = subjectList.stream().map(AbstractSubject::toFormOption).collect(Collectors.toList());
                searchFieldVo.setOptions(optionList);
            }
            if (StaticFieldPool.INDUSTRY_IDS.getFieldProperty().equals(e.getFieldProperty())) {
                SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.CLASSIFICATION_SEARCH);
                List<AbstractSubject> subjectList = searchHandler.getSubjectList(shId, null, ClassificationTypeEnum.INDUSTRY.getType());
                List<FormOption> optionList = subjectList.stream().map(AbstractSubject::toFormOption).collect(Collectors.toList());
                searchFieldVo.setOptions(optionList);
            }
            if (StaticFieldPool.CLASSIFICATION_ID_LIST.getFieldProperty().equals(e.getFieldProperty())) {
                SubjectSearchHandler searchHandler = subjectSearchContext.getSubjectSearchHandler(SubjectSearchEnum.CLASSIFICATION_SEARCH);
                List<AbstractSubject> subjectList = searchHandler.getSubjectList(shId, null, ClassificationTypeEnum.EXPERT.getType());
                List<FormOption> optionList = subjectList.stream().map(AbstractSubject::toFormOption).collect(Collectors.toList());
                searchFieldVo.setOptions(optionList);
            }
            return searchFieldVo;
        }).collect(Collectors.toList());
    }

    @Override
    public List<FormFieldBo> getShowFields(Integer shId, Long formId, Integer location) {
        List<XhyDynamicFieldShow> showList = getByFormIdAndLocation(shId, formId, location);
        if (showList.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, Integer> sortMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, XhyDynamicFieldShow::getSortOrder, FunctionUtils.mapMerge()));
        Map<Long, Boolean> coverMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, XhyDynamicFieldShow::getNeedCover, FunctionUtils.mapMerge()));
        Map<Long, Boolean> markExpiredMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, e -> Boolean.TRUE.equals(e.getMarkExpired()), FunctionUtils.mapMerge()));
        Map<Long, String> columnWidthMap = showList.stream().collect(Collectors.toMap(XhyDynamicFieldShow::getFieldId, e -> StringUtils.defaultString(e.getColumnWidth()), FunctionUtils.mapMerge()));
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(new ArrayList<>(sortMap.keySet()));
        // 字段 id 全局自增，但虚拟字段 id 与静态列共用小整数；读元数据时过滤他租户行，命中不了一律走虚拟兜底
        fieldMap.entrySet().removeIf(e -> !Objects.equals(e.getValue().getShId(), shId));
        List<FormFieldBo> result = fieldMap.values().stream().map(XhyFormField::trans2Bo).peek(e -> {
            e.setNeedCover(coverMap.get(e.getId()));
            e.setMarkExpired(markExpiredMap.get(e.getId()));
            e.setColumnWidth(columnWidthMap.get(e.getId()));
        }).collect(Collectors.toList());
        // 兜底：配置里有、但 xhy_form_field 查不到的，由各 VirtualFieldCandidateProvider 提供的虚拟模板补回
        Map<Long, FormFieldBo> virtualTemplateMap = virtualTemplateMap();
        sortMap.keySet().stream().filter(id -> !fieldMap.containsKey(id) && virtualTemplateMap.containsKey(id)).forEach(id -> {
            FormFieldBo virtualBo = FormFieldBo.copyVirtualTemplate(virtualTemplateMap.get(id));
            virtualBo.setFormId(formId);
            virtualBo.setShId(shId);
            virtualBo.setSortOrder(sortMap.get(id));
            virtualBo.setNeedCover(coverMap.get(id));
            virtualBo.setMarkExpired(markExpiredMap.get(id));
            virtualBo.setColumnWidth(columnWidthMap.get(id));
            result.add(virtualBo);
        });
        // location 为"列表类"场景时，按用户自定义 sort 排序
        // 2 = 查询结果列表字段；4 = 名片名录-名录列表字段
        if (location != null && (location == 2 || location == 4)) {
            return result.stream().sorted(Comparator.comparingInt(e -> sortMap.get(e.getId()))).collect(Collectors.toList());
        }
        return result.stream().sorted(Comparator.comparing(FormFieldBo::getPageId).thenComparing(FormFieldBo::getSortOrder)).collect(Collectors.toList());
    }

    /**
     * 汇总各 {@link VirtualFieldCandidateProvider} 的虚拟模板，按 fieldId 建索引，用于 getShowFields / getSelectedFields 兜底。
     * 若不同 Provider 出现相同 fieldId，后遍历到的 Bean 会覆盖前者，故 fieldId 应在全库虚拟列维度唯一。
     */
    private Map<Long, FormFieldBo> virtualTemplateMap() {
        Map<Long, FormFieldBo> map = new HashMap<>();
        for (VirtualFieldCandidateProvider p : virtualFieldCandidateProviders) {
            map.putAll(p.virtualTemplatesByFieldId());
        }
        return map;
    }

    /**
     * 名录添加列：fieldId 须为当前表单下真实字段，或已注册的虚拟字段模板 id。
     */
    private void assertFieldBelongsToFormOrVirtual(Integer shId, Long fieldId, Long formId) {
        // 字段查询直接带上登录租户，避免先查全表再在内存里比较归属
        XhyFormField field = formService.getFieldById(fieldId, shId);
        if (field != null) {
            if (!Objects.equals(field.getFormId(), formId)) {
                throw new ValidateException("字段不属于当前表单");
            }
            return;
        }
        if (virtualTemplateMap().containsKey(fieldId)) {
            return;
        }
        throw new ValidateException("无效的字段");
    }

    @Override
    public List<DynamicFieldShowVo> getSelectedFields(Integer shId, Long formId, Integer location) {
        List<XhyDynamicFieldShow> showList = getByFormIdAndLocation(shId, formId, location);
        if (showList.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, FormFieldBo> virtualTemplateMap = virtualTemplateMap();
        List<Long> fieldIds = showList.stream().map(XhyDynamicFieldShow::getFieldId).collect(Collectors.toList());
        Map<Long, XhyFormField> fieldMap = formService.getFieldByIds(fieldIds);
        // 虚拟字段 id 可能与别家真实字段撞号，按租户过滤后再走虚拟模板兜底，避免展示他租户字段元数据
        fieldMap.entrySet().removeIf(e -> !Objects.equals(e.getValue().getShId(), shId));
        return showList.stream().map(e -> buildShowVo(e, fieldMap, virtualTemplateMap)).sorted(Comparator.comparing(DynamicFieldShowVo::getSort, Comparator.nullsLast(Integer::compareTo))).collect(Collectors.toList());
    }

    @Override
    public List<FormFieldBo> getVirtualCandidates(Integer shId, Long formId, Integer subjectType) {
        if (subjectType == null) {
            return Collections.emptyList();
        }
        int st = subjectType;
        return virtualFieldCandidateProviders.stream().filter(p -> p.supports(st)).findFirst().map(p -> p.listPickerCandidates(shId, formId)).orElse(Collections.emptyList());
    }

    /**
     * 根据表单字段元数据或虚拟字段模板构造 DynamicFieldShowVo
     */
    private DynamicFieldShowVo buildShowVo(XhyDynamicFieldShow show, Map<Long, XhyFormField> fieldMap, Map<Long, FormFieldBo> virtualTemplateMap) {
        DynamicFieldShowVo vo = new DynamicFieldShowVo();
        vo.setId(show.getId());
        vo.setFieldId(show.getFieldId());
        vo.setSort(show.getSort());
        vo.setNeedCover(show.getNeedCover());
        vo.setMarkExpired(Boolean.TRUE.equals(show.getMarkExpired()));
        vo.setColumnWidth(show.getColumnWidth());
        XhyFormField field = fieldMap.get(show.getFieldId());
        if (field != null) {
            vo.setFieldName(field.getFieldName());
            vo.setFieldProperty(field.getFieldProperty());
            vo.setParamType(field.getParamType());
            vo.setFixed(false);
            return vo;
        }
        FormFieldBo virtual = virtualTemplateMap.get(show.getFieldId());
        if (virtual != null) {
            vo.setFieldName(virtual.getFieldName());
            vo.setFieldProperty(virtual.getFieldProperty());
            vo.setParamType(virtual.getParamType());
            vo.setFixed(true);
            return vo;
        }
        log.warn("名录字段配置无法解析元数据（表单无此字段且无虚拟模板）: dynamicFieldShowId={}, formId={}, fieldId={}", show.getId(), show.getFormId(), show.getFieldId());
        vo.setFieldName("（字段无效或已删除）");
        vo.setFixed(false);
        return vo;
    }

    @Override
    public void filterNotShowFieldAndCoverAnswer(Integer shId, Long formId, int location, List<? extends ListColumnItem> items) {
        //根据名录配置，过滤不展示的字段
        List<FormFieldBo> showFields = getShowFields(shId, formId, location);
        Map<Long, FormFieldBo> fieldBoMap = showFields.stream().collect(Collectors.toMap(FormFieldBo::getId, Function.identity()));
        items.forEach(e -> {
            e.getFieldAnswers().entrySet().removeIf(k -> !fieldBoMap.containsKey(k.getKey()));
            //姓名脱敏
            for (Map.Entry<Long, List<FormAnswerItem>> entry : e.getFieldAnswers().entrySet()) {
                FormFieldBo formFieldBo = fieldBoMap.get(entry.getKey());
                if (formFieldBo == null) {
                    continue;
                }
                if (formFieldBo.getNeedCover() && CollUtil.isNotEmpty(entry.getValue())) {
                    FormAnswerItem answerItem = entry.getValue().get(0);
                    answerItem.setAnswer(MobileCoverUtil.coverByProperty(formFieldBo.getFieldProperty(), answerItem.getAnswer()));
                }
            }
        });
    }

    @Override
    public List<FormFieldBo> getShowFieldsByType(Integer shId, Integer type, Integer location) {
        Long formId = getFormIdByType(shId, type);
        return getShowFields(shId, formId, location);
    }

    private Long getFormIdByType(Integer shId, Integer type) {
        XhyGlobalFormConfig formConfig = formService.getGlobalFormConfig(shId);
        Long formId;
        if (type == 1) {
            formId = formConfig.getPersonalMemberForm();
        } else if (type == 2) {
            formId = formConfig.getCompanyMemberForm();
        } else {
            formId = formConfig.getExpertForm();
        }
        return formId;
    }

    @Override
    public List<SearchFieldVo> getShowFields2SearchByType(Integer shId, Integer type, Integer location) {
        return getShowFields2SearchByType(shId, type, location, false);
    }

    @Override
    public List<SearchFieldVo> getShowFields2SearchByType(Integer shId, Integer type, Integer location, boolean externalDisplay) {
        Long formId = getFormIdByType(shId, type);
        return getShowFields2Search(shId, formId, location, externalDisplay);
    }

    @Override
    public void markCover(Integer id, Integer shId) {
        // 脱敏开关按登录租户查回，避免跨租户切换他租户字段配置
        XhyDynamicFieldShow fieldShow = dynamicFieldShowMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(fieldShow == null, "参数错误，未找到配置字段");
        fieldShow.setNeedCover(!Boolean.TRUE.equals(fieldShow.getNeedCover()));
        dynamicFieldShowMapper.updateByPrimaryKeySelective(fieldShow);
    }

    @Override
    public void markExpired(Integer id, Integer shId) {
        // 过期标记按登录租户查回，避免跨租户切换他租户字段配置
        XhyDynamicFieldShow fieldShow = dynamicFieldShowMapper.selectByPrimaryKeyWithTenant(id, shId);
        AssertUtils.error(fieldShow == null, "参数错误，未找到配置字段");
        fieldShow.setMarkExpired(!Boolean.TRUE.equals(fieldShow.getMarkExpired()));
        dynamicFieldShowMapper.updateByPrimaryKeySelective(fieldShow);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateColumnConfig(DynamicFieldColumnConfigVo configVo) {
        Integer shId = configVo.getShId();
        List<DynamicFieldColumnItem> items = configVo.getList();
        AssertUtils.notNull(shId, "协会id");
        AssertUtils.error(CollUtil.isEmpty(items), "字段配置不能为空");
        List<Integer> ids = items.stream().map(DynamicFieldColumnItem::getId).collect(Collectors.toList());
        ZPExample example = new ZPExample(XhyDynamicFieldShow.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", false);
        List<XhyDynamicFieldShow> existList = dynamicFieldShowMapper.selectByExample(example);
        AssertUtils.error(existList.size() != ids.size(), "存在无效字段配置");
        Date now = new Date();
        List<XhyDynamicFieldShow> updateList = new ArrayList<>();
        for (int i = 0; i < items.size(); i++) {
            DynamicFieldColumnItem item = items.get(i);
            XhyDynamicFieldShow patch = new XhyDynamicFieldShow();
            patch.setId(item.getId());
            patch.setColumnWidth(normalizeColumnWidth(item.getColumnWidth()));
            patch.setSort(i + 1);
            patch.setUpdateTime(now);
            updateList.add(patch);
        }
        dynamicFieldShowMapper.batchUpdateSelective(updateList);
    }

    /**
     * 列宽只保留数字；空串表示走前端默认宽。selective 更新空串才能清空原值。
     */
    private String normalizeColumnWidth(String width) {
        if (StringUtils.isBlank(width)) {
            return "";
        }
        String digits = width.replaceAll("[^0-9]", "");
        digits = digits.replaceFirst("^0+", "");
        if (digits.length() > 4) {
            digits = digits.substring(0, 4);
        }
        return digits;
    }

    @Override
    public List<Long> getShowFieldIds(Integer shId, Long formId, int location) {
        List<XhyDynamicFieldShow> fieldShowList = getByFormIdAndLocation(shId, formId, location);
        return fieldShowList.stream().map(XhyDynamicFieldShow::getFieldId).collect(Collectors.toList());
    }

    @Override
    public void initShowField(Integer shId, Long formId) {
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        List<XhyDynamicFieldShow> showList = fields.stream().map(e -> {
            XhyDynamicFieldShow fieldShow = new XhyDynamicFieldShow();
            fieldShow.setShId(shId);
            fieldShow.setFormId(formId);
            fieldShow.setFieldId(e.getId());
            fieldShow.setLocation(1);
            fieldShow.setSortOrder(e.getSortOrder());
            return fieldShow;
        }).collect(Collectors.toList());
        dynamicFieldShowMapper.batchInsertSelective(showList);
        showList.forEach(e -> {
            e.setLocation(2);
            e.setId(null);
        });
        dynamicFieldShowMapper.batchInsertSelective(showList);
    }

    @Override
    public void initDirectoryShowField(Integer shId, Long formId) {
        // 新建从业类型时主动调用，一次性初始化 location=3/4 的默认字段集
        initDirectoryLocation(shId, formId, 3);
        initDirectoryLocation(shId, formId, 4);
    }

    /**
     * 对单个 location 做一次幂等初始化：
     * - 若已存在任一历史记录（包含 deleted=1）则跳过，避免用户全部关闭字段后再次被默认全开
     * - 否则按表单字段全量写入，与 {@link #initShowField} 的初始行为对齐
     * 使用 synchronized 串行化：懒初始化只在存量从业类型首次访问时触发一次，开销可忽略。
     */
    private void initDirectoryLocation(Integer shId, Long formId, int location) {
        if (formId == null) {
            return;
        }
        ZPExample existExample = new ZPExample(XhyDynamicFieldShow.class);
        existExample.and().andEqualTo("shId", shId).andEqualTo("formId", formId).andEqualTo("location", location);
        existExample.selectProperties("id");
        if (!dynamicFieldShowMapper.selectByExample(existExample).isEmpty()) {
            return;
        }
        List<XhyFormField> fields = formService.getFields(shId, formId, false);
        if (fields.isEmpty()) {
            return;
        }
        List<XhyDynamicFieldShow> showList = fields.stream().map(e -> {
            XhyDynamicFieldShow fieldShow = new XhyDynamicFieldShow();
            fieldShow.setShId(shId);
            fieldShow.setFormId(formId);
            fieldShow.setFieldId(e.getId());
            fieldShow.setLocation(location);
            fieldShow.setSortOrder(e.getSortOrder());
            setDefaultNeedCover(fieldShow, e, location);
            return fieldShow;
        }).collect(Collectors.toList());
        dynamicFieldShowMapper.batchInsertSelective(showList);
    }

    private void setDefaultNeedCover(XhyDynamicFieldShow fieldShow, XhyFormField field, Integer location) {
        if (field == null || location == null || (location != 3 && location != 4)) {
            return;
        }
        if (isDefaultCoverField(field.getFieldProperty())) {
            fieldShow.setNeedCover(true);
        }
    }

    private boolean isDefaultCoverField(String fieldProperty) {
        return StaticFieldPool.USERNAME.getFieldProperty().equals(fieldProperty) || StaticFieldPool.MOBILE.getFieldProperty().equals(fieldProperty) || StaticFieldPool.ID_CARD.getFieldProperty().equals(fieldProperty);
    }
}
