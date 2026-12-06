package com.shy.db.service;

import com.shy.common.itfc.ExerciseEnable;
import com.shy.db.entity.*;
import com.shy.db.vo.ExerciseRecordVo;

import java.util.List;

/**
 * @author : zhaoli
 * @version : 1.0
 * @apiNote :
 * @since : 2023/12/13
 */
public interface ExerciseService {

    Long createExercise(Integer shId, String questionnaireIds, List<Long> paperIds, Integer sourceType, Boolean openOn);

    void updateExercise(Long exerciseId, String questionnaireIds, List<Long> paperIds, Integer sourceType, Boolean openOn);

    Object findQuestions(Integer shId, Long exerciseId, Long myUserId, List<Integer> questionIds);

    void saveExerciseQuestion(XhyQuestionExercise exercise);

    Object info(Integer shId, Long exerciseId, Long myUserId);

    XhyExercise getExercise(Long exerciseId);

    void dealExercise(ExerciseEnable exerciseEnable);

    void setExerciseInfo(ExerciseEnable exerciseEnable);

    XhyExerciseRecord unfinishRecord(Long userId, Long exerciseId);

    Object recordInfo(Long userId, Long exerciseId, Long paperId);

    List<TkQuestionnaireQuestions> exerciseQuestions(Integer shId, Long recordId, List<Integer> questionIds);

    XhyExerciseRecord startExercise(Long userId, Long exerciseId);

    void saveQuestion(XhyQuestionExercise exercise);

    void endExercise(Long recordId);

    List<ExerciseRecordVo> getExerciseRecord(ZpExamination examination);

    /**
     * 按考试维度查询错题集
     */
    List<XhyExerciseWrongQuestion> getWrongQuestions(Long userId, Long examinationId);

    /**
     * 删除单条错题
     */
    void deleteWrongQuestion(Long wrongQuestionId, Long userId);
}
