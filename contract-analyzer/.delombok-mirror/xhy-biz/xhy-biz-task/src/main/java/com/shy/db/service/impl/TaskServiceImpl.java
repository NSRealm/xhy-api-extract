package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.enums.SystemMessageTypeEnum;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.dao.XhyTaskExecutorMapper;
import com.shy.db.dao.XhyTaskMapper;
import com.shy.db.dto.TaskStatDto;
import com.shy.db.entity.*;
import com.shy.db.enums.ReceiptSendTypeEnum;
import com.shy.db.service.*;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.NoticeBatchResultVo;
import com.shy.db.vo.ReceiptVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shy.db.service.MemberUserService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description 会员任务服务类
 * @createTime 2025年01月07日 10:36:00
 */
@Service
public class TaskServiceImpl implements TaskService {

    private static final int EXECUTE_TYPE_USER = 0;
    private static final int EXECUTE_TYPE_MEMBER = 1;
    private static final int EXECUTE_TYPE_OFFER = 2;
    private static final int EXECUTE_TYPE_BRANCH = 3;
    private static final int EXECUTE_TYPE_USER_GROUP = 4;
    private static final int EXECUTE_TYPE_EXPERT_GROUP = 5;

    private static final int SUBJECT_TYPE_MEMBER = 1;
    private static final int SUBJECT_TYPE_OFFER = 2;
    private static final int SUBJECT_TYPE_USER = 3;

    @Autowired
    private XhyTaskMapper taskMapper;
    @Autowired
    private MemberUserService MemberUserService;

    @Autowired
    private XhyTaskExecutorMapper executionMapper;
    @Autowired
    private OrganizationService organizationService;
    @Autowired
    private MemberUserService memberUserService;
    @Autowired
    private MemberService memberService;
    @Autowired
    private MemberOfferService memberOfferService;
    @Autowired
    private ProcessTemplateService processTemplateService;
    @Autowired
    private LoginService loginService;
    @Autowired
    private SubscribeTemplateService subscribeTemplateService;
    @Autowired
    private MessageService messageService;

