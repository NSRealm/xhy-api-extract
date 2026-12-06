package com.shy.common.client;

import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProjectElectionCommitRequest;
import com.shy.common.dto.ProjectElectionCreateRequest;
import com.shy.common.dto.ProjectElectionCreateResult;
import com.shy.common.dto.ProjectElectionDetailDto;
import com.shy.common.dto.ProjectElectionResultDto;
import com.shy.common.dto.ProjectElectionVoterDetailDto;
import com.shy.common.vo.TaskExecutorVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "xhy-api", contextId = "projectElectionClient", path = "/server/election/project")
public interface ProjectElectionClient {

    @PostMapping("/create")
    ProjectElectionCreateResult create(@RequestBody ProjectElectionCreateRequest request);

    @GetMapping("/detailByExecutor")
    ProjectElectionDetailDto detailByExecutor(@RequestParam Integer shId, @RequestParam Long executorId,
                                               @RequestParam Long userId);

    @PostMapping("/commit")
    Boolean commit(@RequestBody ProjectElectionCommitRequest request);

    @GetMapping("/result")
    ProjectElectionResultDto result(@RequestParam Integer shId, @RequestParam Long electionId);

    @GetMapping("/voters")
    PageResult<TaskExecutorVo> voters(@RequestParam Integer shId, @RequestParam Long electionId,
                                      @RequestParam Integer page, @RequestParam Integer size,
                                      @RequestParam(required = false) Boolean executeStatus);

    @GetMapping("/voterDetail")
    ProjectElectionVoterDetailDto voterDetail(@RequestParam Integer shId, @RequestParam Long electionId,
                                               @RequestParam Long userId);

    @PostMapping("/invalidate")
    Boolean invalidate(@RequestParam Integer shId, @RequestParam String sourceBizType,
                       @RequestParam Long sourceBizId);

    @PostMapping("/archive")
    Boolean archive(@RequestParam Integer shId, @RequestParam Long electionId);
}
