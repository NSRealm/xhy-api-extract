package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.shy.common.dto.FinalCommentVoteUserDto;
import com.shy.common.dto.ProjectElectionResultDto;
import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.dto.VoteRosterInfoDto;
import com.shy.common.dto.VoteRosterUserDto;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.dao.XhyVoteGroupMapper;
import com.shy.db.entity.XhyElectionCommitRecord;
import com.shy.db.entity.XhyElectionUser;
import com.shy.db.entity.XhyTask;
import com.shy.db.entity.XhyUser;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpVote;
import com.shy.db.service.ElectionService;
import com.shy.db.service.ExpertCoreService;
import com.shy.db.service.MessageService;
import com.shy.db.service.TaskService;
import com.shy.db.service.UserService;
import com.shy.db.service.VoteRosterService;
import com.shy.db.service.VoteService;
import com.shy.db.service.support.VoteNoticeSupport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 本次投票名单：等额读任务执行人，差额读选举投票人；增删只动本次投票名单。
 */
@Service
public class VoteRosterServiceImpl implements VoteRosterService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(VoteRosterServiceImpl.class);
    private static final String VOTE_TYPE_EQUAL = "EQUAL";
    private static final String VOTE_TYPE_DIFFERENCE = "DIFFERENCE";
    private static final String SCENE_EXPERT_SIGN = "EXPERT_SIGN";
    private static final Integer SUBJECT_TYPE_USER = 3;
    private static final Integer VOTE_STATUS_PROCESSING = 1;
    @Resource
    private VoteService voteService;
    @Resource
    private ElectionService electionService;
    @Resource
    private TaskService taskService;
    @Resource
    private UserService userService;
    @Resource
    private ExpertCoreService expertCoreService;
    @Resource
    private MessageService messageService;
    @Resource
    private XhyVoteGroupMapper groupMapper;
    @Resource
    private VoteNoticeSupport voteNoticeSupport;

    @Override
    public VoteRosterInfoDto getVoteRosterInfo(Integer shId, String voteType, Long voteId) {
        AssertUtils.error(shId == null || voteId == null, "参数不完整");
        if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(voteType)) {
            return getDifferenceInfo(shId, voteId);
        }
        return getEqualInfo(shId, voteId);
    }

    private VoteRosterInfoDto getEqualInfo(Integer shId, Long voteId) {
        XhyVoteGroup group = voteService.getFinalCommentGroupForRead(shId, voteId);
        AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()), "表决分组不存在");
        XhyTask task = group.getTaskId() == null ? null : taskService.taskDetail(group.getTaskId());
        boolean taskAlive = task != null && !Boolean.TRUE.equals(task.getDeleted());
        List<ZpVote> votes = voteService.getVoteListByGroupId(shId, voteId);
        Set<Long> votedIds = voteService.getFinalCommentVoteUsers(shId, voteId).stream().map(FinalCommentVoteUserDto::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<TaskExecutorVo> executors = taskAlive ? activeUserExecutors(shId, task) : new ArrayList<>();
        Map<Long, Long> executorIdMap = executors.stream().collect(Collectors.toMap(TaskExecutorVo::getSubjectId, TaskExecutorVo::getId, (left, right) -> left));
        Map<Long, Date> lastNoticeMap = executorIdMap.isEmpty() ? new LinkedHashMap<>() : messageService.getLatestNoticeTimeByLinkIds(shId, new ArrayList<>(executorIdMap.values()), SystemMessageTypeEnum.TASK.getType());
        List<VoteRosterUserDto> voters = buildEqualVoters(executors, votedIds, lastNoticeMap);
        VoteRosterInfoDto dto = new VoteRosterInfoDto();
        dto.setVoteType(VOTE_TYPE_EQUAL);
        dto.setVoteId(voteId);
        dto.setTitle(group.getGroupName());
        dto.setEndTime(group.getEndTime());
        dto.setVoters(voters);
        dto.setTotalCount(voters.size());
        int votedCount = (int) voters.stream().filter(item -> Integer.valueOf(1).equals(item.getStatus())).count();
        dto.setVotedCount(votedCount);
        dto.setNotVotedCount(Math.max(voters.size() - votedCount, 0));
        dto.setVoteLimit(group.getVoteLimit());
        dto.setTaskId(taskAlive ? task.getId() : null);
        fillEqualAdjustable(dto, task, votes);
        // 等额与差额统一支持提醒：任务存在且投票仍在进行中才允许通知
        dto.setCanNotify(Boolean.TRUE.equals(dto.getCanAdjust()));
        return dto;
    }

    private List<TaskExecutorVo> activeUserExecutors(Integer shId, XhyTask task) {
        return taskService.getTaskExecutorList(shId, task.getId()).stream().filter(executor -> Objects.equals(executor.getSubjectType(), SUBJECT_TYPE_USER) && executor.getSubjectId() != null && !Integer.valueOf(-1).equals(executor.getExecuteStatusCode())).collect(Collectors.toList());
    }

    private List<VoteRosterUserDto> buildEqualVoters(List<TaskExecutorVo> executors, Set<Long> votedIds, Map<Long, Date> lastNoticeMap) {
        Map<Long, VoteRosterUserDto> voterMap = new LinkedHashMap<>();
        for (TaskExecutorVo executor : executors) {
            VoteRosterUserDto voter = new VoteRosterUserDto();
            voter.setUserId(executor.getSubjectId());
            voter.setUsername(StrUtil.blankToDefault(executor.getMemberName(), executor.getExecutorName()));
            voter.setStatus(votedIds.contains(executor.getSubjectId()) ? 1 : 0);
            voter.setExecutorId(executor.getId());
            voter.setLastNoticeTime(lastNoticeMap.get(executor.getId()));
            voterMap.putIfAbsent(voter.getUserId(), voter);
        }
        return new ArrayList<>(voterMap.values());
    }

    private void fillEqualAdjustable(VoteRosterInfoDto dto, XhyTask task, List<ZpVote> votes) {
        if (task == null || Boolean.TRUE.equals(task.getDeleted())) {
            dto.setCanAdjust(false);
            dto.setMessage("投票任务不存在");
            return;
        }
        if (dto.getEndTime() != null && dto.getEndTime().before(new Date())) {
            dto.setCanAdjust(false);
            dto.setMessage("投票已截止");
            return;
        }
        if (CollUtil.isEmpty(votes)) {
            dto.setCanAdjust(false);
            dto.setMessage("投票事项不存在");
            return;
        }
        boolean allProcessing = votes.stream().allMatch(vote -> Objects.equals(vote.getStatus(), VOTE_STATUS_PROCESSING));
        dto.setCanAdjust(allProcessing);
        dto.setMessage(allProcessing ? null : "投票已结束");
    }

    private VoteRosterInfoDto getDifferenceInfo(Integer shId, Long voteId) {
        ProjectElectionResultDto result = electionService.getProjectElectionResult(shId, voteId);
        AssertUtils.error(result == null, "选举不存在");
        XhyTask task = findElectionTask(shId, voteId);
        boolean taskAlive = task != null && !Boolean.TRUE.equals(task.getDeleted());
        // 差额单人提醒按任务执行人投递；名单仍以选举投票人为准，映射不到的（任务缺失/漂移）不给提醒按钮
        Map<Long, Long> executorIdMap = new LinkedHashMap<>();
        if (taskAlive) {
            for (TaskExecutorVo executor : taskService.getTaskExecutorList(shId, task.getId())) {
                if (Objects.equals(executor.getSubjectType(), SUBJECT_TYPE_USER) && executor.getSubjectId() != null && executor.getId() != null && !Integer.valueOf(-1).equals(executor.getExecuteStatusCode())) {
                    executorIdMap.putIfAbsent(executor.getSubjectId(), executor.getId());
                }
            }
        }
        Map<Long, Date> lastNoticeMap = new LinkedHashMap<>();
        if (!executorIdMap.isEmpty()) {
            lastNoticeMap = messageService.getLatestNoticeTimeByLinkIds(shId, new ArrayList<>(executorIdMap.values()), SystemMessageTypeEnum.TASK.getType());
        }
        List<VoteRosterUserDto> voters = new ArrayList<>();
        for (XhyElectionUser user : electionService.findUsers(shId, voteId)) {
            XhyElectionCommitRecord record = electionService.findRecordByUserId(shId, voteId, user.getUserId());
            VoteRosterUserDto voter = new VoteRosterUserDto();
            voter.setUserId(user.getUserId());
            voter.setUsername(user.getUsername());
            voter.setStatus(record == null ? 0 : 1);
            voter.setVoteTime(record == null ? null : record.getCreateTime());
            voter.setExecutorId(executorIdMap.get(user.getUserId()));
            if (voter.getExecutorId() != null) {
                voter.setLastNoticeTime(lastNoticeMap.get(voter.getExecutorId()));
            }
            voters.add(voter);
        }
        VoteRosterInfoDto dto = new VoteRosterInfoDto();
        dto.setVoteType(VOTE_TYPE_DIFFERENCE);
        dto.setVoteId(voteId);
        dto.setTitle(result.getTitle());
        dto.setEndTime(result.getEndTime());
        dto.setVoters(voters);
        dto.setTotalCount(voters.size());
        int votedCount = (int) voters.stream().filter(item -> Integer.valueOf(1).equals(item.getStatus())).count();
        dto.setVotedCount(votedCount);
        dto.setNotVotedCount(Math.max(voters.size() - votedCount, 0));
        dto.setVoteLimit(voters.size());
        dto.setTaskId(task == null ? null : task.getId());
        dto.setCanNotify(taskAlive && (result.getEndTime() == null || result.getEndTime().after(new Date())));
        if (!taskAlive) {
            dto.setCanAdjust(false);
            dto.setMessage("选举任务不存在");
        } else if (dto.getEndTime() != null && dto.getEndTime().before(new Date())) {
            dto.setCanAdjust(false);
            dto.setMessage("投票已截止");
        } else {
            dto.setCanAdjust(true);
        }
        return dto;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateVoteRoster(VoteRosterAdjustReq req) {
        AssertUtils.error(req == null || req.getShId() == null || req.getVoteId() == null, "参数不完整");
        List<Long> addUserIds = distinct(req.getAddUserIds());
        List<Long> removeUserIds = distinct(req.getRemoveUserIds());
        AssertUtils.error(addUserIds.isEmpty() && removeUserIds.isEmpty(), "请选择要调整的投票人");
        Set<Long> overlap = new HashSet<>(addUserIds);
        overlap.retainAll(removeUserIds);
        AssertUtils.error(!overlap.isEmpty(), "同一人不能同时移出和补充");
        if (VOTE_TYPE_DIFFERENCE.equalsIgnoreCase(req.getVoteType())) {
            updateDifferenceRoster(req.getShId(), req.getVoteId(), addUserIds, removeUserIds, req.getScene());
        } else {
            updateEqualRoster(req.getShId(), req.getVoteId(), addUserIds, removeUserIds, req.getScene());
        }
        log.info("调整本次投票名单 shId={}, voteType={}, voteId={}, scene={}, addUserIds={}, removeUserIds={}", req.getShId(), req.getVoteType(), req.getVoteId(), req.getScene(), addUserIds, removeUserIds);
    }

    private void updateEqualRoster(Integer shId, Long voteId, List<Long> addUserIds, List<Long> removeUserIds, String scene) {
        XhyVoteGroup group = voteService.getFinalCommentGroupForRead(shId, voteId);
        AssertUtils.error(group == null || Boolean.TRUE.equals(group.getDeleted()), "表决分组不存在");
        AssertUtils.error(group.getTaskId() == null, "投票任务不存在");
        XhyTask task = taskService.taskDetail(group.getTaskId());
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "投票任务不存在");
        List<ZpVote> votes = voteService.getVoteListByGroupId(shId, voteId);
        assertEqualAdjustable(group.getEndTime(), votes);
        Set<Long> votedIds = voteService.getFinalCommentVoteUsers(shId, voteId).stream().map(FinalCommentVoteUserDto::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, TaskExecutorVo> activeExecutorMap = taskService.getTaskExecutorList(shId, task.getId()).stream().filter(executor -> Objects.equals(executor.getSubjectType(), SUBJECT_TYPE_USER) && executor.getSubjectId() != null && !Integer.valueOf(-1).equals(executor.getExecuteStatusCode())).collect(Collectors.toMap(TaskExecutorVo::getSubjectId, item -> item, (left, right) -> left));
        for (Long userId : removeUserIds) {
            AssertUtils.error(!activeExecutorMap.containsKey(userId), "该投票人不在本次名单");
            AssertUtils.error(votedIds.contains(userId), "该投票人已投票，不能移出");
        }
        for (Long userId : addUserIds) {
            AssertUtils.error(activeExecutorMap.containsKey(userId), "该用户已在本次投票名单");
            AssertUtils.error(votedIds.contains(userId), "该用户已投过票，不能重复加入");
            validateAssociationUser(shId, userId);
            if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) {
                AssertUtils.error(expertCoreService.getByUserIdAndShId(userId, shId) == null, "会审补充人员必须是协会专家");
            }
        }
        int newCount = activeExecutorMap.size() - removeUserIds.size() + addUserIds.size();
        AssertUtils.error(newCount <= 0, "至少保留 1 名投票人");
        for (Long userId : removeUserIds) {
            taskService.updateUserTaskExecutorStatus(task.getId(), userId, -1);
        }
        for (Long userId : addUserIds) {
            taskService.addUserTaskExecutor(task.getId(), userId);
        }
        Integer voteLimit = group.getVoteLimit();
        if (voteLimit != null && voteLimit > 0) {
            int newLimit = voteLimit + addUserIds.size() - removeUserIds.size();
            AssertUtils.error(newLimit < 1, "至少保留 1 名投票人");
            XhyVoteGroup update = new XhyVoteGroup();
            update.setId(voteId);
            update.setVoteLimit(newLimit);
            groupMapper.updateByPrimaryKeySelective(update);
        }
        // 项目申报等额补人：事务提交后只通知本次新增的人（站内+微信，不发短信）
        voteNoticeSupport.notifyAfterCommit(shId, task.getId(), addUserIds);
    }

    private void updateDifferenceRoster(Integer shId, Long voteId, List<Long> addUserIds, List<Long> removeUserIds, String scene) {
        ProjectElectionResultDto result = electionService.getProjectElectionResult(shId, voteId);
        AssertUtils.error(result == null, "选举不存在");
        AssertUtils.error(result.getEndTime() != null && result.getEndTime().before(new Date()), "投票已截止");
        XhyTask task = findElectionTask(shId, voteId);
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "选举任务不存在");
        Map<Long, XhyElectionUser> userMap = electionService.findUsers(shId, voteId).stream().collect(Collectors.toMap(XhyElectionUser::getUserId, item -> item, (left, right) -> left));
        for (Long userId : removeUserIds) {
            AssertUtils.error(!userMap.containsKey(userId), "该投票人不在本次名单");
            AssertUtils.error(electionService.findRecordByUserId(shId, voteId, userId) != null, "该投票人已投票，不能移出");
        }
        for (Long userId : addUserIds) {
            AssertUtils.error(userMap.containsKey(userId), "该用户已在本次投票名单");
            AssertUtils.error(electionService.findRecordByUserId(shId, voteId, userId) != null, "该用户已投过票，不能重复加入");
            validateAssociationUser(shId, userId);
            if (SCENE_EXPERT_SIGN.equalsIgnoreCase(scene)) {
                AssertUtils.error(expertCoreService.getByUserIdAndShId(userId, shId) == null, "会审补充人员必须是协会专家");
            }
        }
        int newCount = userMap.size() - removeUserIds.size() + addUserIds.size();
        AssertUtils.error(newCount <= 0, "至少保留 1 名投票人");
        for (Long userId : removeUserIds) {
            XhyElectionUser user = userMap.get(userId);
            electionService.deleteElectionUser(user.getId(), shId);
            taskService.updateUserTaskExecutorStatus(task.getId(), userId, -1);
        }
        for (Long userId : addUserIds) {
            XhyElectionUser user = new XhyElectionUser();
            user.setShId(shId);
            user.setElectionId(voteId);
            user.setUserId(userId);
            user.setDeleted(false);
            user.setCreateTime(new Date());
            electionService.saveElectionUser(user);
            taskService.addUserTaskExecutor(task.getId(), userId);
        }
        // 项目申报差额补人：事务提交后只通知本次新增的人（站内+微信，不发短信）
        voteNoticeSupport.notifyAfterCommit(shId, task.getId(), addUserIds);
    }

    private void assertEqualAdjustable(Date endTime, List<ZpVote> votes) {
        AssertUtils.error(endTime != null && endTime.before(new Date()), "投票已截止");
        AssertUtils.error(CollUtil.isEmpty(votes), "投票事项不存在");
        AssertUtils.error(votes.stream().anyMatch(vote -> !Objects.equals(vote.getStatus(), VOTE_STATUS_PROCESSING)), "投票已结束");
    }

    private void validateAssociationUser(Integer shId, Long userId) {
        XhyUser user = userService.getById(userId);
        AssertUtils.error(user == null || Boolean.TRUE.equals(user.getDeleted()), "该用户不存在");
        AssertUtils.error(user.getShId() != null && !Objects.equals(user.getShId(), shId), "该用户不属于当前协会");
    }

    private XhyTask findElectionTask(Integer shId, Long electionId) {
        return taskService.findTaskByLink(shId, SystemMessageTypeEnum.ELECTION_NOTICE.getType(), electionId, TaskService.SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION);
    }

    private List<Long> distinct(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        return ids.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
    }
}
