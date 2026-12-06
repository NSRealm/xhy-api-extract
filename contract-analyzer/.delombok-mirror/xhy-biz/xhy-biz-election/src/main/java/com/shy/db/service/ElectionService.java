package com.shy.db.service;

import com.shy.db.dto.ElectionCommitDto;
import com.shy.db.dto.ElectionDto;
import com.shy.db.dto.ElectionUserDto;
import com.shy.db.entity.XhyElection;
import com.shy.db.entity.XhyElectionCommitRecord;
import com.shy.db.entity.XhyElectionOptions;
import com.shy.db.entity.XhyElectionSubject;
import com.shy.db.entity.XhyElectionUser;
import com.shy.db.vo.ElectionResultVo;
import com.shy.db.vo.ElectionVo;
import com.shy.common.dto.*;
import com.shy.common.vo.TaskExecutorVo;

import java.util.List;
import java.util.Map;

public interface ElectionService {

    void create(ElectionDto electionDto);

    XhyElectionUser saveElectionUser(XhyElectionUser electionUser);

    XhyElectionUser findByUserId(Integer shId, Long electionId, Long userId);

    List<XhyElectionUser> findUsers(Integer shId, Long electionId);

    XhyElectionCommitRecord findRecordByUserId(Integer shId, Long electionId, Long userId);

    XhyElectionOptions saveElectionOptions(XhyElectionOptions electionOptions);

    XhyElectionSubject saveElectionSubject(XhyElectionSubject electionSubject);

    void deleteElectionUser(Long id, Integer shId);

    void deleteElectionOptions(Long id, Integer shId);

    void deleteElectionSubject(Long id, Integer shId);

    /** 按主键 + 租户查询选举，供管理端校验归属。 */
    XhyElection getElectionByIdAndShId(Long electionId, Integer shId);

    ElectionVo getDetail(Long electionId, Long recordId);

    ElectionVo getDetail(Long electionId, Long recordId, Integer shId);

    void commit(ElectionCommitDto commitDto);

    Map<String, Object> getList(Integer shId, Integer page, Integer size);

    void copy(Long electionId, Integer shId);

    void delete(Long electionId, Integer shId);

    ElectionResultVo result(Integer shId, Long id);

    void saveElectionUsers(ElectionUserDto electionUserDto);

    void saveElection(XhyElection election);

    Map<String, Object> recordList(Integer shId, Long electionId, Long userId, Integer page, Integer size);

    void sendMessage(Integer shId, Long electionId);

    String export(Integer shId, Long id);

    ProjectElectionCreateResult createProjectElection(ProjectElectionCreateRequest request);

    ProjectElectionDetailDto getProjectElectionDetail(Integer shId, Long executorId, Long userId);

    void commitProjectElection(ProjectElectionCommitRequest request);

    ProjectElectionResultDto getProjectElectionResult(Integer shId, Long electionId);

    PageResult<TaskExecutorVo> getProjectElectionVoters(Integer shId, Long electionId, Integer page, Integer size,
                                                         Boolean executeStatus);

    ProjectElectionVoterDetailDto getProjectElectionVoterDetail(Integer shId, Long electionId, Long userId);

    boolean invalidateProjectElection(Integer shId, String sourceBizType, Long sourceBizId);

    boolean archiveProjectElection(Integer shId, Long electionId);
}
