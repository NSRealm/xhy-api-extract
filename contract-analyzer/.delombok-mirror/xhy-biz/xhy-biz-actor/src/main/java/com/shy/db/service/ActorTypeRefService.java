package com.shy.db.service;

import com.shy.db.entity.XhyActorTypeRef;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 主体 ↔ 类型归属关系服务 —— 主体域 {@code xhy-biz-actor}。
 * <p>
 * <b>{@code xhy_actor_type_ref} 这张表的唯一入口</b>：读、写都从这里走，其他模块（从业域、超管迁移工具）
 * 不要直接注入 {@code XhyActorTypeRefMapper} —— 归属行有三条容易踩的约定，散在各调用点就会各写一遍：
 * <ol>
 *   <li><b>主键与 {@code xhy_practitioner.id} 共享</b>（1:1）：归属行 id 就是从业记录 id，
 *       所以按 id 查 = 按"从业记录 id"查，两边能一一对应、不需要额外关联列。</li>
 *   <li><b>去重口径 = (sh_id, subject_type, subject_id, type_id)</b>，表上**没有唯一约束**，
 *       全靠代码保证：建归属行前必须先查（**含已软删行**），有则恢复 {@code deleted = 0}、无则插入；
 *       直接重插会主键冲突（曾软删过的行 id 可能已被复用）。</li>
 *   <li><b>不随审核状态失效</b>：撤审 / 离库 / 退会都**不软删归属行**，它表达的是"这个主体属于这个类型"
 *       这个主体域的事实；要"只算已审核"的场景得自己再 join {@code xhy_practitioner} 带
 *       {@code audit_status = 1}。</li>
 * </ol>
 */
public interface ActorTypeRefService {

    // ==================================================================================
    // 读
    // ==================================================================================

    /**
     * 按 id 查归属行（{@code id} = 从业记录 id）。
     * <p>
     * <b>不过滤 {@code deleted}</b>：归属被解除（软删）之后，历史从业记录仍要能显示出它当时属于谁、属于哪个类型。
     */
    XhyActorTypeRef getById(Long refId);

    /**
     * 按 id 批量查归属行（**不过滤 {@code deleted}**），返回 id → 归属行。
     * <p>
     * 列表/循环场景一律用它，不要在循环里逐条 {@link #getById}；集合可能超过 1000，
     * 内部用 {@code BatchExecutor} 分批。
     *
     * @param refIds 归属行 id（= 从业记录 id），内部会去重并过滤 null
     */
    Map<Long, XhyActorTypeRef> mapByIds(Collection<Long> refIds);

    /**
     * 查某主体在某类型下**仍然有效**的归属行（{@code deleted = 0}）。
     * 没有则返回 null —— 说明这个主体当前不属于这个类型。
     */
    XhyActorTypeRef findActiveBySubjectAndType(Long subjectId, Long typeId);

    /**
     * 查某类型下这些主体**仍然有效**的归属行（{@code deleted = 0}）。
     * 用途：从"主体 id 集合"反查对应的从业记录（归属行 id = 从业记录 id）。
     * <p>
     * **不按 {@code shId} 过滤**（沿用原来的取数口径）：主体 id（userId / companyId）是全库唯一的，
     * 一个主体只会属于一个协会，所以带上 shId 只是多一个条件、不改变结果。要改成按协会过滤前请先确认这一点。
     */
    List<XhyActorTypeRef> listActiveByTypeAndSubjects(Collection<Long> subjectIds, Long typeId);

    /**
     * 查某主体在某协会下**全部有效**的归属行（{@code deleted = 0}），不限类型。
     * 用途：一个主体可能同时属于多个类型，按主体取全部归属再逐条判类型。
     */
    List<XhyActorTypeRef> listActiveBySubject(Integer shId, Long subjectId);

    /**
     * 查某协会某类型下**全部有效**的归属行（{@code deleted = 0}）。
     * 用途：批量迁移/回刷时按类型取"从业记录 id → 主体 id"。
     */
    List<XhyActorTypeRef> listActiveByType(Integer shId, Long typeId);

    /**
     * 反查：某主体（人 / 单位）属于哪些类型（只返回**未软删**的归属）。
     * <p>
     * <b>不带审核状态条件</b>：归属不随撤审 / 离库 / 退会失效，所以"查从业人员"这类场景
     * 要另外带上 {@code xhy_practitioner.audit_status = 1}（本方法不做这件事）。
     */
    List<Long> listTypeIdsBySubject(Integer shId, Integer subjectType, Long subjectId);

    /**
     * 正查：某类型下有哪些主体（只返回**未软删**的归属）。同样**不带审核状态条件** ——
     * 需要"只算已审核"的场景（从业人员列表 / 统计 / 证书）要自己 join {@code xhy_practitioner}。
     */
    List<Long> listSubjectIdsByType(Integer shId, Integer subjectType, Long typeId);

    /**
     * 数某类型下还有多少**有效**归属行（{@code deleted = 0}）。
     * 用途：删除类型前的占用校验 —— 不只"有从业记录"算占用，"不用从业但被归到这个类型"的人/单位也算，
     * 删掉类型会让这些归属变成悬空引用。
     */
    int countActiveByType(Integer shId, Long typeId);

    // ==================================================================================
    // 写
    // ==================================================================================

    /**
     * 建立（或恢复）一条归属行，返回归属行 id（= 调用方随后要用的从业记录 id）。
     * <p>
     * 三件事按顺序做：① 按去重口径查（**含已软删行**）；② 查到软删行 → 恢复 {@code deleted = 0} 并复用同一个 id
     * （列值都还在，历史从业记录也不至于与旧归属脱钩）；③ 都没有 → 新建。
     * <p>
     * 已有有效行时是**幂等**的：直接返回那个 id，不重复建行。
     */
    Long upsert(Integer shId, Integer subjectType, Long subjectId, Long typeId);

    /**
     * 给**新建的从业记录**批量建归属行（导入链路用；同一批必须是同一个协会 + 同一个类型）。
     * <p>
     * 归属行 id 由调用方给定（= 它刚为从业记录生成的 id），因此本方法只负责"把行建出来"，
     * 不生成 id、也不改调用方已定的 id。插入前会按去重口径查一次（含已软删行）：
     * <ul>
     *   <li>已经有**有效**归属行的主体 → 跳过不插（避免同一主体 + 同一类型出现两条有效归属）；</li>
     *   <li>只存在**已解除**（软删）的历史归属行 → **直接报错**：这时插新行会让历史那条从业记录与旧归属脱钩，
     *       正确做法是先恢复原归属行（{@link #upsert} 会复用它的 id），由调用方决定怎么处理。</li>
     * </ul>
     *
     * @param refIdBySubjectId 主体 id → 归属行 id（= 该主体新建从业记录的 id）
     */
    void batchCreate(Integer shId, Integer subjectType, Long typeId, Map<Long, Long> refIdBySubjectId);
}
