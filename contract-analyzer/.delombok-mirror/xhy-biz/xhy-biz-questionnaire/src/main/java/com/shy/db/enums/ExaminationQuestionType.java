package com.shy.db.enums;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author lxl
 * @date 2022/4/1
 * @desc
 */
public enum ExaminationQuestionType {

    SINGLE_CHOOSE(1, "单选题", 1),
    MULTI_CHOOSE(0, "多选题", 2),
    INDEFINITE_CHOOSE(6, "不定项选择题", 3),
    JUDGE(3, "判断题", 4),
    FILL(4, "填空题", 5),
    BRIEF(5, "问答题", 6),
    FILL_TWO(42, "填空题-2空", 4),
    FILL_THREE(43, "填空题-3空", 4),
    FILL_FOUR(44, "填空题-4空", 4),
    FILL_FIVE(45, "填空题-5空", 4);

    private final int questionType;

    private final int examinationSort;

    private final String description;

    public int getExaminationSort() {
        return examinationSort;
    }

    public int getQuestionType() {
        return questionType;
    }

    public String getDescription() {
        return description;
    }

    ExaminationQuestionType(int questionType, String description, int examinationSort) {
        this.questionType = questionType;
        this.examinationSort = examinationSort;
        this.description = description;
    }

    public static Integer getQuestionTypeByFillNum(int anserNum) {
        switch (anserNum) {
            case 1:
                return FILL.getQuestionType();
            case 2:
                return FILL_TWO.getQuestionType();
            case 3:
                return FILL_THREE.getQuestionType();
            case 4:
                return FILL_FOUR.getQuestionType();
            case 5:
                return FILL_FIVE.getQuestionType();
        }
        return null;
    }

    public static String getDescByQuestionType(int questionType) {
        for (ExaminationQuestionType value : values()) {
            if (value.questionType == questionType) {
                return value.description;
            }
        }
        return SINGLE_CHOOSE.description;
    }

    public static int getSortByQuestionType(int questionType, Integer customerSort) {
        if (customerSort != null && customerSort > 0) {
            return customerSort;
        }
        for (ExaminationQuestionType value : values()) {
            if (value.questionType == questionType) {
                return value.examinationSort;
            }
        }
        return SINGLE_CHOOSE.examinationSort;
    }

    public static ExaminationQuestionType getQuestionType(String questionTypeDesc) {
        return Arrays.stream(values()).filter(e -> e.description.equals(questionTypeDesc)).findFirst().orElse(null);
    }

    /**
     * 获取所有主观题type
     * @return 获取所有主观题type
     */
    public static List<Integer> subjectiveQuestion() {
        return Stream.of(SINGLE_CHOOSE, MULTI_CHOOSE, INDEFINITE_CHOOSE, JUDGE).map(ExaminationQuestionType::getQuestionType)
                .collect(Collectors.toList());
    }

}
