package com.shy.db.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.enums.Constants;
import com.shy.common.enums.CosFilePathEnum;
import com.shy.common.enums.FileSuffixEnum;
import com.shy.common.enums.StatisticsReportTypeEnum;
import com.shy.common.export.excel.ExcelUtils;
import com.shy.common.util.COSClientUtils;
import com.shy.common.util.RedisUtil;
import com.shy.db.bo.StatisticsReportTime;
import com.shy.db.dao.ZpStatisticsReportTemporaryMapper;
import com.shy.db.entity.ZpStatisticsReportTemporary;
import com.shy.db.service.StatisticsReportService;
import com.shy.db.util.ZPExample;
import com.shy.db.vo.StatisticsReportExportVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
@Service
public class StatisticsReportServiceImpl implements StatisticsReportService {

    @Autowired
    private ZpStatisticsReportTemporaryMapper statisticsReportTemporaryMapper;

    @Resource
    private COSClientUtils cosClientUtils;

    @Autowired
    private RedisUtil redisUtil;

    @Override
    public Map<Integer, List<Integer>> getReportYearListForHome(Integer shId) {
        StatisticsReportTime statisticsReportTime = getReportTime(shId);
        int startYear = DateUtil.year(statisticsReportTime.getStartTime());
        int startMonth = DateUtil.month(statisticsReportTime.getStartTime()) + 1;
        int endMonth = DateUtil.month(statisticsReportTime.getEndTime()) + 1;
        int endYear = DateUtil.year(statisticsReportTime.getEndTime());
        Map<Integer, List<Integer>> result = new HashMap<>();
        while (startYear < endYear) {
            List<Integer> months = new ArrayList<>();
            for (int i = startMonth; i < 13; i++) {
                months.add(i);
            }
            result.put(startYear, months);
            startYear++;
        }
        List<Integer> months = new ArrayList<>();
        for (int i = 1; i < endMonth + 1; i++) {
            months.add(i);
        }
        result.put(startYear, months);
        return result;
    }

    private StatisticsReportTime getReportTime(Integer shId) {
        return statisticsReportTemporaryMapper.getReportTime(shId);
    }

    @Override
    public List<ZpStatisticsReportTemporary> getStatisticsReportByTime(Integer shId, Integer year, Integer month, Integer type) {
        LinkedList<ZpStatisticsReportTemporary> result = new LinkedList<>();
        if (year == null) {
            int curYear = DateUtil.year(new Date());
            while (true) {
                DateTime time = DateUtil.parse(curYear + "-01-01");
                DateTime start = DateUtil.beginOfYear(time);
                DateTime end = DateUtil.endOfYear(time);
                List<ZpStatisticsReportTemporary> temporaryList = getDataByTime(shId, start, end, type);
                if (temporaryList.isEmpty()) {
                    break;
                }
                ZpStatisticsReportTemporary item = assembleItem(shId, temporaryList, curYear + "", start, end);
                result.addFirst(item);
                curYear--;
            }
        } else if (month == null) {
            DateTime time = DateUtil.parse(year + "-01-01");
            DateTime start = DateUtil.beginOfYear(time);
            DateTime end = DateUtil.endOfYear(time);
            List<ZpStatisticsReportTemporary> temporaryList = getDataByTime(shId, start, end, type);

            for (int monthNo = 1; monthNo < 13; monthNo++) {
                DateTime dateTime = DateUtil.parse(year + "-" + monthNo + "-01");
                DateTime monthStart = DateUtil.beginOfMonth(dateTime);
                DateTime monthEnd = DateUtil.endOfMonth(dateTime);
                String dateNo = year + "-" + (monthNo < 10 ? "0" + monthNo : monthNo);
                ZpStatisticsReportTemporary item = assembleItem(shId, temporaryList, dateNo, monthStart, monthEnd);
                result.add(item);
            }
        } else {
            DateTime dateTime = DateUtil.parse(year + "-" + month + "-01");
            int monthLen = DateUtil.lengthOfMonth(month, DateUtil.isLeapYear(year));
            DateTime start = DateUtil.beginOfMonth(dateTime);
            DateTime end = DateUtil.endOfMonth(dateTime);
            List<ZpStatisticsReportTemporary> temporaryList = getDataByTime(shId, start, end, type);
            for (int dayNo = 1; dayNo < monthLen + 1; dayNo++) {
                DateTime day = DateUtil.parse(year + "-" + month + "-" + dayNo);
                DateTime dayStart = DateUtil.beginOfDay(day);
                DateTime dayEnd = DateUtil.endOfDay(day);
                String dateNo = (month < 10 ? "0" + month : month) + "-" + (dayNo < 10 ? "0" + dayNo : dayNo);
                ZpStatisticsReportTemporary item = assembleItem(shId, temporaryList, dateNo, dayStart, dayEnd);
                result.add(item);
            }
        }
        return result;
    }

    private ZpStatisticsReportTemporary assembleItem(Integer shId, List<ZpStatisticsReportTemporary> temporaryList,
                                                     String dateNo, DateTime dayStart, DateTime dayEnd) {
        int total = 0;
        for (ZpStatisticsReportTemporary temporary : temporaryList) {
            Date createTime = temporary.getCreateTime();
            if ((createTime.after(dayStart) && createTime.before(dayEnd)) || DateUtil.isSameDay(createTime, dayStart)) {
                total += temporary.getCount();
            }
        }
        ZpStatisticsReportTemporary item = new ZpStatisticsReportTemporary();
        item.setTotal(total);
        item.setDate(dateNo);
        item.setShId(shId);
        return item;
    }

