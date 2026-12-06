package com.shy.db.dao;

import com.shy.common.bo.ExpertCommentProcessLog;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcessLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyProcessLogMapper extends CustomerMapper<XhyProcessLog> {

    List<XhyProcessLog> findAllHistoryBySubjectId(@Param("shId") Integer shId, @Param("subjectId") Long subjectId);

    List<XhyProcessLog> getDistinctNodes(@Param("processId") Long processId);

    List<XhyProcessLog> findNodeLogs(@Param("shId") Integer shId, @Param("processIds") List<Long> processIds);

    List<XhyProcessLog> findByProcessId(@Param("shId") Integer shId, @Param("processId") Long processId, @Param("userId") Long userId, @Param("nodeType") String nodeType);

    List<XhyProcessLog> findByProcessIds(@Param("shId") Integer shId, @Param("processIds") List<Long> processIds, @Param("userId") Long userId, @Param("nodeType") String nodeType);

}
