package com.shy.db.spi.activity;

import com.shy.db.dao.XhyActivityTaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 活动任务关联只读 SPI 实现（活动域）。
 * <p>表决模块投票时据此由任务反查活动，再复核"是否仍为到场代表"。</p>
 */
@Component
public class ActivityVoteLinkSpiImpl implements ActivityVoteLinkSpi {

    @Autowired
    private XhyActivityTaskMapper activityTaskMapper;

    @Override
    public Long getActivityIdByTask(Integer shId, Long taskId) {
        if (shId == null || taskId == null) {
            return null;
        }
        return activityTaskMapper.selectActivityIdByTask(shId, taskId);
    }
}
