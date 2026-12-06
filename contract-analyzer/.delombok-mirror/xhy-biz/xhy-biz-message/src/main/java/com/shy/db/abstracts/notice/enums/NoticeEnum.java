package com.shy.db.abstracts.notice.enums;

public enum NoticeEnum {

    /**
     * 资源分配
     */
    ACTIVITY_RESOURCE(1, "资源分配"),

    /**
     * 在线培训报名用户
     */
    TRAIN_USER(2, "在线培训"),

    /**
     * 会议排座
     */
    MEETING_SEAT(3, "会议排座");

    private final int subjectType;

    private final String desc;

    NoticeEnum(int subjectType, String desc) {
        this.subjectType = subjectType;
        this.desc = desc;
    }

    public String getDesc() {
        return desc;
    }

    public int getSubjectType() {
        return subjectType;
    }

}
