package com.shy.common.enums;

public enum UserAttendSubjectTypeEnum {

    LIVE(1, "现场活动", "activity"),

    LEVEL_EXAMINATION(2, "考级活动", "activity"),

    DRAW_LOTS(3, "抽签活动", "activity"),

    MATCH(4, "赛事活动", "activity"),

    CHESS_MATCH(5, "棋类赛事", "activity"),

    TRAINING(6, "在线培训", "training"),

    EXAM(7, "在线考试", "exam"),

    QUESTIONNAIRE(8, "问卷调查", "questionnaire"),

    INFO_COLLECT(9, "信息收集", "questionnaire"),

    VOTE(10, "投票评选", "questionnaire"),

    WORK_COMMISSION(11, "作品投稿", "questionnaire"),

    SUPPLY_DEMAND(12, "供求", "supplyDemand"),

    COMPANY_SHOW(13, "企业展示", "companyShow"),

    COOPERATION(14, "项目合作", "supplyDemand"),

    DATA_REPORT(15, "数据上报", "questionnaire"),

    OFFLINE_TRAINING(16, "线下培训", "activity"),

    CONTINUE_EDUCATION(17, "继续教育", "continueEducation");

    private Integer type;

    private String typeName;

    private String code;

    UserAttendSubjectTypeEnum(Integer type, String typeName, String code) {
        this.type = type;
        this.typeName = typeName;
        this.code = code;
    }

    public static UserAttendSubjectTypeEnum getByType(int type){
        for (UserAttendSubjectTypeEnum value : values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return null;
    }

    public Integer getType() {
        return type;
    }

    public String getTypeName() {
        return typeName;
    }

    public String getCode() {
        return code;
    }
}
