package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-「同步未走到阶段」的差异类型（出参 changeType）。
 * <p>
 * key 是**字符串**且前端已按 {@code add}/{@code remove}/{@code update} 判读（见设计说明书 §6.1
 * syncPreview 出参形状），故不要改成数字枚举值。
 */
public enum StageSyncChangeTypeEnum implements Serializable {
    /**
     * 配置新增阶段/任务 → 快照插入（阶段 status=0 未开始、任务 status=0 未提交、submit_count=0）
     */
    ADD("add", "新增"), /**
     * 配置删除阶段/任务 → 对应未来快照行及其任务软删
     */
    REMOVE("remove", "移除"), /**
     * 阶段名/排序或任务名/必填/份数/表单变更 → 更新未来快照行
     */
    UPDATE("update", "更新");
    private final String key;
    private final String desc;

    public String getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private StageSyncChangeTypeEnum(final String key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
