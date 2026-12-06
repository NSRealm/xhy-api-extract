package com.shy.db.service;

import com.shy.common.bo.ExpertCommentProcessLog;
import com.shy.common.bo.FormBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.dto.PageResult;
import com.shy.common.vo.ProcessLogVo;
import com.shy.db.entity.XhyProcessLog;

import java.util.List;
import java.util.Map;

/**
 * 流程审批日志子域：日志持久化、查询、导出及节点审核状态维护。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessLogService {

    void addAuditLog(XhyProcessLog processLog);

    void addAuditLogs(List<XhyProcessLog> processLogs);

    List<XhyProcessLog> findByProcessId(Integer shId, Long processId, Long userId);

    Map<Long, List<XhyProcessLog>> findByProcessIds(Integer shId, List<Long> processIds);

    List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId);

    List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId, Integer nodeStatus);

    XhyProcessLog checkUserHasAudit(Integer shId, Long processId, Long userId, Long nodeId);

    XhyProcessLog getLogById(Long processLogId);

    XhyProcessLog getLastLog(Long processId);

    void updateLog(XhyProcessLog lastLog);

    void updateNodeAuditStatus(Integer shId, Long processId, Long nodeId);

    PageResult<ProcessLogVo> getLogsByProcessIds(Integer shId, List<Long> processIds, Integer page, Integer size);

    /** 获取提交记录及节点携带的表单信息 */
    List<ProcessLogBo> getProcessLogWithForm(Integer shId, List<Long> processIds, String nodeType);

    /** 获取流程拒绝原因 */
    String getRefuseReasonByProcessId(Integer shId, Long processId);

    String exportProcessLog2Doc(Long processId);

    Integer getBranchAuditLogExist(Integer shId, Long processId, Integer processTemplateId, ProcessNodeTypeEnum processNodeTypeEnum);

    /** 按流程 id 批量取最新日志（待办列表填充驳回原因等场景） */
    List<XhyProcessLog> listLatestLogsByProcessIds(Integer shId, List<Long> processIds);
}
