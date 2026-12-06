package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyKnowledgeRaceExamination;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface XhyKnowledgeRaceExaminationMapper extends CustomerMapper<XhyKnowledgeRaceExamination> {

    /**
     * 查询最大的考试轮次
     *
     * @param shId   商会id
     * @param raceId 知识竞赛id
     * @return 最大的考试轮次
     */
    int getMaxSortOrder(@Param("shId") Integer shId,
                        @Param("raceId") Long raceId);

}