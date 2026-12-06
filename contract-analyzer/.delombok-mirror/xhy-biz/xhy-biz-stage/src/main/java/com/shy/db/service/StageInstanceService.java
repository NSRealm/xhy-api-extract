package com.shy.db.service;

import com.shy.common.bo.FormPageBo;
import com.shy.db.bo.StageTaskDraftBo;
import com.shy.db.vo.StageCountPageVo;
import com.shy.db.vo.StageInflightDiffVo;
import com.shy.db.vo.StageInstanceDetailVo;
import com.shy.db.vo.StageLogPageVo;
import com.shy.db.vo.StageRecordVo;
import com.shy.db.vo.StageSyncPreviewVo;
import com.shy.db.vo.StageSyncResultVo;
import com.shy.db.vo.StageSupplementTaskVo;
import com.shy.db.vo.StageTaskDraftVo;
import com.shy.db.vo.StageTaskSubmitVo;
import com.shy.db.vo.StageTaskVo;

import java.util.List;
import java.util.Map;

/**
 * 通用阶段任务引擎-执行层：实例创建、任务清单、提交/确认/退回、阶段推进/特批/回退/完成、统计与流水、
 * 「同步未走到阶段」（未来阶段快照按当前配置对齐）。
 * <p>
 * 本层是阶段引擎的核心：快照生成、任务状态派生、推进判据都在这里，前端只展示不判定。
 * <p>
 * 权限口径（{@link StagePermissionChecker}）：提交任务 = 实例归属方（owner_branch_id=0 时仅总会，>0 时为该分支机构或总会代录）；
 * 确认/退回、推进/特批/回退、完成、同步未走到阶段 = 仅总会；shId 由接口传入但与登录上下文不一致时一律拒绝。
 */
public interface StageInstanceService {

    /**
     * 按当前阶段/任务定义生成实例快照（xhy_stage_instance_stage_snapshot / xhy_stage_instance_task_snapshot），
     * 第一个阶段 status=1 进行中，实例 state=1、current_stage_id / current_sort 落第一个阶段。
     * <p>
     * 业务侧编排（如发起活动）在同一事务内调用本方法：业务主体写库 + 建实例 + 提交记录必须原子。
     *
     * @param shId          协会id
     * @param bizType       业务类型（StageBizTypeEnum）
     * @param configOwnerId 配置归属id（中性维度；专委会活动 = 申报主题 id；null 按 0 处理）
     * @param ownerBranchId 数据归属分支（0=总会/不限，>0=具体分支机构）
     * @param createUserId  实例创建人用户id
     * @return 实例id（xhy_stage_instance.id）
     */
    Long createInstance(Integer shId, Integer bizType, Long configOwnerId, Integer ownerBranchId, Long createUserId);

    /**
     * 实例详情：实例基础信息 + 阶段列表（每阶段带必填完成度 requiredDone / requiredTotal）。
     */
    StageInstanceDetailVo getInstanceDetail(Integer shId, Long instanceId);

    /**
     * 某实例阶段下的任务清单（任务 + 各次提交记录）。
     */
    List<StageTaskVo> getStageTaskList(Integer shId, Long instanceId, Long instanceStageId);

    /**
     * 提交任务（无流程任务 = 提交表单）：校验实例未完成、任务属当前阶段、状态允许提交、提交说明选填、
     * 不是流程任务、表单已配字段（三种口径**共用同一套前置校验**，只在"写记录"这段分叉）。
     * <p>
     * ① {@code recordId == null} —— **新增一份**：写 xhy_stage_task_submit（seq = submit_count + 1），
     *    submit_count 同步 +1（多份任务分多次提交即多份）；
     * ② {@code recordId} 指向**草稿**（status=-1）—— **草稿提升为正式提交**：复用该记录，status -1→1、
     *    落 seq = submit_count + 1，答案先清后落；草稿行转正，不留残行；
     * ③ {@code recordId} 指向**被退回的份**（status=3）—— **重提**：复用那一份，**seq 与 submit_count 都不变**，
     *    原记录从"已退回"回到"待确认"并清空上一轮确认信息。
     * <p>
     * 三种情况都同事务落库：答案按 (formId, recordId) 存 xhy_form_answer + 重算任务状态 + 写留痕（action=1）。
     *
     * @param recordId 为空 = 新增一份；非空只接受本任务下的"草稿"或"已退回"记录
     * @return 提交记录id 与份号（前端用 seq 拼「已提交第 N 份」）
     */
    StageTaskSubmitVo submitTask(Integer shId, Long instanceTaskId, Long recordId, String remark, List<FormPageBo> pages,
                                 Long userId, String userName);

