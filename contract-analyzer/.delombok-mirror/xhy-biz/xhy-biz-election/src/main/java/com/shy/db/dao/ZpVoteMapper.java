package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpVote;
import com.shy.db.vo.AdminStatVoteVo;
import com.shy.db.vo.VoteGroupItemCountVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ZpVoteMapper extends CustomerMapper<ZpVote> {

    AdminStatVoteVo selectAdminStatVote(@Param("shId") Integer shId, @Param("voteId") Long voteId);

    int saveSupervisorSign(@Param("shId") Integer shId, @Param("voteId") Long voteId,
                           @Param("supervisorSignPic") String supervisorSignPic);

    List<ZpVote> getMyVoteList(@Param("shId") Integer shId, @Param("userId") Long userId);

    List<ZpVote> getVoteListWithVoteInfo(@Param("shId") Integer shId, @Param("activityId") Integer activityId, @Param("userId") Long userId);

    List<ZpVote> getGroupVoteListWithVoteInfo(@Param("shId") Integer shId, @Param("groupId") Long groupId, @Param("userId") Long userId, @Param("memberId") Long memberId);

    List<ZpVote> getVoteList(@Param("shId") Integer shId, @Param("keyword") String keyword, @Param("groupId") Long groupId, @Param("status") Integer status);

    /**
     * 按分组批量统计表决事项数量（一次 SQL，供业务列表展示）
     */
    List<VoteGroupItemCountVo> countByGroupIds(@Param("shId") Integer shId, @Param("groupIds") List<Long> groupIds);
}
