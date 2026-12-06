package com.shy.server;

import cn.hutool.core.collection.CollUtil;
import com.shy.common.dto.FinalCommentVoteGroupDto;
import com.shy.common.dto.FinalCommentVoteInfoDto;
import com.shy.common.dto.FinalCommentVoteItemDto;
import com.shy.common.dto.FinalCommentVoteLaunchReq;
import com.shy.common.dto.FinalCommentVoteUserDto;
import com.shy.common.util.AssertUtils;
import com.shy.common.util.ResponseUtil;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpVote;
import com.shy.db.service.VoteService;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/server/vote")
public class VoteServer {

    @Resource
    private VoteService voteService;

    @GetMapping("/finalComment/infoByGroupId")
    public FinalCommentVoteInfoDto finalCommentInfoByGroupId(@RequestParam Integer shId, @RequestParam Long groupId) {
        XhyVoteGroup group = voteService.getFinalCommentGroupForRead(shId, groupId);
        AssertUtils.error(group == null, "表决分组不存在或无权查看");
        FinalCommentVoteInfoDto dto = new FinalCommentVoteInfoDto();
        dto.setGroup(group.toGroupDto());
        List<ZpVote> votes = voteService.getFinalCommentVoteListWithStats(shId, groupId);
        return getFinalCommentVoteInfoDto(dto, votes);
    }

    private FinalCommentVoteInfoDto getFinalCommentVoteInfoDto(FinalCommentVoteInfoDto dto, List<ZpVote> votes) {
        List<FinalCommentVoteItemDto> items = new ArrayList<>();
        if (CollUtil.isNotEmpty(votes)) {
            for (ZpVote vote : votes) {
                items.add(vote.toItemDto());
            }
        }
        dto.setVotes(items);
        return dto;
    }

    @PostMapping("/finalComment/launch")
    public FinalCommentVoteGroupDto finalCommentLaunch(@RequestBody FinalCommentVoteLaunchReq req) {
        return voteService.launchFinalComment(req);
    }

    @GetMapping("/finalComment/voteUsers")
    public List<FinalCommentVoteUserDto> finalCommentVoteUsers(@RequestParam Integer shId, @RequestParam Long groupId) {
        return voteService.getFinalCommentVoteUsers(shId, groupId);
    }

    @PostMapping("/finalComment/delete")
    public Object finalCommentDelete(@RequestParam Integer shId, @RequestParam Long groupId) {
        voteService.cascadeDeleteFinalCommentGroup(groupId);
        return ResponseUtil.ok();
    }

    @PostMapping("/finalComment/archive")
    public Object finalCommentArchive(@RequestParam Integer shId, @RequestParam Long groupId) {
        voteService.archiveFinalCommentGroup(shId, groupId);
        return ResponseUtil.ok();
    }

    @GetMapping("/finalComment/groupInfos")
    public List<FinalCommentVoteInfoDto> finalCommentGroupInfos(@RequestParam Integer shId,
                                                                 @RequestParam List<Long> groupIds) {
        return voteService.batchGetGroupInfos(shId, groupIds);
    }

}
