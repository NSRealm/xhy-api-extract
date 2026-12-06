package com.shy.db.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 通用阶段任务-「同步未走到阶段」差异预览 VO（GET /admin/stage/instance/syncPreview 出参）：
 * {@code {syncable, reason?, stages, tasks, skipped}}。
 * <p>
 * 只比较该实例"未来阶段"（快照 sort &gt; 实例当前阶段 sort）及其任务与当前配置的差异；
 * 已过阶段与当前阶段绝不参与比对（保留历史真实，也正是快照的价值）。
 * 已有提交记录的未来阶段整段不参与比对，其条目落在 {@code skipped}（详见 {@link Skipped}）。
 */
public class StageSyncPreviewVo implements Serializable {
    /**
     * 是否可执行同步：仅有差异且实例未归档（state=1）时为 true。
     * false 时前端只展示"无差异/已归档"，不展示同步按钮。
     */
    private Boolean syncable = false;
    /**
     * 不可同步的原因（syncable=false 时有值）：
     * "已归档" / "无差异" / "无差异（部分阶段已有提交记录，已冻结）"（最后一种仅表示无差异且存在冻结阶段）。
     */
    private String reason;
    /**
     * 阶段差异（add/remove/update，按快照顺序 → 再按配置顺序）
     */
    private List<StageChange> stages = new ArrayList<>();
    /**
     * 任务差异（按阶段顺序）
     */
    private List<TaskChange> tasks = new ArrayList<>();
    /**
     * 跳过项：已有提交记录的未来阶段整段不参与同步。组成 = **该冻结阶段 1 条**（target=stage）
     * + **该阶段下确有提交记录的任务各 1 条**（target=task）；零提交、仅被阶段连带跳过的任务不逐条登记
     * （skippedCount 会显示在给客户的提示里，逐条登记会让"1 处数据"看起来像 N 处）。
     * 与 {@code StageSyncResultVo.skippedCount} **同源同长**（都取自比对器的 Plan.skipped）；
     * reason 为固定文案，界面不展示（仅联调排障用）。
     */
    private List<Skipped> skipped = new ArrayList<>();

    /**
     * 是否有差异：供"在途活动未同步数量"统计与前端提示复用（无差异即不提示）；
     * 注意跳过项**不算差异**（"预览说无差异 = 执行不再改"）。
     */
    public boolean hasChange() {
        return !stages.isEmpty() || !tasks.isEmpty();
    }


    /**
     * 阶段差异项。
     */
    public static class StageChange implements Serializable {
        /**
         * 差异类型（StageSyncChangeTypeEnum.key）：add / remove / update
         */
        private String changeType;
        /**
         * 阶段名：add = 配置里的新名；remove / update = 实例快照里的当前名
         */
        private String stageName;
        /**
         * 改名后的新阶段名（仅 update 且确实改名时非空，其余为 null）
         */
        private String newStageName;
        /**
         * 同步后的排序号（add/update 取配置 sort，remove 取快照 sort）
         */
        private Integer sort;
        private static final long serialVersionUID = 1L;

        public StageChange() {
        }

        /**
         * 差异类型（StageSyncChangeTypeEnum.key）：add / remove / update
         */
        public String getChangeType() {
            return this.changeType;
        }

        /**
         * 阶段名：add = 配置里的新名；remove / update = 实例快照里的当前名
         */
        public String getStageName() {
            return this.stageName;
        }

        /**
         * 改名后的新阶段名（仅 update 且确实改名时非空，其余为 null）
         */
        public String getNewStageName() {
            return this.newStageName;
        }

        /**
         * 同步后的排序号（add/update 取配置 sort，remove 取快照 sort）
         */
        public Integer getSort() {
            return this.sort;
        }

        /**
         * 差异类型（StageSyncChangeTypeEnum.key）：add / remove / update
         */
        public void setChangeType(final String changeType) {
            this.changeType = changeType;
        }

        /**
         * 阶段名：add = 配置里的新名；remove / update = 实例快照里的当前名
         */
        public void setStageName(final String stageName) {
            this.stageName = stageName;
        }

        /**
         * 改名后的新阶段名（仅 update 且确实改名时非空，其余为 null）
         */
        public void setNewStageName(final String newStageName) {
            this.newStageName = newStageName;
        }

