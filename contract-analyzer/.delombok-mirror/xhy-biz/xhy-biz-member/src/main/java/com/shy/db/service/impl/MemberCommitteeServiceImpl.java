package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.enums.StaticFieldPool;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.mybatis.annotation.DataSource;
import com.shy.common.mybatis.enums.DataSourceType;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.TkChamberBranchMapper;
import com.shy.db.dao.ZpMemberCommitteeLogMapper;
import com.shy.db.dao.ZpMemberCommitteeMapper;
import com.shy.db.entity.TKJob;
import com.shy.db.entity.TkChamberBranch;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.ZpMemberCommittee;
import com.shy.db.entity.ZpMemberCommitteeLog;
import com.shy.db.service.ChamberBranchService;
import com.shy.db.service.ChamberConfigService;
import com.shy.db.service.FormService;
import com.shy.db.service.JobService;
import com.shy.db.service.MemberCommitteeService;
import com.shy.db.service.MemberQueryService;
import com.shy.db.util.MemberOperationUserSupport;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.CommitteeFollowStatusVo;
import com.shy.db.vo.MyCommitteeFollowVo;
import com.shy.db.vo.ZpMyJobMemShipList;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @date 2022/8/12
 * @desc
 */
@Service
public class MemberCommitteeServiceImpl implements MemberCommitteeService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberCommitteeServiceImpl.class);
    @Autowired
    private ZpMemberCommitteeMapper memberCommitteeMapper;
    @Autowired
    private ZpMemberCommitteeLogMapper memberCommitteeLogMapper;
    @Autowired
    private TkChamberBranchMapper chamberBranchMapper;
    @Autowired
    private ChamberBranchService chamberBranchService;
    @Autowired
    private MemberOperationUserSupport memberOperationUserSupport;
    @Autowired
    private MemberQueryService memberQueryService;
    @Autowired
    private FormService formService;
    @Autowired
    private ChamberConfigService chamberConfigService;
    @Autowired
    private JobService jobService;

    @Override
    public List<Integer> getCommitteesByMemberId(Long memberId) {
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        return memberCommitteeMapper.selectByExample(example).stream().map(ZpMemberCommittee::getBranchId).collect(Collectors.toList());
    }

    /**
     * 差量同步（设计说明书-专委会关注功能深化-8166 §4.4）：
     * 只插入新增、只删除移除，未变化的行不更新，因此「关注时间」始终是首次关注时间；
     * 每条真实变化写一条关注/取关记录（§4.5），无变化不写。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCommittees(Integer shId, Long memberId, List<Integer> committees) {
        updateMemberCommittees(shId, memberId, committees, null);
    }

    /**
     * 同上；{@code opUser} 显式传入操作人展示名，异步线程（会员创建后的富数据补齐）必须传，
     * 否则异步线程拿不到请求上下文、只能记「系统」。为空时回退当前登录身份。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCommittees(Integer shId, Long memberId, List<Integer> committees, String opUser) {
        if (shId == null || memberId == null) {
            return;
        }
        Set<Integer> target = committees == null ? Collections.emptySet() : committees.stream().filter(e -> e != null && e > 0).collect(Collectors.toCollection(LinkedHashSet::new));
        Set<Integer> current = getActiveCommitteeIds(shId, memberId);
        List<Integer> toAdd = target.stream().filter(e -> !current.contains(e)).collect(Collectors.toList());
        List<Integer> toRemove = current.stream().filter(e -> !target.contains(e)).collect(Collectors.toList());
        if (toAdd.isEmpty() && toRemove.isEmpty()) {
            return;
        }
        Date now = new Date();
        if (!toRemove.isEmpty()) {
            ZPExample removeExample = new ZPExample(ZpMemberCommittee.class);
            removeExample.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andIn("branchId", toRemove).andEqualTo("deleted", 0);
            ZpMemberCommittee remove = new ZpMemberCommittee();
            remove.setDeleted(true);
            remove.setUpdateTime(now);
            memberCommitteeMapper.updateByExampleSelective(remove, removeExample);
        }
        if (!toAdd.isEmpty()) {
            List<ZpMemberCommittee> addList = toAdd.stream().map(branchId -> {
                ZpMemberCommittee committee = new ZpMemberCommittee();
                committee.setId(SequenceUtils.getLongSequence());
                committee.setShId(shId);
                committee.setMemberId(memberId);
                committee.setBranchId(branchId);
                committee.setCreateTime(now);
                committee.setUpdateTime(now);
                committee.setDeleted(false);
                return committee;
            }).collect(Collectors.toList());
            memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
        }
        String finalOpUser = resolveOpUser(opUser);
        List<ZpMemberCommitteeLog> logs = new ArrayList<>();
        logs.addAll(buildLogs(shId, memberId, toRemove, ZpMemberCommitteeLog.OP_TYPE_UNFOLLOW, finalOpUser, now));
        logs.addAll(buildLogs(shId, memberId, toAdd, ZpMemberCommitteeLog.OP_TYPE_FOLLOW, finalOpUser, now));
        insertLogs(logs);
    }

    /**
     * 会员资料保存专用（bug 8295）：按会员等级上限校验「新增」，再走原有差量同步。
     * 控制台会员资料 / 入驻企业修改都走这里；入会创建 / 富数据补齐不走这里，
     * 仍调 {@link #updateMemberCommittees}，避免卡入会与审核。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMemberCommitteesWithLimit(Integer shId, Long memberId, List<Integer> committees) {
        if (shId == null || memberId == null) {
            return;
        }
        XhyMember member = requireActiveMember(shId, memberId);
        assertFollowLimit(shId, member, committees);
        updateMemberCommittees(shId, memberId, committees);
    }

    /**
     * 关注数量上限校验：只拦「新增」。
     * 上限被调低后存量会员可能已经超限，此时只减少或不变的提交必须放行，
     * 否则老会员连手机号、说明这类无关字段都保存不了。
     *
     * @param targetCommittees 提交后的完整专委会 id 集合（各写入入口都是全量语义）
     */
    private void assertFollowLimit(Integer shId, XhyMember member, Collection<Integer> targetCommittees) {
        Integer limit = resolveFollowLimit(member);
        if (limit == null || targetCommittees == null) {
            return;
        }
        Set<Integer> target = targetCommittees.stream().filter(e -> e != null && e > 0).collect(Collectors.toCollection(LinkedHashSet::new));
        if (target.size() <= limit) {
            return;
        }
        Set<Integer> current = getActiveCommitteeIds(shId, member.getId());
        boolean adding = target.stream().anyMatch(e -> !current.contains(e));
        if (!adding) {
            return;
        }
        String message = limit == 0 ? "当前会员等级不允许关注专委会" : String.format("您的会员等级最多可关注 %d 个专委会，本次操作后共 %d 个，请先取消关注后再试", limit, target.size());
        AssertUtils.error(true, message);
    }

    /**
     * 会员等级的可关注专委会数上限（bug 8295，2026-11-30 口径调整）：
     * null = 不限制；0 = 不允许关注任何专委会；N = 最多 N 个。
     * 只有「等级不存在」或「没有配置数字」才算不限制：等级被禁用/删除但配了数字时依然按数字生效，
     * 否则运营在禁用等级上配的上限会静默失效（bug 8295 联调时踩到）。
     * 负数属脏数据（写入口已拒绝），读路径按不限制兜底，避免把该等级会员全体锁死。
     */
    private Integer resolveFollowLimit(XhyMember member) {
        Integer jobId = member == null ? null : member.getJobId();
        if (jobId == null || jobId <= 0) {
            return null;
        }
        TKJob job = jobService.findById(jobId);
        if (job == null || job.getMaxCommitteeFollow() == null) {
            return null;
        }
        if (job.getMaxCommitteeFollow() < 0) {
            log.warn("会员等级 max_committee_follow 为负数，按不限制处理, jobId={}, value={}", jobId, job.getMaxCommitteeFollow());
            return null;
        }
        return job.getMaxCommitteeFollow();
    }

    @Override
    public List<Long> getCommitteeMemberIds(Integer shId, List<Integer> branchIds) {
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andEqualTo("shId", shId).andEqualTo("deleted", 0).andIn("branchId", branchIds);
        return memberCommitteeMapper.selectByExample(example).stream().map(ZpMemberCommittee::getMemberId).collect(Collectors.toList());
    }

    @Override
    public Map<Long, String> getCommitteesNamesByMemberIds(List<Long> memberIds) {
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andIn("memberId", memberIds).andEqualTo("deleted", 0);
        List<ZpMemberCommittee> memberCommittees = memberCommitteeMapper.selectByExample(example);
        if (memberCommittees.isEmpty()) {
            return null;
        }
        List<Integer> branchIds = memberCommittees.stream().map(ZpMemberCommittee::getBranchId).distinct().collect(Collectors.toList());
        Map<Long, List<ZpMemberCommittee>> map = memberCommittees.stream().collect(Collectors.groupingBy(ZpMemberCommittee::getMemberId));
        Map<Integer, String> branchMap = chamberBranchService.getByIds(branchIds);
        Map<Long, String> result = new HashMap<>();
        for (Map.Entry<Long, List<ZpMemberCommittee>> entry : map.entrySet()) {
            String branchNames = entry.getValue().stream().map(e -> branchMap.getOrDefault(e.getBranchId(), "")).collect(Collectors.joining(","));
            result.put(entry.getKey(), branchNames);
        }
        return result;
    }

    @Override
    public Map<Long, Map<Integer, Long>> getCommitteesByMemberIds(List<Long> memberIds) {
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andIn("memberId", memberIds).andEqualTo("deleted", 0);
        List<ZpMemberCommittee> memberCommittees = memberCommitteeMapper.selectByExample(example);
        return memberCommittees.stream().collect(Collectors.groupingBy(ZpMemberCommittee::getMemberId, Collectors.toMap(ZpMemberCommittee::getBranchId, ZpMemberCommittee::getId)));
    }

    @Override
    public void batchInsert(List<ZpMemberCommittee> addList) {
        if (addList.isEmpty()) {
            return;
        }
        memberCommitteeMapper.batchInsertSelectiveWithoutGeneratedKeys(addList);
        // 导入 / 迁移直接写关注关系：同样要留痕（操作人取当前登录身份）
        // 操作人与行无关，循环外解析一次：TokenUtils 读 Redis，逐行解析会放大成 N 次
        Date now = new Date();
        String opUser = memberOperationUserSupport.currentCommitteeOpUser();
        List<ZpMemberCommitteeLog> logs = addList.stream().filter(e -> e.getShId() != null && e.getMemberId() != null && e.getBranchId() != null).flatMap(e -> buildLogs(e.getShId(), e.getMemberId(), Collections.singletonList(e.getBranchId()), ZpMemberCommitteeLog.OP_TYPE_FOLLOW, opUser, now).stream()).collect(Collectors.toList());
        insertLogs(logs);
    }

    @Override
    public void deleteByIds(List<Long> deleteIds) {
        if (deleteIds.isEmpty()) {
            return;
        }
        ZPExample queryExample = new ZPExample(ZpMemberCommittee.class);
        queryExample.and().andIn("id", deleteIds).andEqualTo("deleted", 0);
        List<ZpMemberCommittee> rows = memberCommitteeMapper.selectByExample(queryExample);
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.and().andIn("id", deleteIds);
        ZpMemberCommittee record = new ZpMemberCommittee();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        memberCommitteeMapper.updateByExampleSelective(record, example);
        if (CollUtil.isEmpty(rows)) {
            return;
        }
        Date now = new Date();
        String opUser = memberOperationUserSupport.currentCommitteeOpUser();
        List<ZpMemberCommitteeLog> logs = rows.stream().filter(e -> e.getShId() != null && e.getMemberId() != null && e.getBranchId() != null).flatMap(e -> buildLogs(e.getShId(), e.getMemberId(), Collections.singletonList(e.getBranchId()), ZpMemberCommitteeLog.OP_TYPE_UNFOLLOW, opUser, now).stream()).collect(Collectors.toList());
        insertLogs(logs);
    }

    /**
     * 会员当前关注（未删除）的专委会 id 集合；重复脏数据按 id 去重，不主动清理。
     */
    private Set<Integer> getActiveCommitteeIds(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        return memberCommitteeMapper.selectByExample(example).stream().map(ZpMemberCommittee::getBranchId).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    private List<ZpMemberCommitteeLog> buildLogs(Integer shId, Long memberId, Collection<Integer> branchIds, int opType, String opUser, Date now) {
        List<ZpMemberCommitteeLog> logs = new ArrayList<>();
        for (Integer branchId : branchIds) {
            ZpMemberCommitteeLog log = new ZpMemberCommitteeLog();
            log.setId(SequenceUtils.getLongSequence());
            log.setShId(shId);
            log.setMemberId(memberId);
            log.setBranchId(branchId);
            log.setOpType(opType);
            log.setOpUser(opUser);
            log.setCreateTime(now);
            logs.add(log);
        }
        return logs;
    }

    /**
     * 关注记录是审计的附属数据：写入失败只记错误日志，不回滚会员/关注关系的正常保存。
     * （发布顺序要求先执行 todo-before.sql 建表，这里的兜底只防单次异常。）
     */
    private void insertLogs(List<ZpMemberCommitteeLog> logs) {
        if (CollUtil.isEmpty(logs)) {
            return;
        }
        try {
            memberCommitteeLogMapper.batchInsertSelectiveWithoutGeneratedKeys(logs);
        } catch (Exception e) {
            log.error("专委会关注记录写入失败（请确认发布脚本 todo-before.sql 已建表 zp_member_committee_log），" + "memberId={}, branchIds={}, opType={}", logs.get(0).getMemberId(), logs.stream().map(ZpMemberCommitteeLog::getBranchId).collect(Collectors.toList()), logs.get(0).getOpType(), e);
        }
    }

    /**
     * 操作人：显式传入优先（异步线程只能靠调用方带过来），否则取当前登录身份（登录名，一次解析）。
     */
    private String resolveOpUser(String provided) {
        return StringUtils.isNotBlank(provided) ? provided : memberOperationUserSupport.currentCommitteeOpUser();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFollowCommittee(Integer shId, Long memberId, Integer branchId) {
        XhyMember member = requireActiveMember(shId, memberId);
        AssertUtils.error(branchId == null || branchId <= 0, "请选择专委会");
        TkChamberBranch branch = requireOnlineCommittee(shId, branchId);
        AssertUtils.error(!canNewlyFollow(member), "您的会员身份已过期");
        List<Integer> current = listActiveBranchIds(shId, memberId);
        if (!current.contains(branchId)) {
            List<Integer> target = new ArrayList<>(current);
            target.add(branch.getId());
            // bug 8295：先过会员等级上限再落库，超限不写关注关系、不写关注记录
            assertFollowLimit(shId, member, target);
            updateMemberCommittees(shId, memberId, target);
            saveCommitteeAnswers(shId, memberId, target);
            return;
        }
        saveCommitteeAnswers(shId, memberId, current);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUnfollowCommittee(Integer shId, Long memberId, Integer branchId) {
        requireActiveMember(shId, memberId);
        AssertUtils.error(branchId == null || branchId <= 0, "请选择专委会");
        List<Integer> current = listActiveBranchIds(shId, memberId);
        if (!current.contains(branchId)) {
            saveCommitteeAnswers(shId, memberId, current);
            return;
        }
        List<Integer> target = current.stream().filter(id -> !branchId.equals(id)).collect(Collectors.toList());
        updateMemberCommittees(shId, memberId, target);
        saveCommitteeAnswers(shId, memberId, target);
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public CommitteeFollowStatusVo getCommitteeFollowStatus(Integer shId, Long userId, Long memberId, Integer branchId) {
        CommitteeFollowStatusVo status = new CommitteeFollowStatusVo();
        TkChamberBranch branch = branchId == null ? null : chamberBranchService.getById(branchId);
        if (!isCommittee(shId, branch)) {
            status.setReason(CommitteeFollowStatusVo.NOT_COMMITTEE);
            return status;
        }
        // 只查一次有效关注：既算 followed，也算是否已达等级上限
        List<Integer> followedIds = memberId == null ? Collections.emptyList() : listActiveBranchIds(shId, memberId);
        boolean followed = followedIds.contains(branchId);
        status.setFollowed(followed);
        if (!isOnline(branch)) {
            status.setReason(CommitteeFollowStatusVo.OFFLINE);
            return status;
        }
        if (userId == null || userId <= 0) {
            status.setReason(CommitteeFollowStatusVo.NOT_LOGIN);
            return status;
        }
        if (memberId == null) {
            status.setReason(applyClosed(shId) ? CommitteeFollowStatusVo.APPLY_CLOSED : CommitteeFollowStatusVo.NOT_MEMBER);
            return status;
        }
        if (followed) {
            status.setReason(CommitteeFollowStatusVo.OK);
            return status;
        }
        XhyMember member = memberQueryService.getById(memberId);
        if (member == null || Boolean.TRUE.equals(member.getDeleted())) {
            status.setReason(CommitteeFollowStatusVo.NOT_MEMBER);
            return status;
        }
        if (!canNewlyFollow(member)) {
            status.setReason(CommitteeFollowStatusVo.EXPIRED);
            return status;
        }
        // bug 8295：已达会员等级上限时前端直接把按钮置灰，不再发一次注定失败的关注请求。
        // 0 = 不允许关注，用 FORBIDDEN 与「已达上限」区分文案；已关注仍走上面的 OK 分支，保证能取关。
        Integer followLimit = resolveFollowLimit(member);
        if (followLimit != null && followedIds.size() >= followLimit) {
            status.setReason(followLimit == 0 ? CommitteeFollowStatusVo.FORBIDDEN : CommitteeFollowStatusVo.LIMIT);
            return status;
        }
        status.setCanFollow(true);
        status.setReason(CommitteeFollowStatusVo.OK);
        return status;
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<Integer> getFollowedCommitteeIds(Integer shId, Long memberId) {
        if (shId == null || memberId == null) {
            return Collections.emptyList();
        }
        List<MyCommitteeFollowVo> list = getMyCommitteeFollowList(shId, memberId);
        return list.stream().map(MyCommitteeFollowVo::getBranchId).collect(Collectors.toList());
    }

    @Override
    @DataSource(DataSourceType.WRITE)
    public List<MyCommitteeFollowVo> getMyCommitteeFollowList(Integer shId, Long memberId) {
        if (shId == null || memberId == null) {
            return Collections.emptyList();
        }
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time desc, id desc");
        List<ZpMemberCommittee> rows = memberCommitteeMapper.selectByExample(example);
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Integer, ZpMemberCommittee> latest = new LinkedHashMap<>();
        for (ZpMemberCommittee row : rows) {
            if (row.getBranchId() != null) {
                latest.putIfAbsent(row.getBranchId(), row);
            }
        }
        Map<Integer, TkChamberBranch> branches = loadBranches(new ArrayList<>(latest.keySet()));
        List<MyCommitteeFollowVo> result = new ArrayList<>();
        for (ZpMemberCommittee row : latest.values()) {
            TkChamberBranch branch = branches.get(row.getBranchId());
            MyCommitteeFollowVo item = new MyCommitteeFollowVo();
            item.setBranchId(row.getBranchId());
            item.setBranchName(branch == null ? "" : StringUtils.defaultString(branch.getBranchName()));
            item.setBranchLogo(branch == null ? "" : branch.getBranchLogo());
            item.setFollowTime(row.getCreateTime() == null ? "" : DateUtil.format(row.getCreateTime(), "yyyy-MM-dd"));
            item.setRemoved(branch == null || (branch.getDeleted() != null && branch.getDeleted() != 0));
            item.setStopped(branch != null && branch.getUpline() != null && branch.getUpline() == 0);
            result.add(item);
        }
        return result;
    }

    private XhyMember requireActiveMember(Integer shId, Long memberId) {
        XhyMember member = memberId == null ? null : memberQueryService.getById(memberId);
        AssertUtils.error(member == null || Boolean.TRUE.equals(member.getDeleted()) || !Objects.equals(member.getShId(), shId), "会员信息不存在");
        return member;
    }

    private TkChamberBranch requireOnlineCommittee(Integer shId, Integer branchId) {
        TkChamberBranch branch = chamberBranchService.getById(branchId);
        AssertUtils.error(!isCommittee(shId, branch), "只能关注专委会");
        AssertUtils.error(!isOnline(branch), "专委会已下线");
        return branch;
    }

    private boolean isCommittee(Integer shId, TkChamberBranch branch) {
        return branch != null && Objects.equals(branch.getShId(), shId) && Objects.equals(branch.getBranchType(), 2);
    }

    private boolean isOnline(TkChamberBranch branch) {
        if (branch == null || (branch.getDeleted() != null && branch.getDeleted() != 0)) {
            return false;
        }
        return branch.getUpline() == null || branch.getUpline() == 1;
    }

    /**
     * 与小程序 globalData.expired 相同：到期时间已过，且会费不是 0、也不是没有会费记录。
     */
    private boolean canNewlyFollow(XhyMember member) {
        if (member.getExpireTime() == null || member.getExpireTime().after(new Date())) {
            return true;
        }
        ZpMyJobMemShipList fee = memberQueryService.getJobMembership(member.getId(), member.getShId());
        return fee == null || fee.getRealFee() == null || fee.getRealFee().compareTo(BigDecimal.ZERO) == 0;
    }

    private boolean applyClosed(Integer shId) {
        XhyGlobalConfig config = chamberConfigService.getGlobalConfig(shId);
        return config != null && "4".equals(StringUtils.trimToEmpty(config.getAccessMemberType()));
    }

    private List<Integer> listActiveBranchIds(Integer shId, Long memberId) {
        ZPExample example = new ZPExample(ZpMemberCommittee.class);
        example.or().andEqualTo("shId", shId).andEqualTo("memberId", memberId).andEqualTo("deleted", 0);
        example.setOrderByClause("create_time asc, id asc");
        LinkedHashSet<Integer> ids = new LinkedHashSet<>();
        for (ZpMemberCommittee row : memberCommitteeMapper.selectByExample(example)) {
            if (row.getBranchId() != null && row.getBranchId() > 0) {
                ids.add(row.getBranchId());
            }
        }
        return new ArrayList<>(ids);
    }

    private Map<Integer, TkChamberBranch> loadBranches(List<Integer> branchIds) {
        if (branchIds == null || branchIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(TkChamberBranch.class);
        example.or().andIn("id", branchIds);
        return chamberBranchMapper.selectByExample(example).stream().collect(Collectors.toMap(TkChamberBranch::getId, branch -> branch, (left, right) -> left));
    }

    /**
     * 把当前完整名单写回会员表单的 committees 答案，键与会员信息保存相同。
     * 没有答案行时更新行数为 0，不新建答案，也不因此失败。
     */
    private void saveCommitteeAnswers(Integer shId, Long memberId, List<Integer> branchIds) {
        List<Integer> ids = branchIds == null ? Collections.emptyList() : branchIds;
        Map<Integer, String> names = ids.isEmpty() ? Collections.emptyMap() : chamberBranchService.getByIds(ids);
        List<FormAnswerItem> answers = new ArrayList<>();
        for (Integer branchId : ids) {
            answers.add(new FormAnswerItem(StringUtils.defaultString(names.get(branchId)), String.valueOf(branchId)));
        }
        formService.upsertSingleFieldAnswerByRecordIds(shId, StaticFieldPool.COMMITTEES, SubjectEnum.MEMBER_FIELD_FORM, Collections.singletonList(memberId), answers);
    }
}
