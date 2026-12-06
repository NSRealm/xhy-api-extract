package com.shy.db.service;

import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.entity.XhyFieldSearchCondition;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月25日 11:42:00
 */
public interface FieldSearchService {

    List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, Integer subjectType);

    /**
     * 管理端保存搜索条件时按登录租户校验，避免仅凭 subjectId 覆盖其他协会的配置。
     */
    void saveConditions(List<XhyFieldSearchCondition> conditions, Long subjectId, Integer subjectType, Integer shId);

    List<SearchFieldVo> checkKeyWord(Integer shId, List<SearchFieldVo> conditions, Long subjectId, int subjectType, boolean canAllEmpty);

    List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType);

    /**
     * 获取可搜索的主体列表，即配置了查询条件的证书模板或者分类
     * @param shId shId
     * @param subjectType 16 证书模板 34 证书分类
     * @return 动态字段结果
     */
    List<Object> getEnableSearchList(Integer shId, Integer subjectType);

}
