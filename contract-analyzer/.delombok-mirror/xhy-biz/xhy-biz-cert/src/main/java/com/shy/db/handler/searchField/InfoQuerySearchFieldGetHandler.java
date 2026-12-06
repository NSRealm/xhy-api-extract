package com.shy.db.handler.searchField;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.ZpCert;
import com.shy.db.service.CertService;
import com.shy.db.spi.handler.SearchFieldGetHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2026年05月12日 18:21:00
 */
@Component
public class InfoQuerySearchFieldGetHandler implements SearchFieldGetHandler {

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        return Collections.emptyList();
    }

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList) {
        return conditionList;
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, List<Long> subjectIds) {
        return Collections.emptyList();
    }


    @Override
    public List<SubjectEnum> subjectTypes() {
        return Collections.singletonList(SubjectEnum.INFO_QUERY);
    }
}
