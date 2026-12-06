package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.mybatis.annotation.ApiDeprecated;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.BatchVoteDto;
import com.shy.db.entity.XhyVoteGroup;
import com.shy.db.entity.ZpLogin;
import com.shy.db.entity.ZpVote;
import com.shy.db.entity.ZpVoteUser;
import com.shy.db.service.LoginService;
import com.shy.db.service.VoteService;
import com.shy.db.vo.StatVoteVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${minaCp.name}/wx/vote")
@Tag(name= "wx表决api")
public class WxVoteController {

    @Resource
    private VoteService voteService;
    @Autowired
    private LoginService loginService;

    @Operation(summary = "我的表决列表")
    @GetMapping("/myVoteList")
    public Object getList(@RequestParam Integer shId, @RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size, Long userId) {
        Map<String, Object> map = voteService.getMyVoteList(shId, userId, page, size);
        return ResponseUtil.ok(map);
    }

    @Operation(summary = "表决详情")
    @GetMapping("/{id}/detail")
    public Object delete(@PathVariable(value = "id") Long id, @RequestParam Integer shId, @RequestParam Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null || login.getUserId() == 0) {
            return ResponseUtil.fail(456, "请先登录！");
        }
        return ResponseUtil.ok(voteService.findByUserId(shId, id, userId, login.getMemberId()));
    }

    @Operation(summary = "表决详情")
    @GetMapping("activityVotes")
    @ApiDeprecated(version = "3.2.3")
    public Object activityVotes(@RequestParam Integer activityId, @RequestParam Integer shId, @RequestParam Long userId) {
        ZpLogin login = loginService.getByUserId(userId);
        if (login == null || login.getUserId() == 0) {
            return ResponseUtil.fail(456, "请先登录！");
        }
        return ResponseUtil.ok(voteService.getVoteListWithVoteInfo(shId, activityId, userId));
    }

    @Operation(summary = "表决提交")
    @PostMapping("/submit")
    @Idempotent
    public Object submit(@RequestBody ZpVoteUser voteUser, @RequestUser Long userId) {
        // 投票人以登录态为准：请求体里的 userId/memberId 可被伪造，既会冒名投票，也会绕过分组赞成数区间校验
        voteUser.setUserId(userId);
        voteUser.setMemberId(null);
        voteService.addVoteUser(voteUser);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量提交表决")
    @PostMapping("/batchSubmit")
    @ApiDeprecated(version = "3.2.3")
    @Idempotent
    public Object batchSubmit(@RequestParam(name = "xh_id", required = false) Integer shId,
                              Long executorId,
                              @RequestBody List<ZpVoteUser> voteUsers,
                              @RequestUser Long loginUserId) {
        // 同上：投票人取登录态，忽略请求里的 myUserId
        BatchVoteDto batchVoteDto = BatchVoteDto.builder().voteUsers(voteUsers)
                .shId(shId)
                .userId(loginUserId)
                .executorId(executorId).build();
        voteService.batchSubmit(batchVoteDto);
        return ResponseUtil.ok();
    }

    @Operation(summary = "批量提交表决")
    @PostMapping("/batchVote")
    @Idempotent
    public Object batchSubmit(@RequestBody @Validated BatchVoteDto batchVoteDto, @RequestUser Long userId) {
        // 投票人以登录态为准：请求体里的 userId/memberId 可被伪造，既会冒名投票，也会绕过分组赞成数区间校验
        batchVoteDto.setUserId(userId);
        batchVoteDto.setMemberId(null);
        voteService.batchSubmit(batchVoteDto);
        return ResponseUtil.ok();
    }

    @Operation(summary = "表决结果阅读")
    @PostMapping("/{id}/dealResult")
    public Object dealResult(@PathVariable(value = "id") Long id, @RequestParam Integer shId, @RequestParam Long userId) {
        voteService.dealResult(id, shId, userId);
        return ResponseUtil.ok();
    }

    @Operation(summary = "表决统计")
    @GetMapping("/statVote")
    public Object statVote(@RequestParam Integer shId, @RequestParam Long voteId) {
        StatVoteVo vo = voteService.statVote(shId, voteId);
        return ResponseUtil.ok(vo);
    }

    @Operation(summary = "分组详情")
    @GetMapping("/groupDetail")
    public Object groupDetail(@RequestParam Integer shId, @RequestParam Long groupId) {
        XhyVoteGroup voteGroup = voteService.groupDetail(shId, groupId);
        return ResponseUtil.ok(voteGroup);
    }

    @Operation(summary = "表决列表")
    @GetMapping("/groupVotes")
    public Object groupVotes(@RequestParam Integer shId, @RequestParam Long groupId, @RequestUser Long userId) {
        List<ZpVote> voteList = voteService.getVoteListWithVoteInfo(shId, groupId, userId);
        return ResponseUtil.ok(voteList);
    }

}
