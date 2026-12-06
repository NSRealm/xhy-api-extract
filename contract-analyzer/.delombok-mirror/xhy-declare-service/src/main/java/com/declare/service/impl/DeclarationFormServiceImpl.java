package com.declare.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclarationTypePageDao;
import com.declare.entity.bo.DeclareFormPageBo;
import com.declare.entity.bo.XhyProjectDeclarationTypePageBo;
import com.declare.entity.dto.DeclareFieldMapDto;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.entity.vo.DeclareFieldMappingOptionsVo;
import com.declare.enums.DeclareStaticFieldPool;
import com.declare.service.DeclarationFormService;
import com.declare.service.ProjectTypeService;
import com.shy.common.bo.*;
import com.shy.common.client.FormClient;
import com.shy.common.dto.BigIdsDto;
import com.shy.common.dto.GlobalFormPoolDto;
import com.shy.common.dto.export.TypePageExportContextBo;
import com.shy.common.dto.export.TypePageExtraFieldDto;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.util.AssertUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 申报表单操作实现类
 * @author ：ZhaoYuhao
 * @date   ：2025/11/18 11:33
 */
@Service
public class DeclarationFormServiceImpl implements DeclarationFormService {

    @Autowired
    private FormClient formClient;
    @Autowired
    private ProjectTypeService projectTypeService;
    @Autowired
    private XhyProjectDeclarationTypePageDao typePageDao;
    @Autowired
    private XhyProjectDeclarationDao projectDeclarationDao;

    /**
     * 整张表单只能映射一次的申报业务属性。
     * 完成单位、完成人员是「一个字段承载多行答案」的口径（一家单位一行、一名人员一行），
     * 若允许两处绑定，列表里的单位/人员名称会重复或来源不确定，因此与记录级属性一样收紧为整表单唯一。
     */
    private static final Set<String> FORM_LEVEL_PROPERTIES = new HashSet<>(Arrays.asList(
            DeclareStaticFieldPool.companyName.getFieldProperty(),
            DeclareStaticFieldPool.username.getFieldProperty()));

    @Override
    public Long createForm(Integer shId, Integer useTo, String title) {
        FormBo form = new FormBo();
        form.setShId(shId);
        form.setUseTo(useTo);
        form.setTitle(title);
        return formClient.createFormByBo(form);
    }

    @Override
    public Long createFormPage(Integer shId, Long formId, String name) {
        FormPageBo page = new FormPageBo();
        page.setShId(shId);
        page.setFormId(formId);
        page.setPageName(name);
        return formClient.createPageByBo(page);
    }

    @Override
    public void createFormField(Integer shId, Long formId, Long pageId, String fieldName, String fieldProperty,
                                       String paramType, FormFieldBo fieldInfo) {
        FormFieldBo field = new FormFieldBo();
        field.setShId(shId);
        field.setFormId(formId);
        field.setPageId(pageId);
        field.setFieldName(fieldName);
        field.setFieldProperty(fieldProperty);
        field.setParamType(paramType);
        field.setFixed(true);
        //模板相关的字段信息
        if(fieldInfo != null){
            fieldInfo.copyMainProperties(field);
        }
        formClient.upsertFieldByBo(field);
    }

    /**
     * 创建/更新只有一个字段的表单
     * @return formId
     */
    @Override
    public Long upsertSingleFieldForm(Integer shId, Long formId, String formName, String fieldProperty, String fieldName,
                                      FormFieldTypeEnum fieldTypeEnum, FormFieldBo fieldInfo){
        //没有表单则创建
        if(formId == null){
            //生成表单
            formId = createForm(shId, 2, formName);
            //生成page
            Long pageId = createFormPage(shId, formId, formName);
            //生成申请表格字段
            createFormField(shId, formId, pageId, fieldName, fieldProperty, fieldTypeEnum.getCode(), fieldInfo);
        }else if(fieldInfo != null){
            //已有表单且需要更新字段属性
            List<FormFieldBo> fields = formClient.getFields(shId, formId, false);
            FormFieldBo fieldBo = fields.stream().filter(e -> fieldProperty.equals(e.getFieldProperty())).findFirst().orElse(null);
            if(fieldBo != null){
                fieldInfo.copyMainProperties(fieldBo);
                formClient.upsertFieldByBo(fieldBo);
            }
        }
        return formId;
    }

