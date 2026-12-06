package com.shy.admin.aop.operatelog;

import com.shy.common.enums.AdminOperateEnum;
import com.shy.db.entity.ZpSupplyDemand;
import com.shy.db.service.SupplyDemandService;
import com.shy.common.interceptor.OperateLog.AbstractOperateLogContentExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;

/**
 * 供求审核操作日志内容提取
 */
@Component
@Order(100)
public class SupplyDemandOperateLogExtractor extends AbstractOperateLogContentExtractor<Long> {

    private static final Set<AdminOperateEnum> SUPPORTED = Collections.singleton(AdminOperateEnum.AUDIT_SUPPLY_DEMAND);

    @Autowired
    private SupplyDemandService supplyDemandService;

    @Override
    public Set<AdminOperateEnum> supportedOperates() {
        return SUPPORTED;
    }

    @Override
    protected String doExtract(AdminOperateEnum operate, Long param) {
        ZpSupplyDemand supplyDemand = supplyDemandService.findById(param);
        return supplyDemand != null ? supplyDemand.getTitle() : "";
    }
}
