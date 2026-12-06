package com.shy.db.service;

import com.shy.db.entity.ZpStatisticsReportTemporary;

import java.util.List;
import java.util.Map;

/**
 * @author : lxl
 * @version : 1.0
 * @apiNote :
 * @since : 2020/8/6
 */
public interface StatisticsReportService {

    Map<Integer, List<Integer>> getReportYearListForHome(Integer shId);

    List<ZpStatisticsReportTemporary> getStatisticsReportByTime(Integer shId, Integer year, Integer month, Integer type);

    /**
     * 导出运营统计数据
     *
     * @param shId  商会id
     * @param year  年份（按年统计时传 null）
     * @param month 月份（按月/按年统计时传 null）
     * @param type  统计类型 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     * @return 导出文件 COS 地址
     */
    String exportStatisticsReportByTime(Integer shId, Integer year, Integer month, Integer type);

    /**
     * 首页文章阅读量（口径：文章阅读次数）
     *
     * <p>历史数据查临时报表(type=3)，当天数据查 Redis：StatTask 每天 04:00 才把 Redis 中的当天累计落库。</p>
     *
     * @param shId      商会id
     * @param startDate 开始日期 yyyy-MM-dd
     * @param endDate   结束日期 yyyy-MM-dd（覆盖今天时叠加当天 Redis 累计）
     */
    Long getArticleViewTotal(Integer shId, String startDate, String endDate);

    /**
     * 首页文章阅读量按天趋势
     *
     * @param shId      商会id
     * @param startDate 开始日期 yyyy-MM-dd
     * @param endDate   结束日期 yyyy-MM-dd（覆盖今天时末尾补当天一行）
     * @return 行格式 {@code {"统计日期": "yyyy-MM-dd", "阅读量": n}}，按日期升序
     */
    List<Map<String, Object>> getArticleViewDailyList(Integer shId, String startDate, String endDate);

}