    /**
     *  获取表单结构及答案
     *  项目申报存在特殊的表单页结构，需要支持表单页根据项目类型分页（不同的类型对应不同的页）
     *  所以这里获取所有页的结构及答案后，需要将页整理成多级结构，开启了类型分页的表单页下面会存在多个关联不同类型的表单页；
     *  如指定了特定的表单类型，则取特定的表单，就不存在多级结构
     *
     * @param recordId 不传则只获取表单结构
     * @param projectTypeId 申报类型
     */
    @Override
    public List<DeclareFormPageBo> pageWithAnswer(Integer shId, Long formId, Long recordId, Long declareId, Long projectTypeId){
        //获取表单答案
        List<DeclareFormPageBo> pageBoList = formClient.findByRecordId(shId, formId, recordId, false).stream()
                .map(bo -> {
                    DeclareFormPageBo declareFormPageBo = new DeclareFormPageBo();
                    BeanUtil.copyProperties(bo, declareFormPageBo);
                    return declareFormPageBo;
                }).collect(Collectors.toList());
        Map<Long, DeclareFormPageBo> pageIdMap = pageBoList.stream().collect(Collectors.toMap(DeclareFormPageBo::getId, e -> e, (a, b) -> a));
        //过滤出开启了按类型分页的表单页
        List<DeclareFormPageBo> splitPages = pageBoList.stream().filter(e -> e.getSplitByType() != null && e.getSplitByType()).collect(Collectors.toList());

        //获取page按类型分页关联的下级page
        List<XhyProjectDeclarationTypePageBo> typePageBos = typePageDao.getTypePageBos(declareId, null, null);
        Map<Long, List<XhyProjectDeclarationTypePageBo>> pageTypeMap = typePageBos.stream()
                .collect(Collectors.groupingBy(XhyProjectDeclarationTypePageBo::getOriginPageId));
        //过滤掉按类型分页的下级表单页
        List<Long> subPageIds = typePageBos.stream().map(XhyProjectDeclarationTypePageBo::getPageId).collect(Collectors.toList());
        pageBoList = pageBoList.stream().filter(e -> e.getRefPageId() == null && !subPageIds.contains(e.getId())).collect(Collectors.toList());

        //处理按类型分页的表单页
        for (DeclareFormPageBo splitPage : splitPages) {
            List<XhyProjectDeclarationTypePageBo> typePageList = pageTypeMap.getOrDefault(splitPage.getId(), new ArrayList<>());
            // 如果指定了申报类型，则取特定的表单页，否则构造所有下级表单页
            if(projectTypeId != null){
                Map<Long, XhyProjectDeclarationTypePageBo> typeMap = typePageList.stream().collect(Collectors.toMap(XhyProjectDeclarationTypePageBo::getTypeId, e -> e));
                XhyProjectDeclarationTypePageBo typePageBo = typeMap.get(projectTypeId);
                if(typePageBo != null){
                    DeclareFormPageBo subFormPageBo = pageIdMap.get(typePageBo.getPageId());
                    if(subFormPageBo != null){
                        // 保留父页的 splitByType，子页为叶子页通常为 false，复制后需恢复父页标识
                        Boolean parentSplitByType = splitPage.getSplitByType();
                        BeanUtil.copyProperties(subFormPageBo, splitPage);
                        splitPage.setSplitByType(parentSplitByType);
                    }
                }
            }else{
                //构造所有下级表单页
                List<DeclareFormPageBo> subFormPageBos = typePageList.stream()
                        .map(typePageBo -> {
                            DeclareFormPageBo declareFormPageBo = pageIdMap.get(typePageBo.getPageId());
                            declareFormPageBo.setProjectType(typePageBo.getTypeId());
                            declareFormPageBo.setProjectTypeName(typePageBo.getTypeName());
                            return declareFormPageBo;
                        })
                        .filter(e -> e.getId() != null)
                        .sorted(Comparator.comparing(DeclareFormPageBo::getSortOrder))
                        .collect(Collectors.toList());
                splitPage.setPageFieldAnswers(null);
                splitPage.setSubPageFieldAnswers(subFormPageBos);
            }
        }

        return pageBoList;
    }

