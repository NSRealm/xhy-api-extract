package com.shy.db.spi.activity;

import com.shy.common.bo.ActivityResourceMsgBo;

import java.util.List;

/**
 * 活动资源只读 SPI。
 */
public interface ActivityResourceReadSpi {

    List<ActivityResourceMsgBo> getMsgVarInfo(Integer shId, Integer resourceId);

    List<ActivityResourceMsgBo> getMeetingSeatMsgVarInfo(Integer shId, Integer activityId);

    String getActivityTitleByResourceId(Integer shId, Integer resourceId);

    String getActivityTitleByActivityId(Integer shId, Integer activityId);

    /**
     * 按活动 id 读取支付回调所需的活动基础信息（分会归属 + 结束时间）。
     * 返回 null 表示活动不存在或不属于该商会。
     */
    default ActivityPayInfo getActivityPayInfo(Integer shId, Integer activityId) {
        return null;
    }
}
