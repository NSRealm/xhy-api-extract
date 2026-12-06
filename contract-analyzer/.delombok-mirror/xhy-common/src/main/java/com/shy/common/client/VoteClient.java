package com.shy.common.client;

import com.shy.common.dto.FinalCommentVoteGroupDto;
import com.shy.common.dto.FinalCommentVoteInfoDto;
import com.shy.common.dto.FinalCommentVoteLaunchReq;
import com.shy.common.dto.FinalCommentVoteUserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(value = "xhy-api", contextId = "voteClient", path = "/server/vote")
public interface VoteClient {

    @GetMapping("/finalComment/infoByGroupId")
    FinalCommentVoteInfoDto finalCommentInfoByGroupId(@RequestParam Integer shId, @RequestParam Long groupId);

    @PostMapping("/finalComment/launch")
    FinalCommentVoteGroupDto finalCommentLaunch(@RequestBody FinalCommentVoteLaunchReq req);

    @GetMapping("/finalComment/voteUsers")
    List<FinalCommentVoteUserDto> finalCommentVoteUsers(@RequestParam Integer shId, @RequestParam Long groupId);

    @PostMapping("/finalComment/delete")
    void finalCommentDelete(@RequestParam Integer shId, @RequestParam Long groupId);

    @PostMapping("/finalComment/archive")
    void finalCommentArchive(@RequestParam Integer shId, @RequestParam Long groupId);

    @GetMapping("/finalComment/groupInfos")
    List<FinalCommentVoteInfoDto> finalCommentGroupInfos(@RequestParam Integer shId, @RequestParam List<Long> groupIds);
}
