package com.shy.common.itfc;

import java.util.List;

/**
 * @author lxl
 * @Description 标识为可练习的
 * @createTime 2024年09月03日 15:34:00
 */
public interface ExerciseEnable {

    Long getExerciseId();

    Integer getShId();

    void setExerciseId(Long exerciseId);

    String getExerciseQuestionnaire();

    void setExerciseQuestionnaire(String exerciseQuestionnaire);

    Boolean getOpenExercise();

    void setOpenExercise(Boolean openOn);

    /**
     * 练习题目来源：0 题库，1 试卷。课堂等未实现方保持题库。
     */
    default Integer getExerciseSourceType() {
        return 0;
    }

    default void setExerciseSourceType(Integer exerciseSourceType) {
    }

    /**
     * 练习试卷 id，按选择顺序。来源为试卷时生效。
     */
    default List<Long> getExercisePaperIds() {
        return null;
    }

    default void setExercisePaperIds(List<Long> exercisePaperIds) {
    }
}
