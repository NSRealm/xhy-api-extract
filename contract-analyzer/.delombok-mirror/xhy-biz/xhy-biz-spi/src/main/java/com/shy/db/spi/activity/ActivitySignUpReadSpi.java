package com.shy.db.spi.activity;

import java.util.Collection;
import java.util.Map;

/**
 * 活动报名只读 SPI —— 报名模块通过此接口读取活动数据，避免直接依赖 xhy-biz-activity。
 */
public interface ActivitySignUpReadSpi {

    /**
     * 根据活动 ID 查询活动报名所需的最小字段。
     */
    ActivitySignUpBo getSignUpInfo(Integer shId, Long activityId);

    /**
     * 批量按活动 ID 查询（供列表场景一次性回填活动字段，避免调用方在循环里逐个查）。
     *
     * @param activityIds 活动 ID 集合（null 元素会被忽略）
     * @return activityId → BO；查不到的 ID 不在 Map 中
     */
    Map<Long, ActivitySignUpBo> getSignUpInfoMap(Integer shId, Collection<Long> activityIds);

    /**
     * 根据表决组 ID 查询关联的活动。
     */
    ActivitySignUpBo getByVoteGroup(Integer shId, Long voteGroup);

    /**
     * 判断活动是否存在。
     */
    boolean exists(Integer activityId);
}