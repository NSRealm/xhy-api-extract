package com.shy.db.handler.searchField;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.FormService;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 产品库的官网筛选字段配置（复用 xhy_field_search_condition，subjectType=46、subjectId=0）。
 * 候选字段 = 产品表单里「对外展示」的选项类字段（产品分类/行业领域/技术领域及自定义选项字段）。
 */
@Component
public class ProductLibSearchFieldGetHandler implements SearchFieldGetHandler {

    /**
     * 产品库每个协会只有一份，subjectId 固定 0
     */
    private static final Long PRODUCT_LIB_SUBJECT_ID = 0L;

    @Autowired
    private FormService formService;

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        Long formId = formService.getProductFormId(shId);
        if (formId == null) {
            return Collections.emptyList();
        }
        return formService.getFields(shId, formId, true).stream()
                .filter(field -> FormFieldTypeEnum.hasOption(field.getParamType()))
                .map(field -> {
                    SearchFieldVo vo = new SearchFieldVo();
                    vo.setFieldId(field.getId());
                    vo.setFormId(formId);
                    vo.setFieldName(field.getFieldName());
                    vo.setFieldProperty(field.getFieldProperty());
                    vo.setParamType(field.getParamType());
                    vo.setOptions(field.getOption());
                    vo.setSortOrder(field.getSortOrder());
                    vo.setSelect(true);
                    return vo;
                }).collect(Collectors.toList());
    }

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId,
                                                      List<FieldSearchConditionBo> conditionList) {
        if (conditionList == null || conditionList.isEmpty()) {
            return conditionList;
        }
        Long formId = formService.getProductFormId(shId);
        if (formId == null) {
            return Collections.emptyList();
        }
        Map<Long, XhyFormField> fieldMap = formService.getFields(shId, formId, false).stream()
                .collect(Collectors.toMap(XhyFormField::getId, field -> field, (a, b) -> a));
        // 字段被删除或已关闭对外展示时，该筛选项不再下发
        return conditionList.stream().map(condition -> {
            XhyFormField field = fieldMap.get(condition.getFieldId());
            if (field == null || Boolean.TRUE.equals(field.getDeleted()) || !Objects.equals(1, field.getOnShow())) {
                return null;
            }
            condition.setFieldName(field.getFieldName());
            condition.setFieldProperty(field.getFieldProperty());
            condition.setParamType(field.getParamType());
            condition.setFormParamLimit(field.getFormParamLimit());
            return condition;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, List<Long> subjectIds) {
        return Collections.emptyList();
    }

    @Override
    public List<SubjectEnum> subjectTypes() {
        return Collections.singletonList(SubjectEnum.PRODUCT_LIB);
    }
}
