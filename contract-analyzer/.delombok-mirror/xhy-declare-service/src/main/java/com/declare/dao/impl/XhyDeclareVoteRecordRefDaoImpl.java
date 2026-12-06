package com.declare.dao.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.po.XhyDeclareVoteRecordRef;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.mapper.XhyDeclareVoteRecordRefMapper;
import com.declare.dao.XhyDeclareVoteRecordRefDao;
import com.declare.entity.common.XhyBaseDaoImpl;
import com.shy.common.dto.FinalCommentVoteRecordDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 申报记录-表决事项关联表 DAO 实现
 *
 * @author
 * @since 2026-07-27
 */
@Service
public class XhyDeclareVoteRecordRefDaoImpl extends XhyBaseDaoImpl<XhyDeclareVoteRecordRefMapper, XhyDeclareVoteRecordRef, XhyDeclareVoteRecordRef> implements XhyDeclareVoteRecordRefDao {

    @Override
    public List<XhyDeclareVoteRecordRef> findByGroupId(Integer shId, Long groupId) {
        LambdaQueryWrapper<XhyDeclareVoteRecordRef> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyDeclareVoteRecordRef::getShId, shId)
                .eq(XhyDeclareVoteRecordRef::getGroupId, groupId);
        return list(queryWrapper);
    }

    @Override
    public List<XhyDeclareVoteRecordRef> findByVoteIds(Integer shId, List<Long> voteIds) {
        if (voteIds == null || voteIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyDeclareVoteRecordRef> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyDeclareVoteRecordRef::getShId, shId)
                .in(XhyDeclareVoteRecordRef::getVoteId, voteIds);
        return list(queryWrapper);
    }

    @Override
    public XhyDeclareVoteRecordRef findByVoteIdAndGroupId(Integer shId, Long voteId, Long groupId) {
        LambdaQueryWrapper<XhyDeclareVoteRecordRef> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyDeclareVoteRecordRef::getShId, shId)
                .eq(XhyDeclareVoteRecordRef::getVoteId, voteId)
                .eq(XhyDeclareVoteRecordRef::getGroupId, groupId)
                .last("limit 1");
        return getOne(queryWrapper);
    }

    @Override
    public List<XhyDeclareVoteRecordRef> findByRecordIds(Integer shId, List<Long> recordIds) {
        if (recordIds == null || recordIds.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<XhyDeclareVoteRecordRef> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyDeclareVoteRecordRef::getShId, shId)
                .in(XhyDeclareVoteRecordRef::getRecordId, recordIds);
        return list(queryWrapper);
    }

    @Override
    public void deleteByGroupId(Integer shId, Long groupId) {
        LambdaQueryWrapper<XhyDeclareVoteRecordRef> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyDeclareVoteRecordRef::getShId, shId)
                .eq(XhyDeclareVoteRecordRef::getGroupId, groupId);
        remove(queryWrapper);
    }

    @Override
    public void batchInsertFromCreatedVotes(Integer shId, Long groupId, List<FinalCommentVoteRecordDto> createdVotes) {
        if (CollUtil.isEmpty(createdVotes)) {
            return;
        }
        List<XhyDeclareVoteRecordRef> refs = new ArrayList<>();
        for (FinalCommentVoteRecordDto v : createdVotes) {
            if (v.getVoteId() == null) {
                continue;
            }
            XhyDeclareVoteRecordRef ref = new XhyDeclareVoteRecordRef();
            ref.setShId(shId);
            ref.setRecordId(v.getRecordId());
            ref.setVoteId(v.getVoteId());
            ref.setGroupId(groupId);
            ref.setResultTypeIdSnapshot(v.getResultTypeIdSnapshot());
            ref.setResultTypeNameSnapshot(v.getResultTypeNameSnapshot());
            ref.setResultModified(false);
            ref.setCreateTime(new Date());
            refs.add(ref);
        }
        if (CollUtil.isNotEmpty(refs)) {
            batchInsert(refs);
        }
    }

    @Override
    public void markResultModified(Integer shId, List<Long> recordIds,
                                   Map<Long, XhyProjectDeclarationResultTypeBo> currentResults,
                                   List<Long> voteGroupIds) {
        if (CollUtil.isEmpty(recordIds)) {
            return;
        }
        List<Long> filteredRecordIds = recordIds.stream().filter(Objects::nonNull)
                .distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(filteredRecordIds)) {
            return;
        }
        LambdaQueryWrapper<XhyDeclareVoteRecordRef> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyDeclareVoteRecordRef::getShId, shId)
                .in(XhyDeclareVoteRecordRef::getRecordId, filteredRecordIds);
        if (voteGroupIds != null) {
            List<Long> filteredVoteGroupIds = voteGroupIds.stream().filter(Objects::nonNull)
                    .distinct().collect(Collectors.toList());
            if (CollUtil.isEmpty(filteredVoteGroupIds)) {
                return;
            }
            queryWrapper.in(XhyDeclareVoteRecordRef::getGroupId, filteredVoteGroupIds);
        }
        List<XhyDeclareVoteRecordRef> refs = list(queryWrapper);
        if (CollUtil.isEmpty(refs)) {
            return;
        }
        for (XhyDeclareVoteRecordRef ref : refs) {
            XhyProjectDeclarationResultTypeBo current = currentResults == null ? null : currentResults.get(ref.getRecordId());
            if (ref.getResultTypeIdSnapshot() == null && current != null) {
                ref.setResultTypeIdSnapshot(current.getId());
                ref.setResultTypeNameSnapshot(current.getName());
            }
            ref.setResultModified(true);
        }
        batchUpdate(refs);
    }
}
