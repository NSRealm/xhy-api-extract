package com.shy.wx.controller;

import com.shy.common.annotation.Idempotent;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import com.shy.db.dto.ElectionCommitDto;
import com.shy.db.service.ElectionService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("${minaCp.name}/election")
public class WxElectionController {

    @Autowired
    private ElectionService electionService;

    @GetMapping("/detail")
    @Operation(summary="详情")
    public Object detail(@RequestParam Long electionId, Long recordId) {
        return ResponseUtil.ok(electionService.getDetail(electionId, recordId));
    }

    @GetMapping("/recordList")
    @Operation(summary="提交记录列表")
    public Object recordList(@RequestParam Integer shId, @RequestParam Long electionId, @RequestUser Long userId,
                             @RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size) {
        return ResponseUtil.ok(electionService.recordList(shId, electionId, userId, page, size));
    }

    @PostMapping("/commit")
    @Idempotent
    @Operation(summary="提交")
    public Object commit(@RequestBody ElectionCommitDto commitDto) {
        electionService.commit(commitDto);
        return ResponseUtil.ok();
    }
}
