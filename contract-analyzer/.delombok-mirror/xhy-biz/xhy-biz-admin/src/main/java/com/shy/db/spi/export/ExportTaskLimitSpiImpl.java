package com.shy.db.spi.export;

import com.shy.db.entity.XhyAdmin;
import com.shy.db.service.AdminService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * {@link ExportTaskLimitSpi} 实现。委派 {@link AdminService}（而不是直接调 Mapper）：
 * SPI 实现类不在数据源切面范围内，直接调 Mapper 会落到默认写库。
 */
@Component
public class ExportTaskLimitSpiImpl implements ExportTaskLimitSpi {

    @Resource
    private AdminService adminService;

    @Override
    public Integer getLimitByUserId(Long userId) {
        XhyAdmin admin = adminService.getByUserId(userId);
        if (admin == null) {
            return null;
        }
        Integer limit = admin.getExportTaskLimit();
        return limit == null || limit < 1 ? 1 : limit;
    }
}
