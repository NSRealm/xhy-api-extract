package com.shy.db.service;

import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.db.entity.XhyFormField;

import java.util.List;
import java.util.Map;

/**
 * 专家分类标签
 */
public interface ExpertTagService {

    void processExpertTagItems(Long id, Integer shId, List<Integer> classificationIds);

    void batchUpdateTags(Integer shId, List<Long> expertIds, List<Integer> tagIds);

    List<Long> getExpertIdsByTagId(Integer shId, Integer tagId);

    void deleteExpertTags(List<Long> expertIds);

    Map<Long, String> getExpertTagNameMap(Integer shId, List<Long> expertIds);

    List<Long> getNotShowExpertIds(Integer shId);

    void syncTagsFromFieldAnswer(SingleFieldAnswer fieldAnswer, XhyFormField field);
}
