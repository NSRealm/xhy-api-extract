package com.shy.db.util;

import com.shy.common.util.AssertUtils;
import com.shy.db.entity.XhyStage;
import com.shy.db.entity.XhyStageInstanceStageSnapshot;
import com.shy.db.entity.XhyStageInstanceTaskSnapshot;
import com.shy.db.entity.XhyStageTask;
import com.shy.db.enums.StageSyncChangeTypeEnum;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 通用阶段任务-「同步未走到阶段」纯内存比对器：不查库、不写库，只把"实例快照"与"当前配置"比出差异清单。
 * <p>
 * 三处复用（保证"预览说有什么差异"与"执行改了哪些行"永远是同一套口径，不会出现预览说无差异、
 * 执行却还有变更导致不幂等）：① {@code syncPreview} 出参；② {@code sync} 执行计划；③ {@code inflightDiff}
 * 判断某在途实例是否"仍按旧配置推进"。
 * <p>
 * 比对口径（设计说明书 §1「未走到阶段同步口径」）：
 * ① 只比"未来阶段"（快照 sort &gt; 实例当前阶段 sort）及其任务，已过阶段与当前阶段一律不参与；
 * ② 一律按 {@code ref_stage_id} / {@code ref_task_id} 对齐，**不做名字匹配**；
 * ③ 配置有快照没有 → add；配置已删 → remove；改名/排序/必填/份数/表单变 → update；
 * ④ **只处理"干净阶段"**：该阶段下全部任务都没有提交记录（xhy_stage_task_submit）才参与同步；
 *    已有提交记录的未来阶段**整段跳过**（不改名/不排序/不删除，其任务也不新增/更新/删除），
 *    并逐条登记到 {@link Plan#getSkipped()}。回退阶段后上一阶段会重新进入"未来阶段"视野，
 *    而它的任务可能已有已确认提交 —— 这类阶段的配置已被历史冻结，不能按配置改。
 * ⑤ **实例级补充材料（{@code ref_task_id} 为空，设计说明书 §12）一律不参与比对**：它没有配置行，
 *    不剔除就会被当成"配置里已删除的任务"而在同步时误删；过滤统一放在本方法的任务对齐处，
 *    故"预览里不出现它、执行时也不动它"。
 * <p>
 * 跳过项**不计入变更**（{@link Plan#hasChange()} 只看 stages/tasks），因此"预览无差异 = 执行不再改"与幂等不受影响；
 * 同时 {@code StageSyncResultVo.skippedCount} 与 {@code StageSyncPreviewVo.skipped} 长度同源（都取本类 Plan.skipped）。
 */
public final class StageSyncComparer {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StageSyncComparer.class);
    /**
     * 跳过原因（阶段级）：该阶段下已有提交记录，整段不参与同步
     */
    public static final String SKIP_REASON_STAGE_SUBMITTED = "该阶段已有提交记录，不做同步";
    /**
     * 跳过原因（任务级）：该任务自身已有提交记录（其所属阶段的跳过正是因为这类任务）
     */
    public static final String SKIP_REASON_TASK_SUBMITTED = "该任务已有提交记录，不做同步";
    /**
     * 跳过项 target 取值：阶段
     */
    public static final String TARGET_STAGE = "stage";
    /**
     * 跳过项 target 取值：任务
     */
    public static final String TARGET_TASK = "task";

    private StageSyncComparer() {
    }

    /**
     * 比对差异。
     *
     * @param configStages     当前配置阶段（xhy_stage，deleted=0，按 sort 升序）
     * @param configTaskMap    配置任务按阶段id分组（xhy_stage_task，deleted=0）
     * @param currentSort      实例当前阶段排序号（未来阶段 = 快照 sort &gt; 该值）
     * @param snapshotStages   实例阶段快照（xhy_stage_instance_stage_snapshot，deleted=0；可传全量，本方法自行筛未来阶段）
     * @param snapshotTaskMap  实例任务快照按实例阶段id分组（xhy_stage_instance_task_snapshot，deleted=0）
     * @param submittedTaskIds 本实例"已有提交记录"的实例任务id集合（xhy_stage_task_submit，deleted=0；空集表示没有提交）；
     *                         用于"干净阶段"判定，调用方一次批量查库后传入，本方法只做内存判断
     */
    public static Plan compare(List<XhyStage> configStages, Map<Long, List<XhyStageTask>> configTaskMap, Integer currentSort, List<XhyStageInstanceStageSnapshot> snapshotStages, Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap, Set<Long> submittedTaskIds) {
        int baseSort = currentSort == null ? 0 : currentSort;
        Set<Long> submittedIds = submittedTaskIds == null ? Collections.emptySet() : submittedTaskIds;
        Plan plan = new Plan();
        Map<Long, XhyStage> configStageMap = new HashMap<>();
        for (XhyStage configStage : configStages) {
            configStageMap.put(configStage.getId(), configStage);
        }
        // ① 阶段：快照侧驱动 —— 干净阶段才比对（改名/排序 → update，配置里已找不到 → remove）；
        //    已有提交记录的未来阶段整段跳过，登记到 skipped 后直接 continue
        Map<Long, XhyStageInstanceStageSnapshot> alignedStageMap = new HashMap<>();
        Set<Long> addedStageIds = new LinkedHashSet<>();
        // 全部未来阶段的溯源id（含被跳过的）：配置侧"新增阶段"判重必须认它们，否则会给被跳过的阶段补一条重复的快照行
        Set<Long> snapshotRefStageIds = new HashSet<>();
        for (XhyStageInstanceStageSnapshot snapshotStage : snapshotStages) {
            // 未来阶段之外（已过阶段与当前阶段）绝不参与比对：保留历史真实，这也正是快照的价值
            if (Boolean.TRUE.equals(snapshotStage.getDeleted()) || snapshotStage.getSort() == null || snapshotStage.getSort() <= baseSort) {
                continue;
            }
            Long refStageId = snapshotStage.getRefStageId();
            if (refStageId == null) {
                // 无溯源信息无法对齐（正常数据不会出现：建实例时就写 ref_stage_id）；不能凭"没信息"就删，只告警跳过
                log.warn("同步未走到阶段：阶段快照缺少 ref_stage_id，跳过比对，instanceId={}, instanceStageId={}", snapshotStage.getInstanceId(), snapshotStage.getId());
                continue;
            }
            snapshotRefStageIds.add(refStageId);
            if (isStageSubmitted(snapshotStage, snapshotTaskMap, submittedIds)) {
                // 该阶段已有提交记录（典型是回退后重新进入未来阶段）→ 整段跳过：不改名、不排序、不删除，
                // 其任务同样不新增/更新/删除；语义是该阶段的配置已被历史冻结
                log.warn("同步未走到阶段：阶段已有提交记录，整段跳过，instanceId={}, refStageId={}, stageName={}", snapshotStage.getInstanceId(), refStageId, snapshotStage.getStageName());
                addSkippedItems(plan, snapshotStage, snapshotTaskMap, submittedIds);
                continue;
            }
            XhyStage configStage = configStageMap.get(refStageId);
            if (configStage == null) {
                plan.stages.add(StageChange.remove(snapshotStage));
                continue;
            }
            alignedStageMap.put(refStageId, snapshotStage);
            if (!Objects.equals(snapshotStage.getStageName(), configStage.getStageName()) || !Objects.equals(snapshotStage.getSort(), configStage.getSort())) {
                plan.stages.add(StageChange.update(snapshotStage, configStage));
            }
        }
        // ② 阶段：配置侧驱动 —— 配置新增的阶段补进快照；只补"排在当前阶段之后"的，当前阶段之前的绝不补进来。
        //    已被跳过的阶段（快照里已存在同 ref 的行）不重复补，避免出现重复阶段行
        for (XhyStage configStage : configStages) {
            if (alignedStageMap.containsKey(configStage.getId()) || snapshotRefStageIds.contains(configStage.getId())) {
                continue;
            }
            if (configStage.getSort() != null && configStage.getSort() <= baseSort) {
                continue;
            }
            plan.stages.add(StageChange.add(configStage));
            addedStageIds.add(configStage.getId());
        }
        // ③ 任务：只对齐"在范围内"的阶段 = 快照里已有的未来阶段 + 本次要新增的阶段。
        //    被移除的阶段，其任务随阶段一起软删，不再逐条列差异（避免流水与预览被噪音淹没）
        for (XhyStage configStage : configStages) {
            XhyStageInstanceStageSnapshot snapshotStage = alignedStageMap.get(configStage.getId());
            if (snapshotStage == null && !addedStageIds.contains(configStage.getId())) {
                continue;
            }
            List<XhyStageTask> configTasks = configTaskMap.getOrDefault(configStage.getId(), Collections.emptyList());
            // 快照任务按 ref_task_id 建索引（不做名字匹配）
            Map<Long, XhyStageInstanceTaskSnapshot> snapshotTaskByRef = new HashMap<>();
            if (snapshotStage != null) {
                for (XhyStageInstanceTaskSnapshot snapshotTask : snapshotTaskMap.getOrDefault(snapshotStage.getId(), Collections.emptyList())) {
                    if (Boolean.TRUE.equals(snapshotTask.getDeleted())) {
                        continue;
                    }
                    // 实例级补充材料（ref_task_id 为空，设计说明书 §12）**不参与配置对齐**：它由分支机构自建、
                    // 配置侧没有对应行，若在这里不剔除，会被下面"配置里已没有的任务"判定命中 → 同步时被当成
                    // 配置里删掉的任务而误删。过滤放在比对入口，syncPreview / sync / inflightDiff 三处共用同一口径，
                    // 故"预览里不出现它、执行时也不动它"天然一致。
                    // （唯一例外：整个阶段被配置移除时，它与该阶段下其它任务一起级联软删 —— 该阶段行本身已软删，
                    //   材料留着也无处展示；而只要材料有过任何提交，其阶段就会因"已有提交记录"整段跳过，不会走到这里。）
                    if (snapshotTask.getRefTaskId() == null) {
                        continue;
                    }
                    snapshotTaskByRef.put(snapshotTask.getRefTaskId(), snapshotTask);
                }
            }
            Set<Long> configTaskIds = new HashSet<>(configTasks.size());
            for (XhyStageTask configTask : configTasks) {
                configTaskIds.add(configTask.getId());
                XhyStageInstanceTaskSnapshot snapshotTask = snapshotTaskByRef.get(configTask.getId());
                if (snapshotTask == null) {
                    // 配置新增了任务（或该任务被从别的阶段挪到本阶段）→ 新增快照行
                    plan.tasks.add(TaskChange.add(snapshotStage, configStage, configTask));
                } else if (isTaskChanged(snapshotTask, configTask)) {
                    plan.tasks.add(TaskChange.update(snapshotTask, snapshotStage, configStage, configTask));
                }
            }
            // 配置里已没有的任务（被删或被挪走）→ 移除快照行
            for (Map.Entry<Long, XhyStageInstanceTaskSnapshot> entry : snapshotTaskByRef.entrySet()) {
                if (!configTaskIds.contains(entry.getKey())) {
                    plan.tasks.add(TaskChange.remove(entry.getValue(), snapshotStage, configStage));
                }
            }
        }
        return plan;
    }

    /**
     * 该未来阶段是否"已有提交记录"：其任一所属任务在 xhy_stage_task_submit 里有未删除记录即为真。
     * 这类阶段整段跳过同步（不改名/排序/删除，其任务也不新增/更新/删除），避免改写已承载历史提交的阶段。
     */
    private static boolean isStageSubmitted(XhyStageInstanceStageSnapshot snapshotStage, Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap, Set<Long> submittedTaskIds) {
        if (submittedTaskIds.isEmpty()) {
            // 该实例没有任何提交记录：全部未来阶段都是"干净阶段"，省掉逐任务判断
            return false;
        }
        for (XhyStageInstanceTaskSnapshot task : snapshotTaskMap.getOrDefault(snapshotStage.getId(), Collections.emptyList())) {
            if (submittedTaskIds.contains(task.getId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 登记跳过项（出参 skipped 与 skippedCount 的唯一来源，保证"条数 = 明细长度"）：
     * 阶段 1 条 + **该阶段下确有提交记录的任务各 1 条**（reason 用任务级文案）。
     * <p>
     * 取舍：只登记"确有数据的对象"，被阶段连带跳过（本身零提交）的任务**不逐条登记** ——
     * skippedCount 会出现在给客户的提示里（"另有 N 项因已有提交记录未同步"），若把一个阶段 + N 个零提交任务
     * 都算进去，客户会误以为有 N+1 处数据受影响，而实际只有 1 处；
     * "该阶段内没有提交记录的任务同样不参与同步"这件事由阶段级那一条表达。
     */
    private static void addSkippedItems(Plan plan, XhyStageInstanceStageSnapshot snapshotStage, Map<Long, List<XhyStageInstanceTaskSnapshot>> snapshotTaskMap, Set<Long> submittedTaskIds) {
        plan.skipped.add(SkipItem.stage(snapshotStage.getStageName()));
        for (XhyStageInstanceTaskSnapshot task : snapshotTaskMap.getOrDefault(snapshotStage.getId(), Collections.emptyList())) {
            if (submittedTaskIds.contains(task.getId())) {
                plan.skipped.add(SkipItem.submittedTask(snapshotStage.getStageName(), task.getTaskName()));
            }
        }
    }

    /**
     * 任务是否需要更新：名称/必填/可多份/表单/流程模板/排序任一不同即算变更。
     * 注意流程模板可能"由有变无"，执行侧必须能写空（不能只用 selective 更新）。
     */
    private static boolean isTaskChanged(XhyStageInstanceTaskSnapshot snapshotTask, XhyStageTask configTask) {
        return !Objects.equals(snapshotTask.getTaskName(), configTask.getTaskName()) || !Objects.equals(snapshotTask.getRequired(), configTask.getRequired()) || !Objects.equals(snapshotTask.getMultiAble(), configTask.getMultiAble()) || !Objects.equals(snapshotTask.getFormId(), configTask.getFormId()) || !Objects.equals(snapshotTask.getProcessTemplateId(), configTask.getProcessTemplateId()) || !Objects.equals(snapshotTask.getSort(), configTask.getSort());
    }


    /**
     * 差异清单：执行侧按它落库（插入/更新/软删），预览侧按它出参。
     */
    public static final class Plan {
        /**
         * 阶段差异（顺序：快照侧的 update/remove → 配置侧的新增）
         */
        private final List<StageChange> stages = new ArrayList<>();
        /**
         * 任务差异（按配置阶段顺序）
         */
        private final List<TaskChange> tasks = new ArrayList<>();
        /**
         * 跳过项（有提交记录的未来阶段及其任务）：不计入变更，仅供出参与留痕核对
         */
        private final List<SkipItem> skipped = new ArrayList<>();

        /**
         * 是否有差异（无差异时同步不写库、不写流水，保证幂等）—— 跳过项不算差异
         */
        public boolean hasChange() {
            return !stages.isEmpty() || !tasks.isEmpty();
        }

        /**
         * 阶段差异（顺序：快照侧的 update/remove → 配置侧的新增）
         */
        public List<StageChange> getStages() {
            return this.stages;
        }

        /**
         * 任务差异（按配置阶段顺序）
         */
        public List<TaskChange> getTasks() {
            return this.tasks;
        }

        /**
         * 跳过项（有提交记录的未来阶段及其任务）：不计入变更，仅供出参与留痕核对
         */
        public List<SkipItem> getSkipped() {
            return this.skipped;
        }
    }


    /**
     * 跳过项：某未来阶段因已有提交记录而整段不参与同步（target=stage），
     * 以及该阶段下**确有提交记录**的任务（target=task）；reason 为固定文案。
     * 零提交、仅被阶段连带跳过的任务不逐条登记（避免客户端提示的条数失真）。
     */
    public static final class SkipItem {
        /**
         * 跳过对象：{@link #TARGET_STAGE} 阶段 / {@link #TARGET_TASK} 任务
         */
        private final String target;
        private final String stageName;
        /**
         * 任务名（target=stage 时为 null）
         */
        private final String taskName;
        private final String reason;

        private SkipItem(String target, String stageName, String taskName, String reason) {
            this.target = target;
            this.stageName = stageName;
            this.taskName = taskName;
            this.reason = reason;
        }

        /**
         * 阶段级：该阶段已有提交记录，整段不同步（含其零提交的任务）
         */
        static SkipItem stage(String stageName) {
            return new SkipItem(TARGET_STAGE, stageName, null, SKIP_REASON_STAGE_SUBMITTED);
        }

        /**
         * 任务级：该任务自身已有提交记录
         */
        static SkipItem submittedTask(String stageName, String taskName) {
            return new SkipItem(TARGET_TASK, stageName, taskName, SKIP_REASON_TASK_SUBMITTED);
        }

        /**
         * 跳过对象：{@link #TARGET_STAGE} 阶段 / {@link #TARGET_TASK} 任务
         */
        public String getTarget() {
            return this.target;
        }

        public String getStageName() {
            return this.stageName;
        }

        /**
         * 任务名（target=stage 时为 null）
         */
        public String getTaskName() {
            return this.taskName;
        }

        public String getReason() {
            return this.reason;
        }
    }


    /**
     * 阶段差异项：带齐"快照行"与"配置行"，执行侧直接改/插/删，预览侧取展示名。
     */
    public static final class StageChange {
        private final StageSyncChangeTypeEnum changeType;
        /**
         * 实例阶段快照行（add 时为 null）
         */
        private final XhyStageInstanceStageSnapshot snapshot;
        /**
         * 阶段定义行（remove 时为 null）
         */
        private final XhyStage config;

        private StageChange(StageSyncChangeTypeEnum changeType, XhyStageInstanceStageSnapshot snapshot, XhyStage config) {
            this.changeType = changeType;
            this.snapshot = snapshot;
            this.config = config;
        }

        static StageChange add(XhyStage config) {
            return new StageChange(StageSyncChangeTypeEnum.ADD, null, config);
        }

        static StageChange remove(XhyStageInstanceStageSnapshot snapshot) {
            return new StageChange(StageSyncChangeTypeEnum.REMOVE, snapshot, null);
        }

        static StageChange update(XhyStageInstanceStageSnapshot snapshot, XhyStage config) {
            return new StageChange(StageSyncChangeTypeEnum.UPDATE, snapshot, config);
        }

        /**
         * 展示用阶段名：add 取配置新名，remove/update 取快照旧名
         */
        public String displayStageName() {
            return snapshot == null ? config.getStageName() : snapshot.getStageName();
        }

        /**
         * 展示用新阶段名：只有"确实改名"才给值，仅排序变化时给 null（避免前端误显示成改名）
         */
        public String displayNewStageName() {
            if (changeType != StageSyncChangeTypeEnum.UPDATE || Objects.equals(snapshot.getStageName(), config.getStageName())) {
                return null;
            }
            return config.getStageName();
        }

        /**
         * 同步后的排序号：配置侧有值取配置，否则取快照
         */
        public Integer displaySort() {
            return config == null ? snapshot.getSort() : config.getSort();
        }

        public StageSyncChangeTypeEnum getChangeType() {
            return this.changeType;
        }

        /**
         * 实例阶段快照行（add 时为 null）
         */
        public XhyStageInstanceStageSnapshot getSnapshot() {
            return this.snapshot;
        }

        /**
         * 阶段定义行（remove 时为 null）
         */
        public XhyStage getConfig() {
            return this.config;
        }
    }


    /**
     * 任务差异项：snapshotStage 为 null 表示"其所属阶段也是本次新增的"（执行时用新阶段id回填）。
     */
    public static final class TaskChange {
        private final StageSyncChangeTypeEnum changeType;
        /** 实例任务快照行（add 时为 null） */
        private final XhyStageInstanceTaskSnapshot snapshot;
        /** 所属实例阶段快照行（所属阶段本次新增时为 null） */
        private final XhyStageInstanceStageSnapshot snapshotStage;
        /** 所属阶段定义行 */
        private final XhyStage configStage;
        /** 任务定义行（remove 时为 null） */
        private final XhyStageTask config;

        private TaskChange(StageSyncChangeTypeEnum changeType, XhyStageInstanceTaskSnapshot snapshot, XhyStageInstanceStageSnapshot snapshotStage, XhyStage configStage, XhyStageTask config) {
            this.changeType = changeType;
            this.snapshot = snapshot;
            this.snapshotStage = snapshotStage;
            this.configStage = configStage;
            this.config = config;
        }

        static TaskChange add(XhyStageInstanceStageSnapshot snapshotStage, XhyStage configStage, XhyStageTask config) {
            return new TaskChange(StageSyncChangeTypeEnum.ADD, null, snapshotStage, configStage, config);
        }

        static TaskChange remove(XhyStageInstanceTaskSnapshot snapshot, XhyStageInstanceStageSnapshot snapshotStage, XhyStage configStage) {
            // 断言（设计说明书 §12.4 要求"实施时补断言"）：能进"移除"的只应是配置来源任务 ——
            // 补充材料（ref_task_id 为空）在比对入口已被过滤。这里若还收到它，说明过滤口径被改坏，
            // 宁可当场拒绝同步，也不能把分支机构自建的材料误删（删了不可恢复）。
            AssertUtils.error(snapshot.getRefTaskId() == null, "同步异常：补充材料不参与同步移除");
            return new TaskChange(StageSyncChangeTypeEnum.REMOVE, snapshot, snapshotStage, configStage, null);
        }

        static TaskChange update(XhyStageInstanceTaskSnapshot snapshot, XhyStageInstanceStageSnapshot snapshotStage, XhyStage configStage, XhyStageTask config) {
            return new TaskChange(StageSyncChangeTypeEnum.UPDATE, snapshot, snapshotStage, configStage, config);
        }

        /** 展示用阶段名：add 且阶段也是新增时取配置阶段名，其余取快照阶段名 */
        public String displayStageName() {
            return snapshotStage == null ? configStage.getStageName() : snapshotStage.getStageName();
        }

        /** 展示用任务名：add 取配置新名，remove/update 取快照旧名 */
        public String displayTaskName() {
            return snapshot == null ? config.getTaskName() : snapshot.getTaskName();
        }

        /** 展示用新任务名：只有"确实改名"才给值 */
        public String displayNewTaskName() {
            if (changeType != StageSyncChangeTypeEnum.UPDATE || Objects.equals(snapshot.getTaskName(), config.getTaskName())) {
                return null;
            }
            return config.getTaskName();
        }

        public StageSyncChangeTypeEnum getChangeType() {
            return this.changeType;
        }

        public XhyStageInstanceTaskSnapshot getSnapshot() {
            return this.snapshot;
        }

        public XhyStageInstanceStageSnapshot getSnapshotStage() {
            return this.snapshotStage;
        }

        public XhyStage getConfigStage() {
            return this.configStage;
        }

        public XhyStageTask getConfig() {
            return this.config;
        }
    }
}
