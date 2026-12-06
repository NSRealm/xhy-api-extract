package com.shy.db.dao;

import com.shy.common.vo.TaskExecutorVo;
import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.dto.TaskStatDto;
import com.shy.db.entity.XhyTaskExecutor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyTaskExecutorMapper extends CustomerMapper<XhyTaskExecutor> {

    /**
     * 「我的任务」：仅关联未删除的任务，避免终评等场景重新发起后旧执行人仍占位、total 与列表不一致
     */
    List<XhyTaskExecutor> selectMyTaskListForUser(@Param("shId") Integer shId,
                                                  @Param("userId") Long userId,
                                                  @Param("memberId") Long memberId,
                                                  @Param("executeStatus") Integer executeStatus,
                                                  @Param("taskType") String taskType,
                                                  @Param("supportProjectDifferenceElection") boolean supportProjectDifferenceElection);

    /**
     * 「我的任务」待处理数量：与 {@link #selectMyTaskListForUser} 在 executeStatus=0 时语义一致（有效任务、可展示标题）
     */
    int countMyPendingTaskForUser(@Param("shId") Integer shId, @Param("userId") Long userId,
                                  @Param("memberId") Long memberId,
                                  @Param("supportProjectDifferenceElection") boolean supportProjectDifferenceElection);

    List<TaskExecutorVo> getExecutorList(@Param("shId") Integer shId, @Param("taskId") Long taskId,
                                         @Param("memberName") String memberName, @Param("executeStatus") Boolean executeStatus);

    TaskExecutorVo executorDetail(@Param("executorId") Long executorId);

    void batchUpdateExecutorStatus(@Param("shId") Integer shId, @Param("memberId") Long memberId, @Param("taskType") Integer taskType, @Param("executeUser") Long executeUser);

    void updateExecutorStatus(@Param("taskId") Long taskId, @Param("subjectId") Long subjectId, @Param("executeUser") Long executeUser);

    int completeUserExecutor(@Param("shId") Integer shId, @Param("taskId") Long taskId,
                             @Param("executorId") Long executorId, @Param("userId") Long userId);

    int invalidatePendingExecutors(@Param("shId") Integer shId, @Param("taskId") Long taskId);

    List<TaskStatDto> statTask(@Param("taskIds") List<Long> taskIds);
}
