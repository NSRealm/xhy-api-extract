package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-阶段状态（实例阶段快照的状态）：同一实例同时只有一个"进行中"的阶段。
 */
public enum StageStageStatusEnum implements Serializable {
    /**
     * 未开始：尚未进入该阶段，任务不可提交
     */
    NOT_STARTED(0, "未开始"), /**
     * 进行中：当前阶段，任务可提交、可确认
     */
    RUNNING(1, "进行中"), /**
     * 已完成：已离开该阶段，任务只可查看
     */
    FINISHED(2, "已完成");
    private final Integer key;
    private final String desc;

    public static StageStageStatusEnum getByKey(Integer key) {
        for (StageStageStatusEnum value : values()) {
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

    private StageStageStatusEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