    /**
     * 保存任务草稿（覆盖式：每个实例任务只有一份草稿，后保存者为准）。
     * <p>
     * 与提交共用前置校验与任务行锁；**不做必填/数值范围校验**（允许只填一半就存），
     * 答案仍按 (任务表单 formId, 草稿记录 id) 落 xhy_form_answer，因此回显走既有 pageWithAnswer。
     * 草稿不占份、不计入 submit_count、不写操作流水。
     *
     * @return 草稿记录id（即表单答案的 recordId）
     */
    Long saveTaskDraft(Integer shId, StageTaskDraftBo bo, Long userId, String userName);

    /**
     * 查某实例任务当前的草稿信息（谁、什么时候存的、提交说明）；无草稿返回 null。
     * 答案结构由前端按 formId + draftId 走既有 pageWithAnswer 取。
     */
    StageTaskDraftVo getTaskDraft(Integer shId, Long instanceTaskId);

    /**
     * 删除任务草稿（软删记录 + 清掉其答案），用于「清空重填」；无草稿时幂等返回。
     */
    void deleteTaskDraft(Integer shId, Long instanceTaskId);

    /**
     * 确认任务：条件更新 status=1 → 2（影响 0 行抛「该任务状态已变更，请刷新后重试」），
     * 同事务重算任务聚合状态 + 写留痕。
     */
    void confirmTask(Integer shId, Long recordId, String confirmRemark, Long userId, String userName);

    /**
     * 退回任务：条件更新 status=1 → 3，退回原因必填；同事务重算任务聚合状态 + 写留痕。
     */
    void rejectTask(Integer shId, Long recordId, String confirmRemark, Long userId, String userName);

    /**
     * 推进阶段：后端计算必填任务是否全部"已确认"，与 advanceType（1正常/2特批）不符则拒绝；
     * 正常推进记 action=4，特批推进记 action=5（推进说明必填）。
     */
    void advanceStage(Integer shId, Long instanceId, Integer advanceType, String remark, Long userId, String userName);

    /**
     * 回退阶段：回到上一阶段（上一阶段 status=1、当前阶段回 0），任务状态不重置。
     */
    void rollbackStage(Integer shId, Long instanceId, String remark, Long userId, String userName);

    /**
     * 完成（归档）：仅当前阶段为最后一个阶段时可调用，实例 state=2、结束时间落库。
     */
    void finishInstance(Integer shId, Long instanceId, String remark, Long userId, String userName);

    /**
     * 删除（软删）阶段流实例：业务侧删除业务主体时在同一事务内调用。
     * <p>
     * 取舍：**只把主表 xhy_stage_instance.deleted 置 1，不级联软删子表**（实例阶段 / 实例任务 / 提交记录 / 操作留痕）——
     * 子表的查询恒带 instance_id，主表软删后整条阶段流不再可见，级联删只会无谓放大事务范围与锁范围；
     * 留存的子表数据也为误删排查保留线索。若后续需要物理清理，按 instance_id 批量清理即可。
     * <p>
     * 归属校验：shId 必须与登录上下文一致；分支机构身份只能删 owner_branch_id = 自身身份的实例，总会身份可删任意。
     */
    void deleteInstance(Integer shId, Long instanceId);

