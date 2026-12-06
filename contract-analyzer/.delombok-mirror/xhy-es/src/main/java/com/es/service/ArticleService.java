package com.es.service;

import com.google.common.collect.Lists;
import com.shy.common.bo.ArticleBo;
import com.shy.common.client.InfoClient;
import com.shy.common.util.CommonUtil;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class ArticleService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ArticleService.class);
    @Resource
    private InfoClient infoClient;
    @Resource
    private AsyncService asyncService;
    // 专用线程池
    private final Executor syncExecutor = Executors.newFixedThreadPool(10, r -> {
        Thread t = new Thread(r, "es-sync-");
        t.setDaemon(true);
        return t;
    });

    public List<ArticleBo> findNeedSyncEs() {
        return infoClient.findArticleNeedSyncEs();
    }

    /**
     * 同步文章到ES - 优化版本
     */
    public void syncArticleToEs() {
        long startTime = System.currentTimeMillis();
        int totalProcessed = 0;
        int totalBatches = 0;
        log.info("开始同步文章到ES，批次大小：{}，分块大小：{}，最大并发数：{}", 100, 20, 5);
        List<ArticleBo> articles = findNeedSyncEs();
        while (CommonUtil.collectionIsNotNull(articles)) {
            totalBatches++;
            long batchStartTime = System.currentTimeMillis();
            try {
                int processedCount = processBatch(articles);
                totalProcessed += processedCount;
                long batchDuration = System.currentTimeMillis() - batchStartTime;
                log.info("第{}批次处理完成，处理文章数：{}，耗时：{}ms", totalBatches, processedCount, batchDuration);
                // 批量更新数据库状态
                updateEsSync(articles.stream().map(ArticleBo::getId).collect(Collectors.toList()));
            } catch (Exception e) {
                log.error("第{}批次处理失败，文章数：{}，错误信息：{}", totalBatches, articles.size(), e.getMessage(), e);
                // 可以选择跳过失败的文章或重试
                throw new RuntimeException("文章同步失败", e);
            }
            // 获取下一批数据
            articles = findNeedSyncEs();
        }
        long totalDuration = System.currentTimeMillis() - startTime;
        log.info("文章同步完成，总批次数：{}，总处理文章数：{}，总耗时：{}ms，平均每批次：{}ms", totalBatches, totalProcessed, totalDuration, totalBatches > 0 ? totalDuration / totalBatches : 0);
    }

    /**
     * 处理单个批次的数据
     */
    private int processBatch(List<ArticleBo> articles) {
        // 将文章分成更小的块
        List<List<ArticleBo>> chunks = Lists.partition(articles, 20);
        // 限制并发数量
        int actualConcurrency = Math.min(chunks.size(), 5);
        log.info("开始处理批次，总分块数：{}，实际并发数：{}", chunks.size(), actualConcurrency);
        // 创建异步任务
        List<CompletableFuture<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < actualConcurrency; i++) {
            final int index = i;
            CompletableFuture<Integer> future = CompletableFuture.supplyAsync(() -> {
                try {
                    return asyncService.batchAddArticle(chunks.get(index));
                } catch (Exception e) {
                    log.error("分块{}处理失败：{}", index, e.getMessage(), e);
                    throw new RuntimeException(e);
                }
            }, syncExecutor);
            futures.add(future);
        }
        // 等待所有任务完成并汇总结果
        CompletableFuture<Integer> combinedFuture = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).thenApply(v -> futures.stream().mapToInt(CompletableFuture::join).sum());
        try {
            return combinedFuture.get(300, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("批次处理超时或失败：{}", e.getMessage(), e);
            throw new RuntimeException("批次处理失败", e);
        }
    }

    /**
     * 更新文章同步状态
     */
    public void updateEsSync(List<Integer> articleIds) {
        if (articleIds == null || articleIds.isEmpty()) {
            return;
        }
        try {
            Boolean updated = infoClient.updateArticleEsSyncStatus(articleIds);
            log.debug("更新{}篇文章的同步状态，实际更新：{}", articleIds.size(), updated);
        } catch (Exception e) {
            log.error("更新文章同步状态失败，文章ID：{}，错误：{}", articleIds, e.getMessage(), e);
            throw new RuntimeException("更新同步状态失败", e);
        }
    }
}