    /**
     * 新增一页的tab配置
     */
    @Override
    public void addPageConfig(DeclareFormPageBo page, boolean canMapFlag) {
        // 新增表单页前先确认申报属于当前登录协会，避免把页挂到其他协会的申报下
        assertDeclarationInShId(page.getShId(), page.getDeclareId());
        if (!canMapFlag) {
            page.setFlag(null);
        } else if (page.getFlag() != null) {
            preparePageFlag(page);
        }
        Long pageId = formClient.createPageByBo(page);
        //开启类型分页 需要初始化数据
        if(page.getSplitByType() != null && page.getSplitByType()){
            projectTypeService.pageSplitByTypeEnable(page.getDeclareId(), pageId);
        }
    }

    /**
     * 修改每页的tab配置
     */
    @Override
    public void updatePageConfig(DeclareFormPageBo page, boolean canMapFlag) {
        // 更新表单页前同样确认申报归属，防止改到其他协会的申报
        assertDeclarationInShId(page.getShId(), page.getDeclareId());
        if (!canMapFlag) {
            page.setFlag(null);
        } else if (page.getFlag() != null) {
            preparePageFlag(page);
        }
        formClient.updatePageConfig(page);
        if (page.getSplitByType() != null) {
            if (page.getSplitByType()) {
                projectTypeService.pageSplitByTypeEnable(page.getDeclareId(), page.getId());
            } else {
                projectTypeService.pageSplitByTypeDisable(page.getDeclareId(), page.getId());
            }
        }
    }

    @Override
    public DeclareFieldMappingOptionsVo mappingOptions(Integer shId, Long pageId, Long fieldId) {
        FormPageBo page = requirePage(pageId);
        // 选项来自当前页所属协会，跨协会读取会泄露字段结构
        AssertUtils.error(!Objects.equals(page.getShId(), shId), "无权访问其他协会的表单页");
        List<FormFieldBo> formFields = formClient.getFields(page.getShId(), page.getFormId(), false);
        FormFieldBo current = findField(formFields, fieldId);
        AssertUtils.error(current == null, "未找到字段信息！");

        Integer pageFlag = page.getFlag();
        DeclareFieldMappingOptionsVo vo = new DeclareFieldMappingOptionsVo();
        vo.setPageFlag(pageFlag);
        vo.setCurrentProperty(current.getFieldProperty());
        vo.setCurrentRefId(current.getRefId());

        Set<String> occupiedProperties = occupiedProperties(formFields, fieldId, page.getId());
        for (DeclareStaticFieldPool pool : DeclareStaticFieldPool.byPageFlag(pageFlag)) {
            boolean currentProp = pool.getFieldProperty().equals(current.getFieldProperty());
            if (!currentProp && occupiedProperties.contains(pool.getFieldProperty())) {
                continue;
            }
            DeclareFieldMappingOptionsVo.BizProperty item = new DeclareFieldMappingOptionsVo.BizProperty();
            item.setValue(pool.getFieldProperty());
            item.setLabel(pool.getLabel());
            vo.getBizProperties().add(item);
        }

        Long poolFormId = resolvePoolFormId(page.getShId(), pageFlag);
        if (poolFormId != null) {
            vo.setPoolGroupName(isCompanyPage(pageFlag) ? "单位信息字段" : "个人信息字段");
            Set<Long> occupiedRefIds = occupiedRefIds(formFields, fieldId);
            List<FormFieldBo> poolFields = formClient.getFields(page.getShId(), poolFormId, false);
            if (CollUtil.isNotEmpty(poolFields)) {
                for (FormFieldBo poolField : poolFields) {
                    boolean currentMapped = current.getRefId() != null && current.getRefId().equals(poolField.getId());
                    boolean occupiedRef = !currentMapped && occupiedRefIds.contains(poolField.getId());
                    boolean occupiedProp = !currentMapped && StringUtils.isNotBlank(poolField.getFieldProperty())
                            && occupiedProperties.contains(poolField.getFieldProperty());
                    if (occupiedRef || occupiedProp) {
                        continue;
                    }
                    DeclareFieldMappingOptionsVo.PoolField item = new DeclareFieldMappingOptionsVo.PoolField();
                    item.setId(poolField.getId());
                    item.setFieldName(poolField.getFieldName());
                    item.setFieldProperty(poolField.getFieldProperty());
                    vo.getPoolFields().add(item);
                }
            }
        }
        return vo;
    }