    /**
     * 阶段分布统计：**节点 = 配置里的阶段**（顺序/名称以配置为准，无实例显示 0），出参 {@code {list, totalAll}} 由本方法直接产出。
     * <p>
     * 数据范围在本层解析（调用方只按语义传入 ownerBranchId，不做任何身份判断）：
     * ① 总会身份（adminBranch = 0）—— 用入参：null = 不限/全部，非空 = 只看该专委会；
     * ② 分支机构身份（adminBranch &gt; 0）—— **忽略入参，强制用登录身份自身**，防越权看别家专委会。
     * totalAll = 全部活动 = 未删除实例总数（含当前阶段已不在配置里的历史实例），在 Service 内求和。
     * <p>
     * configOwnerId 限定统计的配置归属（同一 bizType 多套配置时不能混算）；null 按 0 处理。
     */
    StageCountPageVo getStageCount(Integer shId, Integer bizType, Long configOwnerId, Integer ownerBranchId);

    /**
     * 批量统计各实例的「待处理」提交记录数（业务台账列表角标用），返回 实例id → 条数（无待处理的实例不出现在 Map 里）。
     * <p>
     * 口径由调用方按身份传入 status：1 = 待确认（总会视角），3 = 已退回（分支机构视角，待重提）。
     * 归属校验：shId 必须与登录上下文一致（只读聚合，不额外限制分支——调用方已按自身数据范围取实例id）。
     */
    Map<Long, Integer> countPendingRecords(Integer shId, List<Long> instanceIds, Integer status);

    /**
     * 活动总览「表单记录 / 申请汇总」：某实例下的**全部提交记录**（含阶段/任务快照名、提交说明与确认信息），
     * 按 阶段顺序 → 任务顺序 → 份号 升序，前端两个 tab 共用这一份数据。
     * <p>
     * 归属校验与 {@link #getInstanceDetail} 一致：分支机构身份只能看 owner_branch_id = 自身身份的实例。
     */
    List<StageRecordVo> listInstanceRecords(Integer shId, Long instanceId);

    /**
     * 操作流水（按操作时间倒序分页），出参 {@code {list, total}}（字段名对齐前端读取口径）。
     */
    StageLogPageVo getLogList(Integer shId, Long instanceId, int page, int size);

    /**
     * 「同步未走到阶段」差异预览：只比该实例中 sort &gt; 当前阶段 sort 的**未来阶段**及其任务与当前配置的差异
     * （按 ref_stage_id / ref_task_id 对齐，不做名字匹配），出参 {@code {syncable, reason, stages, tasks, skipped}}。
     * <p>
     * 口径：有差异 → syncable=true；无差异 → syncable=false + reason="无差异"（若同时存在被冻结的阶段，
     * reason 写细为"无差异（部分阶段已有提交记录，已冻结）"）；实例 state=2（已归档）→
     * syncable=false + reason="已归档"（**不报错**，前端只是不展示提示条）。仅总会可调用。
     * <p>
     * 只处理"干净阶段"：该阶段下全部任务都没有提交记录（xhy_stage_task_submit）才参与同步；
     * 已有提交记录的未来阶段（回退阶段后会重新进入视野）整段不参与，并在 {@code skipped} 里登记
     * **该冻结阶段 1 条 + 该阶段下确有提交记录的任务各 1 条**（零提交、仅被阶段连带跳过的任务不逐条登记，
     * 避免给客户的提示条数失真）。跳过项不算差异，故"预览无差异 = 执行不再改"。
     */
    StageSyncPreviewVo getSyncPreview(Integer shId, Long instanceId);

