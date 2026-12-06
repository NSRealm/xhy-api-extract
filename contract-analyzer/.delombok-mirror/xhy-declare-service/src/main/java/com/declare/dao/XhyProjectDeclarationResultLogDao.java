package com.declare.dao;

import com.declare.entity.bo.XhyProjectDeclarationResultLogBo;
import com.declare.entity.common.XhyBaseDao;
import com.declare.entity.po.XhyProjectDeclarationResultLog;

import java.util.List;

/**
 * 评审结果记录 Dao
 */
public interface XhyProjectDeclarationResultLogDao extends XhyBaseDao<XhyProjectDeclarationResultLog, XhyProjectDeclarationResultLogBo> {

    /**
     * 根据申报记录和节点查询
     */
    List<XhyProjectDeclarationResultLogBo> getResultLogs(List<Long> recordIds, Long nodeId);


    /**
     * 设置评审结果
     * @param recordIds 申报记录id
     * @param typeId 审批结果类型id
     * @param nodeId 关联的节点id 为空则设置全局结果
     * @return
     */
    boolean setDeclareResult(List<Long> recordIds, Long typeId, Long nodeId);

}

