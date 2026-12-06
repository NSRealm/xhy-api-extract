package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.ZpVoteUser;
import com.shy.db.vo.StatVoteVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ZpVoteUserMapper extends CustomerMapper<ZpVoteUser> {

    StatVoteVo statVote(@Param("shId") Integer shId, @Param("voteId") Long voteId);

    List<StatVoteVo> statVotes(@Param("shId") Integer shId, @Param("voteIds") List<Long> voteIds);

    List<ZpVoteUser> getVoteUserList(@Param("shId") Integer shId, @Param("voteId") Long voteId,
                                     @Param("voteStatus") Integer voteStatus, @Param("memberName") String memberName);
}