package com.shy.wechatWork.task;

import com.shy.common.util.CommonUtil;
import com.shy.common.util.RedisUtil;
import com.shy.db.service.WechatWorkService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.annotation.Resource;
import java.util.List;

@Component
public class WechatWorkTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(WechatWorkTask.class);
    @Resource
    private WechatWorkService wechatWorkService;
    @Resource
    private RedisUtil redisUtil;
    /**
     * 定时同步外部用户ID
     */
//    @Scheduled(cron = "0 0 0/1 * * ? ")
//    @Transactional(rollbackFor = Exception.class)
//    public void syncExternalUserId() {
//        if (!CommonUtil.isAppOne()) {
//            return;
//        }
//
//        List<Integer> shIds = wechatWorkService.findDistinctShId();
//        if (shIds != null && shIds.size() > 0) {
//            for (Integer shId : shIds) {
//                try {
//                    wechatWorkService.syncMapping(shId);
//                } catch (Exception e) {
//                    log.error("定时同步外部用户ID:{}失败：{}", shId, e.getMessage());
//                }
//            }
//        }
//    }
}