    @Override
    public void mapField(Integer shId, DeclareFieldMapDto mapDto) {
        AssertUtils.notNull(mapDto.getFieldId(), "fieldId");
        List<FormFieldBo> currentList = formClient.getFieldListByIds(new BigIdsDto(Collections.singletonList(mapDto.getFieldId())));
        AssertUtils.error(CollUtil.isEmpty(currentList), "未找到字段信息！");
        FormFieldBo current = currentList.get(0);
        FormPageBo page = requirePage(current.getPageId());
        // 字段映射只能操作当前登录协会的表单页
        AssertUtils.error(!Objects.equals(page.getShId(), shId), "无权操作其他协会的表单页");
        List<FormFieldBo> formFields = formClient.getFields(page.getShId(), page.getFormId(), false);

        String fieldProperty = mapDto.getFieldProperty() == null ? "" : mapDto.getFieldProperty().trim();
        Long refId = mapDto.getRefId() == null ? -1L : mapDto.getRefId();

        if (refId > 0) {
            FormFieldBo poolField = requirePoolField(page.getShId(), page.getFlag(), refId);
            fieldProperty = StringUtils.isNotBlank(poolField.getFieldProperty()) ? poolField.getFieldProperty() : fieldProperty;
        } else {
            refId = -1L;
            if (StringUtils.isNotBlank(fieldProperty)) {
                AssertUtils.error(!DeclareStaticFieldPool.PROPERTY_MAP.containsKey(fieldProperty), "不支持的业务属性");
            }
        }

        validateFieldMappingUnique(formFields, current, page, fieldProperty, refId);
        applyFieldMapping(formFields, current, page, fieldProperty, refId);
    }

    private void preparePageFlag(DeclareFormPageBo page) {
        Integer flag = page.getFlag();
        if (isInfoPage(flag) || isCompanyPage(flag) || isPersonPage(flag)) {
            validUniquePageFlag(page.getShId(), page.getFormId(), page.getId(), flag);
        }
        if (isInfoPage(flag)) {
            page.setMultiAble(false);
        }
    }

    private void validUniquePageFlag(Integer shId, Long formId, Long pageId, Integer flag) {
        List<FormPageBo> pages = formClient.getPageList(shId, formId);
        if (CollUtil.isEmpty(pages)) {
            return;
        }
        boolean duplicate = pages.stream()
                .filter(p -> p.getRefPageId() == null)
                .filter(p -> pageId == null || !pageId.equals(p.getId()))
                .anyMatch(p -> Objects.equals(p.getFlag(), flag));
        AssertUtils.error(duplicate, "同一表单下该页面类型只能映射一页");
    }

    private void validateFieldMappingUnique(List<FormFieldBo> formFields, FormFieldBo current, FormPageBo page,
                                            String fieldProperty, Long refId) {
        Set<Long> relatedPageIds = relatedPageIds(page);
        Set<Long> syncFieldIds = new HashSet<>();
        syncFieldIds.add(current.getId());
        for (FormFieldBo field : formFields) {
            if (relatedPageIds.contains(field.getPageId()) && Objects.equals(field.getFieldName(), current.getFieldName())) {
                syncFieldIds.add(field.getId());
            }
        }
        for (FormFieldBo field : formFields) {
            if (syncFieldIds.contains(field.getId())) {
                continue;
            }
            if (refId > 0 && refId.equals(field.getRefId())) {
                AssertUtils.error(true, "该默认字段已被其它题目映射");
            }
            if (StringUtils.isNotBlank(fieldProperty) && fieldProperty.equals(field.getFieldProperty())
                    && current.getPageId().equals(field.getPageId())) {
                AssertUtils.error(true, "同一页内业务属性不能重复映射");
            }
        }
        if (DeclareStaticFieldPool.RECORD_LEVEL_PROPERTIES.contains(fieldProperty)
                || FORM_LEVEL_PROPERTIES.contains(fieldProperty)) {
            boolean duplicate = formFields.stream()
                    .filter(f -> !syncFieldIds.contains(f.getId()))
                    .anyMatch(f -> fieldProperty.equals(f.getFieldProperty()));
            AssertUtils.error(duplicate, "该业务属性在整张表单中只能映射一次");
        }
    }

