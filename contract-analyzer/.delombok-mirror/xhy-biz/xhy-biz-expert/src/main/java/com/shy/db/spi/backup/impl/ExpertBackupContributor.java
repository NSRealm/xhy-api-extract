package com.shy.db.spi.backup.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.ExpertApplyDto;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.db.service.ExpertApplyService;
import com.shy.db.service.ExpertService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import com.shy.db.support.BackupCosSupport;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 专家域全量备份贡献：专家列表/专家申请。
 * 全量备份 SPI-ize 后由专家域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class ExpertBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ExpertBackupContributor.class);
    @Resource
    private ExpertService expertService;
    @Resource
    private ExpertApplyService expertApplyService;
    @Resource
    private BackupCosSupport backupCosSupport;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        //专家列表
        if (Boolean.TRUE.equals(backUpDto.getIsExportExpert())) {
            log.info("【全量数据备份】开始导出专家列表, taskId:{}", taskId);
            expertService.exportExpertWithDefinitePath(backUpDto.getShId(), null, null, null, true, tempKey + "专家列表/", taskId);
            log.info("【全量数据备份】导出专家列表结束, taskId:{}", taskId);
        }
        //专家申请
        if (Boolean.TRUE.equals(backUpDto.getIsExportExpertApply())) {
            log.info("【全量数据备份】开始导出专家申请, taskId:{}", taskId);
            exportExpertApply(backUpDto, tempKey);
            log.info("【全量数据备份】导出专家申请结束, taskId:{}", taskId);
        }
    }

    /**
     * 导出专家申请
     */
    private void exportExpertApply(DataBackUpDto backUpDto, String tempKey) {
        try {
            ExpertApplyDto expertApplyDto = new ExpertApplyDto();
            expertApplyDto.setShId(backUpDto.getShId());
            expertApplyDto.setNeedPage(false);
            backupCosSupport.copyExportUrlToTemp(expertApplyService.exportExpertApplyList(expertApplyDto), tempKey + "专家申请/专家申请列表.xlsx", "专家申请");
        } catch (ValidateException e) {
            log.info("【全量数据备份】专家申请无数据，跳过: {}", e.getMessage());
        }
    }
}
