package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyStageInstance;
import com.shy.db.vo.StageCountVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 阶段流实例（xhy_stage_instance）：除通用 CRUD 外，提供阶段分布统计 SQL
 * （走 idx_sh_biz_cfg_owner_branch：sh_id + biz_type + config_owner_id + deleted + owner_branch_id）。
 */
@Mapper
public interface XhyStageInstanceMapper extends CustomerMapper<XhyStageInstance> {

    /**
     * 按"当前阶段对应的**配置阶段**"（快照行 ref_stage_id）分组统计实例数量（业务侧台账阶段节点条）。
     * 用途：节点条的框由配置阶段决定，这里只提供"每个配置阶段各有多少实例"的计数，由 Service 侧左连接。
     * configOwnerId 限定配置归属（同一 bizType 下多套配置时不能混算；null 按 0 处理）。
     * ownerBranchId 为 null 时按租户全量统计（总会视角），否则只统计指定归属分支。
     * state 为 null 时不过滤实例状态（含已归档），非空时只统计该状态。
     * 返回项的 stageId = 配置阶段 id（xhy_stage.id）；stageName/sort 不在此取，以配置为准。
     */
    List<StageCountVo> stageCountByRefStage(@Param("shId") Integer shId, @Param("bizType") Integer bizType,
                                            @Param("configOwnerId") Long configOwnerId,
                                            @Param("ownerBranchId") Integer ownerBranchId,
                                            @Param("state") Integer state,
                                            @Param("requireFirstSubmitted") boolean requireFirstSubmitted);
}
