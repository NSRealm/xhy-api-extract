package com.shy.db.service;

import com.shy.common.dto.AssignExpertDto;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.vo.DeclareDataVo;
import com.shy.common.vo.ProcessRecordVo;
import com.shy.db.entity.XhyProcess;

import java.math.BigDecimal;
import java.util.List;

/**
 * 流程实例子域：实例的创建、查询、状态变更及与实例相关的只读聚合。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessInstanceService {

    void addProcess(XhyProcess process);

    XhyProcess findProcessById(Long processId);

    void modifyProcess(XhyProcess process);

    List<XhyProcess> findByIds(Integer shId, List<Long> processIds);

    List<Long> findProcessIdsBySubjectIds(Integer shId, Integer processType, List<Long> subjectIds);

    void delete(Long processId);

    void modifyProcessStatus(Long processId, int status);

    List<Long> getProcessIdByNodeId(int shId, Long nodeId);

    List<Long> getProcessIdsByNodeId(Integer shId, Long nodeId, Long parentSubjectId);

    /** 根据 id 获取流程信息及当前节点信息 */
    ProcessBo getProcessWithCurNode(Long processId);

    List<ProcessRecordVo> getCompanyProcessRecords(Integer shId, Long companyId, List<Long> allDecList);

    /** 查询某用户对某个节点类型评审过的所有流程实例对应的 subjectId */
    List<Long> getAuditSubjectIdByNodeType(Integer shId, Integer processTemplateId, String nodeType, Long userId);

    DeclareDataVo fillDeclareData(DeclareDataVo dataVo);

    /** 根据节点 id 获取缴费金额；非缴费节点返回 0 */
    BigDecimal getFeeAmount(Long nodeId);

    ProcessDetail processDetail(Long processId, Long userId);

    void updateProcessOperateUser(AssignExpertDto dto);

    List<ProcessNodeAuditBo> getProcessNodes(Long processId);

    void deleteByParentSubjectId(Integer shId, Long declareId);
}
