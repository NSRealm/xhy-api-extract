package com.shy.admin.task;

import cn.hutool.core.collection.CollUtil;
import com.shy.admin.config.TaskConfig;
import com.shy.common.util.CommonUtil;
import com.shy.db.bo.UpdateMemberCertStatBo;
import com.shy.db.dao.XhyGlobalConfigMapper;
import com.shy.db.entity.TkChamber;
import com.shy.db.entity.XhyGlobalConfig;
import com.shy.db.service.ChamberService;
import com.shy.db.service.MemberCertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.context.environment.EnvironmentChangeEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 会员证字段与会员信息比对同步，并按需重新生成证书图片
 */
@Component
public class UpdateMemberCertTask {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UpdateMemberCertTask.class);
    public static final String CRON_PROPERTY = "shy.task.updateMemberCert.taskTime";
    @Autowired
    private TaskConfig taskConfig;
    @Autowired
    private Environment environment;
    @Autowired
    private XhyGlobalConfigMapper globalConfigMapper;
    @Autowired
    private MemberCertService memberCertService;
    @Autowired
    private ChamberService chamberService;
    private DynamicCronScheduler cronScheduler;

    @PostConstruct
    public void init() {
        cronScheduler = new DynamicCronScheduler("会员证更新task", CRON_PROPERTY, taskConfig::getUpdateMemberCertTaskTime, this::updateMemberCert, environment);
        cronScheduler.schedule();
    }

    @EventListener
    public void onEnvironmentChange(EnvironmentChangeEvent event) {
        if (cronScheduler != null) {
            cronScheduler.onEnvironmentChange(event.getKeys());
        }
    }

    @PreDestroy
    public void destroy() {
        if (cronScheduler != null) {
            cronScheduler.destroy();
        }
    }

    /**
     * 定时比对默认证字段与会员信息，差异则更新并重生图片
     */
    public void updateMemberCert() {
        if (!CommonUtil.isAppOne()) {
            return;
        }
        log.info("【会员证更新task】------开始处理------");
        int totalUpdated = 0;
        int totalFailed = 0;
        List<XhyGlobalConfig> configs = globalConfigMapper.selectAll();
        for (XhyGlobalConfig config : configs) {
            Integer shId = config.getId();
            if (!isActiveChamber(shId)) {
                continue;
            }
            List<Integer> defaultCertIds = collectDefaultCertIds(config);
            if (CollUtil.isEmpty(defaultCertIds)) {
                continue;
            }
            // 个人/单位会员证：会员"已缴费至"变动时需同步到证书有效期
            Set<Integer> payedToSyncCertIds = collectPayedToSyncCertIds(config);
            try {
                int pendingCount = memberCertService.countEffectiveDefaultCerts(shId, defaultCertIds);
                log.info("【会员证更新task】shId {} 协会，待更新证书数量{}", shId, pendingCount);
                if (pendingCount <= 0) {
                    log.info("【会员证更新task】shId {} 协会，共0轮任务，已更新证书数量0，无需更新的证书数量0，失败数量0", shId);
                    continue;
                }
                UpdateMemberCertStatBo stat = memberCertService.updateMemberCertFromMemberForm(shId, defaultCertIds, payedToSyncCertIds);
                log.info("【会员证更新task】shId {} 协会，共{}轮任务，已更新证书数量{}，无需更新的证书数量{}，失败数量{}", shId, stat.getRounds(), stat.getUpdated(), stat.getSkipped(), stat.getFailed());
                totalUpdated += stat.getUpdated();
                totalFailed += stat.getFailed();
            } catch (Exception e) {
                log.error("【会员证更新task】shId {} 协会处理异常", shId, e);
            }
        }
        log.info("【会员证更新task】-----处理完成，共更新证书数量{}，失败数量{}-----", totalUpdated, totalFailed);
    }

    /**
     * 协会有效：存在、未删除、合作中（与 SendMessageTask 等定时任务一致）
     */
    private boolean isActiveChamber(Integer shId) {
        TkChamber chamber = chamberService.findById(shId);
        if (chamber == null || Integer.valueOf(1).equals(chamber.getDeleted()) || !Boolean.TRUE.equals(chamber.getCooperateStatus())) {
            log.info("【会员证更新task】shId {} 协会无效或已停止合作，跳过", shId);
            return false;
        }
        return true;
    }

    private List<Integer> collectDefaultCertIds(XhyGlobalConfig config) {
        return Stream.of(config.getDefaultPersonalCert(), config.getDefaultCompanyCert(), config.getDefaultOfferCert(), config.getDefaultExpertCert()).filter(id -> id != null && id > 0).distinct().collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * 需要把会员"已缴费至"同步到证书有效期的默认证：个人会员证 + 单位会员证。
     * 任职证/专家证的有效期不走"已缴费至"，故不纳入。
     */
    private Set<Integer> collectPayedToSyncCertIds(XhyGlobalConfig config) {
        return Stream.of(config.getDefaultPersonalCert(), config.getDefaultCompanyCert()).filter(id -> id != null && id > 0).collect(Collectors.toSet());
    }
}
