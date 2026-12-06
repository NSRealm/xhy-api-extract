package com.info.task;

import com.info.service.ArticleProofreadService;
import com.shy.common.util.CommonUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

@Component
public class ArticleProofreadPollTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ArticleProofreadPollTask.class);
    @Resource
    private ArticleProofreadService articleProofreadService;

    /**
     * 回调不到时按任务上的 next_poll_time 补偿。间隔在落库时拉长，这里只负责到点的记录。
     */
    @Scheduled(fixedDelay = 60000)
    public void pollProofreadResult() {
        if (!CommonUtil.isAppOne()) {
            return;
        }
        try {
            articleProofreadService.pollDue();
        } catch (Exception ex) {
            log.error("审校轮询调度失败 error={}", ex.getClass().getSimpleName());
        }
    }
}
