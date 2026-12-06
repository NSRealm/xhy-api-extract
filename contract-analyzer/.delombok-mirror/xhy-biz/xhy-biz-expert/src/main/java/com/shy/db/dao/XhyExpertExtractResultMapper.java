package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyExpertExtract;
import com.shy.db.entity.XhyExpertExtractResult;
import com.shy.db.vo.ExpertExtractResultVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyExpertExtractResultMapper extends CustomerMapper<XhyExpertExtractResult> {

    List<XhyExpertExtract> statPassNum(@Param("shId") Integer shId, @Param("extractIdList") List<Integer> extractIdList);

    List<ExpertExtractResultVo> resultList(@Param("shId") Integer shId, @Param("status") Integer status, @Param("extractId") Integer extractId, @Param("keyword") String keyword);

    List<ExpertExtractResultVo> drawResultList(@Param("shId") Integer shId, @Param("extractId") Integer extractId);

    List<XhyExpertExtractResult> selectAvailableForDraw(@Param("shId") Integer shId, @Param("extractId") Integer extractId, @Param("tagId") Integer tagId);

    int clearAllDrawResults(@Param("shId") Integer shId, @Param("extractId") Integer extractId);
}