package com.shy.db.service;

import com.shy.common.process.ProcessNodeAuditBo;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.vo.ProcessAuditStatVo;
import com.shy.db.entity.XhyAdmin;
import com.shy.db.entity.XhyProcessLog;
import com.shy.db.vo.XhyOaApplyVo;

import java.util.List;
import java.util.Map;

/**
 * 流程待办查询子域：待办、已办、我的申请、抄送及审核统计。
 *
 * @apiNote 流程域内部实现拆分；对外请使用 {@link ProcessService}，勿直接注入本子接口。
 */
public interface ProcessTodoService {

    Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
                                  String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile);

    Map<String, Object> getMyTodo(Integer shId, Long userId, Integer page, Integer limit, Integer processType, boolean isConsole,
                                  Integer adminBranch, String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile);

    List<ProcessToDoVo> getMyTodo(XhyAdmin admin);

    ProcessToDoVo getMessageOaTodo(Integer shId, Long userId, Integer adminBranch, Long processId);

    Map<String, Object> getMyDeal(Integer shId, Long userId, Integer page, Integer limit, Integer processType,
                                  String applyUserCompany, String applySubject, String remark, String applyUserName, String applyUserMobile);

    Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit);

    /**
     * 我的申请（带显示标题搜索）：applySubject 为空即等价于不带搜索。
     */
    Map<String, Object> getMyApply(Integer shId, Long userId, Integer page, Integer limit, String applySubject);

    Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit);

    /**
     * 抄送给我的（带显示标题搜索）：applySubject 为空即等价于不带搜索。
     */
    Map<String, Object> getMyCc(Integer shId, Long userId, Integer page, Integer limit, String applySubject);

    /**
     * 会员端 OA 申请详情：按登录人校验流程可见性。
     */
    XhyOaApplyVo getMemberOaApplyDetail(Integer shId, Long applyId, Long userId);

    /**
     * 会员端审批记录：按登录人校验流程可见性后返回全量日志。
     */
    List<XhyProcessLog> getMemberProcessLogs(Integer shId, Long processId, Long userId);

    /**
     * 会员端流程节点：按登录人校验流程可见性后返回节点状态。
     */
    List<ProcessNodeAuditBo> getMemberProcessNodes(Integer shId, Long processId, Long userId);

    /**
     * 会员端导出审批文件：仅 OA，按登录人校验流程可见性。
     */
    String exportMemberProcessDoc(Integer shId, Long processId, Long userId);

    int countMyTodo(Integer shId, Long userId, boolean isConsole);

    int countMyTodo(Integer shId, Long userId, boolean isConsole, Integer adminBranch);

}
