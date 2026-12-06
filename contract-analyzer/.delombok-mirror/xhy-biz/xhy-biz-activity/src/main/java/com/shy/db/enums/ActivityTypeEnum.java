package com.shy.db.enums;

import com.google.common.collect.Lists;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.UserAttendSubjectTypeEnum;
import java.util.List;

/**
 * @author lxl
 * @Description 活动类型枚举
 * @createTime 2023年03月06日 10:49:00
 */
public enum ActivityTypeEnum {
    LIVE(1, "现场活动", SubjectEnum.ACTIVITY_LIVE, UserAttendSubjectTypeEnum.LIVE), LEVEL_EXAMINATION(2, "考级活动", SubjectEnum.ACTIVITY, UserAttendSubjectTypeEnum.LEVEL_EXAMINATION), DRAW_LOTS(3, "抽签活动", SubjectEnum.ACTIVITY, UserAttendSubjectTypeEnum.DRAW_LOTS), MATCH(4, "赛事活动", SubjectEnum.ACTIVITY, UserAttendSubjectTypeEnum.MATCH), CHESS_MATCH(5, "棋类赛事", SubjectEnum.ACTIVITY, UserAttendSubjectTypeEnum.CHESS_MATCH), OFFLINE_TRAINING(6, "线下培训", SubjectEnum.ACTIVITY_OFFLINE_TRAIN, UserAttendSubjectTypeEnum.OFFLINE_TRAINING);
    private final Integer type;
    private final String typeName;
    //报名表单
    private final SubjectEnum subjectForm;
    //参与记录枚举类
    private final UserAttendSubjectTypeEnum attendSubjectType;

    public static List<Integer> hasGroups() {
        return Lists.newArrayList(MATCH.getType(), CHESS_MATCH.getType());
    }

    public static ActivityTypeEnum getTypeName(Integer type) {
        for (ActivityTypeEnum value : values()) {
            if (value.type.equals(type)) {
                return value;
            }
        }
        return LIVE;
    }

    public SubjectEnum getSubjectForm() {
        return subjectForm;
    }

    public static UserAttendSubjectTypeEnum getAttendEnumByType(int type) {
        for (ActivityTypeEnum activityTypeEnum : values()) {
            if (activityTypeEnum.getType().equals(type)) {
                return activityTypeEnum.getAttendSubjectType();
            }
        }
        return null;
    }

    public Integer getType() {
        return this.type;
    }

    public String getTypeName() {
        return this.typeName;
    }

    public UserAttendSubjectTypeEnum getAttendSubjectType() {
        return this.attendSubjectType;
    }

    private ActivityTypeEnum(final Integer type, final String typeName, final SubjectEnum subjectForm, final UserAttendSubjectTypeEnum attendSubjectType) {
        this.type = type;
        this.typeName = typeName;
        this.subjectForm = subjectForm;
        this.attendSubjectType = attendSubjectType;
    }
}
