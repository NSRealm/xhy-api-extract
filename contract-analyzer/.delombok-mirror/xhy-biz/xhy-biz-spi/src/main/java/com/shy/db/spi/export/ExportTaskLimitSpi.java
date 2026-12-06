package com.shy.db.spi.export;

/**
 * 导出任务数限制只读 SPI：由 {@code xhy-biz-admin} 实现，供 {@code xhy-db-kernel} 的导出任务提交消费。
 */
public interface ExportTaskLimitSpi {

    /**
     * 管理员允许同时未完成的导出任务数。
     *
     * @return 非管理员返回 null（不限制）；管理员未配置时返回 1
     */
    Integer getLimitByUserId(Long userId);
}
