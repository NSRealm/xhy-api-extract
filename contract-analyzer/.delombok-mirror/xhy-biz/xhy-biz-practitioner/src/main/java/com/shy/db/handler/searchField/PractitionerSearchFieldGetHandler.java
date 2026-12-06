package com.shy.db.handler.searchField;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.service.PractitionerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 18:21:00
 */
@Component
public class PractitionerSearchFieldGetHandler implements SearchFieldGetHandler {
    @Autowired
    private PractitionerService practitionerService;

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        return practitionerService.getSearchField(subjectId);
    }

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
        return conditionList;
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, List<Long> conditionList) {
        return Collections.emptyList();
    }

    @Override
    public List<SubjectEnum> subjectTypes() {
        return Arrays.asList(SubjectEnum.PRACTITIONER_COMPANY, SubjectEnum.PRACTITIONER_USER);
    }
}
