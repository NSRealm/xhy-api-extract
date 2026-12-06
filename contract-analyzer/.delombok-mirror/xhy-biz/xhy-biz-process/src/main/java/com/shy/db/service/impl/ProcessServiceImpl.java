package com.shy.db.service.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProcessDetail;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.process.ProcessBo;
import com.shy.common.process.ProcessLogBo;
import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.process.ProcessUserBo;
import com.shy.common.process.dto.FinishExpertSignDto;
import com.shy.common.process.dto.ProcessAuditDto;
import com.shy.common.process.dto.ProcessBatchAuditDto;
import com.shy.common.process.dto.StartProcessRequest;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.vo.DeclareDataVo;
import com.shy.common.vo.ProcessAuditStatVo;
import com.shy.common.vo.ProcessLogVo;
import com.shy.common.vo.ProcessRecordVo;
import com.shy.db.dao.XhyProcessMapper;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.process.pipeline.ProcessApplicationService;
import com.shy.db.service.*;
import com.shy.db.vo.ProcessAuditResultVo;
import com.shy.db.vo.XhyOaApplyVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * {@link ProcessService} 门面实现：仅实现 {@link ProcessService}，委托各子域 Service。
 * 不 implements 子接口，避免与子 Service Impl 在 Spring 容器中重复注册同一类型。
 *
 * @author : zhaoli
 * @since : 2023/9/27
 */
@Service
public class ProcessServiceImpl implements ProcessService {

    @Resource
    private ProcessInstanceService processInstanceService;
    @Resource
    private ProcessLogService processLogService;
    @Resource
    private ProcessNodeUserService processNodeUserService;
    @Resource
    private ProcessOperateUserService processOperateUserService;
    @Resource
    private ProcessTodoService processTodoService;
    @Resource
    private ProcessAuditService processAuditService;
    @Resource
    private ProcessExpertService processExpertService;
    @Resource
    private ProcessApplicationService processApplicationService;
    @Resource
    private XhyProcessMapper processMapper;

    @Override
    public void addProcess(XhyProcess process) {
        processInstanceService.addProcess(process);
    }

    @Override
    public XhyProcess findProcessById(Long processId) {
        return processInstanceService.findProcessById(processId);
    }

    @Override
    public void modifyProcess(XhyProcess process) {
        processInstanceService.modifyProcess(process);
    }

    @Override
    public List<XhyProcess> findByIds(Integer shId, List<Long> processIds) {
        return processInstanceService.findByIds(shId, processIds);
    }

    @Override
    public void delete(Long processId) {
        processInstanceService.delete(processId);
    }

    @Override
    public void modifyProcessStatus(Long processId, int status) {
        processInstanceService.modifyProcessStatus(processId, status);
    }

    @Override
    public List<Long> getProcessIdByNodeId(int shId, Long nodeId) {
        return processInstanceService.getProcessIdByNodeId(shId, nodeId);
    }

    @Override
    public List<Long> getProcessIdsByNodeId(Integer shId, Long nodeId, Long parentSubjectId) {
        return processInstanceService.getProcessIdsByNodeId(shId, nodeId, parentSubjectId);
    }

    @Override
    public ProcessBo getProcessWithCurNode(Long processId) {
        return processInstanceService.getProcessWithCurNode(processId);
    }

    @Override
    public List<ProcessRecordVo> getCompanyProcessRecords(Integer shId, Long companyId, List<Long> allDecList) {
        return processInstanceService.getCompanyProcessRecords(shId, companyId, allDecList);
    }

    @Override
    public List<Long> getAuditSubjectIdByNodeType(Integer shId, Integer processTemplateId, String nodeType, Long userId) {
        return processInstanceService.getAuditSubjectIdByNodeType(shId, processTemplateId, nodeType, userId);
    }

    @Override
    public DeclareDataVo fillDeclareData(DeclareDataVo dataVo) {
        return processInstanceService.fillDeclareData(dataVo);
    }

    @Override
    public BigDecimal getFeeAmount(Long nodeId) {
        return processInstanceService.getFeeAmount(nodeId);
    }

    @Override
    public ProcessDetail processDetail(Long processId, Long userId) {
        return processInstanceService.processDetail(processId, userId);
    }

    @Override
    public void batchAuditCert(List<Long> processIds, Integer auditStatus, String rejectReason, Long userId, Integer shId) {
        processAuditService.batchAuditCert(processIds, auditStatus, rejectReason, userId, shId);
    }

