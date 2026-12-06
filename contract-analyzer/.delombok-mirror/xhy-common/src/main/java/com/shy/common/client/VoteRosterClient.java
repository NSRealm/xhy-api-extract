package com.shy.common.client;

import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.dto.VoteRosterInfoDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "xhy-api", contextId = "voteRosterClient", path = "/server/voteRoster")
public interface VoteRosterClient {

    @GetMapping("/info")
    VoteRosterInfoDto info(@RequestParam Integer shId, @RequestParam String voteType, @RequestParam Long voteId);

    @PostMapping("/adjust")
    void adjust(@RequestBody VoteRosterAdjustReq req);
}