        /**
         * 同步后的排序号（add/update 取配置 sort，remove 取快照 sort）
         */
        public void setSort(final Integer sort) {
            this.sort = sort;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof StageSyncPreviewVo.StageChange)) return false;
            final StageSyncPreviewVo.StageChange other = (StageSyncPreviewVo.StageChange) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$sort = this.getSort();
            final Object other$sort = other.getSort();
            if (this$sort == null ? other$sort != null : !this$sort.equals(other$sort)) return false;
            final Object this$changeType = this.getChangeType();
            final Object other$changeType = other.getChangeType();
            if (this$changeType == null ? other$changeType != null : !this$changeType.equals(other$changeType)) return false;
            final Object this$stageName = this.getStageName();
            final Object other$stageName = other.getStageName();
            if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
            final Object this$newStageName = this.getNewStageName();
            final Object other$newStageName = other.getNewStageName();
            if (this$newStageName == null ? other$newStageName != null : !this$newStageName.equals(other$newStageName)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof StageSyncPreviewVo.StageChange;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $sort = this.getSort();
            result = result * PRIME + ($sort == null ? 43 : $sort.hashCode());
            final Object $changeType = this.getChangeType();
            result = result * PRIME + ($changeType == null ? 43 : $changeType.hashCode());
            final Object $stageName = this.getStageName();
            result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
            final Object $newStageName = this.getNewStageName();
            result = result * PRIME + ($newStageName == null ? 43 : $newStageName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "StageSyncPreviewVo.StageChange(changeType=" + this.getChangeType() + ", stageName=" + this.getStageName() + ", newStageName=" + this.getNewStageName() + ", sort=" + this.getSort() + ")";
        }
    }


    /**
     * 任务差异项。
     */
    public static class TaskChange implements Serializable {
        /**
         * 差异类型（StageSyncChangeTypeEnum.key）：add / remove / update
         */
        private String changeType;
        /**
         * 所属阶段名（add 取配置阶段名，remove/update 取快照阶段名）
         */
        private String stageName;
        /**
         * 任务名：add = 配置里的新名；remove / update = 实例快照里的当前名
         */
        private String taskName;
        /**
         * 改名后的新任务名（仅 update 且确实改名时非空，其余为 null）
         */
        private String newTaskName;
        private static final long serialVersionUID = 1L;

        public TaskChange() {
        }

        /**
         * 差异类型（StageSyncChangeTypeEnum.key）：add / remove / update
         */
        public String getChangeType() {
            return this.changeType;
        }

        /**
         * 所属阶段名（add 取配置阶段名，remove/update 取快照阶段名）
         */
        public String getStageName() {
            return this.stageName;
        }

        /**
         * 任务名：add = 配置里的新名；remove / update = 实例快照里的当前名
         */
        public String getTaskName() {
            return this.taskName;
        }

        /**
         * 改名后的新任务名（仅 update 且确实改名时非空，其余为 null）
         */
        public String getNewTaskName() {
            return this.newTaskName;
        }

        /**
         * 差异类型（StageSyncChangeTypeEnum.key）：add / remove / update
         */
        public void setChangeType(final String changeType) {
            this.changeType = changeType;
        }

        /**
         * 所属阶段名（add 取配置阶段名，remove/update 取快照阶段名）
         */
        public void setStageName(final String stageName) {
            this.stageName = stageName;
        }

        /**
         * 任务名：add = 配置里的新名；remove / update = 实例快照里的当前名
         */
        public void setTaskName(final String taskName) {
            this.taskName = taskName;
        }

        /**
         * 改名后的新任务名（仅 update 且确实改名时非空，其余为 null）
         */
        public void setNewTaskName(final String newTaskName) {
            this.newTaskName = newTaskName;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof StageSyncPreviewVo.TaskChange)) return false;
            final StageSyncPreviewVo.TaskChange other = (StageSyncPreviewVo.TaskChange) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$changeType = this.getChangeType();
            final Object other$changeType = other.getChangeType();
            if (this$changeType == null ? other$changeType != null : !this$changeType.equals(other$changeType)) return false;
            final Object this$stageName = this.getStageName();
            final Object other$stageName = other.getStageName();
            if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
            final Object this$taskName = this.getTaskName();
            final Object other$taskName = other.getTaskName();
            if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
            final Object this$newTaskName = this.getNewTaskName();
            final Object other$newTaskName = other.getNewTaskName();
            if (this$newTaskName == null ? other$newTaskName != null : !this$newTaskName.equals(other$newTaskName)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof StageSyncPreviewVo.TaskChange;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $changeType = this.getChangeType();
            result = result * PRIME + ($changeType == null ? 43 : $changeType.hashCode());
            final Object $stageName = this.getStageName();
            result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
            final Object $taskName = this.getTaskName();
            result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
            final Object $newTaskName = this.getNewTaskName();
            result = result * PRIME + ($newTaskName == null ? 43 : $newTaskName.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "StageSyncPreviewVo.TaskChange(changeType=" + this.getChangeType() + ", stageName=" + this.getStageName() + ", taskName=" + this.getTaskName() + ", newTaskName=" + this.getNewTaskName() + ")";
        }
    }


