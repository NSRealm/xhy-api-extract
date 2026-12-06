package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStageInstanceTaskSnapshot;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 实例任务快照（xhy_stage_instance_task_snapshot）。
 */
@Mapper
public interface XhyStageInstanceTaskSnapshotMapper extends CustomerMapper<XhyStageInstanceTaskSnapshot> {

    /**
     * 按主键加行锁读取实例任务（SELECT ... FOR UPDATE）。
     * 用途：同一实例任务并发提交时先锁行再校验提交份数，保证"校验 + 落记录"串行，只落一份。
     * 事务内调用；条件带 sh_id / deleted，id 不会跨租户误命中。
     */
    XhyStageInstanceTaskSnapshot selectByIdForUpdate(@Param("shId") Integer shId, @Param("id") Long id);
}
