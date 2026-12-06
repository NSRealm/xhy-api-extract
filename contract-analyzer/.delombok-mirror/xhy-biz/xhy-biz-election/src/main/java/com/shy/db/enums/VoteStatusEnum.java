package com.shy.db.enums;

public enum VoteStatusEnum {
    NOT_STARTED(0, "未开始"), PROCESSING(1, "表决中"), PASS(2, "已通过"), REFUSE(-1, "未通过");
    private final int key;
    private final String desc;

    public static VoteStatusEnum getByKey(Integer key) {
        for (VoteStatusEnum enu : VoteStatusEnum.values()) {
            if (enu.getKey() == key) {
                return enu;
            }
        }
        return null;
    }

    public int getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private VoteStatusEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
