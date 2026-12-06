package com.shy.db.spi.activity;

/**
 * 活动任务关联只读 SPI —— 表决模块据此由任务反查所属活动，避免 election → activity 的编译期依赖。
 * <p>实现类在活动域（xhy-biz-activity），数据来自活动侧「活动关联任务」关系。</p>
 */
public interface ActivityVoteLinkSpi {

    /**
     * 按任务反查所属活动 id。
     *
     * @param shId   协会 ID
     * @param taskId 任务 ID（xhy_task.id）
     * @return 活动 id；任务未关联任何活动时返回 null
     */
    Long getActivityIdByTask(Integer shId, Long taskId);
}