    /**
     * 跳过项：有提交记录的未来阶段整段跳过（含其任务），语义是"该阶段的配置已被历史冻结"。
     */
    public static class Skipped implements Serializable {
        /**
         * 跳过对象：stage 阶段 / task 任务
         */
        private String target;
        /**
         * 所属阶段名
         */
        private String stageName;
        /**
         * 任务名（target=stage 时为 null）
         */
        private String taskName;
        /**
         * 固定文案："该阶段已有提交记录，不做同步" / "该任务已有提交记录，不做同步"
         */
        private String reason;
        private static final long serialVersionUID = 1L;

        public Skipped() {
        }

        /**
         * 跳过对象：stage 阶段 / task 任务
         */
        public String getTarget() {
            return this.target;
        }

        /**
         * 所属阶段名
         */
        public String getStageName() {
            return this.stageName;
        }

        /**
         * 任务名（target=stage 时为 null）
         */
        public String getTaskName() {
            return this.taskName;
        }

        /**
         * 固定文案："该阶段已有提交记录，不做同步" / "该任务已有提交记录，不做同步"
         */
        public String getReason() {
            return this.reason;
        }

        /**
         * 跳过对象：stage 阶段 / task 任务
         */
        public void setTarget(final String target) {
            this.target = target;
        }

        /**
         * 所属阶段名
         */
        public void setStageName(final String stageName) {
            this.stageName = stageName;
        }

        /**
         * 任务名（target=stage 时为 null）
         */
        public void setTaskName(final String taskName) {
            this.taskName = taskName;
        }

        /**
         * 固定文案："该阶段已有提交记录，不做同步" / "该任务已有提交记录，不做同步"
         */
        public void setReason(final String reason) {
            this.reason = reason;
        }

        @Override
        public boolean equals(final Object o) {
            if (o == this) return true;
            if (!(o instanceof StageSyncPreviewVo.Skipped)) return false;
            final StageSyncPreviewVo.Skipped other = (StageSyncPreviewVo.Skipped) o;
            if (!other.canEqual((Object) this)) return false;
            final Object this$target = this.getTarget();
            final Object other$target = other.getTarget();
            if (this$target == null ? other$target != null : !this$target.equals(other$target)) return false;
            final Object this$stageName = this.getStageName();
            final Object other$stageName = other.getStageName();
            if (this$stageName == null ? other$stageName != null : !this$stageName.equals(other$stageName)) return false;
            final Object this$taskName = this.getTaskName();
            final Object other$taskName = other.getTaskName();
            if (this$taskName == null ? other$taskName != null : !this$taskName.equals(other$taskName)) return false;
            final Object this$reason = this.getReason();
            final Object other$reason = other.getReason();
            if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
            return true;
        }

        protected boolean canEqual(final Object other) {
            return other instanceof StageSyncPreviewVo.Skipped;
        }

        @Override
        public int hashCode() {
            final int PRIME = 59;
            int result = 1;
            final Object $target = this.getTarget();
            result = result * PRIME + ($target == null ? 43 : $target.hashCode());
            final Object $stageName = this.getStageName();
            result = result * PRIME + ($stageName == null ? 43 : $stageName.hashCode());
            final Object $taskName = this.getTaskName();
            result = result * PRIME + ($taskName == null ? 43 : $taskName.hashCode());
            final Object $reason = this.getReason();
            result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
            return result;
        }

        @Override
        public String toString() {
            return "StageSyncPreviewVo.Skipped(target=" + this.getTarget() + ", stageName=" + this.getStageName() + ", taskName=" + this.getTaskName() + ", reason=" + this.getReason() + ")";
        }
    }

    private static final long serialVersionUID = 1L;

    public StageSyncPreviewVo() {
    }

    /**
     * 是否可执行同步：仅有差异且实例未归档（state=1）时为 true。
     * false 时前端只展示"无差异/已归档"，不展示同步按钮。
     */
    public Boolean getSyncable() {
        return this.syncable;
    }

    /**
     * 不可同步的原因（syncable=false 时有值）：
     * "已归档" / "无差异" / "无差异（部分阶段已有提交记录，已冻结）"（最后一种仅表示无差异且存在冻结阶段）。
     */
    public String getReason() {
        return this.reason;
    }

    /**
     * 阶段差异（add/remove/update，按快照顺序 → 再按配置顺序）
     */
    public List<StageChange> getStages() {
        return this.stages;
    }

    /**
     * 任务差异（按阶段顺序）
     */
    public List<TaskChange> getTasks() {
        return this.tasks;
    }

