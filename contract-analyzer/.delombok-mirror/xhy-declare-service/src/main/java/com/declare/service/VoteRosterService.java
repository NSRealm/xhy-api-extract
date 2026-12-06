package com.declare.service;

import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.dto.VoteRosterInfoDto;

/**
 * 项目评审投票名单：申报侧校验当前有效投票，名单读写走表决域。
 */
public interface VoteRosterService {

    VoteRosterInfoDto getVoteRosterInfo(Integer shId, Long declareId, Long nodeId, String voteType, Long voteId);

    void updateVoteRoster(VoteRosterAdjustReq req);
}
