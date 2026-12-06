package com.shy.db.service.impl;

import com.shy.common.event.MemberAddOrUpdateEvent;
import com.shy.common.util.DateUtils;
import com.shy.db.service.StatisticsReportTemporaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 临时统计入口：写入逻辑已下沉到 {@link StatisticsReportTemporaryWriter}。
 * <p>
 * 这样拆的目的：2 参入口与 {@code MemberAddOrUpdateEvent} 监听原先通过 this 自调用带 {@code @Async} 的方法，
 * 绕过 Spring 代理导致 {@code @Async} 失效（统计写落在调用方线程/事务里）；
 * 改为跨 bean 调用 {@link StatisticsReportTemporaryWriter#add} 后，统计写真正异步、不再占用业务事务。
 */
@Service
public class StatisticsReportTemporaryServiceImpl implements StatisticsReportTemporaryService {

    @Autowired
    private StatisticsReportTemporaryWriter statisticsReportTemporaryWriter;

    @Override
    public void addStatisticsReportTemporaryByShId(Integer shId, Integer type) {
        statisticsReportTemporaryWriter.add(shId, type, 1);
    }

    @EventListener(MemberAddOrUpdateEvent.class)
    public void addStatisticsByMemberAdd(MemberAddOrUpdateEvent event) {
        if (!event.getAdd()) {
            return;
        }
        if (!DateUtils.isToday(event.getJoinTime())) {
            return;
        }
        statisticsReportTemporaryWriter.add(event.getShId(), 6, 1);
    }

    @Async
    @Override
    public void addStatisticsReportTemporaryByShIdAndCount(Integer shId, Integer type, Integer count) {
        statisticsReportTemporaryWriter.write(shId, type, count, new Date());
    }

    @Async
    @Override
    public void addStatisticsReportTemporaryByShIdAndCount(Integer shId, Integer type, Integer count, Date date) {
        statisticsReportTemporaryWriter.write(shId, type, count, date);
    }
}