    private void applyFieldMapping(List<FormFieldBo> formFields, FormFieldBo current, FormPageBo page,
                                   String fieldProperty, Long refId) {
        Long originPageId = page.getRefPageId() != null ? page.getRefPageId() : page.getId();
        Set<Long> relatedPageIds = new HashSet<>();
        relatedPageIds.add(originPageId);
        List<FormPageBo> pages = formClient.getPageList(page.getShId(), page.getFormId());
        if (CollUtil.isNotEmpty(pages)) {
            for (FormPageBo formPage : pages) {
                if (originPageId.equals(formPage.getRefPageId()) || originPageId.equals(formPage.getId())) {
                    relatedPageIds.add(formPage.getId());
                }
            }
        }
        for (FormFieldBo field : formFields) {
            if (!relatedPageIds.contains(field.getPageId())) {
                continue;
            }
            if (!Objects.equals(field.getFieldName(), current.getFieldName())) {
                continue;
            }
            FormFieldBo patch = new FormFieldBo();
            patch.setId(field.getId());
            patch.setFieldProperty(fieldProperty);
            patch.setRefId(refId);
            formClient.updateFieldMapping(patch);
        }
    }

    private FormPageBo requirePage(Long pageId) {
        FormPageBo page = formClient.getPageById(pageId);
        AssertUtils.error(page == null, "未找到表单页！");
        return page;
    }

