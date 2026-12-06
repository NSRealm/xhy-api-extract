package com.shy.db.handler.searchField;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyFormField;
import com.shy.db.service.CertService;
import com.shy.db.service.ClassificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 18:21:00
 */
@Component
public class CertClassificationSearchFieldGetHandler implements SearchFieldGetHandler {
    @Autowired
    private CertService certService;
    @Autowired
    private ClassificationService classificationService;

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        return certService.getSearchFields(shId, subjectId.intValue(), subjectType);
    }

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
        Map<String, XhyFormField> fieldMap = certService.getIntersectionFieldMap(shId, subjectId.intValue());
        return conditionList.stream().map(e -> {
            String property = StaticFieldPool.getFieldPropertyById(e.getFieldId());
            XhyFormField certPermit = fieldMap.get(property);
            if (certPermit == null) {
                return null;
            }
            e.setFieldName(certPermit.getFieldName());
            e.setParamType(certPermit.getParamType());
            return e;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, List<Long> subjectIds) {
        List<Integer> ids = subjectIds.stream().map(Long::intValue).collect(Collectors.toList());
        List<XhyClassification> classificationList = classificationService.getByIds(shId, ids);
        return new ArrayList<>(classificationList);
    }

    @Override
    public List<SubjectEnum> subjectTypes() {
        return Collections.singletonList(SubjectEnum.CLASSIFICATION);
    }
}
