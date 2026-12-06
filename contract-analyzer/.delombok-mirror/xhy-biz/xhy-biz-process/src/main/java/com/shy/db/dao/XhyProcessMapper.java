package com.shy.db.dao;

import com.shy.common.bo.ExpertCommentProcessLog;
import com.shy.common.process.vo.ProcessToDoVo;
import com.shy.common.vo.*;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyProcess;
import com.shy.db.spi.offer.OfferBranchJobBo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyProcessMapper extends CustomerMapper<XhyProcess> {

    int countByOperateUser(@Param("shId") Integer shId, @Param("operateUsers") List<Long> operateUsers,
                           @Param("adminBranch") Integer adminBranch, @Param("isConsole") boolean isConsole,
                           @Param("userId") Long userId,
                           @Param("offerBranchJobPairs") List<OfferBranchJobBo> offerBranchJobPairs);

    List<ProcessToDoVo> findByOperateUser(@Param("shId") Integer shId, @Param("operateUsers") List<Long> operateUsers,
                                          @Param("adminBranch") Integer adminBranch, @Param("processType") Integer processType,
                                          @Param("isConsole") boolean isConsole, @Param("userId") Long userId,
                                          @Param("applyUserCompany") String applyUserCompany,
                                          @Param("remark") String remark,
                                          @Param("applyUserName") String applyUserName,
                                          @Param("applyUserMobile") String applyUserMobile, @Param("processIds") List<Long> processIds,
                                          @Param("offerBranchJobPairs") List<OfferBranchJobBo> offerBranchJobPairs);

    List<Long> getAuditSubjectIdByNodeType(@Param("shId") Integer shId, @Param("processTemplateId") Integer processTemplateId, @Param("nodeType") String nodeType, @Param("userId") Long userId);

    List<ProcessToDoVo> getMyApply(@Param("shId") Integer shId, @Param("userId") Long userId,
                                   @Param("processIds") List<Long> processIds);

    List<ProcessToDoVo> getMyDeal(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("groupIds") List<Long> groupIds,
                                  @Param("processType") Integer processType,
                                  @Param("applyUserCompany") String applyUserCompany, @Param("remark") String remark,
                                  @Param("applyUserName") String applyUserName, @Param("applyUserMobile") String applyUserMobile,
                                  @Param("processIds") List<Long> processIds, @Param("isAdmin") boolean isAdmin);

    List<UserVo> getProcessNodeUsers(@Param("shId") Integer shId, @Param("processId") Long processId, @Param("nodeId") Long nodeId);

    List<UserVo> getProcessGroupUsers(@Param("shId") Integer shId, @Param("processId") Long processId, @Param("nodeId") Long nodeId, @Param("opUserType") String opUserType);

    ProcessNodeVo getProcessNodeInfo(@Param("shId") Integer shId, @Param("processId") Long processId, @Param("nodeId") Long nodeId);

    List<ProcessToDoVo> getMyCc(@Param("shId") Integer shId, @Param("userId") Long userId,
                                @Param("processIds") List<Long> processIds);

    /* ====== 会员端搜索候选与判权（任务 4162）：只读 id / processType / subjectId，供显示标题过滤 ====== */

    /** 待办候选：与 findByOperateUser 在 isConsole=false 时的可见集一致，最多读 2001 条。 */
    List<ProcessToDoVo> findMemberTodoCandidates(@Param("shId") Integer shId,
                                                 @Param("operateUsers") List<Long> operateUsers,
                                                 @Param("adminBranch") Integer adminBranch,
                                                 @Param("userId") Long userId,
                                                 @Param("offerBranchJobPairs") List<OfferBranchJobBo> offerBranchJobPairs);

    /** 已办候选：与 getMyDeal 在 groupIds=null 时的可见集一致，按流程去重。 */
    List<ProcessToDoVo> findMemberDealCandidates(@Param("shId") Integer shId, @Param("userId") Long userId,
                                                 @Param("isAdmin") boolean isAdmin);

    /** 申请候选：与 getMyApply 一致。 */
    List<ProcessToDoVo> findMemberApplyCandidates(@Param("shId") Integer shId, @Param("userId") Long userId);

    /** 抄送候选：与 getMyCc 一致。 */
    List<ProcessToDoVo> findMemberCcCandidates(@Param("shId") Integer shId, @Param("userId") Long userId);

    /** 判权：该流程是否当前用户的待办（与待办列表同一口径，只判断是否存在）。 */
    int existsMemberTodo(@Param("shId") Integer shId, @Param("processId") Long processId,
                         @Param("operateUsers") List<Long> operateUsers,
                         @Param("adminBranch") Integer adminBranch,
                         @Param("userId") Long userId,
                         @Param("offerBranchJobPairs") List<OfferBranchJobBo> offerBranchJobPairs);

    /** 判权：该流程是否抄送给当前用户。 */
    int existsProcessCc(@Param("shId") Integer shId, @Param("processId") Long processId,
                        @Param("userId") Long userId);

    List<ProcessRecordVo> getCompanyProcessRecords(@Param("shId") Integer shId, @Param("companyId") Long companyId, @Param("parentSubjectIds") List<Long> parentSubjectIds);

    ExpertCommentProcessLog getUserLastExpertComment(@Param("shId") Integer shId, @Param("userId") Long userId, @Param("processId") Long processId);

    List<ExpertCommentProcessLog> getProcessLastExpertCommentLogs(@Param("shId") Integer shId, @Param("processId") Long processId, @Param("nodeIds") List<Long> nodeIds);

    DeclareDataVo fillDeclareData(@Param("dataVo") DeclareDataVo dataVo);

    /**
     * 乐观锁更新：仅当 version 匹配时才更新，返回影响行数（0 = 并发冲突）。
     */
    int updateByIdWithVersion(XhyProcess process);
}