    /**
     * 申报必须存在且属于当前登录协会，作为表单页写操作的统一租户校验。
     */
    private void assertDeclarationInShId(Integer shId, Long declareId) {
        XhyProjectDeclaration declaration = projectDeclarationDao.getById(declareId);
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), shId),
                "项目申报不存在或无操作权限");
    }

    private FormFieldBo findField(List<FormFieldBo> formFields, Long fieldId) {
        if (CollUtil.isEmpty(formFields) || fieldId == null) {
            return null;
        }
        return formFields.stream().filter(f -> fieldId.equals(f.getId())).findFirst().orElse(null);
    }

    private Long resolvePoolFormId(Integer shId, Integer pageFlag) {
        if (!isCompanyPage(pageFlag) && !isPersonPage(pageFlag)) {
            return null;
        }
        GlobalFormPoolDto pool = formClient.getGlobalFormPool(shId);
        if (pool == null) {
            return null;
        }
        return isCompanyPage(pageFlag) ? pool.getCompanyPool() : pool.getUserPool();
    }

    private FormFieldBo requirePoolField(Integer shId, Integer pageFlag, Long refId) {
        Long poolFormId = resolvePoolFormId(shId, pageFlag);
        AssertUtils.error(poolFormId == null, "当前页不支持映射字段池");
        List<FormFieldBo> poolFields = formClient.getFields(shId, poolFormId, false);
        FormFieldBo poolField = CollUtil.isEmpty(poolFields) ? null
                : poolFields.stream().filter(f -> refId.equals(f.getId())).findFirst().orElse(null);
        AssertUtils.error(poolField == null, "默认字段不存在或不属于当前页允许的字段池");
        return poolField;
    }

    private Set<Long> occupiedRefIds(List<FormFieldBo> formFields, Long currentFieldId) {
        Set<Long> ids = new HashSet<>();
        if (CollUtil.isEmpty(formFields)) {
            return ids;
        }
        for (FormFieldBo field : formFields) {
            if (currentFieldId.equals(field.getId())) {
                continue;
            }
            if (field.getRefId() != null && field.getRefId() > 0) {
                ids.add(field.getRefId());
            }
        }
        return ids;
    }

    private Set<String> occupiedProperties(List<FormFieldBo> formFields, Long currentFieldId, Long pageId) {
        Set<String> props = new HashSet<>();
        if (CollUtil.isEmpty(formFields)) {
            return props;
        }
        for (FormFieldBo field : formFields) {
            if (currentFieldId.equals(field.getId()) || StringUtils.isBlank(field.getFieldProperty())) {
                continue;
            }
            if (DeclareStaticFieldPool.RECORD_LEVEL_PROPERTIES.contains(field.getFieldProperty())
                    || FORM_LEVEL_PROPERTIES.contains(field.getFieldProperty())
                    || pageId.equals(field.getPageId())) {
                props.add(field.getFieldProperty());
            }
        }
        return props;
    }

    private Set<Long> relatedPageIds(FormPageBo page) {
        Long originPageId = page.getRefPageId() != null ? page.getRefPageId() : page.getId();
        Set<Long> ids = new HashSet<>();
        ids.add(page.getId());
        ids.add(originPageId);
        List<FormPageBo> pages = formClient.getPageList(page.getShId(), page.getFormId());
        if (CollUtil.isNotEmpty(pages)) {
            for (FormPageBo formPage : pages) {
                if (originPageId.equals(formPage.getRefPageId())) {
                    ids.add(formPage.getId());
                }
            }
        }
        return ids;
    }

    private boolean isInfoPage(Integer flag) {
        return Objects.equals(flag, SubjectEnum.PROJECT_DECL_MATERIAL.getSubjectType())
                || Objects.equals(flag, SubjectEnum.DECLARE_PERSON_FORM.getSubjectType())
                || Objects.equals(flag, SubjectEnum.DECLARE_COMPANY_FORM.getSubjectType());
    }

    private boolean isCompanyPage(Integer flag) {
        return Objects.equals(flag, SubjectEnum.PROJECT_DECL_COMPANY.getSubjectType())
                || Objects.equals(flag, SubjectEnum.DECLARE_COMPANY_FORM.getSubjectType());
    }

    private boolean isPersonPage(Integer flag) {
        return Objects.equals(flag, SubjectEnum.PROJECT_DECL_PERSON.getSubjectType())
                || Objects.equals(flag, SubjectEnum.DECLARE_PERSON_FORM.getSubjectType());
    }

    /**
     * 删除一页的tab配置
     */
    @Override
    public void deletePageConfig(Integer shId, Long pageId, Long declareId){
        // 申报本身也必须属于当前协会，declareId 不能只当前端参数
        assertDeclarationInShId(shId, declareId);
        FormPageBo page = requirePage(pageId);
        // 删除前按页所属协会校验，pageId 由前端传入不能作为信任依据
        AssertUtils.error(!Objects.equals(page.getShId(), shId), "无权删除其他协会的表单页");
        //删除表单页
        formClient.deletePageConfig(pageId);
        //删除按类型分页关联关系
        typePageDao.deleteByOriginPageId(pageId);
    }

    /**
     * 构建按类型分页字段映射：原页字段id -> (申报类型id -> 子页字段id)
     */
    @Override
    public Map<Long, Map<Long, Long>> buildTypePageFieldIdMap(Integer shId, Long declareId, Long formId) {
        return buildTypePageExportContext(shId, declareId, formId).getTypePageFieldIdMap();
    }

    /**
     * 构建按类型分页的导出上下文：字段取数映射 + 子页独有字段
     */
    @Override
    public TypePageExportContextBo buildTypePageExportContext(Integer shId, Long declareId, Long formId) {
        TypePageExportContextBo context = new TypePageExportContextBo();
        List<XhyProjectDeclarationTypePageBo> typePageBos = typePageDao.getTypePageBos(declareId, null, null);
        if (CollUtil.isEmpty(typePageBos)) {
            return context;
        }
        List<FormFieldBo> allFields = formClient.getFields(shId, formId, false);
        Map<Long, List<FormFieldBo>> pageFieldsMap = allFields.stream()
                .collect(Collectors.groupingBy(FormFieldBo::getPageId));

        Map<Long, Map<Long, Long>> originFieldTypeMap = new HashMap<>();
        // 子页独有字段：父页没有同 uniqueKey 的字段，无法靠映射取到答案，需补成额外列
        List<TypePageExtraFieldDto> extraFields = new ArrayList<>();
        Map<Long, List<XhyProjectDeclarationTypePageBo>> pageTypeMap = typePageBos.stream()
                .collect(Collectors.groupingBy(XhyProjectDeclarationTypePageBo::getOriginPageId));

        for (Map.Entry<Long, List<XhyProjectDeclarationTypePageBo>> entry : pageTypeMap.entrySet()) {
            Long originPageId = entry.getKey();
            List<FormFieldBo> originFields = pageFieldsMap.getOrDefault(originPageId, Collections.emptyList());
            Map<String, Long> originKeyToId = originFields.stream()
                    .collect(Collectors.toMap(FormFieldBo::uniqueKey, FormFieldBo::getId, (a, b) -> a));
            for (XhyProjectDeclarationTypePageBo typePageBo : entry.getValue()) {
                List<FormFieldBo> subFields = pageFieldsMap.getOrDefault(typePageBo.getPageId(), Collections.emptyList());
                for (FormFieldBo subField : subFields) {
                    Long originFieldId = originKeyToId.get(subField.uniqueKey());
                    if (originFieldId == null) {
                        // 父页没有同名字段：登记为独有字段列，归属该申报类型
                        extraFields.add(buildTypePageExtraField(originPageId, typePageBo.getTypeId(), subField));
                        continue;
                    }
                    // 列沿用父页字段id，该类型记录取值时换到子页字段id
                    originFieldTypeMap.computeIfAbsent(originFieldId, k -> new HashMap<>())
                            .put(typePageBo.getTypeId(), subField.getId());
                }
            }
        }
        context.setTypePageFieldIdMap(originFieldTypeMap);
        context.setTypePageExtraFields(groupExtraFieldsByOriginPage(extraFields));
        return context;
    }

    private TypePageExtraFieldDto buildTypePageExtraField(Long originPageId, Long typeId, FormFieldBo field) {
        TypePageExtraFieldDto extraField = new TypePageExtraFieldDto();
        extraField.setOriginPageId(originPageId);
        extraField.setTypeId(typeId);
        extraField.setField(field);
        return extraField;
    }

    /**
     * 独有字段按父页分组并排序（先字段顺序、再类型id），保证追加列的先后稳定
     */
    private Map<Long, List<TypePageExtraFieldDto>> groupExtraFieldsByOriginPage(List<TypePageExtraFieldDto> extraFields) {
        if (CollUtil.isEmpty(extraFields)) {
            return Collections.emptyMap();
        }
        Map<Long, List<TypePageExtraFieldDto>> extraFieldMap = extraFields.stream()
                .collect(Collectors.groupingBy(TypePageExtraFieldDto::getOriginPageId));
        extraFieldMap.values().forEach(list -> list.sort(Comparator
                .comparingInt((TypePageExtraFieldDto e) -> e.getField().getSortOrder() == null ? 0 : e.getField().getSortOrder())
                .thenComparing(TypePageExtraFieldDto::getTypeId, Comparator.nullsLast(Long::compareTo))));
        return extraFieldMap;
    }

    /**
     * 解析表单答案实际字段id；开启按类型分页时取对应申报类型子页中的字段id
     */
    @Override
    public Long resolveAnswerFieldId(Long columnFieldId, Long projectTypeId, Map<Long, Map<Long, Long>> typePageFieldIdMap) {
        if (columnFieldId == null || projectTypeId == null || CollUtil.isEmpty(typePageFieldIdMap)) {
            return columnFieldId;
        }
        Map<Long, Long> typeMap = typePageFieldIdMap.get(columnFieldId);
        if (CollUtil.isEmpty(typeMap)) {
            return columnFieldId;
        }
        return typeMap.getOrDefault(projectTypeId, columnFieldId);
    }

}
