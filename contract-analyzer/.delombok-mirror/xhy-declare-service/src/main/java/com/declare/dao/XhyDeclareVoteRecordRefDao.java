package com.declare.dao;

import com.declare.entity.po.XhyDeclareVoteRecordRef;
import com.declare.entity.bo.XhyProjectDeclarationResultTypeBo;
import com.declare.entity.common.XhyBaseDao;
import com.shy.common.dto.FinalCommentVoteRecordDto;

import java.util.List;
import java.util.Map;

/**
 * 申报记录-表决事项关联表 DAO
 *
 * @author
 * @since 2026-07-27
 */
public interface XhyDeclareVoteRecordRefDao extends XhyBaseDao<XhyDeclareVoteRecordRef, XhyDeclareVoteRecordRef> {

    /**
     * 根据表决分组id查询关联列表
     */
    List<XhyDeclareVoteRecordRef> findByGroupId(Integer shId, Long groupId);

    /**
     * 根据表决事项id列表查询关联列表
     */
    List<XhyDeclareVoteRecordRef> findByVoteIds(Integer shId, List<Long> voteIds);

    /**
     * 根据表决事项id与分组id查询单条关联（终评议事表决取申报记录用）
     */
    XhyDeclareVoteRecordRef findByVoteIdAndGroupId(Integer shId, Long voteId, Long groupId);

    /**
     * 根据申报记录id列表查询关联列表
     */
    List<XhyDeclareVoteRecordRef> findByRecordIds(Integer shId, List<Long> recordIds);

    /**
     * 根据分组id删除关联
     */
    void deleteByGroupId(Integer shId, Long groupId);

    /**
     * 从表决发起返回值批量创建关联（launch 后统一调用）
     */
    void batchInsertFromCreatedVotes(Integer shId, Long groupId, List<FinalCommentVoteRecordDto> createdVotes);

    /**
     * 标记关联投票已修改评审结果，并为存量关联补齐首次修改前的结果快照。
     * voteGroupIds 为 null 时处理全部分组，为空时不处理任何分组。
     */
    void markResultModified(Integer shId, List<Long> recordIds,
                            Map<Long, XhyProjectDeclarationResultTypeBo> currentResults,
                            List<Long> voteGroupIds);
}
