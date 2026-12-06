package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyExercise;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyExerciseMapper extends CustomerMapper<XhyExercise> {

    /**
     * 本协会未删除、来源为试卷、且 paper_ids 包含该试卷的练习数。
     */
    int countByPaperId(@Param("shId") Integer shId, @Param("paperId") Long paperId);

    /**
     * 按当前来源改练习配置。题库和试卷都保留；paperIds 为空时把 paper_ids 写成 NULL。
     */
    int updateExerciseConfig(@Param("id") Long id, @Param("sourceType") Integer sourceType,
                             @Param("questionnaireIds") String questionnaireIds, @Param("paperIds") String paperIds,
                             @Param("openOn") Boolean openOn);
}