package com.shy.db.spi.backup.impl;

import com.shy.common.dto.export.DataBackUpDto;
import com.shy.db.service.ActivityService;
import com.shy.db.service.ActivityUserService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 活动域全量备份贡献：活动列表/活动报名列表。
 * 全量备份 SPI-ize 后由活动域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class ActivityBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ActivityBackupContributor.class);
    @Resource
    private ActivityService activityService;
    @Resource
    private ActivityUserService activityUserService;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        //活动列表
        if (Boolean.TRUE.equals(backUpDto.getIsExportActivity())) {
            log.info("【全量数据备份】开始导出活动列表, taskId:{}", taskId);
            activityService.activityExportWithNoZip(backUpDto.getShId(), backUpDto.getStartTime(), backUpDto.getEndTime(), taskId, tempKey + "活动列表/");
            log.info("【全量数据备份】导出活动列表结束, taskId:{}", taskId);
        }
        //活动报名列表
        if (Boolean.TRUE.equals(backUpDto.getIsExportActivitySignUp())) {
            log.info("【全量数据备份】开始导出活动报名列表, taskId:{}", taskId);
            activityUserService.activityUserExportWithNoZip(backUpDto.getShId(), backUpDto.getStartTime(), backUpDto.getEndTime(), taskId, tempKey + "活动报名列表/");
            log.info("【全量数据备份】导出活动报名列表结束, taskId:{}", taskId);
        }
    }
}
