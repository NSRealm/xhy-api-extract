package com.shy.server;

import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProjectElectionCommitRequest;
import com.shy.common.dto.ProjectElectionCreateRequest;
import com.shy.common.dto.ProjectElectionCreateResult;
import com.shy.common.dto.ProjectElectionDetailDto;
import com.shy.common.dto.ProjectElectionResultDto;
import com.shy.common.dto.ProjectElectionVoterDetailDto;
import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.service.ElectionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/server/election/project")
public class ProjectElectionServer {

    @Resource
    private ElectionService electionService;

    @PostMapping("/create")
    public ProjectElectionCreateResult create(@RequestBody ProjectElectionCreateRequest request) {
        return electionService.createProjectElection(request);
    }

    @GetMapping("/detailByExecutor")
    public ProjectElectionDetailDto detailByExecutor(@RequestParam Integer shId, @RequestParam Long executorId,
                                                      @RequestParam Long userId) {
        return electionService.getProjectElectionDetail(shId, executorId, userId);
    }

    @PostMapping("/commit")
    public Boolean commit(@RequestBody ProjectElectionCommitRequest request) {
        electionService.commitProjectElection(request);
        return Boolean.TRUE;
    }

    @GetMapping("/result")
    public ProjectElectionResultDto result(@RequestParam Integer shId, @RequestParam Long electionId) {
        return electionService.getProjectElectionResult(shId, electionId);
    }

    @GetMapping("/voters")
    public PageResult<TaskExecutorVo> voters(@RequestParam Integer shId, @RequestParam Long electionId,
                                             @RequestParam Integer page, @RequestParam Integer size,
                                             @RequestParam(required = false) Boolean executeStatus) {
        return electionService.getProjectElectionVoters(shId, electionId, page, size, executeStatus);
    }

    @GetMapping("/voterDetail")
    public ProjectElectionVoterDetailDto voterDetail(@RequestParam Integer shId, @RequestParam Long electionId,
                                                      @RequestParam Long userId) {
        return electionService.getProjectElectionVoterDetail(shId, electionId, userId);
    }

    @PostMapping("/invalidate")
    public Boolean invalidate(@RequestParam Integer shId, @RequestParam String sourceBizType,
                              @RequestParam Long sourceBizId) {
        return electionService.invalidateProjectElection(shId, sourceBizType, sourceBizId);
    }

    @PostMapping("/archive")
    public Boolean archive(@RequestParam Integer shId, @RequestParam Long electionId) {
        return electionService.archiveProjectElection(shId, electionId);
    }
}
