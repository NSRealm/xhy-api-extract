package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyCommitteeActivity;
import com.shy.db.vo.CommitteeActivityVo;
import com.shy.db.vo.TopicApplyCountVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 专委会活动台账主体（xhy_committee_activity）：
 * 除通用 CRUD 外，提供台账分页查询 SQL（JOIN 通用阶段流实例取"当前阶段 / 实例状态"、JOIN 主题取主题名）。
 */
@Mapper
public interface XhyCommitteeActivityMapper extends CustomerMapper<XhyCommitteeActivity> {

    /**
     * 活动台账分页查询（分页由调用方 PageHelper.startPage 控制）。
     * <p>
     * 只查台账列表需要的列（不 SELECT *）；走 idx_sh_topic_branch_deleted_time（主题内列表）或
     * idx_sh_branch_time / idx_sh_deleted_time（我的申请：跨主题、只看本会）。
     * 各条件均为可选：topicId（所属主题；分支的「我的申请」不传 = 跨主题）、branchId（数据范围，分支机构身份由
     * Service 强制传自身）、stageId（当前阶段筛选）、keyword（活动名称/提交人左模糊）、活动开始时间区间。
     */
    List<CommitteeActivityVo> selectActivityPage(@Param("shId") Integer shId, @Param("topicId") Long topicId,
                                                @Param("branchId") Integer branchId,
                                                @Param("stageId") Long stageId, @Param("keyword") String keyword,
                                                @Param("startTimeBegin") Date startTimeBegin,
                                                @Param("startTimeEnd") Date startTimeEnd,
                                                @Param("excludeUnsubmitted") boolean excludeUnsubmitted);

    /**
     * 批量统计一批主题的申请数量（主题列表「申请数量」列）。
     * branchId 非空时只统计该分支机构的申请（分支视角 = 本会申请数）；为空则统计租户全量（总会视角）。
     * 一次查回、内存回填，禁止在主题列表循环里逐条计数。
     */
    List<TopicApplyCountVo> countByTopicIds(@Param("shId") Integer shId, @Param("topicIds") List<Long> topicIds,
                                            @Param("branchId") Integer branchId,
                                            @Param("excludeUnsubmitted") boolean excludeUnsubmitted);

    /**
     * 本专委会在该主题下「第一张任务还没有正式提交」的台账，取最新一条。没有则返回 null。
     * 正式提交指第一张实例任务上存在 status 大于 0 的提交记录，草稿不算。
     */
    XhyCommitteeActivity selectUnsubmittedApply(@Param("shId") Integer shId, @Param("topicId") Long topicId,
                                               @Param("branchId") Integer branchId);

    /**
     * 按本次答案回写台账业务列（允许把选填列写成 null）。0 行表示记录已删除。
     */
    int updateApplyColumns(XhyCommitteeActivity activity);

    /**
     * 条件回写"关联活动id"（创建活动后调用）：只有 activity_id 仍为空才更新成功，返回 1；
     * 返回 0 = 已被别的请求关联过（并发/重复提交），调用方据此提示「该申请已创建活动」并回滚新建的活动。
     */
    int linkActivity(@Param("shId") Integer shId, @Param("id") Long id, @Param("activityId") Long activityId);
}
