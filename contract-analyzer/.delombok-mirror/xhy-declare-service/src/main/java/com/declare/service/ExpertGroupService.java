package com.declare.service;

import com.declare.entity.bo.DeclareExpertSearchBo;
import com.declare.entity.bo.XhyProjectExpertGroupBo;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.entity.bo.XhyProjectExpertGroupUserBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.DeclareExpertStatDetailDto;
import com.declare.entity.dto.DeclareExpertStatDto;
import com.declare.entity.dto.ExpertScoreExportDto;
import com.declare.entity.dto.ExpertSignVoteLaunchDto;
import com.declare.entity.dto.ExpertStatExportDto;
import com.declare.entity.vo.ExpertSignVotePageVo;
import com.declare.entity.vo.ProcessNodeBoWithSubmission;
import com.declare.entity.vo.ProjectExpertGroupData;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.bo.UserBo;
import com.shy.common.dto.*;
import com.shy.common.process.dto.FinishExpertSignDto;

import java.util.List;
import java.util.Map;

/**
 * @author lxl
 * @Description
 * @createTime 2025年09月22日 12:00:00
 */
public interface ExpertGroupService {

    /**
     * 专家组列表
     * @param shId
     * @param declareId
     * @param groupId
     * @param recordIds 勾选的申报记录id 用于判断是否评审专家和申报记录处于同一单位
     * @return
     */
    List<XhyProjectExpertGroupBo> getExpertGroups(Integer shId, Long declareId, Long groupId, List<Long> recordIds);

    void addGroup(Integer shId, Long declarationId, String groupName);

    void addExpert(XhyProjectExpertGroupUserBo groupUserBo);

    void markLeader(Integer shId, Long id, Boolean isLeader);

    void removeExpert(Integer shId, Long id);

    void updateGroupName(Integer shId, Long groupId, String groupName);

    void deleteGroup(Integer shId, Long groupId);

    void deleteGroupRecord(Long recordId);

    Boolean getIsLeader(Integer shId, Long userId);

    void assignRoundGroup(AssignExpertDto dto);

    ProjectExpertGroupData getAssignData(Integer shId, Long userId);

    /**
     * 获取专家组的申报记录信息 根据登录用户校验权限
     * @return
     */
    XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecordsWithValid(Integer shId, Long userId,
                                                                      Long declareId, Long nodeId, Long groupId,
                                                                      Integer page, Integer size,
                                                                      String sortField, String sortType,
                                                                      Long projectTypeId, String keyword,
                                                                      Boolean isAssign, String expertName,
                                                                      Long resultTypeId);

    /**
     * 获取专家组的申报记录信息
     * @return
     */
    XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecords(Integer shId, Long declareId, Long nodeId, Long groupId,
                                                             Integer page, Integer size,
                                                             String sortField, String sortType,
                                                             Long projectTypeId, String keyword, Long resultTypeId);

    /**
     * 根据申报记录id 获取关联的工作组信息
     */
    Map<Long, XhyProjectExpertGroupRecordBo> getExpertGroupByRecordIds(Integer shId, List<Long> recordIds);

    /**
     * 获取组内专家
     * @param shId
     * @param userId
     * @param declareId
     * @param recordIds 申报记录id 用于判断是否评审专家和申报记录处于同一单位
     * @return
     */
    List<UserBo> getGroupExperts(Integer shId, Long userId, Long declareId, Long groupId, List<Long> recordIds);

    List<XhyProjectExpertGroupBo> listMyGroups(Integer shId, Long userId, Long declareId);

    /**
     * 分配工作组
     * @param assignExpertGroupDto 分配工作组参数
     * @param isSendMsg 是否发送消息通知给组长
     */
    void assignExpertGroup(AssignExpertGroupDto assignExpertGroupDto, Boolean isSendMsg);

    void finishExpertComment(Integer shId, List<Long> processIds, Long nodeId, Long optUser);

    void finishExpertSign(FinishExpertSignDto dto);

    /**
     * 批量结束专家会审（通过/淘汰）
     */
    void batchFinishExpertSign(Integer shId, List<Long> processIds, Long nodeId, Long userId, Integer auditStatus);

    List<ProcessNodeBoWithSubmission> commentResult(Integer shId, Long roundId, Long nodeId);

    void allocateDefaultGroup(Integer shId, Long processId);

    XhyProjectExpertGroupBo getExpertGroupByProcessId(Integer shId, Long processId);

    Map<Long, XhyProjectExpertGroupBo> getExpertGroupByProcessIds(Integer shId, List<Long> processIds);

    /**
     * 专家评审工作汇总
     * @return
     */
    XhyPage<DeclareExpertStatDto> expertStat(Integer shId, Long declareId, Long groupId, Integer page, Integer size);

    /**
     * 专家评审工作汇总 专家详情
     * @return
     */
    DeclareExpertStatDetailDto expertStatDetail(Integer shId, Long declareId, Long userId);

    /**
     * 判断某一项目申报是否分配了工作组（用于区分不使用工作组的情况）
     * @return
     */
    Boolean isAssignedGroup(Integer shId, Long declareId);

    /**
     * 专家评审工作汇总导出
     * @return
     */
    String expertStatExport(ExpertStatExportDto exportDto, Long taskId);

    /**
     * 专家评分列表导出（按工作组、申报类型、关键字等筛选项）
     */
    String expertScoreExport(ExpertScoreExportDto exportDto, Long taskId);

    List<ProcessGroupDto> existExpertTeams(Integer shId, Long expertGroupId);

    void saveTeam(ProcessGroupDto processGroupDto);

    /**
     * 删除评审小组（仅超管；已分配使用则拒绝）
     */
    void delTeam(Integer shId, Long groupId, XhyPrincipal principal);

    /**
     * 专家库列表，增强原接口，标识出已分配的专家
     */
    Map<String, Object> expertList(DeclareExpertSearchBo expertSearchBo, Long userId);

    XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecordsForAssign(Integer shId, Long declareId, Long nodeId, Long groupId, Boolean isAssign, Integer page, Integer size, Long projectTypeId, String keyword, String expertName);

    XhyPage<XhyProjectExpertGroupRecordBo> getDeclareRecordsForAssignWithValid(Integer shId, Long declareId, Long userId, Long nodeId, Long groupId, Integer page, Integer size, Long projectTypeId, String keyword, String expertName, Boolean isAssign);

    ExpertReviewOpenRoundResult openRound(ExpertReviewOpenRoundRequest request);

    /**
     * 自动随机分配专家
     */
    List<UserBo> randomAssignExperts(Integer shId, Long groupId, Long nodeId, Long declareId, Integer count, List<Long> excludeUserIds);

    /**
     * 专家会审投票评选 - 分页列表（含投票统计）
     */
    ExpertSignVotePageVo expertSignVotePage(Integer shId, Long declareId, Long nodeId, Long groupId,
                                           Integer page, Integer size);

    /**
     * 专家会审投票评选 - 发起表决（投票人自动取专家组全体专家）
     */
    void expertSignVoteLaunch(ExpertSignVoteLaunchDto dto);

    /**
     * 专家会审投票评选 - 导出评审结果（生成Excel上传COS，返回COS URL）
     */
    String expertSignVoteExport(Integer shId, Long declareId, Long nodeId, Long groupId);

    void endReviewShelve(Integer shId, Long roundId, Long resultTypeId);
}
