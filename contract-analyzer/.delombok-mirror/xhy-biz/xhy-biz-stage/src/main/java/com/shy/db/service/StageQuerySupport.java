package com.shy.db.service;

import com.shy.common.util.BatchExecutor;
import com.shy.common.util.CallerStackUtil;
import com.shy.db.dao.XhyStageInstanceMapper;
import com.shy.db.dao.XhyStageInstanceStageSnapshotMapper;
import com.shy.db.dao.XhyStageInstanceTaskSnapshotMapper;
import com.shy.db.dao.XhyStageLogMapper;
import com.shy.db.dao.XhyStageMapper;
import com.shy.db.dao.XhyStageTaskMapper;
import com.shy.db.dao.XhyStageTaskSubmitMapper;
import com.shy.db.entity.XhyStage;
import com.shy.db.entity.XhyStageInstance;
import com.shy.db.entity.XhyStageInstanceStageSnapshot;
import com.shy.db.entity.XhyStageInstanceTaskSnapshot;
import com.shy.db.entity.XhyStageLog;
import com.shy.db.entity.XhyStageTask;
import com.shy.db.entity.XhyStageTaskSubmit;
import com.shy.db.enums.StageInstanceStateEnum;
import com.shy.db.enums.StageTaskStatusEnum;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.StageRecordVo;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 通用阶段任务引擎-命名查询/条件更新小方法集中处（配置层 {@code StageTemplateService} 与执行层
 * {@code StageInstanceService} 共用）。
 * <p>
 * 存在理由（评审意见）：调用点直接写 {@code mapper.selectByExample(buildXxxExample(...))} 要跳两层才知道在查什么；
 * 这里把"构造条件 + 调 Mapper"收成一个**有语义、可复用**的命名方法，业务 Service 里只剩一行
 * {@code getXxxByYyy(...)}，一眼看懂查什么。两个 Service 都要用的查询（如"按 bizType 查阶段定义"）
 * 只在这里实现一份，避免两边各写一份。
 * <p>
 * ZPExample 抽取口径（{@code xhy/AGENTS.md} 硬规则 #3，2026-09-18 改）：**同一套条件被 ≥2 处复用、
 * 或条件复杂（含 {@code or()} / 动态分支 / 多条件拼接）才抽 {@code private buildXxxExample}**；
 * 只在单个查询里用一次的简单等值条件**直接内联在本方法里**，不为凑规则造方法。本类因此只保留
 * {@link #buildPendingRecordExample}（被 {@link #updateRecordConfirmed} / {@link #updateRecordRejected} 两处复用），
 * 其余各处的简单等值条件均已内联到它自己的命名方法里（不再写具体条数，避免每次加方法都要改这句注释）。
 * <p>
 * 无论内联还是抽取，两者共同的红线不变：① 所有查询恒带 {@code sh_id} 与 {@code deleted=0}；
 * ② 排序在 Example 里写死（阶段/任务按 sort，流水按 oper_time 倒序）；
 * ③ 集合规模可能超 1000 的批量查询走 {@link BatchExecutor} 分批，禁止在循环里调 Mapper。
 */
@Component
public class StageQuerySupport {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StageQuerySupport.class);
    @Resource
    private XhyStageMapper stageMapper;
    @Resource
    private XhyStageTaskMapper stageTaskMapper;
    @Resource
    private XhyStageInstanceMapper instanceMapper;
    @Resource
    private XhyStageInstanceStageSnapshotMapper instanceStageMapper;
    @Resource
    private XhyStageInstanceTaskSnapshotMapper instanceTaskMapper;
    @Resource
    private XhyStageTaskSubmitMapper taskSubmitMapper;
    @Resource
    private XhyStageLogMapper stageLogMapper;

    // ==================== 阶段定义 / 任务定义（配置态） ====================
    /**
     * 查某租户某业务类型 + 指定配置归属的阶段定义，按 sort 升序（sort 决定阶段推进顺序）。
     * 用途：配置页列表、初始化幂等判断、整单保存对账、建实例快照、同步比对配置侧、阶段计数。
     * <p>
     * configOwnerId 是**中性的配置归属**（0 = 未分归属的兼容值）：同一 bizType 下可以有多套配置，
     * 不按它过滤会把别的主题的阶段混进来。传 null 按 0 处理（兼容未分归属的历史调用）。
     */
    public List<XhyStage> getStagesByBizType(Integer shId, Integer bizType, Long configOwnerId) {
        // 单次使用的简单等值条件：直接内联（硬规则 #3）；sh_id / deleted=0 / 配置归属 一律带上
        ZPExample example = new ZPExample(XhyStage.class);
        example.and().andEqualTo("shId", shId).andEqualTo("bizType", bizType).andEqualTo("configOwnerId", configOwnerId == null ? 0L : configOwnerId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort asc, id asc ");
        return stageMapper.selectByExample(example);
    }

    /**
     * 查某阶段下的任务定义，按 sort 升序。
     * 用途：配置页整单保存前对账、删除阶段时取该阶段任务。
     */
    public List<XhyStageTask> getTasksByStageId(Integer shId, Long stageId) {
        ZPExample example = new ZPExample(XhyStageTask.class);
        example.and().andEqualTo("shId", shId).andEqualTo("stageId", stageId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort asc, id asc ");
        return stageTaskMapper.selectByExample(example);
    }

    /**
     * 按阶段id集合批量查任务定义，并在内存按 stage_id 分组（一次查回，避免在阶段循环里查库）。
     * 用途：建实例快照、同步比对配置侧、配置页列表。stageIds 为空时返回空 Map（不发起查询）。
     */
    public Map<Long, List<XhyStageTask>> getTasksByStageIds(Integer shId, List<Long> stageIds) {
        // 入参为空时不发起查询：andIn 空集合会拼出无效 SQL，且调用方本来就期望空结果
        if (stageIds.isEmpty()) {
            return Collections.emptyMap();
        }
        ZPExample example = new ZPExample(XhyStageTask.class);
        example.and().andEqualTo("shId", shId).andEqualTo("deleted", false).andIn("stageId", stageIds);
        example.setOrderByClause(" sort asc, id asc ");
        return stageTaskMapper.selectByExample(example).stream().collect(Collectors.groupingBy(XhyStageTask::getStageId));
    }

    /**
     * 按任务定义id集合批量查任务（调用方保证 ids 非空）。
     * 用途：任务整单保存时识别"入参里没出现 = 被删除"的旧任务。
     */
    public List<XhyStageTask> getTasksByIds(Integer shId, List<Long> ids) {
        ZPExample example = new ZPExample(XhyStageTask.class);
        example.and().andEqualTo("shId", shId).andIn("id", ids).andEqualTo("deleted", false);
        return stageTaskMapper.selectByExample(example);
    }

    // ==================== 实例与实例快照 ====================
    /**
     * 查某租户某业务类型 + 指定配置归属下"进行中"（state=1）的实例。
     * 用途：「在途活动未同步数量」的统计范围（已归档实例不算在途；也不应把别的主题的在途实例算进来）。
     */
    public List<XhyStageInstance> getInflightInstancesByBizType(Integer shId, Integer bizType, Long configOwnerId) {
        // 条件：本租户 + 该业务类型 + 该配置归属 + 未删除 + state=1 进行中（无排序需求，靠索引过滤即可）
        ZPExample example = new ZPExample(XhyStageInstance.class);
        example.and().andEqualTo("shId", shId).andEqualTo("bizType", bizType).andEqualTo("configOwnerId", configOwnerId == null ? 0L : configOwnerId).andEqualTo("deleted", false).andEqualTo("state", StageInstanceStateEnum.RUNNING.getKey());
        return instanceMapper.selectByExample(example);
    }

    /**
     * 查某实例的阶段快照，按 sort 升序。
     * 用途：实例详情阶段条、推进/回退/完成取当前与相邻阶段、操作流水的阶段名回填、同步比对的快照侧。
     */
    public List<XhyStageInstanceStageSnapshot> getInstanceStageSnapshots(Integer shId, Long instanceId) {
        ZPExample example = new ZPExample(XhyStageInstanceStageSnapshot.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andEqualTo("deleted", false);
        example.setOrderByClause(" sort asc, id asc ");
        return instanceStageMapper.selectByExample(example);
    }

    /**
     * 查某实例的任务快照，按 sort 升序。
     *
     * @param instanceStageId 传 null = 该实例全部任务（详情、同步比对）；非空 = 只查该阶段的任务（任务清单）
     */
    public List<XhyStageInstanceTaskSnapshot> getInstanceTasks(Integer shId, Long instanceId, Long instanceStageId) {
        // instanceStageId 可空 = 条件随入参可有可无（动态分支），故这一段保留在方法内用 if 拼条件
        ZPExample example = new ZPExample(XhyStageInstanceTaskSnapshot.class);
        ZPExample.Criteria criteria = example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andEqualTo("deleted", false);
        if (instanceStageId != null) {
            criteria.andEqualTo("instanceStageId", instanceStageId);
        }
        example.setOrderByClause(" sort asc, id asc ");
        return instanceTaskMapper.selectByExample(example);
    }

    /**
     * 取某实例阶段现有任务的最大 sort（补充材料要排在该阶段既有任务之后：新行 sort = 本值 + 1）。
     * <p>
     * 取舍：**复用上面的 {@link #getInstanceTasks} 在内存求最大值**，不为一个标量再开一条 SQL ——
     * 一个实例阶段的任务行只有个位数（配置任务 + 少量补充材料），整行取回的代价可忽略；
     * 而 ZPExample 表达不了 {@code max()} 聚合（要用就得新写 XML + Mapper 方法），不值得为它多一条 SQL。
     * 该阶段没有任何任务时返回 0，调用方 +1 即首个 sort。
     */
    public int getMaxTaskSort(Integer shId, Long instanceId, Long instanceStageId) {
        int maxSort = 0;
        for (XhyStageInstanceTaskSnapshot task : getInstanceTasks(shId, instanceId, instanceStageId)) {
            if (task.getSort() != null && task.getSort() > maxSort) {
                maxSort = task.getSort();
            }
        }
        return maxSort;
    }

    /**
     * 只查某实例阶段下的"必填"任务快照（推进判据只算必填，选填任务不阻断推进）。
     */
    public List<XhyStageInstanceTaskSnapshot> getRequiredTasksOfStage(Integer shId, Long instanceId, Long instanceStageId) {
        ZPExample example = new ZPExample(XhyStageInstanceTaskSnapshot.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andEqualTo("instanceStageId", instanceStageId).andEqualTo("required", true).andEqualTo("deleted", false);
        return instanceTaskMapper.selectByExample(example);
    }

    /**
     * 按实例阶段id集合分批查任务快照，并在内存按 instance_stage_id 分组。
     * 用途：在途统计（阶段可能上千，走 BatchExecutor 分批，避免单次超长 IN）；集合为空时返回空 Map。
     */
    public Map<Long, List<XhyStageInstanceTaskSnapshot>> getInstanceTasksByStageIds(Integer shId, List<Long> instanceStageIds) {
        if (instanceStageIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<XhyStageInstanceTaskSnapshot> tasks = BatchExecutor.batch(log, instanceStageIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> {
            ZPExample example = new ZPExample(XhyStageInstanceTaskSnapshot.class);
            example.and().andEqualTo("shId", shId).andIn("instanceStageId", batch).andEqualTo("deleted", false);
            example.setOrderByClause(" sort asc, id asc ");
            return instanceTaskMapper.selectByExample(example);
        });
        return tasks.stream().collect(Collectors.groupingBy(XhyStageInstanceTaskSnapshot::getInstanceStageId));
    }

    // ==================== 提交记录 ====================
    /**
     * 按实例任务id集合查提交记录，并按 instance_task_id 分组（调用方保证 instanceTaskIds 非空）。
     * 用途：实例任务清单回显"历次提交"（一次查回，避免循环里逐任务查库）。
     * <p>
     * **排除草稿（status=-1）**：草稿不是"一份提交"，若混进来会让份数虚高、展开行多出一条"待确认"假记录；
     * 草稿由 {@link #getDraftRecordsByInstanceTasks} 单独取，前端用「草稿 · 保存时间」展示。
     */
    public Map<Long, List<XhyStageTaskSubmit>> getSubmitRecordsByInstanceTasks(Integer shId, Long instanceId, List<Long> instanceTaskIds) {
        ZPExample example = new ZPExample(XhyStageTaskSubmit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andIn("instanceTaskId", instanceTaskIds).andEqualTo("deleted", false).andNotEqualTo("status", StageTaskStatusEnum.DRAFT.getKey());
        example.setOrderByClause(" seq asc, id asc ");
        return taskSubmitMapper.selectByExample(example).stream().collect(Collectors.groupingBy(XhyStageTaskSubmit::getInstanceTaskId));
    }

    /**
     * 某实例任务是否已有提交记录（条数）。
     * 用途：补充材料"**无任何提交记录才可删**"的判据（设计说明书 §12.1）——
     * 已提交过的材料是总会确认的依据，删掉任务会让提交记录悬空，故只要 &gt; 0 就拒绝删除。
     * <p>
     * 「任何提交记录」含待确认/已确认/已退回三种状态，被退回的那一份同样算"已提交过"；
     * **草稿不算**：草稿随任务一起软删即可，不该因为有人点过「保存草稿」就挡住删除。
     * 走 {@code selectCountByExample} 只取条数，不把整行记录取回来（本判据只关心有无）。
     */
    public int countSubmitRecordsByInstanceTask(Integer shId, Long instanceId, Long instanceTaskId) {
        ZPExample example = new ZPExample(XhyStageTaskSubmit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andEqualTo("instanceTaskId", instanceTaskId).andEqualTo("deleted", false).andNotEqualTo("status", StageTaskStatusEnum.DRAFT.getKey());
        return taskSubmitMapper.selectCountByExample(example);
    }

    // ==================== 草稿（status = -1） ====================
    /**
     * 按实例任务id集合批量查草稿，返回 实例任务id → 草稿记录。
     * 用途：任务清单一次回填每个任务的草稿信息（谁、什么时候存的），避免逐任务查库。
     * 每个任务只有一份草稿（覆盖式保存），这里仍按 id 倒序后取第一条兜底历史脏数据。
     */
    public Map<Long, XhyStageTaskSubmit> getDraftRecordsByInstanceTasks(Integer shId, Long instanceId, List<Long> instanceTaskIds) {
        ZPExample example = new ZPExample(XhyStageTaskSubmit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andIn("instanceTaskId", instanceTaskIds).andEqualTo("deleted", false).andEqualTo("status", StageTaskStatusEnum.DRAFT.getKey());
        example.setOrderByClause(" id desc ");
        Map<Long, XhyStageTaskSubmit> result = new HashMap<>();
        for (XhyStageTaskSubmit draft : taskSubmitMapper.selectByExample(example)) {
            // 同一任务若存在多条草稿（历史脏数据），保留 id 最大的一条，与"覆盖式保存"语义一致
            result.putIfAbsent(draft.getInstanceTaskId(), draft);
        }
        return result;
    }

    /**
     * 查某实例任务当前的草稿（最多一份）；无草稿返回 null。
     * 用途：保存草稿时判断"更新还是新增"、读取草稿时回填 draftId 与提交说明。
     */
    public XhyStageTaskSubmit getDraftRecord(Integer shId, Long instanceTaskId) {
        ZPExample example = new ZPExample(XhyStageTaskSubmit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceTaskId", instanceTaskId).andEqualTo("deleted", false).andEqualTo("status", StageTaskStatusEnum.DRAFT.getKey());
        example.setOrderByClause(" id desc ");
        List<XhyStageTaskSubmit> drafts = taskSubmitMapper.selectByExample(example);
        return drafts.isEmpty() ? null : drafts.get(0);
    }

    /**
     * 草稿提升为正式提交：status -1 → 1，落份号/提交说明/提交人/提交时间，返回影响行数
     * （0 行 = 该记录已不是草稿，并发或重复点击时由调用方提示刷新重试）。
     */
    public int updateDraftToSubmitted(Integer shId, Long draftId, Integer seq, String remark, Long userId, String userName, Date now) {
        return taskSubmitMapper.updateDraftToSubmitted(shId, draftId, seq, remark, userId, userName, now, now);
    }

    /**
     * 软删草稿（只允许删 status=-1 的记录，防止误删正式提交），返回影响行数。
     * 用途：用户「清空重填」；补充材料删除时一并清掉其草稿。
     */
    public int softDeleteDraft(Integer shId, Long draftId) {
        XhyStageTaskSubmit update = new XhyStageTaskSubmit();
        update.setDeleted(true);
        update.setUpdateTime(new Date());
        ZPExample example = new ZPExample(XhyStageTaskSubmit.class);
        example.and().andEqualTo("shId", shId).andEqualTo("id", draftId).andEqualTo("status", StageTaskStatusEnum.DRAFT.getKey()).andEqualTo("deleted", false);
        return taskSubmitMapper.updateByExampleSelective(update, example);
    }

    /**
     * 重提被退回的那一份：条件更新 status 3→1（回到"待确认"），写新的提交说明、提交时间与提交人，
     * 并清空上一轮确认信息（确认人/确认时间/确认意见），返回影响行数。
     * **0 行即"该份已不是已退回状态"**（并发或重复点击），调用方据此提示刷新重试。
     * <p>
     * 这条走 XML 显式更新而不是 selective 更新：四个确认字段**必须被清成 null**，
     * 而 selective 更新会跳过 null 列，会把上一轮的退回原因残留到新提交上
     * （见 {@code XhyStageTaskSubmitMapper#updateRejectedToPending}）。
     */
    public int updateRecordResubmitted(Integer shId, Long recordId, String remark, Long userId, String userName, Date now) {
        return taskSubmitMapper.updateRejectedToPending(shId, recordId, remark, userId, userName, now, now);
    }

    /**
     * 确认一份提交：条件更新 status 1→2，返回影响行数。
     * **0 行即"该任务状态已变更"**（重复点击/并发确认），调用方据此提示刷新重试，保证幂等。
     * 条件与实现前的写法完全等价：sh_id + id + status=1 + deleted=0（空值列由 selective 更新跳过）。
     */
    public int updateRecordConfirmed(Integer shId, Long recordId, Long userId, String userName, Date now, String confirmRemark) {
        return taskSubmitMapper.updateByExampleSelective(buildConfirmedRecord(StageTaskStatusEnum.CONFIRMED, userId, userName, now, confirmRemark), buildPendingRecordExample(shId, recordId));
    }

    /**
     * 退回一份提交：条件更新 status 1→3，返回影响行数；语义与 {@link #updateRecordConfirmed} 一致
     * （0 行 = 状态已变更）。
     */
    public int updateRecordRejected(Integer shId, Long recordId, Long userId, String userName, Date now, String confirmRemark) {
        return taskSubmitMapper.updateByExampleSelective(buildConfirmedRecord(StageTaskStatusEnum.REJECTED, userId, userName, now, confirmRemark), buildPendingRecordExample(shId, recordId));
    }

    /**
     * 查某实例"已有提交记录"的实例任务id集合（"干净阶段"判定用：这类阶段整段不参与同步）。
     * 单实例场景复用批量方法，只传一个 id。
     */
    public Set<Long> getSubmittedTaskIdsOfInstance(Integer shId, Long instanceId) {
        return getSubmittedTaskIdsMap(shId, Collections.singletonList(instanceId)).getOrDefault(instanceId, Collections.emptySet());
    }

    /**
     * 分批查这些实例"已有提交记录"的实例任务，并按实例id分组（一次批量查回后内存分组，不做逐实例查询）。
     * 用途：在途统计的"干净阶段"判定。实例集合为空时返回空 Map。
     */
    public Map<Long, Set<Long>> getSubmittedTaskIdsMap(Integer shId, List<Long> instanceIds) {
        if (instanceIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = BatchExecutor.batch(log, instanceIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> taskSubmitMapper.selectSubmittedTaskIdsByInstanceIds(shId, batch));
        return groupSubmittedTaskIds(rows);
    }

    /**
     * 批量统计各实例下"待处理"提交记录数，返回 实例id → 条数。
     * 用途：业务台账列表的「待处理」角标（status=1 待确认 / 3 已退回待重提），一次批量查回，不逐行查库。
     * 实例集合为空时返回空 Map（不发起查询）。
     */
    public Map<Long, Integer> countPendingByInstanceIds(Integer shId, List<Long> instanceIds, Integer status) {
        if (instanceIds == null || instanceIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<Map<String, Object>> rows = BatchExecutor.batch(log, instanceIds, CallerStackUtil.DEFAULT_BATCH_SIZE, batch -> taskSubmitMapper.countPendingByInstanceIds(shId, batch, status));
        Map<Long, Integer> result = new HashMap<>();
        if (rows == null) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            Long instanceId = toLong(row.get("instance_id"));
            Object pending = row.get("pending_count");
            if (instanceId == null || pending == null) {
                continue;
            }
            result.put(instanceId, Integer.valueOf(pending.toString()));
        }
        return result;
    }

    /**
     * 查某实例下全部提交记录（活动总览「表单记录 / 申请汇总」），按 阶段顺序 → 任务顺序 → 份号 升序。
     * 名称一律取实例快照（发生时的名字），配置改名不影响历史记录展示。
     */
    public List<StageRecordVo> getInstanceRecords(Integer shId, Long instanceId) {
        return taskSubmitMapper.selectInstanceRecords(shId, instanceId);
    }

    // ==================== 操作留痕 ====================
    /**
     * 查某实例的操作流水，按 oper_time DESC, id DESC（最新在前）。
     * 分页由调用方 PageHelper.startPage 控制，本方法不写 LIMIT。
     */
    public List<XhyStageLog> getLogsByInstanceId(Integer shId, Long instanceId) {
        ZPExample example = new ZPExample(XhyStageLog.class);
        example.and().andEqualTo("shId", shId).andEqualTo("instanceId", instanceId).andEqualTo("deleted", false);
        example.setOrderByClause(" oper_time desc, id desc ");
        return stageLogMapper.selectByExample(example);
    }

    // ==================== 私有：内存分组工具 ====================
    /**
     * 把"实例id / 实例任务id"两列的查询结果收敛为 实例id → 有提交记录的实例任务id 集合。
     */
    private Map<Long, Set<Long>> groupSubmittedTaskIds(List<Map<String, Object>> rows) {
        Map<Long, Set<Long>> result = new HashMap<>();
        if (rows == null || rows.isEmpty()) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            Long instanceId = toLong(row.get("instance_id"));
            Long taskId = toLong(row.get("instance_task_id"));
            if (instanceId == null || taskId == null) {
                continue;
            }
            result.computeIfAbsent(instanceId, key -> new HashSet<>()).add(taskId);
        }
        return result;
    }

    /**
     * SQL 返回的 Map 取值统一转 Long（驱动可能给 Integer/BigInteger，延续既有 countByInstanceAndStatus 的取值口径）。
     */
    private Long toLong(Object value) {
        return value == null ? null : Long.valueOf(value.toString());
    }

    /**
     * 确认/退回要写的列（两者只有 status 不同，抽一个私有构造方法避免重复）。
     */
    private XhyStageTaskSubmit buildConfirmedRecord(StageTaskStatusEnum status, Long userId, String userName, Date now, String confirmRemark) {
        XhyStageTaskSubmit update = new XhyStageTaskSubmit();
        update.setStatus(status.getKey());
        update.setConfirmUserId(userId);
        update.setConfirmUserName(userName);
        update.setConfirmTime(now);
        update.setConfirmRemark(confirmRemark);
        update.setUpdateTime(now);
        return update;
    }

    // ============ 私有：ZPExample 构建（有门槛：≥2 处复用或条件复杂才抽，其余内联） ============
    /**
     * 条件更新用条件：只允许把"待确认"（status=1）的记录改成已确认/已退回。
     * <p>
     * 这里保留 builder 的依据（硬规则 #3）：同一套条件被 {@link #updateRecordConfirmed} 与
     * {@link #updateRecordRejected} **两处复用**，抽出来才不会两处各写一遍（改条件时只改一处）。
     */
    private ZPExample buildPendingRecordExample(Integer shId, Long recordId) {
        ZPExample example = new ZPExample(XhyStageTaskSubmit.class);
        example.and().andEqualTo("id", recordId).andEqualTo("shId", shId).andEqualTo("status", StageTaskStatusEnum.PENDING.getKey()).andEqualTo("deleted", false);
        return example;
    }
}
