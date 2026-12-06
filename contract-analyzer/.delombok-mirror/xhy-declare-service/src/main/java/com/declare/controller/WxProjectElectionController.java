package com.declare.controller;

import com.declare.entity.dto.ProjectElectionCommitDto;
import com.declare.service.ProjectElectionVoteService;
import com.shy.common.annotation.RequestUser;
import com.shy.common.util.ResponseUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping({"${minaCp.name}/wx/projectElection", "${minaCp.name}/wx/declaration/projectElection"})
public class WxProjectElectionController {

    @Resource
    private ProjectElectionVoteService projectElectionVoteService;

    @GetMapping("/byExecutor")
    public Object byExecutor(@RequestParam Integer shId, @RequestParam Long executorId,
                             @RequestUser Long userId) {
        return ResponseUtil.ok(projectElectionVoteService.detailByExecutor(shId, executorId, userId));
    }

    @PostMapping("/commit")
    public Object commit(@RequestBody @Validated ProjectElectionCommitDto dto, @RequestUser Long userId) {
        projectElectionVoteService.commit(dto, userId);
        return ResponseUtil.ok();
    }
}
