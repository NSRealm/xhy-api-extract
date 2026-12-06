package com.shy.db.spi.activity;

import java.util.List;
import java.util.Map;

/**
 * 活动议程只读 SPI —— 供 signup 域读取报名用户的议程，解除 signup -> activity 的编译期依赖。
 */
public interface ActivityAgendaReadSpi {

    /** 批量查报名用户的议程（actUserId -> agendaIds） */
    Map<Long, List<Long>> getByActUserIdsAndActivityId(Integer shId, Integer activityId, List<Long> actUserIds);

    /** 查询活动报名时需选择的环节（id + title） */
    List<ActivityAgendaBo> getNeedChosenAgendas(Integer activityId);
}
