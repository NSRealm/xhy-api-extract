package com.shy.server;

import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.dto.VoteRosterInfoDto;
import com.shy.common.util.ResponseUtil;
import com.shy.db.service.VoteRosterService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * 本次投票名单：读取 + 调整。
 */
@RestController
@RequestMapping("/server/voteRoster")
public class VoteRosterServer {

    @Resource
    private VoteRosterService voteRosterService;

    @GetMapping("/info")
    public VoteRosterInfoDto info(@RequestParam Integer shId, @RequestParam String voteType,
                                  @RequestParam Long voteId) {
        return voteRosterService.getVoteRosterInfo(shId, voteType, voteId);
    }

    @PostMapping("/adjust")
    public Object adjust(@RequestBody VoteRosterAdjustReq req) {
        voteRosterService.updateVoteRoster(req);
        return ResponseUtil.ok();
    }
}
