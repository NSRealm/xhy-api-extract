package com.declare.service;

import com.declare.entity.bo.XhyCommentHistoryBo;
import com.declare.entity.bo.XhyProjectDeclareRecordBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.dto.RecordSearchDto;

/**
 * <p>
 * 评审历史记录表 服务类
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface CommentHistoryService {

    /**
     * 保存审批历史记录 和关联关系
     *
     * @param bo 评审历史记录
     * @return 是否成功
     */
    void save(XhyCommentHistoryBo bo);

    /**
     * 按主键查询评审历史（含 voteGroupId）
     */
    XhyCommentHistoryBo getById(Long id);

    /**
     * 获取评审历史记录列表
     */
    XhyPage<XhyCommentHistoryBo> getCommentHistoryList(Integer shId, Long declareId, Long nodeId, Integer page, Integer size);

    /**
     * 获取评审历史关联的申报记录
     */
    XhyPage<XhyProjectDeclareRecordBo> getHistoryRelationList(RecordSearchDto recordSearchDto);

    /**
     * 更新评审历史记录
     */
    void updateCommentHistory(XhyCommentHistoryBo bo);

}
