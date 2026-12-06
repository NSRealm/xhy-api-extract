package com.shy.admin.task;

import com.shy.common.util.CommonUtil;
import com.shy.db.dao.XhyGlobalConfigMapper;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.CertService;
import com.shy.db.service.SubscribeTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author lxl
 * @Description 下线已过期证书
 * @createTime 2025年10月15日 17:27:00
 */
@Component
public class CertAutoOfflineTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CertAutoOfflineTask.class);
    @Autowired
    private CertService certService;
    @Autowired
    private XhyGlobalConfigMapper globalConfigMapper;

    /**
     * 下线已过期证书
     */
    @Scheduled(fixedDelay = 30, timeUnit = TimeUnit.MINUTES)
    public void expiredCertAutoOffline() {
        //保证一台运行
        if (!CommonUtil.isAppOne()) {
            return;
        }
        List<XhyGlobalConfig> configs = globalConfigMapper.selectAll();
        for (XhyGlobalConfig config : configs) {
            if (config.getCertConfig() == null || !config.getCertConfig().isExpiredAutoOffline()) {
                continue;
            }
            certService.offlineCertByExpired(config.getId());
            log.info("============下线过期证书，shId：{}", config.getShId());
        }
    }
}
