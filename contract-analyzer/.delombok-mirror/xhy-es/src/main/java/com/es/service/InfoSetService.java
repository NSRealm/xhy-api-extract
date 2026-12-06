package com.es.service;

import com.google.common.collect.Lists;
import com.shy.common.bo.InfoSetBo;
import com.shy.common.client.InfoClient;
import com.shy.common.util.CommonUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
public class InfoSetService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(InfoSetService.class);
    private static final int BATCH_SIZE = 100;
    private static final int PARTITION_SIZE = 20;
    private static final int MAX_CONCURRENT_TASKS = 5;
    /**
     * 等待本页分片同步完成的上限（秒）：超时就放弃本页标记、留待下一轮重试，避免定时任务线程被占死
     */
    private static final long ES_SYNC_WAIT_TIMEOUT_SECONDS = 120L;
    @Resource
    private InfoClient infoClient;
    @Resource
    private AsyncService asyncService;

    public List<InfoSetBo> findNeedSyncEs(Integer shId) {
        return infoClient.findInfoSetNeedSyncEs(shId, BATCH_SIZE);
    }

    public void syncInfoSetToEs(Integer shId) {
        List<InfoSetBo> infoSets = findNeedSyncEs(shId);
        int pageCount = 0;
        while (CommonUtil.collectionIsNotNull(infoSets)) {
            pageCount++;
            log.info("=====第{}页，待同步总数：{}，开始id:{}", pageCount, infoSets.size(), infoSets.get(0).getId());
            try {
                // 分片处理
                List<List<InfoSetBo>> partitions = Lists.partition(infoSets, PARTITION_SIZE);
                log.info("====开始异步同步，总分片数：{}", partitions.size());
                // 创建异步任务列表
                List<CompletableFuture<Long>> futures = partitions.stream().limit(MAX_CONCURRENT_TASKS).map(partition -> asyncService.batchAddInfoSet(shId, partition)).collect(Collectors.toList());
                // 等待所有任务完成（有界等待）：ES 同步跑在 @Scheduled 线程上，而 @Scheduled 默认是单线程调度器，
                // 无限等待会把该线程占死并连带阻塞本服务其它定时任务
                CompletableFuture<Void> allTasks = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
                try {
                    allTasks.get(ES_SYNC_WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    // 超时：本页不标记 syncEs（留待下一轮重试），且必须跳出分页循环——
                    // 若继续循环，findNeedSyncEs 会取回同一页，变成在同一页上反复超时的死循环
                    log.warn("========ES 同步等待超时（{}秒），本页 {} 条未标记，留待下一轮重试：shId={}, 页码={}", ES_SYNC_WAIT_TIMEOUT_SECONDS, infoSets.size(), shId, pageCount);
                    break;
                }
                // 统计处理结果（能走到这里说明全部已完成，join 不会再阻塞）
                long totalProcessed = futures.stream().mapToLong(CompletableFuture::join).sum();
                log.info("====结束异步同步，本批次处理数量：{}", totalProcessed);
                // 批量更新数据库syncEs状态
                updateEsSync(shId, infoSets.stream().map(InfoSetBo::getId).collect(Collectors.toList()));
            } catch (Exception e) {
                log.error("同步数据到ES失败，shId: {}, 页码: {}", shId, pageCount, e);
                // 可以选择继续处理下一批或者抛出异常
                throw new RuntimeException("同步数据到ES失败", e);
            }
            // 获取下一批数据
            infoSets = findNeedSyncEs(shId);
        }
        log.info("====数据同步完成，shId: {}, 总页数: {}", shId, pageCount);
    }

    public void updateEsSync(Integer shId, List<Long> ids) {
        if (CommonUtil.collectionIsNull(ids)) {
            log.warn("更新syncEs状态失败：ID列表为空，shId: {}", shId);
            return;
        }
        try {
            Boolean success = infoClient.updateInfoSetEsSyncStatus(shId, ids);
            log.debug("更新syncEs状态成功，shId: {}, 更新: {}", shId, success);
        } catch (Exception e) {
            log.error("更新syncEs状态失败，shId: {}, ids: {}", shId, ids, e);
            throw new RuntimeException("更新syncEs状态失败", e);
        }
    }
}
