package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyProjectDeclarationDao;
import com.declare.dao.XhyProjectDeclareRecordDao;
import com.declare.dao.XhyProjectExpertGroupUserDao;
import com.declare.dao.XhyProjectNodeVoteDao;
import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.entity.bo.XhyProjectNodeVoteBo;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.ProjectElectionBatchProcessDto;
import com.declare.entity.dto.ProjectElectionCommitDto;
import com.declare.entity.dto.ProjectElectionLaunchDto;
import com.declare.entity.dto.ProjectElectionPageRequest;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.po.XhyDeclareElectionSubjectRef;
import com.declare.entity.po.XhyProjectDeclaration;
import com.declare.entity.po.XhyProjectDeclareRecord;
import com.declare.entity.vo.ProjectElectionCandidateVo;
import com.declare.entity.vo.ProjectElectionHistoryVo;
import com.declare.entity.vo.ProjectElectionLaunchVo;
import com.declare.entity.vo.ProjectElectionMmsDetailVo;
import com.declare.entity.vo.ProjectElectionPageVo;
import com.declare.event.DeclareProcessEliminateEvent;
import com.declare.event.ElectionArchiveEvent;
import com.declare.mapper.XhyDeclareElectionSubjectRefMapper;
import com.declare.mapper.XhyProjectDeclarationMapper;
import com.declare.service.ExpertGroupService;
import com.declare.service.ExpertReviewRoundService;
import com.declare.service.ProjectDeclarationService;
import com.declare.service.ProjectElectionVoteService;
import com.declare.service.ProjectResultTypeService;
import com.shy.common.client.ProcessClient;
import com.shy.common.client.ProjectElectionClient;
import com.shy.common.client.VoteClient;
import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProcessGroupUserDto;
import com.shy.common.dto.ProjectElectionCommitRequest;
import com.shy.common.dto.ProjectElectionCreateRequest;
import com.shy.common.dto.ProjectElectionCreateResult;
import com.shy.common.dto.ProjectElectionDetailDto;
import com.shy.common.dto.ProjectElectionOptionDto;
import com.shy.common.dto.ProjectElectionResultDto;
import com.shy.common.dto.ProjectElectionVoterDetailDto;
import com.shy.common.enums.ExpertReviewRoundStatus;
import com.shy.common.process.dto.ProcessBatchAuditDto;
import com.shy.common.process.ProcessBo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.TaskExecutorVo;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProjectElectionVoteServiceImpl implements ProjectElectionVoteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ProjectElectionVoteServiceImpl.class);
    private static final int MAX_CANDIDATES = 500;
    private static final String SCENE_EXPERT_SIGN = "EXPERT_SIGN";
    private static final String SCENE_FINAL_COMMENT = "FINAL_COMMENT";
    private static final String SOURCE_BIZ_TYPE = "projectDifferenceElection";
    @Resource
    private ProjectElectionClient projectElectionClient;
    @Resource
    private VoteClient voteClient;
    @Resource
    private ProcessClient processClient;
    @Resource
    private ProjectDeclarationService projectDeclarationService;
    @Resource
    private XhyProjectDeclarationDao declarationDao;
    @Resource
    private XhyProjectDeclareRecordDao recordDao;
    @Resource
    private ExpertGroupService expertGroupService;
    @Resource
    private XhyProjectExpertGroupUserDao expertGroupUserDao;
    @Resource
    private ExpertReviewRoundService expertReviewRoundService;
    @Resource
    private ProjectResultTypeService projectResultTypeService;
    @Resource
    private XhyProjectNodeVoteDao nodeVoteDao;
    @Resource
    private XhyDeclareElectionSubjectRefMapper subjectRefMapper;
    @Resource
    private XhyProjectDeclarationMapper projectDeclarationMapper;
    /**
     * 发布域内事件（提交后异步副作用交给 DeclareAsyncListener 处理）
     */
    @Resource
    private ApplicationEventPublisher eventPublisher;

    @Override
    public Map<String, Integer> preview(ProjectElectionLaunchDto dto) {
        validateLaunchDto(dto);
        List<CandidateSeed> candidates = loadCandidates(dto);
        List<Long> voters = loadVoterUserIds(dto);
        validateOptions(dto.getOptions(), candidates.size());
        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("candidateCount", candidates.size());
        result.put("voterCount", voters.size());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ProjectElectionLaunchVo launch(ProjectElectionLaunchDto dto) {
        validateLaunchDto(dto);
        AssertUtils.error(projectDeclarationMapper.lockById(dto.getShId(), dto.getDeclareId()) == null, "申报发布不存在");
        List<CandidateSeed> candidates = loadCandidates(dto);
        List<Long> voters = loadVoterUserIds(dto);
        validateOptions(dto.getOptions(), candidates.size());
        Long exclusionGroupId = SCENE_EXPERT_SIGN.equals(dto.getScene()) ? dto.getExpertGroupId() : null;
        List<XhyProjectNodeVoteBo> previousElections = nodeVoteDao.listProjectElections(dto.getShId(), dto.getDeclareId(), dto.getNodeId(), 0L, exclusionGroupId).stream().filter(item -> Boolean.TRUE.equals(item.getActive())).collect(Collectors.toList());
        List<XhyProjectNodeVoteBo> previousEqualVotes = loadActiveEqualVotes(dto);
        Long nodeVoteId = SequenceUtils.getLongSequence();
        ProjectElectionCreateRequest request = new ProjectElectionCreateRequest();
        request.setShId(dto.getShId());
        request.setSourceBizType(SOURCE_BIZ_TYPE);
        request.setSourceBizId(nodeVoteId);
        request.setTitle(buildTitle(dto));
        request.setStartTime(dto.getStartTime() == null ? new Date() : dto.getStartTime());
        request.setEndTime(dto.getEndTime());
        request.setHandSigned(Boolean.TRUE.equals(dto.getHandSigned()));
        request.setOptions(dto.getOptions());
        request.setTargetId(SCENE_EXPERT_SIGN.equals(dto.getScene()) ? dto.getExpertGroupId() : dto.getVoterOrgId());
        request.setVoterUserIds(voters);
        List<ProjectElectionCreateRequest.Subject> subjects = new ArrayList<>();
        for (CandidateSeed seed : candidates) {
            ProjectElectionCreateRequest.Subject subject = new ProjectElectionCreateRequest.Subject();
            subject.setSubjectId(SequenceUtils.getLongSequence());
            subject.setBizId(seed.record.getId());
            subject.setName(seed.record.resolveVoteTargetName());
            subject.setDescription(seed.record.getRecordNo());
            subjects.add(subject);
            seed.subjectId = subject.getSubjectId();
        }
        request.setSubjects(subjects);
        ProjectElectionCreateResult created;
        try {
            created = projectElectionClient.create(request);
            AssertUtils.error(created == null || created.getElectionId() == null || created.getTaskId() == null, "发起差额选举失败");
            saveElectionAssociation(dto, nodeVoteId, created.getElectionId(), candidates);
            // 归档旧投票不可回滚，改为发布事件：由 DeclareAsyncListener 在本地事务提交后异步归档，
            // 既避免"本次发起失败却已把旧投票归档"，也不让请求线程等待远端调用
            eventPublisher.publishEvent(new ElectionArchiveEvent(dto.getShId(), previousElections.stream().map(XhyProjectNodeVoteBo::getElectionId).collect(Collectors.toList()), previousEqualVotes.stream().map(XhyProjectNodeVoteBo::getVoteGroupId).collect(Collectors.toList())));
        } catch (RuntimeException ex) {
            try {
                projectElectionClient.invalidate(dto.getShId(), SOURCE_BIZ_TYPE, nodeVoteId);
            } catch (RuntimeException ignored) {
            }
            // 原异常更能说明本次发起失败原因，补偿失败交由巡检处理。
            throw ex;
        }
        ProjectElectionLaunchVo result = new ProjectElectionLaunchVo();
        result.setNodeVoteId(nodeVoteId);
        result.setElectionId(created.getElectionId());
        result.setTaskId(created.getTaskId());
        result.setCandidateCount(candidates.size());
        result.setVoterCount(voters.size());
        return result;
    }

    @Override
    public ProjectElectionPageVo page(ProjectElectionPageRequest request) {
        Long electionId = resolveElectionId(request.getShId(), request.getDeclareId(), request.getNodeId(), request.getExpertGroupId(), request.getElectionId());
        ProjectElectionResultDto result = projectElectionClient.result(request.getShId(), electionId);
        List<ProjectElectionCandidateVo> all = loadElectionCandidates(request.getShId(), electionId, request.getNodeId());
        Set<Long> resultIds = request.getResultTypeIds() == null ? Collections.emptySet() : request.getResultTypeIds().stream().filter(Objects::nonNull).collect(Collectors.toSet());
        all = all.stream().filter(row -> StrUtil.isBlank(request.getKeyword()) || StrUtil.containsIgnoreCase(row.getProjectName(), request.getKeyword()) || StrUtil.containsIgnoreCase(row.getDeclarer(), request.getKeyword()) || StrUtil.containsIgnoreCase(row.getDeclareNo(), request.getKeyword())).filter(row -> !Boolean.TRUE.equals(request.getExcludeClosed()) || !Objects.equals(row.getRoundStatus(), ExpertReviewRoundStatus.CLOSED)).filter(row -> request.getProjectTypeId() == null || Objects.equals(request.getProjectTypeId(), row.getProjectTypeId())).filter(row -> !resultIds.isEmpty() ? resultIds.contains(row.getResultTypeId()) : request.getResultTypeId() == null || Objects.equals(request.getResultTypeId(), row.getResultTypeId())).collect(Collectors.toList());
        Map<Long, Map<Long, Integer>> optionCounts = result.getOptionCountBySubjectId() == null ? Collections.emptyMap() : result.getOptionCountBySubjectId();
        Map<Long, Integer> totalCounts = result.getTotalVoteCountBySubjectId() == null ? Collections.emptyMap() : result.getTotalVoteCountBySubjectId();
        List<ProjectElectionOptionDto> options = result.getOptions() == null ? Collections.emptyList() : result.getOptions();
        for (ProjectElectionCandidateVo row : all) {
            Map<Long, Integer> rowOptionCounts = new LinkedHashMap<>();
            Map<Long, Integer> subjectCounts = optionCounts.getOrDefault(row.getSubjectId(), Collections.emptyMap());
            for (ProjectElectionOptionDto option : options) {
                rowOptionCounts.put(option.getId(), subjectCounts.getOrDefault(option.getId(), 0));
            }
            row.setOptionCounts(rowOptionCounts);
            row.setTotalVoteCount(totalCounts.getOrDefault(row.getSubjectId(), 0));
        }
        Map<Long, Integer> resultOrder = new HashMap<>();
        for (ProjectElectionCandidateVo row : all) {
            resultOrder.computeIfAbsent(row.getResultTypeId(), key -> resultOrder.size());
        }
        Comparator<ProjectElectionCandidateVo> comparator = Comparator.comparing((ProjectElectionCandidateVo row) -> resultOrder.get(row.getResultTypeId()));
        for (ProjectElectionOptionDto option : options) {
            comparator = comparator.thenComparing(row -> row.getOptionCounts().getOrDefault(option.getId(), 0), Comparator.reverseOrder());
        }
        comparator = comparator.thenComparing(ProjectElectionCandidateVo::getSortOrder, Comparator.nullsLast(Comparator.naturalOrder()));
        all.sort(comparator);
        XhyPage<ProjectElectionCandidateVo> page = XhyPage.buildPage(all, request.getPage(), request.getSize());
        ProjectElectionPageVo vo = new ProjectElectionPageVo();
        vo.setList(page.getList());
        vo.setTotal(page.getTotal());
        vo.setElection(result);
        vo.setSubmittedCount(result.getSubmittedCount());
        vo.setTotalVoterCount(result.getTotalVoterCount());
        if (result.getTotalVoterCount() != null && result.getTotalVoterCount() > 0) {
            PageResult<TaskExecutorVo> voterPage = projectElectionClient.voters(request.getShId(), electionId, 1, result.getTotalVoterCount(), null);
            List<TaskExecutorVo> voters = voterPage.getList() == null ? Collections.emptyList() : voterPage.getList();
            // 被移出的投票人执行人置 -1，不再出现在本次投票人列
            vo.setVoters(voters.stream().filter(voter -> !Integer.valueOf(-1).equals(voter.getExecuteStatusCode())).collect(Collectors.toList()));
        } else {
            vo.setVoters(Collections.emptyList());
        }
        return vo;
    }

    @Override
    public List<ProjectElectionHistoryVo> historyList(Integer shId, Long declareId, Long nodeId, Long historyId, Long expertGroupId) {
        List<XhyProjectNodeVoteBo> refs = nodeVoteDao.listProjectElections(shId, declareId, nodeId, historyId, expertGroupId);
        // 批量解析表决人分组名称（会审=专家组、终评=用户组），与等额表决历史同口径
        List<Long> voterGroupIds = refs.stream().map(XhyProjectNodeVoteBo::getExpertGroupId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> groupNameMap = CollUtil.isEmpty(voterGroupIds) ? Collections.emptyMap() : resolveGroupNames(shId, voterGroupIds);
        List<ProjectElectionHistoryVo> result = new ArrayList<>();
        Date now = new Date();
        for (XhyProjectNodeVoteBo ref : refs) {
            ProjectElectionResultDto election = projectElectionClient.result(shId, ref.getElectionId());
            ProjectElectionHistoryVo item = new ProjectElectionHistoryVo();
            item.setNodeVoteId(ref.getId());
            item.setElectionId(ref.getElectionId());
            item.setTitle(election.getTitle());
            item.setVoterGroupName(groupNameMap.getOrDefault(ref.getExpertGroupId(), ""));
            item.setStartTime(election.getStartTime());
            item.setEndTime(election.getEndTime());
            int totalElectionNum = election.getOptions() == null ? 0 : election.getOptions().stream().map(ProjectElectionOptionDto::getElectionNum).filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
            item.setTotalElectionNum(totalElectionNum);
            item.setCandidateCount(election.getTotalVoteCountBySubjectId() == null ? 0 : election.getTotalVoteCountBySubjectId().size());
            item.setSubmittedCount(election.getSubmittedCount());
            item.setTotalVoterCount(election.getTotalVoterCount());
            item.setActive(Boolean.TRUE.equals(ref.getActive()));
            item.setStatusText(!Boolean.TRUE.equals(ref.getActive()) ? "已结束" : election.getStartTime() != null && election.getStartTime().after(now) ? "未开始" : election.getEndTime() != null && election.getEndTime().before(now) ? "已结束" : "进行中");
            result.add(item);
        }
        return result;
    }

    /**
     * 批量解析表决人分组名称，失败降级为空（前端显示「—」），不影响历史列表
     */
    private Map<Long, String> resolveGroupNames(Integer shId, List<Long> groupIds) {
        try {
            return processClient.getGroupNames(shId, groupIds);
        } catch (Exception e) {
            log.warn("批量解析表决人分组名称失败 groupIds={}", groupIds, e);
            return Collections.emptyMap();
        }
    }

    @Override
    public PageResult<TaskExecutorVo> voters(Integer shId, Long electionId, Integer page, Integer size, Boolean executeStatus) {
        return projectElectionClient.voters(shId, electionId, page, size, executeStatus);
    }

    @Override
    public ProjectElectionVoterDetailDto voterDetail(Integer shId, Long electionId, Long userId) {
        return projectElectionClient.voterDetail(shId, electionId, userId);
    }

    @Override
    public ProjectElectionMmsDetailVo detailByExecutor(Integer shId, Long executorId, Long userId) {
        ProjectElectionDetailDto detail = projectElectionClient.detailByExecutor(shId, executorId, userId);
        XhyProjectNodeVoteBo nodeVote = nodeVoteDao.getByElectionId(shId, detail.getElectionId());
        AssertUtils.error(nodeVote == null || nodeVote.getNodeId() == null, "差额选举节点关联不存在");
        List<ProjectElectionCandidateVo> candidates = loadElectionCandidates(shId, detail.getElectionId(), nodeVote.getNodeId());
        ProjectElectionMmsDetailVo vo = new ProjectElectionMmsDetailVo();
        vo.setElectionId(detail.getElectionId());
        vo.setSourceBizType("projectDifferenceElection");
        vo.setTitle(detail.getTitle());
        vo.setStartTime(detail.getStartTime());
        vo.setEndTime(detail.getEndTime());
        vo.setHandSigned(detail.getHandSigned());
        vo.setSubmitted(detail.getSubmitted());
        vo.setExecuteStatus(detail.getExecuteStatus());
        vo.setCanSubmit(detail.getCanSubmit());
        vo.setOptions(detail.getOptions());
        vo.setAnswers(detail.getAnswers());
        vo.setCandidates(candidates);
        return vo;
    }

    @Override
    public void commit(ProjectElectionCommitDto dto, Long userId) {
        ProjectElectionCommitRequest request = new ProjectElectionCommitRequest();
        request.setShId(dto.getShId());
        request.setExecutorId(dto.getExecutorId());
        request.setUserId(userId);
        request.setAnswers(dto.getAnswers());
        request.setHandSignUrl(dto.getHandSignUrl());
        Boolean committed = projectElectionClient.commit(request);
        AssertUtils.error(!Boolean.TRUE.equals(committed), "提交差额选举失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchProcess(ProjectElectionBatchProcessDto dto, Long userId) {
        List<XhyProjectDeclareRecordBo> records = recordDao.findByRecordIds(dto.getShId(), dto.getRecordIds());
        AssertUtils.error(records.size() != dto.getRecordIds().stream().distinct().count(), "部分申报记录不存在");
        List<Long> processIds = records.stream().map(XhyProjectDeclareRecordBo::getProcessId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        // 按"每条记录都有流程"校验，不能用去重后的流程数比对记录数：多条记录可共用同一流程
        long recordsWithProcess = records.stream().map(XhyProjectDeclareRecordBo::getProcessId).filter(Objects::nonNull).count();
        AssertUtils.error(recordsWithProcess != records.size(), "部分申报记录没有有效流程");
        for (XhyProjectDeclareRecordBo record : records) {
            ProcessBo process = processClient.getProcessWithCurNode(record.getProcessId());
            AssertUtils.error(process == null || !Objects.equals(process.getShId(), dto.getShId()) || process.getCurrentNode() == null || !Objects.equals(process.getCurrentNode().getId(), dto.getNodeId()), "部分申报记录已不在当前评审节点");
        }
        if ("PASS".equals(dto.getAction())) {
            return processClient.batchAudit(dto.getShId(), processIds, dto.getNodeId(), userId, 1);
        }
        AssertUtils.error(!"ELIMINATE".equals(dto.getAction()), "不支持的处理动作");
        AssertUtils.error(records.stream().anyMatch(item -> Boolean.TRUE.equals(item.getFlowEliminated())), "部分申报记录已淘汰");
        XhyProjectDeclareRecord update = new XhyProjectDeclareRecord();
        update.setFlowEliminated(true);
        LambdaQueryWrapper<XhyProjectDeclareRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyProjectDeclareRecord::getShId, dto.getShId()).in(XhyProjectDeclareRecord::getId, dto.getRecordIds()).eq(XhyProjectDeclareRecord::getDeleted, false);
        recordDao.update(update, wrapper);
        ProcessBatchAuditDto request = ProcessBatchAuditDto.builder().shId(dto.getShId()).processIds(processIds).auditStatus(-1).auditRemark(StrUtil.blankToDefault(dto.getRemark(), "流程淘汰")).curNodeId(dto.getNodeId()).build();
        // 终止流程会同步回调申报服务更新同一批记录，留在本事务内会与上面的行锁互等，
        // 故改为发布事件：由 DeclareAsyncListener 在本地事务提交后异步终止；此时已不可回滚，失败仅记日志交巡检处理
        eventPublisher.publishEvent(new DeclareProcessEliminateEvent(dto.getShId(), dto.getRecordIds(), request, userId));
        return true;
    }

    private List<CandidateSeed> loadCandidates(ProjectElectionLaunchDto dto) {
        AssertUtils.error(!SCENE_EXPERT_SIGN.equals(dto.getScene()) && !SCENE_FINAL_COMMENT.equals(dto.getScene()), "不支持的差额选举场景");
        List<CandidateSeed> result;
        if (SCENE_EXPERT_SIGN.equals(dto.getScene())) {
            AssertUtils.error(dto.getExpertGroupId() == null, "专家组不能为空");
            RecordSearchDto query = dto.getRecordQuery();
            List<Long> resultTypeIds = query == null || CollUtil.isEmpty(query.getResultTypeIds()) ? Collections.emptyList() : query.getResultTypeIds().stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
            List<XhyProjectExpertGroupRecordBo> groupRecords = new ArrayList<>();
            if (resultTypeIds.isEmpty()) {
                XhyPage<XhyProjectExpertGroupRecordBo> page = expertGroupService.getDeclareRecords(dto.getShId(), dto.getDeclareId(), dto.getNodeId(), dto.getExpertGroupId(), 1, MAX_CANDIDATES + 1, null, null, query == null ? null : query.getProjectTypeId(), query == null ? null : query.getKeyword(), query == null ? null : query.getResultTypeId());
                groupRecords.addAll(page.getList());
            } else {
                for (Long resultTypeId : resultTypeIds) {
                    XhyPage<XhyProjectExpertGroupRecordBo> page = expertGroupService.getDeclareRecords(dto.getShId(), dto.getDeclareId(), dto.getNodeId(), dto.getExpertGroupId(), 1, MAX_CANDIDATES + 1, null, null, query.getProjectTypeId(), query.getKeyword(), resultTypeId);
                    groupRecords.addAll(page.getList());
                }
            }
            Map<Long, XhyProjectExpertGroupRecordBo> uniqueRecords = new LinkedHashMap<>();
            groupRecords.stream().filter(item -> item.getRecordBo() != null && item.getRecordBo().getId() != null).forEach(item -> uniqueRecords.putIfAbsent(item.getRecordBo().getId(), item));
            result = uniqueRecords.values().stream().map(item -> new CandidateSeed(item.getRecordBo(), item, null)).collect(Collectors.toList());
        } else {
            RecordSearchDto query = dto.getRecordQuery() == null ? new RecordSearchDto() : dto.getRecordQuery();
            query.setShId(dto.getShId());
            query.setDeclarationId(dto.getDeclareId());
            query.setFinalNodeId(dto.getNodeId());
            query.setPage(1);
            query.setSize(MAX_CANDIDATES + 1);
            List<XhyProjectDeclareRecordBo> records = projectDeclarationService.getRecordPage(query).getList();
            List<Long> recordIds = records.stream().map(XhyProjectDeclareRecordBo::getId).filter(Objects::nonNull).collect(Collectors.toList());
            Map<Long, XhyProjectDeclarationResultTypeBo> resultTypeSnapshots = projectResultTypeService.getRelResultType(recordIds, dto.getNodeId());
            result = records.stream().map(record -> new CandidateSeed(record, null, resultTypeSnapshots.get(record.getId()))).collect(Collectors.toList());
        }
        List<Long> processIds = processClient.getProcessIdsByNodeId(dto.getShId(), dto.getNodeId(), dto.getDeclareId());
        Set<Long> currentProcessIds = new HashSet<>(processIds == null ? Collections.emptyList() : processIds);
        result = result.stream().filter(seed -> seed.record.getProcessId() != null && currentProcessIds.contains(seed.record.getProcessId()) && (seed.groupRecord == null || seed.groupRecord.getRoundInfo() == null || !Objects.equals(seed.groupRecord.getRoundInfo().getStatus(), ExpertReviewRoundStatus.CLOSED)) && !Boolean.TRUE.equals(seed.record.getFlowEliminated())).collect(Collectors.toList());
        AssertUtils.error(result.isEmpty(), "当前节点无可用候选项目");
        AssertUtils.error(result.size() > MAX_CANDIDATES, "单次差额选举候选项目不能超过500条");
        List<XhyProjectDeclarationResultTypeBo> resultTypes = projectResultTypeService.getByDeclarationId(dto.getShId(), dto.getDeclareId(), dto.getNodeId());
        resultTypes.sort(java.util.Comparator.comparing(XhyProjectDeclarationResultTypeBo::getCreateTime, java.util.Comparator.nullsLast(java.util.Comparator.naturalOrder())).thenComparing(XhyProjectDeclarationResultTypeBo::getId));
        Map<Long, Integer> resultTypeOrder = new HashMap<>();
        for (XhyProjectDeclarationResultTypeBo resultType : resultTypes) {
            resultTypeOrder.put(resultType.getId(), resultTypeOrder.size());
        }
        result.sort(java.util.Comparator.comparingInt(seed -> resultTypeOrder.getOrDefault(seed.resultTypeId(), Integer.MAX_VALUE)));
        return result;
    }

    private List<Long> loadVoterUserIds(ProjectElectionLaunchDto dto) {
        List<Long> userIds;
        if (SCENE_EXPERT_SIGN.equals(dto.getScene())) {
            userIds = expertGroupUserDao.getByGroupIds(dto.getShId(), Collections.singletonList(dto.getExpertGroupId())).stream().map(item -> item.getUserId()).collect(Collectors.toList());
        } else {
            AssertUtils.error(dto.getVoterOrgId() == null, "投票人分组不能为空");
            userIds = processClient.getGroupUsersByGroupId(dto.getShId(), dto.getVoterOrgId()).stream().map(ProcessGroupUserDto::getUserId).collect(Collectors.toList());
        }
        userIds = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        AssertUtils.error(userIds.isEmpty(), "投票人不能为空");
        return userIds;
    }

    private void validateOptions(List<ProjectElectionOptionDto> options, int candidateCount) {
        AssertUtils.error(CollUtil.isEmpty(options), "选票分类不能为空");
        Set<String> optionNames = new HashSet<>();
        long totalElectionNum = 0L;
        for (ProjectElectionOptionDto option : options) {
            AssertUtils.error(option == null || StrUtil.isBlank(option.getName()), "选票分类名称不能为空");
            String optionName = option.getName().trim();
            AssertUtils.error(!optionNames.add(optionName), "选票分类名称不能重复");
            AssertUtils.error(option.getElectionNum() == null || option.getElectionNum() <= 0, "选票分类数量必须为正整数");
            option.setName(optionName);
            totalElectionNum += option.getElectionNum();
        }
        AssertUtils.error(totalElectionNum >= candidateCount, "选票分类总名额必须小于候选项目数量");
    }

    private void validateLaunchDto(ProjectElectionLaunchDto dto) {
        AssertUtils.error(dto == null || dto.getShId() == null || dto.getDeclareId() == null || dto.getNodeId() == null, "差额选举参数不完整");
        AssertUtils.error(StrUtil.isBlank(dto.getTitle()) || dto.getTitle().length() > 200, "投票名称长度应为1至200个字符");
        AssertUtils.error(dto.getEndTime() == null || !dto.getEndTime().after(new Date()), "截止时间必须晚于当前时间");
        AssertUtils.error(dto.getStartTime() != null && !dto.getEndTime().after(dto.getStartTime()), "截止时间必须晚于开始时间");
        XhyProjectDeclaration declaration = declarationDao.getById(dto.getDeclareId());
        AssertUtils.error(declaration == null || !Objects.equals(declaration.getShId(), dto.getShId()), "申报发布不存在");
    }

    private String buildTitle(ProjectElectionLaunchDto dto) {
        return dto.getTitle();
    }

    private void saveElectionAssociation(ProjectElectionLaunchDto dto, Long nodeVoteId, Long electionId, List<CandidateSeed> candidates) {
        nodeVoteDao.deactivate(dto.getShId(), dto.getDeclareId(), dto.getNodeId(), SCENE_EXPERT_SIGN.equals(dto.getScene()) ? dto.getExpertGroupId() : null);
        XhyProjectNodeVoteBo nodeVote = new XhyProjectNodeVoteBo();
        nodeVote.setId(nodeVoteId);
        nodeVote.setShId(dto.getShId());
        nodeVote.setDeclareId(dto.getDeclareId());
        nodeVote.setNodeId(dto.getNodeId());
        nodeVote.setExpertGroupId(SCENE_EXPERT_SIGN.equals(dto.getScene()) ? dto.getExpertGroupId() : dto.getVoterOrgId());
        nodeVote.setHistoryId(0L);
        nodeVote.setVoteType(2);
        nodeVote.setElectionId(electionId);
        nodeVote.setActive(true);
        nodeVoteDao.save(nodeVote);
        int sort = 0;
        for (CandidateSeed seed : candidates) {
            XhyDeclareElectionSubjectRef ref = new XhyDeclareElectionSubjectRef();
            ref.setId(SequenceUtils.getLongSequence());
            ref.setShId(dto.getShId());
            ref.setElectionId(electionId);
            ref.setSubjectId(seed.subjectId);
            ref.setRecordId(seed.record.getId());
            ref.setResultTypeIdSnapshot(seed.resultTypeId());
            ref.setResultTypeNameSnapshot(seed.resultTypeName());
            ref.setResultModified(false);
            ref.setSortOrder(++sort);
            ref.setDeleted(false);
            subjectRefMapper.insert(ref);
        }
    }

    private List<XhyProjectNodeVoteBo> loadActiveEqualVotes(ProjectElectionLaunchDto dto) {
        if (SCENE_EXPERT_SIGN.equals(dto.getScene())) {
            XhyProjectNodeVoteBo vote = nodeVoteDao.getExistByNodeIdAndGroupId(dto.getShId(), dto.getExpertGroupId(), dto.getNodeId(), dto.getDeclareId());
            return vote == null ? Collections.emptyList() : Collections.singletonList(vote);
        }
        return nodeVoteDao.getLatestByDeclareIdAndNodeId(dto.getShId(), dto.getDeclareId(), dto.getNodeId(), 0L).stream().filter(item -> Boolean.TRUE.equals(item.getActive())).collect(Collectors.toList());
    }

    private Long resolveElectionId(Integer shId, Long declareId, Long nodeId, Long expertGroupId, Long electionId) {
        if (electionId != null) {
            XhyProjectNodeVoteBo ref = nodeVoteDao.getByElectionId(shId, electionId);
            AssertUtils.error(ref == null || !Objects.equals(ref.getDeclareId(), declareId) || !Objects.equals(ref.getNodeId(), nodeId) || expertGroupId != null && !Objects.equals(ref.getExpertGroupId(), expertGroupId), "差额选举不属于当前申报节点");
            return electionId;
        }
        XhyProjectNodeVoteBo active = nodeVoteDao.getActiveProjectElection(shId, declareId, nodeId, expertGroupId);
        AssertUtils.error(active == null, "当前没有进行中的差额选举");
        return active.getElectionId();
    }

    private List<ProjectElectionCandidateVo> loadElectionCandidates(Integer shId, Long electionId, Long nodeId) {
        LambdaQueryWrapper<XhyDeclareElectionSubjectRef> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyDeclareElectionSubjectRef::getShId, shId).eq(XhyDeclareElectionSubjectRef::getElectionId, electionId).eq(XhyDeclareElectionSubjectRef::getDeleted, false).orderByAsc(XhyDeclareElectionSubjectRef::getSortOrder);
        List<XhyDeclareElectionSubjectRef> refs = subjectRefMapper.selectList(wrapper);
        Map<Long, XhyProjectDeclareRecordBo> records = recordDao.findByRecordIds(shId, refs.stream().map(XhyDeclareElectionSubjectRef::getRecordId).collect(Collectors.toList())).stream().collect(Collectors.toMap(XhyProjectDeclareRecordBo::getId, Function.identity()));
        Map<Long, XhyExpertReviewRoundBo> rounds = new HashMap<>();
        if (!refs.isEmpty()) {
            for (XhyExpertReviewRoundBo round : expertReviewRoundService.getByRecordIds(shId, refs.stream().map(XhyDeclareElectionSubjectRef::getRecordId).collect(Collectors.toList()))) {
                if (nodeId == null || Objects.equals(round.getNodeId(), nodeId)) {
                    rounds.put(round.getRecordId(), round);
                }
            }
        }
        List<Long> recordIds = refs.stream().map(XhyDeclareElectionSubjectRef::getRecordId).filter(Objects::nonNull).collect(Collectors.toList());
        Map<Long, String> currentResultNames = new HashMap<>();
        projectResultTypeService.getRelResultType(recordIds, nodeId).forEach((recordId, resultType) -> {
            if (resultType != null) {
                currentResultNames.put(recordId, resultType.getName());
            }
        });
        List<Long> roundResultTypeIds = rounds.values().stream().map(XhyExpertReviewRoundBo::getResultTypeId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, String> roundResultNames = projectResultTypeService.getByIds(roundResultTypeIds);
        rounds.forEach((recordId, round) -> {
            if (round != null && round.getResultTypeId() != null) {
                currentResultNames.put(recordId, roundResultNames.get(round.getResultTypeId()));
            }
        });
        List<ProjectElectionCandidateVo> result = new ArrayList<>();
        for (XhyDeclareElectionSubjectRef ref : refs) {
            XhyProjectDeclareRecordBo record = records.get(ref.getRecordId());
            if (record == null) {
                continue;
            }
            ProjectElectionCandidateVo row = new ProjectElectionCandidateVo();
            row.setSubjectId(ref.getSubjectId());
            row.setRecordId(record.getId());
            row.setDeclareNo(record.getRecordNo());
            row.setProjectName(record.getProjectName());
            row.setDeclarer(record.getDeclarer());
            row.setProjectTypeId(record.getProjectTypeId());
            row.setResultTypeId(ref.getResultTypeIdSnapshot());
            row.setResultTypeName(ref.getResultTypeNameSnapshot());
            row.setResultTypeNameSnapshot(ref.getResultTypeNameSnapshot());
            if (Boolean.TRUE.equals(ref.getResultModified())) {
                row.setResultTypeNameAfterEdit(currentResultNames.get(record.getId()));
            }
            row.setSortOrder(ref.getSortOrder());
            row.setProcessId(record.getProcessId());
            row.setEliminated(Boolean.TRUE.equals(record.getFlowEliminated()));
            row.setProcessStatus(Boolean.TRUE.equals(record.getFlowEliminated()) ? -2 : record.getStatus());
            XhyExpertReviewRoundBo round = rounds.get(record.getId());
            if (round != null) {
                row.setRoundId(round.getId());
                row.setRoundStatus(round.getStatus());
                row.setExpertScore(round.getSummaryScore());
                row.setFinalScore(round.getSummaryScore());
            }
            result.add(row);
        }
        return result;
    }


    private static class CandidateSeed {
        private final XhyProjectDeclareRecordBo record;
        private final XhyProjectExpertGroupRecordBo groupRecord;
        private final XhyProjectDeclarationResultTypeBo resultTypeSnapshot;
        private Long subjectId;

        private CandidateSeed(XhyProjectDeclareRecordBo record, XhyProjectExpertGroupRecordBo groupRecord, XhyProjectDeclarationResultTypeBo resultTypeSnapshot) {
            this.record = record;
            this.groupRecord = groupRecord;
            this.resultTypeSnapshot = resultTypeSnapshot;
        }

        private Long resultTypeId() {
            if (groupRecord != null) {
                return groupRecord.getRoundInfo() == null ? null : groupRecord.getRoundInfo().getResultTypeId();
            }
            return resultTypeSnapshot == null ? null : resultTypeSnapshot.getId();
        }

        private String resultTypeName() {
            if (groupRecord != null) {
                return groupRecord.getRoundInfo() == null ? null : groupRecord.getRoundInfo().getResultLabel();
            }
            return resultTypeSnapshot == null ? null : resultTypeSnapshot.getName();
        }
    }
}
