package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.dao.TkChamberMapper;
import com.shy.db.service.MemberApplyCreateService;
import com.shy.db.service.QyWxBotMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 审核通过后「建会员」的兜底任务（设计说明书 v2 §4）。
 * <p>
 * 两个动作、一个入口：
 * <ul>
 *     <li>{@link #retryMemberCreateTask()}（60s）：消费 Redis 待办集合（审核提交后建会员失败时登记），
 *         走 {@link MemberApplyCreateService#ensureMemberCreated} 幂等补建；失败次数超过阈值移出待办并企微告警；</li>
 *     <li>{@link #coldScanMemberCreateTask()}（10min）：Redis 待办可能因重启/登记失败丢失，
 *         按商会（shId）扫库兜底 —— 走 xhy_member_apply 已有的 sh_id 索引，不新增索引。</li>
 * </ul>
 * 没有即时重试（不在 @Async 线程里 sleep 重试），首次失败的补建完全交给本任务。
 */
@Component
public class MemberCreateRetryTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberCreateRetryTask.class);
    /**
     * 单轮补建上限（与冷扫描单轮上限一致，避免一次任务占满线程/连接）
     */
    private static final int BATCH_SIZE = 200;
    /**
     * 自动重试上限：达到即移出待办并告警转人工
     */
    private static final long MAX_RETRY = 6L;
    /**
     * 冷扫描回看窗口（分钟）：只查审核时间早于"现在 - 该值"的申请，给提交后链路留出执行时间
     */
    private static final long COLD_SCAN_DELAY_MINUTES = 5L;
    @Autowired
    private RedisUtil redisUtil;
    @Autowired
    private MemberApplyCreateService memberApplyCreateService;
    @Autowired
    private TkChamberMapper chamberMapper;
    @Autowired
    private QyWxBotMessageService qyWxBotMessageService;

    /**
     * 待办集合轮询：补建失败的会员（幂等入口内部会校验"会员是否已存在"）。
     */
    @Scheduled(fixedDelay = 60 * 1000)
    public void retryMemberCreateTask() {
        // 多实例部署时只让一台跑（与 AutoInvoiceTask/AutoSignAwardCertTask 同款守卫）
        if (!CommonUtil.isAppOne()) {
            return;
        }
        Set<Object> retryIds = redisUtil.sGet(Constants.MEMBER_CREATE_RETRY_SET);
        if (CollUtil.isEmpty(retryIds)) {
            return;
        }
        // 先收成本轮的 id 批次（上限 BATCH_SIZE）
        List<Long> batch = new ArrayList<>(Math.min(retryIds.size(), BATCH_SIZE));
        for (Object idObj : retryIds) {
            if (idObj == null || batch.size() >= BATCH_SIZE) {
                continue;
            }
            try {
                batch.add(Long.parseLong(idObj.toString()));
            } catch (NumberFormatException e) {
                // 脏数据（非数字）：清掉待办，避免每轮空转
                redisUtil.setRemove(Constants.MEMBER_CREATE_RETRY_SET, idObj);
                log.warn("建会员待办存在非数字 id，已清理: {}", idObj);
            }
        }
        if (batch.isEmpty()) {
            return;
        }
        // **批量前置判定**（需求方口径）：主体已是会员的（含历史会籍或后台手动建的会员）
        // 只回写 member_id 并清待办，**不再走建会员/重试** —— 否则会重复建会籍或一直失败导致待办常驻。
        Set<Long> writtenBack;
        try {
            writtenBack = memberApplyCreateService.writeBackExistingMembers(batch);
        } catch (Exception e) {
            // 判定失败不阻断补建：本轮按原有逻辑处理，下一轮再判定
            log.error("建会员前置判定失败，本轮按原逻辑补建, count={}", batch.size(), e);
            writtenBack = Collections.emptySet();
        }
        if (CollUtil.isNotEmpty(writtenBack)) {
            log.info("建会员前置判定：{} 条申请主体已是会员，已回写 member_id 并跳过补建", writtenBack.size());
        }
        for (Long applyId : batch) {
            if (writtenBack.contains(applyId)) {
                continue;
            }
            handleOne(applyId);
        }
    }

    /**
     * 冷扫描：按商会扫「审核已通过但会员没建出来」的申请，登记到待办集合由 60s 任务补建。
     */
    @Scheduled(fixedDelay = 10 * 60 * 1000)
    public void coldScanMemberCreateTask() {
        if (!CommonUtil.isAppOne()) {
            return;
        }
        List<Integer> shIds = chamberMapper.selectAllShId();
        if (CollUtil.isEmpty(shIds)) {
            return;
        }
        Date auditBefore = new Date(System.currentTimeMillis() - COLD_SCAN_DELAY_MINUTES * 60 * 1000);
        int registered = 0;
        for (Integer shId : shIds) {
            if (registered >= BATCH_SIZE) {
                break;
            }
            registered += scanOneChamber(shId, auditBefore, BATCH_SIZE - registered);
        }
        if (registered > 0) {
            log.warn("建会员冷扫描发现待补申请 {} 条，已登记待办（60s 内补建）", registered);
        }
    }

    /**
     * 单个商会的冷扫描：只登记、不直接建，统一由 60s 轮询走幂等入口 + 失败计数/告警。
     */
    private int scanOneChamber(Integer shId, Date auditBefore, int limit) {
        // 判据 = 审核已通过 + member_id 为空（建会员与回写 member_id 同事务，故"空"即"没建成功"）
        List<Long> pending = memberApplyCreateService.findPendingApplyIds(shId, auditBefore, limit);
        for (Long applyId : pending) {
            memberApplyCreateService.registerRetry(applyId);
        }
        return pending.size();
    }

    /**
     * 处理单条待重试：待办的清除由 {@code ensureMemberCreated} 内部按结果判定
     * （成功/申请不存在/该类不建会员 → 清；没抢到锁 → 保留），这里只记日志与处理"连续失败"。
     */
    private void handleOne(Long applyId) {
        try {
            Long memberId = memberApplyCreateService.ensureMemberCreated(applyId);
            if (memberId != null) {
                log.info("建会员重试成功, applyId={}, memberId={}", applyId, memberId);
            } else {
                log.debug("建会员本轮跳过（申请不存在/该类不建会员/已有线程在处理）, applyId={}", applyId);
            }
        } catch (Exception e) {
            long count = memberApplyCreateService.retryCount(applyId);
            if (count >= MAX_RETRY) {
                memberApplyCreateService.clearRetry(applyId);
                log.error("建会员重试达到上限 {} 次，转人工处理, applyId={}", MAX_RETRY, applyId, e);
                alert("【入会审核-会员生成失败】applyId=" + applyId + " 连续 " + count + " 次补建失败，已停止自动重试，请人工处理。错误：" + e.getMessage());
            } else {
                log.warn("建会员重试仍失败（第 {} 次）, applyId={}", count, applyId, e);
            }
        }
    }

    /**
     * 企微机器人告警（仓库现成通道）。告警失败不影响任务本身。
     */
    private void alert(String content) {
        try {
            qyWxBotMessageService.sendText(content);
        } catch (Exception e) {
            log.error("企微告警发送失败: {}", content, e);
        }
    }
}
