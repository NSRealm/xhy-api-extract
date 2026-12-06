package com.info.service;

import com.shy.common.client.ChamberClient;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;

/**
 * 官网文章阅读统计（旁路调用）。
 *
 * <p>统计写失败不应影响页面返回：改为异步执行并吞掉异常，
 * 避免 xhy-api 实例抖动时把官网详情页一起拖垮。</p>
 */
@Service
public class PcArticleStatAsyncService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(PcArticleStatAsyncService.class);
    @Resource
    private ChamberClient chamberClient;

    /**
     * type=3：官网文章阅读计入运营统计，与小程序的统计口径一致
     */
    @Async
    public void addReadStat(Integer shId) {
        try {
            chamberClient.addStatisticsReportTemporaryByShId(shId, 3);
        } catch (Exception e) {
            log.warn("官网文章阅读统计失败, shId={}", shId, e);
        }
    }
}
