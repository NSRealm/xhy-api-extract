package com.es.service;

import com.google.common.collect.Lists;
import com.shy.common.bo.FormFieldBo;
import com.shy.common.client.MemberClient;
import com.shy.common.client.MemberEsSyncClient;
import com.shy.common.util.CommonUtil;
import com.shy.common.vo.MemberListItem;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

@Service
public class MemberService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MemberService.class);
    private static final int PARTITION_SIZE = 20;
    private static final int MAX_CONCURRENT_TASKS = 5;
    /**
     * 等待本页分片同步完成的上限（秒）：超时就放弃本页标记、留待下一轮重试，避免定时任务线程被占死
     */
    private static final long ES_SYNC_WAIT_TIMEOUT_SECONDS = 120L;
    @Resource
    private MemberClient memberClient;
    @Resource
    private MemberEsSyncClient memberEsSyncClient;
    @Resource
    private AsyncService asyncService;

    public void syncMemberToEs(Integer shId, int memberType) {
        List<MemberListItem> memberData = memberEsSyncClient.findNeedSyncEs(shId, memberType);
        List<FormFieldBo> fieldBos = memberClient.getMemberFields(shId, memberType);
        int pageCount = 0;
        while (CommonUtil.collectionIsNotNull(memberData)) {
            pageCount++;
            log.info("=====第{}页，待同步总数：{}，开始id:{}", pageCount, memberData.size(), memberData.get(0).getMemberId());
            try {
                // 分片处理
                List<List<MemberListItem>> partitions = Lists.partition(memberData, PARTITION_SIZE);
                log.info("====开始异步同步，总分片数：{}", partitions.size());
                // 创建异步任务列表
                List<CompletableFuture<Integer>> futures = partitions.stream().limit(MAX_CONCURRENT_TASKS).map(partition -> asyncService.batchSyncMembersToEs(shId, fieldBos, partition)).collect(Collectors.toList());
                // 等待所有任务完成（有界等待）：ES 同步跑在 @Scheduled 线程上，而 @Scheduled 默认是单线程调度器，
                // 无限等待会把该线程占死并连带阻塞本服务其它定时任务
                CompletableFuture<Void> allTasks = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
                try {
                    allTasks.get(ES_SYNC_WAIT_TIMEOUT_SECONDS, TimeUnit.SECONDS);
                } catch (TimeoutException e) {
                    // 超时：本页不标记 syncEs（留待下一轮重试），且必须跳出分页循环——
                    // 若继续循环，findNeedSyncEs 会取回同一页，变成在同一页上反复超时的死循环
                    log.warn("========ES 同步等待超时（{}秒），本页 {} 条未标记，留待下一轮重试：shId={}, 页码={}", ES_SYNC_WAIT_TIMEOUT_SECONDS, memberData.size(), shId, pageCount);
                    break;
                }
                // 统计处理结果（能走到这里说明全部已完成，join 不会再阻塞）
                long totalProcessed = futures.stream().mapToLong(CompletableFuture::join).sum();
                log.info("====结束异步同步，本批次处理数量：{}", totalProcessed);
                // 批量更新数据库syncEs状态
                updateEsSync(shId, memberData.stream().map(MemberListItem::getMemberId).collect(Collectors.toList()));
            } catch (Exception e) {
                log.error("同步数据到ES失败，shId: {}, 页码: {}", shId, pageCount, e);
                // 可以选择继续处理下一批或者抛出异常
                throw new RuntimeException("同步数据到ES失败", e);
            }
            // 获取下一批数据
            memberData = memberEsSyncClient.findNeedSyncEs(shId, memberType);
        }
        log.info("====数据同步完成，shId: {}, 总页数: {}", shId, pageCount);
    }

    public void updateEsSync(Integer shId, List<Long> ids) {
        if (CommonUtil.collectionIsNull(ids)) {
            log.warn("更新syncEs状态失败：ID列表为空，shId: {}", shId);
            return;
        }
        try {
            int updateCount = memberEsSyncClient.updateEsSync(shId, ids);
            log.debug("更新syncEs状态成功，shId: {}, 更新数量: {}", shId, updateCount);
        } catch (Exception e) {
            log.error("更新syncEs状态失败，shId: {}, ids: {}", shId, ids, e);
            throw new RuntimeException("更新syncEs状态失败", e);
        }
    }
}
