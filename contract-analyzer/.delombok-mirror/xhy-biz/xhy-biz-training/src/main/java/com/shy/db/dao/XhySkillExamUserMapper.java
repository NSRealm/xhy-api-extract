package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhySkillExamUser;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhySkillExamUserMapper extends CustomerMapper<XhySkillExamUser> {
    List<Long> findSignUserIdsByKeyword(@Param("shId") Integer shId, @Param("examId") Long examId,
                                      @Param("keyword") String keyword, @Param("idCardFieldId") Long idCardFieldId);
}
