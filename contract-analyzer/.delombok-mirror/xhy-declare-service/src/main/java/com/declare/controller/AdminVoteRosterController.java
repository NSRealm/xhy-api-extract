package com.declare.controller;

import com.declare.service.VoteRosterService;
import com.shy.common.dto.VoteRosterAdjustReq;
import com.shy.common.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import com.shy.common.annotation.RequestShId;

/**
 * 项目评审投票人管理。
 */
@RestController
@RequestMapping("/admin/declaration/voteRoster")
@Tag(name = "【Admin】项目评审投票人管理")
public class AdminVoteRosterController {

    @Resource
    private VoteRosterService voteRosterService;

    @GetMapping("/info")
    @Operation(summary = "本次投票名单：应投/已投/未投 + 人员状态")
    public Object info(@RequestShId Integer shId, @RequestParam Long declareId, @RequestParam Long nodeId,
                       @RequestParam String voteType, @RequestParam Long voteId) {
        return ResponseUtil.ok(voteRosterService.getVoteRosterInfo(shId, declareId, nodeId, voteType, voteId));
    }

    @PostMapping("/adjust")
    @Operation(summary = "调整本次投票名单：补充 / 移出未投 / 替换")
    public Object adjust(@RequestShId Integer shId, @RequestBody @Validated VoteRosterAdjustReq req) {
        // 调整投票名单必须限定在登录协会内，覆盖客户端传入的 shId
        req.setShId(shId);
        voteRosterService.updateVoteRoster(req);
        return ResponseUtil.ok();
    }
}
