package com.declare.service;

import com.declare.entity.dto.FinalVoteLaunchDto;
import com.declare.entity.dto.FinalVotePageRequest;
import com.declare.entity.dto.VoteHistoryItemDto;
import com.declare.entity.vo.ExpertSignVotePageVo;
import com.declare.entity.vo.FinalCommentVoteRowVo;

import java.util.List;
import java.util.Map;

/**
 * 终评节点议事表决聚合
 */
public interface FinalCommentVoteService {

    /**
     * 终评筛选下的申报列表 +（若传入 voteGroupId）每项表决票数
     */
    ExpertSignVotePageVo votePage(FinalVotePageRequest request);

    /**
     * 发起终评议事表决（每次独立创建新分组，返回新创建的 voteGroupId）
     */
    Long launch(FinalVoteLaunchDto dto);

    /**
     * 导出投票评审结果
     */
    String voteExport(FinalVotePageRequest request);

    /**
     * 查询申报+节点下所有表决历史
     */
    List<VoteHistoryItemDto> voteHistoryList(Integer shId, Long declareId, Long nodeId, Long historyId);

    /**
     * 删除表决历史（级联删除表决模块数据 + 申报侧关联表）
     */
    void deleteHistory(Integer shId, Long voteGroupId);

    Boolean finishFinalComment(Integer shId, Long declareId, Long nodeId, Long projectTypeId, Long resultTypeId,
                               String keyword, Long optUserId, String eventName, String fileUrl);

    /**
     * 终评议事表决：按表决事项获取对应申报记录详情信息（recordId，用于跳转申报记录详情）
     */
    Map<String, Object> getVoteRecordDetailInfo(Integer shId, Long voteId, Long groupId);

    List<FinalCommentVoteRowVo> finalVotePageByGroup(Integer shId, Long groupId);
}
