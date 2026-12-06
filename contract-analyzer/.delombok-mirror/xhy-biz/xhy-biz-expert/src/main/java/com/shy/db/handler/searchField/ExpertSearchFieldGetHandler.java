package com.shy.db.handler.searchField;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.entity.SearchFieldOption;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyClassification;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.ExpertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.CLASSIFICATION_ID_LIST;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 18:21:00
 */
@Component
public class ExpertSearchFieldGetHandler implements SearchFieldGetHandler {
    @Autowired
    private ExpertService expertService;
    @Autowired
    private ClassificationService classificationService;

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        return expertService.getSearchField(shId);
    }

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
        conditionList.forEach(e ->{
            if (CLASSIFICATION_ID_LIST.getFieldProperty().equals(e.getFieldProperty())) {
                List<XhyClassification> classificationList = classificationService.getListByType(shId, ClassificationTypeEnum.EXPERT.getType(), true);
                List<SearchFieldOption> optionList = classificationList.stream().map(c -> {
                    SearchFieldOption option = new SearchFieldOption();
                    option.setId(c.getId());
                    option.setT(c.getTagName());
                    return option;
                }).collect(Collectors.toList());
                e.setOptions(optionList);
            }
        });
        return conditionList;
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, List<Long> conditionList) {
        return Collections.emptyList();
    }

    @Override
    public List<SubjectEnum> subjectTypes() {
        return Collections.singletonList(SubjectEnum.EXPERT_FIELD_FORM);
    }
}
