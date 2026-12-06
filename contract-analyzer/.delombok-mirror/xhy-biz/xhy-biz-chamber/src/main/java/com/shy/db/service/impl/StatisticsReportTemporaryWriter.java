package com.shy.db.service.impl;

import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpStatisticsReportTemporaryMapper;
import com.shy.db.entity.ZpStatisticsReportTemporary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;

/**
 * 临时统计的写入执行器（单独成 bean 的原因见下）。
 * <p>
 * 为什么单拆：原先 {@code StatisticsReportTemporaryServiceImpl} 里 3 参 / 4 参方法带 {@code @Async}，
 * 但 2 参入口（{@code addStatisticsReportTemporaryByShId}）与 {@code MemberAddOrUpdateEvent} 监听都是
 * **同类 this 自调用** → 绕过代理、{@code @Async} 失效 → 统计写实际落在调用方线程与调用方事务里
 * （例如对公转账确认到账 `MemberApplyPayHandler.auditOfflinePay` 的缴费统计，写在本就很大的审核事务内）。
 * 拆到本 bean 后：{@link #add} 是跨 bean 调用，{@code @Async} 正常生效。
 */
@Service
public class StatisticsReportTemporaryWriter {

    @Resource
    private ZpStatisticsReportTemporaryMapper statisticsReportTemporaryMapper;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 异步写入（跨 bean 调用，{@code @Async} 生效）：不占用调用方线程与事务。
     */
    @Async
    public void add(Integer shId, Integer type, Integer count) {
        write(shId, type, count, new Date());
    }

    /**
     * 同步写入：供本身已是 {@code @Async} 的入口复用，避免二次线程切换。
     */
    public void write(Integer shId, Integer type, Integer count, Date date) {
        String day = DateUtil.format(date, Constants.STANDARD_DATE_FORMAT);
        //当天的数据，先缓存到redis，通过定时任务写入数据
        if (DateUtil.isSameDay(date, new Date())) {
            redisUtil.hIncr(Constants.STATISTICS_REPORT + shId, String.valueOf(type), count);
            return;
        }
        //非当天数据直接写入数据库即可，此时为导入数据
        int result = statisticsReportTemporaryMapper.updateCountByShIdAndCount(shId, type, count, day);
        if (result > 0) {
            return;
        }

        ZpStatisticsReportTemporary record = new ZpStatisticsReportTemporary();
        record.setShId(shId);
        record.setType(type);
        record.setCreateTime(date);
        record.setCount(count);
        record.setId(SequenceUtils.getLongSequence());

        statisticsReportTemporaryMapper.insertSelective(record);
    }
}
