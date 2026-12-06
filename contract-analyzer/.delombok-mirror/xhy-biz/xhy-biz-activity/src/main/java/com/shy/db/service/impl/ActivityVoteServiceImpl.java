package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.dao.XhyActivityTaskMapper;
import com.shy.db.dto.ActivityVoteGroupOptionDto;
import com.shy.db.dto.ActivityVoteLaunchDto;
import com.shy.db.entity.XhyActivity;
import com.shy.db.entity.XhyActivityTask;
import com.shy.db.entity.XhyTask;
import com.shy.db.service.ActivityService;
import com.shy.db.service.ActivityVoteService;
import com.shy.db.service.SignUpDelegateService;
import com.shy.db.service.TaskService;
import com.shy.db.service.VoteService;
import com.shy.db.spi.signup.ActivityVoteAttendeeBo;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.ActivityVoteExecutorVo;
import com.shy.db.vo.ActivityVoteLaunchResultVo;
import com.shy.db.vo.ActivityVoteTaskVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 活动表决服务实现。
 * <p>
 * 事务边界：只把"建任务 + 落关联 + 批量补名单"放进编程式短事务；
 * 通知一律在事务提交后发（对齐"通知类副作用提交后发、外部调用移出事务"两条红线）。
 * </p>
 */
@Service
public class ActivityVoteServiceImpl implements ActivityVoteService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityVoteServiceImpl.class);
    /**
     * 本域自己的 Mapper：活动任务关联表
     */
    @Autowired
    private XhyActivityTaskMapper activityTaskMapper;
    /**
     * 活动数据走本域 Service（不直接注入 XhyActivityMapper）
     */
    @Autowired
    private ActivityService activityService;
    @Autowired
    private SignUpDelegateService signUpDelegateService;
    @Autowired
    private VoteService voteService;
    @Autowired
    private TaskService taskService;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Override
    public Map<String, Object> pageTasks(Integer shId, Integer activityId, Integer page, Integer size) {
        AssertUtils.error(shId == null || activityId == null, "活动不能为空");
        ZPExample example = new ZPExample(XhyActivityTask.class);
        example.and().andEqualTo("shId", shId).andEqualTo("activityId", activityId).andEqualTo("deleted", false);
        example.setOrderByClause("create_time desc");
        // 分页参数由 Controller 的 defaultValue 兜底（page=1 / size=10）
        PageHelper.startPage(page, size);
        List<XhyActivityTask> refs = activityTaskMapper.selectByExample(example);
        int total = (int) PageInfo.of(refs).getTotal();
        Map<Long, XhyTask> taskMap = taskService.getTaskMapByIds(shId, refs.stream().map(XhyActivityTask::getTaskId).filter(Objects::nonNull).collect(Collectors.toList()));
        List<ActivityVoteTaskVo> list = 
        // 任务被单独删除（关联还在）时不展示，避免点进去 404
        refs.stream().map(ref -> taskMap.get(ref.getTaskId())).filter(Objects::nonNull).map(this::toTaskVo).collect(Collectors.toList());
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    @Override
    public List<ActivityVoteGroupOptionDto> listGroupOptions(Integer shId, Integer activityId) {
        AssertUtils.error(shId == null || activityId == null, "活动不能为空");
        List<ActivityVoteGroupOptionDto> options = voteService.listActivityVoteGroupOptions(shId);
        if (CollUtil.isEmpty(options)) {
            return Collections.emptyList();
        }
        List<Long> groupIds = options.stream().map(ActivityVoteGroupOptionDto::getGroupId).filter(Objects::nonNull).collect(Collectors.toList());
        if (groupIds.isEmpty()) {
            return Collections.emptyList();
        }
        // 已被任一活动用作 Live 现场表决的分组从下拉剔除：两套链路都会改分组时间/开关，混用会互相干扰
        Set<Long> liveBoundGroupIds = activityService.getByVoteGroups(shId, groupIds).stream().map(XhyActivity::getVoteClassification).filter(Objects::nonNull).collect(Collectors.toSet());
        return options.stream().filter(option -> !liveBoundGroupIds.contains(option.getGroupId())).collect(Collectors.toList());
    }

    @Override
    public ActivityVoteLaunchResultVo launch(Integer shId, ActivityVoteLaunchDto dto) {
        AssertUtils.error(dto == null || dto.getActivityId() == null || dto.getGroupId() == null, "活动或表决分组不能为空");
        // 结束时间必须还未来临：否则一发起就是已结束任务，代表点进来也无法表决
        AssertUtils.error(dto.getEndTime() == null || !dto.getEndTime().after(new Date()), "结束时间必须晚于当前时间");
        XhyActivity activity = getActivity(shId, dto.getActivityId());
        AssertUtils.error(activity.getOrgId() == null || activity.getOrgId() <= 0, "该活动未开启参会会员，无法发起表决");
        // 前端下拉已过滤，这里再做一次服务端校验：防绕过前端选到"按组织架构限定 / 已用于 Live / 无事项"的分组
        boolean groupAllowed = listGroupOptions(shId, dto.getActivityId()).stream().anyMatch(option -> Objects.equals(option.getGroupId(), dto.getGroupId()));
        AssertUtils.error(!groupAllowed, "该表决分组不可用于活动表决");
        // 名单快照：已报名参会代表（按会员去重）必须在事务外算好，事务里只做写
        List<Long> attendeeUserIds = resolveAttendeeUserIds(shId, dto.getActivityId().longValue());
        AssertUtils.error(attendeeUserIds.isEmpty(), "当前活动暂无已报名的参会代表，无法发起表决");
        Long taskId = transactionTemplate.execute(status -> {
            Long newTaskId = voteService.launchActivityVoteTask(shId, dto.getGroupId(), dto.getTitle(), dto.getStartTime(), dto.getEndTime(), dto.getHandSigned(), dto.getNoAbstain(), dto.getNeedVoteNote(), attendeeUserIds);
            insertRef(shId, dto.getActivityId(), newTaskId);
            return newTaskId;
        });
        ActivityVoteLaunchResultVo result = new ActivityVoteLaunchResultVo();
        result.setTaskId(taskId);
        result.setAttendeeCount(attendeeUserIds.size());
        // 默认给名单发通知（老前端不传该字段）；显式传 false 才跳过，跳过与"发送失败"分开返回
        boolean notify = !Boolean.FALSE.equals(dto.getNotifyAttendees());
        result.setNoticeSkipped(!notify);
        // 通知按任务维度发（type=TASK、link_id=executorId），任务详情「通知记录」能看到
        result.setNoticeSent(notify && sendNotice(shId, taskId, attendeeUserIds));
        return result;
    }

    @Override
    public ActivityVoteLaunchResultVo syncAttendees(Integer shId, Long taskId, Boolean notify) {
        AssertUtils.error(shId == null || taskId == null, "表决任务不能为空");
        Long activityId = activityTaskMapper.selectActivityIdByTask(shId, taskId);
        AssertUtils.error(activityId == null, "表决任务不存在");
        XhyTask task = taskService.taskDetail(taskId);
        AssertUtils.error(task == null || Boolean.TRUE.equals(task.getDeleted()) || !Objects.equals(task.getShId(), shId), "表决任务不存在");
        // 已结束的任务不再补人：补进去也投不了，还会把"应投人数"算进已结束的任务里
        AssertUtils.error(task.getEndTime() != null && !new Date().before(task.getEndTime()), "表决任务已结束，无法同步");
        List<Long> attendeeUserIds = resolveAttendeeUserIds(shId, activityId);
        AssertUtils.error(attendeeUserIds.isEmpty(), "当前活动暂无已报名的参会代表，无法同步");
        // 差集：只把新报名的人补进名单（先算好，通知只发给这些人，避免重复打扰老名单）
        Set<Long> existsUserIds = taskService.getTaskExecutorList(shId, taskId).stream().map(TaskExecutorVo::getSubjectId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<Long> addedUserIds = attendeeUserIds.stream().filter(userId -> !existsUserIds.contains(userId)).collect(Collectors.toList());
        transactionTemplate.executeWithoutResult(status -> {
            if (addedUserIds.isEmpty()) {
                return;
            }
            int addedCount = taskService.batchAddUserTaskExecutors(shId, taskId, addedUserIds);
            // 应投人数 = 现有有效执行人 + 本次新增（有效性口径与任务详情页一致：0/1 状态）
            voteService.updateActivityVoteLimit(shId, task.getLinkId(), existsUserIds.size() + addedCount);
        });
        ActivityVoteLaunchResultVo result = new ActivityVoteLaunchResultVo();
        result.setTaskId(taskId);
        result.setAddedCount(addedUserIds.size());
        result.setAttendeeCount(existsUserIds.size() + addedUserIds.size());
        // 默认通知新增的人（老前端不传该字段）；没有新增时不发，也不算"跳过"
        boolean needNotify = !Boolean.FALSE.equals(notify);
        result.setNoticeSkipped(!needNotify && !addedUserIds.isEmpty());
        result.setNoticeSent(addedUserIds.isEmpty() || (needNotify && sendNotice(shId, taskId, addedUserIds)));
        return result;
    }

    @Override
    public Map<String, Object> pageTaskExecutors(Integer shId, Long taskId, Integer executeStatus, String keyword, Integer page, Integer size) {
        AssertUtils.error(shId == null || taskId == null, "表决任务不能为空");
        // 先按关联反查活动：既校验任务归属，也给"报名行回填单位/身份"定位活动
        Long activityId = activityTaskMapper.selectActivityIdByTask(shId, taskId);
        AssertUtils.error(activityId == null, "表决任务不存在");
        // 活动表决名单来自报名，任务必然是"有报名配置"时创建的；缺配置属异常数据，直接拒绝
        AssertUtils.error(!signUpDelegateService.hasSignUpConfig(shId, activityId), "活动报名配置不存在");
        // 第 1 步：关键字命中哪些 userId（只查报名行的姓名/单位名称）；没命中直接返回空页
        List<Long> matchedUserIds = null;
        if (keyword != null && !keyword.trim().isEmpty()) {
            matchedUserIds = signUpDelegateService.listAttendeeUserIdsByKeyword(shId, activityId, keyword);
            if (CollUtil.isEmpty(matchedUserIds)) {
                Map<String, Object> empty = new HashMap<>(2);
                empty.put("list", Collections.emptyList());
                empty.put("total", 0);
                return empty;
            }
        }
        // 第 2 步：分页查任务执行人（只查任务执行人 + 完成人，不 join 报名表）；
        // 分页参数由 Controller 的 defaultValue 兜底（page=1 / size=10）
        PageHelper.startPage(page, size);
        List<ActivityVoteExecutorVo> list = activityTaskMapper.selectVoteTaskExecutorPage(shId, taskId, executeStatus, matchedUserIds);
        int total = (int) PageInfo.of(list).getTotal();
        // 第 3 步：按本页 userId 批量补报名信息（单位名称 / 会员等级 / 手机号），一次 IN 查询
        if (CollUtil.isNotEmpty(list)) {
            List<Long> userIds = list.stream().map(ActivityVoteExecutorVo::getSubjectId).filter(Objects::nonNull).distinct().collect(Collectors.toList());
            Map<Long, ActivityVoteAttendeeBo> attendeeMap = new LinkedHashMap<>();
            // SPI 已按"单位代表优先、报名时间最近"排序，每个 userId 的第一条就是要展示的那条
            for (ActivityVoteAttendeeBo attendee : signUpDelegateService.listAttendeesByUserIds(shId, activityId, userIds)) {
                attendeeMap.putIfAbsent(attendee.getUserId(), attendee);
            }
            for (ActivityVoteExecutorVo vo : list) {
                fillAttendeeDisplay(vo, attendeeMap.get(vo.getSubjectId()));
            }
        }
        Map<String, Object> result = new HashMap<>(2);
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    /**
     * 用报名行覆盖展示口径。名单查询已收口成两类人，这里按"是否有单位代表标记"分流：
     * 单位代表 → 执行主体=单位名称、会员身份=会员等级；个人会员 → 本人姓名 + 本人会员等级；
     * 等级缺失时退回「单位会员」/「个人会员」，没有报名行（报名被删等异常数据）保留默认的「用户」。
     */
    private void fillAttendeeDisplay(ActivityVoteExecutorVo vo, ActivityVoteAttendeeBo attendee) {
        if (attendee == null) {
            return;
        }
        // 报名行 id 一并返回，方便按 id 去 xhy_sign_up_user / 报名相关表查数据
        vo.setSignUserId(attendee.getSignUserId());
        if (Boolean.TRUE.equals(attendee.getCompanyDelegate())) {
            vo.setMemberIdentity(firstNonBlank(attendee.getMemberLevelName(), "单位会员"));
            vo.setMemberType(2);
            vo.setMemberName(firstNonBlank(attendee.getCompanyName(), attendee.getUserName(), vo.getMemberName()));
        } else {
            vo.setMemberIdentity(firstNonBlank(attendee.getMemberLevelName(), "个人会员"));
            vo.setMemberType(1);
            vo.setMemberName(firstNonBlank(attendee.getUserName(), vo.getMemberName()));
        }
        vo.setPersonName(firstNonBlank(attendee.getUserName(), vo.getPersonName()));
        vo.setPersonMobile(firstNonBlank(attendee.getMobile(), vo.getPersonMobile()));
        // 单位代表但报名快照里单位名称为空时，退回代表姓名，避免执行主体出现空单元格
        if (vo.getMemberName() == null || vo.getMemberName().trim().isEmpty()) {
            vo.setMemberName(vo.getPersonName());
        }
    }

    /**
     * 取第一个非空字符串（去首尾空白后判断），都没有返回 null
     */
    private String firstNonBlank(String... values) {
        if (values == null) {
            return null;
        }
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value;
            }
        }
        return null;
    }

    /**
     * 取活动并校验归属（活动数据走本域 ActivityService，不直接注入活动 Mapper）
     */
    private XhyActivity getActivity(Integer shId, Integer activityId) {
        XhyActivity activity = activityService.getById(activityId);
        AssertUtils.error(activity == null || !Objects.equals(activity.getShId(), shId) || !Objects.equals(activity.getDeleted(), 0), "活动不存在");
        return activity;
    }

    /**
     * 取已报名参会代表并去重成 userId 列表。
     * <p>先去重键（同一会员多账号/多条报名只算一张票），再按 userId 兜底
     * （同一人可能既是单位代表又是个人会员，不能让一个人拿两张票）。</p>
     */
    private List<Long> resolveAttendeeUserIds(Integer shId, Long activityId) {
        List<ActivityVoteAttendeeBo> attendees = signUpDelegateService.listRegisteredAttendees(shId, activityId);
        if (CollUtil.isEmpty(attendees)) {
            return Collections.emptyList();
        }
        // 同一会员多条记录：优先单位指定代表，其次报名时间最近的
        Comparator<ActivityVoteAttendeeBo> orderByDelegateThenRegisterTime = Comparator.comparing((ActivityVoteAttendeeBo bo) -> Boolean.TRUE.equals(bo.getCompanyDelegate())).reversed().thenComparing(ActivityVoteAttendeeBo::getRegistrationTime, Comparator.nullsLast(Comparator.<Date>reverseOrder()));
        Map<String, ActivityVoteAttendeeBo> byMember = attendees.stream().filter(bo -> bo.getUserId() != null && bo.getDedupeKey() != null).sorted(orderByDelegateThenRegisterTime).collect(Collectors.toMap(ActivityVoteAttendeeBo::getDedupeKey, bo -> bo, (first, second) -> first, LinkedHashMap::new));
        Set<Long> seenUserIds = new HashSet<>();
        return byMember.values().stream().map(ActivityVoteAttendeeBo::getUserId).filter(seenUserIds::add).collect(Collectors.toList());
    }

    private void insertRef(Integer shId, Integer activityId, Long taskId) {
        XhyActivityTask ref = new XhyActivityTask();
        ref.setId(SequenceUtils.getLongSequence());
        ref.setShId(shId);
        ref.setActivityId(activityId);
        ref.setTaskId(taskId);
        ref.setCreateTime(new Date());
        ref.setDeleted(false);
        activityTaskMapper.insertSelective(ref);
    }

    /**
     * 通知本次名单里的参会代表：按任务执行人记录发（任务通知口径，type=TASK、link_id=executorId），
     * 这样任务详情「通知记录」能查到，点击跳转与其它任务通知一致。
     * <p>通知失败不影响发起/同步结果：只记日志，由前端提示"可手动重发"。</p>
     */
    private boolean sendNotice(Integer shId, Long taskId, List<Long> userIds) {
        if (CollUtil.isEmpty(userIds)) {
            return true;
        }
        try {
            taskService.noticeVoteAttendees(shId, taskId, userIds);
            return true;
        } catch (Exception e) {
            log.warn("活动表决通知发送失败，shId={}, taskId={}, userIds={}", shId, taskId, userIds, e);
            return false;
        }
    }

    private ActivityVoteTaskVo toTaskVo(XhyTask task) {
        ActivityVoteTaskVo vo = new ActivityVoteTaskVo();
        vo.setTaskId(task.getId());
        // 分组 id 由任务自身关联推出（link_type=51 时 link_id 即表决分组），关联表不再冗余
        vo.setGroupId(task.getLinkId());
        vo.setTitle(task.getTitle());
        vo.setStartTime(task.getStartTime());
        vo.setEndTime(task.getEndTime());
        return vo;
    }
}