    /**
     * 跳过项：已有提交记录的未来阶段整段不参与同步。组成 = **该冻结阶段 1 条**（target=stage）
     * + **该阶段下确有提交记录的任务各 1 条**（target=task）；零提交、仅被阶段连带跳过的任务不逐条登记
     * （skippedCount 会显示在给客户的提示里，逐条登记会让"1 处数据"看起来像 N 处）。
     * 与 {@code StageSyncResultVo.skippedCount} **同源同长**（都取自比对器的 Plan.skipped）；
     * reason 为固定文案，界面不展示（仅联调排障用）。
     */
    public List<Skipped> getSkipped() {
        return this.skipped;
    }

    /**
     * 是否可执行同步：仅有差异且实例未归档（state=1）时为 true。
     * false 时前端只展示"无差异/已归档"，不展示同步按钮。
     */
    public void setSyncable(final Boolean syncable) {
        this.syncable = syncable;
    }

    /**
     * 不可同步的原因（syncable=false 时有值）：
     * "已归档" / "无差异" / "无差异（部分阶段已有提交记录，已冻结）"（最后一种仅表示无差异且存在冻结阶段）。
     */
    public void setReason(final String reason) {
        this.reason = reason;
    }

    /**
     * 阶段差异（add/remove/update，按快照顺序 → 再按配置顺序）
     */
    public void setStages(final List<StageChange> stages) {
        this.stages = stages;
    }

    /**
     * 任务差异（按阶段顺序）
     */
    public void setTasks(final List<TaskChange> tasks) {
        this.tasks = tasks;
    }

    /**
     * 跳过项：已有提交记录的未来阶段整段不参与同步。组成 = **该冻结阶段 1 条**（target=stage）
     * + **该阶段下确有提交记录的任务各 1 条**（target=task）；零提交、仅被阶段连带跳过的任务不逐条登记
     * （skippedCount 会显示在给客户的提示里，逐条登记会让"1 处数据"看起来像 N 处）。
     * 与 {@code StageSyncResultVo.skippedCount} **同源同长**（都取自比对器的 Plan.skipped）；
     * reason 为固定文案，界面不展示（仅联调排障用）。
     */
    public void setSkipped(final List<Skipped> skipped) {
        this.skipped = skipped;
    }

    @Override
    public boolean equals(final Object o) {
        if (o == this) return true;
        if (!(o instanceof StageSyncPreviewVo)) return false;
        final StageSyncPreviewVo other = (StageSyncPreviewVo) o;
        if (!other.canEqual((Object) this)) return false;
        final Object this$syncable = this.getSyncable();
        final Object other$syncable = other.getSyncable();
        if (this$syncable == null ? other$syncable != null : !this$syncable.equals(other$syncable)) return false;
        final Object this$reason = this.getReason();
        final Object other$reason = other.getReason();
        if (this$reason == null ? other$reason != null : !this$reason.equals(other$reason)) return false;
        final Object this$stages = this.getStages();
        final Object other$stages = other.getStages();
        if (this$stages == null ? other$stages != null : !this$stages.equals(other$stages)) return false;
        final Object this$tasks = this.getTasks();
        final Object other$tasks = other.getTasks();
        if (this$tasks == null ? other$tasks != null : !this$tasks.equals(other$tasks)) return false;
        final Object this$skipped = this.getSkipped();
        final Object other$skipped = other.getSkipped();
        if (this$skipped == null ? other$skipped != null : !this$skipped.equals(other$skipped)) return false;
        return true;
    }

    protected boolean canEqual(final Object other) {
        return other instanceof StageSyncPreviewVo;
    }

    @Override
    public int hashCode() {
        final int PRIME = 59;
        int result = 1;
        final Object $syncable = this.getSyncable();
        result = result * PRIME + ($syncable == null ? 43 : $syncable.hashCode());
        final Object $reason = this.getReason();
        result = result * PRIME + ($reason == null ? 43 : $reason.hashCode());
        final Object $stages = this.getStages();
        result = result * PRIME + ($stages == null ? 43 : $stages.hashCode());
        final Object $tasks = this.getTasks();
        result = result * PRIME + ($tasks == null ? 43 : $tasks.hashCode());
        final Object $skipped = this.getSkipped();
        result = result * PRIME + ($skipped == null ? 43 : $skipped.hashCode());
        return result;
    }

    @Override
    public String toString() {
        return "StageSyncPreviewVo(syncable=" + this.getSyncable() + ", reason=" + this.getReason() + ", stages=" + this.getStages() + ", tasks=" + this.getTasks() + ", skipped=" + this.getSkipped() + ")";
    }
}
