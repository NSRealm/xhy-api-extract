package com.shy.db.spi.backup.impl;

import cn.hutool.core.exceptions.ValidateException;
import com.shy.common.dto.export.DataBackUpDto;
import com.shy.db.bo.OrderSearchBo;
import com.shy.db.service.PayNotifyService;
import com.shy.db.spi.backup.DataBackupContributorSpi;
import com.shy.db.support.BackupCosSupport;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * 支付域全量备份贡献：对公转账/服务订单。
 * 全量备份 SPI-ize 后由支付域提供本域导出，kernel 编排器统一分发与打包。
 */
@Component
public class OrderBackupContributor implements DataBackupContributorSpi {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OrderBackupContributor.class);
    @Resource
    private PayNotifyService payNotifyService;
    @Resource
    private BackupCosSupport backupCosSupport;

    @Override
    public void export(DataBackUpDto backUpDto, Long taskId, String tempKey, Long adminId) {
        //对公转账
        if (Boolean.TRUE.equals(backUpDto.getIsExportOfflinePay())) {
            log.info("【全量数据备份】开始导出对公转账, taskId:{}", taskId);
            exportOfflinePay(backUpDto, tempKey);
            log.info("【全量数据备份】导出对公转账结束, taskId:{}", taskId);
        }
        //服务订单
        if (Boolean.TRUE.equals(backUpDto.getIsExportOrderList())) {
            log.info("【全量数据备份】开始导出服务订单, taskId:{}", taskId);
            exportOrderList(backUpDto, adminId, tempKey);
            log.info("【全量数据备份】导出服务订单结束, taskId:{}", taskId);
        }
    }

    /**
     * 导出对公转账
     */
    private void exportOfflinePay(DataBackUpDto backUpDto, String tempKey) {
        try {
            backupCosSupport.copyExportUrlToTemp(payNotifyService.exportOfflinePays(backUpDto.getShId(), null, null, null, backUpDto.getStartTime(), backUpDto.getEndTime(), null, null, null, null), tempKey + "对公转账/对公转账记录.xlsx", "对公转账");
        } catch (ValidateException e) {
            log.info("【全量数据备份】对公转账无数据，跳过: {}", e.getMessage());
        }
    }

    /**
     * 导出服务订单
     */
    private void exportOrderList(DataBackUpDto backUpDto, Long adminId, String tempKey) {
        try {
            OrderSearchBo searchBo = new OrderSearchBo();
            searchBo.setShId(backUpDto.getShId());
            searchBo.setAdminId(adminId);
            searchBo.setStartTime(backUpDto.getStartTime());
            searchBo.setEndTime(backUpDto.getEndTime());
            backupCosSupport.copyExportUrlToTemp(payNotifyService.exportOrderList(searchBo), tempKey + "服务订单/缴费明细.xlsx", "服务订单");
        } catch (ValidateException e) {
            log.info("【全量数据备份】服务订单无数据，跳过: {}", e.getMessage());
        }
    }
}
