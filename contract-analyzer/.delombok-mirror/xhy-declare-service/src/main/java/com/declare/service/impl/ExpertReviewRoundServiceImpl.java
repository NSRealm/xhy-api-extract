package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyExpertReviewRoundDao;
import com.declare.dao.XhyExpertReviewSubmissionDao;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyDeclareVoteRecordRefDao;
import com.declare.dao.XhyProjectNodeVoteDao;
import com.declare.entity.bo.*;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.CategoryScoreFormulaDto;
import com.declare.entity.po.XhyExpertReviewRound;
import com.declare.entity.po.XhyExpertReviewSubmission;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.po.XhyProjectExpertCategoryScoreRecord;
import com.declare.entity.po.XhyProjectProcessForm;
import com.declare.entity.po.XhyDeclareElectionSubjectRef;
import com.declare.entity.po.XhyProjectNodeVote;
import com.declare.mapper.XhyDeclareElectionSubjectRefMapper;
import com.declare.service.ExpertReviewRoundService;
import com.declare.service.ProjectExpertScoreCategoryService;
import com.declare.service.ProjectTypeService;
import com.declare.service.ProjectResultTypeService;
import com.shy.common.bo.UserBo;
import com.shy.common.client.ApiClient;
import com.shy.common.client.MessagePushClient;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.UserClient;
import com.shy.common.dto.*;
import com.shy.common.enums.ExpertReviewRoundStatus;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.exception.BizException;
import com.shy.common.process.ProcessNodeBo;
import com.shy.common.process.dto.ProcessIdsQueryDto;
import com.shy.common.process.enums.ProcessNodeTypeEnum;
import com.shy.common.util.EmptyItemCorrectFormulaUtil;
import com.shy.common.util.ProcessNodeUtils;
import com.shy.common.util.SequenceUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ExpertReviewRoundServiceImpl implements ExpertReviewRoundService {

    @Resource
    private XhyExpertReviewRoundDao reviewRoundDao;
    @Resource
    private XhyExpertReviewSubmissionDao submissionDao;
    @Resource
    private XhyProjectDeclarationDao declarationDao;
    @Resource
    private XhyProjectDeclareRecordDao recordDao;
    @Resource
    private ProcessClient processClient;
    @Resource
    private ProjectTypeService projectTypeService;
    @Resource
    private ApiClient apiClient;
    @Resource
    private MessagePushClient messagePushClient;
    @Resource
    private UserClient userClient;
    @Resource
    private ProjectExpertScoreCategoryService projectExpertScoreCategoryService;
    @Resource
    private ProjectResultTypeService projectResultTypeService;
    @Resource
    private XhyDeclareVoteRecordRefDao declareVoteRecordRefDao;
    @Resource
    private XhyDeclareElectionSubjectRefMapper electionSubjectRefMapper;
    @Resource
    private XhyProjectNodeVoteDao nodeVoteDao;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ExpertReviewOpenRoundResult openRound(ExpertReviewOpenRoundRequest request) {
        validateOpenRequest(request);
        XhyExpertReviewRound existing = getExpertReviewRoundByProcessIdAndNodeId(request.getShId(), request.getProcessId(), request.getNodeId());
        //判断是否启用了类型表单
        XhyProjectDeclareRecordBo recordBo = recordDao.findById(request.getRecordId());
        //如果提交之后启动流程直接到了专家节点，由于事务不可见，这里record查不到，先跳过
        Long formId = projectTypeService.getFormId(request.getShId(), recordBo.getDeclarationId(), request.getNodeId(), recordBo.getProjectTypeId(), true);
        if (formId != null) {
            request.setFormId(formId);
        }

        //进入会审节点需要记录上一轮专家评审的汇总得分
        BigDecimal lastCommentScore = BigDecimal.ZERO;
        if (request.getNodeType().equals(ProcessNodeTypeEnum.EXPERT_SIGN.getCode())) {
            XhyProjectDeclarationBo declarationBo = declarationDao.findById(request.getDecId());
            XhyExpertReviewRoundBo lastCommentRound = getLastCommentRound(request.getShId(), request.getNodeId(), request.getRecordId(), declarationBo.getProcessTemplateId());
            lastCommentScore = lastCommentRound == null ? BigDecimal.ZERO : lastCommentRound.getSummaryScore();
        }

        ExpertReviewOpenRoundResult result = new ExpertReviewOpenRoundResult();
        Date now = new Date();
        if (existing != null) {
            assertShId(existing, request.getShId());
            if (existing.getStatus() == ExpertReviewRoundStatus.CANCELLED) {
                throw new BizException("评审轮次已取消");
            }
            if (isTerminalRoundStatus(existing.getStatus())) {
                archiveRoundAndSubmissions(existing);
                XhyExpertReviewRound round = buildOpenRound(request, now, existing, lastCommentScore);
                reviewRoundDao.save(round);
                result.setRoundId(round.getId());
                result.setInserted(true);
                result.setGroupId(round.getGroupId());
                return result;
            }
            XhyExpertReviewRound update = new XhyExpertReviewRound();
            update.setId(existing.getId());
            update.setStatus(ExpertReviewRoundStatus.OPEN);
            if (existing.getStatus() == ExpertReviewRoundStatus.ASSIGNED) {
                update.setOpenedAt(now);
            }
            update.setSummaryScore(lastCommentScore);
            reviewRoundDao.updateById(update);

            result.setRoundId(existing.getId());
            result.setInserted(false);
            result.setGroupId(existing.getGroupId());
            return result;
        }

        XhyExpertReviewRound round = buildOpenRound(request, now, null, lastCommentScore);
        reviewRoundDao.save(round);
        result.setRoundId(round.getId());
        result.setInserted(true);
        result.setGroupId(round.getGroupId());
        return result;
    }

    /**
     * 已结束的轮次：软删旧轮次及专家提交，再开启新一轮评审。
     */
    private void archiveRoundAndSubmissions(XhyExpertReviewRound round) {
        List<XhyExpertReviewSubmissionBo> submissions = submissionDao.getActiveSubmissionsByRoundIds(
                round.getShId(), Collections.singletonList(round.getId()));
        if (CollUtil.isNotEmpty(submissions)) {
            submissionDao.batchDelete(new ArrayList<>(submissions));
        }
        XhyExpertReviewRoundBo roundBo = new XhyExpertReviewRoundBo();
        roundBo.setId(round.getId());
        reviewRoundDao.batchDelete(Collections.singletonList(roundBo));
    }

    private static boolean isTerminalRoundStatus(Integer status) {
        return status != null && (status == ExpertReviewRoundStatus.CLOSED
                || status == ExpertReviewRoundStatus.CANCELLED);
    }

    private XhyExpertReviewRound buildOpenRound(ExpertReviewOpenRoundRequest request, Date now,
                                                XhyExpertReviewRound predecessor, BigDecimal lastCommentScore) {
        XhyExpertReviewRound round = new XhyExpertReviewRound();
        round.setId(SequenceUtils.getLongSequence());
        round.setShId(request.getShId());
        round.setRecordId(request.getRecordId());
        round.setProcessId(request.getProcessId());
        round.setNodeId(request.getNodeId());
        round.setNodeType(request.getNodeType());
        round.setSummaryScore(lastCommentScore);
        round.setDeclareId(request.getDecId());
        round.setGroupId(request.getGroupId());
        round.setFormId(request.getFormId());
        if (predecessor != null) {
            round.setGroupId(predecessor.getGroupId());
            if (predecessor.getFormId() != null) {
                round.setFormId(predecessor.getFormId());
            }
            round.setAssignedAt(predecessor.getAssignedAt() != null ? predecessor.getAssignedAt() : now);
        } else {
            round.setAssignedAt(request.getAssignedAt() != null ? request.getAssignedAt() : now);
        }
        round.setStatus(ExpertReviewRoundStatus.OPEN);
        round.setOpenedAt(now);
        round.setCreateTime(now);
        round.setUpdateTime(now);
        round.setDeleted(false);
        return round;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void closeRound(ExpertReviewCloseRoundRequest request) {
        if (request == null || request.getShId() == null
                || request.getProcessId() == null || request.getNodeId() == null) {
            throw new BizException("shId/processId/nodeId 不能为空");
        }
        XhyExpertReviewRound round = requireRound(request.getShId(), request.getProcessId(), request.getNodeId());
        assertShId(round, request.getShId());
        if (round.getStatus() == ExpertReviewRoundStatus.CLOSED) {
            return;
        }
        if (round.getStatus() == ExpertReviewRoundStatus.CANCELLED) {
            throw new BizException("评审轮次已取消");
        }
        Date now = new Date();
        XhyExpertReviewRound update = new XhyExpertReviewRound();
        update.setId(round.getId());
        update.setStatus(ExpertReviewRoundStatus.CLOSED);
        update.setClosedAt(now);
        update.setClosedBy(request.getClosedBy());
        update.setCloseRemark(request.getCloseRemark());
        update.setResultTypeId(request.getResultTypeId());
        update.setResultLabel(request.getResultLabel());
        update.setUpdateTime(now);
        reviewRoundDao.updateById(update);
        if (request.getResultTypeId() != null) {
            markResultModifiedForRound(request.getShId(), round);
        }

        if (ProcessNodeTypeEnum.isExpertNode(round.getNodeType()) && round.getSummaryScore() == null) {
            recalcSummaryScore(request.getShId(), round.getId());
        }
        if (request.getResultTypeId() != null) {
            XhyProjectDeclareRecord record = new XhyProjectDeclareRecordBo();
            record.setId(round.getRecordId());
            record.setResultTypeId(request.getResultTypeId());
            recordDao.updateById(record);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal recalcSummaryScore(Integer shId, Long roundId) {
        XhyExpertReviewRound round = getById(shId, roundId);
        if (!ProcessNodeTypeEnum.isExpertNode(round.getNodeType())) {
            return null;
        }
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(round.getDeclareId());
        // 去最高最低分由 SQL 判断，明细不再查回 Java 计算：并发提交时「读-算-写」会互相覆盖成少一个人的均分
        int trimMean = declarationBo != null && Boolean.TRUE.equals(declarationBo.getIsTrimMean()) ? 1 : 0;
        reviewRoundDao.recalcSummaryScore(shId, roundId, trimMean);
        XhyExpertReviewRound updated = reviewRoundDao.findById(roundId);
        return updated == null || updated.getSummaryScore() == null ? BigDecimal.ZERO : updated.getSummaryScore();
    }

    @Override
    public XhyExpertReviewRound getById(Integer shId, Long roundId) {
        XhyExpertReviewRoundBo roundBo = reviewRoundDao.findById(roundId);
        if (!Objects.equals(roundBo.getShId(), shId)) {
            throw new BizException("轮次信息错误");
        }
        return roundBo;
    }

    @Override
    public List<Long> getRecordIdsByGroupIds(Integer shId, List<Long> groupIds) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .in(XhyExpertReviewRound::getGroupId, groupIds);
        return reviewRoundDao.selectList(wrapper).stream()
                .map(XhyExpertReviewRound::getRecordId)
                .collect(Collectors.toList());
    }

    @Override
    public List<XhyExpertReviewRoundBo> getRoundWithSubmissionByProcessIds(Integer shId, List<Long> processIds) {
        List<XhyExpertReviewRoundBo> reviewRounds = getRoundsByProcessIds(shId, processIds);
        fillSubmissions(shId, reviewRounds);
        return reviewRounds;
    }

    private List<XhyExpertReviewRoundBo> getRoundsByProcessIds(Integer shId, List<Long> processIds) {
        if (CollUtil.isEmpty(processIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .in(XhyExpertReviewRound::getProcessId, processIds);
        return reviewRoundDao.selectList(wrapper);
    }

    @Override
    public List<XhyExpertReviewRoundBo> getRoundUserByProcessIds(Integer shId, List<Long> processIds) {
        List<XhyExpertReviewRoundBo> reviewRounds = getRoundsByProcessIds(shId, processIds);
        fillGroupUsers(shId, reviewRounds);
        return sortByNode(shId, reviewRounds);
    }

    @Override
    public List<XhyExpertReviewRoundBo> getByDeclareIdAndGroupIds(Integer shId, Long declareId, List<Long> groupIds) {
        if (CollUtil.isEmpty(groupIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyExpertReviewRound> lambdaQueryWrapper = reviewRoundDao.getLambdaQueryWrapper();
        lambdaQueryWrapper.eq(XhyExpertReviewRound::getShId,shId)
                .eq(XhyExpertReviewRound::getDeclareId,declareId)
                .in(XhyExpertReviewRound::getGroupId,groupIds);
        return reviewRoundDao.selectList(lambdaQueryWrapper);
    }

    @Override
    public Integer getExpertUserTodoNum(Integer shId, Long userId, Integer publishStatus) {
        List<ProcessGroupUserDto> groupUsers = processClient.getGroupByUserIds(shId, Collections.singletonList(userId));
        List<Long> groupIds = groupUsers.stream().map(ProcessGroupUserDto::getGroupId).collect(Collectors.toList());
        if (CollUtil.isEmpty(groupIds)) {
            return 0;
        }
        return reviewRoundDao.getExpertUserTodoNum(shId, groupIds, userId, publishStatus);
    }

    @Override
    public List<XhyExpertReviewRoundBo> getByRecordIds(Integer shId, List<Long> recordIds) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .in(XhyExpertReviewRound::getRecordId, recordIds);
        return reviewRoundDao.selectList(wrapper);
    }

    @Override
    public XhyPage<XhyExpertReviewRoundBo> getExpertUserReviewRound(Integer shId, Long userId, Long declarationId,
                                                                    String auditResult, Integer reviewStatus,
                                                                    Integer pageNum, Integer pageSize, String title,
                                                                    Long workGroupId, String sortField, String sortOrder,
                                                                    Integer history, Integer publishStatus) {
        List<ProcessGroupUserDto> groupUsers = processClient.getGroupByUserIds(shId, Collections.singletonList(userId));
        List<Long> groupIds = groupUsers.stream().map(ProcessGroupUserDto::getGroupId).collect(Collectors.toList());
        if (CollUtil.isEmpty(groupIds)) {
            return new XhyPage<>();
        }
        // 传入的是工作组。专家分配进流程后才在流程组里，轮次 group_id 是流程组 id。
        // 用工作组找出挂着它的流程组（含临时组），再留该专家已进入的那些。
        if (workGroupId != null && declarationId != null) {
            List<Long> linkedGroupIds = processClient.listGroupIdsByExpertGroupId(shId, workGroupId);
            Set<Long> linked = linkedGroupIds == null ? Collections.emptySet() : new HashSet<>(linkedGroupIds);
            groupIds = groupIds.stream().filter(linked::contains).collect(Collectors.toList());
            if (CollUtil.isEmpty(groupIds)) {
                return new XhyPage<>();
            }
        }
        String safeSortField = whitelistSortField(sortField);
        String safeSortOrder = "asc".equalsIgnoreCase(sortOrder) ? "asc" : "desc";
        if (safeSortField == null) {
            safeSortOrder = null;
        }
        XhyPage<XhyExpertReviewRoundBo> page = new XhyPage<>(pageNum, pageSize);
        // history 三态：1=历史记录，0=当前节点（MMS），null=老口径（小程序等非 MMS 调用方，不收窄）
        XhyPage<XhyExpertReviewRoundBo> reviewRound = reviewRoundDao.getExpertUserReviewRound(page, shId, groupIds, declarationId, auditResult, reviewStatus, userId, title, safeSortField, safeSortOrder, history, publishStatus);
        // 卡片数字固定按「当前节点」口径：历史记录页只换列表，不把已评审/待评审的数量换成历史数量；
        // 老口径调用方（history=null）的数字也保持老口径。上下线条件与列表同一个 publishStatus。
        Integer countMode = (history != null && history == 1) ? 0 : history;
        reviewRound.setDoneNum(reviewRoundDao.getExpertUserReviewRoundCount(shId, groupIds, declarationId, auditResult, 1, userId, title, countMode, publishStatus));
        reviewRound.setTodoNum(reviewRoundDao.getExpertUserReviewRoundCount(shId, groupIds, declarationId, auditResult, 0, userId, title, countMode, publishStatus));
        return reviewRound;
    }

    /** 排序字段白名单，不在名单内的按该页默认顺序。 */
    private String whitelistSortField(String sortField) {
        if ("recordNo".equals(sortField) || "createTime".equals(sortField) || "score".equals(sortField)) {
            return sortField;
        }
        return null;
    }

    @Override
    public XhyExpertReviewRoundBo getLastCommentRound(Integer shId, Long nodeId, Long recordId, Integer processTemplateId) {
        //获取流程节点信息
        List<ProcessNodeBo> nodes = processClient.getNodesByTemplateId(shId, processTemplateId, null);
        ProcessNodeBo lastCommentNode = ProcessNodeUtils.getLastCommentNode(nodes, nodeId);
        if (lastCommentNode == null) {
            return null;
        }
        return getByRecordIdAndNodeId(shId, recordId, lastCommentNode.getId());
    }

    @Override
    public XhyExpertReviewRound getExpertReviewRoundByProcessIdAndNodeId(Integer shId, Long processId, Long nodeId) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .eq(XhyExpertReviewRound::getProcessId, processId)
                .eq(XhyExpertReviewRound::getNodeId, nodeId)
                .eq(XhyExpertReviewRound::getDeleted, false);
        return reviewRoundDao.selectLimitOne(wrapper);
    }

    @Override
    public void assignRoundGroup(AssignExpertDto dto, List<XhyProjectDeclareRecordBo> recordBoList) {
        dto.setType(0);
        dto.setTemporary(dto.getGroupId() == null);
        Long groupId = processClient.saveTeam(dto);

        //获取流程节点配置
        ProcessNodeBo node = processClient.getNodeByNodeId(dto.getNodeId());
        //获取项目类型对应的表单
        Long declarationId = recordBoList.get(0).getDeclarationId();
        List<XhyProjectProcessFormBo> processFormBos = projectTypeService.getProcessFormByDeclareIdAndNode(dto.getShId(), declarationId, dto.getNodeId());
        Map<Long, Long> projectTypeFormMap = processFormBos.stream().collect(Collectors.toMap(XhyProjectProcessForm::getProjectType, XhyProjectProcessForm::getFormId));

        Map<Long, XhyProjectDeclareRecordBo> declareRecordBoMap = recordBoList.stream().collect(Collectors.toMap(XhyProjectDeclareRecord::getProcessId, e -> e));
        List<XhyExpertReviewRoundBo> expertReviewRoundBos = getByProcessIdAndNodeId(dto.getShId(), dto.getProcessIds(), dto.getNodeId());
        fillSubmissions(dto.getShId(), expertReviewRoundBos);

        List<Long> existProcessIds = expertReviewRoundBos.stream().map(XhyExpertReviewRoundBo::getProcessId).collect(Collectors.toList());
        expertReviewRoundBos.forEach(e -> {
            e.setGroupId(groupId);
        });
        if (!expertReviewRoundBos.isEmpty()) {
            reviewRoundDao.batchUpdate(expertReviewRoundBos);
        }

        List<XhyExpertReviewRoundBo> addList = new ArrayList<>();
        dto.getProcessIds().forEach(e -> {
            if (!existProcessIds.contains(e)) {
                XhyProjectDeclareRecordBo recordBo = declareRecordBoMap.get(e);
                XhyExpertReviewRoundBo roundBo = new XhyExpertReviewRoundBo();
                roundBo.setId(SequenceUtils.getLongSequence());
                roundBo.setShId(dto.getShId());
                roundBo.setNodeId(dto.getNodeId());
                roundBo.setGroupId(groupId);
                roundBo.setDeclareId(recordBo.getDeclarationId());
                roundBo.setRecordId(recordBo.getId());
                roundBo.setNodeType(node.getType());
                //根据项目类型分配评审表单，如果项目类型没开启，使用节点绑定的表单
                roundBo.setFormId(projectTypeFormMap.getOrDefault(recordBo.getProjectTypeId(), node.getFormId()));
                roundBo.setAssignedAt(new Date());
                roundBo.setProcessId(e);
                addList.add(roundBo);
            }
        });
        if (CollUtil.isNotEmpty(addList)) {
            reviewRoundDao.batchInsert(addList);
        }
        //更新流程操作人
        dto.setGroupId(groupId);
        processClient.updateProcessOperateUser(dto);

        //发送消息通知
        //如开启消息通知则发送
        if(node != null && node.getSendMessage() != null && node.getSendMessage()){
            List<Long> userIds = dto.getUsers().stream().map(ProcessGroupUserDto::getUserId).distinct().collect(Collectors.toList());
            if(CollUtil.isNotEmpty(userIds)){
                messagePushClient.pushSubscribeTemplateBatch(dto.getShId(), userIds, dto.getGroupId(), SystemMessageTypeEnum.EXPERT_COMMENT.getType(), null);
            }
        }
    }

    @Override
    public void deleteRound(List<XhyExpertReviewRoundBo> reviewRoundBos) {
        reviewRoundBos.forEach(e -> e.setGroupId(0L));
        reviewRoundDao.batchUpdate(reviewRoundBos);
    }

    @Override
    public List<Long> getUnCommitExpertUserIds(Integer shId, Long roundId) {
        XhyExpertReviewRoundBo roundBo = reviewRoundDao.findById(roundId);
        if (roundBo == null || !Objects.equals(shId, roundBo.getShId())) {
            throw new BizException("参数错误");
        }
        List<ProcessGroupUserDto> groupUserList = processClient.getGroupUsersByGroupId(shId, roundBo.getGroupId());
        List<XhyExpertReviewSubmissionBo> submissions = submissionDao.getActiveSubmissionsByRoundIds(shId, Collections.singletonList(roundId));
        List<Long> commited = submissions.stream().map(XhyExpertReviewSubmission::getExpertUserId).collect(Collectors.toList());

        return groupUserList.stream().map(ProcessGroupUserDto::getUserId)
                .filter(userId -> !commited.contains(userId)).collect(Collectors.toList());
    }

    @Override
    public void closeAllRound(Long recordId) {
        LambdaQueryWrapper<XhyExpertReviewRound> lambdaQueryWrapper = reviewRoundDao.getLambdaQueryWrapper();
        lambdaQueryWrapper.eq(XhyExpertReviewRound::getRecordId, recordId).ne(XhyExpertReviewRound::getStatus, ExpertReviewRoundStatus.CLOSED);
        XhyExpertReviewRound reviewRound = new XhyExpertReviewRound();
        reviewRound.setClosedAt(new Date());
        reviewRound.setStatus(ExpertReviewRoundStatus.CLOSED);
        reviewRoundDao.update(reviewRound, lambdaQueryWrapper);
    }

    @Override
    public void updateRoundResultType(Integer shId, List<Long> roundIds, Long resultTypeId) {
        List<XhyExpertReviewRoundBo> currentRounds = reviewRoundDao.findByIds(roundIds);
        List<Long> currentResultTypeIds = currentRounds.stream().map(XhyExpertReviewRound::getResultTypeId)
                .filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, XhyProjectDeclarationResultTypeBo> resultTypes = projectResultTypeService.findByIds(currentResultTypeIds)
                .stream().collect(Collectors.toMap(XhyProjectDeclarationResultTypeBo::getId, e -> e, (a, b) -> a));
        List<XhyExpertReviewRoundBo> roundList = roundIds.stream().map(e -> {
            XhyExpertReviewRoundBo round = new XhyExpertReviewRoundBo();
            round.setId(e);
            round.setResultTypeId(resultTypeId);
            return round;
        }).collect(Collectors.toList());
        reviewRoundDao.batchUpdate(roundList);
        Map<Long, List<XhyExpertReviewRoundBo>> roundsByNode = new LinkedHashMap<>();
        for (XhyExpertReviewRoundBo round : currentRounds) {
            roundsByNode.computeIfAbsent(round.getNodeId(), key -> new ArrayList<>()).add(round);
        }
        for (Map.Entry<Long, List<XhyExpertReviewRoundBo>> entry : roundsByNode.entrySet()) {
            List<Long> recordIds = entry.getValue().stream().map(XhyExpertReviewRound::getRecordId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, XhyProjectDeclarationResultTypeBo> currentResults = new HashMap<>();
            for (XhyExpertReviewRoundBo round : entry.getValue()) {
                if (round.getRecordId() != null) {
                    currentResults.put(round.getRecordId(), resultTypes.get(round.getResultTypeId()));
                }
            }
            markVoteResultsModified(shId, recordIds, currentResults, entry.getKey());
        }
    }

    private void markVoteResultsModified(Integer shId, List<Long> recordIds,
                                         Map<Long, XhyProjectDeclarationResultTypeBo> currentResults,
                                         Long nodeId) {
        if (nodeId == null || CollUtil.isEmpty(recordIds)) {
            return;
        }
        LambdaQueryWrapper<XhyProjectNodeVote> nodeVoteWrapper = nodeVoteDao.getLambdaQueryWrapper();
        nodeVoteWrapper.eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getNodeId, nodeId)
                .eq(XhyProjectNodeVote::getDeleted, false);
        List<XhyProjectNodeVoteBo> nodeVotes = nodeVoteDao.selectList(nodeVoteWrapper);
        List<Long> voteGroupIds = nodeVotes.stream().filter(item -> Objects.equals(item.getVoteType(), 1))
                .map(XhyProjectNodeVote::getVoteGroupId).filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
        List<Long> electionIds = nodeVotes.stream().filter(item -> Objects.equals(item.getVoteType(), 2))
                .map(XhyProjectNodeVote::getElectionId).filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
        declareVoteRecordRefDao.markResultModified(shId, recordIds, currentResults, voteGroupIds);
        if (CollUtil.isEmpty(electionIds)) {
            return;
        }
        XhyDeclareElectionSubjectRef update = new XhyDeclareElectionSubjectRef();
        update.setResultModified(true);
        LambdaQueryWrapper<XhyDeclareElectionSubjectRef> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyDeclareElectionSubjectRef::getShId, shId)
                .in(XhyDeclareElectionSubjectRef::getRecordId, recordIds)
                .in(XhyDeclareElectionSubjectRef::getElectionId, electionIds)
                .eq(XhyDeclareElectionSubjectRef::getDeleted, false);
        electionSubjectRefMapper.update(update, wrapper);
    }

    private void markResultModifiedForRound(Integer shId, XhyExpertReviewRound round) {
        if (round == null || round.getRecordId() == null) {
            return;
        }
        Map<Long, XhyProjectDeclarationResultTypeBo> currentResults = new HashMap<>();
        if (round.getResultTypeId() != null) {
            currentResults.put(round.getRecordId(), projectResultTypeService.findById(round.getResultTypeId()));
        }
        List<Long> recordIds = Collections.singletonList(round.getRecordId());
        markVoteResultsModified(shId, recordIds, currentResults, round.getNodeId());
    }

    private List<XhyExpertReviewRoundBo> getByProcessIdAndNodeId(Integer shId, List<Long> processIds, Long nodeId) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .in(XhyExpertReviewRound::getProcessId, processIds)
                .eq(XhyExpertReviewRound::getNodeId, nodeId)
                .eq(XhyExpertReviewRound::getDeleted, false);
        return reviewRoundDao.selectList(wrapper);
    }

    @Override
    public XhyExpertReviewRoundBo getByRecordIdAndNodeId(Integer shId, Long recordId, Long nodeId) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .eq(XhyExpertReviewRound::getRecordId, recordId)
                .eq(XhyExpertReviewRound::getNodeId, nodeId)
                .eq(XhyExpertReviewRound::getDeleted, false);
        return reviewRoundDao.selectLimitOne(wrapper);
    }

    @Override
    public List<XhyExpertReviewRoundBo> getByRecordId(Integer shId, Long recordId) {
        if (shId == null || recordId == null) {
            throw new BizException("shId/recordId 不能为空");
        }
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .eq(XhyExpertReviewRound::getRecordId, recordId)
                .eq(XhyExpertReviewRound::getDeleted, false)
                .orderByAsc(XhyExpertReviewRound::getOpenedAt)
                .orderByAsc(XhyExpertReviewRound::getId);
        List<XhyExpertReviewRoundBo> reviewRoundBos = reviewRoundDao.selectList(wrapper);
        // 填充 submissions
        fillSubmissions(shId, reviewRoundBos);

        return reviewRoundBos;
    }

    @Override
    public List<XhyExpertReviewRoundBo> getByRecordIdWithDetail(Integer shId, Long recordId) {
        List<XhyExpertReviewRoundBo> rounds = getByRecordId(shId, recordId);
        if (CollUtil.isEmpty(rounds)) {
            return rounds;
        }

        // 填充 groupUsers
        fillGroupUsers(shId, rounds);
        // 填充 nodeName / nodeSort
        return sortByNode(shId, rounds);
    }

    private List<XhyExpertReviewRoundBo> sortByNode(Integer shId, List<XhyExpertReviewRoundBo> rounds) {
        if (CollUtil.isNotEmpty(rounds)) {
            List<Long> nodeIds = rounds.stream().map(XhyExpertReviewRound::getNodeId).distinct().collect(Collectors.toList());
            List<ProcessNodeBo> nodes = processClient.getNodeByNodeIds(shId, nodeIds);
            Map<Long, ProcessNodeBo> nodeMap = nodes.stream().collect(Collectors.toMap(ProcessNodeBo::getId, e -> e, (a, b) -> a));
            rounds.forEach(e -> {
                ProcessNodeBo node = nodeMap.get(e.getNodeId());
                if (node != null) {
                    e.setNodeName(node.getName());
                    e.setNodeSort(node.getSortOrder());
                }
            });
        }
        return rounds.stream().sorted(Comparator.comparing(XhyExpertReviewRoundBo::safeNodeSort)).collect(Collectors.toList());
    }

    @Override
    public List<XhyExpertReviewRoundBo> getByRecordIdsWithDetail(Integer shId, List<Long> recordIds) {
        List<XhyExpertReviewRoundBo> roundBoList = getByRecordIds(shId, recordIds);
        fillSubmissions(shId, roundBoList);
        fillGroupUsers(shId, roundBoList);
        return roundBoList;
    }

    private void fillGroupUsers(Integer shId, List<XhyExpertReviewRoundBo> rounds) {
        List<Long> groupIds = rounds.stream().map(XhyExpertReviewRound::getGroupId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (CollUtil.isNotEmpty(groupIds)) {
            ProcessIdsQueryDto queryDto = ProcessIdsQueryDto.builder().shId(shId).groupIds(groupIds).build();
            List<ProcessGroupUserDto> groupUserList = processClient.getGroupUsersByGroupIds(queryDto);
            if (CollUtil.isNotEmpty(groupUserList)) {
                Map<Long, List<ProcessGroupUserDto>> groupUserMap = groupUserList.stream()
                        .collect(Collectors.groupingBy(ProcessGroupUserDto::getGroupId));
                rounds.forEach(e -> e.setGroupUsers(groupUserMap.get(e.getGroupId())));
            }
        }
    }

    private void fillSubmissions(Integer shId, List<XhyExpertReviewRoundBo> rounds) {
        if (rounds.isEmpty()) {
            return;
        }
        List<Long> roundIds = rounds.stream().map(XhyExpertReviewRound::getId).distinct().collect(Collectors.toList());
        List<XhyExpertReviewSubmissionBo> submissions = submissionDao.getActiveSubmissionsByRoundIds(shId, roundIds);
        if (CollUtil.isNotEmpty(submissions)) {
            List<Long> userIds = submissions.stream().map(XhyExpertReviewSubmission::getExpertUserId).distinct().collect(Collectors.toList());
            Map<Long, UserBo> userBoMap = userClient.getByIds(shId, userIds);
            submissions.forEach(e -> {
                UserBo userBo = userBoMap.getOrDefault(e.getExpertUserId(), new UserBo());
                e.setOperateUserName(userBo.getUsername());
                e.setOperateFullInfo(userBo.getUsername() + "," + userBo.getCompanyName() + "," + userBo.getMobile());
            });
            Map<Long, List<XhyExpertReviewSubmissionBo>> submissionMap = submissions.stream()
                    .collect(Collectors.groupingBy(XhyExpertReviewSubmission::getRoundId));
            rounds.forEach(e -> e.setSubmissions(submissionMap.get(e.getId())));
        }
    }

    XhyExpertReviewRound requireRound(Integer shId, Long processId, Long nodeId) {
        XhyExpertReviewRound round = getExpertReviewRoundByProcessIdAndNodeId(shId, processId, nodeId);
        if (round == null) {
            throw new BizException("评审轮次不存在");
        }
        return round;
    }

    private void validateOpenRequest(ExpertReviewOpenRoundRequest request) {
        if (request == null || request.getShId() == null || request.getRecordId() == null
                || request.getProcessId() == null || request.getNodeId() == null
                || request.getNodeType() == null) {
            throw new BizException("打开轮次参数不完整");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchAdjustScore(Integer shId, List<Long> roundIds, String adjustType,
                                  String formula, List<CategoryScoreFormulaDto> categoryFormulas) {
        List<XhyExpertReviewRoundBo> rounds = reviewRoundDao.findByIds(roundIds);

        List<XhyExpertReviewRoundBo> updates = new ArrayList<>();
        Date now = new Date();

        for (XhyExpertReviewRoundBo round : rounds) {
            BigDecimal correctedScore;
            if ("total".equals(adjustType)) {
                BigDecimal summaryScore = round.getSummaryScore() != null ? round.getSummaryScore() : BigDecimal.ZERO;
                correctedScore = evalScoreFormula(formula, summaryScore);
            } else if ("category".equals(adjustType)) {
                correctedScore = calcCategoryAdjustedScore(shId, round, categoryFormulas);
            } else {
                throw new BizException("不支持的调整类型：" + adjustType);
            }
            XhyExpertReviewRoundBo update = new XhyExpertReviewRoundBo();
            update.setId(round.getId());
            update.setSummaryScore(correctedScore);
            update.setUpdateTime(now);
            updates.add(update);
        }

        if (!updates.isEmpty()) {
            reviewRoundDao.batchUpdate(updates);
        }
    }

    @Override
    public List<XhyExpertReviewRoundBo> getByNodeIdAndRecordIds(Integer shId, List<Long> recordIds, Long nodeId) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .eq(XhyExpertReviewRound::getNodeId,nodeId)
                .in(XhyExpertReviewRound::getRecordId, recordIds);
        List<XhyExpertReviewRoundBo> reviewRoundBos = reviewRoundDao.selectList(wrapper);
        fillSubmissions(shId, reviewRoundBos);
        return reviewRoundBos;
    }

    @Override
    public void deleteRoundByDeclareId(Integer shId, Long declarationId) {
        LambdaQueryWrapper<XhyExpertReviewRound> wrapper = reviewRoundDao.getLambdaQueryWrapper();
        wrapper.eq(XhyExpertReviewRound::getShId, shId)
                .eq(XhyExpertReviewRound::getDeclareId,declarationId);
        reviewRoundDao.remove(wrapper);
    }

    @Override
    public List<XhyProjectExpertScoreCategoryBo> getScoreCategories(Integer shId, Long roundId) {
        XhyExpertReviewRoundBo roundBo = reviewRoundDao.findById(roundId);
        if (roundBo == null || !roundBo.getShId().equals(shId)) {
            throw new BizException("请求参数错误！");
        }
        XhyProjectDeclareRecordBo recordBo = recordDao.findById(roundBo.getRecordId());
        return projectExpertScoreCategoryService.list(recordBo.getShId(), recordBo.getDeclarationId(), recordBo.getProjectTypeId(), roundBo.getNodeId());
    }

    @Override
    public XhyExpertReviewRoundBo getLastCommentRound(Integer shId, Long recordId, Long roundId) {
        XhyProjectDeclareRecordBo recordBo = recordDao.findById(recordId);
        if (recordBo == null) {
            throw new BizException("未找到申报记录");
        }
        XhyExpertReviewRoundBo roundBo = reviewRoundDao.findById(roundId);
        if (roundBo == null) {
            throw new BizException("未找到评审轮次");
        }
        if (!Objects.equals(roundBo.getRecordId(), recordId) || !Objects.equals(shId, recordBo.getShId())) {
            throw new BizException("参数错误");
        }
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(recordBo.getDeclarationId());

        return getLastCommentRound(shId, roundBo.getNodeId(), recordId, declarationBo.getProcessTemplateId());
    }

    @Override
    public void update(XhyExpertReviewRound reviewRound) {
        XhyExpertReviewRoundBo currentRound = reviewRound == null || reviewRound.getId() == null
                ? null : reviewRoundDao.findById(reviewRound.getId());
        reviewRoundDao.updateById(reviewRound);
        if (currentRound != null && reviewRound.getResultTypeId() != null) {
            markResultModifiedForRound(currentRound.getShId(), currentRound);
        }
    }

    /**
     * 按模块分调整：取上一轮 expertComment 的模块打分记录，按模块聚合后代入公式，汇总为修正分。
     */
    private BigDecimal calcCategoryAdjustedScore(Integer shId, XhyExpertReviewRound round,
                                                  List<CategoryScoreFormulaDto> categoryFormulas) {
        // 拿到上一轮 expertComment 的轮次
        XhyProjectDeclarationBo declarationBo = declarationDao.findById(round.getDeclareId());
        if (declarationBo == null) {
            throw new BizException("申报主题不存在");
        }
        XhyExpertReviewRoundBo lastCommentRound = getLastCommentRound(shId, round.getNodeId(),
                round.getRecordId(), declarationBo.getProcessTemplateId());
        if (lastCommentRound == null) {
            throw new BizException("未找到上一轮专家评审记录");
        }

        // 获取上一轮的提交（排除已驳回和复核专家）
        List<XhyExpertReviewSubmissionBo> lastSubmissions = submissionDao.getActiveSubmissionsByRoundId(lastCommentRound.getId());
        if (CollUtil.isEmpty(lastSubmissions)) {
            throw new BizException("上一轮专家评审无提交记录");
        }
        lastSubmissions.removeIf(s -> Boolean.TRUE.equals(s.getIsChecker()) || s.getSubmitStatus() == -1);
        if (CollUtil.isEmpty(lastSubmissions)) {
            throw new BizException("上一轮专家评审无有效提交记录");
        }

        Set<Long> logIds = lastSubmissions.stream()
                .map(XhyExpertReviewSubmissionBo::getId)
                .collect(Collectors.toSet());

        // 查询该记录的所有模块打分，筛选属于上一轮提交的
        List<XhyProjectExpertCategoryScoreRecordBo> allCategoryScores =
                projectExpertScoreCategoryService.getCategoryScoreRecordByRecordIds(shId,
                        Collections.singletonList(round.getRecordId()));
        List<XhyProjectExpertCategoryScoreRecord> roundCategoryScores = allCategoryScores.stream()
                .filter(r -> logIds.contains(r.getLogId()))
                .collect(Collectors.toList());

        // 按模块聚合，计算每个模块的汇总分（平均分）
        Map<Long, List<XhyProjectExpertCategoryScoreRecord>> groupedByCategory = roundCategoryScores.stream()
                .collect(Collectors.groupingBy(XhyProjectExpertCategoryScoreRecord::getCategoryId));

        // 构建公式映射：categoryId → formula
        Map<Long, String> formulaMap = new HashMap<>();
        if (CollUtil.isNotEmpty(categoryFormulas)) {
            for (CategoryScoreFormulaDto item : categoryFormulas) {
                if (item.getCategoryId() != null && item.getFormula() != null && !item.getFormula().trim().isEmpty()) {
                    formulaMap.put(item.getCategoryId(), item.getFormula().trim());
                }
            }
        }

        BigDecimal totalCorrectedScore = BigDecimal.ZERO;

        // 遍历上一轮所有模块，有公式的调分，没公式的保留原始分
        for (Map.Entry<Long, List<XhyProjectExpertCategoryScoreRecord>> entry : groupedByCategory.entrySet()) {
            Long categoryId = entry.getKey();
            List<XhyProjectExpertCategoryScoreRecord> catScores = entry.getValue();
            if (CollUtil.isEmpty(catScores)) {
                continue;
            }

            // 该模块的汇总分 = 所有有效提交的 finalScore 平均值
            BigDecimal catSummaryScore = catScores.stream()
                    .map(XhyProjectExpertCategoryScoreRecord::getFinalScore)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .divide(BigDecimal.valueOf(catScores.size()), 2, RoundingMode.HALF_UP);

            String catFormula = formulaMap.get(categoryId);
            if (catFormula != null) {
                totalCorrectedScore = totalCorrectedScore.add(evalScoreFormula(catFormula, catSummaryScore));
            } else {
                // 不调分，保留原始模块分
                totalCorrectedScore = totalCorrectedScore.add(catSummaryScore);
            }
        }

        return totalCorrectedScore;
    }

    /**
     * 代入 [score] 变量并计算公式结果。
     * 复用 EmptyItemCorrectFormulaUtil 的算术解析能力：将 [score] 替换为 [currentScore] 后调用 evaluate。
     */
    private BigDecimal evalScoreFormula(String formula, BigDecimal score) {
        if (formula == null || formula.trim().isEmpty()) {
            return score;
        }
        // 把 [score] 替换为 [currentScore]，复用 EmptyItemCorrectFormulaUtil.evaluate
        String converted = formula.trim().replace("[score]", "[currentScore]");
        BigDecimal safeScore = score != null ? score : BigDecimal.ZERO;
        return EmptyItemCorrectFormulaUtil.evaluate(converted, safeScore, BigDecimal.ZERO);
    }

    private void assertShId(XhyExpertReviewRound round, Integer shId) {
        if (!round.getShId().equals(shId)) {
            throw new BizException("评审轮次不属于当前协会");
        }
    }

}
