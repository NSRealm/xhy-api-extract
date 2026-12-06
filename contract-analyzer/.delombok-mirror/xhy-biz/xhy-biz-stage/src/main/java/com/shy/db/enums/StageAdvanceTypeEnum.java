package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-阶段推进方式（接口入参 advanceType）：
 * 后端按"必填任务是否全部已确认"自行判定，接口传值与判定不符时拒绝，保证前后端口径一致。
 */
public enum StageAdvanceTypeEnum implements Serializable {
    /**
     * 正常推进：必填任务全部已确认
     */
    NORMAL(1, "推进阶段"), /**
     * 特批推进：必填任务存在缺口，填说明 + 二次确认后推进
     */
    SPECIAL(2, "特批推进");
    private final Integer key;
    private final String desc;

    public static StageAdvanceTypeEnum getByKey(Integer key) {
        for (StageAdvanceTypeEnum value : values()) {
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

    private StageAdvanceTypeEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
