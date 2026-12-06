package com.shy.db.dao;

import com.shy.common.dto.QuestionnaireInfoDto;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.TkQuestionnaire;
import com.shy.db.vo.StatSignUpUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

@Mapper
public interface TkQuestionnaireMapper extends CustomerMapper<TkQuestionnaire> {

    void increaseVoteCount(@Param("questionnaireId") Integer questionnaireId);

    String getJumpedQuestionIds(@Param("shId") Integer shId, @Param("questionnaireId") Integer questionnaireId,
                                @Param("questionId") Integer questionId);

    void updateQuestionnaireEndTime(@Param("id") Integer id, @Param("endTime") Date endTime);

    List<StatSignUpUser> countByQuestionIds(Integer shId, List<Long> questionIds);

    List<QuestionnaireInfoDto> getByTypeAndPublishTime(@Param("shId") Integer shId, @Param("type") Integer type,
                                                       @Param("startTime") Date startTime, @Param("endTime") Date endTime);

    int countByTypeAndPublishTime(@Param("shId") Integer shId, @Param("type") Integer type,
                                                       @Param("startTime") Date startTime, @Param("endTime") Date endTime);

}