    @Override
    public Map<String, Object> taskList(Integer shId, String title, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<XhyTask> tasks = getTasks(shId, title);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(tasks).getTotal()));
        map.put("list", tasks);
        return map;
    }

    private List<XhyTask> getTasks(Integer shId, String title) {
        return taskMapper.selectTaskListExcludeDeclareLinkedVote(shId,
                StringUtils.isBlank(title) ? null : title,
                SystemMessageTypeEnum.MESSAGE_VOTE.getType());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createTask(XhyTask task) {
        checkTaskCreate(task);
        Long targetId = getTaskTargetId(task);
        AssertUtils.error(targetId == null, "请选择需要完成任务的执行对象");
        prepareTaskForInsert(task, targetId);
        taskMapper.insertSelective(task);
        insertExecutors(task, resolveExecutors(task));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUserTask(XhyTask task, List<Long> userIds) {
        AssertUtils.error(userIds == null || userIds.isEmpty(), "请选择任务执行人");
        task.setExecuteType(EXECUTE_TYPE_USER);
        prepareTaskForInsert(task, getTaskTargetId(task));
        taskMapper.insertSelective(task);
        insertExecutors(task, userIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .map(userId -> new TaskSubject(userId, SUBJECT_TYPE_USER))
                .collect(Collectors.toList()));
    }

    @Override
    public List<TaskExecutorVo> getTaskExecutorList(Integer shId, Long taskId) {
        if (shId == null || taskId == null) {
            return Collections.emptyList();
        }
        return executionMapper.getExecutorList(shId, taskId, null, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUserTaskExecutor(Long taskId, Long userId) {
        AssertUtils.error(taskId == null || userId == null, "任务或用户不能为空");
        XhyTask task = taskMapper.selectByPrimaryKey(taskId);
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "任务不存在");
        AssertUtils.error(!Objects.equals(task.getExecuteType(), EXECUTE_TYPE_USER), "仅用户任务支持追加投票人");
        boolean activeExists = getTaskExecutorList(task.getShId(), taskId).stream()
                .anyMatch(executor -> Objects.equals(executor.getSubjectId(), userId)
                        && !Integer.valueOf(-1).equals(executor.getExecuteStatusCode()));
        AssertUtils.error(activeExists, "该用户已在任务名单");
        XhyTaskExecutor executor = new XhyTaskExecutor();
        executor.setId(SequenceUtils.getLongSequence());
        executor.setShId(task.getShId());
        executor.setTaskId(taskId);
        executor.setSubjectId(userId);
        executor.setSubjectType(SUBJECT_TYPE_USER);
        executor.setExecuteStatus(0);
        executor.setDeleted(false);
        executor.setCreateTime(new Date());
        executionMapper.insertSelective(executor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserTaskExecutorStatus(Long taskId, Long userId, Integer executeStatus) {
        AssertUtils.error(taskId == null || userId == null || executeStatus == null, "任务、用户或状态不能为空");
        XhyTaskExecutor update = new XhyTaskExecutor();
        update.setExecuteStatus(executeStatus);
        update.setUpdateTime(new Date());
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andEqualTo("taskId", taskId)
                .andEqualTo("subjectId", userId)
                .andEqualTo("subjectType", SUBJECT_TYPE_USER)
                .andEqualTo("deleted", false)
                .andIn("executeStatus", Arrays.asList(0, 1));
        executionMapper.updateByExampleSelective(update, example);
    }

    private void checkTaskCreate(XhyTask task) {
        AssertUtils.error(task == null, "任务不能为空");
        AssertUtils.error(Objects.equals(task.getLinkType(), SystemMessageTypeEnum.MEMBER_FEE_NOTICE.getType())
                && !Objects.equals(task.getExecuteType(), EXECUTE_TYPE_MEMBER), "会费缴纳任务只能选择会员大会");
        AssertUtils.error(!Arrays.asList(EXECUTE_TYPE_MEMBER, EXECUTE_TYPE_OFFER, EXECUTE_TYPE_BRANCH,
                EXECUTE_TYPE_USER_GROUP, EXECUTE_TYPE_EXPERT_GROUP).contains(task.getExecuteType()), "执行对象类型不支持");
    }

    private void prepareTaskForInsert(XhyTask task, Long targetId) {
        task.setCreateTime(new Date());
        task.setDeleted(false);
        if (task.getId() == null) {
            task.setId(SequenceUtils.getLongSequence());
        }
        if (targetId != null) {
            task.setTargetId(targetId);
            if (task.getOrgId() == null && targetId <= Integer.MAX_VALUE) {
                task.setOrgId(targetId.intValue());
            }
        }
    }

    private Long getTaskTargetId(XhyTask task) {
        if (task.getTargetId() != null) {
            return task.getTargetId();
        }
        return task.getOrgId() == null ? null : task.getOrgId().longValue();
    }

    private List<TaskSubject> resolveExecutors(XhyTask task) {
        Long targetId = getTaskTargetId(task);
        if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_MEMBER)) {
            List<XhyMember> memberList = organizationService.getMemberList(task.getShId(), targetId.intValue());
            AssertUtils.error(memberList.isEmpty(), "创建任务失败，组织架构下无成员");
            return memberList.stream()
                    .map(XhyMember::getId)
                    .filter(Objects::nonNull)
                    .map(memberId -> new TaskSubject(memberId, SUBJECT_TYPE_MEMBER))
                    .collect(Collectors.toList());
        }
        if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_OFFER)) {
            List<XhyMemberOffer> offerList = organizationService.getMemberOfferList(task.getShId(), targetId.intValue());
            AssertUtils.error(offerList.isEmpty(), "创建任务失败，组织架构下无任职成员");
            return offerList.stream()
                    .map(XhyMemberOffer::getId)
                    .filter(Objects::nonNull)
                    .map(offerId -> new TaskSubject(offerId, SUBJECT_TYPE_OFFER))
                    .collect(Collectors.toList());
        }
        if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_BRANCH)) {
            List<XhyMemberOffer> offerList = memberOfferService.getByBranchId(task.getShId(), targetId.intValue());
            offerList = offerList.stream()
                    .filter(offer -> Objects.equals(offer.getOfferStatus(), 1))
                    .collect(Collectors.toList());
            AssertUtils.error(offerList.isEmpty(), "创建任务失败，分支机构下无在任任职成员");
            return offerList.stream()
                    .map(XhyMemberOffer::getId)
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(offerId -> new TaskSubject(offerId, SUBJECT_TYPE_OFFER))
                    .collect(Collectors.toList());
        }
        if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_USER_GROUP)
                || Objects.equals(task.getExecuteType(), EXECUTE_TYPE_EXPERT_GROUP)) {
            List<Long> userIds = processTemplateService.findUserByGroupId(task.getShId(), targetId);
            AssertUtils.error(userIds == null || userIds.isEmpty(), "创建任务失败，用户组下无成员");
            return userIds.stream()
                    .filter(Objects::nonNull)
                    .map(userId -> new TaskSubject(userId, SUBJECT_TYPE_USER))
                    .collect(Collectors.toList());
        }
        return Collections.emptyList();
    }

    private void insertExecutors(XhyTask task, List<TaskSubject> subjects) {
        AssertUtils.error(subjects == null || subjects.isEmpty(), "创建任务失败，执行人为空");
        Date now = new Date();
        List<XhyTaskExecutor> executorList = subjects.stream()
                .filter(subject -> subject.getSubjectId() != null && subject.getSubjectType() != null)
                .collect(Collectors.collectingAndThen(Collectors.toMap(
                        subject -> subject.getSubjectType() + "_" + subject.getSubjectId(),
                        subject -> subject,
                        (oldValue, newValue) -> oldValue,
                        LinkedHashMap::new
                ), map -> new ArrayList<>(map.values())))
                .stream()
                .map(subject -> {
                    XhyTaskExecutor executor = new XhyTaskExecutor();
                    executor.setId(SequenceUtils.getLongSequence());
                    executor.setShId(task.getShId());
                    executor.setTaskId(task.getId());
                    executor.setSubjectId(subject.getSubjectId());
                    executor.setSubjectType(subject.getSubjectType());
                    executor.setExecuteStatus(0);
                    executor.setDeleted(false);
                    executor.setCreateTime(now);
                    return executor;
                }).collect(Collectors.toList());
        AssertUtils.error(executorList.isEmpty(), "创建任务失败，执行人为空");
        executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList);
    }

    @Override
    public Map<String, Object> myTaskList(Integer shId, Long userId, Integer executeStatus, String taskType,
                                          Boolean supportProjectDifferenceElection, Integer page, Integer size) {
        ZpLogin login = loginService.getByUserId(userId);
        Long memberId = login == null ? null : login.getMemberId();
        PageHelper.startPage(page, size);
        List<XhyTaskExecutor> executors = executionMapper.selectMyTaskListForUser(shId, userId, memberId,
                executeStatus, taskType, Boolean.TRUE.equals(supportProjectDifferenceElection));
        Map<Long, XhyTask> taskMap = getTaskByIds(executors.stream()
                .map(XhyTaskExecutor::getTaskId)
                .distinct()
                .collect(Collectors.toList()));
        List<Map<String, Object>> list = executors.stream()
                .map(executor -> {
                    XhyTask task = taskMap.get(executor.getTaskId());
                    Map<String, Object> item = new HashMap<>(16);
                    item.put("id", executor.getId());
                    item.put("taskId", executor.getTaskId());
                    item.put("subjectId", executor.getSubjectId());
                    item.put("subjectType", getExecutorSubjectType(executor, task));
                    item.put("executeStatus", executor.getExecuteStatus());
                    item.put("finishTime", executor.getFinishTime());
                    item.put("createTime", executor.getCreateTime());
                    if (task != null) {
                        item.put("title", task.getTitle());
                        item.put("linkType", task.getLinkType());
                        item.put("linkId", task.getLinkId());
                        item.put("executeType", task.getExecuteType());
                        item.put("sourceBizType", getSourceBizType(task));
                        item.put("startTime", task.getStartTime());
                        item.put("endTime", task.getEndTime());
                    }
                    return item;
                })
                .collect(Collectors.toList());
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(executors).getTotal()));
        map.put("list", list);
        return map;
    }

    @Override
    public int countMyTask(Integer shId, Long userId, Boolean supportProjectDifferenceElection) {
        ZpLogin login = loginService.getByUserId(userId);
        Long memberId = login == null ? null : login.getMemberId();
        return executionMapper.countMyPendingTaskForUser(shId, userId, memberId,
                Boolean.TRUE.equals(supportProjectDifferenceElection));
    }

    @Override
    public void updateTakTitle(Long id, String title, Integer shId) {
        requireTask(id, shId);
        updateTakTitle(id, title);
    }

    @Override
    public void updateTakTitle(Long id, String title) {
        taskMapper.updateById(id, "title", title);
    }

    @Override
    public void updateStartTime(Long id, Date startTime, Integer shId) {
        requireTask(id, shId);
        updateStartTime(id, startTime);
    }

    @Override
    public void updateStartTime(Long id, Date startTime) {
        taskMapper.updateById(id, "start_time", startTime);
    }

    @Override
    public void updateEndTime(Long id, Date endTime, Integer shId) {
        requireTask(id, shId);
        updateEndTime(id, endTime);
    }

    @Override
    public void updateEndTime(Long id, Date endTime) {
        taskMapper.updateById(id, "end_time", endTime);
    }

    @Override
    public Map<String, Object> executorList(Integer shId, Long taskId, String memberName, Boolean executeStatus, Integer page, Integer size) {
        PageHelper.startPage(page, size);
        List<TaskExecutorVo> executorList = executionMapper.getExecutorList(shId, taskId, memberName, executeStatus);
        Map<String, Object> map = new HashMap<>(2);
        map.put("total", ((int) PageInfo.of(executorList).getTotal()));
        map.put("list", executorList);
        return map;
    }

    @Override
    public TaskExecutorVo executorDetail(Long executorId, Integer shId) {
        XhyTaskExecutor executor = executorId == null ? null : executionMapper.selectByPrimaryKeyWithTenant(executorId, shId);
        if (executor == null || Boolean.TRUE.equals(executor.getDeleted())) {
            throw new ValidateException("任务接收人不存在");
        }
        return executionMapper.executorDetail(executorId);
    }

    @Override
    public TaskExecutorVo executorDetail(Long executorId){
        return executionMapper.executorDetail(executorId);
    }

    @Override
    public void noticeAll(Integer shId, Long taskId, Integer userType) {
        XhyTask task = taskMapper.selectByPrimaryKeyWithTenant(taskId, shId);
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "任务不存在");
        List<XhyTaskExecutor> unDealExecutor = getUnDealExecutor(shId, taskId);
        if (unDealExecutor.isEmpty()) {
            return;
        }
        noticeExecutors(shId, userType, task, unDealExecutor);
    }

    private void noticeExecutors(Integer shId, Integer userType, XhyTask task, List<XhyTaskExecutor> unDealExecutor) {
        Map<Integer, List<XhyTaskExecutor>> executorMap = unDealExecutor.stream()
                .collect(Collectors.groupingBy(executor -> getExecutorSubjectType(executor, task)));
        noticeUser(shId, executorMap.getOrDefault(SUBJECT_TYPE_USER, Collections.emptyList()));
        noticeOffer(shId, executorMap.getOrDefault(SUBJECT_TYPE_OFFER, Collections.emptyList()));
        noticeMember(shId, userType, executorMap.getOrDefault(SUBJECT_TYPE_MEMBER, Collections.emptyList()));
    }

    private void noticeUser(Integer shId, List<XhyTaskExecutor> unDealExecutor) {
        if (unDealExecutor.isEmpty()) {
            return;
        }
        List<XhyUserMessage> messageList = unDealExecutor.stream().map(executor -> {
            XhyUserMessage message = new XhyUserMessage();
            message.setShId(shId);
            message.setUserId(executor.getSubjectId());
            message.setId(SequenceUtils.getLongSequence());
            message.setType(SystemMessageTypeEnum.TASK.getType());
            message.setTitle(SystemMessageTypeEnum.TASK.getTitle());
            message.setLinkId(executor.getId());
            return message;
        }).collect(Collectors.toList());
        messageService.batchInsert(messageList);
        subscribeTemplateService.batchPush(shId, SystemMessageTypeEnum.TASK.getType(), messageList, 1);
    }

    private void noticeOffer(Integer shId, List<XhyTaskExecutor> unDealExecutor) {
        if (unDealExecutor.isEmpty()) {
            return;
        }
        List<Long> offerIds = unDealExecutor.stream().map(XhyTaskExecutor::getSubjectId).collect(Collectors.toList());
        Map<Long, XhyMemberOffer> offerMap = memberOfferService.getByIds(shId, offerIds).stream()
                .collect(Collectors.toMap(XhyMemberOffer::getId, offer -> offer, (oldValue, newValue) -> oldValue));
        List<XhyUserMessage> messageList = unDealExecutor.stream()
                .map(executor -> {
                    XhyMemberOffer offer = offerMap.get(executor.getSubjectId());
                    if (offer == null || offer.getUserId() == null) {
                        return null;
                    }
                    XhyUserMessage message = new XhyUserMessage();
                    message.setShId(shId);
                    message.setUserId(offer.getUserId());
                    message.setId(SequenceUtils.getLongSequence());
                    message.setType(SystemMessageTypeEnum.TASK.getType());
                    message.setTitle(SystemMessageTypeEnum.TASK.getTitle());
                    message.setLinkId(executor.getId());
                    return message;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (messageList.isEmpty()) {
            return;
        }
        messageService.batchInsert(messageList);
        subscribeTemplateService.batchPush(shId, SystemMessageTypeEnum.TASK.getType(), messageList, 1);
    }

    private void noticeMember(Integer shId, Integer userType, List<XhyTaskExecutor> unDealExecutor) {
        if (unDealExecutor.isEmpty()) {
            return;
        }
        // 同一会员可能有多条执行记录，toMap 必须给合并函数，否则 Duplicate key 直接 500
        Map<Long, Long> memberExecutorIdMap = unDealExecutor.stream()
                .collect(Collectors.toMap(XhyTaskExecutor::getSubjectId, XhyTaskExecutor::getId, (oldValue, newValue) -> oldValue));
        List<XhyUser> userList = memberUserService.getByMemberIds(new ArrayList<>(memberExecutorIdMap.keySet()), userType);

        List<XhyUserMessage> messageList = userList.stream().map(e -> {
            XhyUserMessage message = new XhyUserMessage();
            message.setShId(shId);
            message.setUserId(e.getId());
            message.setId(SequenceUtils.getLongSequence());
            message.setType(SystemMessageTypeEnum.TASK.getType());
            message.setTitle(SystemMessageTypeEnum.TASK.getTitle());
            message.setLinkId(memberExecutorIdMap.get(e.getMemberId()));
            return message;
        }).collect(Collectors.toList());
        messageService.batchInsert(messageList);

        subscribeTemplateService.batchPush(shId, SystemMessageTypeEnum.TASK.getType(), messageList, 1);
    }

    private List<XhyTaskExecutor> getUnDealExecutor(Integer shId, Long taskId) {
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andEqualTo("shId", shId).andEqualTo("taskId", taskId)
                .andEqualTo("executeStatus", 0).andEqualTo("deleted", 0);
        return executionMapper.selectByExample(example);
    }

    @Override
    public void noticeSingle(Integer shId, Long executorId, Integer userType) {
        XhyTaskExecutor executor = executionMapper.selectByPrimaryKeyWithTenant(executorId, shId);
        AssertUtils.error(executor == null || Boolean.TRUE.equals(executor.getDeleted()), "任务接收人不存在");
        XhyTask task = taskMapper.selectByPrimaryKeyWithTenant(executor.getTaskId(), shId);
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()), "任务不存在");
        List<XhyUserMessage> messageList = buildSingleNoticeMessages(shId, executor, task, userType);
        if (messageList.isEmpty()) {
            return;
        }
        messageService.batchInsert(messageList);

        subscribeTemplateService.batchPush(shId, SystemMessageTypeEnum.TASK.getType(), messageList, 1);
    }

    @Override
    public NoticeBatchResultVo noticeBatch(Integer shId, Long taskId, List<Long> executorIds) {
        return noticeBatch(shId, taskId, executorIds, 1);
    }

    @Override
    public int noticeVoteAttendees(Integer shId, Long taskId, List<Long> userIds) {
        if (shId == null || taskId == null || CollUtil.isEmpty(userIds)) {
            return 0;
        }
        List<Long> subjectIds = userIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (subjectIds.isEmpty()) {
            return 0;
        }
        // 活动表决是用户任务（subject_type=3、subject_id=userId），一次查出本次要通知的执行人记录
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andEqualTo("shId", shId).andEqualTo("taskId", taskId)
                .andEqualTo("subjectType", SUBJECT_TYPE_USER)
                .andIn("subjectId", subjectIds).andEqualTo("deleted", 0);
        List<Long> executorIds = executionMapper.selectByExample(example).stream()
                .map(XhyTaskExecutor::getId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (executorIds.isEmpty()) {
            return 0;
        }
        // 复用批量通知：会跳过已完成的人，消息口径与「消息通知」按钮一致；
        // 通道固定 WX（站内+微信、不发短信）：表决发起/补人的自动通知沿用仓库既有惯例，短信另行手动提醒
        NoticeBatchResultVo result = noticeBatch(shId, taskId, executorIds, ReceiptSendTypeEnum.WX.getId());
        return result.getSuccess();
    }

    @Override
    public NoticeBatchResultVo noticeBatch(Integer shId, Long taskId, List<Long> executorIds, Integer sendType) {
        int success = 0;
        int skip = 0;
        if (shId == null || taskId == null || executorIds == null || executorIds.isEmpty()) {
            return batchNoticeResult(success, skip);
        }
        Integer noticeSendType = sendType == null ? 1 : sendType;
        XhyTask task = taskMapper.selectByPrimaryKey(taskId);
        AssertUtils.error(task == null || !Objects.equals(task.getShId(), shId)
                || Boolean.TRUE.equals(task.getDeleted()), "任务不存在");

        List<Long> distinctIds = executorIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (distinctIds.isEmpty()) {
            return batchNoticeResult(success, skip);
        }
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andEqualTo("shId", shId).andEqualTo("taskId", taskId)
                .andIn("id", distinctIds).andEqualTo("deleted", 0);

        // 只留仍待完成的行；不存在 / 已完成 / 不属于本任务的一律计 skip
        List<XhyTaskExecutor> pendingList = executionMapper.selectByExample(example).stream()
                .filter(executor -> Objects.equals(executor.getExecuteStatus(), 0))
                .collect(Collectors.toList());
        skip += distinctIds.size() - pendingList.size();
        if (pendingList.isEmpty()) {
            return batchNoticeResult(success, skip);
        }

        // 接收人按主体类型批量解析（最多 3 次查库），不在循环里逐条查
        Map<Long, List<Long>> receiverMap = resolveBatchNoticeReceivers(shId, task, pendingList);

        List<XhyUserMessage> messageList = new ArrayList<>();
        for (XhyTaskExecutor executor : pendingList) {
            List<Long> receiverIds = receiverMap.get(executor.getId());
            if (receiverIds == null || receiverIds.isEmpty()) {
                skip++;
                continue;
            }
            for (Long receiverId : receiverIds) {
                messageList.add(buildTaskMessage(shId, receiverId, executor.getId()));
            }
            success++;
        }
        if (!messageList.isEmpty()) {
            messageService.batchInsert(messageList);
            subscribeTemplateService.batchPush(shId, SystemMessageTypeEnum.TASK.getType(), messageList, noticeSendType);
        }
        return batchNoticeResult(success, skip);
    }

    private NoticeBatchResultVo batchNoticeResult(int success, int skip) {
        return NoticeBatchResultVo.of(success, skip);
    }

    /**
     * 批量解析接收人：executorId → 接收人 userId 列表；解析不到的不放进 map，由调用方计 skip。
     * 口径与 noticeAll 一致：会员取代表人（userType=1）、任职取任职人、用户取本人。
     */
    private Map<Long, List<Long>> resolveBatchNoticeReceivers(Integer shId, XhyTask task,
                                                             List<XhyTaskExecutor> executorList) {
        Map<Long, List<Long>> receiverMap = new HashMap<>(executorList.size());
        List<XhyTaskExecutor> userExecutorList = new ArrayList<>();
        List<XhyTaskExecutor> offerExecutorList = new ArrayList<>();
        List<XhyTaskExecutor> memberExecutorList = new ArrayList<>();
        for (XhyTaskExecutor executor : executorList) {
            Integer subjectType = getExecutorSubjectType(executor, task);
            if (Objects.equals(subjectType, SUBJECT_TYPE_USER)) {
                userExecutorList.add(executor);
            } else if (Objects.equals(subjectType, SUBJECT_TYPE_OFFER)) {
                offerExecutorList.add(executor);
            } else {
                // 未知主体类型按会员兜底，与单条路径 buildSingleNoticeMessages 保持一致
                memberExecutorList.add(executor);
            }
        }

        // 用户：本人即接收人，无需查库
        for (XhyTaskExecutor executor : userExecutorList) {
            if (executor.getSubjectId() != null) {
                receiverMap.put(executor.getId(), Collections.singletonList(executor.getSubjectId()));
            }
        }

        // 任职：一次取全部 offer（与 noticeOffer 同口径，已软删的任职不再通知）
        if (!offerExecutorList.isEmpty()) {
            List<Long> offerIds = offerExecutorList.stream().map(XhyTaskExecutor::getSubjectId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, XhyMemberOffer> offerMap = offerIds.isEmpty() ? Collections.emptyMap()
                    : memberOfferService.getByIds(shId, offerIds).stream()
                    .collect(Collectors.toMap(XhyMemberOffer::getId, offer -> offer, (oldValue, newValue) -> oldValue));
            for (XhyTaskExecutor executor : offerExecutorList) {
                XhyMemberOffer offer = offerMap.get(executor.getSubjectId());
                if (offer != null && offer.getUserId() != null) {
                    receiverMap.put(executor.getId(), Collections.singletonList(offer.getUserId()));
                }
            }
        }

        // 会员：一次取全部代表人（与 noticeMember 同口径）
        if (!memberExecutorList.isEmpty()) {
            List<Long> memberIds = memberExecutorList.stream().map(XhyTaskExecutor::getSubjectId)
                    .filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, List<Long>> memberUserMap = new HashMap<>(memberIds.size());
            if (!memberIds.isEmpty()) {
                for (XhyUser user : memberUserService.getByMemberIds(memberIds, 1)) {
                    if (user == null || user.getId() == null || user.getMemberId() == null) {
                        continue;
                    }
                    memberUserMap.computeIfAbsent(user.getMemberId(), key -> new ArrayList<>()).add(user.getId());
                }
            }
            for (XhyTaskExecutor executor : memberExecutorList) {
                List<Long> userIds = memberUserMap.get(executor.getSubjectId());
                if (userIds != null && !userIds.isEmpty()) {
                    receiverMap.put(executor.getId(), userIds);
                }
            }
        }
        return receiverMap;
    }

    private List<XhyUserMessage> buildSingleNoticeMessages(Integer shId, XhyTaskExecutor executor, XhyTask task, Integer userType) {
        Integer subjectType = getExecutorSubjectType(executor, task);
        if (Objects.equals(subjectType, SUBJECT_TYPE_USER)) {
            if (executor.getSubjectId() == null) {
                return Collections.emptyList();
            }
            return Collections.singletonList(buildTaskMessage(shId, executor.getSubjectId(), executor.getId()));
        }
        if (Objects.equals(subjectType, SUBJECT_TYPE_OFFER)) {
            XhyMemberOffer offer = memberOfferService.getById(executor.getSubjectId());
            if (offer == null || offer.getUserId() == null) {
                return Collections.emptyList();
            }
            return Collections.singletonList(buildTaskMessage(shId, offer.getUserId(), executor.getId()));
        }
        List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(executor.getSubjectId(), userType);
        if (userList == null || userList.isEmpty()) {
            return Collections.emptyList();
        }
        return userList.stream()
                .filter(Objects::nonNull)
                .map(user -> buildTaskMessage(shId, user.getId(), executor.getId()))
                .collect(Collectors.toList());
    }

    private XhyUserMessage buildTaskMessage(Integer shId, Long userId, Long executorId) {
        XhyUserMessage message = new XhyUserMessage();
        message.setShId(shId);
        message.setUserId(userId);
        message.setId(SequenceUtils.getLongSequence());
        message.setType(SystemMessageTypeEnum.TASK.getType());
        message.setTitle(SystemMessageTypeEnum.TASK.getTitle());
        message.setLinkId(executorId);
        return message;
    }

    @Override
    public Map<Long, XhyTask> getTaskMapByExecutorIds(List<Long> taskExecutorIds) {
        if (taskExecutorIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andIn("id", taskExecutorIds);
        List<XhyTaskExecutor> taskExecutors = executionMapper.selectByExample(example);
        List<Long> taskIds = taskExecutors.stream().map(XhyTaskExecutor::getTaskId).distinct().collect(Collectors.toList());
        Map<Long, XhyTask> taskMap = getTaskByIds(taskIds);
        return taskExecutors.stream().collect(Collectors.toMap(XhyTaskExecutor::getId, e -> taskMap.get(e.getTaskId())));
    }

    @Override
    public List<ReceiptVO> messageRecord(Integer shId, Long executorId) {
        XhyTaskExecutor executor = executionMapper.selectByPrimaryKeyWithTenant(executorId, shId);
        AssertUtils.error(executor == null || Boolean.TRUE.equals(executor.getDeleted()), "任务接收人不存在");
        List<XhyUserMessage> userMessageList = messageService.getByLinkId(shId, executorId, null, null);
        if (userMessageList.isEmpty()) {
            return null;
        }
        XhyTask task = taskMapper.selectByPrimaryKeyWithTenant(executor.getTaskId(), shId);
        XhyMember member = null;
        Map<Long, XhyUser> muMap = new HashMap<>(8);
        if (Objects.equals(getExecutorSubjectType(executor, task), SUBJECT_TYPE_MEMBER)) {
            member = memberService.getMemberById(executor.getSubjectId());
            List<XhyUser> userList = memberUserService.getByMemberIdAndUserType(executor.getSubjectId(), null);
            muMap.putAll(userList.stream().collect(Collectors.toMap(XhyUser::getId, e -> e, (oldValue, newValue) -> oldValue)));
        }
        List<Long> userIds = userMessageList.stream().map(XhyUserMessage::getUserId).distinct().filter(e -> !muMap.containsKey(e))
                .collect(Collectors.toList());
        Map<Long, XhyUser> userMap = MemberUserService.getByIds(userIds);
        muMap.putAll(userMap);
        XhyMember finalMember = member;
        return userMessageList.stream().map(e -> {
            ReceiptVO receiptVO = new ReceiptVO();
            BeanUtils.copyProperties(e, receiptVO);
            XhyUser user = muMap.getOrDefault(e.getUserId(), new XhyUser());
            receiptVO.setUserId(e.getUserId());
            receiptVO.setUsername(user.getUsername());
            receiptVO.setMobile(user.getMobile());
            receiptVO.setUserType(user.getUserType());
            receiptVO.setCompanyJob(user.getCompanyJob());
            String jobName = finalMember == null ? user.getCompanyJob() : finalMember.getJobName();
            receiptVO.setJobName((jobName == null ? "" : jobName) + (user.getUserType() == null || user.getUserType() == 1 ? "" : "联络人"));
            return receiptVO;
        }).collect(Collectors.toList());
    }

    @Override
    public XhyTask taskDetail(Long id, Integer shId) {
        return requireTask(id, shId);
    }

    @Override
    public XhyTask taskDetail(Long id) {
        return taskMapper.selectByPrimaryKey(id);
    }

    @Override
    public String getSourceBizType(Long taskId) {
        XhyTask task = taskMapper.selectByPrimaryKey(taskId);
        return task == null ? null : getSourceBizType(task);
    }

    @Override
    public XhyTaskExecutor getExecutorById(Long executorId) {
        return executorId == null ? null : executionMapper.selectByPrimaryKey(executorId);
    }

    @Override
    public void updateExecutorStatus(Long executorId, Long userId) {
        XhyTaskExecutor executor = executionMapper.selectByPrimaryKey(executorId);
        if (executor == null || executor.getExecuteStatus() == 1) {
            return;
        }
        XhyTask task = taskMapper.selectByPrimaryKey(executor.getTaskId());
        if(task == null){
            return;
        }
        if(task.getStartTime() != null && task.getStartTime().after(new Date())){
            return;
        }
        if(task.getEndTime() != null && task.getEndTime().before(new Date())){
            return;
        }
        executor.setExecuteUser(userId);
        executor.setExecuteStatus(1);
        executor.setFinishTime(new Date());
        executor.setUpdateTime(new Date());
        executionMapper.updateByPrimaryKeySelective(executor);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(List<Long> ids, Integer shId) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyTask.class);
        example.and().andIn("id", ids).andEqualTo("shId", shId).andEqualTo("deleted", 0);
        List<Long> scopedIds = taskMapper.selectByExample(example).stream()
                .map(XhyTask::getId).collect(Collectors.toList());
        if (scopedIds.isEmpty()) {
            return;
        }
        deleteTask(scopedIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTask(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        ZPExample example = new ZPExample(XhyTask.class);
        example.and().andIn("id", ids);
        XhyTask record = new XhyTask();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        taskMapper.updateByExampleSelective(record, example);

        ZPExample ex = new ZPExample(XhyTaskExecutor.class);
        ex.and().andIn("taskId", ids).andEqualTo("deleted", 0);
        XhyTaskExecutor execUpd = new XhyTaskExecutor();
        execUpd.setDeleted(true);
        execUpd.setUpdateTime(new Date());
        executionMapper.updateByExampleSelective(execUpd, ex);
    }

    @Override
    public void batchUpdateExecutorStatus(Integer shId, Long memberId, Integer taskType, Long executeUser) {
        executionMapper.batchUpdateExecutorStatus(shId, memberId, taskType, executeUser);
    }

    private XhyTask requireTask(Long id, Integer shId) {
        XhyTask task = id == null ? null : taskMapper.selectByPrimaryKeyWithTenant(id, shId);
        if (task == null || Boolean.TRUE.equals(task.getDeleted())) {
            throw new ValidateException("任务不存在");
        }
        return task;
    }

    private Map<Long, XhyTask> getTaskByIds(List<Long> taskIds) {
        if (taskIds == null || taskIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyTask.class);
        example.and().andIn("id", taskIds);
        return taskMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyTask::getId, e -> e));
    }

    /**
     * 根据任务id和主体id获取处理人
     * @return
     */
    @Override
    public XhyTaskExecutor getExecutorBySubjectId(Long taskId, Long subjectId){
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andEqualTo("taskId", taskId).andEqualTo("subjectId", subjectId)
                .andEqualTo("deleted", false);
        return executionMapper.selectOneByExample(example);
    }

    /**
     * 根据任务id和主体id更新处理人状态为完成
     * @param taskId 任务id
     * @param subjectId 主体id
     * @param executeUser 完成人userId
     */
    @Override
    public void updateExecutorStatus(Long taskId, Long subjectId, Long executeUser) {
        executionMapper.updateExecutorStatus(taskId, subjectId, executeUser);
    }

    /**
     * 根据主键更新任务信息
     * @param task
     * @return
     */
    @Override
    public int updateTaskWithNull(XhyTask task) {
        return taskMapper.updateByIdWithNull(task);
    }

    /**
     * 统计任务完成情况
     * @return
     */
    @Override
    public List<TaskStatDto> statTask(List<Long> taskIds){
        return executionMapper.statTask(taskIds);
    }

    @Override
    public XhyTaskExecutor getExecutorBySubjectIds(Long taskId, List<Long> subjectIds) {
        if (CollUtil.isEmpty(subjectIds)) {
            return null;
        }
        ZPExample example = new ZPExample(XhyTaskExecutor.class);
        example.and().andEqualTo("taskId", taskId).andIn("subjectId", subjectIds)
                .andEqualTo("deleted", false);
        return executionMapper.selectOneByExample(example);
    }

    @Override
    public XhyTask findTaskByLink(Integer shId, Integer linkType, Long linkId, String sourceBizType) {
        ZPExample example = new ZPExample(XhyTask.class);
        example.and().andEqualTo("shId", shId)
                .andEqualTo("linkType", linkType)
                .andEqualTo("linkId", linkId)
                .andEqualTo("sourceBizType", sourceBizType)
                .andEqualTo("deleted", false);
        return taskMapper.selectByExampleLimitOne(example);
    }

    @Override
    public void completeUserExecutor(Integer shId, Long taskId, Long executorId, Long userId) {
        int updated = executionMapper.completeUserExecutor(shId, taskId, executorId, userId);
        AssertUtils.error(updated != 1, "任务状态已变化，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidateProjectTask(Integer shId, Long taskId) {
        XhyTask task = taskMapper.selectByPrimaryKey(taskId);
        AssertUtils.error(task == null || !Objects.equals(task.getShId(), shId)
                || !Objects.equals(task.getLinkType(), SystemMessageTypeEnum.ELECTION_NOTICE.getType())
                || !Objects.equals(task.getSourceBizType(), SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION),
                "项目差额选举任务不存在");
        invalidateTask(task);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidateFinalCommentTask(Integer shId, Long taskId) {
        XhyTask task = taskMapper.selectByPrimaryKey(taskId);
        AssertUtils.error(task == null || !Objects.equals(task.getShId(), shId)
                || !Objects.equals(task.getLinkType(), SystemMessageTypeEnum.MESSAGE_VOTE.getType())
                || !Objects.equals(task.getSourceBizType(), SOURCE_BIZ_FINAL_COMMENT_VOTE),
                "项目等额表决任务不存在");
        invalidateTask(task);
    }

    private void invalidateTask(XhyTask task) {
        task.setEndTime(new Date());
        task.setUpdateTime(new Date());
        taskMapper.updateByPrimaryKeySelective(task);
        executionMapper.invalidatePendingExecutors(task.getShId(), task.getId());
    }

    private Integer getExecutorSubjectType(XhyTaskExecutor executor, XhyTask task) {
        if (executor != null && executor.getSubjectType() != null) {
            return executor.getSubjectType();
        }
        if (task == null || task.getExecuteType() == null) {
            return SUBJECT_TYPE_MEMBER;
        }
        if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_USER)
                || Objects.equals(task.getExecuteType(), EXECUTE_TYPE_USER_GROUP)
                || Objects.equals(task.getExecuteType(), EXECUTE_TYPE_EXPERT_GROUP)) {
            return SUBJECT_TYPE_USER;
        }
        if (Objects.equals(task.getExecuteType(), EXECUTE_TYPE_OFFER)
                || Objects.equals(task.getExecuteType(), EXECUTE_TYPE_BRANCH)) {
            return SUBJECT_TYPE_OFFER;
        }
        return SUBJECT_TYPE_MEMBER;
    }

    private String getSourceBizType(XhyTask task) {
        if (task == null || task.getLinkId() == null) {
            return null;
        }
        if (Objects.equals(task.getLinkType(), SystemMessageTypeEnum.ELECTION_NOTICE.getType())) {
            return Objects.equals(task.getSourceBizType(), SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION)
                    ? SOURCE_BIZ_PROJECT_DIFFERENCE_ELECTION : null;
        }
        if (!Objects.equals(task.getLinkType(), SystemMessageTypeEnum.MESSAGE_VOTE.getType())) {
            return null;
        }
        // 终评/申报表决由表决侧写入 source_biz_type 冗余字段，task 域不再反查表决域（解除 task -> election 依赖）
        if (Objects.equals(task.getSourceBizType(), SOURCE_BIZ_FINAL_COMMENT_VOTE)) {
            return SOURCE_BIZ_FINAL_COMMENT_VOTE;
        }
        // 活动表决任务：同一套表决表，但名单来自"活动到场参会代表"，task 域按冗余字段区分即可
        if (Objects.equals(task.getSourceBizType(), SOURCE_BIZ_ACTIVITY_VOTE)) {
            return SOURCE_BIZ_ACTIVITY_VOTE;
        }
        return SOURCE_BIZ_NORMAL_VOTE;
    }

    @Override
    public Map<Long, XhyTask> getTaskMapByIds(Integer shId, List<Long> taskIds) {
        if (shId == null || CollUtil.isEmpty(taskIds)) {
            return Collections.emptyMap();
        }
        List<Long> ids = taskIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyMap();
        }
        // 分批查：活动下的任务数通常很少，但活动列表页会一次回填多行，用 BatchExecutor 兜住超长 IN
        return BatchExecutor.batchMap(ids, batch -> {
            ZPExample example = new ZPExample(XhyTask.class);
            example.and().andEqualTo("shId", shId).andIn("id", batch).andEqualTo("deleted", false);
            return taskMapper.selectByExample(example).stream()
                    .collect(Collectors.toMap(XhyTask::getId, task -> task, (oldValue, newValue) -> oldValue));
        });
    }

    @Override
    public List<XhyTask> findTasksByLink(Integer shId, Integer linkType, Long linkId) {
        if (shId == null || linkType == null || linkId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyTask.class);
        example.and().andEqualTo("shId", shId).andEqualTo("linkType", linkType)
                .andEqualTo("linkId", linkId).andEqualTo("deleted", false);
        return taskMapper.selectByExample(example);
    }

    @Override
    public List<XhyTask> findTasksByLinkIds(Integer shId, Integer linkType, List<Long> linkIds) {
        if (shId == null || linkType == null || CollUtil.isEmpty(linkIds)) {
            return Collections.emptyList();
        }
        List<Long> ids = linkIds.stream().filter(Objects::nonNull).distinct().collect(Collectors.toList());
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(XhyTask.class);
        example.and().andEqualTo("shId", shId).andEqualTo("linkType", linkType)
                .andIn("linkId", ids).andEqualTo("deleted", false);
        return taskMapper.selectByExample(example);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int batchAddUserTaskExecutors(Integer shId, Long taskId, List<Long> userIds) {
        AssertUtils.error(taskId == null || CollUtil.isEmpty(userIds), "任务或用户不能为空");
        XhyTask task = taskMapper.selectByPrimaryKey(taskId);
        // 租户、软删、任务类型一起校验：只允许往"用户任务"里补人（与单人版 addUserTaskExecutor 同口径）
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted())
                || !Objects.equals(task.getShId(), shId), "任务不存在");
        AssertUtils.error(!Objects.equals(task.getExecuteType(), EXECUTE_TYPE_USER), "仅用户任务支持追加投票人");

        // 已在名单中的人（未失效）直接跳过，避免同一主体出现两行执行人
        ZPExample existsExample = new ZPExample(XhyTaskExecutor.class);
        existsExample.and().andEqualTo("taskId", taskId).andEqualTo("subjectType", SUBJECT_TYPE_USER)
                .andIn("executeStatus", Arrays.asList(0, 1)).andEqualTo("deleted", false);
        Set<Long> existsUserIds = executionMapper.selectByExample(existsExample).stream()
                .map(XhyTaskExecutor::getSubjectId)
                .collect(Collectors.toSet());
        List<Long> addUserIds = userIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .filter(userId -> !existsUserIds.contains(userId))
                .collect(Collectors.toList());
        if (addUserIds.isEmpty()) {
            return 0;
        }

        Date now = new Date();
        List<XhyTaskExecutor> executorList = addUserIds.stream().map(userId -> {
            XhyTaskExecutor executor = new XhyTaskExecutor();
            executor.setId(SequenceUtils.getLongSequence());
            executor.setShId(shId);
            executor.setTaskId(taskId);
            executor.setSubjectId(userId);
            executor.setSubjectType(SUBJECT_TYPE_USER);
            executor.setExecuteStatus(0);
            executor.setDeleted(false);
            executor.setCreateTime(now);
            return executor;
        }).collect(Collectors.toList());
        executionMapper.batchInsertSelectiveWithoutGeneratedKeys(executorList);
        return executorList.size();
    }

    private static class TaskSubject {
        private final Long subjectId;
        private final Integer subjectType;

        private TaskSubject(Long subjectId, Integer subjectType) {
            this.subjectId = subjectId;
            this.subjectType = subjectType;
        }

        private Long getSubjectId() {
            return subjectId;
        }

        private Integer getSubjectType() {
            return subjectType;
        }
    }

}
