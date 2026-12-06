package com.shy.db.dao;

import com.shy.common.vo.ProcessNodeVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcessNode;
import org.apache.ibatis.annotations.Param;

public interface XhyProcessNodeMapper extends CustomerMapper<XhyProcessNode> {

    XhyProcessNode lockNodeForm(@Param("shId") Integer shId, @Param("nodeId") Long nodeId);

    int updateNodeFormReference(@Param("shId") Integer shId, @Param("nodeId") Long nodeId,
                                @Param("formId") Long formId, @Param("backupFormId") Long backupFormId);

    void clearPassId(@Param("shId") Integer shId, @Param("templateId") Integer templateId, @Param("nodeId") Long nodeId);

    void clearRejectId(@Param("shId") Integer shId, @Param("templateId") Integer templateId, @Param("nodeId") Long nodeId);

    ProcessNodeVo getNodeInfo(@Param("shId") Integer shId, @Param("nodeId") Long nodeId);

    /**
     * 统计引用该操作人的节点数（禅道 #4063：部门删除前的引用检查，经 ProcessNodeRefReadSpi 暴露）。
     */
    int countNodeByOperateUser(@Param("shId") Integer shId, @Param("operateUserType") String operateUserType,
                               @Param("operateUserId") Long operateUserId);
}