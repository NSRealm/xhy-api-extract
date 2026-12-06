package com.shy.db.enums;


import com.shy.common.enums.SubjectEnum;
import com.shy.common.enums.UserAttendSubjectTypeEnum;

import static com.shy.common.enums.SubjectEnum.INFORMATION_COLLECT;
import static com.shy.common.enums.SubjectEnum.QUESTIONNAIRE_NORMAL;

/**
 * @author lxl
 * @date 2021/12/30
 * @desc 问卷类型枚举
 */
public enum QuestionnaireTypeEnum {
    /**
     * 问卷调查
     */
    QUESTIONNAIRE(0,QUESTIONNAIRE_NORMAL, UserAttendSubjectTypeEnum.QUESTIONNAIRE),
    /**
     * 考试题库
     */
    EXAMINATION(1,null, UserAttendSubjectTypeEnum.EXAM),
    /**
     * 投票
     */
    VOTE(2,null, UserAttendSubjectTypeEnum.VOTE),
    /**
     * 信息收集
     */
    INFO_COLLECT(4,INFORMATION_COLLECT, UserAttendSubjectTypeEnum.INFO_COLLECT),
    /**
     * 投稿
     */
    SUBMISSION_WORKS(6, SubjectEnum.SUBMISSION_WORKS, UserAttendSubjectTypeEnum.WORK_COMMISSION),
    /**
     * 数据上报
     */
    DATA_REPORT(7, SubjectEnum.DATA_REPORT, UserAttendSubjectTypeEnum.DATA_REPORT);

    private final int type;

    private final SubjectEnum subjectEnum;

    private final UserAttendSubjectTypeEnum attendSubjectTypeEnum;

    QuestionnaireTypeEnum(int type, SubjectEnum subjectEnum, UserAttendSubjectTypeEnum attendSubjectTypeEnum) {
        this.type = type;
        this.subjectEnum = subjectEnum;
        this.attendSubjectTypeEnum = attendSubjectTypeEnum;
    }

    public int getType() {
        return type;
    }

    public static QuestionnaireTypeEnum getByType(int type) {
        for (QuestionnaireTypeEnum value : values()) {
            if (value.getType() == type) {
                return value;
            }
        }
        return null;
    }

    public SubjectEnum getFormSubjectEnum() {
        return subjectEnum;
    }

    public UserAttendSubjectTypeEnum getAttendSubjectTypeEnum() {
        return attendSubjectTypeEnum;
    }

    public static SubjectEnum getFormSubject(int type) {
        for (QuestionnaireTypeEnum value : values()) {
            if (value.getType() == type) {
                return value.subjectEnum;
            }
        }
        return null;
    }
}
