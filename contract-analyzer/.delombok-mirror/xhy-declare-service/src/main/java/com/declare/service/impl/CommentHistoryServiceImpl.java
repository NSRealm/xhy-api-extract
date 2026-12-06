package com.declare.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.dao.XhyCommentHistoryDao;
import com.declare.dao.XhyCommentRecordRelationDao;
import com.declare.entity.bo.XhyCommentHistoryBo;
import com.declare.entity.bo.XhyCommentRecordRelationBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.CommentHistoryVoteGroupRow;
import com.declare.entity.dto.RecordSearchDto;
import com.declare.entity.po.XhyCommentHistory;
import com.declare.entity.po.XhyCommentRecordRelation;
import com.declare.mapper.XhyCommentHistoryMapper;
import com.declare.service.CommentHistoryService;
import com.declare.service.ProjectDeclarationService;
import com.declare.service.ProjectResultTypeService;
import com.shy.common.util.AssertUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 评审历史记录表 服务实现类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
@Service
public class CommentHistoryServiceImpl implements CommentHistoryService {

    @Autowired
    private XhyCommentHistoryDao commentHistoryDao;
    @Autowired
    private XhyCommentRecordRelationDao commentRecordRelationDao;
    @Autowired
    private ProjectDeclarationService declarationService;

    @Override
    public XhyCommentHistoryBo getById(Long id) {
        if (id == null) {
            return null;
        }
        return commentHistoryDao.findById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(XhyCommentHistoryBo bo) {
        //保存评审历史记录
        bo.create();
        commentHistoryDao.save(bo);
        //保存关联关系
        if(CollUtil.isNotEmpty(bo.getRecordIds())) {
            List<XhyCommentRecordRelationBo> relationBoList = new ArrayList<>();
            for (Long recordId : bo.getRecordIds()) {
                XhyCommentRecordRelationBo relationBo = new XhyCommentRecordRelationBo();
                relationBo.setRecordId(recordId);
                relationBo.setCommentHistoryId(bo.getId());
                relationBoList.add(relationBo);
            }
            commentRecordRelationDao.batchInsert(relationBoList);
        }
    }

    @Override
    public XhyPage<XhyCommentHistoryBo> getCommentHistoryList(Integer shId, Long declareId, Long nodeId, Integer page, Integer size) {
        LambdaQueryWrapper<XhyCommentHistory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCommentHistory::getShId, shId)
                .eq(XhyCommentHistory::getDeclarationId, declareId)
                .orderByDesc(XhyCommentHistory::getCreateTime);
        if(nodeId != null) {
            wrapper.eq(XhyCommentHistory::getNodeId, nodeId);
        }
        return commentHistoryDao.selectPage(page, size, wrapper);
    }


    @Override
    public XhyPage<XhyProjectDeclareRecordBo> getHistoryRelationList(RecordSearchDto searchDto){
        Long historyId = searchDto.getHistoryId();
        if(historyId == null){
            return XhyPage.empty();
        }
        XhyCommentHistoryBo historyBo = commentHistoryDao.findById(historyId);
        if(historyBo == null){
            return XhyPage.empty();
        }
        //获取关联的申报记录
        LambdaQueryWrapper<XhyCommentRecordRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(XhyCommentRecordRelation::getCommentHistoryId, historyId);
        List<Long> recordIds = commentRecordRelationDao.selectList(wrapper)
                .stream().map(XhyCommentRecordRelation::getRecordId).collect(Collectors.toList());
        if(CollUtil.isEmpty(recordIds)) {
            return XhyPage.empty();
        }
        //查询申报记录详情
        searchDto.setShId(historyBo.getShId());
        searchDto.setDeclarationId(historyBo.getDeclarationId());
        searchDto.setRecordIds(recordIds);
        searchDto.setNeedPage(true);
        //此处情况特殊 历史记录已走过终评节点，所以带上节点id查不出记录；而又需要终评节点的评审结果，故在此单独去查评审结果
        searchDto.setSearchNodeId(null);

        return declarationService.getRecordPage(searchDto);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCommentHistory(XhyCommentHistoryBo bo){
        // 按主键更新前先校验库中记录属于当前协会，避免凭 id 改其他协会的评论历史
        XhyCommentHistory existing = commentHistoryDao.getById(bo.getId());
        AssertUtils.error(existing == null || !Objects.equals(existing.getShId(), bo.getShId()),
                "评论历史不存在或无操作权限");
        bo.update();
        commentHistoryDao.updateById(bo);
    }


}
