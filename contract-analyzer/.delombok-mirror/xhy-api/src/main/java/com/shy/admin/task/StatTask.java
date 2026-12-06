package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.shy.common.enums.Constants;
import com.shy.common.util.CommonUtil;
import com.shy.common.util.DateUtils;
import com.shy.common.util.RedisUtil;
import com.shy.common.util.SequenceUtils;
import com.shy.db.dao.ZpStatisticsReportTemporaryMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.ZpStatMemberFee;
import com.shy.db.entity.ZpStatisticsReportTemporary;
import com.shy.db.service.ChamberService;
import com.shy.db.service.StatMemberFeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class StatTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StatTask.class);
    @Autowired
    private StatMemberFeeService statMemberFeeService;
    @Autowired
    private ChamberService chamberService;
    @Autowired
    private RedisUtil redisUtil;
    @Resource
    private ZpStatisticsReportTemporaryMapper statisticsReportTemporaryMapper;

    /**
     * 每年最后一天进行统计
     */
    @Scheduled(cron = "0 0 22 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void sendTimingMessage() {
        log.info("===================进入会费统计=================");
        if (!CommonUtil.isAppOne()) {
            return;
        }
        try {
            log.info("===================开启会费统计=================");
            String yearEndDate = DateUtils.formatDate(DateUtils.getYearEndTime(new Date()), "yyyy-MM-dd");
            String todayDate = DateUtils.formatDate(new Date(), "yyyy-MM-dd");
            if (todayDate.equals(yearEndDate)) {
                //如果今天是今年最后一天
                List<TkChamber> chambers = chamberService.findAll();
                for (TkChamber chamber : chambers) {
                    List<ZpStatMemberFee> list = statMemberFeeService.statYear(chamber.getId(), Integer.parseInt(DateUtils.getYear()), null);
                    if (list != null && !list.isEmpty()) {
                        statMemberFeeService.batchInsert(list);
                    }
                }
            }
        } catch (Exception e) {
            log.error("每年最后一天进行统计:{}", CommonUtil.getStackTraceString(e));
        }
    }

    /**
     * 写入redis中的每日统计数据
     */
    @Scheduled(cron = "0 0 04 * * ?")
    @Transactional(rollbackFor = Exception.class)
    public void addStatisticsReportTemporary() {
        log.info("===================写入redis中的每日统计数据=================");
        if (!CommonUtil.isAppOne()) {
            return;
        }
        List<Integer> shIdList = chamberService.selectShIdList(null);
        for (Integer shId : shIdList) {
            try {
                List<ZpStatisticsReportTemporary> temporaryList = Stream.of(1, 2, 3, 4, 5, 6).map(e -> {
                    Object val = redisUtil.hget(Constants.STATISTICS_REPORT + shId, String.valueOf(e));
                    if (val == null) {
                        return null;
                    }
                    ZpStatisticsReportTemporary record = new ZpStatisticsReportTemporary();
                    record.setShId(shId);
                    record.setType(e);
                    record.setCount((Integer) val);
                    record.setCreateTime(DateUtil.offsetDay(new Date(), -1));
                    record.setId(SequenceUtils.getLongSequence());
                    return record;
                }).filter(Objects::nonNull).collect(Collectors.toList());
                if (CollUtil.isNotEmpty(temporaryList)) {
                    statisticsReportTemporaryMapper.batchInsertSelectiveWithoutGeneratedKeys(temporaryList);
                }
                redisUtil.del(Constants.STATISTICS_REPORT + shId);
            } catch (Exception e) {
                log.error("写入redis中的每日统计数据异常:", e);
            }
        }
    }
}
