package com.shy.db.dao;

import com.shy.db.customMapper.CustomerMapper;
import com.shy.db.entity.XhyInvoiceRetry;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 全自动开票失败重试任务 Mapper。
 * 自定义 SQL 只有三条：登记（唯一键去重）、取到期任务、执行前抢占。
 */
@Mapper
public interface XhyInvoiceRetryMapper extends CustomerMapper<XhyInvoiceRetry> {

    /**
     * 登记重试任务（幂等）：唯一键冲突时只刷新原因/类型，并把可执行时间往前提，不重置已重试次数。
     *
     * @param list 任务列表（非空）
     * @return 影响行数
     */
    int upsertBatch(@Param("list") List<XhyInvoiceRetry> list);

    /**
     * 取到期任务（按下次执行时间升序，用于定时任务单轮扫描）。
     *
     * @param now   当前时间
     * @param limit 单轮上限
     * @return 到期任务
     */
    List<XhyInvoiceRetry> selectDueTasks(@Param("now") Date now, @Param("limit") int limit);

    /**
     * 执行前抢占：把下次执行时间推到租约到期，条件带上 retry_count 与"仍然到期"，
     * 防并发重复执行。到期时间用调用方传入的 now（与扫描口径同一个时钟源），
     * 避免应用与数据库时区/时钟不一致时任务永远抢占不到。
     *
     * @param id         任务id
     * @param retryCount 任务当前重试次数（乐观条件）
     * @param now        当前时间（应用侧）
     * @param leaseUntil 租约到期时间
     * @return 影响行数，0 表示任务已被其他线程处理
     */
    int claimTask(@Param("id") Long id, @Param("retryCount") Integer retryCount,
                  @Param("now") Date now, @Param("leaseUntil") Date leaseUntil);

    /**
     * 按发票记录清理任务（记录已被人工开出/红冲/分类变为不可重试时调用）。
     *
     * @param invoiceRecordId 发票记录id
     * @return 影响行数
     */
    int deleteByInvoiceRecordId(@Param("invoiceRecordId") Long invoiceRecordId);

    /**
     * 批量清理任务（批量登记时把分类为不可重试的历史任务一并清掉）。
     *
     * @param invoiceRecordIds 发票记录id集合（非空）
     * @return 影响行数
     */
    int deleteByInvoiceRecordIds(@Param("invoiceRecordIds") List<Long> invoiceRecordIds);
}
