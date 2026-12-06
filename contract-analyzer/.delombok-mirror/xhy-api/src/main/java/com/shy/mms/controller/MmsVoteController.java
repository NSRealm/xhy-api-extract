package com.shy.mms.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.LoginInfo;
import com.shy.common.auth.entity.XhyPrincipal;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.BatchVoteDto;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpVote;
import com.shy.db.entity.ZpVoteUser;
import com.shy.db.service.VoteService;
import com.shy.db.vo.StatVoteVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

/**
 * MMS 议事表决（与小程序 WxVoteController 能力对齐）
 */
@RestController
@RequestMapping("/mms/vote")
@Tag(name = "【MMS】议事表决")
public class MmsVoteController {

    @Resource
    private VoteService voteService;

    @GetMapping("/groupDetail")
    @Operation(summary = "表决分组详情")
    public Object groupDetail(@RequestParam Integer shId, @RequestParam Long groupId) {
        XhyVoteGroup g = voteService.groupDetail(shId, groupId);
        if (g == null || Boolean.TRUE.equals(g.getDeleted())) {
            return ResponseUtil.fail(-4001, "表决已失效或不存在");
        }
        return ResponseUtil.ok(g);
    }

    @GetMapping("/groupVotes")
    @Operation(summary = "分组内表决事项（含票数，含已出最终结果的事项，便于已处理回看）")
    public Object groupVotes(@RequestParam Integer shId, @RequestParam Long groupId, @LoginInfo XhyPrincipal principal) {
        List<ZpVote> list = voteService.getVoteListWithVoteInfo(shId, groupId, principal);
        return ResponseUtil.ok(list);
    }

    @GetMapping("/groupByExecutor")
    @Operation(summary = "按任务执行人id获取表决信息（任务列表跳转表决页）")
    public Object groupByExecutor(@RequestParam Integer shId, @RequestParam Long executorId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(voteService.groupByExecutor(shId, executorId, principal));
    }

    @PostMapping("/batchVote")
    @Operation(summary = "批量提交表决")
    @Idempotent
    public Object batchVote(@RequestBody @Validated BatchVoteDto batchVoteDto, @LoginInfo XhyPrincipal principal) {
        voteService.batchSubmit(batchVoteDto, principal);
        return ResponseUtil.ok();
    }

    @PostMapping("/submit")
    @Operation(summary = "提交单项表决")
    @Idempotent
    public Object submit(@RequestBody @Validated ZpVoteUser voteUser, @LoginInfo XhyPrincipal principal) {
        voteService.addVoteUser(voteUser, principal);
        return ResponseUtil.ok();
    }

    @GetMapping("/statVote")
    @Operation(summary = "某项表决统计")
    public Object statVote(@RequestParam Integer shId, @RequestParam Long voteId) {
        StatVoteVo vo = voteService.statVote(shId, voteId);
        return ResponseUtil.ok(vo);
    }

    @GetMapping("/{id}/detail")
    @Operation(summary = "单条表决详情")
    public Object detail(@PathVariable Long id, @RequestParam Integer shId, @LoginInfo XhyPrincipal principal) {
        return ResponseUtil.ok(voteService.findByUserId(shId, id, principal));
    }
}
