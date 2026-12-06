package com.shy.common.enums;

/**
 * 微信二维码业务类型
 */
public enum WxCodeTypeEnum {
    WX_CODE_ACTIVITY(0, "活动"), WX_CODE_COURSE(1, "课程"), WX_CODE_EXAMINATION(2, "考试"), WX_CODE_KNOWLEDGE_RACE(3, "知识竞赛"), WX_CODE_DAILY_ANSWER(4, "每日答题");
    private final int key;
    private final String desc;

    public int getKey() {
        return this.key;
    }

    public String getDesc() {
        return this.desc;
    }

    private WxCodeTypeEnum(final int key, final String desc) {
        this.key = key;
        this.desc = desc;
    }
}
