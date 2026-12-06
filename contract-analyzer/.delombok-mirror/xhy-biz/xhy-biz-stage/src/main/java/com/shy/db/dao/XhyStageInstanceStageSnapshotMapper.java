package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStageInstanceStageSnapshot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 实例阶段快照（xhy_stage_instance_stage_snapshot）：增删改查走 tk-MyBatis 通用方法；
 * 另提供"在途实例的未来阶段快照"批量查（配置页「在途活动未同步数量」提示用）。
 */
@Mapper
public interface XhyStageInstanceStageSnapshotMapper extends CustomerMapper<XhyStageInstanceStageSnapshot> {

    /**
     * 批量取这些实例中"未来阶段"（快照 sort &gt; 实例当前阶段 sort）的快照行。
     * 用途：inflightDiff 一次取回全部在途实例的未来阶段，避免按实例循环查库（N+1）。
     * 调用方用 BatchExecutor 分批（实例可能上千），SQL 走 idx_sh_instance_deleted_sort
     * （sh_id + instance_id + deleted 等值前缀），join 实例表只是为了拿到 current_sort 做范围过滤。
     */
    List<XhyStageInstanceStageSnapshot> selectFutureByInstanceIds(@Param("shId") Integer shId,
                                                                  @Param("instanceIds") List<Long> instanceIds);
}
