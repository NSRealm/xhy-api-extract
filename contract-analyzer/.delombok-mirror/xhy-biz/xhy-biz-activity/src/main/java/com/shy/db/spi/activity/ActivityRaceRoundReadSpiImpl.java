package com.shy.db.spi.activity;

import com.shy.db.entity.XhyActivityRoundTableUser;
import com.shy.db.service.support.ActivityRaceRoundQuerySupport;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ActivityRaceRoundReadSpi 适配器 —— 委托只依赖 mapper 的 ActivityRaceRoundQuerySupport（不再依赖胖服务，避免与报名域成环，#4049）。
 * 临时放在 xhy-db 装配层，随 activity 域拆分迁入 xhy-biz-activity。
 */
@Component
public class ActivityRaceRoundReadSpiImpl implements ActivityRaceRoundReadSpi {

    // 只依赖 mapper 级的读支撑：原委托 XhyActivityRaceRoundService（该服务反向依赖报名域服务）会形成 Bean 环（#4049）
    @Resource
    private ActivityRaceRoundQuerySupport activityRaceRoundQuerySupport;

    @Override
    public List<ActivityRoundTableUserBo> getActivityMatchTableUserList(Integer shId, Integer activityId, Long groupId, List<Long> userIds) {
        return activityRaceRoundQuerySupport.getActivityMatchTableUserList(shId, activityId, groupId, userIds).stream()
                .map(this::toBo).collect(Collectors.toList());
    }

    /** XhyActivityRoundTableUser 实体 -> 跨域投影 BO */
    private ActivityRoundTableUserBo toBo(XhyActivityRoundTableUser e) {
        ActivityRoundTableUserBo bo = new ActivityRoundTableUserBo();
        bo.setUserId(e.getUserId());
        bo.setUserNo(e.getUserNo());
        return bo;
    }
}
