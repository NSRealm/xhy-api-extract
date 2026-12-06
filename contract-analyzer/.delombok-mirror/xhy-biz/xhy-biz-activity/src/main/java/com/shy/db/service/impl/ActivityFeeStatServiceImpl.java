package com.shy.db.service.impl;

import com.shy.db.dao.XhyActivityMapper;
import com.shy.db.service.ActivityFeeStatService;
import com.shy.db.vo.ActivityFeeCountVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 活动缴费统计实现（activity 域）：
 * 查询下沉至 XhyActivityMapper（原 TkPayNotifyMapper#statActivityFeeCount 上提），
 * 支付核心不再反向 JOIN 报名/会员表。
 */
@Service
public class ActivityFeeStatServiceImpl implements ActivityFeeStatService {

    @Resource
    private XhyActivityMapper xhyActivityMapper;

    @Override
    public List<ActivityFeeCountVo> statActivityFeeCount(Integer shId, Long activityId) {
        return xhyActivityMapper.statActivityFeeCount(shId, activityId);
    }
}
