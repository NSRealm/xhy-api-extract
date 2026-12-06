package com.declare.service;

import com.declare.entity.dto.ProjectElectionBatchProcessDto;
import com.declare.entity.dto.ProjectElectionCommitDto;
import com.declare.entity.dto.ProjectElectionLaunchDto;
import com.declare.entity.dto.ProjectElectionPageRequest;
import com.declare.entity.vo.ProjectElectionHistoryVo;
import com.declare.entity.vo.ProjectElectionLaunchVo;
import com.declare.entity.vo.ProjectElectionMmsDetailVo;
import com.declare.entity.vo.ProjectElectionPageVo;
import com.shy.common.dto.PageResult;
import com.shy.common.dto.ProjectElectionVoterDetailDto;
import com.shy.common.vo.TaskExecutorVo;

import java.util.List;
import java.util.Map;

public interface ProjectElectionVoteService {
    Map<String, Integer> preview(ProjectElectionLaunchDto dto);
    ProjectElectionLaunchVo launch(ProjectElectionLaunchDto dto);
    ProjectElectionPageVo page(ProjectElectionPageRequest request);
    List<ProjectElectionHistoryVo> historyList(Integer shId, Long declareId, Long nodeId, Long historyId,
                                                Long expertGroupId);
    PageResult<TaskExecutorVo> voters(Integer shId, Long electionId, Integer page, Integer size,
                                      Boolean executeStatus);
    ProjectElectionVoterDetailDto voterDetail(Integer shId, Long electionId, Long userId);
    ProjectElectionMmsDetailVo detailByExecutor(Integer shId, Long executorId, Long userId);
    void commit(ProjectElectionCommitDto dto, Long userId);
    boolean batchProcess(ProjectElectionBatchProcessDto dto, Long userId);
}
