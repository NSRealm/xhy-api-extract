package com.declare.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.declare.entity.po.XhyProjectNodeVote;
import com.declare.entity.bo.XhyProjectNodeVoteBo;
import com.declare.mapper.XhyProjectNodeVoteMapper;
import com.declare.dao.XhyProjectNodeVoteDao;
import org.springframework.stereotype.Service;
import com.declare.entity.common.XhyBaseDaoImpl;

import java.util.List;

/**
 * @author 
 * @since 2026-07-20
 */
@Service
public class XhyProjectNodeVoteDaoImpl extends XhyBaseDaoImpl<XhyProjectNodeVoteMapper, XhyProjectNodeVote, XhyProjectNodeVoteBo> implements XhyProjectNodeVoteDao {

    @Override
    public XhyProjectNodeVoteBo getExistByNodeIdAndGroupId(Integer shId, Long groupId, Long processNodeId, Long declareId) {
        LambdaQueryWrapper<XhyProjectNodeVote> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getDeclareId, declareId)
                .eq(XhyProjectNodeVote::getExpertGroupId, groupId)
                .eq(XhyProjectNodeVote::getNodeId, processNodeId)
                .eq(XhyProjectNodeVote::getHistoryId, 0L)
                .eq(XhyProjectNodeVote::getVoteType, 1)
                .eq(XhyProjectNodeVote::getActive, true);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public List<XhyProjectNodeVoteBo> getLatestByDeclareIdAndNodeId(Integer shId, Long declareId, Long processNodeId, Long historyId) {
        LambdaQueryWrapper<XhyProjectNodeVote> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getDeclareId, declareId)
                .eq(XhyProjectNodeVote::getHistoryId, historyId)
                .eq(XhyProjectNodeVote::getNodeId, processNodeId)
                .eq(XhyProjectNodeVote::getVoteType, 1)
                .orderByDesc(XhyProjectNodeVote::getId);
        return selectList(queryWrapper);
    }

    @Override
    public List<XhyProjectNodeVoteBo> listByDeclareIdAndNodeId(Integer shId, Long declareId, Long processNodeId, Long historyId) {
        LambdaQueryWrapper<XhyProjectNodeVote> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getDeclareId, declareId)
                .eq(XhyProjectNodeVote::getHistoryId, historyId)
                .eq(XhyProjectNodeVote::getNodeId, processNodeId)
                .eq(XhyProjectNodeVote::getVoteType, 1)
                .orderByDesc(XhyProjectNodeVote::getId);
        return selectList(queryWrapper);
    }

    @Override
    public XhyProjectNodeVoteBo getByVoteGroupId(Integer shId, Long voteGroupId) {
        LambdaQueryWrapper<XhyProjectNodeVote> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getVoteGroupId, voteGroupId)
                .eq(XhyProjectNodeVote::getVoteType, 1)
                .orderByDesc(XhyProjectNodeVote::getId);
        return selectLimitOne(queryWrapper);
    }

    @Override
    public void deleteByVoteGroupId(Integer shId, Long voteGroupId) {
        LambdaQueryWrapper<XhyProjectNodeVote> queryWrapper = getLambdaQueryWrapper();
        queryWrapper.eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getVoteGroupId, voteGroupId);
        remove(queryWrapper);
    }

    @Override
    public XhyProjectNodeVoteBo getActiveProjectElection(Integer shId, Long declareId, Long nodeId, Long expertGroupId) {
        LambdaQueryWrapper<XhyProjectNodeVote> wrapper = getLambdaQueryWrapper()
                .eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getDeclareId, declareId)
                .eq(XhyProjectNodeVote::getNodeId, nodeId)
                .eq(XhyProjectNodeVote::getVoteType, 2)
                .eq(expertGroupId != null, XhyProjectNodeVote::getExpertGroupId, expertGroupId)
                .eq(XhyProjectNodeVote::getActive, true)
                .orderByDesc(XhyProjectNodeVote::getId);
        return selectLimitOne(wrapper);
    }

    @Override
    public List<XhyProjectNodeVoteBo> listProjectElections(Integer shId, Long declareId, Long nodeId, Long historyId,
                                                           Long expertGroupId) {
        LambdaQueryWrapper<XhyProjectNodeVote> wrapper = getLambdaQueryWrapper()
                .eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getDeclareId, declareId)
                .eq(XhyProjectNodeVote::getNodeId, nodeId)
                .eq(XhyProjectNodeVote::getVoteType, 2)
                .eq(historyId != null, XhyProjectNodeVote::getHistoryId, historyId)
                .eq(expertGroupId != null, XhyProjectNodeVote::getExpertGroupId, expertGroupId)
                .orderByDesc(XhyProjectNodeVote::getId);
        return selectList(wrapper);
    }

    @Override
    public XhyProjectNodeVoteBo getByElectionId(Integer shId, Long electionId) {
        LambdaQueryWrapper<XhyProjectNodeVote> wrapper = getLambdaQueryWrapper()
                .eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getElectionId, electionId)
                .eq(XhyProjectNodeVote::getVoteType, 2);
        return selectLimitOne(wrapper);
    }

    @Override
    public void deactivate(Integer shId, Long declareId, Long nodeId, Long expertGroupId) {
        LambdaQueryWrapper<XhyProjectNodeVote> wrapper = getLambdaQueryWrapper()
                .eq(XhyProjectNodeVote::getShId, shId)
                .eq(XhyProjectNodeVote::getDeclareId, declareId)
                .eq(XhyProjectNodeVote::getNodeId, nodeId)
                .eq(expertGroupId != null, XhyProjectNodeVote::getExpertGroupId, expertGroupId)
                .eq(XhyProjectNodeVote::getActive, true);
        XhyProjectNodeVote update = new XhyProjectNodeVote();
        update.setActive(false);
        update(update, wrapper);
    }

}
