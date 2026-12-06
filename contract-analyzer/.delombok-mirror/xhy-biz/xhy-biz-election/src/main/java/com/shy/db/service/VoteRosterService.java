package com.shy.db.service;

import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.dto.VoteRosterInfoDto;

/**
 * 本次投票名单：读取 + 补充/移出/替换。
 */
public interface VoteRosterService {

    VoteRosterInfoDto getVoteRosterInfo(Integer shId, String voteType, Long voteId);

    void updateVoteRoster(VoteRosterAdjustReq req);
}
