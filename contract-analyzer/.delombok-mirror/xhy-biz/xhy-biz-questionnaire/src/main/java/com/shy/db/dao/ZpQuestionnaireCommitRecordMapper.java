package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpQuestionnaireCommitRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ZpQuestionnaireCommitRecordMapper extends CustomerMapper<ZpQuestionnaireCommitRecord> {

    /**
     * 根据指定的时间字段获取最新记录
     * @param shId
     * @param questionnaireId
     * @param userId
     * @param fieldId
     * @return
     */
    ZpQuestionnaireCommitRecord getLatestCommitByField(@Param("shId") Integer shId, @Param("questionnaireId") Integer questionnaireId,
                                                       @Param("userId") Long userId, @Param("fieldId") Long fieldId);

}
