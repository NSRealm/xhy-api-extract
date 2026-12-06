package com.shy.db.dao;

import com.shy.db.bo.QuestionTypeWithIds;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkQuestionnaireQuestions;
import com.shy.db.vo.ZpQuestionnaireQuestionsDeatil;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TkQuestionnaireQuestionsMapper extends CustomerMapper<TkQuestionnaireQuestions> {

    List<ZpQuestionnaireQuestionsDeatil> selectQuestionList(@Param("shId") Integer shId,
                                                            @Param("questionnaireId") Integer questionnaireId);

    int getTotalScoreByQId(@Param("questions") TkQuestionnaireQuestions questions);

    Integer getMaxSort(@Param("questionnaireId") Integer questionnaireId);

    void updateQuestionSortByAdd(@Param("questionnaireId") Integer questionnaireId, @Param("sort") Integer sort);

    void updateQuestionSortByDelete(@Param("questionnaireId") Integer questionnaireId, @Param("sort") Integer sort);

    List<QuestionTypeWithIds> getByQuestionnaireIdsGroup(@Param("shId") Integer shId, @Param("questionnaireIds") List<Integer> questionnaireIds);

    List<TkQuestionnaireQuestions> getByQuestionsRandom(@Param("shId") Integer shId, @Param("questionnaireIds") List<Integer> questionnaireIds,
                                                        @Param("questionType") Byte questionType, @Param("limit") Integer limit);

    void updateQuestionSortByIds(@Param("id") Integer id, @Param("theId") Integer theId);

    /**
     * 批量插入题目，插入后自动填入每条记录的主键
     */
    void batchInsertWithGeneratedKeys(List<TkQuestionnaireQuestions> list);
}
