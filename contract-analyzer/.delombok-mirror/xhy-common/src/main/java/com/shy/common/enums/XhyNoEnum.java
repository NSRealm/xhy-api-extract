package com.shy.common.enums;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhaoli
 * @Description 协会易编号枚举
 */
public enum XhyNoEnum {
    CONSTANT(1, "固定"), INCREASE(2, "递增"), VARIABLE(3, "变量"), INCREASE_JOB_LEVEL(4, "递增-会员职级"), CONSTANT_TAG(5, "固定-分类"), INCREASE_TAG(6, "递增-分类"), /**
     * 递增-按分支机构：计数器落在 {@code xhy_no_job_level_config} 的 (规则, 分支机构) 行，
     * 每个分支机构（含总会 branchId=0）各自一条序列；目前仅任职编号使用。
     */
    INCREASE_BRANCH(7, "递增-按分支机构");
    private final int type;
    private final String typeName;
    public static final List<Integer> incrTypes = new ArrayList<>();

    /**
     * 具有自增属性的方式
     */
    static {
        incrTypes.add(INCREASE.getType());
        incrTypes.add(INCREASE_JOB_LEVEL.getType());
        incrTypes.add(INCREASE_TAG.getType());
        incrTypes.add(INCREASE_BRANCH.getType());
    }

    XhyNoEnum(int type, String typeName) {
        this.type = type;
        this.typeName = typeName;
    }

    public static XhyNoEnum getByType(int type) {
        for (XhyNoEnum item : XhyNoEnum.values()) {
            if (item.getType() == type) {
                return item;
            }
        }
        return null;
    }

    public int getType() {
        return this.type;
    }

    public String getTypeName() {
        return this.typeName;
    }
}