    @Override
    public void addAuditLog(XhyProcessLog processLog) {
        processLogService.addAuditLog(processLog);
    }

    @Override
    public List<XhyProcessLog> findByProcessId(Integer shId, Long processId, Long userId) {
        return processLogService.findByProcessId(shId, processId, userId);
    }

    @Override
    public Map<Long, List<XhyProcessLog>> findByProcessIds(Integer shId, List<Long> processIds) {
        return processLogService.findByProcessIds(shId, processIds);
    }


    @Override
    public List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId) {
        return processLogService.findNodeLogByUserIds(shId, processId, userIds, nodeId);
    }

    @Override
    public XhyProcessLog checkUserHasAudit(Integer shId, Long processId, Long userId, Long nodeId) {
        return processLogService.checkUserHasAudit(shId, processId, userId, nodeId);
    }

    @Override
    public XhyProcessLog getLogById(Long processLogId) {
        return processLogService.getLogById(processLogId);
    }

    @Override
    public XhyProcessLog getLogById(Long processLogId, Integer shId) {
        // 日志本身只有 id，先查日志再按日志所属流程校验租户归属
        XhyProcessLog processLog = processLogService.getLogById(processLogId);
        if (processLog == null) {
            throw new ValidateException("流程日志不存在！");
        }
        requireProcess(processLog.getProcessId(), shId);
        return processLog;
    }

    @Override
    public XhyProcessLog getLastLog(Long processId) {
        return processLogService.getLastLog(processId);
    }

    @Override
    public void updateLog(XhyProcessLog lastLog) {
        processLogService.updateLog(lastLog);
    }

    @Override
    public void updateNodeAuditStatus(Integer shId, Long processId, Long nodeId) {
        processLogService.updateNodeAuditStatus(shId, processId, nodeId);
    }

    @Override
    public PageResult<ProcessLogVo> getLogsByProcessIds(Integer shId, List<Long> processIds, Integer page, Integer size) {
        return processLogService.getLogsByProcessIds(shId, processIds, page, size);
    }

    @Override
    public List<ProcessLogBo> getProcessLogWithForm(Integer shId, List<Long> processIds, String nodeType) {
        return processLogService.getProcessLogWithForm(shId, processIds, nodeType);
    }

    @Override
    public String getRefuseReasonByProcessId(Integer shId, Long processId) {
        return processLogService.getRefuseReasonByProcessId(shId, processId);
    }

    @Override
    public String exportProcessLog2Doc(Long processId) {
        return processLogService.exportProcessLog2Doc(processId);
    }

    @Override
    public String exportProcessLog2Doc(Long processId, Integer shId) {
        requireProcess(processId, shId);
        return processLogService.exportProcessLog2Doc(processId);
    }

    @Override
    public Integer getBranchAuditLogExist(Integer shId, Long processId, Integer processTemplateId, ProcessNodeTypeEnum processNodeTypeEnum) {
        return processLogService.getBranchAuditLogExist(shId, processId, processTemplateId, processNodeTypeEnum);
    }

    @Override
    public Map<String, Object> getProcessNodeUsers(Integer shId, Long processId, Long nodeId) {
        return processNodeUserService.getProcessNodeUsers(shId, processId, nodeId);
    }

    @Override
    public Long getCurNodeFormId(Integer shId, Long processId) {
        return processNodeUserService.getCurNodeFormId(shId, processId);
    }

    @Override
    public List<ProcessNodeAuditBo> getProcessNodes(Long processId) {
        return processInstanceService.getProcessNodes(processId);
    }

    @Override
    public List<ProcessNodeAuditBo> getProcessNodes(Long processId, Integer shId) {
        requireProcess(processId, shId);
        return processInstanceService.getProcessNodes(processId);
    }

    @Override
    public ProcessUserBo getCurOperateUserInfo(Integer shId, Long processId) {
        return processOperateUserService.getCurOperateUserInfo(shId, processId);
    }

    @Override
    public Map<Long, ProcessUserBo> getCurOperateUserInfo(Integer shId, List<Long> processIds) {
        return processOperateUserService.getCurOperateUserInfo(shId, processIds);
    }

    @Override
    public void copySend(XhyProcess process, List<Long> ccUserIds) {
        processOperateUserService.copySend(process, ccUserIds);
    }

    @Override
    public Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
                                         String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
        return processTodoService.getMyTodo(shId, userId, page, limit, processType, isConsole,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile);
    }

    @Override
    public Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
                                         Integer adminBranch, String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
        return processTodoService.getMyTodo(shId, userId, page, limit, processType, isConsole, adminBranch,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile);
    }

    @Override
    public List<ProcessToDoVo> getMyTodo(XhyAdmin admin) {
        return processTodoService.getMyTodo(admin);
    }

    @Override
    public ProcessToDoVo getMessageOaTodo(Integer shId, Long userId, Integer adminBranch, Long processId) {
        return processTodoService.getMessageOaTodo(shId, userId, adminBranch, processId);
    }

    @Override
    public Map<String, Object> getMyDeal(Integer shId, Long userId, Integer page, Integer limit, Integer processType,
                                         String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile) {
        return processTodoService.getMyDeal(shId, userId, page, limit, processType,
                applyUserCompany, applySubject, remark, applyUserName, applyUserMobile);
    }

    @Override
    public Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit) {
        return processTodoService.getMyApply(shId, userId, page, limit);
    }

    @Override
    public Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit, String applySubject) {
        return processTodoService.getMyApply(shId, userId, page, limit, applySubject);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public XhyOaApplyVo getMemberOaApplyDetail(Integer shId, Long applyId, Long userId) {
        return processTodoService.getMemberOaApplyDetail(shId, applyId, userId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<XhyProcessLog> getMemberProcessLogs(Integer shId, Long processId, Long userId) {
        return processTodoService.getMemberProcessLogs(shId, processId, userId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<ProcessNodeAuditBo> getMemberProcessNodes(Integer shId, Long processId, Long userId) {
        return processTodoService.getMemberProcessNodes(shId, processId, userId);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public String exportMemberProcessDoc(Integer shId, Long processId, Long userId) {
        return processTodoService.exportMemberProcessDoc(shId, processId, userId);
    }

    @Override
    public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit) {
        return processTodoService.getMyCc(shId, userId, page, limit);
    }

    @Override
    public Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit, String applySubject) {
        return processTodoService.getMyCc(shId, userId, page, limit, applySubject);
    }

    @Override
    public int countMyTodo(Integer shId, Long userId, boolean isConsole) {
        return processTodoService.countMyTodo(shId, userId, isConsole);
    }

    @Override
    public int countMyTodo(Integer shId, Long userId, boolean isConsole, Integer adminBranch) {
        return processTodoService.countMyTodo(shId, userId, isConsole, adminBranch);
    }

    @Override
    public ProcessAuditResultVo audit(ProcessAuditDto auditDto) {
        return processAuditService.audit(auditDto);
    }

    @Override
    public void adminTerminate(ProcessAuditDto dto, Long operatorUserId) {
        processAuditService.adminTerminate(dto, operatorUserId);
    }

    @Override
    public void batchAudit(ProcessBatchAuditDto processAuditDto) {
        processAuditService.batchAudit(processAuditDto);
    }

    @Override
    public void batchFinish(ProcessBatchAuditDto processAuditDto, Long userId) {
        processAuditService.batchFinish(processAuditDto, userId);
    }


    @Override
    public void processRollback(Long userId, Long processId) {
        processAuditService.processRollback(userId, processId);
    }

    @Override
    public void processRollback(Long userId, Long processId, Integer shId) {
        requireProcess(processId, shId);
        processAuditService.processRollback(userId, processId);
    }


    @Override
    public void finishExpertSign(FinishExpertSignDto dto) {
        processAuditService.finishExpertSign(dto);
    }

    @Override
    public String exportProcessNodeLogs(Integer shId, Long processId, Long nodeId, String title) {
        return processExpertService.exportProcessNodeLogs(shId, processId, nodeId, title);
    }

    /**
     * 管理端按 id 操作流程前统一校验流程属于当前登录租户。
     */
    private XhyProcess requireProcess(Long processId, Integer shId) {
        if (processId == null) {
            throw new ValidateException("流程不存在！");
        }
        XhyProcess process = shId == null
                ? processMapper.selectByPrimaryKey(processId)
                : processMapper.selectByPrimaryKeyWithTenant(processId, shId);
        if (process == null) {
            throw new ValidateException("流程不存在！");
        }
        return process;
    }
}
