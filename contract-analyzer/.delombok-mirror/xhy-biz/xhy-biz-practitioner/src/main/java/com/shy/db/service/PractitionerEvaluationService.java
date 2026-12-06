package com.shy.db.service;

import com.shy.db.dto.EvaluationRecordDto;
import com.shy.db.entity.XhyPractitionerEvaluationLevel;
import com.shy.db.entity.XhyPractitionerEvaluationRecord;

import java.util.List;
import java.util.Map;

public interface PractitionerEvaluationService {

    Map<String, Object> getEvaluationRecordList(Integer shId, Long practitionerId, Integer page, Integer size);

    void setLevel(Integer shId, List<XhyPractitionerEvaluationRecord> evaluationRecordList);

    List<XhyPractitionerEvaluationLevel> getLevelList(Integer shId);

    void saveEvaluationLevel(XhyPractitionerEvaluationLevel evaluationLevel);

    void deleteLevel(Long id);

    /**
     * 按租户删除评价等级，避免按 id 跨租户删除。
     */
    void deleteLevel(Long id, Integer shId);

    void setCompanyName(List<XhyPractitionerEvaluationRecord> evaluationRecordList);

    XhyPractitionerEvaluationRecord getEvaluationRecordDetail(Long recordId);

    /**
     * 按租户查看评价记录详情。
     */
    XhyPractitionerEvaluationRecord getEvaluationRecordDetail(Long recordId, Integer shId);

    void removeEvaluationRecord(Long recordId);

    /**
     * 按租户删除评价记录。
     */
    void removeEvaluationRecord(Long recordId, Integer shId);

    void commitEvaluationRecord(EvaluationRecordDto evaluationRecordDto);

}
