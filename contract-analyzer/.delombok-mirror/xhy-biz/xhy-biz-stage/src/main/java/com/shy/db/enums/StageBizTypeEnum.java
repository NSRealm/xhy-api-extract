package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-业务类型：阶段/任务定义按该维度分组，一期只接入专委会活动。
 * 新业务接入 = 加一个枚举值 + 业务表加 stage_instance_id + 写一份 StageDefaultTemplate 分支。
 */
public enum StageBizTypeEnum implements Serializable {
    /**
     * 专委会活动（业务侧 xhy-biz-committee）
     */
    COMMITTEE_ACTIVITY(1, "专委会活动");
    private final Integer key;
    private final String desc;

    public static StageBizTypeEnum getByKey(Integer key) {
        for (StageBizTypeEnum value : values()) {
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

    private StageBizTypeEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
