package com.shy.wx.config;

import com.shy.common.util.MinaReleaseVersionUtil;
import com.shy.db.dao.ZpChamberVersionMapper;
import com.shy.db.entity.ZpChamberVersion;
import com.shy.db.util.ZPExample;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

/**
 * 启动时全量刷新租户线上发布版本快照到 Redis：
 * 签名验签（SignValidInterceptor）与登录版本阈值只读 Redis 快照、不查库，
 * 发布/回退动作实时写入，本任务兜底 Redis 键丢失（清缓存/重启恢复）场景
 */
@Component
public class MinaReleaseVersionRefreshRunner implements CommandLineRunner {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(MinaReleaseVersionRefreshRunner.class);
    @Autowired
    private ZpChamberVersionMapper chamberVersionMapper;
    @Autowired
    private MinaReleaseVersionUtil minaReleaseVersionUtil;

    @Override
    public void run(String... args) {
        try {
            ZPExample example = new ZPExample(ZpChamberVersion.class);
            example.and().andEqualTo("deleted", false);
            List<ZpChamberVersion> list = chamberVersionMapper.selectByExample(example);
            int count = 0;
            for (ZpChamberVersion version : list) {
                String minaVersion = StringUtils.isBlank(version.getReleaseVersion()) ? version.getSubmitVersion() : version.getReleaseVersion();
                // 跳过无租户标识或未发布过版本的记录
                if (version.getShId() == null || StringUtils.isBlank(minaVersion)) {
                    continue;
                }
                minaReleaseVersionUtil.saveReleaseVersion(version.getShId(), minaVersion);
                count++;
            }
            log.info("启动刷新线上发布版本快照完成，共 {} 个租户", count);
        } catch (Exception e) {
            // 启动刷新失败不影响服务启动：发布/回退动作仍会实时写入快照
            log.error("启动刷新线上发布版本快照失败", e);
        }
    }
}
