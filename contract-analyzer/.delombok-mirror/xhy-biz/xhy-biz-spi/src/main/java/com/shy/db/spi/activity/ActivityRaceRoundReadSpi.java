package com.shy.db.spi.activity;

import java.util.List;

/**
 * 活动赛事桌次只读 SPI —— 供 signup 域读取赛事桌次用户，解除 signup -> activity 的编译期依赖。
 */
public interface ActivityRaceRoundReadSpi {

    /** 查询赛事桌次用户 */
    List<ActivityRoundTableUserBo> getActivityMatchTableUserList(Integer shId, Integer activityId, Long groupId, List<Long> userIds);
}
