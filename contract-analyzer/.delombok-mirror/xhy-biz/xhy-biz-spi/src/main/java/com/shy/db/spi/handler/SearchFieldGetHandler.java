package com.shy.db.spi.handler;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.vo.SearchFieldVo;

import java.util.List;

/**
 * @author lxl
 * @Description 获取搜索字段-处理器
 * @createTime 2026年05月12日 15:35:00
 */
public interface SearchFieldGetHandler {

    List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType);

    List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, List<FieldSearchConditionBo> conditionList);

    List<Object> getEnableSearchList(Integer shId, List<Long> subjectIds);

    List<SubjectEnum> subjectTypes();
}
