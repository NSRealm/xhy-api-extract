package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyUserKnowledgeRaceResult;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyUserKnowledgeRaceResultMapper extends CustomerMapper<XhyUserKnowledgeRaceResult> {

    /**
     * 查询用户竞赛结果排名
     *
     * @param shId   商会id
     * @param raceId 竞赛id
     * @param userId 用户id
     */
    Integer getUserKnowledgeRaceRank(@Param("shId") Integer shId,
                                 @Param("raceId") Long raceId,
                                 @Param("userId") Long userId);

    List<XhyUserKnowledgeRaceResult> getRaceResults(@Param("shId") Integer shId, @Param("raceId") Long raceId,
                                                    @Param("keyword") String keyword, @Param("rankRule") Integer rankRule);
}
