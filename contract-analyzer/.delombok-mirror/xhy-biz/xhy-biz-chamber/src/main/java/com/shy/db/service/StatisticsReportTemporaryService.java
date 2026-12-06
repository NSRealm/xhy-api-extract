package com.shy.db.service;

import java.util.Date;

public interface StatisticsReportTemporaryService {

    /**
     * 指定数据统计类型的数量+1
     * @param shId shId
     * @param type 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     */
    void addStatisticsReportTemporaryByShId(Integer shId, Integer type);

    /**
     * 指定数据统计类型的数量+count
     * @param shId shId
     * @param type 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     * @param count 数量
     */
    void addStatisticsReportTemporaryByShIdAndCount(Integer shId, Integer type, Integer count);

    /**
     * 指定日期新增指定数据统计类型的数量+count
     * @param shId shId
     * @param type 1-登录人数 2-新增登录用户 3-阅读数 4-缴费数 5-入会申请数 6-新增会员数
     * @param count 数量
     * @param date 发生日期
     */
    void addStatisticsReportTemporaryByShIdAndCount(Integer shId, Integer type, Integer count, Date date);
}