    /**
     * 执行「同步未走到阶段」：把"干净"的未来阶段/任务快照按当前配置对齐 ——
     * 配置新增 → 插快照（阶段 status=0 未开始、任务 status=0 未提交、submit_count=0）；
     * 配置删除 → 软删对应未来快照行及其任务；改名/排序/必填/份数/表单变更 → 更新未来快照行。
     * 已有提交记录的未来阶段**整段跳过**（不改名/排序/删除，其任务也不新增/更新/删除）。
     * <p>
     * 已过阶段与当前阶段绝不动；按 ref id 对齐且无差异时不写库，故**幂等**（重复调用第二次变更计数全 0）。
     * 出参 {@code skippedCount} = 预览出参 {@code skipped} 的长度（按条计），
     * 且**可能六个变更计数全 0 而它 &gt; 0**。单写事务、只做本地写；有实际变更时写一条
     * {@code xhy_stage_log}（action=8 同步未走到阶段，content 末尾附跳过摘要）。
     * 实例 state=2 时拒绝并提示「活动已归档，不能同步阶段配置」；仅总会可调用。
     */
    StageSyncResultVo sync(Integer shId, Long instanceId, Long userId, String userName);

    /**
     * 「在途活动未同步数量」（配置页保存后的提示用）：出参 {@code {inflightCount, inconsistentCount}}。
     * <p>
     * 范围 = 本租户 + 该 bizType + 该配置归属（同一 bizType 多套配置时只看本套）+ 未删除的实例；
     * inflightCount = state=1（进行中）的实例数，
     * inconsistentCount = 其中"未来阶段/任务与当前配置不一致"的实例数（被跳过的已有提交阶段不算不一致）。
     * 实现上按"一次查在途实例 + 一次查配置 + 分批查未来阶段快照 + 分批查这些阶段的任务 + 分批查已有提交的实例任务"
     * 取数后全内存比对，不做逐实例查库（避免 N+1）。仅总会可调用。
     */
    StageInflightDiffVo getInflightDiff(Integer shId, Integer bizType, Long configOwnerId);

    /**
     * 新增「补充材料」= 分支机构自建的**实例级临时任务**（设计说明书 §12，零 DDL）：
     * 先建一张空表单（无页表单口径，字段由客户在字段配置页自配）→ 在**创建时所在阶段**（= 实例当前阶段）
     * 插一条实例任务快照（{@code ref_task_id} 留空是判据、{@code required=0} 不计入推进判据、
     * {@code multi_able=1} 可多份、{@code sort} 排在该阶段既有任务之后）→ 同事务写流水
     * （action=9，content「新增补充材料《X》」）。
     * <p>
     * 权限与前置：**仅该实例归属分支机构**（复用 {@link StagePermissionChecker#assertSubmitAuthority} 判归属，
     * 并额外硬拒总会身份 —— §12.1"入口只给分支机构，总会只看/审核"，提示「补充材料由分支机构自行补充」）；
     * 实例在途（state=1）+ 当前阶段进行中（status=1）。材料名称必填、去首尾空格、长度不超过列宽 64。
     * <p>
     * 建好之后**完全复用现有接口**：提交/重提/确认/退回/清单/详情都不新增（multi_able=1 使"再提交一份"天然生效）。
     *
     * @param taskName 材料名称（同时作为自动创建的表单标题）
     * @return {@code {taskId, formId}}：taskId 用于后续提交/删除，formId 供前端跳字段配置页
     */
    StageSupplementTaskVo createSupplementTask(Integer shId, Long instanceId, String taskName, Long userId,
                                               String userName);

    /**
     * 删除「补充材料」（软删任务行 + 同事务软删其表单）：仅限"实例级补充材料（{@code ref_task_id} 为空）
     * 且**无任何提交记录**"的行，否则提示「该补充材料已提交，不能删除」。
     * <p>
     * 权限：该实例归属分支机构与总会都可删（同样复用 {@link StagePermissionChecker#assertSubmitAuthority}）。
     * 来自阶段配置的任务（{@code ref_task_id} 非空）不允许从这里删 —— 删了配置任务，下次「同步未走到阶段」
     * 会按配置把它补回来，反而制造不一致，配置任务的增删只能走阶段配置页。
     * <p>
     * 只软删、不物理删：提交记录与表单答案保留线索，误删可查。
     */
    void deleteSupplementTask(Integer shId, Long taskId, Long userId, String userName);
}
