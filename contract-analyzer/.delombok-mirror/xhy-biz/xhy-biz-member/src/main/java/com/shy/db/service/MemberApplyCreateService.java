package com.shy.db.service;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 入会/任职申请「审核通过后建会员」的幂等入口与重试登记（提交后执行，可重复调用）。
 * <p>
 * 调用方两处：① 审核事务提交后的 {@code MemberApplyApprovedListener}（首次执行 + 失败登记待重试）；
 * ② {@code MemberCreateRetryTask}（60s 轮询待办、10min 按商会冷扫描兜底）。
 * 两处走同一个入口，保证「重复执行只建一个会员」。
 * <p>
 * 幂等依据：{@code xhy_member_apply.member_id} 为空即"还没建成功"——
 * 建会员与回写 member_id 在 {@link UserApplyAuditService#createMemberAfterApprove} 的同一个事务里，
 * 失败整体回滚、重试自然重来；成功即已记录、重试直接跳过。
 */
public interface MemberApplyCreateService {

    /**
     * 确保该申请对应的会员已创建（幂等，可重试）。
     * <p>
     * 判定顺序：申请存在 → {@code member_id} 已记录（建过即跳过）→ 该申请类型是否需要建会员 →
     * 加 {@code member:create:apply:<applyId>} 短锁后调用
     * {@link UserApplyAuditService#createMemberAfterApprove}；失败时**先登记待重试再抛出**。
     * <p>
     * **待办（重试登记）由本方法负责清理**：建成功 / 申请不存在 / 该类申请不建会员 → 清掉待办；
     * 没抢到锁（已有线程在处理）→ 保留待办，下一轮再看。调用方无需自己 clearRetry。
     *
     * @return 会员 id；申请不存在、该类申请不建会员、或已有线程正在处理时返回 null
     */
    Long ensureMemberCreated(Long applyId);

    /**
     * 登记一条待重试（写入 Redis 待办集合 + 次数 +1）。
     *
     * @return 本次登记后的累计重试次数
     */
    long registerRetry(Long applyId);

    /**
     * 读取当前累计重试次数（未登记过返回 0）
     */
    long retryCount(Long applyId);

    /**
     * 清掉待重试登记（建会员成功、或确认无需建会员、或超过重试上限转人工）
     */
    void clearRetry(Long applyId);

    /**
     * 冷扫描：查出该商会「审核已通过但 member_id 为空、且该类型需要建会员」的申请 id。
     * <p>
     * 这是"审核已提交但会员还没建出来"的数据库判据，与 Redis 待办集合互为兜底
     * （集合可能因重启/登记失败丢失）。
     *
     * @param auditBefore 只查审核时间早于该时刻的（给提交后链路留出执行时间）
     */
    List<Long> findPendingApplyIds(Integer shId, Date auditBefore, int limit);

    /**
     * 批量前置判定：这批申请对应的主体**是否已经是会员**（可能是历史会籍，也可能是秘书处在后台手动建的），
     * 是则**只回写 {@code member_id} 并清待办**，不建会员、不登记重试。
     * <p>
     * 为什么要前置：手动建过会员时，建会员路径会重复建或一直失败 → 待办常驻、每 60s 空转 + 告警。
     * 判定口径（需求方确认的 A 口径）：同一 {@code sh_id} + **同主体**（个人申请比 {@code user_id}、
     * 单位申请比 {@code company_id}）+ **同 member_type** + 未删除；同主体多条时取"有效期最晚 → id 最新"。
     * <p>
     * 实现约定：个人与单位**分成两条查询**（各走自己的索引，禁止 {@code or} 跨列；也避免把单位会员行的
     * 代表人 {@code user_id} 误当成个人会籍）；集合可能过千时用 {@code BatchExecutor} 分批。
     *
     * @param applyIds 待处理的申请 id（Redis 待办或冷扫描产物，允许跨商会）
     * @return **命中"已是会员"并已回写 member_id 的 applyId 集合**（调用方据此跳过这些申请，不再走建会员/重试）
     */
    Set<Long> writeBackExistingMembers(List<Long> applyIds);
}
