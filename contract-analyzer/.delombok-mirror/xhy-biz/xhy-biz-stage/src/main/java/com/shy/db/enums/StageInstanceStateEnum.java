package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-实例状态：已完成（归档）后全部操作一律拒绝。
 */
public enum StageInstanceStateEnum implements Serializable {
    /**
     * 进行中：可提交任务、确认/退回、推进/回退
     */
    RUNNING(1, "进行中"), /**
     * 已完成（业务侧即"已归档"）：拒绝提交与推进
     */
    FINISHED(2, "已完成");
    private final Integer key;
    private final String desc;

    public static StageInstanceStateEnum getByKey(Integer key) {
        for (StageInstanceStateEnum value : values()) {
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

    private StageInstanceStateEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
