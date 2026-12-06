package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.bo.FieldSearchConditionBo;
import com.shy.common.enums.FormFieldTypeEnum;
import com.shy.common.vo.SearchFieldVo;
import com.shy.db.context.SearchFieldGetHandlerContext;
import com.shy.db.dao.XhyFieldSearchConditionMapper;
import com.shy.db.entity.XhyFieldSearchCondition;
import com.shy.db.service.FieldSearchService;
import com.shy.db.util.ZPExample;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

/**
 * @author lxl
 * @Description
 * @createTime 2023年09月25日 16:30:00
 */
@Service
public class FieldSearchServiceImpl implements FieldSearchService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(FieldSearchServiceImpl.class);
    @Autowired
    private XhyFieldSearchConditionMapper searchConditionMapper;
    @Autowired
    private SearchFieldGetHandlerContext searchFieldGetHandlerContext;

    @Override
    public List<FieldSearchConditionBo> getConditions(Integer shId, Long subjectId, Integer subjectType) {
        List<XhyFieldSearchCondition> conditionList = searchConditionMapper.getConditionsWithFieldName(shId, subjectId, subjectType);
        List<FieldSearchConditionBo> conditionBos = conditionList.stream().map(e -> {
            FieldSearchConditionBo conditionBo = new FieldSearchConditionBo();
            BeanUtils.copyProperties(e, conditionBo);
            return conditionBo;
        }).collect(Collectors.toList());
        return searchFieldGetHandlerContext.getConditions(shId, subjectType, subjectId, conditionBos);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveConditions(List<XhyFieldSearchCondition> conditions, Long subjectId, Integer subjectType, Integer shId) {
        List<Long> fieldIds = conditions.stream().map(XhyFieldSearchCondition::getFieldId).distinct().collect(Collectors.toList());
        if (fieldIds.size() != conditions.size()) {
            throw new ValidateException("搜索条件不能重复！");
        }
        Map<Long, XhyFieldSearchCondition> existFieldMap = getExistFieldIds(subjectId, subjectType, shId);
        Date now = new Date();
        List<XhyFieldSearchCondition> updateList = conditions.stream().filter(e -> existFieldMap.containsKey(e.getFieldId())).peek(e -> {
            e.setId(existFieldMap.get(e.getFieldId()).getId());
            if (shId != null) {
                e.setShId(shId);
            }
            e.setUpdateTime(now);
        }).collect(Collectors.toList());
        if (!updateList.isEmpty()) {
            searchConditionMapper.batchUpdateSelective(updateList);
        }
        List<XhyFieldSearchCondition> addList = conditions.stream().filter(e -> !existFieldMap.containsKey(e.getFieldId())).peek(e -> {
            if (shId != null) {
                e.setShId(shId);
            }
            e.setCreateTime(now);
            e.setUpdateTime(now);
        }).collect(Collectors.toList());
        if (!addList.isEmpty()) {
            searchConditionMapper.batchInsertSelective(addList);
        }
        List<Long> savedFieldIds = conditions.stream().map(XhyFieldSearchCondition::getFieldId).collect(Collectors.toList());
        List<Integer> deleteIds = existFieldMap.values().stream().filter(e -> !savedFieldIds.contains(e.getFieldId())).map(XhyFieldSearchCondition::getId).collect(Collectors.toList());
        if (!deleteIds.isEmpty()) {
            deleteByIds(deleteIds, shId);
        }
    }

    private Map<Long, XhyFieldSearchCondition> getExistFieldIds(Long subjectId, Integer subjectType, Integer shId) {
        ZPExample example = new ZPExample(XhyFieldSearchCondition.class);
        ZPExample.Criteria criteria = example.or().andEqualTo("subjectId", subjectId).andEqualTo("subjectType", subjectType).andEqualTo("deleted", 0);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        example.selectProperties("id", "fieldId");
        return searchConditionMapper.selectByExample(example).stream().collect(Collectors.toMap(XhyFieldSearchCondition::getFieldId, e -> e));
    }

    private void deleteByIds(List<Integer> deleteIds, Integer shId) {
        ZPExample example = new ZPExample(XhyFieldSearchCondition.class);
        ZPExample.Criteria criteria = example.or().andIn("id", deleteIds);
        if (shId != null) {
            criteria.andEqualTo("shId", shId);
        }
        XhyFieldSearchCondition record = new XhyFieldSearchCondition();
        record.setDeleted(true);
        record.setUpdateTime(new Date());
        searchConditionMapper.updateByExampleSelective(record, example);
    }

    @Override
    public List<SearchFieldVo> checkKeyWord(Integer shId, List<SearchFieldVo> conditions, Long subjectId, int subjectType, boolean canAllEmpty) {
        if (CollUtil.isEmpty(conditions) && !canAllEmpty) {
            throw new ValidateException("请输入查询条件！");
        }
        List<FieldSearchConditionBo> dbList = getConditions(shId, subjectId, subjectType);
        Map<Long, FieldSearchConditionBo> conditionMap = dbList.stream().collect(Collectors.toMap(FieldSearchConditionBo::getFieldId, e -> e));
        AtomicBoolean hasRequire = new AtomicBoolean(false);
        conditions.forEach(e -> {
            FieldSearchConditionBo searchCondition = conditionMap.get(e.getFieldId());
            if (searchCondition == null) {
                throw new ValidateException("不存在的搜索条件！");
            }
            if (Boolean.TRUE.equals(searchCondition.getRequired())) {
                if (!e.hasSearchValue()) {
                    throw new ValidateException(searchCondition.getFieldName() + "为必填项！");
                }
                hasRequire.set(true);
            }
            e.setSortOrder(searchCondition.getSortOrder());
            e.setParamType(searchCondition.getParamType());
            e.setCanVague(searchCondition.getSearchType() == 0);
            e.setSelect(FormFieldTypeEnum.hasOption(e.getParamType()));
        });
        //如果所有都是非必填项，则必须有一项有效的搜索条件
        if (!hasRequire.get() && !canAllEmpty) {
            boolean invalid = true;
            for (SearchFieldVo condition : conditions) {
                if (condition.hasSearchValue()) {
                    invalid = false;
                    break;
                }
            }
            if (invalid) {
                throw new ValidateException("必须存在一项有效的搜索条件！");
            }
        }
        //移除没有输入的查询条件
        conditions.removeIf(e -> !e.hasSearchValue());
        return conditions;
    }

    public List<Long> getSubjectIdsByType(Integer shId, Integer subjectType) {
        ZPExample example = new ZPExample(XhyFieldSearchCondition.class);
        example.or().andEqualTo("shId", shId).andEqualTo("subjectType", subjectType).andEqualTo("deleted", 0);
        example.selectProperties("subjectId");
        return searchConditionMapper.selectByExample(example).stream().map(XhyFieldSearchCondition::getSubjectId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<SearchFieldVo> getSearchField(Integer shId, Long subjectId, Integer subjectType) {
        return searchFieldGetHandlerContext.getSearchFields(shId, subjectType, subjectId);
    }

    @Override
    public List<Object> getEnableSearchList(Integer shId, Integer subjectType) {
        List<Long> subjectIds = getSubjectIdsByType(shId, subjectType);
        return searchFieldGetHandlerContext.getEnableSearchList(shId, subjectType, subjectIds);
    }
}