    private List<ZpStatisticsReportTemporary> getDataByTime(Integer shId, DateTime start, DateTime end, Integer type) {
        ZPExample example = new ZPExample(ZpStatisticsReportTemporary.class);
        example.or().andEqualTo("shId", shId).andBetween("createTime", start, end).andEqualTo("type", type);
        return statisticsReportTemporaryMapper.selectByExample(example);
    }

    @Override
    public String exportStatisticsReportByTime(Integer shId, Integer year, Integer month, Integer type) {
        List<ZpStatisticsReportTemporary> list = getStatisticsReportByTime(shId, year, month, type);
        if (CollUtil.isEmpty(list)) {
            throw new ValidateException("暂无数据可导出！");
        }

        List<StatisticsReportExportVo> exportList = list.stream().map(item -> {
            StatisticsReportExportVo vo = new StatisticsReportExportVo();
            vo.setDate(item.getDate());
            vo.setTotal(item.getTotal() == null ? 0 : item.getTotal());
            return vo;
        }).collect(Collectors.toList());

        StatisticsReportTypeEnum reportType = StatisticsReportTypeEnum.getByType(type);
        String typeName = reportType == null ? "运营统计" : reportType.getTypeName();
        String sheetName = resolveSheetName(year, month, typeName);
        byte[] bytes = ExcelUtils.writeExcel(exportList, sheetName, null, StatisticsReportExportVo.class);
        return cosClientUtils.uploadFile(bytes, shId, sheetName, CosFilePathEnum.EXCEL, FileSuffixEnum.XLSX);
    }

    private String resolveSheetName(Integer year, Integer month, String typeName) {
        if (year == null) {
            return "每年" + typeName;
        }
        if (month == null) {
            return year + "年每月" + typeName;
        }
        return year + "年" + month + "月每日" + typeName;
    }

    @Override
    public Long getArticleViewTotal(Integer shId, String startDate, String endDate) {
        long total = sumArticleView(shId, startDate, endDate);
        // 区间覆盖今天时叠加 Redis 中尚未落库的当天累计（StatTask 次日 04:00 才落库）
        if (isCoverToday(endDate)) {
            total += currentArticleView(shId);
        }
        return total;
    }

    @Override
    public List<Map<String, Object>> getArticleViewDailyList(Integer shId, String startDate, String endDate) {
        // 表内按天聚合：临时报表一行 = 一个协会 × 一天 × 一个类型，故直接按 createTime 的日期归并
        Map<String, Long> dailyMap = new TreeMap<>();
        for (ZpStatisticsReportTemporary temporary : selectArticleViewByTime(shId, startDate, endDate)) {
            dailyMap.merge(DateUtil.format(temporary.getCreateTime(), Constants.STANDARD_DATE_FORMAT),
                    countOf(temporary), Long::sum);
        }
        // 区间覆盖今天时补当天一行（Redis 中的当天累计）
        if (isCoverToday(endDate)) {
            long todayCount = currentArticleView(shId);
            if (todayCount > 0) {
                dailyMap.merge(DateUtil.format(new Date(), Constants.STANDARD_DATE_FORMAT), todayCount, Long::sum);
            }
        }
        // 输出行沿用前端既有 key（datas 表头仍是 ['统计日期','阅读量']）
        List<Map<String, Object>> result = new ArrayList<>(dailyMap.size());
        dailyMap.forEach((date, count) -> {
            Map<String, Object> row = new HashMap<>(4);
            row.put("统计日期", date);
            row.put("阅读量", count);
            result.add(row);
        });
        return result;
    }

    /**
     * 查询区间内的文章阅读临时报表记录
     */
    private List<ZpStatisticsReportTemporary> selectArticleViewByTime(Integer shId, String startDate, String endDate) {
        return getDataByTime(shId, DateUtil.beginOfDay(DateUtil.parse(startDate)),
                DateUtil.endOfDay(DateUtil.parse(endDate)), StatisticsReportTypeEnum.ARTICLE_VIEW.getType());
    }

    /**
     * 表中区间合计：同一 shId + type + 日期若存在多行，按 SUM(count) 累加，不取单条
     */
    private long sumArticleView(Integer shId, String startDate, String endDate) {
        long total = 0L;
        for (ZpStatisticsReportTemporary temporary : selectArticleViewByTime(shId, startDate, endDate)) {
            total += countOf(temporary);
        }
        return total;
    }

    private long countOf(ZpStatisticsReportTemporary temporary) {
        return temporary.getCount() == null ? 0L : temporary.getCount();
    }

    /**
     * endDate 是否覆盖今天（覆盖时才需要叠加 Redis 中的当天数据）
     */
    private boolean isCoverToday(String endDate) {
        return !DateUtil.beginOfDay(DateUtil.parse(endDate)).isBefore(DateUtil.beginOfDay(new Date()));
    }

    /**
     * Redis 中尚未落库的当天文章阅读累计
     */
    private long currentArticleView(Integer shId) {
        Object value = redisUtil.hget(Constants.STATISTICS_REPORT + shId,
                String.valueOf(StatisticsReportTypeEnum.ARTICLE_VIEW.getType()));
        return value instanceof Number ? ((Number) value).longValue() : 0L;
    }

}
