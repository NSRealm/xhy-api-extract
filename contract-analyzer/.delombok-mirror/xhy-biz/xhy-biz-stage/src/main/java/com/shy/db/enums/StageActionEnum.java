package com.shy.db.enums;

import java.io.Serializable;

/**
 * 通用阶段任务-操作动作类型（xhy_stage_log.action）：详情页"操作流水"按此展示动作名。
 */
public enum StageActionEnum implements Serializable {
    /**
     * 提交任务（分支机构提交表单）
     */
    SUBMIT_TASK(1, "提交任务"), /**
     * 确认任务（总会确认一份答案）
     */
    CONFIRM_TASK(2, "确认任务"), /**
     * 退回任务（总会退回一份答案，退回原因必填）
     */
    REJECT_TASK(3, "退回任务"), /**
     * 推进阶段（必填任务全部已确认后的正常推进）
     */
    ADVANCE_STAGE(4, "推进阶段"), /**
     * 特批推进（必填任务存在缺口，填说明 + 二次确认后推进）
     */
    SPECIAL_ADVANCE_STAGE(5, "特批推进"), /**
     * 回退阶段（回到上一阶段，任务状态不重置）
     */
    ROLLBACK_STAGE(6, "回退阶段"), /**
     * 完成（最后一个阶段归档，实例 state=2）
     */
    FINISH(7, "完成"), /**
     * 同步未走到阶段（把未来阶段的快照按当前配置对齐：新增/改名/移除，仅总会，已过与当前阶段不动）
     */
    SYNC_FUTURE_STAGE(8, "同步未走到阶段"), /**
     * 新增补充材料（分支机构自建的实例级临时任务，见设计说明书 §12）
     */
    ADD_SUPPLEMENT_TASK(9, "新增补充材料"), /**
     * 删除补充材料（无任何提交记录的补充材料才可删，任务行与其表单一起软删）。
     * <p>
     * 与 {@link #ADD_SUPPLEMENT_TASK} 分为两个取值（而不是复用新增）：流水列表直接展示 {@code desc} 作为
     * 动作名，若新增/删除共用一个取值，删除那条会显示成"新增补充材料"，与 content 自相矛盾。
     * 既有 1~8 一律不动，新取值只在末尾追加。
     */
    DELETE_SUPPLEMENT_TASK(10, "删除补充材料");
    private final Integer key;
    private final String desc;

    public static StageActionEnum getByKey(Integer key) {
        for (StageActionEnum value : values()) {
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

    private StageActionEnum(final Integer key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
