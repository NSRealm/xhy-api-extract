package com.declare.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.declare.entity.dto.CommentHistoryVoteGroupRow;
import com.declare.entity.po.XhyCommentHistory;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * <p>
 * 评审历史记录表 Mapper 接口
 * </p>
 *
 * @author
 * @since 2024-02-01
 */
public interface XhyCommentHistoryMapper extends BaseMapper<XhyCommentHistory> {

    /**
     * 单独查询 vote_group_id（与 MP 泛型分页的 select 分离，避免未执行 DDL 时列表接口报错）
     */
    List<CommentHistoryVoteGroupRow> selectVoteGroupByHistoryIds(@Param("ids") List<Long> ids);

    /**
     * 单独更新 vote_group_id（列未迁移时由调用方捕获异常，与 {@link #selectVoteGroupByHistoryIds} 一致）
     */
    int updateVoteGroupIdById(@Param("id") Long id, @Param("voteGroupId") Long voteGroupId);
}
