package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyActivityTask;
import com.shy.db.vo.ActivityVoteExecutorVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface XhyActivityTaskMapper extends CustomerMapper<XhyActivityTask> {

    /**
     * 按任务反查所属活动 id（投票资格校验、同步名单用），走 uk_task 唯一索引。
     *
     * @return 活动 id；任务未关联活动时返回 null
     */
    Long selectActivityIdByTask(@Param("shId") Integer shId, @Param("taskId") Long taskId);

    /**
     * 活动表决任务执行人分页（第一步）：只查任务执行人本身与完成人，不碰报名表。
     * <p>报名信息（单位名称/会员身份）由第二步按本页 userId 批量回填。</p>
     *
     * @param executeStatus   0 未完成 / 1 已完成；null=全部
     * @param subjectUserIds  关键字命中后的 userId 过滤；null=不过滤（关键字为空时）
     */
    List<ActivityVoteExecutorVo> selectVoteTaskExecutorPage(@Param("shId") Integer shId,
                                                            @Param("taskId") Long taskId,
                                                            @Param("executeStatus") Integer executeStatus,
                                                            @Param("subjectUserIds") List<Long> subjectUserIds);
}
