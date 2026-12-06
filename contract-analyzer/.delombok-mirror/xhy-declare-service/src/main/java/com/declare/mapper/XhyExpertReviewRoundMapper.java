package com.declare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.declare.entity.bo.XhyExpertReviewRoundBo;
import com.declare.entity.common.XhyPage;
import com.declare.entity.po.XhyExpertReviewRound;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface XhyExpertReviewRoundMapper extends BaseMapper<XhyExpertReviewRound> {

    Integer getExpertUserTodoNum(Integer shId, List<Long> groupIds, Long userId, Integer publishStatus);

    XhyPage<XhyExpertReviewRoundBo> getExpertUserReviewRound(XhyPage<XhyExpertReviewRoundBo> page, Integer shId,
                                                             List<Long> groupIds, Long declarationId,
                                                             String auditResult, Integer reviewStatus, Long userId, String title,
                                                             String sortField, String sortOrder, Integer history, Integer publishStatus);

    Integer getExpertUserReviewRoundCount(Integer shId, List<Long> groupIds, Long declarationId, String auditResult, int reviewStatus, Long userId, String title, Integer history, Integer publishStatus);

    /**
     * 汇总分原子重算：一条 UPDATE 聚合有效提交，返回影响行数。
     *
     * @param trimMean 1=去掉一条最高分和一条最低分后取均分，0=直接均分
     */
    int recalcSummaryScore(@Param("shId") Integer shId, @Param("roundId") Long roundId, @Param("trimMean") Integer trimMean);
}
