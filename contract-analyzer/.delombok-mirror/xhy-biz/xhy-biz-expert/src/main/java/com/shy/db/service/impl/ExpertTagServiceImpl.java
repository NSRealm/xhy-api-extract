package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.bo.FormAnswerItem;
import com.shy.common.dto.SingleFieldAnswer;
import com.shy.common.enums.ClassificationTypeEnum;
import com.shy.common.enums.SubjectEnum;
import com.shy.common.event.TagDeleteEvent;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpExpertTagMapper;
import com.shy.db.entity.XhyClassification;
import com.shy.db.entity.XhyFormField;
import com.shy.db.entity.ZpExpertTag;
import com.shy.db.service.ClassificationService;
import com.shy.db.service.ExpertTagService;
import com.shy.db.service.FormService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.shy.common.enums.StaticFieldPool.CLASSIFICATION_ID_LIST;

@Service
public class ExpertTagServiceImpl implements ExpertTagService {

    @Autowired
    private ZpExpertTagMapper expertTagMapper;
    @Autowired
    private ClassificationService classificationService;
    @Autowired
    private FormService formService;

    @Override
    public void processExpertTagItems(Long id, Integer shId, List<Integer> classificationIds) {
        if (classificationIds == null) {
            return;
        }
        List<ZpExpertTag> expertTags = getExpertTags(id);
        List<Integer> oldIds = expertTags.stream().map(ZpExpertTag::getTagId).distinct().collect(Collectors.toList());
        List<ZpExpertTag> adds = classificationIds.stream()
                .filter(e -> !oldIds.contains(e))
                .map(e -> {
                    ZpExpertTag tag = new ZpExpertTag();
                    tag.setShId(shId);
                    tag.setExpertId(id);
                    tag.setTagId(e);
                    tag.setId(SequenceUtils.getLongSequence());
                    return tag;
                }).collect(Collectors.toList());
        if (!adds.isEmpty()) {
            expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(adds);
        }
        List<Integer> deleteIds = oldIds.stream().filter(e -> !classificationIds.contains(e)).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteExpertTagByTagIds(deleteIds, id);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchUpdateTags(Integer shId, List<Long> expertIds, List<Integer> tagIds) {
        deleteExpertTags(expertIds);
        Date now = new Date();
        List<ZpExpertTag> expertTagList = expertIds.stream().flatMap(e -> tagIds.stream().map(t -> {
            ZpExpertTag expertTag = new ZpExpertTag();
            expertTag.setExpertId(e);
            expertTag.setTagId(t);
            expertTag.setId(SequenceUtils.getLongSequence());
            expertTag.setShId(shId);
            expertTag.setUpdateTime(now);
            expertTag.setCreateTime(now);
            return expertTag;
        })).collect(Collectors.toList());
        expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(expertTagList);
        Map<Integer, String> tagNameMap = classificationService.getTagNameByIds(shId, tagIds);
        List<FormAnswerItem> answerItems = tagIds.stream().map(e -> {
            FormAnswerItem item = new FormAnswerItem();
            item.setAnswer(tagNameMap.get(e));
            item.setBizValue(e.toString());
            return item;
        }).collect(Collectors.toList());
        formService.upsertSingleFieldAnswerByRecordIds(shId, CLASSIFICATION_ID_LIST, SubjectEnum.EXPERT_FIELD_FORM, expertIds, answerItems);
    }

    @Override
    public List<Long> getExpertIdsByTagId(Integer shId, Integer tagId) {
        return expertTagMapper.getExpertIdsByTagId(shId, tagId);
    }

    @Override
    public void deleteExpertTags(List<Long> ids) {
        ZPExample example = new ZPExample(ZpExpertTag.class);
        example.or().andIn("expertId", ids);
        ZpExpertTag expertTag = new ZpExpertTag();
        expertTag.setDeleted(1);
        expertTagMapper.updateByExampleSelective(expertTag, example);
    }

    @Override
    public Map<Long, String> getExpertTagNameMap(Integer shId, List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new HashMap<>(0);
        }
        ZPExample example = new ZPExample(ZpExpertTag.class);
        example.or().andIn("expertId", ids).andEqualTo("deleted", 0);
        List<ZpExpertTag> expertTags = expertTagMapper.selectByExample(example);
        List<XhyClassification> classificationList = classificationService.getListByType(shId, ClassificationTypeEnum.EXPERT.getType(), null);
        Map<Integer, String> tagNameMap = classificationList.stream().collect(Collectors.toMap(XhyClassification::getId, XhyClassification::getTagName));
        return expertTags.stream().collect(Collectors.groupingBy(
                ZpExpertTag::getExpertId,
                Collectors.mapping(e -> tagNameMap.getOrDefault(e.getTagId(), ""), Collectors.joining(","))));
    }

    @Override
    public List<Long> getNotShowExpertIds(Integer shId) {
        return expertTagMapper.getNotShowExpertIds(shId);
    }

    @Override
    public void syncTagsFromFieldAnswer(SingleFieldAnswer fieldAnswer, XhyFormField field) {
        if (!CLASSIFICATION_ID_LIST.getFieldProperty().equals(field.getFieldProperty())) {
            return;
        }
        deleteExpertTags(Collections.singletonList(fieldAnswer.getRecordId()));
        List<ZpExpertTag> addInfo = fieldAnswer.getAnswers().stream().map(e -> {
            ZpExpertTag expertTag = new ZpExpertTag();
            expertTag.setId(SequenceUtils.getLongSequence());
            expertTag.setShId(field.getShId());
            expertTag.setExpertId(fieldAnswer.getRecordId());
            expertTag.setTagId(Integer.parseInt(e.getBizValue()));
            expertTag.setCreateTime(new Date());
            return expertTag;
        }).collect(Collectors.toList());
        if (!addInfo.isEmpty()) {
            expertTagMapper.batchInsertSelectiveWithoutGeneratedKeys(addInfo);
        }
    }

    @EventListener(TagDeleteEvent.class)
    public void cleanTag(TagDeleteEvent event) {
        if (!event.getType().equals(ClassificationTypeEnum.EXPERT.getType())) {
            return;
        }
        ZPExample example = new ZPExample(ZpExpertTag.class);
        example.or().andEqualTo("shId", event.getShId()).andEqualTo("tagId", event.getTagId())
                .andEqualTo("deleted", 0);
        List<ZpExpertTag> expertTagList = expertTagMapper.selectByExample(example);
        if (!expertTagList.isEmpty()) {
            expertTagList.forEach(e -> e.setDeleted(1));
            expertTagMapper.batchUpdate(expertTagList);
        }
    }

    private List<ZpExpertTag> getExpertTags(Long id) {
        ZPExample example = new ZPExample(ZpExpertTag.class);
        example.or().andEqualTo("expertId", id).andEqualTo("deleted", 0);
        return expertTagMapper.selectByExample(example);
    }

    private void deleteExpertTagByTagIds(List<Integer> deleteIds, Long expertId) {
        ZPExample example = new ZPExample(ZpExpertTag.class);
        ZpExpertTag zpExpertTag = new ZpExpertTag();
        zpExpertTag.setDeleted(1);
        example.or().andIn("tagId", deleteIds).andEqualTo("expertId", expertId);
        expertTagMapper.updateByExampleSelective(zpExpertTag, example);
    }
}
