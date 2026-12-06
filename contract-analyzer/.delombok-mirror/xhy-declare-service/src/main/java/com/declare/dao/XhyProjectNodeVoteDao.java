package com.declare.dao;

import com.declare.entity.po.XhyProjectNodeVote;
import com.declare.entity.bo.XhyProjectNodeVoteBo;
import com.declare.entity.common.XhyBaseDao;

import java.util.List;

/**
 * @author
 * @since 2026-07-20
 */
public interface XhyProjectNodeVoteDao extends XhyBaseDao<XhyProjectNodeVote, XhyProjectNodeVoteBo> {

    XhyProjectNodeVoteBo getExistByNodeIdAndGroupId(Integer shId, Long groupId, Long processNodeId, Long declareId);

    /**
     * 按申报+节点查询最新的表决分组关联（不限制专家组，用于终审议事表决场景）
     */
    List<XhyProjectNodeVoteBo> getLatestByDeclareIdAndNodeId(Integer shId, Long declareId, Long processNodeId, Long historyId);

    /**
     * 按申报+节点查询所有表决分组关联（按 id DESC），用于表决历史列表
     */
    List<XhyProjectNodeVoteBo> listByDeclareIdAndNodeId(Integer shId, Long declareId, Long processNodeId, Long historyId);

    /**
     * 按表决分组ID查询申报节点关联（从表决分组反查申报/节点）
     */
    XhyProjectNodeVoteBo getByVoteGroupId(Integer shId, Long voteGroupId);

    /**
     * 按表决分组ID逻辑删除关联
     */
    void deleteByVoteGroupId(Integer shId, Long voteGroupId);

    XhyProjectNodeVoteBo getActiveProjectElection(Integer shId, Long declareId, Long nodeId, Long expertGroupId);

    List<XhyProjectNodeVoteBo> listProjectElections(Integer shId, Long declareId, Long nodeId, Long historyId,
                                                    Long expertGroupId);

    XhyProjectNodeVoteBo getByElectionId(Integer shId, Long electionId);

    void deactivate(Integer shId, Long declareId, Long nodeId, Long expertGroupId);

}
