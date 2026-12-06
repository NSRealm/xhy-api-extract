package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkQuestionnaireOptions;
import com.shy.db.vo.ZpQuestionnaireUserAnswerList;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TkQuestionnaireOptionsMapper extends CustomerMapper<TkQuestionnaireOptions> {

    void updateSelectCountByIds(@Param("optionIds") List<Integer> optionIds);

    Integer getMaxSort(@Param("questionId") Integer questionId);

    void updateSortByDelete(@Param("questionId") Integer questionId, @Param("oldSort") Integer oldSort);

    void updateSortByAdd(@Param("questionId") Integer questionId, @Param("sortOrder") Integer sortOrder);
}