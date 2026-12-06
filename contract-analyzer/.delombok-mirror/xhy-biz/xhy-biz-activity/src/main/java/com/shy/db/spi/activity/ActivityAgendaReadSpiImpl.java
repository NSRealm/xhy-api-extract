package com.shy.db.spi.activity;

import com.shy.db.entity.TkActivityAgenda;
import com.shy.db.service.ActivityAgendaService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ActivityAgendaReadSpi 适配器 —— 委托 ActivityAgendaService。
 */
@Component
public class ActivityAgendaReadSpiImpl implements ActivityAgendaReadSpi {

    @Resource
    private ActivityAgendaService activityAgendaService;

    @Override
    public Map<Long, List<Long>> getByActUserIdsAndActivityId(Integer shId, Integer activityId, List<Long> actUserIds) {
        return activityAgendaService.getByActUserIdsAndActivityId(shId, activityId, actUserIds);
    }

    @Override
    public List<ActivityAgendaBo> getNeedChosenAgendas(Integer activityId) {
        if (activityId == null) {
            return Collections.emptyList();
        }
        List<TkActivityAgenda> agendas = activityAgendaService.getNeedChosenAgenda(activityId);
        if (agendas == null || agendas.isEmpty()) {
            return Collections.emptyList();
        }
        return agendas.stream().map(e -> {
            ActivityAgendaBo bo = new ActivityAgendaBo();
            bo.setId(e.getId());
            bo.setTitle(e.getTitle());
            return bo;
        }).collect(Collectors.toList());
    }
}
