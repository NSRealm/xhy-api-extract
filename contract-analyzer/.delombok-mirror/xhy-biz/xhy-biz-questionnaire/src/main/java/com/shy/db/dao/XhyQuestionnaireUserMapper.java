package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyQuestionnaireUser;
import com.shy.db.vo.QuestionnaireUserVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyQuestionnaireUserMapper extends CustomerMapper<XhyQuestionnaireUser> {

    List<QuestionnaireUserVo> selectQuestionnaireUserList(@Param("shId") Integer shId, @Param("questionnaireId") Integer questionnaireId);

    /**
     * 获取指定人员列表 包括禁用的人员
     */
    List<QuestionnaireUserVo> selectQuestionnaireUserListWithDisable(@Param("shId") Integer shId, @Param("questionnaireId") Integer questionnaireId);
}
