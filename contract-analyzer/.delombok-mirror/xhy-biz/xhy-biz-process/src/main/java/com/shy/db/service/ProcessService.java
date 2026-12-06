package com.shy.db.service;

import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProcessDetail;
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
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcess;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.vo.ProcessAuditResultVo;
import com.shy.db.vo.XhyOaApplyVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 流程服务对外门面：稳定 API，供 Controller、Handler、Feign 等调用。
 *
 * <p>实现上由 {@link com.shy.db.service.impl.ProcessServiceImpl} 委托各子域 Service，
 * 但<strong>不继承</strong> {@link ProcessInstanceService} 等子接口，避免 Spring 容器中
 * 同一子接口出现多个 Bean（如 {@code ProcessServiceImpl} 与 {@code ProcessLogServiceImpl}
 * 同时满足 {@link ProcessLogService}）导致注入歧义。
 *
 * @author : zhaoli
 * @since : 2023/9/27
 */
public interface ProcessService {

    void addProcess(XhyProcess process);

    XhyProcess findProcessById(Long processId);

    void addAuditLog(XhyProcessLog processLog);

    void modifyProcess(XhyProcess process);

    Map<Long, ProcessUserBo> getCurOperateUserInfo(Integer shId, List<Long> processIds);

    List<XhyProcess> findByIds(Integer shId, List<Long> processIds);

    List<XhyProcessLog> findByProcessId(Integer shId, Long processId, Long userId);

    Map<Long, List<XhyProcessLog>> findByProcessIds(Integer shId, List<Long> processIds);

    List<XhyProcessLog> findNodeLogByUserIds(Integer shId, Long processId, List<Long> userIds, Long nodeId);

    XhyProcessLog checkUserHasAudit(Integer shId, Long processId, Long userId, Long nodeId);

    Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page , Integer limit, Integer processType, boolean isConsole,
                                  String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile);

    Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page , Integer limit, Integer processType, boolean isConsole,
                                  Integer adminBranch, String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile);

    /** 在当前操作者待办范围内定位消息关联业务；processId 只用于选择已授权候选。 */
    /** 在当前管理员有权处理的 OA 待办中按流程实例定位。 */
    ProcessToDoVo getMessageOaTodo(Integer shId, Long userId, Integer adminBranch, Long processId);

    ProcessAuditResultVo audit(ProcessAuditDto processAuditDto);

    void updateNodeAuditStatus(Integer shId, Long processId, Long nodeId);

    int countMyTodo(Integer shId, Long userId, boolean isConsole);

    int countMyTodo(Integer shId, Long userId, boolean isConsole, Integer adminBranch);

    Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit);

    /**
     * 我的申请（带显示标题搜索）：applySubject 为空等价于不带搜索。
     */
    Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit, String applySubject);

    /**
     * 会员端 OA 申请详情：按登录人校验流程可见性（申请人 / 已办审批人 / 抄送人 / 当前待办人）。
     */
    XhyOaApplyVo getMemberOaApplyDetail(Integer shId, Long applyId, Long userId);

    /**
     * 会员端审批记录：按登录人校验流程可见性。
     */
    List<XhyProcessLog> getMemberProcessLogs(Integer shId, Long processId, Long userId);

    /**
     * 会员端流程节点：按登录人校验流程可见性。
     */
    List<ProcessNodeAuditBo> getMemberProcessNodes(Integer shId, Long processId, Long userId);

    /**
     * 会员端导出审批文件（仅 OA）：按登录人校验流程可见性。
     */
    String exportMemberProcessDoc(Integer shId, Long processId, Long userId);

    /**
     * 管理员手动终止流程（统一入口，替代 stop / finish）。
     */
    void adminTerminate(ProcessAuditDto processAuditDto, Long operatorUserId);

    List<Long> getAuditSubjectIdByNodeType(Integer shId, Integer processTemplateId, String nodeType, Long userId);

    Map<String, Object> getMyDeal(Integer shId, Long userId, Integer page, Integer limit, Integer processType,
                                  String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile);

    XhyProcessLog getLogById(Long processLogId);

    /**
     * 管理端查看流程日志：按当前登录租户校验流程归属。
     */
    XhyProcessLog getLogById(Long processLogId, Integer shId);

    void modifyProcessStatus(Long processId, int status);

    List<Long> getProcessIdByNodeId(int shId, Long nodeId);

    List<ProcessNodeAuditBo> getProcessNodes(Long processId);

    /**
     * 管理端查看流程节点：按当前登录租户校验流程归属。
     */
    List<ProcessNodeAuditBo> getProcessNodes(Long processId, Integer shId);

    void delete(Long processId);

    Map<String, Object> getProcessNodeUsers(Integer shId, Long processId, Long nodeId);

    Long getCurNodeFormId(Integer shId, Long processId);

    void finishExpertSign(FinishExpertSignDto dto);

    String exportProcessNodeLogs(Integer shId, Long processId, Long nodeId, String title);

    void copySend(XhyProcess process, List<Long> ccUserIds);

    Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit);

    /**
     * 抄送给我的（带显示标题搜索）：applySubject 为空等价于不带搜索。
     */
    Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit, String applySubject);

    List<Long> getProcessIdsByNodeId(Integer shId, Long nodeId, Long parentSubjectId);

    XhyProcessLog getLastLog(Long processId);

    void updateLog(XhyProcessLog lastLog);

    List<ProcessRecordVo> getCompanyProcessRecords(Integer shId, Long companyId, List<Long> allDecList);

    void processRollback(Long userId, Long processId);

    /**
     * 管理端回退流程：按当前登录租户校验流程归属。
     */
    void processRollback(Long userId, Long processId, Integer shId);

    ProcessUserBo getCurOperateUserInfo(Integer shId, Long processId);

    DeclareDataVo fillDeclareData(DeclareDataVo dataVo);

    PageResult<ProcessLogVo> getLogsByProcessIds(Integer shId, List<Long> processIds, Integer page, Integer size);

    /**
     * 根据id获取流程信息和当前节点信息
     */
    ProcessBo getProcessWithCurNode(Long processId);

    /**
     * 获取提交记录信息和节点携带的表单信息
     */
    List<ProcessLogBo> getProcessLogWithForm(Integer shId, List<Long> processIds, String nodeType);

    void batchAudit(ProcessBatchAuditDto processAuditDto);

    Integer getBranchAuditLogExist(Integer shId, Long processId, Integer processTemplateId, ProcessNodeTypeEnum branchAudit);

    void batchFinish(ProcessBatchAuditDto processAuditDto, Long userId);

    /**
     * 获取流程拒绝原因
     */
    String getRefuseReasonByProcessId(Integer shId, Long processId);

    String exportProcessLog2Doc(Long processId);

    /**
     * 管理端导出流程日志：按当前登录租户校验流程归属。
     */
    String exportProcessLog2Doc(Long processId, Integer shId);

    /**
     * 根据节点id获取缴费金额 非缴费节点则返回0
     * @return
     */
    BigDecimal getFeeAmount(Long nodeId);

    List<ProcessToDoVo> getMyTodo(XhyAdmin admin);

    ProcessDetail processDetail(Long processId, Long userId);

    void batchAuditCert(List<Long> processIds, Integer auditStatus, String rejectReason, Long userId, Integer shId);

}
