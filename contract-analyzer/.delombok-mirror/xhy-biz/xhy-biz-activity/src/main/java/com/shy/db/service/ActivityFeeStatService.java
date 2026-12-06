package com.shy.db.service;

import com.shy.db.vo.ActivityFeeCountVo;

import java.util.List;

/**
 * 活动缴费统计接口（activity 域）：
 * 原 TkPayNotifyMapper#statActivityFeeCount 上提至此，按分会/职务统计报名缴费人数与金额，
 * 支付核心不再承载活动统计查询。
 *
 * @author lxl
 */
public interface ActivityFeeStatService {

    /**
     * 活动报名缴费统计（按职务分组，含分会归属展示）。
     */
    List<ActivityFeeCountVo> statActivityFeeCount(Integer shId, Long activityId);
}
