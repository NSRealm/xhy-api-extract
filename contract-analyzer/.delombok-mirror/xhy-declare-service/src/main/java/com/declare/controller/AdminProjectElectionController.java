package com.declare.controller;

import com.declare.entity.dto.ProjectElectionLaunchDto;
import com.declare.entity.dto.ProjectElectionPageRequest;
import com.declare.service.ProjectElectionVoteService;
import com.shy.common.util.ResponseUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import com.shy.common.annotation.RequestShId;

@RestController
@RequestMapping("/admin/declaration/projectElection")
public class AdminProjectElectionController {

    @Resource
    private ProjectElectionVoteService projectElectionVoteService;

    @PostMapping("/preview")
    public Object preview(@RequestShId Integer shId, @RequestBody @Validated ProjectElectionLaunchDto dto) {
        // 预览的协会以登录上下文为准，请求体 shId 不作为租户来源
        dto.setShId(shId);
        return ResponseUtil.ok(projectElectionVoteService.preview(dto));
    }

    @PostMapping("/launch")
    public Object launch(@RequestShId Integer shId, @RequestBody @Validated ProjectElectionLaunchDto dto) {
        // 发起选举的协会以登录上下文为准
        dto.setShId(shId);
        return ResponseUtil.ok(projectElectionVoteService.launch(dto));
    }

    @PostMapping("/page")
    public Object page(@RequestShId Integer shId, @RequestBody @Validated ProjectElectionPageRequest request) {
        // 分页查询协会以登录上下文为准
        request.setShId(shId);
        return ResponseUtil.ok(projectElectionVoteService.page(request));
    }

    @GetMapping("/resultPage")
    public Object resultPage(@RequestShId Integer shId, @Validated ProjectElectionPageRequest request) {
        // 结果页协会以登录上下文为准，覆盖 query 参数里的 shId
        request.setShId(shId);
        return ResponseUtil.ok(projectElectionVoteService.page(request));
    }

    @GetMapping("/historyList")
    public Object historyList(@RequestShId Integer shId, @RequestParam Long declareId,
                              @RequestParam Long nodeId, @RequestParam(defaultValue = "0") Long historyId,
                              @RequestParam(required = false) Long expertGroupId) {
        return ResponseUtil.ok(projectElectionVoteService.historyList(shId, declareId, nodeId, historyId,
                expertGroupId));
    }

    @GetMapping("/voters")
    public Object voters(@RequestShId Integer shId, @RequestParam Long electionId,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size,
                         @RequestParam(required = false) Boolean executeStatus) {
        return ResponseUtil.ok(projectElectionVoteService.voters(shId, electionId, page, size, executeStatus));
    }

    @GetMapping("/voterDetail")
    public Object voterDetail(@RequestShId Integer shId, @RequestParam Long electionId,
                              @RequestParam Long userId) {
        return ResponseUtil.ok(projectElectionVoteService.voterDetail(shId, electionId, userId));
    }
}
