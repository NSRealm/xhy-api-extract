package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.common.exception.BizException;
import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.XhyMemberApplyMapper;
import com.shy.db.dao.XhyMemberMapper;
import com.shy.db.entity.XhyMember;
import com.shy.db.entity.XhyMemberApply;
import com.shy.db.service.MemberApplyCreateService;
import com.shy.db.service.UserApplyAuditService;
import com.shy.db.util.ZPExample;
import com.google.common.collect.Lists;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 「审核通过后建会员」的幂等入口实现 + 重试登记。
 * <p>
 * 幂等依据（两道）：
 * ① **{@code xhy_member_apply.member_id} 为空即"还没建成功"** —— 建会员与「回写 member_id」在
 * {@code UserApplyAuditService#createMemberAfterApprove} 的**同一个事务**里：失败整体回滚（member_id 仍为空，
 * 重试自然重来），成功即已记录（重试看到 member_id 非空直接跳过）。不需要预生成 id 去占位。
 * ② {@code member:create:apply:<applyId>} 短锁：把「提交后监听」与「60s 重试 / 冷扫描」按申请串行化
 * —— 幂等的前提是"不并发"（否则两个线程会各建一条会员）。
 * <p>
 * 失败登记到 Redis 待办集合，交给 {@code MemberCreateRetryTask} 重试（无即时重试，见设计说明书 §4）。
 */
@Service
public class MemberApplyCreateServiceImpl implements MemberApplyCreateService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberApplyCreateServiceImpl.class);
    /**
     * 重试登记相关 key 的过期时间（秒）：集合与计数正常由任务清理，过期只为兜底防常驻
     */
    private static final long RETRY_KEY_EXPIRE = 7 * 24 * 3600L;
    /**
     * 建会员串行锁前缀（按 applyId）：防"提交后监听"与"重试任务"同时对同一申请建会员
     */
    private static final String MEMBER_CREATE_APPLY_LOCK = "member:create:apply:";
    @Autowired
    private XhyMemberApplyMapper memberApplyMapper;
    /**
     * 前置判定"主体是否已是会员"用（个人/单位分两条查询，各走自己的索引）
     */
    @Autowired
    private XhyMemberMapper memberMapper;
    @Autowired
    private UserApplyAuditService userApplyAuditService;
    @Autowired
    private RedisUtil redisUtil;

    @Override
    public Long ensureMemberCreated(Long applyId) {
        XhyMemberApply apply = memberApplyMapper.selectByPrimaryKey(applyId);
        if (apply == null) {
            // 申请都没了：待办已无意义，清掉
            log.warn("建会员跳过：未找到申请, applyId={}", applyId);
            clearRetry(applyId);
            return null;
        }
        // 幂等出口：member_id 非空 = 建会员已经成功过（可能是本线程、也可能是上次重试或提交后监听建的）
        if (apply.getMemberId() != null && apply.getMemberId() > 0) {
            log.info("建会员跳过：该申请已记录会员, shId={}, applyId={}, memberId={}", apply.getShId(), applyId, apply.getMemberId());
            clearRetry(applyId);
            return apply.getMemberId();
        }
        if (!needBuildMember(apply)) {
            // 该类申请本就不建会员：待办清掉，避免每轮空转
            log.info("建会员跳过：该申请类型不建会员, shId={}, applyId={}, applyType={}, processId={}", apply.getShId(), applyId, apply.getApplyType(), apply.getProcessId());
            clearRetry(applyId);
            return null;
        }
        try {
            Long createdId = createWithLock(apply.getShId(), applyId);
            if (createdId != null) {
                // 建成功（含"拿到锁后发现已被别人建好"）：清掉此前失败登记的待办
                clearRetry(applyId);
            }
            // createdId 为 null = 没抢到锁（已有线程在处理）：**保留待办**，下一轮再看
            return createdId;
        } catch (RuntimeException e) {
            // 建会员失败：先登记待重试（由 MemberCreateRetryTask 补建），再抛出交给调用方记日志
            long count = registerRetry(applyId);
            log.error("建会员失败并登记重试（第 {} 次） shId={} applyId={}", count, apply.getShId(), applyId, e);
            throw e;
        }
    }

    /**
     * 建会员串行化：同一申请同一时刻只允许一个线程在建。
     */
    private Long createWithLock(Integer shId, Long applyId) {
        RLock lock = redisUtil.getLock(MEMBER_CREATE_APPLY_LOCK + applyId);
        boolean locked;
        try {
            locked = lock.tryLock(3, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BizException("会员创建被中断，请稍后重试！");
        }
        if (!locked) {
            log.warn("建会员跳过：已有线程在处理该申请, shId={}, applyId={}", shId, applyId);
            return null;
        }
        try {
            return userApplyAuditService.createMemberAfterApprove(shId, applyId);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public long registerRetry(Long applyId) {
        redisUtil.sSetAndTime(Constants.MEMBER_CREATE_RETRY_SET, RETRY_KEY_EXPIRE, applyId);
        double count = redisUtil.hIncr(Constants.MEMBER_CREATE_RETRY_COUNT, String.valueOf(applyId), 1);
        redisUtil.expire(Constants.MEMBER_CREATE_RETRY_COUNT, RETRY_KEY_EXPIRE);
        return (long) count;
    }

    @Override
    public long retryCount(Long applyId) {
        Object value = redisUtil.hget(Constants.MEMBER_CREATE_RETRY_COUNT, String.valueOf(applyId));
        if (value == null) {
            return 0L;
        }
        try {
            return (long) Double.parseDouble(value.toString());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    @Override
    public void clearRetry(Long applyId) {
        redisUtil.setRemove(Constants.MEMBER_CREATE_RETRY_SET, applyId);
        redisUtil.hdel(Constants.MEMBER_CREATE_RETRY_COUNT, String.valueOf(applyId));
    }

    @Override
    public List<Long> findPendingApplyIds(Integer shId, Date auditBefore, int limit) {
        // 判据 = 审核已通过 + member_id 尚为空（建会员与回写 member_id 同事务，故"空"即"没建成功"）
        List<XhyMemberApply> list = selectPendingApplies(shId, auditBefore, limit);
        return list.stream().filter(this::needBuildMember).map(XhyMemberApply::getId).collect(Collectors.toList());
    }

    /**
     * 批量前置判定：这批申请的主体是否**已经是会员**（含秘书处手动建的），是则只回写 member_id + 清待办。
     * <p>
     * 三步，全部批量、无循环内查库：
     * ① 一次按 id 集合取申请行（只取判定需要的列）；
     * ② **个人/单位分两条查询**取既有会员（各自带 sh_id + deleted + member_type 收窄，禁止 or 跨列）；
     * ③ 内存按 {@code shId + memberType + subjectId} 匹配，命中则批量回写 member_id 并清待办。
     * <p>
     * 刻意**不建会员、不重跑 enrich**（会员编号/会员证等）—— 既有会员当初若已走完链路，重跑会重复发证；
     * 回写后 {@link #ensureMemberCreated} 的幂等出口自然生效，待办与告警随之收敛。
     */
    @Override
    public Set<Long> writeBackExistingMembers(List<Long> applyIds) {
        if (applyIds == null || applyIds.isEmpty()) {
            return Collections.emptySet();
        }
        // ① 批量取申请行（只取判定需要的列，避免查整行）
        List<XhyMemberApply> applies = selectAppliesForJudge(applyIds);
        if (applies.isEmpty()) {
            return Collections.emptySet();
        }
        // 按商会分组：批量查询的 sh_id 条件按组拼（避免跨租户混查）
        Map<Integer, List<XhyMemberApply>> byShId = applies.stream().filter(a -> a.getShId() != null && a.getSubjectId() != null && a.getMemberType() != null).collect(Collectors.groupingBy(XhyMemberApply::getShId, LinkedHashMap::new, Collectors.toList()));
        Map<Long, Long> existingMemberIdByApply = new HashMap<>();
        for (Map.Entry<Integer, List<XhyMemberApply>> entry : byShId.entrySet()) {
            Integer shId = entry.getKey();
            List<XhyMemberApply> list = entry.getValue();
            // ② 个人（member_type=1）按 user_id 查、单位（member_type=2）按 company_id 查：两条独立查询
            List<Long> userIds = list.stream().filter(a -> Objects.equals(1, a.getMemberType())).map(XhyMemberApply::getSubjectId).distinct().collect(Collectors.toList());
            List<Long> companyIds = list.stream().filter(a -> Objects.equals(2, a.getMemberType())).map(XhyMemberApply::getSubjectId).distinct().collect(Collectors.toList());
            Map<Long, XhyMember> personalMap = findExistingMembers(shId, 1, "userId", userIds);
            Map<Long, XhyMember> companyMap = findExistingMembers(shId, 2, "companyId", companyIds);
            // ③ 内存匹配：只按"同类型 + 同主体"命中（跨类型是合法路径，绝不能回写）
            for (XhyMemberApply apply : list) {
                Map<Long, XhyMember> hitMap = Objects.equals(1, apply.getMemberType()) ? personalMap : companyMap;
                XhyMember member = hitMap.get(apply.getSubjectId());
                if (member != null && member.getId() != null) {
                    existingMemberIdByApply.put(apply.getId(), member.getId());
                }
            }
        }
        if (existingMemberIdByApply.isEmpty()) {
            return Collections.emptySet();
        }
        // 批量回写 member_id（同一条 SQL 逐条 updateByPrimaryKeySelective 会放大写次数，故用批量更新）
        Date now = new Date();
        List<XhyMemberApply> updates = existingMemberIdByApply.entrySet().stream().map(e -> {
            XhyMemberApply update = new XhyMemberApply();
            update.setId(e.getKey());
            update.setMemberId(e.getValue());
            update.setUpdateTime(now);
            return update;
        }).collect(Collectors.toList());
        memberApplyMapper.batchUpdateSelective(updates);
        existingMemberIdByApply.forEach((applyId, memberId) -> {
            // 命中即清待办：否则任务每轮还会捞到它（回写后走幂等出口也能收敛，这里是主动提前收敛）
            clearRetry(applyId);
            log.info("建会员前置命中：该申请主体已是会员，只回写 member_id（不建新会员） applyId={} memberId={}", applyId, memberId);
        });
        return existingMemberIdByApply.keySet();
    }

    /**
     * 查询既有会员：**个人与单位分两条 SQL**，各带 `sh_id` + `deleted` + `member_type` + 主体列收窄
     * （禁止 `or` 跨列 —— 会打掉索引；也会把单位会员行的代表人 userId 误当个人会籍）。
     * 同主体多条时取"有效期最晚 → id 最新"的那条（退了又入取当前有效的会籍）。
     *
     * @param subjectProperty 主体列名：个人用 userId、单位用 companyId
     */
    private Map<Long, XhyMember> findExistingMembers(Integer shId, Integer memberType, String subjectProperty, List<Long> subjectIds) {
        Map<Long, XhyMember> result = new HashMap<>();
        if (CollUtil.isEmpty(subjectIds)) {
            return result;
        }
        // 集合可能过千：用 BatchExecutor 分批，避免超长 IN
        List<XhyMember> members = BatchExecutor.batch(log, subjectIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyMember.class);
            example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("memberType", memberType).andIn(subjectProperty, batch);
            // 只取判定需要的四列，并让数据库按"有效期最晚→id 最新"排序，内存里保留第一条即所求
            example.selectProperties("id", subjectProperty, "expireTime");
            example.setOrderByClause(" (expire_time is null) asc, expire_time desc, id desc ");
            return memberMapper.selectByExample(example);
        });
        for (XhyMember member : members) {
            Long subjectId = Objects.equals(1, memberType) ? member.getUserId() : member.getCompanyId();
            if (subjectId == null) {
                continue;
            }
            // 同一主体只保留第一条（SQL 已按有效期/ id 倒序）
            result.putIfAbsent(subjectId, member);
        }
        return result;
    }

    /**
     * 按 id 集合批量取申请行（判定用，只取需要的列；按 id 集合收窄，禁止全表扫）
     */
    private List<XhyMemberApply> selectAppliesForJudge(List<Long> applyIds) {
        List<XhyMemberApply> result = new ArrayList<>();
        List<List<Long>> batches = Lists.partition(applyIds, CallerStackUtil.DEFAULT_BATCH_SIZE);
        for (List<Long> batch : batches) {
            ZPExample example = new ZPExample(XhyMemberApply.class);
            
            // 只判"审核已通过且还没建会员"的：其余不该由本方法处理
            example.and().andEqualTo("deleted", false).andIn("id", batch).andEqualTo("auditStatus", 1).andCondition(" (member_id is null or member_id = 0) ");
            example.selectProperties("id", "shId", "subjectId", "memberType", "applyType", "processId");
            result.addAll(memberApplyMapper.selectByExample(example));
        }
        return result;
    }

    /**
     * 该申请是否需要建会员（与审核侧实际调用路径保持一致）：
     * <ul>
     *     <li>{@code applyType == 11}（入会）：无论有无流程，最终都由 {@code userGetPass} → 建会员；</li>
     *     <li>{@code processId == null}（无流程）：由 {@code audit} → {@code settleUserGetPass} → 建会员；</li>
     *     <li>其余（带流程的入驻/拟任职）：走 {@code addMemberOffer}，只加拟任职候选、**不建会员**（存量口径，本批未改动）。</li>
     * </ul>
     */
    private boolean needBuildMember(XhyMemberApply apply) {
        return Objects.equals(apply.getApplyType(), 11) || apply.getProcessId() == null;
    }

    /**
     * 按商会查「审核已通过且 member_id 为空」的申请：走 sh_id 索引，不额外加索引。
     */
    private List<XhyMemberApply> selectPendingApplies(Integer shId, Date auditBefore, int limit) {
        ZPExample example = new ZPExample(XhyMemberApply.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andEqualTo("auditStatus", 1).andGreaterThan("subjectId", 0).andGreaterThan("applyJob", 0).andGreaterThan("createTime", DateUtil.offsetYear(new Date(), -2)).andEqualTo("applyStatus", 99).andCondition(" (member_id is null or member_id = 0) ").andLessThan("auditTime", auditBefore);
        // 只取需要的四列（needBuildMember 要用后两列），避免查整行
        example.selectProperties("id", "memberId", "applyType", "processId");
        example.setOrderByClause(" audit_time asc ");
        // 只取前 N 条：冷扫描是兜底手段，单轮处理量与任务侧上限保持一致。
        // 走 CustomerMapper.selectByExampleWithLimit（SQL 里直接 LIMIT）：不经 PageHelper 的 ThreadLocal，
        // 不会把分页参数带到同一线程的后续查询里 —— xhy-api 的定时任务共用一个调度线程，这点很重要。
        example.setLimit(limit);
        return memberApplyMapper.selectByExampleWithLimit(example);
    }
}
