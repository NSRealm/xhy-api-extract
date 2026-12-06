package com.declare.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyProjectExpertGroupRecord;
import com.declare.entity.bo.XhyProjectExpertGroupRecordBo;
import com.declare.mapper.XhyProjectExpertGroupRecordMapper;
import com.declare.dao.XhyProjectExpertGroupRecordDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author
 * @since 2025-09-23
 */
@Service
public class XhyProjectExpertGroupRecordDaoImpl extends XhyBaseDaoImpl<XhyProjectExpertGroupRecordMapper, XhyProjectExpertGroupRecord, XhyProjectExpertGroupRecordBo> implements XhyProjectExpertGroupRecordDao {

    @Override
    public List<Long> getRecordByGroupIds(Integer shId, List<Long> groupIds) {
        LambdaQueryWrapper<XhyProjectExpertGroupRecord> wrapper = getLambdaQueryWrapper()
                .in(XhyProjectExpertGroupRecord::getGroupId, groupIds)
                .eq(XhyProjectExpertGroupRecord::getShId, shId)
                .eq(XhyProjectExpertGroupRecord::getDeleted, 0);
        List<XhyProjectExpertGroupRecordBo> recordBoList = selectList(wrapper);
        return recordBoList.stream().map(XhyProjectExpertGroupRecordBo::getRecordId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<XhyProjectExpertGroupRecordBo> getByRecordIds(Integer shId, List<Long> recordIds) {
        if (CollUtil.isEmpty(recordIds)) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyProjectExpertGroupRecord> wrapper = getLambdaQueryWrapper().in(XhyProjectExpertGroupRecord::getRecordId, recordIds)
                .eq(XhyProjectExpertGroupRecord::getShId, shId)
                .eq(XhyProjectExpertGroupRecord::getDeleted, 0);
        return selectList(wrapper);
    }

    @Override
    public List<XhyProjectExpertGroupRecordBo> getRecordList(Integer shId, Long declareId, Long groupId,
                                                             Long projectTypeId, String keyword) {
        return baseMapper.getRecordList(shId, declareId, groupId, projectTypeId, keyword);
    }

    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getRecordPage(Integer shId, Long declareId, Long groupId,
                                                                Integer page, Integer size,
                                                                Long projectTypeId, String keyword) {
        XhyPage<XhyProjectExpertGroupRecordBo> xhyPage = new XhyPage<>(page, size);
        baseMapper.getRecordPage(xhyPage, shId, declareId, groupId, projectTypeId, keyword);
        return xhyPage;
    }

    @Override
    public XhyProjectExpertGroupRecordBo getByRecordId(Integer shId, Long recordId) {
        LambdaQueryWrapper<XhyProjectExpertGroupRecord> wrapper = getLambdaQueryWrapper()
                .eq(XhyProjectExpertGroupRecord::getRecordId, recordId)
                .eq(XhyProjectExpertGroupRecord::getShId, shId)
                .eq(XhyProjectExpertGroupRecord::getDeleted, 0);
        return selectLimitOne(wrapper);
    }

    @Override
    public XhyProjectExpertGroupRecordBo getExistByGroupId(Long groupId) {
        LambdaQueryWrapper<XhyProjectExpertGroupRecord> wrapper = getLambdaQueryWrapper()
                .eq(XhyProjectExpertGroupRecord::getGroupId, groupId)
                .eq(XhyProjectExpertGroupRecord::getDeleted, 0);
        return selectLimitOne(wrapper);
    }

    @Override
    public Map<Long, String> getGroupNameByRecordIds(Integer shId, List<Long> recordIds){
        if (CollUtil.isEmpty(recordIds)) {
            return new HashMap<>(0);
        }
        List<XhyProjectExpertGroupRecordBo> recordBoList = baseMapper.getByRecordIds(shId, recordIds);
        return recordBoList.stream().collect(Collectors.toMap(XhyProjectExpertGroupRecordBo::getRecordId, XhyProjectExpertGroupRecordBo::getGroupName, (a,b)->a));
    }

    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getRecordListForAssign(Integer shId, Long declareId, Long groupId,
                                                                         Long projectTypeId, Boolean isAssign, String keyword, List<Long> recordIds,
                                                                         Long nodeId, Integer page, Integer size) {
        XhyPage<XhyProjectExpertGroupRecordBo> pageInfo = new XhyPage<>(page, size);
        baseMapper.getRecordListForAssign(pageInfo, shId, declareId, groupId, projectTypeId, keyword, recordIds, nodeId, isAssign);
        return pageInfo;
    }

    @Override
    public XhyPage<XhyProjectExpertGroupRecordBo> getRecordPageWithScore(Integer shId, Long declareId, Long groupId,
                                                                         Integer page, Integer size, Long projectTypeId, String keyword,
                                                                         Long nodeId, boolean sortByScore, boolean asc, Long resultTypeId,
                                                                         boolean excludeClosed) {
        XhyPage<XhyProjectExpertGroupRecordBo> pageInfo = new XhyPage<>(page, size);
        baseMapper.getRecordPageWithScore(pageInfo, shId, declareId, groupId, projectTypeId, keyword, nodeId,
                sortByScore, asc, resultTypeId, excludeClosed);
        return pageInfo;
    }

}
