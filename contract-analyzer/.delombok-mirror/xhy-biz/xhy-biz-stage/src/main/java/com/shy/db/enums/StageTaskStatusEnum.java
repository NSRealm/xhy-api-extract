package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-任务状态。
 * 两处共用（取值语义一致，但取值域不同）：
 * ① xhy_stage_instance_task_snapshot.status —— 任务聚合状态（0未提交 1待确认 2已确认 3已退回），由提交记录派生；
 * ② xhy_stage_task_submit.status —— 单份提交记录状态（-1草稿 / 1待确认 / 2已确认 / 3已退回）。
 * <p>
 * 注意：**草稿(-1)只用于提交记录**，任务聚合状态不使用该值（任务没提交过就是"未提交(0)"）。
 * 草稿占用一个负数而不是 0，是为了让"记录状态"与"任务状态"的 0 语义不打架（0 在任务侧代表"未提交"）。
 */
public enum StageTaskStatusEnum implements Serializable {
    /**
     * 草稿：仅提交记录使用，用户中途暂存、未提交；不占份、不计入任何"已提交"判定
     */
    DRAFT(-1, "草稿"), /**
     * 未提交：该任务下没有任何有效提交记录（任务聚合状态，提交记录不使用）
     */
    NOT_SUBMIT(0, "未提交"), /**
     * 待确认：存在待总会确认的提交记录
     */
    PENDING(1, "待确认"), /**
     * 已确认：全部提交记录都已确认（聚合口径见 StageInstanceService 派生规则）
     */
    CONFIRMED(2, "已确认"), /**
     * 已退回：存在被退回的提交记录，允许重新提交
     */
    REJECTED(3, "已退回");
    private final Integer key;
    private final String desc;

    public static StageTaskStatusEnum getByKey(Integer key) {
        for (StageTaskStatusEnum value : values()) {
            if (value.key.equals(key)) {
                return value;
            }
        }
        return null;
    }

    public Integer getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private StageTaskStatusEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
